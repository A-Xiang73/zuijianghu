"""第 94 轮回归：背包扩容快照 / 175 字段序 / 快捷栏真实图标 / NPC 语义模型 / 普攻动作."""

from __future__ import annotations

import json
import os
import struct
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
BASE = os.path.dirname(HERE)
sys.path.insert(0, BASE)

from core.buffer import Reader  # noqa: E402
from core.db import Store  # noqa: E402
from game.handlers import activity, inventory, quick_use  # noqa: E402
from game.world import models  # noqa: E402
from zjh import inventory as zinv  # noqa: E402
from zjh.npc_conf import CONF as NPC_CONF  # noqa: E402

CONF = os.path.join(BASE, "config")


def _json(name: str):
    with open(os.path.join(CONF, name), encoding="utf-8") as f:
        return json.load(f)


class FakeHandler:
    def __init__(self, store=None, role_id=0):
        self.sent: list[tuple[int, bytes]] = []
        self.store = store
        self.role_id = role_id

    def send(self, cmd: int, payload: bytes) -> None:
        self.sent.append((int(cmd), payload))

    def bag_item(self, bag_type: int, slot: int):
        return self.store.bag(self.role_id).get((int(bag_type), int(slot)))


class BareHandler(FakeHandler):
    """没有 pack_expand_type 的处理器，验证 0xFF 默认扩装备包."""


class TestPackExpandSnapshot(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        self.role_id = int(self.store.create_role(1, "扩容94", 2, 0)["role_id"])

    def tearDown(self):
        self.store.close()
        self.tmp.cleanup()

    def test_all_five_tabs_reply_178_and_snapshot(self):
        snapshot_cmd = {0: 28, 1: 29, 2: 30, 3: 31, 4: 44}
        for bag_type in range(5):
            h = FakeHandler(self.store, self.role_id)
            inventory.on_pack_expand(h, bytes([bag_type, 3]))
            self.assertEqual([c for c, _ in h.sent], [178, snapshot_cmd[bag_type], 283])
            r = Reader(h.sent[0][1])
            self.assertEqual(r.u8(), 1)
            msg = r.string()
            self.assertIn("扩容至 25/60 格", msg)
            self.assertIn("向下滑动查看", msg)
            self.assertEqual(r.i32() >= 0, True)
            self.assertEqual(r.u8(), bag_type)
            self.assertEqual(r.u8(), 25)
            self.assertEqual(r.remaining(), 0)
            # 快照首字节就是该页签的新容量
            self.assertEqual(h.sent[1][1][0], 25)

    def test_minus_one_without_history_defaults_to_outfit(self):
        h = BareHandler(self.store, self.role_id)
        inventory.on_pack_expand(h, bytes([0xFF, 3]))
        r = Reader(h.sent[0][1])
        self.assertEqual(r.u8(), 1)
        self.assertIn("装备包裹", r.string())
        r.i32()
        self.assertEqual(r.u8(), zinv.BAG_OUTFIT)
        self.assertEqual(r.u8(), 25)
        self.assertEqual(h.sent[1][0], 28)


class TestGoodsPayFieldOrder(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        self.role_id = int(self.store.create_role(1, "购买94", 2, 0)["role_id"])
        # 新角色起始银两已归零，购买用例先给测试角色一笔钱。
        self.store.update_vitals(self.role_id, money=10000)

    def tearDown(self):
        self.store.close()
        self.tmp.cleanup()

    def test_buy_by_client_order(self):
        h = FakeHandler(self.store, self.role_id)
        # 客户端 sendPayForGoodsPayMessage(count, goodsId, menuId)
        # 20 号菜单 = 装备材料道具/强化道具类，900104 一级升级符 50 元宝
        activity.on_goods_pay(h, struct.pack(">iii", 1, 900104, 20))
        cmds = [c for c, _ in h.sent]
        self.assertIn(283, cmds)          # 元宝余额刷新
        r = Reader(next(d for c, d in h.sent if c == 175))
        self.assertIn("一级升级符", r.string())
        self.assertEqual(r.u8(), 1)
        self.assertEqual(int(self.store.role(self.role_id)["unbind_gold"]), 500 - 50)

    def test_old_wrong_order_reports_missing(self):
        h = FakeHandler(self.store, self.role_id)
        activity.on_goods_pay(h, struct.pack(">iii", 100002, 1, 100002))
        r = Reader(h.sent[0][1])
        self.assertIn("商品不存在", r.string())
        self.assertEqual(r.u8(), 0)


class TestQuickActionIcons(unittest.TestCase):
    def _parse_full(self, payload: bytes) -> dict:
        r = Reader(payload)
        out = {}
        out["slot"] = r.u8()
        out["type"] = r.u8()
        out["id"] = r.i32()
        r.u8(); r.u8(); r.i16()          # flags / self_type / misc
        r.i32()                          # lead_cd
        out["cd_final"] = r.i32()
        out["icon"] = r.i16()
        out["cast_radius"] = r.i16()
        out["consume_cast_point"] = r.i16()
        out["consume_hp"] = r.i16()
        r.u8()                           # target/affect limit
        r.i16(); r.u8(); r.u8()          # affectRadius / around / grup
        out["cd_time"] = r.i32()
        out["effect_type"] = r.u8()
        out["type_cast"] = r.u8()
        out["type_attack"] = [(r.u8(), r.i16()) for _ in range(r.u8())]
        out["type_beattack"] = r.u8()
        out["type_target"] = r.u8()
        out["type_buff"] = r.u8()
        out["weapons"] = r.u8()
        out["jobs"] = r.u8()
        out["move"] = r.u8()
        out["rest_cd"] = r.u8()
        self_remaining = r.remaining()
        out["remaining"] = self_remaining
        return out

    def test_skill_slot_has_real_icon_and_attack(self):
        out = self._parse_full(quick_use._action_payload(6, 0, 101))
        self.assertEqual(out["slot"], 6)
        self.assertEqual(out["type"], 0)
        self.assertEqual(out["id"], 101)
        self.assertEqual(out["icon"], 5000)
        self.assertEqual(out["cast_radius"], 3)
        self.assertEqual(out["consume_cast_point"], 8)
        self.assertEqual(out["consume_hp"], 0)
        self.assertEqual(out["cd_final"], 2000)
        self.assertEqual(out["cd_time"], 2000)
        self.assertEqual(
            out["type_attack"],
            [(int(models._SKILLS["normal_attack"]["action_id"]), -1)],
        )
        self.assertEqual(
            (out["type_cast"], out["type_beattack"], out["type_target"], out["type_buff"]),
            (0, 0, 0, 0),
        )
        self.assertEqual(out["remaining"], 0)

    def test_all_jobs_skill_slot_has_icon_and_mp(self):
        # job 1–5 的 201/301/401/501/601 只在 skills.json 的 by_job 里；
        # 只遍历 learned 时快捷栏会回 icon=-1 / mp=0。
        for skill_id, icon in ((201, 5030), (301, 5054), (401, 5078),
                               (501, 5102), (601, 5126)):
            out = self._parse_full(quick_use._action_payload(6, 0, skill_id))
            self.assertEqual(out["id"], skill_id)
            self.assertEqual(out["icon"], icon)
            self.assertGreater(out["consume_cast_point"], 0)
            self.assertEqual(out["remaining"], 0)

    def test_drug_and_short_item_icons(self):
        out = self._parse_full(quick_use._action_payload(5, 1, 100002))
        self.assertEqual(out["icon"], 1002)
        r = Reader(quick_use._action_payload(7, 3, 100001))
        self.assertEqual((r.u8(), r.u8(), r.i32(), r.i16()), (7, 3, 100001, 1001))
        self.assertEqual(r.remaining(), 0)

    def test_keymap_login_replays_same_bytes(self):
        payload = models.keymap_payload({"6": {"type": 0, "id": 101}})
        self.assertIn(quick_use._action_payload(6, 0, 101), payload)
        self.assertIn(quick_use._action_payload(5, 2, -1), payload)
        r = Reader(payload)
        self.assertEqual(r.u8(), 2)


class TestNpcSemanticModels(unittest.TestCase):
    def test_models_stay_in_humanoid_range_and_unique(self):
        conf = _json("npcs.json")
        # 原服门派接引人/弟子使用 12 槽组合人形模型（objId 100~159）；其余是 Q 版双层纸娃娃。
        # 原服 1049 铁血门有 5 名「铁血门精英弟子」、1021 有 2 名「袁修竹」、1033 有 2 名「卫观澜」。
        for sid, entries in conf["scene_npcs"].items():
            names = [e["name"] for e in entries]
            if sid not in ("1021", "1033", "1049"):
                self.assertEqual(len(names), len(set(names)), f"scene {sid} NPC 重名: {names}")
            for e in entries:
                if 100 <= int(e["obj_id"]) < 160 and len(e.get("imgs") or ()) >= 10:
                    continue
                self.assertIn(int(e["obj_id"]), range(1000, 1100), f"scene {sid} obj {e['obj_id']}")
                body = int(e.get("body_id", 0))
                self.assertTrue(4000 <= body < 4200 or 20000 <= body < 23000,
                                f"scene {sid} body {body}")

    def test_roles_map_to_matching_models(self):
        conf = _json("npcs.json")
        by_scene = {
            int(sid): {e["name"]: (int(e["obj_id"]), int(e.get("body_id", 0))) for e in entries}
            for sid, entries in conf["scene_npcs"].items()
        }
        # 1001 原服实测：碧桃 1031/4072，其余五位共用头部 1007 的不同服装。
        self.assertEqual(by_scene[1001]["碧桃"], (1031, 4072))
        self.assertEqual(by_scene[1001]["宓师姐"], (1007, 4017))
        self.assertEqual(by_scene[1001]["冰师妹"], (1007, 4018))
        self.assertEqual(by_scene[1001]["世隐师兄"], (1007, 4048))
        self.assertEqual(by_scene[1001]["申婆婆"], (1007, 4019))
        self.assertEqual(by_scene[1001]["泉乐师兄"], (1007, 4050))
        self.assertEqual([e[3] for e in NPC_CONF.npcs[:4]], [1007, 1007, 1007, 1007])


class TestNormalAttackAction(unittest.TestCase):
    def test_skill_payload_normal_attack_has_action(self):
        data = models.skill_payload()
        r = Reader(data)
        learned = models._SKILLS.get("learned") or []
        atk = models._SKILLS["normal_attack"]
        self.assertEqual(r.u8(), 1 + len(learned))
        self.assertEqual(r.u8(), 1)
        self.assertEqual(r.i16(), int(atk["id"]))
        self.assertEqual(r.i16(), int(atk["hit_distance"]))
        self.assertEqual(r.u8(), 1)
        self.assertEqual(r.u8(), int(atk["find"]))
        self.assertEqual(r.u8(), int(atk["effect_type"]))
        self.assertEqual(r.u8(), 0)          # typeCast
        self.assertEqual(r.u8(), 1)          # typeAttack count
        self.assertEqual(r.u8(), int(atk["action_id"]))   # actionId 随配置
        self.assertEqual(r.i16(), -1)        # objId
        self.assertEqual((r.u8(), r.u8(), r.u8()), (0, 0, 0))
        self.assertGreaterEqual(int(atk["action_id"]), 1)
