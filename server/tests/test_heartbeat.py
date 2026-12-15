"""§2.3-5 心跳：登录后服务端每 N 秒下发 Cmd 1 ACK，防止客户端 70s 空闲断线."""

from __future__ import annotations

import os
import socket
import struct
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))
sys.path.insert(0, HERE)

from support import RunningGame, game_frame, parse_game, recv_frame, sstr
from core.db import Store


class TestGameHeartbeat(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        self.uid = self.store.login_or_create("hb", "pw")
        self.game = RunningGame(self.store, None, {"heartbeat_seconds": 0.2})
        self.sock = self.game.connect()

    def tearDown(self):
        self.sock.close()
        self.game.close()
        self.store.close()
        self.tmp.cleanup()

    def login(self):
        self.sock.sendall(game_frame(
            277, struct.pack(">h", 0) + bytes([1, 9, 0, 64])
            + sstr("0001") + struct.pack(">i", self.uid) + sstr("pw")))
        body = recv_frame(self.sock)
        self.assertEqual(parse_game(body)[0], 277)

    def test_ack_heartbeat_arrives(self):
        self.login()
        self.sock.settimeout(5)
        for _ in range(6):
            cmd, payload = parse_game(recv_frame(self.sock))
            if cmd == 1:
                self.assertEqual(payload, b"\x00", "ACK payload 应为单个 0 字节")
                return
        self.fail("5 秒内没收到 Cmd 1 心跳")


if __name__ == "__main__":
    unittest.main()
