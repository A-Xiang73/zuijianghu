"""阶段 2（装备强化/融合/打孔镶嵌/材料提纯/拍卖行）单元测试。"""

from __future__ import annotations

import os
import sys
import tempfile
import unittest

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from core.buffer import Reader, Writer
from core.db import Store
from game.handlers import forge_auction
from zjh.inventory import BAG_DRUG, BAG_MATERIAL, BAG_OUTFIT, item_from_config
from tests.test_p0_features import FakeHandler, FakeServer


class TestP1ForgeAndAuction(unittest.TestCase):
    def setUp(self) -> None:
        self.tmpdir = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmpdir.name, "test.db"))
        self.server = FakeServer(self.store)
        u1 = self.store.login_or_create("f1", "pw")
        u2 = self.store.login_or_create("f2", "pw")
        self.r1 = int(self.store.create_role(u1, "铸剑师", job=0, sex=0)["role_id"])
        self.r2 = int(self.store.create_role(u2, "买家乙", job=1, sex=1)["role_id"])
        self.store.update_vitals(self.r1, grade=15, money=5000)
        self.store.update_vitals(self.r2, grade=15, money=5000)
        self.h1 = FakeHandler(self.server, self.r1)
        self.h2 = FakeHandler(self.server, self.r2)

    def tearDown(self) -> None:
        self.store.close()
        self.tmpdir.cleanup()

    def test_outfit_upgrade_and_fusion(self) -> None:
        eq1 = item_from_config(300011, num=1)
        eq2 = item_from_config(300012, num=1)
        s1, _ = self.store.bag_add(self.r1, BAG_OUTFIT, eq1)
        s2, _ = self.store.bag_add(self.r1, BAG_OUTFIT, eq2)

        # 强化详情 & 强化
        forge_auction.on_outfit_upgrade_detail(self.h1, bytes([0, s1]))
        d = Reader(self.h1.pop_sent(152)[0][1])
        self.assertEqual(d.u8(), 1)
        forge_auction.on_outfit_upgrade(self.h1, bytes([0, s1]))
        u = Reader(self.h1.pop_sent(154)[0][1])
        self.assertEqual(u.i8(), 0)
        self.assertEqual(int(self.h1.bag_item(BAG_OUTFIT, s1)["upgrade"]), 1)

        # 装备融合预览 & 执行
        forge_auction.on_outfit_fusion_preview(self.h1, bytes([s1, s2]))
        self.assertEqual(Reader(self.h1.pop_sent(580)[0][1]).i8(), 1)
        forge_auction.on_outfit_fusion(self.h1, bytes([s1, s2]))
        self.assertEqual(Reader(self.h1.pop_sent(581)[0][1]).i8(), 1)
        self.assertIsNone(self.h1.bag_item(BAG_OUTFIT, s2))

    def test_outfit_mosaic_and_material_purify(self) -> None:
        s_eq, _ = self.store.bag_add(self.r1, BAG_OUTFIT, item_from_config(300011, num=1))
        s_mat, _ = self.store.bag_add(
            self.r1,
            BAG_MATERIAL,
            {"id": 200001, "name": "精炼兽皮", "type": BAG_MATERIAL, "icon": 2001, "num": 5, "price": 30},
        )

        # 镶嵌视图
        forge_auction.on_outfit_mosaic_view(self.h1, bytes([s_eq]))
        mv = Reader(self.h1.pop_sent(605)[0][1])
        self.assertEqual(mv.u8(), 1)
        self.assertEqual(mv.u8(), 3)

        # 打孔 -> 镶嵌 -> 取下
        forge_auction.on_outfit_mosaic(self.h1, bytes([s_eq, 0, 0, 0, 1]))
        self.assertEqual(Reader(self.h1.pop_sent(606)[0][1]).i8(), 1)
        forge_auction.on_outfit_mosaic(self.h1, bytes([s_eq, 0, 1, s_mat, 1]))
        self.assertEqual(Reader(self.h1.pop_sent(606)[0][1]).i8(), 1)
        self.assertEqual(self.h1.bag_item(BAG_OUTFIT, s_eq)["holes"][0]["state"], 2)
        forge_auction.on_outfit_mosaic(self.h1, bytes([s_eq, 0, 2, 0, 1]))
        self.assertEqual(Reader(self.h1.pop_sent(606)[0][1]).i8(), 1)
        self.assertEqual(self.h1.bag_item(BAG_OUTFIT, s_eq)["holes"][0]["state"], 1)

        # 材料提纯视图 & 合成
        forge_auction.on_material_purify_view(self.h1, bytes([s_mat]))
        self.assertEqual(Reader(self.h1.pop_sent(607)[0][1]).u8(), 1)
        forge_auction.on_material_purify_confirm(self.h1, bytes([s_mat, 1, 0]))
        self.assertEqual(Reader(self.h1.pop_sent(608)[0][1]).i8(), 1)

    def test_auction_sale_list_buy_and_unsale(self) -> None:
        s1, _ = self.store.bag_add(self.r1, BAG_DRUG, item_from_config(100001, num=2))
        s2, _ = self.store.bag_add(self.r1, BAG_DRUG, item_from_config(100002, num=1))

        # 上架 2 件
        forge_auction.on_auction_sale(self.h1, Writer().u8(BAG_DRUG).u8(s1).u8(2).i32(100).i32(300).data())
        self.assertEqual(Reader(self.h1.pop_sent(233)[0][1]).u8(), 1)
        forge_auction.on_auction_sale(self.h1, Writer().u8(BAG_DRUG).u8(s2).u8(1).i32(50).i32(150).data())
        self.assertEqual(Reader(self.h1.pop_sent(233)[0][1]).u8(), 1)

        # 查列表
        forge_auction.on_auction_list(self.h2, b"\x00")
        al = Reader(self.h2.pop_sent(229)[0][1])
        _mp = al.u8()
        self.assertEqual(al.u8(), 2)
        aucs = self.store.list_auctions()
        auc_buy_id = aucs[0]["auction_id"]
        auc_cancel_id = aucs[1]["auction_id"]

        # h2 一口价购买 -> 扣款，卖家收到货款邮件
        forge_auction.on_auction_buy(self.h2, Writer().i32(auc_buy_id).data())
        br = Reader(self.h2.pop_sent(232)[0][1])
        self.assertEqual(br.u8(), 1)
        self.assertEqual(len(self.store.mails(self.r1)), 1)

        # h1 撤销另一件拍卖 -> 物品退回背包
        forge_auction.on_auction_unsale(self.h1, Writer().i32(auc_cancel_id).data())
        self.assertEqual(Reader(self.h1.pop_sent(234)[0][1]).u8(), 1)
        self.assertEqual(self.store.auction_count(), 0)


if __name__ == "__main__":
    unittest.main()
