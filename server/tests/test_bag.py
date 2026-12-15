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
from zjh.inventory import (
    BAG_DRUG, BAG_MATERIAL, BAG_OUTFIT, bag_payload, make_item,
    update_goods_payload,
)
from core.buffer import Reader
from game.world.scene_manager import SceneIndex
from core.db import Store

SCN_DIR = os.path.join(REPO, "work", "res", "resources", "data", "scn")
JOIN_PUSHES = [7, 609, 441, 2, 27, 33, 28, 29, 30, 31, 44, 125, 32]


def read_goods(r: Reader) -> dict:
    item = {"type": r.u8()}
    item["id"] = r.i32()
    item["name"] = r.string()
    item["icon"] = r.i16()
    item["level"] = r.u8()
    item["can_use"] = r.u8()
    item["flags"] = r.u8()
    item["num"] = r.u8()
    item["sub_type"] = r.u8()
    if item["type"] == BAG_OUTFIT:
        item["max_hole"] = r.u8()
        item["holes"] = r.u8()
        item["up_grade"] = r.u8()
        item["stars"] = [r.u8() for _ in range(r.u8())]
        item["gear_score"] = r.i32()
        item["breakage"] = r.u8()
        item["image"] = r.i16()
    return item


class TestBagStore(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.db_path = os.path.join(self.tmp.name, "zjh.db")
        self.store = Store(self.db_path)
        self.uid = self.store.login_or_create("bag", "pw")
        self.role = self.store.create_role(self.uid, "背包侠", 0, 0, 3001, 4001)

    def tearDown(self):
        self.store.close()
        self.tmp.cleanup()

    def test_add_merge_delete_and_reload(self):
        potion = make_item(BAG_DRUG, 100001, "金创药", 1001, num=2)
        slot, new = self.store.bag_add(int(self.role["role_id"]), BAG_DRUG, potion)
        self.assertTrue(new)
        slot2, new2 = self.store.bag_add(int(self.role["role_id"]), BAG_DRUG, potion)
        self.assertFalse(new2)
        self.assertEqual(slot, slot2)
        entries = self.store.bag_entries(int(self.role["role_id"]), BAG_DRUG)
        self.assertEqual(entries[0][1]["num"], 4)

        self.store.close()
        self.store = Store(self.db_path)
        entries = self.store.bag_entries(int(self.role["role_id"]), BAG_DRUG)
        self.assertEqual(entries[0][0], slot)
        self.assertEqual(entries[0][1]["num"], 4)

        self.store.bag_delete(int(self.role["role_id"]), BAG_DRUG, slot)
        self.assertEqual(self.store.bag_entries(int(self.role["role_id"]), BAG_DRUG), [])

    def test_goods_payload_roundtrip(self):
        potion = make_item(BAG_DRUG, 100001, "金创药", 1001, num=3)
        payload = bag_payload(BAG_DRUG, [(2, potion)])
        r = Reader(payload)
        self.assertEqual(r.u8(), 20)
        self.assertEqual(r.u8(), 1)
        self.assertEqual(r.u8(), 2)
        parsed = read_goods(r)
        self.assertEqual((parsed["type"], parsed["id"], parsed["num"]),
                         (BAG_DRUG, 100001, 3))
        self.assertEqual(r.remaining(), 0)

        outfit = make_item(BAG_OUTFIT, 300001, "青锋剑", 3001, level=5,
                           max_hole=2, holes=1, up_grade=1, stars=[1],
                           gear_score=88, breakage=0, image=117)
        payload = bag_payload(BAG_OUTFIT, [(4, outfit)])
        r = Reader(payload)
        r.u8(); r.u8()
        parsed = read_goods(r)
        self.assertEqual(r.u8(), 4)          # 装备包：Goods 在前，slot 在后
        self.assertEqual(parsed["up_grade"], 1)
        self.assertEqual(parsed["gear_score"], 88)
        self.assertEqual(r.remaining(), 0)

    def test_update_goods_four_ops(self):
        potion = make_item(BAG_DRUG, 100001, "金创药", 1001, num=1)
        material = make_item(BAG_MATERIAL, 200001, "兽皮", 2001, num=2)
        payload = update_goods_payload([
            {"op": 0, "slot": 1, "item": potion},
            {"op": 1, "bag_type": BAG_DRUG, "slot": 1, "num": 5},
            {"op": 2, "bag_type": BAG_MATERIAL, "slot": 2},
            {"op": 3, "slot": 3, "item": material},
        ])
        r = Reader(payload)
        self.assertEqual(r.u8(), 4)
        self.assertEqual(r.u8(), 0)
        self.assertEqual(r.u8(), 1)
        read_goods(r)
        self.assertEqual((r.u8(), r.u8(), r.u8(), r.u8()), (1, 1, 1, 5))
        self.assertEqual((r.u8(), r.u8(), r.u8()), (2, 2, 2))
        self.assertEqual(r.u8(), 3)
        self.assertEqual(r.u8(), 3)          # op3 后为 slot
        read_goods(r)
        self.assertEqual(r.remaining(), 0)


class TestBagSnapshotOnJoin(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        self.uid = self.store.login_or_create("bagjoin", "pw")
        self.role = self.store.create_role(self.uid, "背包进服", 0, 0, 3001, 4001)
        self.role_id = int(self.role["role_id"])
        self.store.bag_set(self.role_id, BAG_DRUG, 3,
                           make_item(BAG_DRUG, 100001, "金创药", 1001, num=7))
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

    def test_join_sends_bag_snapshots(self):
        self.sock.sendall(game_frame(277, struct.pack(">h", 0) + bytes([1, 9, 0, 64])
                                     + sstr("0001") + struct.pack(">i", self.uid) + sstr("pw")))
        expect(self.sock, 277)
        self.sock.sendall(game_frame(6, bytes([1, 9, 0, 61]) + sstr("0001")
                                     + struct.pack(">i", self.uid) + sstr("pw")
                                     + struct.pack(">i", self.role_id)))
        payloads = {}
        for want in JOIN_PUSHES:
            payloads[want] = expect(self.sock, want)

        # 28/30/31 空包：maxSlots=20, cnt=0
        for cmd in (28, 30, 31):
            self.assertEqual(payloads[cmd], bytes([20, 0]))
        self.assertEqual(len(payloads[44]), 2)
        self.assertEqual(payloads[44][0], 20)

        r = Reader(payloads[29])
        self.assertEqual(r.u8(), 20)
        self.assertEqual(r.u8(), 1)
        self.assertEqual(r.u8(), 3)                 # 药包：slot 在前
        goods = read_goods(r)
        self.assertEqual((goods["type"], goods["id"], goods["num"]),
                         (BAG_DRUG, 100001, 7))
        self.assertEqual(r.remaining(), 0)


class TestBagTidyAndQuality(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        self.uid = self.store.login_or_create("tidy", "pw")
        self.role = self.store.create_role(self.uid, "整理侠", 0, 0, 3001, 4001)
        self.role_id = int(self.role["role_id"])
        self.store.bag_set(self.role_id, BAG_DRUG, 0,
                           make_item(BAG_DRUG, 100001, "金创药", 1001, num=7))
        self.store.bag_set(self.role_id, BAG_DRUG, 1,
                           make_item(BAG_DRUG, 100001, "金创药", 1001, num=2))
        self.store.bag_set(self.role_id, BAG_DRUG, 4,
                           make_item(BAG_DRUG, 100002, "补气散", 1002, num=3))
        self.store.bag_set(self.role_id, BAG_DRUG, 5,
                           make_item(BAG_DRUG, 100003, "还魂丹", 1003, num=1))
        self.scenes = SceneIndex(SCN_DIR, {"1001": "新手村"})
        self.game = RunningGame(self.store, self.scenes)
        self.sock = self.game.connect()
        self.sock.sendall(game_frame(277, struct.pack(">h", 0) + bytes([1, 9, 0, 64])
                                     + sstr("0001") + struct.pack(">i", self.uid) + sstr("pw")))
        expect(self.sock, 277)
        self.sock.sendall(game_frame(6, bytes([1, 9, 0, 61]) + sstr("0001")
                                     + struct.pack(">i", self.uid) + sstr("pw")
                                     + struct.pack(">i", self.role_id)))
        for want in JOIN_PUSHES:
            expect(self.sock, want)

    def tearDown(self):
        try:
            self.sock.close()
        finally:
            self.game.close()
            self.store.close()
            self.tmp.cleanup()

    def _parse_tidy(self, payload: bytes) -> list[tuple[int, dict]]:
        r = Reader(payload)
        self.assertEqual(r.u8(), 1)
        out = []
        for _ in range(r.u8()):
            slot = r.u8()
            out.append((slot, read_goods(r)))
        self.assertEqual(r.remaining(), 0)
        return out

    def test_merge_same_item(self):
        self.sock.sendall(game_frame(263, bytes([BAG_DRUG, 0, 0, 1])))
        got = self._parse_tidy(expect(self.sock, 263))
        self.assertEqual([(s, g["id"], g["num"]) for s, g in got], [(0, 100001, 9)])
        bag = self.store.bag(self.role_id)
        self.assertNotIn((BAG_DRUG, 1), bag)
        self.assertEqual(bag[(BAG_DRUG, 0)]["num"], 9)

    def test_swap_different_items(self):
        self.sock.sendall(game_frame(263, bytes([BAG_DRUG, 0, 4, 5])))
        got = self._parse_tidy(expect(self.sock, 263))
        self.assertEqual([(s, g["id"]) for s, g in got], [(4, 100003), (5, 100002)])
        bag = self.store.bag(self.role_id)
        self.assertEqual((bag[(BAG_DRUG, 4)]["id"], bag[(BAG_DRUG, 4)]["num"]),
                         (100003, 1))
        self.assertEqual((bag[(BAG_DRUG, 5)]["id"], bag[(BAG_DRUG, 5)]["num"]),
                         (100002, 3))

    def test_split_stack(self):
        self.sock.sendall(game_frame(263, bytes([BAG_DRUG, 1, 0, 3])))
        got = self._parse_tidy(expect(self.sock, 263))
        self.assertEqual([(s, g["id"], g["num"]) for s, g in got],
                         [(0, 100001, 4), (2, 100001, 3)])
        bag = self.store.bag(self.role_id)
        self.assertEqual(bag[(BAG_DRUG, 0)]["num"], 4)
        self.assertEqual(bag[(BAG_DRUG, 2)]["num"], 3)

    def test_invalid_slot_rejected_without_mutation(self):
        # posStart 为空 → 拒签；合法「拖到空格」由 test_move_to_empty_slot 覆盖。
        self.sock.sendall(game_frame(263, bytes([BAG_DRUG, 0, 9, 10])))
        self.assertEqual(expect(self.sock, 263), b"\x00")
        self.assertEqual(self.store.bag(self.role_id)[(BAG_DRUG, 0)]["num"], 7)

    def test_move_to_empty_slot(self):
        self.sock.sendall(game_frame(263, bytes([BAG_DRUG, 0, 0, 9])))
        got = self._parse_tidy(expect(self.sock, 263))
        self.assertEqual([(s, g["id"], g["num"]) for s, g in got], [(9, 100001, 7)])
        bag = self.store.bag(self.role_id)
        self.assertNotIn((BAG_DRUG, 0), bag)
        self.assertEqual(bag[(BAG_DRUG, 9)]["num"], 7)

    def test_quality_echo(self):
        self.sock.sendall(game_frame(268, bytes([2])))
        self.assertEqual(expect(self.sock, 268), bytes([2]))


if __name__ == "__main__":
    unittest.main()
