"""第 92 轮回归：商城入口、Cmd 539 公共菜单、怪物模型语义、全图怪群去重。"""

from __future__ import annotations

import json
import os
import struct
import sys
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
BASE = os.path.dirname(HERE)
sys.path.insert(0, BASE)

from core.buffer import Reader  # noqa: E402
from game.handlers import activity, scene_move  # noqa: E402
from game.world import models  # noqa: E402
from zjh import menus  # noqa: E402

CONF = os.path.join(BASE, "config")


def _json(name: str):
    with open(os.path.join(CONF, name), encoding="utf-8") as f:
        return json.load(f)


class FakeHandler:
    def __init__(self) -> None:
        self.sent: list[tuple[int, bytes]] = []
        self.role_id = 1

    def send(self, cmd: int, payload: bytes) -> None:
        self.sent.append((int(cmd), payload))


class TestMallEntry(unittest.TestCase):
    """商城原来配 id=0，客户端 processSetDialog 没有 case 0，点了没反应。"""

    def _find_mall(self, items):
        for item in items:
            if item.get("id") == 60:
                return item
            found = self._find_mall(item.get("items") or [])
            if found:
                return found
        return None

    def test_config_and_default_tree_agree(self):
        for trees in (_json("menus.json")["trees"], menus.DEFAULT_TREES):
            mall = self._find_mall(trees[0]["items"])
            self.assertIsNotNone(mall, "功能菜单里必须有商城项")
            self.assertEqual(mall["name"], "江湖商城")
            self.assertEqual(int(mall["function_id"]), 1, "必须带 function_id 才会发 Cmd 539")

    def test_mall_function_opens_shop(self):
        h = FakeHandler()
        activity.on_function_common(h, struct.pack(">hh", 60, 1))
        self.assertEqual(h.sent, [(173, activity.goods_pay_menu_payload())])
        r = Reader(h.sent[0][1])
        self.assertEqual(r.u8(), len(activity.SHOP_MENU))

    def test_unknown_function_clears_loading_without_raising(self):
        for payload in (struct.pack(">hh", 60, 99), b""):
            h = FakeHandler()
            activity.on_function_common(h, payload)
            self.assertEqual(h.sent[0][0], 173)
            r = Reader(h.sent[0][1])
            self.assertEqual(r.u8(), 0)
            self.assertEqual(r.string(), "0")
            self.assertEqual(r.remaining(), 0)


class TestMonsterModelSemantics(unittest.TestCase):
    """名字必须和客户端 obj_id 图像对得上；同名同形才允许复用。"""

    @classmethod
    def setUpClass(cls):
        conf = _json("monsters.json")
        cls.by_name = {}
        for tpl in list(conf["templates"]) + list(conf["extra_templates"]):
            # 原服实测怪的 objId 是头像位，真实外形看 imgs，不参与别名分组。
            if str(tpl.get("source", "")).startswith("live"):
                continue
            cls.by_name[tpl["name"]] = int(tpl["obj_id"])

    def test_known_pairs(self):
        expect = {
            "霜狐": 25004,      # 白狐四足兽
            "赤羽鹰": 25012,    # 橙红飞禽
            "黑羽枭": 25013,    # 蓝紫枭（不是橙红鹰）
            "灵鹿": 25029,      # 鹿形
            "碧水蛟": 25001,    # 蓝蛟，不是鱼
            "金甲力士": 24921,  # 金甲人形
            "紫衣魔女": 24526,  # 持双刀女性
            "熔岩魔": 25034,    # 红角魔
        }
        for name, obj in expect.items():
            self.assertEqual(self.by_name.get(name), obj, name)

    def test_alias_groups_only_same_look(self):
        # 客户端全身模型只有 70 余个（80 个名字），以下分组均为同形/同色别名；
        # 新增复用必须先登记，避免再出现「名字是狐狸、模型是鸟」。
        allowed = {
            24801: {"雪狼", "霜狼"},
            24804: {"牛头怪", "魔化兽"},
            25000: {"毒蛛", "幽蛛"},
            25001: {"水蛟", "蓝龙", "碧水蛟", "青蛇", "青蛟"},
            25003: {"寒甲虫", "毒棘妖"},
            25009: {"幻蝶", "幽蛾"},
            25011: {"寒晶", "蓝晶兽"},
            25012: {"赤羽鹰", "火雀", "火凤"},
            25016: {"蓝蟹", "冰甲蟹"},
            25026: {"野狼", "雪原狼"},
            25028: {"玄甲龟", "沧甲龟"},
            25032: {"蓝灵兔", "玉兔"},
        }
        groups: dict[int, set[str]] = {}
        for name, obj in self.by_name.items():
            groups.setdefault(obj, set()).add(name)
        for obj, names in groups.items():
            if len(names) > 1:
                self.assertIn(obj, allowed, f"新增了未登记的模型复用：{obj} {names}")
                self.assertEqual(names, allowed[obj], f"{obj} 的别名集合变了")


class TestSceneVariety(unittest.TestCase):
    """全图不能刷同一批怪：每张非城镇图的 4 怪组合必须互不相同。"""

    def test_every_wild_scene_has_unique_team(self):
        scenes = sorted(models.SCENE_MAP_TYPE)
        teams: dict[tuple[str, ...], list[int]] = {}
        empty = []
        for sid in scenes:
            names = tuple(t["name"] for t in models.templates_for_scene(sid))
            if not names:
                empty.append(sid)
                continue
            self.assertEqual(len(names), len(set(names)), f"{sid} 同图刷了重复怪")
            teams.setdefault(tuple(sorted(names)), []).append(sid)
        self.assertGreaterEqual(len(teams), 150)
        dup = {k: v for k, v in teams.items() if len(v) > 1}
        self.assertEqual(dup, {}, f"这些图怪群完全相同：{dup}")
        # 城镇/门派驻地/副本固定不刷怪
        self.assertTrue(set(empty).issubset({
            1002, 1004, 1015, 1016, 1017, 1018, 1025, 1026, 1042,
            1043, 1045, 1046, 1047, 1048, 1049, 1120,
        }))

    def test_scene_npcs_are_per_scene(self):
        conf = _json("npcs.json")
        scene_npcs = conf["scene_npcs"]
        self.assertGreaterEqual(len(scene_npcs), 10)
        sigs = {}
        for sid, npcs in scene_npcs.items():
            sig = tuple(sorted(n["name"] for n in npcs))
            # 原服 1049 铁血门有 5 名「铁血门精英弟子」、1021 苏樱滩有 2 名「袁修竹」、1033 秋涧泉有 2 名「卫观澜」
            if sid not in ("1021", "1033", "1049"):
                self.assertEqual(len(sig), len(set(sig)), f"{sid} NPC 重名")
            sigs.setdefault(sig, []).append(sid)
        dup = {k: v for k, v in sigs.items() if len(v) > 1}
        self.assertEqual(dup, {}, f"这些城 NPC 完全相同：{dup}")

    def test_dynamic_npc_sets_unique(self):
        """未在 npcs.json 配置的野外图，动态 NPC 的名字+模型组合也必须互不相同。"""
        sigs = {}
        for sid in sorted(models.SCENE_MAP_TYPE):
            rows = scene_move._dynamic_scene_npcs(sid)
            sig = tuple(sorted((r[2], r[3]) for r in rows))
            if not sig:
                continue
            sigs.setdefault(sig, []).append(sid)
        dup = {k: v for k, v in sigs.items() if len(v) > 1}
        self.assertEqual(dup, {}, f"这些野外图 NPC 组合相同：{dup}")


if __name__ == "__main__":
    unittest.main()
