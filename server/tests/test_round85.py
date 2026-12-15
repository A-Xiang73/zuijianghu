"""第 85 轮回归：属性详情、商城菜单 id、怪物模型段位。"""

from __future__ import annotations

import json
import os
import sys
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))

from core.buffer import Reader  # noqa: E402
from game.handlers import activity, scene_move  # noqa: E402
from game.router import resolve  # noqa: E402
from game.server import GameHandler  # noqa: E402

CONF = os.path.join(os.path.dirname(HERE), "config")


class FakeHandler:
    def __init__(self) -> None:
        self.sent: list[tuple[int, bytes]] = []
        self.role_id = 1

    def send(self, cmd: int, payload: bytes) -> None:
        self.sent.append((int(cmd), payload))


class TestAttrDesc(unittest.TestCase):
    def test_game_handler_exposes_337_delegate(self):
        # 只测 scene_move.on_attr_desc 会漏掉 router → GameHandler 这一层；
        # 之前正是这里缺委托导致 Cmd 337 抛 AttributeError 不回包。
        self.assertIs(resolve(GameHandler, 337), GameHandler.on_attr_desc)

    def test_dispatch_337_end_to_end(self):
        class Stub:
            on_attr_desc = GameHandler.on_attr_desc

            def __init__(self):
                self.sent = []
                self.role_id = 1

            def send(self, cmd, payload=b""):
                self.sent.append((cmd, payload))

        h = Stub()
        GameHandler.dispatch(h, 337, b"\x00\x00")
        self.assertEqual(h.sent[0][0], 337)
        self.assertEqual(Reader(h.sent[0][1]).u8(), 1)

    def test_returns_result_byte_and_text(self):
        h = FakeHandler()
        scene_move.on_attr_desc(h, b"\x00\x00")
        self.assertEqual(h.sent[0][0], 337)
        r = Reader(h.sent[0][1])
        self.assertEqual(r.u8(), 1)
        self.assertIn("气血", r.string())

    def test_unknown_index_still_returns_text(self):
        h = FakeHandler()
        scene_move.on_attr_desc(h, b"\x01\x63")
        r = Reader(h.sent[0][1])
        self.assertEqual(r.u8(), 1)
        self.assertTrue(r.string())


class TestShopMenu(unittest.TestCase):
    def test_menu_ids_fit_in_one_byte(self):
        # 一级菜单 8 项，文案控制在 <=4 字避免客户端四列图标网格文字重叠。
        expected = [
            ("装备材料", 0, 0, ["强化道具", "打孔符", "宝石"]),
            ("坐骑时装", 0xFF, 24, []),
            ("其他道具", 0xFF, 25, []),
            ("道具装备", 0, 0, ["装备", "打造材料"]),
            ("礼金商店", 0xFF, 2, []),
            ("积分商店", 0xFF, 26, []),
            ("充值中心", 0xFF, 5, []),
            ("绑元商店", 0xFF, 50, []),
        ]
        payload = activity.goods_pay_menu_payload()
        r = Reader(payload)
        self.assertEqual(r.u8(), len(activity.SHOP_MENU))
        self.assertEqual(len(expected), len(activity.SHOP_MENU))
        for name, next_flag, menu_id, children in expected:
            self.assertLessEqual(len(name), 4, f"商城一级菜单名过长易重叠: {name}")
            self.assertEqual(r.string(), name)
            self.assertEqual(r.u8(), next_flag)
            self.assertEqual(r.i32(), menu_id)
            self.assertEqual(r.u8(), len(children))
            for child in children:
                self.assertLessEqual(len(child), 4, f"商城二级菜单名过长易重叠: {child}")
                self.assertEqual(r.string(), child)
                self.assertLessEqual(r.i32(), 255, "二级菜单 id 也是 byte")
        for menu_id, name in activity.SHOP_MENU:
            self.assertLessEqual(menu_id, 255, "客户端 MenuLv1Id 是 byte[]")
            self.assertTrue(name)
        self.assertEqual(r.string(), "0")
        self.assertEqual(r.remaining(), 0)

    def test_menu_id_maps_to_real_goods(self):
        # 原服 174 每种菜单的首个商品（PayGoodsMenuId 为键）
        self.assertEqual(activity.SHOP_MENU_TO_GOODS[1], 900321)      # 装备材料道具
        self.assertEqual(activity.SHOP_MENU_TO_GOODS[2], 900451)      # 礼金商店
        self.assertEqual(activity.SHOP_MENU_TO_GOODS[26], 1500003177)  # 积分商店
        self.assertEqual(activity.SHOP_MENU_TO_GOODS[50], 900104)     # 绑定元宝商店
        self.assertEqual(activity.SHOP_MENU_TO_GOODS[24], 901004)     # 坐骑时装
        # 每个上架 goods_id 都必须能在 items.json 里查到，否则客户端买到空包
        with open(os.path.join(CONF, "items.json"), encoding="utf-8") as fh:
            items = json.load(fh)
        missing = sorted(gid for gid in activity.SHOP_ITEM_IDS if str(gid) not in items)
        self.assertEqual(missing, [])
        # 原服 379 条 + 商城装备/消耗品补齐后共 460 条上架记录 -> 218 个唯一 id
        self.assertGreaterEqual(sum(len(v) for v in activity.SHOP_MENU_ITEMS.values()), 460)
        self.assertGreaterEqual(len(activity.SHOP_ITEM_IDS), 218)


class TestMonsterModels(unittest.TestCase):
    def test_no_world_monster_uses_portrait_ids(self):
        with open(os.path.join(CONF, "monsters.json"), encoding="utf-8") as fh:
            data = json.load(fh)
        rows = data["templates"] + data["extra_templates"]
        # 原服实测怪的 objId 是头像位（4xxx），客户端实际渲染用 imgs（6xxx/2xxxx）；
        # 只校验本地编造的模板怪仍使用全身模型。
        rows = [r for r in rows if not str(r.get("source", "")).startswith("live")]
        bad = [(r["name"], r["obj_id"]) for r in rows if int(r["obj_id"]) < 24000]
        self.assertEqual(bad, [], "4xxx 是头像/徽记，不能当世界怪物模型")

    def test_every_model_file_exists(self):
        obj_dir = os.path.join(
            os.path.dirname(os.path.dirname(HERE)), "work", "res", "resources", "data", "obj"
        )
        if not os.path.isdir(obj_dir):
            self.skipTest("资源目录不存在")
        with open(os.path.join(CONF, "monsters.json"), encoding="utf-8") as fh:
            data = json.load(fh)
        for row in data["templates"] + data["extra_templates"]:
            self.assertTrue(
                os.path.isfile(os.path.join(obj_dir, f"{row['obj_id']}.obj")),
                f"{row['name']} 的模型 {row['obj_id']} 不存在",
            )


if __name__ == "__main__":
    unittest.main()
