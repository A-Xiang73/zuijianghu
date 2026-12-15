"""核心玩法深化测试：PvP/切磋结算、Buff 生效与过期、副本真实进出通关、4 个逐字节对齐养成协议。"""

from __future__ import annotations

import os
import sys
import tempfile
import unittest

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from core.buffer import Reader, Writer
from core.db import Store
from game.handlers import combat, cultivation, daily_events, multiplayer
from game.world.buff_manager import BuffManager
from tests.test_p0_features import FakeHandler, FakeServer


def _skill_req(target_id: int, target_type: int, skill_id: int = 0) -> bytes:
    w = Writer()
    w.i32(int(target_id))
    w.u8(int(target_type))
    w.i16(200); w.i16(200)
    w.u8(1)
    w.u8(9)
    w.u8(2)
    w.i16(int(skill_id))
    w.i16(200); w.i16(200)
    w.u8(65)
    return w.data()


class TestCoreGameplay(unittest.TestCase):
    def setUp(self) -> None:
        self.tmpdir = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmpdir.name, "test.db"))
        self.server = FakeServer(self.store)
        self.server.buffs = BuffManager()
        u1 = self.store.login_or_create("p1", "pw")
        u2 = self.store.login_or_create("p2", "pw")
        self.r1 = int(self.store.create_role(u1, "剑客一", job=0, sex=0)["role_id"])
        self.r2 = int(self.store.create_role(u2, "刀客二", job=1, sex=0)["role_id"])
        self.store.update_vitals(self.r1, grade=20, hp=500, max_hp=500, mp=300, max_mp=300, money=5000)
        self.store.update_vitals(self.r2, grade=5, hp=40, max_hp=200, mp=100, max_mp=100, money=2000)
        self.h1 = FakeHandler(self.server, self.r1, scene_id=1001, x=200, y=200)
        self.h2 = FakeHandler(self.server, self.r2, scene_id=1001, x=210, y=200)

    def tearDown(self) -> None:
        self.store.close()
        self.tmpdir.cleanup()

    def test_buff_bonus_and_expiration(self) -> None:
        mgr = self.server.buffs
        buff, is_new = mgr.apply(self.r1, 2001, "武魂战意", duration_sec=5.0, atk_bonus=12, def_bonus=6, now=100.0)
        self.assertTrue(is_new)
        self.assertEqual(buff.stacks, 1)
        self.assertEqual(mgr.bonus_for(self.r1, now=102.0), (12, 6))
        # 5 秒后过期弹出
        expired = mgr.collect_expired(now=106.0)
        self.assertEqual(len(expired), 1)
        self.assertEqual(expired[0][0], self.r1)
        self.assertEqual(mgr.bonus_for(self.r1, now=106.0), (0, 0))

    def test_duel_combat_to_victory_and_full_restore(self) -> None:
        # 发起并接受切磋
        multiplayer.on_duel_request(self.h1, Writer().u8(1).string("刀客二").u8(2).data())
        multiplayer.on_duel_request(self.h2, Writer().u8(0).i32(self.r1).u8(1).u8(2).data())
        self.h1.pop_sent()
        self.h2.pop_sent()

        # h1 攻击 h2（h2 仅剩 40 HP，会被打到 <=1 触发决斗获胜）
        combat.on_sprite_skill(self.h1, _skill_req(self.r2, 3, skill_id=101))

        # 触发了 Buff 141、战斗结果 137、以及决斗胜负 117
        self.assertGreaterEqual(len(self.h1.pop_sent(141)), 1)
        self.assertEqual(len(self.h1.pop_sent(137)), 1)
        self.assertEqual(len(self.h2.pop_sent(137)), 1)
        res1 = self.h1.pop_sent(117)
        res2 = self.h2.pop_sent(117)
        self.assertEqual(len(res1), 1)
        self.assertEqual(len(res2), 1)
        rr = Reader(res1[0][1])
        self.assertEqual(rr.string(), "剑客一")
        self.assertEqual(rr.string(), "刀客二")
        self.assertEqual(rr.i32(), self.r1)
        self.assertEqual(rr.i32(), self.r2)
        self.assertEqual(rr.u8(), 0)
        # 决斗后双方血量回满
        self.assertEqual(int(self.store.role(self.r2)["hp"]), 200)

    def test_open_world_pvp_kill(self) -> None:
        # 未开启切磋时的野外 PvP：h2 40 HP 被一击击倒
        combat.on_sprite_skill(self.h1, _skill_req(self.r2, 3, skill_id=0))
        self.assertEqual(int(self.store.role(self.r2)["hp"]), 0)
        self.assertEqual(len(self.h1.pop_sent(117)), 0)
        self.assertEqual(len(self.h2.pop_sent(137)), 1)

    def test_instance_enter_complete_and_reset(self) -> None:
        ok, _msg = daily_events.enter_instance(self.h1, 2001)
        self.assertTrue(ok)
        self.assertEqual(self.h1.scene_id, 1003)
        self.assertEqual(len(self.h1.pop_sent(32)), 1)

        ok2, _msg2 = daily_events.complete_instance(self.h1, 2001)
        self.assertTrue(ok2)
        self.assertEqual(int(self.store.role(self.r1)["money"]), 5300)
        self.assertEqual(len(self.store.mails(self.r1)), 1)
        self.assertEqual(len(self.h1.pop_sent(215)), 1)

        daily_events.on_instance_reset(self.h1, b"")
        self.assertEqual(self.store.kv_get(self.r1, "instances", "cleared", []), [])

    def test_byte_aligned_cultivation_protocols(self) -> None:
        # 1. WuXingXiLianSet (Cmd 693)
        cultivation.on_wuxing_refresh(self.h1, b"\x00")
        p693 = self.h1.pop_sent(693)[0][1]
        self.assertEqual(p693[0], 1)

        # 2. ZhenQiFunctionSet (Cmd 702 action=0 & action=1, Cmd 707)
        cultivation.on_zhenqi_view(self.h1, b"\x00")
        r702 = Reader(self.h1.pop_sent(702)[0][1])
        self.assertEqual((r702.u8(), r702.u8(), r702.u8()), (1, 0, 0))
        _sum_val = r702.string()
        for _ in range(5):
            r702.u8(); r702.string(); r702.string(); r702.string()
        self.assertEqual(r702.remaining(), 0)

        cultivation.on_zhenqi_zero_view(self.h1, b"")
        r707 = Reader(self.h1.pop_sent(707)[0][1])
        cnt = r707.u8()
        for _ in range(cnt):
            r707.string(); r707.u8()
        self.assertEqual(r707.remaining(), 0)

        # 3. RoleCheats (Cmd 655 / 656)
        cultivation.on_cheats_view(self.h1, b"")
        r655 = Reader(self.h1.pop_sent(655)[0][1])
        n_sk = r655.u8()
        for _ in range(n_sk):
            r655.i16(); r655.i16(); r655.string(); r655.u8(); r655.u8(); r655.u8()
            n_info = r655.u8()
            for _ in range(n_info):
                r655.string()
            r655.string()
        for _ in range(n_sk):
            n_ch = r655.u8()
            for _ in range(n_ch):
                r655.i16(); r655.i16(); r655.string(); r655.u8(); r655.u8(); r655.u8()
                r655.string()
        self.assertEqual(r655.remaining(), 0)

        # 4. ReadBookSet (Cmd 700)
        cultivation.on_books_read(self.h1, Writer().i32(1).data())
        r700 = Reader(self.h1.pop_sent(700)[0][1])
        self.assertEqual((r700.u8(), r700.u8()), (0, 1))
        r700.string()
        self.assertEqual(r700.u8(), 0)
        self.assertEqual(r700.i32(), 1)
        self.assertEqual(r700.i32(), 5)
        rcnt = r700.u8()
        for _ in range(rcnt):
            r700.u8(); r700.string()
        self.assertEqual(r700.u8(), 1)
        self.assertEqual(r700.remaining(), 0)


if __name__ == "__main__":
    unittest.main()
