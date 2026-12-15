"""阶段 3（家族 / 帮派 / 帮聊族聊 / 结婚 / 师徒 / 结义）单元测试。"""

from __future__ import annotations

import os
import sys
import tempfile
import unittest

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from core.buffer import Reader, Writer
from core.db import Store
from game.handlers import activity, org_bonds
from tests.test_p0_features import FakeHandler, FakeServer


class TestP1OrgAndBonds(unittest.TestCase):
    def setUp(self) -> None:
        self.tmpdir = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmpdir.name, "test.db"))
        self.server = FakeServer(self.store)
        u1 = self.store.login_or_create("g1", "pw")
        u2 = self.store.login_or_create("g2", "pw")
        self.r1 = int(self.store.create_role(u1, "帮主甲", job=0, sex=0)["role_id"])
        self.r2 = int(self.store.create_role(u2, "少侠乙", job=2, sex=1)["role_id"])
        self.store.update_vitals(self.r1, grade=20, money=10000)
        self.store.update_vitals(self.r2, grade=10, money=5000)
        self.h1 = FakeHandler(self.server, self.r1)
        self.h2 = FakeHandler(self.server, self.r2)

    def tearDown(self) -> None:
        self.store.close()
        self.tmpdir.cleanup()

    def test_clan_lifecycle_and_chat(self) -> None:
        # 建族 -> 邀请 -> 接受 -> 查成员/信息 -> 族聊 -> 升职 -> 升级 -> 退族 -> 解散
        org_bonds.on_clan_new(self.h1, Writer().string("慕容世家").data())
        cr = Reader(self.h1.pop_sent(370)[0][1])
        self.assertEqual(cr.u8(), 1)
        cid = cr.i32()
        self.assertEqual(cr.string(), "慕容世家")

        org_bonds.on_clan_invite(self.h1, Writer().string("少侠乙").data())
        self.assertEqual(Reader(self.h1.pop_sent(371)[0][1]).u8(), 1)
        self.assertEqual(len(self.h2.pop_sent(372)), 1)

        org_bonds.on_clan_accept(self.h2, Writer().u8(1).i32(self.r1).i32(cid).data())
        self.assertEqual(Reader(self.h2.pop_sent(372)[0][1]).u8(), 1)

        # 族聊（频道 3）
        activity.on_chat(self.h1, Writer().u8(3).i32(0).string("家族集合").data())
        self.assertIn("家族集合".encode("utf-8"), self.h1.pop_sent(160)[0][1])
        self.assertIn("家族集合".encode("utf-8"), self.h2.pop_sent(160)[0][1])

        org_bonds.on_clan_member_list(self.h1, b"\x00")
        self.assertEqual(Reader(self.h1.pop_sent(373)[0][1]).u8(), 2)
        org_bonds.on_clan_info(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(381)[0][1]).u8(), 1)
        org_bonds.on_clan_level_up(self.h1, b"\x01")
        self.assertEqual(Reader(self.h1.pop_sent(387)[0][1]).u8(), 1)

        org_bonds.on_clan_unchain(self.h2, b"")
        self.assertEqual(Reader(self.h2.pop_sent(377)[0][1]).u8(), 1)
        org_bonds.on_clan_dismiss(self.h1, b"\x01")
        dr = Reader(self.h1.pop_sent(375)[0][1])
        self.assertEqual((dr.u8(), dr.u8()), (1, 1))

    def test_gang_lifecycle_and_chat(self) -> None:
        org_bonds.on_gang_new(self.h1, Writer().string("天下会").string("天").data())
        gr = Reader(self.h1.pop_sent(96)[0][1])
        self.assertEqual(gr.u8(), 1)
        gid = gr.i32()

        org_bonds.on_gang_invite(self.h1, Writer().u8(0).string("少侠乙").data())
        self.assertEqual(Reader(self.h1.pop_sent(97)[0][1]).u8(), 1)
        self.assertEqual(len(self.h2.pop_sent(98)), 1)

        org_bonds.on_gang_accept(self.h2, Writer().u8(1).i32(self.r1).i32(gid).data())
        self.assertEqual(Reader(self.h2.pop_sent(98)[0][1]).u8(), 1)

        # 帮聊（频道 4）
        activity.on_chat(self.h1, Writer().u8(4).i32(0).string("帮战备战").data())
        self.assertIn("帮战备战".encode("utf-8"), self.h1.pop_sent(160)[0][1])
        self.assertIn("帮战备战".encode("utf-8"), self.h2.pop_sent(160)[0][1])

        org_bonds.on_gang_member_list(self.h1, b"\x00")
        self.assertEqual(Reader(self.h1.pop_sent(537)[0][1]).u8(), 2)
        org_bonds.on_gang_build(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(107)[0][1]).u8(), 1)
        org_bonds.on_gang_level_up(self.h1, b"\x01")
        self.assertEqual(Reader(self.h1.pop_sent(226)[0][1]).u8(), 1)

        org_bonds.on_gang_unchain(self.h2, b"")
        self.assertEqual(Reader(self.h2.pop_sent(105)[0][1]).u8(), 1)
        org_bonds.on_gang_dismiss(self.h1, b"\x01")
        dr = Reader(self.h1.pop_sent(103)[0][1])
        self.assertEqual((dr.u8(), dr.u8()), (1, 1))

    def test_marry_teacher_and_sworn(self) -> None:
        # 结婚 -> 离婚
        org_bonds.on_marry_check(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(189)[0][1]).u8(), 1)
        org_bonds.on_marry_invite(self.h1, Writer().string("少侠乙").data())
        self.assertEqual(Reader(self.h1.pop_sent(190)[0][1]).u8(), 1)
        self.assertEqual(len(self.h2.pop_sent(190)), 1)
        org_bonds.on_marry_accept(self.h2, Writer().u8(1).i32(self.r1).data())
        self.assertEqual(Reader(self.h1.pop_sent(191)[0][1]).u8(), 1)
        self.assertEqual(Reader(self.h2.pop_sent(191)[0][1]).u8(), 1)
        org_bonds.on_marry_unchain(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(192)[0][1]).u8(), 1)

        # 师徒
        org_bonds.on_teacher_invite(self.h1, Writer().string("少侠乙").data())
        self.assertEqual(Reader(self.h1.pop_sent(194)[0][1]).u8(), 1)
        org_bonds.on_teacher_accept(self.h2, Writer().u8(1).i32(self.r1).data())
        self.assertEqual(Reader(self.h2.pop_sent(195)[0][1]).u8(), 1)
        org_bonds.on_teacher_unchain(self.h2, Writer().i32(self.r1).data())
        self.assertEqual(Reader(self.h2.pop_sent(196)[0][1]).u8(), 1)

        # 结义
        org_bonds.on_sworn_brother(self.h1, Writer().i32(self.r2).string("江湖双杰").data())
        self.assertEqual(Reader(self.h1.pop_sent(183)[0][1]).u8(), 1)


if __name__ == "__main__":
    unittest.main()
