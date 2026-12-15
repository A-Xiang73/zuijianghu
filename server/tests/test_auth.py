"""认证服：登录 / 注册 / 快速登录 / 错误密码."""

from __future__ import annotations

import os
import socket
import struct
import sys
import tempfile
import threading
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))

from auth.server import AuthHandler, AuthServer  # noqa: E402
from core.buffer import Reader  # noqa: E402
from core.framing import MAGIC  # noqa: E402
from core.db import Store  # noqa: E402


def sstr(s: str) -> bytes:
    raw = s.encode("utf-8")
    return struct.pack(">H", len(raw)) + raw


def auth_frame(cmd: int, payload: bytes = b"", ftype: int = 0) -> bytes:
    body = bytes([ftype]) + struct.pack(">H", cmd) + payload
    return MAGIC + struct.pack(">H", len(body)) + body


def recv_exact(sock: socket.socket, n: int) -> bytes:
    buf = b""
    while len(buf) < n:
        chunk = sock.recv(n - len(buf))
        if not chunk:
            raise EOFError
        buf += chunk
    return buf


def expect(sock: socket.socket, cmd: int) -> bytes:
    head = recv_exact(sock, 2)
    assert head == MAGIC, head
    (length,) = struct.unpack(">H", recv_exact(sock, 2))
    # 下行 len 含客户端 readFrame 的 -2 修正，实际 body 为 length-2
    body = recv_exact(sock, length - 2)
    assert body[0] == (cmd & 0xFF), f"expected {cmd}, got {body[0]}"
    return body[1:]


class TestAuthServer(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        self.cfg = {"game_host": "127.0.0.1:29002"}
        self.server = AuthServer(("127.0.0.1", 0), AuthHandler, self.cfg, self.store)
        self.thread = threading.Thread(target=self.server.serve_forever, daemon=True)
        self.thread.start()
        self.addr = self.server.server_address
        self.socks: list[socket.socket] = []

    def tearDown(self):
        for s in self.socks:
            try:
                s.close()
            except OSError:
                pass
        self.server.shutdown()
        self.server.server_close()
        self.thread.join(timeout=3)
        self.store.close()
        self.tmp.cleanup()

    def connect(self) -> socket.socket:
        s = socket.create_connection(self.addr, timeout=8)
        s.settimeout(8)
        self.socks.append(s)
        return s

    def login(self, user: str, password: str) -> tuple[int, Reader]:
        s = self.connect()
        s.sendall(auth_frame(
            1, bytes([2, 1, 9, 0, 61]) + sstr("0001") + sstr(user)
            + sstr(password) + sstr("") + b"\x00" + sstr("")))
        return 0xFF, Reader(expect(s, 0xFF))

    def test_login_then_wrong_password(self):
        _, w = self.login("tester", "pw123")
        self.assertEqual(w.u8(), 1)
        self.assertEqual(w.u8(), 0)
        uid = w.i32()
        self.assertGreater(uid, 0)

        _, w = self.login("tester", "bad-pass")
        self.assertEqual(w.u8(), 0, "错误密码必须回 resultCode=0")
        self.assertEqual(w.string(), "账号或密码错误")

        _, w = self.login("tester", "pw123")
        self.assertEqual(w.u8(), 1, "正确密码仍应登录")
        self.assertEqual(w.u8(), 0, "phoneBind 应为 0")
        self.assertEqual(w.i32(), uid)

    def test_register_and_duplicate(self):
        s = self.connect()
        s.sendall(auth_frame(
            2, bytes([2, 1, 9, 0, 61, 0, 0]) + sstr("0001") + sstr("newbie")
            + sstr("pw") + sstr("") + sstr("") + b"\x00" + sstr("")))
        w = Reader(expect(s, 0xFE))
        self.assertEqual(w.u8(), 1)
        self.assertEqual(w.u8(), 0)
        self.assertGreater(w.i32(), 0)

        s2 = self.connect()
        s2.sendall(auth_frame(
            2, bytes([2, 1, 9, 0, 61, 0, 0]) + sstr("0001") + sstr("newbie")
            + sstr("other") + sstr("") + sstr("") + b"\x00" + sstr("")))
        w = Reader(expect(s2, 0xFE))
        self.assertEqual(w.u8(), 4, "重名应回 code 4")
        self.assertIn("已存在", w.string())
        self.assertTrue(w.string().startswith("newbie"), "code 4 应带推荐名")

        s3 = self.connect()
        s3.sendall(auth_frame(
            39, bytes([2, 1, 9, 0, 61, 0, 0]) + sstr("0001") + sstr("quick")
            + sstr("pw")))
        w = Reader(expect(s3, 0xD9))
        self.assertEqual(w.u8(), 1)
        self.assertEqual(w.string(), "quick")
        self.assertEqual(w.string(), "pw")
        self.assertEqual(w.u8(), 0)
        self.assertGreater(w.i32(), 0)

    def test_quick_login(self):
        uid = self.store.login_or_create("fast", "pw")
        role = self.store.create_role(uid, "快登角色", 0, 0, 3001, 4001)
        s = self.connect()
        s.sendall(auth_frame(
            22, bytes([2, 1, 9, 0, 61]) + sstr("0001") + sstr("fast") + sstr("pw")))
        w = Reader(expect(s, 0xEA))
        self.assertEqual(w.u8(), 1)
        self.assertEqual(w.u8(), 0)
        self.assertEqual(w.i32(), uid)
        self.assertEqual(w.u8(), 1)
        self.assertEqual(w.string(), self.cfg["game_host"])
        self.assertEqual(w.i32(), int(role["role_id"]))

        s2 = self.connect()
        s2.sendall(auth_frame(
            22, bytes([2, 1, 9, 0, 61]) + sstr("0001") + sstr("fast") + sstr("nope")))
        w = Reader(expect(s2, 0xEA))
        self.assertEqual(w.u8(), 0)
        self.assertEqual(w.string(), "账号或密码错误")

    def test_platform_receipt_and_role_count(self):
        s = self.connect()
        s.sendall(auth_frame(23, b"\x00" * 12))
        w = Reader(expect(s, 23))
        self.assertEqual(w.string(), "", "23 应回空 phoneNum")

        uid = self.store.login_or_create("counter", "pw")
        _, w = self.login("counter", "pw")
        self.assertEqual(w.u8(), 1)
        self.assertEqual(w.u8(), 0)
        self.assertEqual(w.i32(), uid)
        self.assertEqual(w.i32(), 1)
        self.assertEqual(w.i32(), 1)
        self.assertEqual(w.string(), "本地一区·醉江湖", "serverName 应为默认服务名")
        self.assertEqual(w.string(), self.cfg["game_host"])
        self.assertEqual(w.u8(), 0)
        self.assertEqual(w.u8(), 0, "无角色时 roleCount 应为 0")
        self.assertEqual(w.string(), "")

        self.store.create_role(uid, "计数角色", 0, 0, 3001, 4001)
        _, w = self.login("counter", "pw")
        self.assertEqual(w.u8(), 1)
        self.assertEqual(w.u8(), 0)
        self.assertEqual(w.i32(), uid)
        self.assertEqual(w.i32(), 1)
        self.assertEqual(w.i32(), 1)
        w.string()
        self.assertEqual(w.string(), self.cfg["game_host"])
        self.assertEqual(w.u8(), 0)
        self.assertEqual(w.u8(), 1, "建角后 roleCount 应为 1")
        self.assertEqual(w.string(), "")


if __name__ == "__main__":
    unittest.main()
