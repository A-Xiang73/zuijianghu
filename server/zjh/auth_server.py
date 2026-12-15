"""兼容转发：实现已迁到 `auth/server.py`（PLAN §6.2）。"""

from __future__ import annotations

from auth.server import (  # noqa: F401
    log,
    _server_list_payload,
    AuthHandler,
    AuthServer,
)

__all__ = [
    "log",
    "_server_list_payload",
    "AuthHandler",
    "AuthServer",
]
