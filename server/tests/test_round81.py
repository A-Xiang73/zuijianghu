"""第 81 轮回归：新手村安全区、传送落点惊退残留怪。"""

from __future__ import annotations

import math
import os
import sys
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, os.path.dirname(HERE))

from game.world.models import (  # noqa: E402
    SAFE_ZONES,
    MonsterManager,
    safe_zone,
)
from game.world.scene_manager import SceneIndex  # noqa: E402

SCN_DIR = os.path.join(REPO, "work", "res", "resources", "data", "scn")


class TestSafeZone(unittest.TestCase):
    """1001 村中心是复活点，怪不能在村里索敌/刷怪，否则挂机就被围杀。"""

    def setUp(self):
        self.scenes = SceneIndex(SCN_DIR, {"1001": "新手村"})

    def _mgr(self, now):
        return MonsterManager(respawn_seconds=5.0, clock=lambda: now[0])

    def test_zone_declared_for_starting_village(self):
        zx, zy, radius = safe_zone(1001)
        self.assertEqual((zx, zy), (450, 450))
        self.assertGreaterEqual(radius, 150.0)
        self.assertNotIn(1002, SAFE_ZONES, "鹤渡镇不刷怪，不需要额外安全区")

    def test_player_inside_zone_is_not_aggroed(self):
        now = [100.0]
        mgr = self._mgr(now)
        mgr.ensure_scene(1001, 450, 450, scenes=self.scenes)
        m = mgr.scene(1001)[0]
        # 模拟被玩家拉进村后残留的怪：紧贴复活点，仇恨已清
        m.x, m.y, m.home_x, m.home_y = 500, 450, 500, 450
        m.aggro_role_id = None
        m.threat.clear()
        m.passive_until = 0.0
        m.aggro_range = 95.0
        now[0] = 200.0
        mgr.step_ai({1001: {1: (450, 450)}}, self.scenes)
        self.assertIsNone(m.aggro_role_id, "安全区内的玩家不应被主动索敌")

    def test_player_outside_zone_not_aggroed_until_attacked(self):
        now = [100.0]
        mgr = self._mgr(now)
        mgr.ensure_scene(1001, 450, 450, scenes=self.scenes)
        m = mgr.scene(1001)[0]
        m.x, m.y, m.home_x, m.home_y = 660, 450, 660, 450
        m.aggro_role_id = None
        m.threat.clear()
        m.passive_until = 0.0
        m.aggro_range = 95.0
        now[0] = 200.0
        # 默认关闭主动攻击：即使在安全区外贴近怪物，也不主动索敌
        mgr.step_ai({1001: {1: (710, 450)}}, self.scenes)
        self.assertIsNone(m.aggro_role_id, "默认关闭主动攻击后，区外玩家也不应被主动索敌")
        # 仅在玩家攻击怪物建立仇恨后，怪物才锁定并反击
        mgr.set_aggro(m.sprite_id, 1)
        mgr.add_threat(m.sprite_id, 1, 15.0)
        now[0] = 202.0
        px, py = self.scenes.nearest_walkable(1001, m.x + 25, m.y, margin=0)
        m.x, m.y = px - 25, py
        evs = mgr.step_ai({1001: {1: (px, py)}}, self.scenes)
        self.assertEqual(m.aggro_role_id, 1)
        self.assertTrue([e for e in evs if e["kind"] == "attack" and e["role_id"] == 1])

    def test_spawn_points_pushed_out_of_zone(self):
        mgr = self._mgr([100.0])
        mgr.ensure_scene(1001, 450, 450, scenes=self.scenes)
        zx, zy, radius = safe_zone(1001)
        for m in mgr.scene(1001):
            self.assertGreater(
                math.hypot(m.x - zx, m.y - zy), radius,
                f"怪 {m.name} 刷进了安全区 ({m.x},{m.y})",
            )

    def test_release_near_pushes_resident_monster_out(self):
        now = [100.0]
        mgr = self._mgr(now)
        mgr.ensure_scene(1001, 450, 450, scenes=self.scenes)
        m = mgr.scene(1001)[0]
        m.x, m.y = 470, 450
        mgr.release_near(1001, 450, 450, radius=260.0, scenes=self.scenes)
        zx, zy, radius = safe_zone(1001)
        self.assertGreater(
            math.hypot(m.x - zx, m.y - zy), radius,
            "复活惊退后怪不能停在村中心",
        )
        self.assertGreater(math.hypot(m.x - 450, m.y - 450), 260.0)

    def test_protected_player_is_not_aggroed(self):
        """原地复活 10 秒内角色进 protected 集合，怪不能重新锁人。"""
        now = [100.0]
        mgr = self._mgr(now)
        mgr.ensure_scene(1001, 450, 450, scenes=self.scenes)
        m = mgr.scene(1001)[0]
        m.x, m.y, m.home_x, m.home_y = 660, 450, 660, 450
        m.aggro_role_id = None
        m.threat.clear()
        m.aggro_range = 95.0
        now[0] = 200.0
        mgr.step_ai({1001: {1: (710, 450)}}, self.scenes, {1})
        self.assertIsNone(m.aggro_role_id, "保护期内的玩家不应被主动索敌")

    def test_release_near_starts_passive_window(self):
        """复活惊退后怪有 13 秒免战窗口，保护期一过才恢复索敌。"""
        now = [100.0]
        mgr = self._mgr(now)
        mgr.ensure_scene(1001, 450, 450, scenes=self.scenes)
        m = mgr.scene(1001)[0]
        m.x, m.y = 470, 450
        mgr.release_near(1001, 450, 450, radius=260.0, scenes=self.scenes)
        self.assertGreaterEqual(m.passive_until, 100.0 + 13.0)
        # 免战窗口内即使玩家站在旁边也不索敌
        now[0] = 105.0
        mgr.step_ai({1001: {1: (m.x, m.y + 40)}}, self.scenes)
        self.assertIsNone(m.aggro_role_id, "免战窗口内不应重新索敌")


if __name__ == "__main__":
    unittest.main()
