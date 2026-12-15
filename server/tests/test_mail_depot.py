"""T3 邮件与个人仓库协议全覆盖单测：Cmd 209~215、436 与 Cmd 78~81。"""

from __future__ import annotations

import os
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
BASE = os.path.dirname(HERE)
sys.path.insert(0, BASE)

from core.buffer import Reader, Writer  # noqa: E402
from core.db import Store  # noqa: E402
from game import router  # noqa: E402
from game.handlers import progression, social  # noqa: E402
from game.server import GameHandler  # noqa: E402
from tests.test_p0_features import FakeHandler, FakeServer  # noqa: E402
from zjh import inventory as zinv  # noqa: E402


class TestMailAndDepotProtocols(unittest.TestCase):
    def setUp(self) -> None:
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        self.server = FakeServer(self.store)
        u1 = self.store.login_or_create("mail_a", "pw")
        u2 = self.store.login_or_create("mail_b", "pw")
        self.rid_a = int(self.store.create_role(u1, "寄信大侠", job=0, sex=0)["role_id"])
        self.rid_b = int(self.store.create_role(u2, "收信少侠", job=1, sex=1)["role_id"])
        self.store.update_vitals(self.rid_a, money=2000)
        self.store.update_vitals(self.rid_b, money=100)
        self.ha = FakeHandler(self.server, self.rid_a, scene_id=1001, x=300, y=300)
        self.hb = FakeHandler(self.server, self.rid_b, scene_id=1001, x=320, y=300)

    def tearDown(self) -> None:
        self.store.close()
        self.tmp.cleanup()

    def test_mail_and_depot_cmds_registered_and_bound(self) -> None:
        for cid in (78, 79, 80, 81, 209, 210, 211, 212, 213, 214, 215, 436):
            self.assertIn(cid, router.COMMANDS, f"Cmd {cid} missing in router.COMMANDS")
            method_name = router.COMMANDS[cid]
            self.assertTrue(
                hasattr(GameHandler, method_name),
                f"GameHandler missing {method_name} for Cmd {cid}",
            )

    def test_mail_send_read_attach_lock_delete_lifecycle(self) -> None:
        # 准备附件：给寄信大侠 3 个金创药
        drug = zinv.item_from_config(100001, 3)
        slot, _ = self.store.bag_add(self.rid_a, zinv.BAG_DRUG, drug)

        # 1. Cmd 211: 寄信（附带 2 个金创药 + 500 银两）
        req = (
            Writer()
            .string("收信少侠")
            .string("江湖补给")
            .string("拿去防身")
            .u8(1)
            .u8(slot)
            .u8(zinv.BAG_DRUG)
            .i16(2)
            .i32(500)
            .u8(0)
            .data()
        )
        social.on_email_write(self.ha, req)
        r211 = Reader(self.ha.pop_sent(211)[0][1])
        self.assertEqual(r211.u8(), 1)
        self.assertIn("成功", r211.string())
        # 寄信方银两与背包已扣除
        self.assertEqual(int(self.store.role(self.rid_a)["money"]), 1500)
        self.assertEqual(int(self.ha.bag_item(zinv.BAG_DRUG, slot)["num"]), 1)
        # 在线收件人立刻收到 Cmd 215 空载荷红点
        p215 = self.hb.pop_sent(215)
        self.assertEqual(len(p215), 1)
        self.assertEqual(p215[0][1], b"")

        # 2. Cmd 215: 主动查询新邮件红点（有未读 -> 下发 215）
        social.on_email_hadnew(self.hb, b"")
        self.assertEqual(len(self.hb.pop_sent(215)), 1)

        # 3. Cmd 209: 收件箱列表
        social.on_email_receive(self.hb, b"")
        r209 = Reader(self.hb.pop_sent(209)[0][1])
        self.assertEqual(r209.i16(), 1)
        mail_id = r209.i32()
        self.assertEqual(r209.u8(), 1)  # has_attach -> color=1
        self.assertEqual(r209.string(), "江湖补给")
        _time_str = r209.string()
        self.assertEqual((r209.u8(), r209.u8()), (0, 0))  # unlocked, unread

        # 4. Cmd 210: 读信（标记已读并下发附件与银两）
        social.on_email_read(self.hb, Writer().i32(mail_id).data())
        r210 = Reader(self.hb.pop_sent(210)[0][1])
        self.assertEqual(r210.u8(), 1)
        self.assertEqual(r210.string(), "寄信大侠")
        self.assertEqual(r210.string(), "拿去防身")
        self.assertEqual(r210.u8(), 1)  # has_attach
        self.assertEqual(r210.u8(), 1)  # 1 件附件物品

        # 读完后再查 Cmd 215，不应再下发红点
        social.on_email_hadnew(self.hb, b"")
        self.assertEqual(len(self.hb.pop_sent(215)), 0)

        # 5. Cmd 436: 一键领取全部附件与银两 (grid_idx = -1)
        social.on_email_attach_receive(self.hb, Writer().i32(mail_id).i8(-1).data())
        r436 = Reader(self.hb.pop_sent(436)[0][1])
        self.assertEqual((r436.u8(), r436.i8()), (1, -1))
        self.assertEqual(int(self.store.role(self.rid_b)["money"]), 600)
        # 重复领取被拦截
        social.on_email_attach_receive(self.hb, Writer().i32(mail_id).i8(-1).data())
        self.assertEqual(Reader(self.hb.pop_sent(436)[0][1]).u8(), 0)

        # 6. Cmd 212: 锁定邮件 -> Cmd 213 删除应失败；解锁后再删成功
        social.on_email_lock(self.hb, Writer().i32(mail_id).data())
        r212 = Reader(self.hb.pop_sent(212)[0][1])
        self.assertEqual(r212.u8(), 1)
        self.assertIn("锁定", r212.string())

        social.on_email_delete(self.hb, Writer().u8(1).i32(mail_id).data())
        self.assertEqual(Reader(self.hb.pop_sent(213)[0][1]).u8(), 0)

        social.on_email_lock(self.hb, Writer().i32(mail_id).data())
        self.assertEqual(Reader(self.hb.pop_sent(212)[0][1]).u8(), 1)

        social.on_email_delete(self.hb, Writer().u8(1).i32(mail_id).data())
        self.assertEqual(Reader(self.hb.pop_sent(213)[0][1]).u8(), 1)

    def test_mail_service_cmd214_and_money_only_attach(self) -> None:
        # Cmd 214: 客服信箱投递回执 + 红点
        social.on_email_service(self.ha, Writer().string("请问轻功怎么学？").data())
        r214 = Reader(self.ha.pop_sent(214)[0][1])
        self.assertEqual(r214.u8(), 1)
        self.assertEqual(len(self.ha.pop_sent(215)), 1)
        mails = self.store.mails(self.rid_a)
        self.assertEqual(len(mails), 1)
        self.assertEqual(mails[0]["title"], "客服回执")

        # Cmd 436 仅领取附件银两 (grid_idx = 120)
        mid = self.store.send_mail(
            self.rid_b, 0, "系统", "银两补偿", "请查收", attachments=[], attach_money=350
        )
        social.on_email_attach_receive(
            self.hb, Writer().i32(mid).i8(social.ATTACH_MONEY_GRID).data()
        )
        r436 = Reader(self.hb.pop_sent(436)[0][1])
        self.assertEqual((r436.u8(), r436.i8(), r436.u8()), (1, social.ATTACH_MONEY_GRID, 0))
        self.assertIn("350", r436.string())
        self.assertEqual(int(self.store.role(self.rid_b)["money"]), 450)

    def test_depot_list_putin_getout_delete(self) -> None:
        # 放 2 件物品进背包：1 个药品 + 1 个材料
        drug = zinv.item_from_config(100001, 5)
        mat = zinv.item_from_config(200001, 2)
        s_drug, _ = self.store.bag_add(self.rid_a, zinv.BAG_DRUG, drug)
        s_mat, _ = self.store.bag_add(self.rid_a, zinv.BAG_MATERIAL, mat)

        # 1. Cmd 78: 初始空仓库
        progression.on_depot_list(self.ha, b"")
        r78_0 = Reader(self.ha.pop_sent(78)[0][1])
        self.assertEqual((r78_0.u8(), r78_0.u8()), (progression.MAX_DEPOT_SLOTS, 0))

        # 2. Cmd 79: 存入药品与材料
        progression.on_depot_putin(self.ha, bytes([zinv.BAG_DRUG, 1, s_drug]))
        r79 = Reader(self.ha.pop_sent(79)[0][1])
        self.assertEqual((r79.u8(), r79.u8()), (1, 1))
        dslot_drug = r79.u8()
        self.assertEqual((r79.u8(), r79.u8()), (s_drug, 5))
        self.assertIsNone(self.ha.bag_item(zinv.BAG_DRUG, s_drug))

        progression.on_depot_putin(self.ha, bytes([zinv.BAG_MATERIAL, 1, s_mat]))
        r79_2 = Reader(self.ha.pop_sent(79)[0][1])
        self.assertEqual((r79_2.u8(), r79_2.u8()), (1, 1))
        dslot_mat = r79_2.u8()

        # 3. Cmd 78: 仓库列表应为 2 件
        progression.on_depot_list(self.ha, b"")
        r78_1 = Reader(self.ha.pop_sent(78)[0][1])
        self.assertEqual((r78_1.u8(), r78_1.u8()), (progression.MAX_DEPOT_SLOTS, 2))

        # 4. Cmd 80: 取出药品回背包
        progression.on_depot_getout(self.ha, bytes([1, dslot_drug]))
        r80 = Reader(self.ha.pop_sent(80)[0][1])
        self.assertEqual((r80.u8(), r80.u8()), (1, 1))
        new_bslot = r80.u8()
        self.assertEqual((r80.u8(), r80.u8()), (dslot_drug, 5))
        self.assertIsNotNone(self.ha.bag_item(zinv.BAG_DRUG, new_bslot))

        # 5. Cmd 81: 删除仓库中的材料
        progression.on_depot_delete(self.ha, bytes([1, 1, dslot_mat]))
        r81 = Reader(self.ha.pop_sent(81)[0][1])
        self.assertEqual((r81.u8(), r81.u8()), (1, 0))
        self.assertEqual(len(self.store.depot_items(self.rid_a)), 0)


if __name__ == "__main__":
    unittest.main()
