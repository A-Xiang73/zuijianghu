"""M4 补齐用例：24 穿脱 / 38 丢弃 / 73 闲聊 / 124 放弃任务."""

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
from zjh.inventory import (
    BAG_DRUG, BAG_MATERIAL, BAG_OUTFIT, item_image, make_item, write_goods,
)
from core.buffer import Reader, Writer
from game.world.models import join_game_payload
from game.world.scene_manager import SceneIndex
from core.db import Store

SCN_DIR = os.path.join(REPO, "work", "res", "resources", "data", "scn")
JOIN_PUSHES = [7, 609, 441, 2, 27, 33, 28, 29, 30, 31, 44, 125, 32]


class BaseGameCase(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        self.uid = self.store.login_or_create("m4", "pw")
        self.role = self.store.create_role(self.uid, "补齐侠", 0, 0, 3001, 4001)
        self.role_id = int(self.role["role_id"])
        self.scenes = SceneIndex(SCN_DIR, {"1001": "新手村"})
        self.game = RunningGame(self.store, self.scenes)
        self.sock = self.game.connect()

    def tearDown(self):
        try:
            self.sock.close()
        finally:
            self.game.close()
            self.store.close()
            self.tmp.cleanup()

    def login_join(self):
        self.sock.sendall(game_frame(277, struct.pack(">h", 0) + bytes([1, 9, 0, 64])
                                     + sstr("0001") + struct.pack(">i", self.uid) + sstr("pw")))
        expect(self.sock, 277)
        self.sock.sendall(game_frame(6, bytes([1, 9, 0, 61]) + sstr("0001")
                                     + struct.pack(">i", self.uid) + sstr("pw")
                                     + struct.pack(">i", self.role_id)))
        for want in JOIN_PUSHES:
            expect(self.sock, want)

class TestChangeOutfit(BaseGameCase):
    def setUp(self):
        super().setUp()
        # 1 级角色只能穿 1 级装备；等级门槛由 Cmd 24 校验（P0-3）。
        self.armor = make_item(BAG_OUTFIT, 300001, "布衣", 3001, level=1,
                               max_hole=0, holes=0, up_grade=0, stars=[],
                               gear_score=12, breakage=1, image=101)
        self.armor["equip_slot"] = 0
        self.store.bag_set(self.role_id, BAG_OUTFIT, 2, self.armor)
        self.login_join()

    def read_tail(self, r):
        return (r.i32(), r.i32(), r.u8(), r.u8(), r.u8(), r.u8(),
                r.i64(), r.i64(), r.i64())

    def test_equip_then_unequip(self):
        self.sock.sendall(game_frame(24, bytes([0, 2])))
        r = Reader(expect(self.sock, 24))
        self.assertEqual((r.u8(), r.u8(), r.u8(), r.u8(), r.u8()),
                         (1, 0, 0, 0xFF, 0))
        max_hp, max_mp = self.read_tail(r)[:2]
        self.assertGreater(max_hp, 0)
        self.assertGreater(max_mp, 0)
        self.assertEqual(r.remaining(), 0)

        self.assertEqual(self.store.equip(self.role_id)[0]["id"], 300001)
        self.assertEqual(self.store.bag_entries(self.role_id, BAG_OUTFIT), [])

        self.sock.sendall(game_frame(24, bytes([1, 0])))
        r = Reader(expect(self.sock, 24))
        # 卸装(1) 分支客户端不读 binded，包头只有 4 字节；第 5 字节已经是 maxHp。
        self.assertEqual((r.u8(), r.u8(), r.u8(), r.u8()),
                         (1, 1, 0, 0))
        self.read_tail(r)
        self.assertEqual(r.remaining(), 0)
        self.assertEqual(self.store.equip(self.role_id), {})
        entries = self.store.bag_entries(self.role_id, BAG_OUTFIT)
        self.assertEqual([(slot, item["id"]) for slot, item in entries], [(0, 300001)])

    def test_equip_bonus_and_level_gate(self):
        self.store.bag_set(self.role_id, BAG_OUTFIT, 5, make_item(
            BAG_OUTFIT, 300011, "新手木剑", 3002, level=1, equip_slot=4,
            attack=8, gear_score=20))
        self.store.bag_set(self.role_id, BAG_OUTFIT, 6, make_item(
            BAG_OUTFIT, 300021, "粗布侠衣", 3001, level=1, equip_slot=1,
            defense=5, hp_bonus=40, gear_score=18))
        self.store.bag_set(self.role_id, BAG_OUTFIT, 7, make_item(
            BAG_OUTFIT, 300014, "龙渊神兵", 3005, level=15, equip_slot=4,
            attack=50, gear_score=200))

        def stats():
            self.sock.sendall(game_frame(39, b""))
            r = Reader(expect(self.sock, 39))
            return [r.i32() for _ in range(6)]

        base = stats()
        self.sock.sendall(game_frame(24, bytes([0, 5])))
        expect(self.sock, 24)
        self.assertEqual(stats()[2], base[2] + 8)

        self.sock.sendall(game_frame(24, bytes([0, 6])))
        r = Reader(expect(self.sock, 24))
        self.assertEqual(r.u8(), 1)
        r.u8(); r.u8(); r.u8(); r.u8()
        self.assertEqual(r.i32(), base[0] + 40)     # maxHp 含 hp_bonus
        after_armor = stats()
        self.assertEqual(after_armor[0], base[0] + 40)
        self.assertEqual(after_armor[3], base[3] + 5)  # 防御 +5

        # 卸下防具：maxHp 立即回落到基础值，基础库值不被装备加成污染。
        self.sock.sendall(game_frame(24, bytes([1, 1])))
        r = Reader(expect(self.sock, 24))
        r.u8(); r.u8(); r.u8(); r.u8()
        self.assertEqual(r.i32(), base[0])
        self.assertEqual(int(self.store.role(self.role_id)["max_hp"]), base[0])

        # 1 级角色穿 15 级武器：-3 拒签，背包物品不动。
        self.sock.sendall(game_frame(24, bytes([0, 7])))
        self.assertEqual(expect(self.sock, 24), bytes([0xFD]))
        self.assertIn(7, [slot for slot, _ in
                          self.store.bag_entries(self.role_id, BAG_OUTFIT)])

    def test_equip_pushes_weapon_image(self):
        """穿武器必须补发 Cmd 248：老存档行内没有 image，靠 items.json 兜底。"""
        old_save = make_item(  # 故意不带 image，模拟 R98 之前的入库快照
            BAG_OUTFIT, 300011, "新手木剑", 3002, level=1, equip_slot=4,
            attack=8, gear_score=20)
        self.assertNotIn("image", old_save)
        self.store.bag_set(self.role_id, BAG_OUTFIT, 5, old_save)

        self.sock.sendall(game_frame(24, bytes([0, 5])))
        expect(self.sock, 24)
        r = Reader(expect(self.sock, 248))
        self.assertEqual(r.u8(), 3)              # spriteType = 玩家
        self.assertEqual(r.i32(), self.role_id)
        r.u8()                                   # weaponType（本职业列）
        r.i16()                                  # objDataId
        self.assertEqual(r.u8(), 1)              # outlineFlag
        count = r.u8()
        imgs = [r.i16() for _ in range(count)]
        self.assertEqual(count, 12)
        # 贴图 id 会随 items.json 调整；断言与配置一致，而不是写死某个 img。
        self.assertEqual(imgs[4], item_image({"id": 300011}))

    def test_equip_missing_item(self):
        self.sock.sendall(game_frame(24, bytes([0, 9])))
        self.assertEqual(expect(self.sock, 24), bytes([0xFF]))

    def test_join_carries_equipped_item(self):
        equip = {0: self.armor}
        plain = join_game_payload(self.store.role(self.role_id), "新手村")
        with_item = join_game_payload(self.store.role(self.role_id), "新手村", equip)
        w = Writer()
        write_goods(w, self.armor)
        # present(0→1) + binded + goods + 特效 count
        self.assertEqual(len(with_item) - len(plain), len(w.data()) + 2)


class TestRemoveGoods(BaseGameCase):
    def setUp(self):
        super().setUp()
        self.store.bag_set(self.role_id, BAG_DRUG, 4,
                           make_item(BAG_DRUG, 100001, "金创药", 1001, num=3))
        bound = make_item(BAG_MATERIAL, 200001, "兽皮", 2001, num=2, flags=1)
        self.store.bag_set(self.role_id, BAG_MATERIAL, 1, bound)
        self.login_join()

    @staticmethod
    def remove_frame(role_id, confirm, bag_type, slots):
        return (struct.pack(">h", 1001) + struct.pack(">i", role_id)
                + bytes([confirm, bag_type, len(slots)]) + bytes(slots))

    def test_discard_unbound(self):
        self.sock.sendall(game_frame(38, self.remove_frame(self.role_id, 0, BAG_DRUG, [4])))
        self.assertEqual(expect(self.sock, 38), bytes([1, 0, 1, 4]))
        self.assertEqual(self.store.bag_entries(self.role_id, BAG_DRUG), [])

    def test_bound_needs_confirm(self):
        frame = self.remove_frame(self.role_id, 0, BAG_MATERIAL, [1])
        self.sock.sendall(game_frame(38, frame))
        self.assertEqual(expect(self.sock, 38), bytes([1, 1]))
        self.assertTrue(self.store.bag_entries(self.role_id, BAG_MATERIAL))

        frame = self.remove_frame(self.role_id, 1, BAG_MATERIAL, [1])
        self.sock.sendall(game_frame(38, frame))
        self.assertEqual(expect(self.sock, 38), bytes([1, 0, 1, 1]))
        self.assertEqual(self.store.bag_entries(self.role_id, BAG_MATERIAL), [])

    def test_discard_missing(self):
        self.sock.sendall(game_frame(38, self.remove_frame(self.role_id, 0, BAG_DRUG, [9])))
        r = Reader(expect(self.sock, 38))
        self.assertEqual(r.u8(), 0)
        self.assertEqual(r.string(), "物品不存在")
        self.assertEqual(r.remaining(), 0)


class TestNpcTalkAndAbandon(BaseGameCase):
    def setUp(self):
        super().setUp()
        self.store.quest_set(self.role_id, quests.QUEST_ID, 0, 0)
        self.login_join()

    def test_npc_talk_pairs(self):
        npc_id = 900000 + 1001 * 10
        self.sock.sendall(game_frame(73, struct.pack(">i", npc_id)))
        r = Reader(expect(self.sock, 73))
        self.assertEqual(r.u8(), 0)
        count = r.u8()
        self.assertGreaterEqual(count, 1)
        for _ in range(count):
            label, text = r.string(), r.string()
            self.assertTrue(label)
            self.assertTrue(text)
        self.assertEqual(r.remaining(), 0)

    def test_abandon_quest(self):
        self.sock.sendall(game_frame(124, struct.pack(">i", quests.QUEST_ID)))
        self.assertEqual(expect(self.sock, 124), b"\x01")
        self.assertNotIn(quests.QUEST_ID, self.store.quests(self.role_id))

        self.sock.sendall(game_frame(124, struct.pack(">i", quests.QUEST_ID)))
        self.assertEqual(expect(self.sock, 124), b"\x00")


if __name__ == "__main__":
    unittest.main()
