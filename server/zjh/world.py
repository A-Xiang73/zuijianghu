"""兼容转发：实现已迁到 `game/world/models.py`（PLAN §6.2）。"""

from __future__ import annotations

from game.world.models import (  # noqa: F401
    MONSTER_OBJ_IDS,
    SPAWN_OFFSETS,
    Monster,
    MonsterManager,
)

__all__ = [
    "MONSTER_OBJ_IDS",
    "SPAWN_OFFSETS",
    "Monster",
    "MonsterManager",
]
