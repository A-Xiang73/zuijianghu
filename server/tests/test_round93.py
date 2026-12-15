"""第 93 轮回归：Cmd 129 技能详情、181/178 包裹扩容、439 隐藏头盔。"""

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
from game.handlers import combat, inventory, quest_npc  # noqa: E402
from game.world import models  # noqa: E402
from game.world.scene_manager import scene_npc_id  # noqa: E402
from zjh import inventory as zinv  # noqa: E402

CONF = os.path.join(BASE, "config")


def _json(name: str):
    with open(os.path.join(CONF, name), encoding="utf-8") as f:
        return json.load(f)


class FakeHandler:
    def __init__(self, store=None, role_id=0):
        self.sent: list[tuple[int, bytes]] = []
        self.store = store
        self.role_id = role_id
        self.pack_expand_type = zinv.BAG_OUTFIT
        self.scene_id = 1001
        self.x = 0
        self.y = 0
        self.scenes = None

    def send(self, cmd: int, payload: bytes) -> None:
        self.sent.append((int(cmd), payload))

    def map_name(self, scene_id: int) -> str:
        return "新手村" if int(scene_id) == 1001 else str(scene_id)


def parse_skill_detail(payload: bytes) -> dict:
    """按客户端 processSkillDetail 的顺序读完整详情，返回解析结果."""
    r = Reader(payload)
    out = {"status": r.u8()}
    out["type"] = r.u8()
    out["desc"] = r.string()
    out["level"] = r.u8()
    out["weapons"] = [r.u8() for _ in range(r.u8())]

    def stats():
        return {
            "range": r.u8(),
            "cast": r.u8(),
            "cd": r.i16(),
            "mp": r.i16(),
            "hp": r.i16(),
            "effects": [r.string() for _ in range(r.u8())],
        }

    out.update(stats())
    # 下一等级块首字节就是「下一级等级」，0 表示没有下一级。
    nxt_level = r.u8()
    out["next"] = None
    if nxt_level:
        need = r.u8()
        out["next"] = {"level": nxt_level, "need_level": need, **stats()}
    return out


class TestSkillDetail(unittest.TestCase):
    """Cmd 129 未注册时技能详情永久转圈；未知技能也必须回 status=1."""

    def _call(self, payload: bytes) -> dict:
        h = FakeHandler()
        combat.on_role_skill_detail(h, payload)
        self.assertEqual(len(h.sent), 1)
        self.assertEqual(h.sent[0][0], 129)
        return parse_skill_detail(h.sent[0][1])

    def test_known_skill_fields(self):
        detail = self._call(struct.pack(">hh", 101, 0))
        self.assertEqual(detail["status"], 1)
        self.assertEqual(detail["level"], 1)
        self.assertEqual(detail["range"], 3)
        self.assertEqual(detail["cd"], 20)
        self.assertEqual(detail["mp"], 8)
        # 效果文案随 config/skills.json 走（数值改版后不再钉死 120%/减速）
        cfg_effects = _json("skills.json")["learned"][0]["effects"]
        self.assertEqual(detail["effects"], cfg_effects)
        # 客户端公式：下一级需要等级 = level*2 + limit_level
        self.assertEqual(detail["next"]["level"], 2)
        self.assertEqual(detail["next"]["need_level"], 3)

    def test_unknown_skill_still_replies(self):
        detail = self._call(struct.pack(">hh", 999, 0))
        self.assertEqual(detail["status"], 1)
        self.assertEqual(detail["desc"], "未知技能")
        self.assertEqual(detail["level"], 1)
        self.assertEqual(detail["effects"], [])
        self.assertIsNone(detail["next"])

    def test_short_payload_does_not_raise(self):
        for payload in (b"", b"\x00"):
            detail = self._call(payload)
            self.assertEqual(detail["status"], 1)

    def test_reader_consumes_every_byte(self):
        payload = models.skill_detail_payload(103, 0)
        r = Reader(payload)
        r.u8(); r.u8(); r.string(); r.u8()
        for _ in range(r.u8()):
            r.u8()

        def stats():
            r.u8(); r.u8(); r.i16(); r.i16(); r.i16()
            for _ in range(r.u8()):
                r.string()

        stats()
        if r.u8():
            r.u8()
            stats()
        self.assertEqual(r.remaining(), 0)


class TestPackExpand(unittest.TestCase):
    """Cmd 181 询价 / 确认 → Cmd 178，价格 39 金元宝换 5 格."""

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        self.role = self.store.create_role(1, "扩容测试", 2, 0)
        self.role_id = int(self.role["role_id"])
        self.h = FakeHandler(self.store, self.role_id)

    def tearDown(self):
        self.store.close()
        self.tmp.cleanup()

    def _role(self):
        return self.store.role(self.role_id)

    def test_expand_quote(self):
        inventory.on_pack_expand(self.h, bytes([zinv.BAG_MISC, 2]))
        self.assertEqual(self.h.sent[0][0], 181)
        r = Reader(self.h.sent[0][1])
        self.assertEqual(r.u8(), 1)
        self.assertEqual(r.i16(), 3900)          # 39 金元宝 = 3900 分
        self.assertEqual(r.remaining(), 0)

    def test_expand_confirm_deducts_and_grows(self):
        self.assertEqual(int(self._role()["unbind_gold"]), 500)
        inventory.on_pack_expand(self.h, bytes([zinv.BAG_MISC, 3]))
        self.assertEqual(self.h.sent[0][0], 178)
        # 178 后还要补该页签快照（宝物页 = Cmd 44），首字节是新容量。
        self.assertEqual(self.h.sent[1][0], 44)
        self.assertEqual(self.h.sent[1][1][0], 25)
        r = Reader(self.h.sent[0][1])
        self.assertEqual(r.u8(), 1)
        self.assertTrue(r.string())
        self.assertEqual(r.i32(), 500 - 39)
        self.assertEqual(r.u8(), zinv.BAG_MISC)
        self.assertEqual(r.u8(), 25)
        self.assertEqual(r.remaining(), 0)
        role = self._role()
        self.assertEqual(int(role["unbind_gold"]), 461)
        self.assertEqual(zinv.bag_slots(role, zinv.BAG_MISC), 25)

    def test_confirm_minus_one_reuses_last_bag_type(self):
        inventory.on_pack_expand(self.h, bytes([zinv.BAG_DRUG, 2]))
        self.h.sent.clear()
        inventory.on_pack_expand(self.h, bytes([0xFF, 3]))
        r = Reader(self.h.sent[0][1])
        r.u8(); r.string(); r.i32()
        self.assertEqual(r.u8(), zinv.BAG_DRUG)
        self.assertEqual(r.u8(), 25)
        self.assertEqual(zinv.bag_slots(self._role(), zinv.BAG_DRUG), 25)

    def test_not_enough_gold(self):
        self.store.update_vitals(self.role_id, unbind_gold=10)
        inventory.on_pack_expand(self.h, bytes([zinv.BAG_MISC, 3]))
        r = Reader(self.h.sent[0][1])
        self.assertEqual(self.h.sent[0][0], 178)
        self.assertEqual(r.u8(), 0)
        self.assertIn("金元宝不足", r.string())
        self.assertEqual(zinv.bag_slots(self._role(), zinv.BAG_MISC), 20)

    def test_at_slot_limit(self):
        self.store.set_bag_slots(self.role_id, {zinv.BAG_MISC: zinv.BAG_SLOTS_LIMIT})
        inventory.on_pack_expand(self.h, bytes([zinv.BAG_MISC, 3]))
        r = Reader(self.h.sent[0][1])
        self.assertEqual(r.u8(), 0)
        self.assertIn("最大", r.string())


class TestHideHelmet(unittest.TestCase):
    """Cmd 439 空包进来，服务端自己翻转并落库."""

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        self.role_id = int(self.store.create_role(1, "头盔测试", 2, 0)["role_id"])
        self.h = FakeHandler(self.store, self.role_id)

    def tearDown(self):
        self.store.close()
        self.tmp.cleanup()

    def test_toggle_and_persist(self):
        inventory.on_hide_helmet(self.h, b"")
        self.assertEqual(self.h.sent[-1], (439, b"\x01"))
        self.assertEqual(int(self.store.role(self.role_id)["hide_helmet"]), 1)
        inventory.on_hide_helmet(self.h, b"")
        self.assertEqual(self.h.sent[-1], (439, b"\x00"))
        self.assertEqual(int(self.store.role(self.role_id)["hide_helmet"]), 0)

    def test_join_payload_reads_role_flag(self):
        from tests.support import fake_role

        role = fake_role(role_id=self.role_id)
        role["hide_helmet"] = 1
        payload = models.join_game_payload(role)
        self.assertEqual(payload[-1], 1, "登录报文末尾 isHideHeld 必须读角色字段")
        role["hide_helmet"] = 0
        self.assertEqual(models.join_game_payload(role)[-1], 0)


class TestNpcTeleport(unittest.TestCase):
    """Cmd 8 mode 5 传送：扣轻功丹、瞬移落库、回 8 + 32；mode 1 仍是导航."""

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        self.role_id = int(self.store.create_role(1, "传送测试", 2, 0)["role_id"])
        self.h = FakeHandler(self.store, self.role_id)

    def tearDown(self):
        self.store.close()
        self.tmp.cleanup()

    def _payload(self, mode: int = 5, scene: int = 1001, index: int = 0) -> bytes:
        return (
            bytes([mode])
            + struct.pack(">h", scene)
            + struct.pack(">i", scene_npc_id(scene, index))
        )

    def _sent(self, cmd: int) -> list[bytes]:
        return [payload for sent_cmd, payload in self.h.sent if sent_cmd == cmd]

    def test_teleport_uses_pill_and_moves_role(self):
        self.store.bag_add(
            self.role_id, zinv.BAG_MATERIAL, zinv.item_from_config(100004, num=2)
        )
        quest_npc.on_npc_lead(self.h, self._payload())
        self.assertEqual(self._sent(8), [b"\x00\x05\x00\x00"])
        self.assertEqual(len(self._sent(32)), 1)
        role = self.store.role(self.role_id)
        self.assertEqual(int(role["scene_id"]), 1001)
        self.assertEqual((int(role["map_x"]), int(role["map_y"])), (self.h.x, self.h.y))
        left = [g for _s, g in self.store.bag_entries(self.role_id, zinv.BAG_MATERIAL)
                if int(g["id"]) == 100004]
        self.assertEqual(int(left[0]["num"]), 1)

    def test_last_pill_is_removed(self):
        self.store.bag_add(
            self.role_id, zinv.BAG_MATERIAL, zinv.item_from_config(100004, num=1)
        )
        quest_npc.on_npc_lead(self.h, self._payload())
        self.assertEqual(self._sent(8), [b"\x00\x05\x00\x00"])
        self.assertEqual(self.store.bag_entries(self.role_id, zinv.BAG_MATERIAL), [])
        # 客户端背包同步：68 op2 删除
        goods = self._sent(68)
        self.assertEqual(len(goods), 1)
        r = Reader(goods[0])
        self.assertEqual(r.u8(), 1)
        self.assertEqual(r.u8(), 2)

    def test_no_pill_fails_without_moving(self):
        quest_npc.on_npc_lead(self.h, self._payload())
        self.assertEqual(self._sent(8), [b"\xfe"])
        self.assertNotIn(32, [cmd for cmd, _p in self.h.sent])
        role = self.store.role(self.role_id)
        self.assertEqual(int(role["scene_id"]), 1001)

    def test_unknown_npc_fails_with_minus_one(self):
        self.store.bag_add(
            self.role_id, zinv.BAG_MATERIAL, zinv.item_from_config(100004, num=1)
        )
        bad = bytes([5]) + struct.pack(">h", 1001) + struct.pack(">i", 123)
        quest_npc.on_npc_lead(self.h, bad)
        self.assertEqual(self._sent(8), [b"\xff"])
        self.assertEqual(
            len(self.store.bag_entries(self.role_id, zinv.BAG_MATERIAL)), 1,
            "找不到目标时不能白扣轻功丹",
        )

    def test_short_payload_does_not_raise(self):
        quest_npc.on_npc_lead(self.h, b"\x05")
        self.assertEqual(self._sent(8), [b"\xff"])


class TestConfigText(unittest.TestCase):
    """配置里的中文曾被补丁脚本写成 '?'，客户端会显示乱码."""

    def test_starter_item_text(self):
        item = _json("items.json")["100004"]
        self.assertEqual(item["name"], "轻功丹")
        self.assertNotIn("?", item["desc"])

    def test_skill_text(self):
        for skill in _json("skills.json")["learned"]:
            self.assertNotIn("?", skill["desc"], skill["name"])
            for line in skill["effects"]:
                self.assertNotIn("?", line)


if __name__ == "__main__":
    unittest.main()
