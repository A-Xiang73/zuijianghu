"""阶段 6（帮派跑商/城战/比武押注/多货币/元宝复活/改名服务）单元测试。"""

from __future__ import annotations

import os
import sys
import tempfile
import unittest

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from core.buffer import Reader, Writer
from core.db import Store
from game.handlers import arena_ops, org_bonds
from game.router import COMMANDS
from game.server import GameHandler
from tests.test_p0_features import FakeHandler, FakeServer


class TestP2ArenaOps(unittest.TestCase):
    def setUp(self) -> None:
        self.tmpdir = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmpdir.name, "test.db"))
        self.server = FakeServer(self.store)
        u1 = self.store.login_or_create("a1", "pw")
        self.r1 = int(self.store.create_role(u1, "战神甲", job=0, sex=0)["role_id"])
        self.store.update_vitals(self.r1, grade=30, money=5000, hp=0, unbind_gold=500)
        self.h1 = FakeHandler(self.server, self.r1)

    def tearDown(self) -> None:
        self.store.close()
        self.tmpdir.cleanup()

    def test_every_registered_router_method_exists_on_game_handler(self) -> None:
        """确保 router.py 中的每一条命令都在 GameHandler 上有对应方法，零悬空路由。"""
        for cmd, name in COMMANDS.items():
            self.assertTrue(
                hasattr(GameHandler, name),
                f"router.py cmd={cmd} -> {name} missing on GameHandler",
            )

    def test_gang_business_cwar_contest_charge_relive_and_rename(self) -> None:
        org_bonds.on_clan_new(self.h1, Writer().string("铁血家族").data())
        org_bonds.on_gang_new(self.h1, Writer().string("铁血帮").string("铁").data())
        self.h1.pop_sent()

        # 跑商
        arena_ops.on_gang_business_list(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(540)[0][1]).u8(), 1)
        arena_ops.on_gang_business_change(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(541)[0][1]).u8(), 1)
        arena_ops.on_gang_business_info(self.h1, b"")
        self.assertEqual(len(self.h1.pop_sent(543)), 1)

        # 城战指挥 & 比武押注
        arena_ops.on_cwar_captain(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(557)[0][1]).u8(), 1)
        arena_ops.on_contest_board(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(597)[0][1]).u8(), 1)
        arena_ops.on_contest_bet(self.h1, Writer().i32(self.r1).i32(200).data())
        self.assertEqual(Reader(self.h1.pop_sent(598)[0][1]).u8(), 1)

        # 充值 & 元宝原地复活
        arena_ops.on_skymoney_charge(self.h1, Writer().i32(100).data())
        self.assertEqual(Reader(self.h1.pop_sent(289)[0][1]).u8(), 1)
        self.assertEqual(int(self.store.role(self.r1)["unbind_gold"]), 600)

        arena_ops.on_relive_by_yuanbao(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(328)[0][1]).u8(), 1)
        role_after = self.store.role(self.r1)
        self.assertEqual(int(role_after["hp"]), int(role_after["max_hp"]))
        self.assertEqual(int(role_after["unbind_gold"]), 590)

        # 角色/帮派/家族改名
        arena_ops.on_rename_role(self.h1, Writer().string("独孤求败").data())
        self.assertEqual(Reader(self.h1.pop_sent(356)[0][1]).u8(), 1)
        self.assertEqual(str(self.store.role(self.r1)["name"]), "独孤求败")

        arena_ops.on_rename_gang(self.h1, Writer().string("至尊盟").data())
        self.assertEqual(Reader(self.h1.pop_sent(357)[0][1]).u8(), 1)
        self.assertEqual(str(self.store.role_gang(self.r1)["name"]), "至尊盟")

        arena_ops.on_rename_clan(self.h1, Writer().string("独孤世家").data())
        self.assertEqual(Reader(self.h1.pop_sent(443)[0][1]).u8(), 1)
        self.assertEqual(str(self.store.role_clan(self.r1)["name"]), "独孤世家")


if __name__ == "__main__":
    unittest.main()
