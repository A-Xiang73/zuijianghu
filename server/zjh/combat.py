"""兼容转发：实现已迁到 `game/world/combat_engine.py`（PLAN §6.2）。\n"""

from __future__ import annotations

from game.world.combat_engine import (  # noqa: F401
    skill_result_payload,
    hpmp_payload,
    after_fight_payload,
    reward_payload,
    despawn_payload,
)

__all__ = [
    "skill_result_payload",
    "hpmp_payload",
    "after_fight_payload",
    "reward_payload",
    "despawn_payload",
]
