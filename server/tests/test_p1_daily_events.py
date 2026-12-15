"""阶段 4（今日指引/自动挂机/成就阅历/七日目标/在线奖励/多宝阁/副本/科举答题）单元测试。"""

from __future__ import annotations

import os
import sys
import tempfile
import unittest

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from core.buffer import Reader, Writer
from core.db import Store
from game.handlers import daily_events
from tests.test_p0_features import FakeHandler, FakeServer


class TestP1DailyEvents(unittest.TestCase):
    def setUp(self) -> None:
        self.tmpdir = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmpdir.name, "test.db"))
        self.server = FakeServer(self.store)
        u1 = self.store.login_or_create("d1", "pw")
        self.r1 = int(self.store.create_role(u1, "日常侠", job=0, sex=0)["role_id"])
        self.store.update_vitals(self.r1, grade=12, money=6000)
        self.h1 = FakeHandler(self.server, self.r1)

    def tearDown(self) -> None:
        self.store.close()
        self.tmpdir.cleanup()

    def test_guide_hangup_achieve_seven_online(self) -> None:
        daily_events.on_today_guide_info(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(694)[0][1]).u8(), 1)
        daily_events.on_today_guide_deal(self.h1, Writer().i32(1).data())
        self.assertEqual(Reader(self.h1.pop_sent(695)[0][1]).u8(), 1)

        # 挂机开启 -> 详情 -> 结算领奖
        daily_events.on_hangup_npc_profile(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(647)[0][1]).u8(), 2)
        daily_events.on_hangup_open(self.h1, bytes([1, 2]))
        self.assertEqual(Reader(self.h1.pop_sent(644)[0][1]).u8(), 1)
        daily_events.on_hangup_action_info(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(646)[0][1]).u8(), 2)
        daily_events.on_hangup_action(self.h1, b"\x01")
        self.assertEqual(Reader(self.h1.pop_sent(645)[0][1]).u8(), 1)
        self.assertGreater(int(self.store.role(self.r1)["money"]), 6000)

        # 成就与阅历
        daily_events.on_achieve_list(self.h1, bytes([0, 0]))
        self.assertEqual(Reader(self.h1.pop_sent(704)[0][1]).u8(), 3)
        daily_events.on_achieve_exp(self.h1, b"\x00")
        self.assertEqual(Reader(self.h1.pop_sent(705)[0][1]).u8(), 1)
        daily_events.on_achieve_exp_detail(self.h1, Writer().string("exp_10").data())
        self.assertEqual(Reader(self.h1.pop_sent(706)[0][1]).i32(), 1001)

        # 七日目标查看 & 领奖 & 防重复领
        daily_events.on_seven_day_view(self.h1, b"\x00")
        self.assertEqual(Reader(self.h1.pop_sent(612)[0][1]).u8(), 7)
        daily_events.on_seven_day_take(self.h1, b"\x00")
        self.assertEqual(Reader(self.h1.pop_sent(613)[0][1]).u8(), 1)
        daily_events.on_seven_day_take(self.h1, b"\x00")
        self.assertEqual(Reader(self.h1.pop_sent(613)[0][1]).u8(), 0)

        # 在线奖励
        daily_events.on_award_online_list(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(610)[0][1]).i32(), 0)
        daily_events.on_award_online_get(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(611)[0][1]).u8(), 1)

    def test_openbox_instance_and_quiz(self) -> None:
        daily_events.on_openbox_list(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(635)[0][1]).u8(), 1)
        daily_events.on_openbox_wishing(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(633)[0][1]).u8(), 1)

        daily_events.on_instance_list(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(95)[0][1]).u8(), 3)
        daily_events.on_instance_reset(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(14)[0][1]).u8(), 1)

        daily_events.on_quiz_start(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(418)[0][1]).u8(), 1)
        daily_events.on_quiz_answer(self.h1, b"\x00")
        ar = Reader(self.h1.pop_sent(419)[0][1])
        self.assertEqual(ar.u8(), 1)
        self.assertEqual(ar.i32(), 10)
        daily_events.on_quiz_extract(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(420)[0][1]).u8(), 1)
        daily_events.on_quiz_rank(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(421)[0][1]).u8(), 1)


if __name__ == "__main__":
    unittest.main()
