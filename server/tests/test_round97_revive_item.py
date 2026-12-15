"""第 97 轮回归：原地复活消耗 100019「原地复活丹」，传送与回城复活不消耗。"""

from __future__ import annotations

import os
import struct
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, os.path.dirname(HERE))
sys.path.insert(0, HERE)

from game.handlers import combat, scene_move  # noqa: E402
from zjh.inventory import item_from_config  # noqa: E402


class _Store:
    """只保留背包与角色读写的最小桩，bag 结构照 Store.bag 的 {(btype, slot): goods}。"""

    def __init__(self, bag=None) -> None:
        self._bag = dict(bag or {})
        self.vitals: list[dict] = []
        self.position = None

    def role(self, role_id):
        return {"role_id": role_id, "max_hp": 100, "max_mp": 80, "hp": 0, "mp": 0}

    def update_vitals(self, role_id, **kw):
        self.vitals.append(kw)

    def update_position(self, role_id, x, y, scene_id):
        self.position = (role_id, x, y, scene_id)

    def bag(self, role_id):
        return dict(self._bag)

    def bag_entries(self, role_id, bag_type):
        return sorted(
            ((slot, dict(g)) for (bt, slot), g in self._bag.items() if bt == bag_type),
            key=lambda p: p[0],
        )

    def bag_set(self, role_id, bag_type, slot, goods):
        self._bag[(bag_type, slot)] = dict(goods)

    def bag_delete(self, role_id, bag_type, slot):
        self._bag.pop((bag_type, slot), None)


class _Monsters:
    def clear_aggro_for(self, role_id):
        return None

    def release_near(self, scene_id, x, y, scenes=None, radius=None):
        return []


class _Scenes:
    def is_walkable(self, scene_id, x, y, margin=0):
        return True

    def nearest_walkable(self, scene_id, x, y, margin=1):
        return x, y

    def resolve(self, scene_id, area_id):
        return (scene_id + 1, 0, 300, 300)


class _Handler:
    def __init__(self, bag=None) -> None:
        self.role_id = 9
        self.scene_id = 1001
        self.x, self.y = 600, 600
        self.store = _Store(bag)
        self.scenes = _Scenes()
        self.death_by = "monster"
        self.invuln_until = 0.0
        self.sent: list[tuple[int, bytes]] = []
        self.server = type("S", (), {"monsters": _Monsters()})()

    def send(self, cmd, payload=b""):
        self.sent.append((int(cmd), payload))

    def map_name(self, scene_id):
        return "新手村"


REVIVE_ITEM = {"id": 100019, "num": 1}


class TestReliveConsumesItem(unittest.TestCase):
    def test_no_item_blocks_relive_without_touching_vitals(self):
        h = _Handler()
        combat.on_relive(h, b"\x01")
        self.assertEqual(h.sent[0][0], 40)
        self.assertEqual(h.sent[0][1][:1], b"\xfe")
        self.assertEqual(h.store.vitals, [])           # 不许满血白送
        self.assertEqual(h.x, 600)                    # 也不许偷偷挪位
        self.assertEqual(h.invuln_until, 0.0)

    def test_stack_of_two_consumes_one(self):
        h = _Handler(bag={(1, 3): {"id": 100019, "num": 2}})
        combat.on_relive(h, b"\x01")
        self.assertEqual(h.store.bag(9)[(1, 3)]["num"], 1)
        self.assertEqual([c for c, _ in h.sent], [68, 40, 140])
        # 68 包：u8 条数 | op=1 | bag_type | slot | num
        self.assertEqual(h.sent[0][1][:5], bytes([1, 1, 1, 3, 1]))
        self.assertEqual(h.sent[1][1], b"\x01")            # 成功包
        self.assertEqual(h.store.vitals[0]["hp"], 100)
        self.assertEqual(h.store.vitals[0]["mp"], 80)

    def test_last_item_deletes_slot(self):
        h = _Handler(bag={(0, 7): dict(REVIVE_ITEM)})
        combat.on_relive(h, b"\x01")
        self.assertNotIn((0, 7), h.store.bag(9))
        self.assertEqual(h.sent[0][0], 68)
        # 68 包：u8 条数 | op=2 | bag_type | slot
        self.assertEqual(h.sent[0][1][:4], bytes([1, 2, 0, 7]))
        self.assertEqual(h.sent[1][1], b"\x01")

    def test_town_relive_is_free(self):
        h = _Handler()
        combat.on_relive(h, b"\x02")
        self.assertEqual(h.store.vitals[0]["hp"], 100)
        self.assertNotIn(68, [c for c, _ in h.sent])

    def test_town_relive_does_not_eat_item(self):
        h = _Handler(bag={(1, 1): dict(REVIVE_ITEM)})
        combat.on_relive(h, b"\x02")
        self.assertEqual(h.store.bag(9)[(1, 1)]["num"], 1)


class TestTransferIsFree(unittest.TestCase):
    def test_transfer_neither_costs_money_nor_item(self):
        h = _Handler(bag={(1, 1): dict(REVIVE_ITEM)})
        scene_move.on_transfer(h, b"\x01")
        self.assertNotIn(68, [c for c, _ in h.sent])
        self.assertEqual(h.store.bag(9)[(1, 1)]["num"], 1)
        self.assertEqual((h.scene_id, h.x, h.y), (1002, 300, 300))


class TestItemConfig(unittest.TestCase):
    def test_revive_item_exists_in_config(self):
        item = item_from_config(100019)      # 缺条目会抛 KeyError
        self.assertEqual(int(item.get("revive", 0)), 1)

    def test_revive_item_is_sold_by_pharmacy(self):
        # 消耗改严之后必须能买到，否则原地复活永久不可用。
        from game.handlers import quest_npc

        self.assertIn(100019, quest_npc.SHOP_GOODS_BY_NPC["药师"])


class TestReliveLive(unittest.TestCase):
    """走真实 socket：买丹 → 原地复活扣 1 颗 → 再复活被 0xFE 拒绝。"""

    def setUp(self):
        from core.db import Store
        from game.world.scene_manager import SceneIndex
        from support import RunningGame, expect, game_frame, sstr

        self.expect, self.frame, self.sstr = expect, game_frame, sstr
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        self.uid = self.store.login_or_create("revive97", "pw")
        scenes = SceneIndex(os.path.join(REPO, "work", "res", "resources", "data", "scn"),
                            {"1001": "新手村"})
        self.game = RunningGame(self.store, scenes, {"respawn_seconds": 600})
        self.sock = self.game.connect()
        self._login()
        self.role_id = self._create_role()
        self._join()

    def tearDown(self):
        try:
            self.sock.close()
        finally:
            self.game.close()
            self.store.close()
            self.tmp.cleanup()

    def _send(self, cmd, payload=b""):
        self.sock.sendall(self.frame(cmd, payload))

    def _login(self):
        self._send(277, struct.pack(">h", 0) + bytes([1, 9, 0, 64])
                   + self.sstr("0001") + struct.pack(">i", self.uid) + self.sstr("pw"))
        self.assertEqual(self.expect(self.sock, 277), b"\x01\x00\x00")

    def _create_role(self):
        self._send(16, self.sstr("复活丹测试") + bytes([0, 1])
                   + struct.pack(">h", 3003) + struct.pack(">h", 4003))
        payload = self.expect(self.sock, 16)
        self.assertEqual(payload[0], 1)
        return struct.unpack_from(">i", payload, 1)[0]

    def _join(self):
        self._send(6, bytes([1, 9, 0, 61]) + self.sstr("0001")
                   + struct.pack(">i", self.uid) + self.sstr("pw")
                   + struct.pack(">i", self.role_id))
        for want in (7, 609, 441, 2, 27, 33, 28, 29, 30, 31, 44, 125, 32):
            self.expect(self.sock, want)

    def _count_pills(self):
        return sum(int(g["num"]) for (_bt, _s), g in self.store.bag(self.role_id).items()
                   if int(g["id"]) == 100019)

    def test_buy_then_relive_consumes_pill(self):
        # 药师只在 1015/1017/1018 三张图；先世界地图传送到 1015（mode 3 不消耗材料）。
        self._send(8, bytes([3]) + struct.pack(">h", 1015))
        self.assertEqual(self.expect(self.sock, 8)[:1], b"\x00")
        self.expect(self.sock, 32)
        yao = 900000 + 1015 * 10 + 5
        self.store.update_vitals(self.role_id, money=2000)
        self._send(74, struct.pack(">i", yao) + bytes([0, 1, 1])
                   + struct.pack(">ih", 100019, 1))
        r = self.expect(self.sock, 74)
        self.assertEqual((r[0], r[1]), (1, 0), "购买失败，100019 不在药师货架")
        self.assertEqual(struct.unpack_from(">q", r, 2)[0], 800)
        self.assertEqual(self._count_pills(), 1)

        self._send(40, b"\x01")
        self.assertEqual(self.expect(self.sock, 40, skip=(68, 125, 140))[:1], b"\x01")
        self.assertEqual(self._count_pills(), 0)

        self._send(40, b"\x01")
        self.assertEqual(self.expect(self.sock, 40, skip=(68, 125, 140))[:1], b"\xfe")

    def test_new_role_gets_teleport_pills(self):
        # 传送（Cmd 8 mode 5）消耗 100004 轻功丹，新号必须自带，否则永远提示没有。
        pills = sum(int(g["num"]) for (_bt, _s), g in self.store.bag(self.role_id).items()
                    if int(g["id"]) == 100004)
        self.assertGreater(pills, 0)


if __name__ == "__main__":
    unittest.main()
