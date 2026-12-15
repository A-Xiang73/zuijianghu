"""第 79 轮回归：野怪近身刷新、NPC/怪互斥、任务列表补发、传送旧坐标防护。"""

from __future__ import annotations

import math
import os
import sys
import time
import unittest
from unittest import mock

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, os.path.dirname(HERE))

from game.handlers import scene_move  # noqa: E402
from game.world.models import MonsterManager, SCENE_LIVE_SPAWNS  # noqa: E402
from game.world.scene_manager import SceneIndex  # noqa: E402

SCN_DIR = os.path.join(REPO, "work", "res", "resources", "data", "scn")
SCENES_JSON = os.path.join(REPO, "server", "config", "scenes.json")


def _index() -> SceneIndex:
    return SceneIndex(SCN_DIR, {"1001": "新手村", "1002": "鹤渡镇", "1003": "五毒山"},
                      SCENES_JSON)


@unittest.skipUnless(os.path.isdir(SCN_DIR), "scn 资源不存在")
class TestMonsterNearSpawn(unittest.TestCase):
    def test_at_least_two_monsters_spawn_near_player(self):
        index = _index()
        for sid, px, py in ((1005, 1070, 250), (1006, 1130, 1150),
                            (1003, 1230, 1210), (1009, 300, 300)):
            mgr = MonsterManager(respawn_seconds=600.0, clock=lambda: 0.0)
            monsters = mgr.ensure_scene(sid, px, py, scenes=index)
            # 1003/1005/1006 有原服逐只快照；1009 没实测数据，走 1005+ 模板扩容
            # （每种普通怪 6 只 + 精英 1 只），不再是离线模式的 4 只上限。
            if SCENE_LIVE_SPAWNS.get(sid):
                self.assertEqual(len(monsters), len(SCENE_LIVE_SPAWNS[sid]), f"scene {sid}")
            else:
                self.assertGreaterEqual(len(monsters), 4, f"scene {sid}")
            near = [
                m for m in monsters
                if math.hypot(m.x - px, m.y - py) <= 700
            ]
            self.assertGreaterEqual(len(near), 2,
                                    f"scene {sid} 出生点附近只有 {len(near)} 只怪")
            for m in monsters:
                self.assertTrue(index.is_walkable(sid, m.x, m.y, margin=0),
                                f"scene {sid} 的 {m.name} 刷进了墙里 {(m.x, m.y)}")

    def test_pick_spawn_points_near_ring_is_deterministic(self):
        index = _index()
        a = index.pick_spawn_points(1005, 4, seed_offset=2, near=(1070, 250),
                                    near_count=2)
        b = index.pick_spawn_points(1005, 4, seed_offset=2, near=(1070, 250),
                                    near_count=2)
        self.assertEqual(a, b)


@unittest.skipUnless(os.path.isdir(SCN_DIR), "scn 资源不存在")
class TestPortalLanding(unittest.TestCase):
    def test_1003_start_portal_lands_at_1002_end_portal(self):
        index = _index()
        target = index.resolve(1003, 0)
        self.assertIsNotNone(target)
        scene, _area, x, y = target
        self.assertEqual(scene, 1002)
        area8 = index.areas(1002)[8]      # 鹤渡镇右上角（末尾）门
        area0 = index.areas(1002)[0]      # 鹤渡镇左上角（初始）门
        d_end = math.hypot(x - area8["center"][0], y - area8["center"][1])
        d_start = math.hypot(x - area0["center"][0], y - area0["center"][1])
        self.assertLess(d_end, 300, f"落点 {(x, y)} 不在末尾门附近")
        self.assertGreater(d_start, 800, f"落点 {(x, y)} 落回了初始门")


class _FakeScenes:
    def __init__(self):
        self.avoid = None

    def pick_spawn_points(self, scene_id, count, min_dist=120, avoid=(),
                          seed_offset=0):
        self.avoid = list(avoid)
        return [(400 + i * 100, 400) for i in range(count)]

    @staticmethod
    def is_walkable(scene_id, x, y, margin=0):
        return True

    @staticmethod
    def nearest_walkable(scene_id, x, y, margin=1):
        return int(x), int(y)


class _FakeMonsters:
    @staticmethod
    def positions(scene_id):
        return [(123, 456), (789, 456)]


class _NpcHandler:
    def __init__(self, scenes=None):
        # 9999 为未配置静态 NPC 的合成场景，走动态生成路径（这里测的就是 avoid 透传）。
        self.scene_id = 9999
        self.x, self.y = 100, 100
        self.role_id = 0
        self.scenes = scenes
        self.server = type("S", (), {"monsters": _FakeMonsters()})()


class TestNpcMonsterExclusion(unittest.TestCase):
    def test_resolve_npcs_avoids_existing_monsters(self):
        scenes = _FakeScenes()
        handler = _NpcHandler(scenes)
        scene_move._resolve_scene_npcs(handler)
        self.assertEqual(scenes.avoid, [(123, 456), (789, 456)])

    def test_fallback_npc_anchor_does_not_drift(self):
        handler = _NpcHandler(None)
        first = scene_move._resolve_scene_npcs(handler)
        handler.x, handler.y = 900, 900
        second = scene_move._resolve_scene_npcs(handler)
        self.assertEqual(first, second)


class _QuestStore:
    def __init__(self, quests=None):
        self._quests = dict(quests or {})

    def role(self, role_id):
        return {"hp": 100, "max_hp": 100, "mp": 50, "max_mp": 50}

    def quests(self, role_id):
        return dict(self._quests)

    def quest_set(self, role_id, quest_id, state, progress):
        self._quests[quest_id] = {"state": state, "progress": progress}


class _SceneReadyHandler:
    def __init__(self):
        self.role_id = 6
        self.scene_id = 1002
        self.x, self.y = 1250, 210
        self.store = _QuestStore()
        self.server = type("S", (), {"scene_extras": False, "monsters": mock.Mock()})()
        self.sent = []

    def send(self, cmd, payload=b""):
        self.sent.append((int(cmd), bytes(payload)))

    def quest_list(self):
        return b"QUESTLIST"

    def push_self_sprite(self):
        pass

    def push_scene_npcs(self):
        pass


class TestQuestListPush(unittest.TestCase):
    def test_scene_ready_always_sends_125(self):
        handler = _SceneReadyHandler()
        with mock.patch("game.handlers.quest_npc.ensure_activity_quests",
                        return_value=False) as ensured:
            scene_move.on_scene_ready(handler, b"")
        ensured.assert_called_once()
        self.assertIn((125, b"QUESTLIST"), handler.sent,
                      "进场景后没有补发任务列表，客户端 initNewRole 会清空列表")

    def test_move_ignored_until_scene_ready_even_after_two_seconds(self):
        handler = _SceneReadyHandler()
        handler.role_id = 0
        handler._await_scene_ready = True
        handler._transfer_at = time.monotonic() - 10.0
        payload = bytes([0, 100, 200, 0])   # x=100, y=200
        scene_move.on_move(handler, payload)
        self.assertEqual((handler.x, handler.y), (1250, 210),
                         "传送后旧场景的 133 覆盖了落点")

        handler._await_scene_ready = False
        scene_move.on_move(handler, payload)
        self.assertEqual((handler.x, handler.y), (100, 200))


if __name__ == "__main__":
    unittest.main()

class TestReliveRelease(unittest.TestCase):
    """原地复活：怪必须被推出免战半径，保护期内不主动索敌。"""

    def test_release_pushes_out_and_blocks_aggro(self):
        now = [1000.0]
        mgr = MonsterManager(respawn_seconds=600.0, clock=lambda: now[0], active_aggro=True)
        monsters = mgr.ensure_scene(1001, 500, 500)
        target = monsters[0]
        moved = mgr.release_near(1001, target.x, target.y, radius=260.0)
        self.assertIn(target, moved)
        self.assertGreaterEqual(
            math.hypot(target.x - target.home_x, target.y - target.home_y),
            60.0,
            "怪没有被推出复活点",
        )
        # 保护期内玩家贴在怪身边，怪也不许主动索敌/攻击。
        players = {1001: {7: (target.home_x + 20, target.home_y + 20)}}
        events = mgr.step_ai(players)
        self.assertIsNone(target.aggro_role_id)
        self.assertFalse(any(e["kind"] == "attack" for e in events))
        # 保护期结束后，贴脸的怪恢复索敌。
        # step_ai 每 0.9 秒才让怪走一步；被推出 320 距离的怪要走回出生点，
        # 再叠加随机巡逻相位，21 tick 偶尔刚好压在边界上（测试顺序会改变
        # 全局 random 状态），这里多推进几轮，只断言最终必然恢复索敌。
        for _ in range(40):
            mgr.step_ai(players)
            now[0] += 0.9
        mgr.step_ai(players)
        self.assertEqual(target.aggro_role_id, 7)

    def test_release_near_returns_only_alive_in_radius(self):
        now = [0.0]
        mgr = MonsterManager(respawn_seconds=600.0, clock=lambda: now[0])
        monsters = mgr.ensure_scene(1001, 500, 500)
        far = [m for m in monsters if math.hypot(m.x - 500, m.y - 500) > 260]
        moved = mgr.release_near(1001, 500, 500, radius=260.0)
        for m in far:
            self.assertNotIn(m, moved)

