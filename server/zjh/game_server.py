"""兼容转发：实现已迁到 `game/server.py`（PLAN §6.2）。"""

from __future__ import annotations

from game.server import (  # noqa: F401
    log,
    GameHandler,
    GameServer,
)

__all__ = [
    "log",
    "GameHandler",
    "GameServer",
]
