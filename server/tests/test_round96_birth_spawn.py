"""第 96 轮回归：出生点与回城复活点统一、新角色起始银两归零。"""

from __future__ import annotations

import os
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))

from core.db import DEFAULT_ROLE_MONEY, Store  # noqa: E402
from game.handlers import combat  # noqa: E402
from zjh.constants import BIRTH_X, BIRTH_Y  # noqa: E402


class _Store:
    def __init__(self) -> None:
        self.position = None
        self.vitals = None

    def role(self, role_id):
        return {"role_id": role_id, "max_hp": 100, "max_mp": 100, "hp": 0, "mp": 0}

    def update_vitals(self, role_id, **kw):
        self.vitals = (role_id, kw)

    def update_position(self, role_id, x, y, scene_id):
        self.position = (role_id, x, y, scene_id)


class _Monsters:
    def clear_aggro_for(self, role_id):
        return None

    def release_near(self, scene_id, x, y, scenes=None):
        return []


class _Scenes:
    def is_walkable(self, scene_id, x, y, margin=0):
        return True

    def nearest_walkable(self, scene_id, x, y, margin=1):
        return x, y


class _Handler:
    def __init__(self) -> None:
        self.role_id = 7
        self.scene_id = 1001
        self.x, self.y = 600, 600
        self.store = _Store()
        self.scenes = _Scenes()
        self.death_by = "monster"
        self.invuln_until = 0.0
        self.sent: list[tuple[int, bytes]] = []
        self.server = type("S", (), {"monsters": _Monsters()})()

    def send(self, cmd, payload=b""):
        self.sent.append((int(cmd), payload))

    def map_name(self, scene_id):
        return "新手村"


class TestBirthSpawn(unittest.TestCase):
    def test_town_spawn_equals_birth_point(self):
        # 建角与复活必须共用同一坐标，否则死后会被送回另一个地方。
        self.assertEqual((combat.TOWN_SPAWN_X, combat.TOWN_SPAWN_Y), (BIRTH_X, BIRTH_Y))

    def test_relive_town_lands_on_birth_point(self):
        h = _Handler()
        combat.on_relive(h, b"\x02")  # 2 = 回城复活
        self.assertEqual((h.x, h.y), (BIRTH_X, BIRTH_Y))
        self.assertEqual(h.store.position, (h.role_id, BIRTH_X, BIRTH_Y, 1001))
        self.assertEqual(h.sent[0][0], 40)

    def test_new_role_starts_at_birth_point_with_zero_money(self):
        with tempfile.TemporaryDirectory() as tmp:
            store = Store(os.path.join(tmp, "zjh.db"))
            uid = store.login_or_create("birth_probe", "pw")
            role = store.create_role(uid, "出生点测试", 0, 0)
            self.assertIsNotNone(role)
            self.assertEqual((role["map_x"], role["map_y"]), (BIRTH_X, BIRTH_Y))
            self.assertEqual(role["money"], DEFAULT_ROLE_MONEY)
            self.assertEqual(role["money"], 0)
            store.close()


if __name__ == "__main__":
    unittest.main()
