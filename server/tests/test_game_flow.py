import os
import json
import struct
import sys
import tempfile
import time
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, os.path.dirname(HERE))
sys.path.insert(0, HERE)

from support import RunningGame, expect, game_frame, parse_game, recv_frame, sstr
from game.world.scene_manager import SceneIndex
from core.db import Store

SCN_DIR = os.path.join(REPO, "work", "res", "resources", "data", "scn")
OBJ_DIR = os.path.join(REPO, "work", "res", "resources", "data", "obj")
JOIN_PUSHES = [7, 609, 441, 2, 27, 33, 28, 29, 30, 31, 44, 125, 32]
NPC_CONF_PATH = os.path.join(os.path.dirname(HERE), "config", "npcs.json")
MON_CONF_PATH = os.path.join(os.path.dirname(HERE), "config", "monsters.json")


def _npc_obj_ids():
    """NPC 外形以 config/npcs.json 为准，测试跟着配置走，避免两边各写一份。"""
    with open(NPC_CONF_PATH, encoding="utf-8-sig") as fh:
        return {int(n["obj_id"]) for n in json.load(fh)["npcs"]}


def _npc_count():
    """NPC 实例数：同一模型可被多人复用，不能拿去重后的 obj_id 集合当个数。"""
    with open(NPC_CONF_PATH, encoding="utf-8-sig") as fh:
        return len(json.load(fh)["npcs"])


NPC_OBJ_IDS = _npc_obj_ids()
NPC_COUNT = _npc_count()


def _live_monster_count(sid=1001):
    """原服逐只刷怪数；没有实测数据的图回落到旧的 4 只模板。"""
    with open(MON_CONF_PATH, encoding="utf-8-sig") as fh:
        spawns = json.load(fh).get("scene_live_spawns") or {}
    return len(spawns.get(str(sid), ())) or 4


MON_1001_CNT = _live_monster_count(1001)


def split_sprite_view(payload):
    """解析 132 NPC/怪 payload：(sprite_id, can_hit, hp, obj_id, name)."""
    sprite_id, can_hit, hp = struct.unpack_from(">i", payload, 0)[0], payload[14], \
        struct.unpack_from(">i", payload, 16)[0]
    name_len = struct.unpack_from(">H", payload, 32)[0]
    name = payload[34:34 + name_len].decode("utf-8")
    base = 34 + name_len
    flag_cnt = payload[base + 1]
    obj_off = base + 2 + flag_cnt + 3
    obj_id = struct.unpack_from(">h", payload, obj_off)[0]
    return sprite_id, can_hit, hp, obj_id, name


class TestGameFlow(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        self.uid = self.store.login_or_create("flow", "pw")
        self.scenes = SceneIndex(SCN_DIR, {"1001": "新手村", "1002": "鹤渡镇"})
        self.game = RunningGame(self.store, self.scenes)
        self.sock = self.game.connect()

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

    def create_role(self, name="流程侠客", job=1, sex=1, hair=3003, face=4003):
        self.send(16, sstr(name) + bytes([job, sex])
                  + struct.pack(">h", hair) + struct.pack(">h", face))
        payload = expect(self.sock, 16)
        return payload

    def assert_scene_pushes(self, npc_count=None, mon_count=None, npc_ids=None, has_monsters=True):
        """前段是 NPC（canHit=0），后段是可打怪（canHit=1, hp>0）。"""
        if npc_count is None:
            npc_count = NPC_COUNT
        if mon_count is None:
            mon_count = MON_1001_CNT
        total = npc_count + (mon_count if has_monsters else 0)
        views = [split_sprite_view(expect(self.sock, 132)) for _ in range(total)]
        npcs, monsters = views[:npc_count], views[npc_count:]
        self.assertEqual({v[3] for v in npcs}, npc_ids or NPC_OBJ_IDS)
        for _, can_hit, _, obj_id, _ in npcs:
            self.assertEqual(can_hit, 0)
            self.assertNotEqual(obj_id, 117)
            self.assertTrue(os.path.isfile(os.path.join(OBJ_DIR, f"{obj_id}.obj")))
        for _, can_hit, hp, obj_id, _ in monsters:
            self.assertEqual(can_hit, 1)
            self.assertGreater(hp, 0)
            self.assertTrue(os.path.isfile(os.path.join(OBJ_DIR, f"{obj_id}.obj")))

    def test_full_m2_m3_flow(self):
        self.login()

        self.send(20, b"\x01")
        p = expect(self.sock, 20)
        self.assertEqual((p[0], p[1]), (1, 0))

        self.send(18, b"")
        p = expect(self.sock, 18)
        self.assertEqual((p[0], p[1]), (1, 6))
        self.assertEqual(p[0:2], b"\x01\x06")

        p = self.create_role("", 0, 0, 3001, 4001)
        self.assertEqual(p, b"\x05")          # 非法名

        p = self.create_role()
        self.assertEqual(p[0], 1)
        role_id = struct.unpack_from(">i", p, 1)[0]
        self.assertGreater(role_id, 0)

        p = self.create_role()
        self.assertEqual(p, b"\x04")          # 重名

        self.send(20, b"\x00")
        p = expect(self.sock, 20)
        self.assertEqual((p[0], p[1]), (1, 1))
        self.assertEqual(struct.unpack_from(">i", p, 2)[0], role_id)

        # 满 4 个角色后第 5 个失败
        for i in range(3):
            p = self.create_role(f"备角{i}", 0, 0, 3001, 4001)
            self.assertEqual(p[0], 1, p.hex())
        p = self.create_role("第五角", 0, 0, 3001, 4001)
        self.assertEqual(p, b"\x02")

        self.send(6, bytes([1, 9, 0, 61]) + sstr("0001")
                  + struct.pack(">i", self.uid) + sstr("pw") + struct.pack(">i", role_id))
        for want in JOIN_PUSHES:
            payload = expect(self.sock, want)
            if want == 7:
                self.assertEqual(payload[0], 0)
        # JOIN_PUSHES 已消费 32；客户端收到 32 后发 10
        self.send(10, b"")
        expect(self.sock, 10)
        expect(self.sock, 132)      # self sprite after cmd 10
        self.assert_scene_pushes()  # M4: 6 NPC + 48 只原服实测怪

        self.send(39, b"")
        p = expect(self.sock, 39)
        self.assertGreater(len(p), 20)

        self.send(133, bytes([0, 120, 140, 2 << 5]))
        for _ in range(100):
            role = self.store.role(role_id)
            if (role["map_x"], role["map_y"]) == (120, 140):
                break
            time.sleep(0.02)
        role = self.store.role(role_id)
        self.assertEqual((role["map_x"], role["map_y"]), (120, 140))

        if os.path.isdir(SCN_DIR):
            self.send(45, b"\x00")
            p = expect(self.sock, 32)
            self.assertEqual(struct.unpack_from(">h", p, 1)[0], 1002)
            self.send(10, b"")
            expect(self.sock, 10)
            expect(self.sock, 132)      # self sprite after cmd 10
            with open(NPC_CONF_PATH, encoding="utf-8-sig") as fh:
                npc_1002_list = json.load(fh)["scene_npcs"]["1002"]
            npc_1002_objs = {int(n["obj_id"]) for n in npc_1002_list}
            self.assert_scene_pushes(
                npc_count=len(npc_1002_list), npc_ids=npc_1002_objs,
                mon_count=_live_monster_count(1002),
            )
            role = self.store.role(role_id)
            self.assertEqual(role["scene_id"], 1002)

            self.send(20, b"\x01")
            p = expect(self.sock, 20)
            name_len = struct.unpack_from(">H", p, 6)[0]
            self.assertEqual(p[8:8 + name_len].decode("utf-8"), "鹤渡镇")

        self.send(22, struct.pack(">i", role_id) + sstr(""))
        self.assertEqual(expect(self.sock, 22), b"\x01")
        self.assertIsNone(self.store.role(role_id))

        self.send(217, b"\x00" + struct.pack(">i", 0))
        self.assertEqual(expect(self.sock, 217), b"\x00\x00")

    def test_join_without_role_fails(self):
        self.login()
        self.send(6, bytes([1, 9, 0, 61]) + sstr("0001")
                  + struct.pack(">i", self.uid) + sstr("pw") + struct.pack(">i", 999999))
        self.assertEqual(expect(self.sock, 7), b"\x03")

    def test_frame_has_fd_and_length(self):
        self.login()
        self.send(18, b"")
        body = recv_frame(self.sock)
        cmd, payload = parse_game(body)
        self.assertEqual(cmd, 18)
        # body = FD + sid + cmd(2) + payload；Length = len(body) + 2
        self.assertEqual(len(payload), len(body) - 4)

    def test_boss_skills_manifest_reply(self):
        """885 hello 必须回 type=0/version=1 的 manifest，否则客户端每 3 秒重发。"""
        self.login()
        self.send(885, bytes([1, 0, 0, 0, 1]) + struct.pack(">i", 1001)
                  + struct.pack(">i", 0x12345678) + b"\x01")
        p = expect(self.sock, 885)
        self.assertEqual(p[0], 0)
        self.assertEqual(struct.unpack_from(">i", p, 1)[0], 1)
        self.assertEqual(struct.unpack_from(">i", p, 5)[0], 1001)
        self.assertEqual(struct.unpack_from(">i", p, 9)[0], 0x12345678)
        self.assertEqual(struct.unpack_from(">H", p, 13)[0], 0)
        self.assertEqual(struct.unpack_from(">H", p, 15)[0], 0)


if __name__ == "__main__":
    unittest.main()
