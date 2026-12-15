"""测试共用：帧编解码、假角色、临时游戏服."""

from __future__ import annotations

import os
import socket
import struct
import sys
import threading

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from game.server import GameHandler, GameServer  # noqa: E402


def sstr(s: str) -> bytes:
    b = s.encode("utf-8")
    return struct.pack(">H", len(b)) + b


def game_frame(cmd: int, payload: bytes = b"", sid: int = 1) -> bytes:
    body = b"\xFD" + bytes([sid]) + struct.pack(">H", cmd) + payload
    return b"\x24\x25" + struct.pack(">H", len(body)) + body


def _recv_exact(s: socket.socket, n: int) -> bytes:
    data = b""
    while len(data) < n:
        chunk = s.recv(n - len(data))
        if not chunk:
            raise EOFError
        data += chunk
    return data


def recv_frame(s: socket.socket) -> bytes:
    head = _recv_exact(s, 2)
    while head != b"\x24\x25":
        head = head[1:] + _recv_exact(s, 1)
    ln = struct.unpack(">H", _recv_exact(s, 2))[0]
    return _recv_exact(s, ln - 2)


def parse_game(body: bytes) -> tuple[int, bytes]:
    assert body[0] == 0xFD, body[:8].hex()
    cmd = struct.unpack_from(">H", body, 2)[0]
    return cmd, body[4:]


def expect(s: socket.socket, cmd: int, skip=(125, 248)) -> bytes:
    """读帧直到命中 cmd；默认跳过 125 / 248。

    125 = 场景就绪时无条件补发的任务列表（Cmd 10 → 125 → 132…）。
    248 = 换装后服务端补发的外观刷新（Cmd 24 之后紧跟一帧），它只重建
    纸娃娃贴图，不携带 24 的业务字段；不跳过会把下一帧断言顶掉。
    需要精确帧序时传 skip=()。
    """
    while True:
        body = recv_frame(s)
        got, payload = parse_game(body)
        if got == cmd:
            return payload
        if got in skip:
            continue
        assert got == cmd, f"expected {cmd}, got {got}: {body.hex()}"


def rd_string(data: bytes, off: int) -> tuple[str, int]:
    n = struct.unpack_from(">H", data, off)[0]
    return data[off + 2:off + 2 + n].decode("utf-8", "replace"), off + 2 + n


def fake_role(role_id: int = 1, uid: int = 1, name: str = "测试侠客", job: int = 2,
              sex: int = 0, grade: int = 3, map_id: int = 1001, x: int = 120,
              y: int = 140, hp: int = 80, mp: int = 70, max_hp: int = 100,
              max_mp: int = 90, exp: int = 350, money: int = 1234,
              hair_id: int = 3001, face_id: int = 4001) -> dict:
    return {
        "role_id": role_id, "uid": uid, "name": name, "job": job, "sex": sex,
        "grade": grade, "scene_id": map_id, "map_x": x, "map_y": y, "hp": hp, "mp": mp,
        "max_hp": max_hp, "max_mp": max_mp, "exp": exp, "money": money,
        "hair_id": hair_id, "face_id": face_id, "skills": "[]", "equip": "[]",
    }


class RunningGame:
    def __init__(self, store, scenes=None, cfg=None):
        self.server = GameServer(
            ("127.0.0.1", 0), GameHandler, cfg or {}, store, scenes
        )
        self.thread = threading.Thread(target=self.server.serve_forever, daemon=True)
        self.thread.start()
        self.addr = self.server.server_address

    def connect(self) -> socket.socket:
        s = socket.create_connection(self.addr, timeout=8)
        s.settimeout(8)
        return s

    def close(self) -> None:
        self.server.shutdown()
        self.server.server_close()
        self.thread.join(timeout=3)
