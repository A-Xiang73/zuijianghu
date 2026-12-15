"""§6.2 core/framing：0x2425 拆包/封包。

认证下行 len == body+2；游戏下行前置 0xFD + serverId（PLAN §7.1-2）。
"""

from __future__ import annotations

import socket
import struct

from core.buffer import Writer

MAGIC = b"\x24\x25"


def recv_exact(sock: socket.socket, n: int) -> bytes | None:
    buf = bytearray()
    while len(buf) < n:
        chunk = sock.recv(n - len(buf))
        if not chunk:
            return None
        buf.extend(chunk)
    return bytes(buf)


def read_frame(sock: socket.socket) -> bytes | None:
    """读取一个客户端帧，返回 body（不含 magic/len）。"""
    prefix = recv_exact(sock, 2)
    if prefix is None:
        return None
    while prefix != MAGIC:
        prefix = prefix[1:] + (recv_exact(sock, 1) or b"")
        if len(prefix) < 2:
            return None
    head = recv_exact(sock, 2)
    if head is None:
        return None
    (length,) = struct.unpack(">H", head)
    if length <= 0 or length > 65535:
        return None
    return recv_exact(sock, length)


def build_auth_response(cmd: int, payload: bytes = b"") -> bytes:
    body = bytes([cmd & 0xFF]) + payload
    return MAGIC + struct.pack(">H", len(body) + 2) + body


def build_game_response(cmd: int, payload: bytes = b"", server_id: int = 1) -> bytes:
    """游戏服下行帧：0x2425 + u16(len+2) + 0xFD + serverId + u16(cmd) + payload.

    PageIo.opcode（PageIo.java:142-151）在首字节 0xFD 时从偏移 2 读 opcode，
    PageIo.readFrame（PageIo.java:106-108）也按 bArr[0]==0xFD 判定退出帧。
    """
    w = Writer()
    w.u8(0xFD).u8(server_id).u16(cmd).raw(payload)
    body = w.data()
    return MAGIC + struct.pack(">H", len(body) + 2) + body
