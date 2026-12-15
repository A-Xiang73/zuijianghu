"""阶段 A 世界内容扩充专项验证：白名单、物品效果、梯级技能、任务链、NPC 分工与精英/BOSS模板。"""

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

from core.buffer import Reader, Writer  # noqa: E402
from core.db import Store  # noqa: E402
from game.handlers import activity, combat, forge_auction, inventory, progression, quest_npc  # noqa: E402
from game.world.buff_manager import BuffManager  # noqa: E402
from game.world.models import MonsterManager, TEMPLATE_BY_NAME, skills_for_job  # noqa: E402
from tests.test_p0_features import FakeHandler, FakeServer  # noqa: E402
from zjh import asset_check, inventory as zinv, quests  # noqa: E402

CONF = os.path.join(BASE, "config")


def _load(name: str) -> dict:
    with open(os.path.join(CONF, name), encoding="utf-8") as fh:
        return json.load(fh)


class TestWorldExpansionConfigs(unittest.TestCase):
    def test_asset_whitelist_zero_issues(self):
        self.assertEqual(asset_check.verify({}), [])
        idx = _load("asset_index.json")
        pgg = idx["pgg"]
        obj = idx["obj"]

        items = _load("items.json")
        for it in items.values():
            self.assertTrue(asset_check.icon_ok(pgg, int(it["icon"])), it["id"])

        skills = _load("skills.json")
        for j in range(6):
            group = skills["by_job"][str(j)]
            self.assertGreaterEqual(len(group), 7, f"job {j} 技能不足 7 个")
            for sk in group:
                self.assertTrue(asset_check.icon_ok(pgg, int(sk["icon"])), sk["name"])

        monsters = _load("monsters.json")
        for tpl in monsters["templates"] + monsters["extra_templates"]:
            self.assertIn(str(tpl["obj_id"]), obj, tpl["name"])

    def test_items_tiers_and_shop_references(self):
        items = _load("items.json")
        # 消费品、材料、六大门派 10~40 级武器、护甲、饰品均应齐全
        for iid in (100005, 100006, 100007, 100008, 100009, 100011, 100012,
                    200002, 200003, 200004, 200005, 200006, 200007, 200009,
                    300101, 300104, 300108, 300112, 300116, 300120, 300124,
                    300201, 300214, 300224, 300234, 300243, 300301, 300314):
            self.assertIn(str(iid), items, iid)
        # 商城全部引用必须存在
        for gid in activity.SHOP_ITEM_IDS:
            self.assertIn(str(gid), items, gid)

    def test_quests_chain_1_to_30_valid(self):
        qmap = _load("quests.json")
        npcs = _load("npcs.json")
        items = _load("items.json")
        npc_names = {n["name"] for n in npcs["npcs"]}
        for grp in npcs["scene_npcs"].values():
            npc_names.update(n["name"] for n in grp)
        self.assertGreaterEqual(len(qmap), 30)
        for qid, q in qmap.items():
            self.assertIn(q["npc_name"], npc_names, qid)
            self.assertIn(str(q["reward_item_id"]), items, qid)
            pre = int(q.get("prereq", 0))
            if pre > 0:
                self.assertIn(str(pre), qmap, qid)

    def test_monsters_elites_and_bosses_spawn(self):
        self.assertIn("[精]五毒毒王", TEMPLATE_BY_NAME)
        self.assertIn("[首]黑风寨主", TEMPLATE_BY_NAME)
        self.assertIn("[首]镇魔塔灵王", TEMPLATE_BY_NAME)
        self.assertIn("[首]幽冥鬼王", TEMPLATE_BY_NAME)
        mgr = MonsterManager(clock=lambda: 0.0)
        m1005 = mgr.ensure_scene(1005, 300, 300)
        # 1005 已换成原服实测刷怪（棕狼/燕地煞/寂静毒蛇），不再按模板塞首领；
        # 首领仍在模板表里，供未实测的 1005+ 派生图使用。
        with open(os.path.join(CONF, "monsters.json"), encoding="utf-8") as fh:
            live = json.load(fh)["scene_live_spawns"]["1005"]
        self.assertEqual(len(m1005), len(live))
        self.assertEqual({m.name for m in m1005}, {str(r["name"]) for r in live})
        m1114 = mgr.ensure_scene(1114, 300, 300)
        self.assertIn("[首]幽冥鬼王", [m.name for m in m1114])

    def test_all_183_scenes_have_content_and_whitelisted_assets(self):
        scenes = _load("scenes.json")["scenes"]
        monsters = _load("monsters.json")
        npcs = _load("npcs.json")
        idx = _load("asset_index.json")
        obj = idx["obj"]

        for tpl in monsters.get("high_level_templates") or []:
            self.assertIn(str(tpl["obj_id"]), obj, tpl["name"])
            self.assertIn(tpl["name"], TEMPLATE_BY_NAME)

        scene_templates = monsters.get("scene_templates") or {}
        for sid, names in scene_templates.items():
            for name in names:
                self.assertIn(name, TEMPLATE_BY_NAME, f"{sid}:{name}")

        covered = (
            set((npcs.get("scene_npcs") or {}).keys())
            | {"1001"}
            | set((monsters.get("scene_live_spawns") or {}).keys())
            | {sid for sid, names in scene_templates.items() if names}
            | set((monsters.get("scene_spawns") or {}).keys())
        ) & set(scenes.keys())
        self.assertEqual(len(covered), len(scenes))

    def test_populated_high_level_scenes_spawn_monsters(self):
        monsters = _load("monsters.json")
        scene_templates = monsters["scene_templates"]
        mgr = MonsterManager(clock=lambda: 0.0)
        for sid in (1028, 1099, 1118, 3040):
            spawned = mgr.ensure_scene(sid, 300, 300)
            self.assertEqual(len(spawned), len(scene_templates[str(sid)]))
            self.assertEqual(
                {m.name for m in spawned},
                set(scene_templates[str(sid)]),
            )


class TestWorldExpansionRuntime(unittest.TestCase):
    def setUp(self) -> None:
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        self.server = FakeServer(self.store)
        self.server.buffs = BuffManager()
        uid = self.store.login_or_create("exp_tester", "pw")
        self.role_id = int(self.store.create_role(uid, "测试少侠", job=0, sex=0)["role_id"])
        self.h = FakeHandler(self.server, self.role_id, scene_id=1003, x=200, y=200)

    def tearDown(self) -> None:
        self.store.close()
        self.tmpdir_cleanup()

    def tmpdir_cleanup(self) -> None:
        self.tmp.cleanup()

    def test_recall_and_reset_consumables(self):
        # 回城符 100011 传回 1001
        recall = zinv.item_from_config(100011, 1)
        slot, _ = self.store.bag_add(self.role_id, zinv.BAG_DRUG, recall)
        inventory.on_use_drug(self.h, struct.pack(">BH", slot, 100011 & 0xFFFF))
        self.assertEqual(self.h.scene_id, 1001)
        self.assertEqual(len(self.h.pop_sent(32)), 1)
        self.assertIsNone(self.h.bag_item(zinv.BAG_DRUG, slot))

        # 洗髓易筋水 100012 重置洗练
        self.store.kv_set(self.role_id, "wuxing", "attrs", [9, 9, 9, 9, 9])
        reset_it = zinv.item_from_config(100012, 1)
        slot2, _ = self.store.bag_add(self.role_id, zinv.BAG_DRUG, reset_it)
        inventory.on_use_drug(self.h, struct.pack(">BH", slot2, 100012 & 0xFFFF))
        self.assertEqual(self.store.kv_get(self.role_id, "wuxing", "attrs", []), [5, 5, 5, 5, 5])
        self.assertEqual(len(self.h.pop_sent(140)), 1)

    def test_gem_mosaic_uses_item_stats(self):
        sword = zinv.item_from_config(300101, 1)
        sword_atk = int(sword["attack"])
        oslot, _ = self.store.bag_add(self.role_id, zinv.BAG_OUTFIT, sword)
        gem = zinv.item_from_config(200007, 1)  # gem_atk=14, gem_def=4
        mslot, _ = self.store.bag_add(self.role_id, zinv.BAG_MATERIAL, gem)
        self.store.update_vitals(self.role_id, money=5000)

        forge_auction.on_outfit_mosaic(self.h, bytes([oslot, 0, 0, 0, 1]))  # 打孔
        forge_auction.on_outfit_mosaic(self.h, bytes([oslot, 0, 1, mslot, 1]))  # 镶嵌
        updated = self.h.bag_item(zinv.BAG_OUTFIT, oslot)
        self.assertEqual(int(updated["attack"]), sword_atk + 14)
        self.assertEqual(int(updated["defense"]), 4)

    def test_skill_tier_gate_and_custom_buff(self):
        # 1 级不能升级 10 级技能 105
        self.store.update_vitals(self.role_id, grade=1, money=5000)
        progression.on_skill_study_upgrade(self.h, Writer().i32(900001).i32(105).data())
        res = Reader(self.h.pop_sent(402)[0][1])
        self.assertEqual(res.u8(), 0)
        self.assertIn("10 级", res.string())

        # 升到 15 级可以升级 105
        self.store.update_vitals(self.role_id, grade=15, money=5000)
        progression.on_skill_study_upgrade(self.h, Writer().i32(900001).i32(105).data())
        res2 = Reader(self.h.pop_sent(402)[0][1])
        self.assertEqual(res2.u8(), 1)
        self.assertEqual(len(skills_for_job(0)), 7)

        # 释放 105 触发专属 Buff 2002
        u2 = self.store.login_or_create("exp_p2", "pw")
        r2 = int(self.store.create_role(u2, "木桩", job=1, sex=0)["role_id"])
        self.store.update_vitals(r2, hp=500, max_hp=500)
        _h2 = FakeHandler(self.server, r2, scene_id=1003, x=210, y=200)
        self.store.update_vitals(self.role_id, hp=500, max_hp=500, mp=300, max_mp=300)
        req = Writer().i32(r2).u8(3).i16(200).i16(200).u8(1).u8(10).u8(2).i16(105).i16(200).i16(200).u8(65).data()
        combat.on_sprite_skill(self.h, req)
        self.assertEqual(self.server.buffs.bonus_for(self.role_id), (14, 12))

    def test_new_npc_profiles_and_flags(self):
        for name in ("铁匠", "仓库管理员", "帮派总管", "副本使者", "技能导师"):
            self.assertIn(name, quest_npc.NPC_PROFILES)
        self.assertEqual(quests.npc_flags_for("仓库管理员", {}), [18])
        self.assertEqual(quests.npc_flags_for("帮派总管", {}), [20])
        self.assertEqual(quests.npc_flags_for("副本使者", {}), [17])
        self.assertEqual(quests.npc_flags_for("技能导师", {}), [35])


if __name__ == "__main__":
    unittest.main()
