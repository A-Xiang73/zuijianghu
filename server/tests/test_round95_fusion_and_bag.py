"""第九轮回归：装备熔炼 579/580/581、宝物使用 207、商城 175 货币、整理 641。"""

from __future__ import annotations

import os
import struct
import sys
import tempfile
import unittest

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from core.buffer import Reader
from core.db import Store
from game import router
from game.handlers import activity, forge_auction, inventory
from zjh.inventory import BAG_MISC, BAG_OUTFIT, item_from_config
from tests.test_p0_features import FakeHandler, FakeServer


class TestFusionAndBagFixes(unittest.TestCase):
    def setUp(self) -> None:
        self.tmpdir = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmpdir.name, "test.db"))
        self.server = FakeServer(self.store)
        uid = self.store.login_or_create("r95", "pw")
        self.rid = int(self.store.create_role(uid, "熔炼师", job=0, sex=0)["role_id"])
        self.store.update_vitals(self.rid, grade=30, money=10000, unbind_gold=1000)
        self.h = FakeHandler(self.server, self.rid)

    def tearDown(self) -> None:
        self.store.close()
        self.tmpdir.cleanup()

    def test_routes_registered(self) -> None:
        self.assertEqual(router.COMMANDS.get(579), "on_outfit_fusion_chooselist")
        self.assertEqual(router.COMMANDS.get(580), "on_outfit_fusion_preview")
        self.assertEqual(router.COMMANDS.get(581), "on_outfit_fusion")
        self.assertEqual(router.COMMANDS.get(641), "on_goods_sort")

    def test_fusion_choose_preview_execute(self) -> None:
        s1, _ = self.store.bag_add(self.rid, BAG_OUTFIT, item_from_config(300011, num=1))
        s2, _ = self.store.bag_add(self.rid, BAG_OUTFIT, item_from_config(300122, num=1))

        # 579：祭品列表里应有另一把武器
        forge_auction.on_outfit_fusion_chooselist(self.h, bytes([0, s1]))
        r = Reader(self.h.pop_sent(579)[0][1])
        self.assertEqual(r.u8(), 1)
        self.assertTrue(r.string())
        n = r.u8()
        self.assertEqual(n, 1)
        self.assertEqual(r.u8(), s2)

        # 580：读满 3 字节，回包带 smeltOperationId
        forge_auction.on_outfit_fusion_preview(self.h, bytes([s1, s2, 1]))
        r = Reader(self.h.pop_sent(580)[0][1])
        self.assertEqual(r.u8(), 1)
        self.assertEqual(r.u8(), 1)
        r.string()
        r.u8()
        r.i32()
        r.u8()
        self.assertEqual(r.u8(), 0)
        op_id = r.i64()
        self.assertGreater(op_id, 0)
        self.assertEqual(int(self.h.fusion_op_id), op_id)

        # 581：bool + long，回包尾部必须回同一个 id
        money_before = int(self.store.role(self.rid)["money"])
        atk_before = int(self.h.bag_item(BAG_OUTFIT, s1)["attack"])
        payload = struct.pack(">BB?q", s1, s2, True, op_id)
        forge_auction.on_outfit_fusion(self.h, payload)
        r = Reader(self.h.pop_sent(581)[0][1])
        self.assertEqual(r.u8(), 1)
        r.string()
        self.assertEqual(r.i64(), op_id)
        self.assertIsNone(self.h.bag_item(BAG_OUTFIT, s2))
        self.assertGreater(int(self.h.bag_item(BAG_OUTFIT, s1)["attack"]), atk_before)
        self.assertEqual(int(self.store.role(self.rid)["money"]), money_before - 200)

    def test_fusion_rejects_wrong_operation_id(self) -> None:
        s1, _ = self.store.bag_add(self.rid, BAG_OUTFIT, item_from_config(300011, num=1))
        s2, _ = self.store.bag_add(self.rid, BAG_OUTFIT, item_from_config(300122, num=1))
        forge_auction.on_outfit_fusion_preview(self.h, bytes([s1, s2, 1]))
        self.h.pop_sent(580)
        forge_auction.on_outfit_fusion(self.h, struct.pack(">BB?q", s1, s2, True, 12345))
        r = Reader(self.h.pop_sent(581)[0][1])
        self.assertEqual(r.u8(), 0)
        self.assertTrue(r.string())
        self.assertIsNotNone(self.h.bag_item(BAG_OUTFIT, s2))

    def test_use_misc_stacked_item_no_attribute_error(self) -> None:
        slot, _ = self.store.bag_add(
            self.rid,
            BAG_MISC,
            {"id": 990001, "name": "绝版称号·剑客", "type": BAG_MISC, "icon": 1, "num": 2},
        )
        payload = struct.pack(">BiBBi", 4, 990001, slot, 1, 990001)
        inventory.on_use_misc(self.h, payload)
        r = Reader(self.h.pop_sent(207)[0][1])
        self.assertEqual(r.u8(), 1)
        self.assertEqual(r.u8(), 1)      # funcRemoveGoods cnt
        self.assertEqual(r.u8(), BAG_MISC)
        self.assertEqual(r.u8(), slot)
        self.assertEqual(r.u8(), 1)      # 剩余 1
        self.assertEqual(int(self.h.bag_item(BAG_MISC, slot)["num"]), 1)

    def test_goods_pay_gold_refreshes_gold_balance(self) -> None:
        # 20 号菜单 900104 一级升级符 50 元宝（原服定价）
        payload = struct.pack(">iii", 1, 900104, 20)
        activity.on_goods_pay(self.h, payload)
        r = Reader(self.h.pop_sent(175)[0][1])
        self.assertTrue(r.string())      # 提示
        self.assertEqual(r.u8(), 1)      # 刷新块
        self.assertEqual(r.u8(), 1)      # numDisc
        self.assertEqual(r.i8(), 2)      # 元宝
        self.assertEqual(r.i64(), 950)   # 1000 - 50
        self.assertEqual(r.string(), "元宝")
        r.i16()
        self.assertEqual(r.u8(), 0)
        self.assertEqual(r.i32(), 0x42594231)
        self.assertEqual(r.u8(), 1)
        r.i64()
        r.i64()
        self.assertEqual(r.u8(), 0)
        self.assertEqual(int(self.store.role(self.rid)["unbind_gold"]), 950)

    def test_goods_sort_persists_order(self) -> None:
        ids = [300122, 300011, 300012]
        for gid in ids:
            self.store.bag_add(self.rid, BAG_OUTFIT, item_from_config(gid, num=1))
        before = {s: int(it["id"]) for s, it in self.store.bag_entries(self.rid, BAG_OUTFIT)}
        inventory.on_goods_sort(self.h, bytes([BAG_OUTFIT]))
        r = Reader(self.h.pop_sent(641)[0][1])
        self.assertEqual(r.u8(), 1)
        self.assertEqual(r.u8(), BAG_OUTFIT)
        n = r.u8()
        self.assertEqual(n, len(before))
        sent_slots = [r.u8() for _ in range(n)]
        self.assertEqual(sorted(sent_slots), sorted(before))
        self.assertEqual(r.string(), "整理完成")
        after = [int(it["id"]) for _s, it in self.store.bag_entries(self.rid, BAG_OUTFIT)]
        self.assertEqual(after, sorted(before[s] for s in sent_slots))


if __name__ == "__main__":
    unittest.main()
