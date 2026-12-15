"""兼容转发：实现已迁到 `game/world/scene_manager.py`（PLAN §6.2）。\n"""

from __future__ import annotations

from game.world.scene_manager import (  # noqa: F401
    GRID,
    SceneIndex,
    SCENE_NPCS,
    scene_npc_id,
)

__all__ = [
    "GRID",
    "SceneIndex",
    "SCENE_NPCS",
    "scene_npc_id",
]
