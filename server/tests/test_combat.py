import os
import struct
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, os.path.dirname(HERE))
sys.path.insert(0, HERE)

from support import RunningGame, expect, game_frame, sstr
from zjh import quests
from zjh.npc_conf import CONF as NPC_CONF
from game.world.scene_manager import SceneIndex
from core.db import Store
from game.world.models import MonsterManager, MONSTER_OBJ_IDS, SCENE_LIVE_SPAWNS

SCN_DIR = os.path.join(REPO, "work", "res", "resources", "data", "scn")
OBJ_DIR = os.path.join(REPO, "work", "res", "resources", "data", "obj")
JOIN_PUSHES = [7, 609, 441, 2, 27, 33, 28, 29, 30, 31, 44, 125, 32]
SCENE_SPRITE_CNT = (
    len(NPC_CONF.for_scene(1001) or NPC_CONF.npcs)
    + (len(SCENE_LIVE_SPAWNS.get(1001, ())) or 4)
)


def npc_fields(payload: bytes) -> dict:
    sid = struct.unpack_from(">i", payload, 0)[0]
    name_len = struct.unpack_from(">H", payload, 32)[0]
    return {
        "id": sid,
        "type": payload[4],
        "action": payload[6],
        "x": struct.unpack_from(">h", payload, 7)[0],
        "y": struct.unpack_from(">h", payload, 9)[0],
        "can_hit": payload[14],
        "hp": struct.unpack_from(">i", payload, 16)[0],
        "max_hp": struct.unpack_from(">i", payload, 20)[0],
        "name": payload[34:34 + name_len].decode("utf-8", "replace"),
    }


class TestMonsterManager(unittest.TestCase):
    def test_damage_death_and_respawn(self):
        now = [100.0]
        manager = MonsterManager(respawn_seconds=5.0, clock=lambda: now[0])
        monsters = manager.ensure_scene(1001, 400, 400)
        # 1001 已按原服实测刷 48 只（scene_live_spawns），不再是旧的 4 只模板上限。
        self.assertEqual(len(monsters), len(SCENE_LIVE_SPAWNS[1001]))
        for m in monsters:
            self.assertTrue(os.path.isfile(os.path.join(OBJ_DIR, f"{m.obj_id}.obj")))
            live_objs = {int(r["obj_id"]) for r in SCENE_LIVE_SPAWNS[1001]}
            self.assertTrue(m.obj_id in MONSTER_OBJ_IDS or m.obj_id in live_objs)

        target = monsters[0]
        monster, killed = manager.damage(target.sprite_id, target.hp - 1)
        self.assertFalse(killed)
        self.assertEqual(monster.hp, 1)
        monster, killed = manager.damage(target.sprite_id, 99)
        self.assertTrue(killed)
        self.assertEqual(monster.hp, 0)
        self.assertFalse(monster.alive)
        self.assertEqual(manager.alive(1001), monsters[1:])

        self.assertEqual(manager.collect_respawns(), [])
        now[0] += 5.0
        revived = manager.collect_respawns()
        self.assertEqual([m.sprite_id for m in revived], [target.sprite_id])
        self.assertTrue(target.alive)
        self.assertEqual(target.hp, target.max_hp)


class TestCombatFlow(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.db_path = os.path.join(self.tmp.name, "zjh.db")
        self.store = Store(self.db_path)
        self.uid = self.store.login_or_create("combat", "pw")
        self.scenes = SceneIndex(SCN_DIR, {"1001": "新手村", "1002": "鹤渡镇"})
        # respawn_seconds 拉长，避免后台重生的 132 干扰断言顺序
        self.game = RunningGame(self.store, self.scenes, {"respawn_seconds": 600})
        self.sock = self.game.connect()
        self.login()
        self.role_id = self.create_role()
        self.join()
        self.send(10, b"")
        expect(self.sock, 10)
        self.self_sprite = expect(self.sock, 132)
        self.sprites = [expect(self.sock, 132) for _ in range(SCENE_SPRITE_CNT)]
        self.monsters = [npc_fields(p) for p in self.sprites if npc_fields(p)["can_hit"] == 1]
        self.assertEqual(len(self.monsters), len(SCENE_LIVE_SPAWNS[1001]))

    def tearDown(self):
        try:
            self.sock.close()
        finally:
            self.game.close()
            self.store.close()
            self.tmp.cleanup()

    def send(self, cmd, payload=b""):
        self.sock.sendall(game_frame(cmd, payload))

    def login(self):
        self.send(277, struct.pack(">h", 0) + bytes([1, 9, 0, 64])
                  + sstr("0001") + struct.pack(">i", self.uid) + sstr("pw"))
        self.assertEqual(expect(self.sock, 277), b"\x01\x00\x00")

    def create_role(self):
        self.send(16, sstr("战斗侠客") + bytes([0, 0])
                  + struct.pack(">h", 3001) + struct.pack(">h", 4001))
        payload = expect(self.sock, 16)
        self.assertEqual(payload[0], 1)
        return struct.unpack_from(">i", payload, 1)[0]

    def join(self):
        self.send(6, bytes([1, 9, 0, 61]) + sstr("0001")
                  + struct.pack(">i", self.uid) + sstr("pw")
                  + struct.pack(">i", self.role_id))
        for want in JOIN_PUSHES:
            expect(self.sock, want)

    def attack(self, target_id):
        """打一次，返回 (137 payload, monster hp)。"""
        # 服务端按权威坐标做近战距离校验；真机由客户端自动走近，
        # 这里直接把角色放到目标旁边模拟"走到脸上再放技能"。
        target = next((m for m in self.monsters if m["id"] == target_id), None)
        if target is not None:
            self.teleport(target["x"], target["y"] - 20)
        payload = (struct.pack(">i", target_id) + bytes([2])
                   + struct.pack(">hh", 0, 0) + bytes([1, 1, 2])
                   + struct.pack(">h", 1) + struct.pack(">hh", 0, 0) + b"\x00")
        self.send(136, payload)
        expect(self.sock, 137)
        hpmp = expect(self.sock, 140)
        self.assertEqual(struct.unpack_from(">i", hpmp, 0)[0], target_id)
        self.assertEqual(hpmp[4], 2)
        return struct.unpack_from(">i", hpmp, 5)[0]

    def teleport(self, x, y):
        self.store.update_position(self.role_id, int(x), int(y))
        for h in list(self.game.server._handlers):
            if getattr(h, "role_id", None) == self.role_id:
                h.x, h.y = int(x), int(y)

    def kill(self, target_id):
        hp = 1
        while hp > 0:
            hp = self.attack(target_id)
        despawn = expect(self.sock, 132)
        self.assertEqual(struct.unpack_from(">i", despawn, 0)[0], target_id)
        self.assertEqual(despawn[6], 1)                   # action=1 离场
        self_hp = expect(self.sock, 140)
        self.assertEqual(struct.unpack_from(">i", self_hp, 0)[0], self.role_id)
        exp = struct.unpack(">q", expect(self.sock, 109))[0]
        expect(self.sock, 139)
        expect(self.sock, 68)
        expect(self.sock, 42)
        return exp

    def test_attack_damage_kill_exp_drop_and_quest(self):
        # 120 打开 NPC 菜单 → 122 接任务
        # 1001 原服 6 NPC 顺序：世隐/冰/宓/泉乐/申婆婆/碧桃；主线 100001 挂在泉乐师兄（index 3）。
        npc_id = 900000 + 1001 * 10 + 3
        self.send(120, struct.pack(">i", npc_id))
        menu = expect(self.sock, 120)
        self.assertGreater(len(menu), 4)
        self.send(122, struct.pack(">i", quests.QUEST_ID))
        accepted = expect(self.sock, 122)
        self.assertEqual(accepted[0], 0)

        # 118 详情：已接未完成 → getOrGive=3（进行中）
        self.send(118, struct.pack(">i", quests.QUEST_ID))
        detail = expect(self.sock, 118)
        self.assertEqual(detail[0], 3)

        exp = 0
        for monster in self.monsters[:3]:
            exp = self.kill(monster["id"])

        role = self.store.role(self.role_id)
        self.assertEqual(int(role["exp"]), exp)
        self.assertGreaterEqual(int(role["grade"]), 2)
        self.assertEqual(int(role["hp"]), int(role["max_hp"]))
        quest = self.store.quests(self.role_id)[quests.QUEST_ID]
        self.assertEqual(quest["state"], 1)
        self.assertEqual(quest["progress"], quests.QUEST_TOTAL)
        bag = self.store.bag_entries(self.role_id, 1)
        self.assertEqual(len(bag), 1)
        # 原服 1001 前三种刷新都是月野兔，固定掉落 100001 金创药，三只叠成一格。
        self.assertEqual(int(bag[0][1]["id"]), 100001)
        self.assertGreaterEqual(int(bag[0][1]["num"]), 3)
        self.assertGreaterEqual(len(self.store.bag(self.role_id)), 1)

        # 118 详情：进度满 → getOrGive=0（可交）
        self.send(118, struct.pack(">i", quests.QUEST_ID))
        detail = expect(self.sock, 118)
        self.assertEqual(detail[0], 0)

        # 123 交任务 → 奖励 139 + 物品 68
        self.send(123, struct.pack(">i", npc_id) + struct.pack(">i", quests.QUEST_ID) + b"\x00")
        delivered = expect(self.sock, 123)
        self.assertEqual(delivered[0], 0)
        expect(self.sock, 139)
        expect(self.sock, 68)
        quest = self.store.quests(self.role_id)[quests.QUEST_ID]
        self.assertEqual(quest["state"], 2)

        # 重启 store（同一 SQLite 文件）后仍在
        self.store.close()
        self.store = Store(self.db_path)
        role = self.store.role(self.role_id)
        self.assertGreaterEqual(int(role["grade"]), 2)
        self.assertEqual(len(self.store.bag_entries(self.role_id, 1)), 1)
        self.assertEqual(self.store.quests(self.role_id)[quests.QUEST_ID]["state"], 2)

    def test_relive_restores_full_hp(self):
        self.store.update_vitals(self.role_id, hp=1, mp=0)
        # 回城复活（mode=2）不消耗复活丹；mode=0/1 会先查 100019 再决定是否复活。
        self.send(40, b"\x02\x00")
        self.assertEqual(expect(self.sock, 40, skip=(125, 133)), b"\x01")
        hpmp = expect(self.sock, 140)
        role = self.store.role(self.role_id)
        self.assertEqual(struct.unpack_from(">i", hpmp, 5)[0], int(role["max_hp"]))
        self.assertEqual(int(role["hp"]), int(role["max_hp"]))


if __name__ == "__main__":
    unittest.main()
