"""第 99 轮回归：原服新手引导链（883000–883007）按事件推进。

任务名来自客户端 Constants.QUEST_NAMES，事件类型写在 quests.json 的
event 字段：talk / equip / quick_use / cheats / kill / use_gift。
"""

from __future__ import annotations

import os
import sys
import tempfile
import unittest
from types import SimpleNamespace

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))

from core.buffer import Writer  # noqa: E402
from core.db import Store  # noqa: E402
from game.handlers import cultivation, inventory, quest_npc, quick_use  # noqa: E402
from game.world.scene_manager import scene_npc_id  # noqa: E402
from zjh.inventory import (  # noqa: E402
    BAG_DRUG,
    BAG_MATERIAL,
    BAG_MISC,
    BAG_OUTFIT,
    item_from_config,
)


class _Handler:
    def __init__(self, store: Store, role_id: int) -> None:
        self.store = store
        self.role_id = role_id
        self.scene_id = 1001          # 新手村，碧桃是第 0 个 NPC
        self.x, self.y = 121, 163
        self.scenes = None
        self.server = SimpleNamespace(scene_extras=False)
        self.talk_npc_id = 0
        self.sent: list[tuple[int, bytes]] = []

    def send(self, cmd, payload=b""):
        self.sent.append((int(cmd), bytes(payload)))

    def bag_item(self, bag_type, slot):
        return self.store.bag(self.role_id).get((int(bag_type), int(slot)))


def _qid_bytes(qid: int) -> bytes:
    return int(qid).to_bytes(4, "big", signed=True)


class TestNewbieQuestChain(unittest.TestCase):
    def setUp(self) -> None:
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        uid = self.store.login_or_create("r99", "pw")
        role = self.store.create_role(uid, "任务测试", 0, 0)
        self.role_id = int(role["role_id"])
        self.h = _Handler(self.store, self.role_id)
        # 原服 1001 顺序：世隐/冰/宓/泉乐/申婆婆/碧桃，碧桃是 index 5。
        self.bitao_id = scene_npc_id(1001, 5)

    def tearDown(self) -> None:
        self.store.close()
        self.tmp.cleanup()

    def _entry(self, qid: int) -> dict:
        return self.store.quests(self.role_id).get(int(qid)) or {}

    def test_accept_first_quest(self) -> None:
        quest_npc.on_accept_quest(self.h, _qid_bytes(883000))
        self.assertEqual(self.h.sent[-1][0], 122)
        # 122 成功是 byte 0 + RoleQuest；失败才是 byte 1 + string
        self.assertEqual(self.h.sent[-1][1][0], 0)
        self.assertGreater(len(self.h.sent[-1][1]), 8)
        self.assertEqual(int(self._entry(883000)["state"]), 0)

    def test_kill_does_not_advance_talk_quest(self) -> None:
        # 旧实现里击杀会推进所有 state==0 任务，交谈任务会凭空完成。
        self.store.quest_set(self.role_id, 883000, 0, 0)
        quest_npc.advance_quest(self.h)
        self.assertEqual(int(self._entry(883000)["progress"]), 0)

    def test_talk_advances_first_quest(self) -> None:
        self.store.quest_set(self.role_id, 883000, 0, 0)
        self.h.talk_npc_id = self.bitao_id
        quest_npc.on_quest_talk(self.h, b"")
        self.assertEqual(int(self._entry(883000)["state"]), 1)
        self.assertTrue(any(cmd == 42 for cmd, _ in self.h.sent))

    def test_equip_advances_outfit_quest(self) -> None:
        self.store.quest_set(self.role_id, 883001, 0, 0)
        slot, _ = self.store.bag_add(
            self.role_id, BAG_OUTFIT, item_from_config(300021, num=1)
        )
        inventory.on_change_outfit(self.h, bytes([0, slot]))
        self.assertEqual(int(self._entry(883001)["state"]), 1)

    def test_quick_use_submit_advances(self) -> None:
        self.store.quest_set(self.role_id, 883002, 0, 0)
        w = Writer()
        w.u8(1)          # cnt
        w.u8(0)          # slot
        w.u8(2)          # type = 普攻
        w.i32(1)         # skill id
        quick_use.on_change_quick_use(self.h, w.data())
        self.assertEqual(int(self._entry(883002)["state"]), 1)

    def test_cheats_save_advances(self) -> None:
        self.store.quest_set(self.role_id, 883003, 0, 0)
        cultivation.on_cheats_save(self.h, bytes([1]) + (1).to_bytes(2, "big", signed=True))
        self.assertEqual(int(self._entry(883003)["state"]), 1)

    def test_gift_opens_and_advances(self) -> None:
        self.store.quest_set(self.role_id, 883006, 0, 0)
        slot, _ = self.store.bag_add(
            self.role_id, BAG_MISC, item_from_config(100090, num=1)
        )
        payload = (
            bytes([1])
            + (0).to_bytes(4, "big", signed=True)
            + bytes([slot, 1])
            + (100090).to_bytes(4, "big", signed=True)
        )
        inventory.on_use_misc(self.h, payload)

        self.assertIsNone(self.h.bag_item(BAG_MISC, slot))
        outfit = [it["id"] for _, it in self.store.bag_entries(self.role_id, BAG_OUTFIT)]
        drugs = [it["id"] for _, it in self.store.bag_entries(self.role_id, BAG_DRUG)]
        materials = [
            it["id"] for _, it in self.store.bag_entries(self.role_id, BAG_MATERIAL)
        ]
        self.assertIn(300011, outfit)
        self.assertIn(100001, drugs)
        self.assertIn(100004, materials)
        self.assertEqual(int(self._entry(883006)["state"]), 1)
        self.assertTrue(any(cmd == 68 for cmd, _ in self.h.sent))


if __name__ == "__main__":
    unittest.main()
