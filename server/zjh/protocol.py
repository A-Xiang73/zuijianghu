"""wire format helpers.

客户端 -> 服务端：
  认证：24 25 | len(2) | type(1) | cmd(2) | payload
  游戏：24 25 | len(2) | FD(1) | serverId(1) | cmd(2) | payload
  其中 len == body 长度（不含 magic 与 len 自身）。

服务端 -> 客户端：
  认证：24 25 | len(2) | cmd(1) | payload
  游戏：24 25 | len(2) | FD(1) | serverId(1) | cmd(2) | payload
  其中 len == body 长度 + 2（客户端 PageIo.readFrame 会做 readShort()-2）。
"""

from __future__ import annotations

# §6.2：实现已迁到 server/core/{buffer,framing}.py，此处保留旧导入路径。
from core.buffer import Reader, Writer
from core.framing import (
    MAGIC,
    build_auth_response,
    build_game_response,
    read_frame,
    recv_exact,
)

__all__ = [
    "MAGIC",
    "Reader",
    "Writer",
    "build_auth_response",
    "build_game_response",
    "read_frame",
    "recv_exact",
]
