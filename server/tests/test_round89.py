"""第 89 轮回归：商城「详情」Cmd 223 回包与路由注册。"""

from __future__ import annotations

import os
import sys
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))

from core.buffer import Reader, Writer  # noqa: E402
from game.handlers import activity  # noqa: E402
from game import router  # noqa: E402


class FakeHandler:
    def __init__(self) -> None:
        self.sent: list[tuple[int, bytes]] = []
        self.role_id = 1

    def send(self, cmd: int, payload: bytes) -> None:
        self.sent.append((int(cmd), payload))


def _req(menu_id: int, goods_id: int) -> bytes:
    w = Writer()
    w.i32(menu_id)
    w.i32(goods_id)
    return w.data()


class TestGoodsPayDetail(unittest.TestCase):
    def test_router_registers_223(self):
        self.assertEqual(router.COMMANDS.get(223), "on_goods_pay_detail")

    def test_reply_is_single_string_with_lines(self):
        h = FakeHandler()
        activity.on_goods_pay_detail(h, _req(100001, 100001))
        self.assertEqual(len(h.sent), 1)
        cmd, payload = h.sent[0]
        self.assertEqual(cmd, 223)
        text = Reader(payload).string()
        self.assertIn("恢复气血", text)
        self.assertGreaterEqual(len(text.split("\n")), 2)

    def test_unknown_goods_still_replies(self):
        h = FakeHandler()
        activity.on_goods_pay_detail(h, _req(0, 999999))
        cmd, payload = h.sent[0]
        self.assertEqual(cmd, 223)
        self.assertTrue(Reader(payload).string())

    def test_short_payload_does_not_raise(self):
        h = FakeHandler()
        activity.on_goods_pay_detail(h, b"\x00")
        self.assertEqual(h.sent[0][0], 223)


if __name__ == "__main__":
    unittest.main()
