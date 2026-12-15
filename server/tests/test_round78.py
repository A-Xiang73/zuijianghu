"""第 78 轮回归：自定义攻击卡界面、全图 NPC/野怪雷同、地域主题判定。"""

from __future__ import annotations

import math
import os
import sys
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))

from game.handlers.quick_use import (  # noqa: E402
    _action_payload,
    on_auto_add_quick_use,
    on_change_quick_use,
)
from game.handlers.scene_move import _dynamic_scene_npcs  # noqa: E402
from game.world.models import (  # noqa: E402
    _THEME_POOLS,
    MonsterManager,
    SCENE_MAP_TYPE,
    TEMPLATE_BY_NAME,
    scene_theme,
    templates_for_scene,
)


class _Store:
    def __init__(self, keymap: dict | None = None):
        self.saved = dict(keymap or {})

    def keymap(self, role_id: int) -> dict:
        return dict(self.saved)

    def keymap_set(self, role_id: int, data: dict) -> None:
        self.saved = dict(data)


class _Handler:
    def __init__(self, keymap: dict | None = None):
        self.role_id = 7
        self.store = _Store(keymap)
        self.sent: list[tuple[int, bytes]] = []

    def send(self, cmd: int, data: bytes) -> None:
        self.sent.append((int(cmd), bytes(data)))


class TestQuickUseReply(unittest.TestCase):
    def test_empty_change_returns_current_keymap(self):
        h = _Handler()
        on_change_quick_use(h, b"\x00")
        cmd, data = h.sent[-1]
        self.assertEqual(cmd, 34)
        self.assertEqual(data[0], 0)          # result=0 成功
        self.assertGreaterEqual(data[1], 1)   # 不能回 cnt=0，否则界面不关闭
        self.assertEqual(data[2], 5)          # 默认普攻槽位

    def test_empty_auto_add_returns_saved_entries(self):
        h = _Handler({"12": {"type": 2, "id": 1234}})
        on_auto_add_quick_use(h, b"")
        cmd, data = h.sent[-1]
        self.assertEqual(cmd, 34)
        self.assertEqual(data[0], 0)
        self.assertEqual(data[1], 1)
        self.assertEqual(data[2], 12)
        self.assertEqual(int.from_bytes(data[4:8], "big", signed=True), 1234)

    def test_change_persists_and_echoes_all_slots(self):
        h = _Handler({"5": {"type": 2, "id": 1001}})
        payload = bytes([1, 12, 2]) + (2002).to_bytes(4, "big", signed=True)
        on_change_quick_use(h, payload)
        self.assertEqual(set(h.store.saved), {"5", "12"})
        cmd, data = h.sent[-1]
        self.assertEqual(data[0], 0)
        self.assertEqual(data[1], 2)
        first_len = len(_action_payload(5, 2, 1001))
        self.assertEqual([data[2], data[2 + first_len]], [5, 12])


class TestSceneTheme(unittest.TestCase):
    def test_desert_is_not_demon(self):
        self.assertEqual(scene_theme(1055), "desert")   # 铁血·沙漠之路
        self.assertEqual(scene_theme(1006), "demon")    # 陇血谷

    def test_monsters_all_from_theme_pool(self):
        # 选取未配置原服 scene_templates 的野外图测试主题池兜底逻辑
        for sid, theme in ((1032, "snow"), (1099, "water"), (1110, "tower"), (1104, "cave")):
            names = {t["name"] for t in templates_for_scene(sid)}
            self.assertTrue(names)
            self.assertTrue(names <= set(_THEME_POOLS[theme]),
                            f"scene {sid} 刷出了非 {theme} 主题的怪：{names}")

    def test_npc_models_are_humanoids_and_vary_by_scene(self):
        """只许用人形 obj；相邻地图的 NPC 模型组合不许完全相同。"""
        # 1013 木牌 / 1014 空 / 1029 花篮 / 1048 三只金鸟不是人形，
        # 1025 圣诞装 / 1026 舞狮是节日造型，都不该出现在常规野外 NPC 里。
        banned = {1000, 1007, 1011, 1013, 1014, 1025, 1026, 1029, 1048}
        seen: dict[tuple[int, ...], int] = {}
        checked = 0
        for sid in sorted(SCENE_MAP_TYPE):
            if SCENE_MAP_TYPE[sid] == 2:
                continue
            entries = _dynamic_scene_npcs(sid)
            if not entries:
                continue
            objs = tuple(sorted({obj for _, _, _, obj, _, _ in entries}))
            self.assertTrue(objs, f"scene {sid} 没有生成 NPC")
            self.assertFalse(set(objs) & banned,
                             f"scene {sid} 用了非人形/节日模型 {objs}")
            self.assertNotIn(
                objs, seen,
                f"scene {sid} 与 {seen.get(objs)} 的 NPC 模型组合完全相同",
            )
            seen[objs] = sid
            checked += 1
        self.assertGreater(checked, 100)

    def test_configured_templates_still_resolve(self):
        names = {t["name"] for t in templates_for_scene(1001)}
        self.assertTrue(names)
        self.assertTrue(names <= set(TEMPLATE_BY_NAME))

    def test_no_two_non_town_scenes_share_the_same_monster_set(self):
        """全图野怪组合不许撞车（旧实现 1060 与 3011 完全同怪）。"""
        seen: dict[tuple[str, ...], int] = {}
        for sid in sorted(SCENE_MAP_TYPE):
            if SCENE_MAP_TYPE[sid] == 2:
                continue
            names = tuple(sorted(t["name"] for t in templates_for_scene(sid)))
            if not names:
                continue
            self.assertNotIn(names, seen,
                             f"scene {sid} 与 {seen.get(names)} 的野怪完全相同：{names}")
            seen[names] = sid


class _WallScenes:
    """x 在 [195,205] 区间是墙，其余可走。"""

    @staticmethod
    def is_walkable(scene_id, x, y, margin=0):
        return not (195 <= int(x) <= 205)

    @staticmethod
    def nearest_walkable(scene_id, x, y, margin=1):
        return int(x), int(y)


class TestAggroLineOfSight(unittest.TestCase):
    def test_monster_does_not_aggro_through_wall(self):
        now = [100.0]
        mgr = MonsterManager(respawn_seconds=5.0, clock=lambda: now[0], active_aggro=True)
        mons = mgr.ensure_scene(1001, 100, 100, scenes=None)
        m = mons[0]
        m.x, m.y, m.home_x, m.home_y = 100, 100, 100, 100
        m.aggro_range, m.attack_range, m.leash_range = 300, 50, 400
        m.next_patrol_at = 0.0
        # 玩家在墙后 200px，直线穿过墙：不建立仇恨
        evs = mgr.step_ai({1001: {1: (300, 100)}}, _WallScenes)
        self.assertIsNone(m.aggro_role_id)
        self.assertFalse([e for e in evs if e["kind"] == "attack"])
        # 同一距离但中间无墙：启用 active_aggro 时正常索敌
        m.x, m.y = 300, 100
        m.home_x, m.home_y = 300, 100
        mgr.step_ai({1001: {1: (450, 100)}}, _WallScenes)
        self.assertEqual(m.aggro_role_id, 1)

    def test_default_monsters_are_passive_until_attacked(self):
        now = [100.0]
        mgr = MonsterManager(respawn_seconds=5.0, clock=lambda: now[0])
        mons = mgr.ensure_scene(1001, 300, 100, scenes=None)
        m = mons[0]
        m.x, m.y, m.home_x, m.home_y = 300, 100, 300, 100
        m.aggro_range, m.attack_range, m.leash_range = 300, 50, 400
        m.next_patrol_at = 0.0
        # 默认不主动攻击：即使玩家贴脸站立，也不建仇恨、不攻击
        evs = mgr.step_ai({1001: {1: (330, 100)}}, None)
        self.assertIsNone(m.aggro_role_id)
        self.assertFalse([e for e in evs if e["kind"] == "attack"])
        # 玩家主动攻击建立仇恨后，怪物立即开始反击
        mgr.set_aggro(m.sprite_id, 1)
        mgr.add_threat(m.sprite_id, 1, 20.0)
        now[0] += 1.0
        evs2 = mgr.step_ai({1001: {1: (m.x + 25, m.y)}}, None)
        atk = [e for e in evs2 if e["kind"] == "attack" and e["monster"].sprite_id == m.sprite_id]
        self.assertEqual(len(atk), 1)
        self.assertEqual(atk[0]["role_id"], 1)

    def test_release_near_drops_aggro_without_teleport(self):
        now = [100.0]
        mgr = MonsterManager(respawn_seconds=5.0, clock=lambda: now[0])
        mons = mgr.ensure_scene(1001, 400, 400, scenes=None)
        near, far = mons[0], mons[1]
        near.x, near.y = 430, 400
        near.home_x, near.home_y = 500, 500
        far.x, far.y = 900, 900
        mgr.set_aggro(near.sprite_id, 7)
        mgr.set_aggro(far.sprite_id, 7)
        moved = mgr.release_near(1001, 420, 400, radius=120)
        self.assertIsNone(near.aggro_role_id)
        self.assertEqual(near.threat, {})
        # 复活冲击会把怪推离落点（旧行为留在原地，保护期一过就再被围殴）。
        self.assertIn(near, moved)
        self.assertGreater(
            math.hypot(near.x - 420, near.y - 400), 120,
            "怪没有被推出免战半径",
        )
        self.assertGreater(near.passive_until, 100.0)
        self.assertEqual(far.aggro_role_id, 7)            # 范围外不动


if __name__ == "__main__":
    unittest.main()
