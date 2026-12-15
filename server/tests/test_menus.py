"""Cmd 441 功能菜单编码的往返校验（按客户端 FunctionMenu.read 逐字段解）。"""

from __future__ import annotations

import json
import os
import sys
import tempfile
import unittest

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from zjh import menus  # noqa: E402
from core.buffer import Reader  # noqa: E402


def read_item(r: Reader) -> dict | None:
    if not r.u8():
        return None
    node = {"on": bool(r.u8())}
    if r.u8():
        node["standard"] = True
        node["id"] = r.u16()
        node["function_id"] = -1
        node["name"] = None
    else:
        node["standard"] = False
        node["id"] = r.u16()
        node["name"] = r.string()
        node["function_id"] = r.i16()
    if r.u8():
        node["items"] = [read_item(r) for _ in range(r.u8())]
    return node


def parse(payload: bytes) -> list[dict]:
    r = Reader(payload)
    trees = []
    for _ in range(r.u8()):
        tree = {"id": r.u8(), "items": [read_item(r) for _ in range(r.u8())]}
        trees.append(tree)
    assert r.remaining() == 0, f"payload 有 {r.remaining()} 字节未消费"
    return trees


def leaves(nodes: list[dict]) -> list[dict]:
    out: list[dict] = []
    for node in nodes:
        children = node.get("items")
        out.extend(leaves(children) if children else [node])
    return out


# tree 0：8 个经典 OL 一级大类（2×4 满宫格）+ 36 个功能叶子，顺序即客户端显示顺序。
EXPECTED_TREE0 = {
    201: ("角色", [21, 32, 22, 120]),
    202: ("包裹", [26, 27, 28, 25]),
    203: ("历练", [4, 5, 6, 42]),
    204: ("商活", [60, 9, 83, 84]),
    205: ("社交", [18, 13, 15, 11, 10, 17, 51, 86]),
    206: ("帮族", [49, 50, 48, 68]),
    207: ("养成", [104, 117, 77, 78, 2, 101, 67]),
    8: ("设置", [35, 36, 40, 41]),
}

EXPECTED_LEAF_IDS = {
    lid for _name, children in EXPECTED_TREE0.values() for lid in children
}

# tree 1..4 必须原样保留或按配置固定。
EXPECTED_OTHER_TREES = {
    1: [(18, "聊天查看"), (13, "江湖好友"), (15, "飞鸽传书"), (17, "江湖排行"), (11, "队伍成员"), (10, "附近大侠")],
    2: [(89, "角色信息"), (55, "加为好友"), (57, "切    磋"), (59, "跟    随")],
    3: [(66, "查看物品"), (65, "屏蔽此频道")],
    4: [(55, "加为好友"), (64, "加入黑名单"), (52, "传音入密")],
}


class TestMenus(unittest.TestCase):
    def test_all_tree_slots_present(self):
        """客户端按 menuTree[0..4] 下标直接取树，缺一个就 AIOOBE。"""
        trees = parse(menus.build_payload(menus.DEFAULT_TREES))
        self.assertEqual([t["id"] for t in trees], [0, 1, 2, 3, 4])

    def test_function_tree_six_categories(self):
        trees = {t["id"]: t for t in parse(menus.build_payload(menus.DEFAULT_TREES))}
        top = trees[0]["items"]
        self.assertEqual([i["id"] for i in top], list(EXPECTED_TREE0))
        for node in top:
            name, child_ids = EXPECTED_TREE0[node["id"]]
            self.assertEqual(node["name"], name)
            self.assertTrue(node["on"])
            self.assertFalse(node["standard"])
            self.assertEqual(node["function_id"], -1)
            self.assertEqual([c["id"] for c in node["items"]], child_ids)

    def test_function_tree_zero_leaf_omission(self):
        """二级树重组后 20 个原功能叶子必须一个不少、不重复、function_id 不变。"""
        trees = {t["id"]: t for t in parse(menus.build_payload(menus.DEFAULT_TREES))}
        leaf_nodes = leaves(trees[0]["items"])
        ids = [n["id"] for n in leaf_nodes]
        self.assertEqual(len(ids), len(EXPECTED_LEAF_IDS))
        self.assertEqual(len(set(ids)), len(EXPECTED_LEAF_IDS), "功能树出现重复叶子")
        self.assertEqual(set(ids), EXPECTED_LEAF_IDS)
        by_id = {n["id"]: n for n in leaf_nodes}
        for leaf_id, node in by_id.items():
            self.assertTrue(node["on"])
            self.assertFalse(node["standard"])
            self.assertEqual(node["function_id"], 1 if leaf_id == 60 else -1)

    def test_other_trees_unchanged(self):
        trees = {t["id"]: t for t in parse(menus.build_payload(menus.DEFAULT_TREES))}
        for tree_id, expected in EXPECTED_OTHER_TREES.items():
            items = trees[tree_id]["items"]
            self.assertEqual([i["id"] for i in items], [i for i, _ in expected])
            self.assertEqual([i["name"] for i in items], [n for _, n in expected])
            self.assertTrue(all("items" not in i for i in items), "tree 1..4 不应有二级菜单")

    def test_payload_roundtrip(self):
        """编码 → 解码 → 再编码必须字节一致，保证客户端逐字段读取不越界。"""
        payload = menus.build_payload(menus.DEFAULT_TREES)
        parsed = parse(payload)
        self.assertEqual(menus.build_payload(parsed), payload)

    def test_payload_matches_client_layout(self):
        """名字走显式字符串分支，function_id == -1 才是本地 dialog。"""
        trees = parse(menus.build_payload(menus.DEFAULT_TREES))
        first = trees[0]["items"][0]
        self.assertFalse(first["standard"])
        self.assertEqual(first["name"], "角色")
        self.assertEqual(first["function_id"], -1)
        self.assertEqual(first["items"][0]["name"], "人物属性")
        self.assertEqual(first["items"][0]["function_id"], -1)

    def test_config_json_matches_defaults(self):
        conf = menus.MenuConfig(menus.CONFIG_PATH)
        self.assertTrue(conf.reload_if_changed())
        self.assertEqual(sorted(int(t["id"]) for t in conf.trees), [0, 1, 2, 3, 4])
        self.assertEqual(conf.trees, menus.DEFAULT_TREES)
        self.assertEqual(conf.payload(), menus.build_payload(menus.DEFAULT_TREES))

    def test_config_rejects_missing_tree(self):
        """缺树 = 客户端 AIOOBE，整份丢弃后必须保留旧表。"""
        with tempfile.TemporaryDirectory() as tmp:
            path = os.path.join(tmp, "menus.json")
            broken = {"trees": [t for t in menus.DEFAULT_TREES if t["id"] != 3]}
            with open(path, "w", encoding="utf-8") as fh:
                json.dump(broken, fh, ensure_ascii=False)
            conf = menus.MenuConfig(path)
            before = conf.trees
            self.assertFalse(conf.reload_if_changed())
            self.assertIs(conf.trees, before)
            parse(conf.payload())

    def test_config_reloads_changed_file(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = os.path.join(tmp, "menus.json")
            trees = [dict(t) for t in menus.DEFAULT_TREES]
            trees[0] = dict(trees[0], items=trees[0]["items"][:1])
            with open(path, "w", encoding="utf-8") as fh:
                json.dump({"trees": trees}, fh, ensure_ascii=False)
            conf = menus.MenuConfig(path)
            self.assertTrue(conf.reload_if_changed())
            self.assertEqual(len(conf.trees[0]["items"]), 1)
            self.assertFalse(conf.reload_if_changed())


if __name__ == "__main__":
    unittest.main()
