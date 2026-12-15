"""地图等级门槛、全阶段任务引导与升级里程碑播报专项单测。"""

from __future__ import annotations

import os
import struct
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
BASE = os.path.dirname(HERE)
sys.path.insert(0, BASE)

from core.buffer import Reader  # noqa: E402
from core.db import Store  # noqa: E402
from game.handlers import activity, combat, quest_npc, scene_move  # noqa: E402
from game.world.models import (  # noqa: E402
    Monster,
    check_scene_level_gate,
    milestone_guide_for_level,
    recommended_scene_for_level,
)
from tests.test_p0_features import FakeHandler, FakeServer  # noqa: E402
from zjh import quests  # noqa: E402


class _FakeTransferScenes:
    def __init__(self, target_scene: int):
        self._target = target_scene

    def resolve(self, src_scene: int, area_id: int):
        return (self._target, 1, 320, 320)

    def walk_grid(self, scene_id: int):
        return (50, 50, b"\x00" * 5000)

    def nearest_walkable(self, scene_id: int, x: int, y: int, margin: int = 1):
        return int(x), int(y)


class TestGameplayGuidance(unittest.TestCase):
    def setUp(self) -> None:
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        self.server = FakeServer(self.store)
        uid = self.store.login_or_create("guide_tester", "pw")
        self.rid = int(self.store.create_role(uid, "初入少侠", job=0, sex=0)["role_id"])
        self.h = FakeHandler(self.server, self.rid, scene_id=1001, x=300, y=300)
        self.h.map_name = lambda sid: f"地图{sid}"
        self.h.advance_quest = lambda: None

    def tearDown(self) -> None:
        self.store.close()
        self.tmp.cleanup()

    def test_scene_level_gate_rules(self) -> None:
        # 安全城镇与初级图（1001/1002/1004）1 级放行
        for sid in (1001, 1002, 1004):
            ok, req_lv, msg = check_scene_level_gate(sid, 1)
            self.assertTrue(ok, msg)
            self.assertEqual(req_lv, 1)

        # 高等级图（1099 小镜湖 33级、1118 昆仑山 41级、3058 大理城郊困难 56级）1 级被拦截
        for sid, expected_lv in ((1099, 33), (1118, 41), (3058, 56)):
            ok, req_lv, msg = check_scene_level_gate(sid, 1)
            self.assertFalse(ok)
            self.assertEqual(req_lv, expected_lv)
            self.assertIn(f"{expected_lv} 级", msg)
            ok2, _, _ = check_scene_level_gate(sid, expected_lv)
            self.assertTrue(ok2)

    def test_transfer_and_world_map_block_underleveled_player(self) -> None:
        self.h.scenes = _FakeTransferScenes(1118)  # 昆仑山 41 级
        # 1. Cmd 45 传送门拦截 1 级角色
        scene_move.on_transfer(self.h, b"\x01")
        self.assertEqual(self.h.scene_id, 1001)
        p45 = self.h.pop_sent(45)
        self.assertEqual(len(p45), 1)
        r = Reader(p45[0][1])
        self.assertEqual(r.u8(), 0)
        self.assertIn("41 级", r.string())
        self.assertEqual(len(self.h.pop_sent(160)), 1)

        # 2. Cmd 8 mode=3 世界地图跨图传送拦截 1 级角色
        quest_npc.on_npc_lead(self.h, struct.pack(">Bh", 3, 1118))
        self.assertEqual(self.h.scene_id, 1001)
        p8 = self.h.pop_sent(8)
        self.assertEqual(p8[0][1], b"\xf8")
        self.assertEqual(len(self.h.pop_sent(160)), 1)

        # 3. 升到 41 级后，世界地图传送正常放行
        self.store.update_vitals(self.rid, grade=41)
        quest_npc.on_npc_lead(self.h, struct.pack(">Bh", 3, 1118))
        self.assertEqual(self.h.scene_id, 1118)
        self.assertEqual(len(self.h.pop_sent(32)), 1)

    def test_smart_guide_hint_adapts_to_level_and_quest_state(self) -> None:
        # 1 级新手默认推荐 1 级可接任务（不推荐高等级任务）
        hint1, qid1 = activity.current_guide_hint(self.h)
        self.assertGreater(qid1, 0)
        self.assertIn("推荐任务", hint1)
        q1 = quests.get_quest(qid1)
        self.assertLessEqual(int(q1.get("req_level", 1) or 1), 1)

        # 进行中任务优先提示进度
        self.store.quest_set(self.rid, qid1, 0, 1)
        hint2, qid2 = activity.current_guide_hint(self.h)
        self.assertEqual(qid2, qid1)
        self.assertIn("进度", hint2)

        # 已完成待交任务优先提示找 NPC 提交
        self.store.quest_set(self.rid, qid1, 1, int(q1["total"]))
        hint3, qid3 = activity.current_guide_hint(self.h)
        self.assertEqual(qid3, qid1)
        self.assertIn("已完成", hint3)
        self.assertIn(q1["npc_name"], hint3)

    def test_recommended_scene_and_milestone_guide(self) -> None:
        self.assertEqual(recommended_scene_for_level(5)[0], 1003)
        self.assertEqual(recommended_scene_for_level(15)[0], 1005)
        self.assertEqual(recommended_scene_for_level(35)[0], 1099)
        self.assertEqual(recommended_scene_for_level(45)[0], 1118)
        self.assertEqual(recommended_scene_for_level(58)[0], 3058)

        self.assertIsNone(milestone_guide_for_level(1, 5))
        m10 = milestone_guide_for_level(9, 10)
        self.assertIsNotNone(m10)
        self.assertIn("10 级", m10)
        m40 = milestone_guide_for_level(39, 40)
        self.assertIsNotNone(m40)
        self.assertIn("橙装", m40)

    def test_monster_kill_level_up_pushes_milestone_chat(self) -> None:
        # 将角色置为 9 级且差 1 点经验升 10 级
        need = combat.next_exp(9)
        self.store.update_vitals(self.rid, grade=9, exp=need - 1)
        role = self.store.role(self.rid)
        m = Monster(
            sprite_id=800001, scene_id=1001, index=0, obj_id=24917, name="山贼",
            grade=9, x=300, y=300, max_hp=50, hp=0, exp=50, money=20,
            home_x=300, home_y=300, alive=False, drop={},
        )
        combat.on_monster_killed(self.h, m, role)
        self.assertEqual(int(self.store.role(self.rid)["grade"]), 10)
        chats = self.h.pop_sent(160)
        self.assertTrue(any("10 级".encode("utf-8") in d for _, d in chats))

    def test_walk_speed_white_horse_mount_and_quest_alignment(self) -> None:
        import ast
        from pathlib import Path
        from game import router
        from game.handlers import inventory as inv_h
        from zjh import constants, inventory as zinv

        # 0. router.COMMANDS 绝不能存在重复 key（历史上 207 被 on_ignore 覆盖导致白马无法使用）
        self.assertEqual(router.COMMANDS[207], "on_use_misc")
        router_src = (Path(BASE) / "game" / "router.py").read_text(encoding="utf-8-sig")
        tree = ast.parse(router_src)
        for node in ast.walk(tree):
            if isinstance(node, ast.Assign) and any(
                isinstance(t, ast.Name) and t.id == "COMMANDS" for t in node.targets
            ):
                keys = [ast.literal_eval(k) for k in node.value.keys]
                self.assertEqual(len(keys), len(set(keys)), "router.COMMANDS 存在重复 Cmd 键！")

        # 1. 步行速度校准为原厂真实值 40（GameScreen.java:816）
        self.assertEqual(constants.SPEED, 40)

        # 2. 包裹宝物栏使用「白马」(901004)：先忽略登录 48 字节设备包，再验证上马（Cmd 238 + 速度 52）与下马（恢复 40）
        horse = zinv.item_from_config(901004, 1)
        slot, _ = self.store.bag_add(self.rid, zinv.BAG_MISC, horse)
        inv_h.on_use_misc(self.h, bytes.fromhex("00" * 48))
        self.assertEqual(len(self.h.pop_sent(207)), 0)
        self.assertEqual(len(self.h.pop_sent(238)), 0)
        req = struct.pack(">biBBi", 3, self.rid, slot, 0, -1)

        inv_h.on_use_misc(self.h, req)
        p207_on = self.h.pop_sent(207)
        p238_on = self.h.pop_sent(238)
        self.assertEqual(len(p207_on), 1)
        self.assertEqual(len(p238_on), 1)
        r_on = Reader(p238_on[0][1])
        self.assertEqual((r_on.u8(), r_on.i32(), r_on.i8(), r_on.i16()), (3, self.rid, 0, 3001))
        _hp, _mp = r_on.i32(), r_on.i32()
        self.assertEqual(r_on.u8(), 52)  # 40 + 12

        inv_h.on_use_misc(self.h, req)
        p238_off = self.h.pop_sent(238)
        self.assertEqual(len(p238_off), 1)
        r_off = Reader(p238_off[0][1])
        self.assertEqual((r_off.u8(), r_off.i32(), r_off.i8(), r_off.i16()), (3, self.rid, -1, -1))
        _hp2, _mp2 = r_off.i32(), r_off.i32()
        self.assertEqual(r_off.u8(), 40)

        # 3. 新手任务 100001 文案与 1001 实际怪物（月野兔/黄鼬/白羽利鸟/彩翼蝶）对齐，不再写山贼/流寇
        q1 = quests.get_quest(100001)
        self.assertNotIn("山贼", q1["guide_text"])
        self.assertIn("月野兔", q1["guide_text"])


if __name__ == "__main__":
    unittest.main()
