import os
import sys
import unittest

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from core.buffer import Reader, Writer

from core.framing import build_auth_response, build_game_response


class TestProtocol(unittest.TestCase):
    def test_roundtrip(self):
        w = Writer()
        w.u8(7).i16(-3).i32(123456).i64(-9).string("醉江湖")
        r = Reader(w.data())
        self.assertEqual(r.u8(), 7)
        self.assertEqual(r.i16(), -3)
        self.assertEqual(r.i32(), 123456)
        self.assertEqual(r.i64(), -9)
        self.assertEqual(r.string(), "醉江湖")

    def test_auth_response_length(self):
        pkt = build_auth_response(0xFF, b"\x01\x02")
        self.assertEqual(pkt[:2], b"\x24\x25")
        body_len = int.from_bytes(pkt[2:4], "big")
        self.assertEqual(body_len, len(pkt) - 4 + 2)

    def test_game_response_length(self):
        pkt = build_game_response(277, b"\x01")
        body_len = int.from_bytes(pkt[2:4], "big")
        self.assertEqual(body_len, len(pkt) - 4 + 2)


if __name__ == "__main__":
    unittest.main()
