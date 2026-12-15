"""PLAN 6.1: server/config/*.json is the single source of static data."""

import json
import os
import struct
import sys
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))
sys.path.insert(0, HERE)

from zjh import inventory, quests, static_conf
from game.world import models as role
from game.world import models as world

# Pinned before the config refactor: any drift here means the client parser
# would misread every following byte, so it is asserted byte for byte.
# 技能包的普攻段由 test_skill_payloads_unchanged 按字段顺序校验，已学技能条数随配置变。
KEYMAP_HEX = (
    "010502ffffffff0000ffff00000000000003e8ffff00010000000011000100ff00"
    "0007d000000109ffff00000000000000"
)


class StaticConfTest(unittest.TestCase):
    def test_load_is_cached_and_reload_clears(self):
        first = static_conf.load("monsters.json")
        self.assertIs(first, static_conf.load("monsters.json"))
        static_conf.reload()
        self.assertIsNot(first, static_conf.load("monsters.json"))

    def test_missing_file_fails_closed(self):
        with self.assertRaises(FileNotFoundError):
            static_conf.load("no_such_config.json")

    def test_monster_templates_drive_world(self):
        conf = static_conf.load("monsters.json")
        templates = conf["templates"]
        self.assertEqual(world.MONSTER_OBJ_IDS,
                         tuple(int(t["obj_id"]) for t in templates))
        self.assertEqual(len(world.SPAWN_OFFSETS), len(conf["spawn_offsets"]))
        self.assertEqual(world.MonsterManager().respawn_seconds,
                         float(conf["respawn_seconds"]))

        mgr = world.MonsterManager(clock=lambda: 0.0)
        # 1001 走原服逐只实测快照：名字/objId/等级/血量都必须与配置逐项一致。
        live = conf["scene_live_spawns"]["1001"]
        spawned = mgr.ensure_scene(1001, 250, 450)
        self.assertEqual(len(spawned), len(live))
        self.assertEqual([m.name for m in spawned], [str(m["name"]) for m in live])
        for monster, row in zip(spawned, live):
            self.assertEqual(monster.obj_id, int(row["obj_id"]))
            self.assertEqual(monster.grade, int(row["grade"]))
            self.assertEqual(monster.max_hp, int(row["hp"]))
        # 未知 3000+ 图仍按 scene_level_bands 兜底：4 只模板怪，等级落在 35-40 带。
        fallback = mgr.ensure_scene(7001, 250, 450)
        self.assertEqual([m.name for m in fallback], ["山贼", "野狼", "毒蛛", "流寇"])
        self.assertTrue(all(35 <= m.grade <= 40 for m in fallback))

    def test_item_config_and_icons(self):
        conf = static_conf.load("items.json")
        self.assertEqual(inventory.DEFAULT_ICONS,
                         tuple(sorted({int(it["icon"]) for it in conf.values()})))
        item = inventory.item_from_config(100001, 2)
        self.assertEqual(item["id"], 100001)
        self.assertEqual(item["name"], "金创药")
        self.assertEqual(item["num"], 2)
        self.assertEqual(item["heal"], 50)
        with self.assertRaises(KeyError):
            inventory.item_from_config(999999)

    def test_skill_payloads_unchanged(self):
        # 普攻段字段顺序必须冻结（客户端按固定序列读，少一个字节后面全错位）；
        # 已学技能条数随 config/skills.json 走，不再把整包钉成常量。
        data = role.skill_payload()
        learned = role._SKILLS.get("learned") or []
        atk = role._SKILLS["normal_attack"]
        expected = (
            bytes([1 + len(learned), 1])
            + struct.pack(">hh", int(atk["id"]), int(atk["hit_distance"]))
            + bytes([1, int(atk["find"]), int(atk["effect_type"])])
            # RoleSkillEffectData(type=0)：typeCast 0 条，typeAttack 1 条 (3,-1)，
            # 其余 beattack/target/buff 均为 0 条。
            + bytes([0, 1, int(atk.get("action_id", 3))])
            + struct.pack(">h", int(atk.get("attack_obj_id", -1)))
            + bytes([0, 0, 0])
        )
        self.assertEqual(data[: len(expected)], expected)
        self.assertEqual(role.keymap_payload().hex(), KEYMAP_HEX)

    def test_quest_constants_follow_config(self):
        conf = static_conf.load("quests.json")["100001"]
        self.assertEqual(quests.QUEST_ID, int(conf["id"]))
        self.assertEqual(quests.QUEST_NAME, conf["name"])
        self.assertEqual(quests.QUEST_TOTAL, int(conf["total"]))
        self.assertEqual(quests.QUEST_REWARD_EXP, int(conf["reward_exp"]))
        self.assertEqual(quests.QUEST_REWARD_MONEY, int(conf["reward_money"]))
        self.assertEqual(quests.QUEST_NPC_NAME, conf["npc_name"])

        detail = quests.npc_mission_des_payload(2, 0)
        self.assertIn(conf["accept_text"].encode("utf-8"), detail)
        self.assertIn(conf["guide_text"].encode("utf-8"), detail)
        self.assertIn(conf["condition"].encode("utf-8"), detail)

    def test_config_files_are_valid_utf8_json(self):
        for name in ("monsters.json", "items.json", "skills.json", "quests.json"):
            path = static_conf.CONFIG_DIR / name
            with open(path, encoding="utf-8") as fh:
                json.load(fh)


if __name__ == "__main__":
    unittest.main()
