"""quests.py 报文布局单测（118/120/122/123）。

布局依据客户端解析点：
  118 GameWorld.processNpcMissionDesMessage (GameWorld.java:5923-6019)
  120 GameWorld.processNpcFunctionListMessage (GameWorld.java:5444-5521)
  122 GameWorld.processAcceptMissionMessage (GameWorld.java:1855-1880)
  123 GameWorld.processDeliverMissionMessage (GameWorld.java:2608-2665)
"""

import os
import struct
import sys
import tempfile
import unittest
from types import SimpleNamespace

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))

from zjh import quests
from core.buffer import Reader
from core.db import Store
from game.handlers import quest_npc


def parse_mission_des(payload):
    """按客户端顺序拆 118，reader 必须正好读尽。"""
    r = Reader(payload)
    out = {
        "get_or_give": r.u8(),
        "quest_id": r.i32(),
        "star": r.u8(),
        "name": r.string(),
        "level": r.i16(),
        "type": r.u8(),
        "order_type": r.u8(),
        "accept_msg": r.string(),
        "complete_msg": r.string(),
    }
    out["accept_cond"] = [r.string() for _ in range(r.u8())]
    out["finish_cond"] = [
        (r.string(), r.i32(), r.i32(), r.string()) for _ in range(r.u8())
    ]
    out["reward_cnt"] = r.u8()
    out["talk"] = r.string()
    out["remaining"] = r.remaining()
    return out


class TestMissionDes(unittest.TestCase):
    def test_layout_acceptable(self):
        d = parse_mission_des(quests.npc_mission_des_payload(2, 0))
        self.assertEqual(d["remaining"], 0)
        self.assertEqual(d["get_or_give"], 2)
        self.assertEqual(d["quest_id"], quests.QUEST_ID)
        self.assertEqual(d["name"], quests.QUEST_NAME)
        self.assertEqual(d["star"], 1)
        self.assertEqual(d["level"], 1)
        self.assertEqual(d["accept_cond"], [])
        self.assertEqual(d["finish_cond"], [(quests.get_quest(quests.QUEST_ID)["condition"],
                                             quests.QUEST_TOTAL, 0, "\u53ea")])
        self.assertEqual(d["reward_cnt"], 0)

    def test_progress_and_deliverable(self):
        d = parse_mission_des(quests.npc_mission_des_payload(0, 2))
        self.assertEqual(d["remaining"], 0)
        self.assertEqual(d["get_or_give"], 0)
        self.assertEqual(d["finish_cond"][0][2], 2)

    def test_progress_clamped(self):
        d = parse_mission_des(quests.npc_mission_des_payload(0, 99))
        self.assertEqual(d["finish_cond"][0][2], quests.QUEST_TOTAL)

    def test_texts_are_real_chinese(self):
        """回归：补丁脚本曾把中文写成 '?'，客户端显示 ????。"""
        d = parse_mission_des(quests.npc_mission_des_payload(3, 1))
        for key in ("name", "accept_msg", "complete_msg", "talk"):
            text = d[key]
            self.assertTrue(text, key)
            self.assertNotIn("?", text, key)
            self.assertNotIn("\ufffd", text, key)


class TestFuncList(unittest.TestCase):
    def _parse(self, payload):
        r = Reader(payload)
        welcome = r.string()
        groups = []
        for idx in range(5):
            n = r.u8()
            items = []
            for _ in range(n):
                quest_id = r.i32()
                name = r.string()
                zhu = r.u8() if idx in (0, 3, 4) else None
                items.append((quest_id, name, zhu))
            groups.append(items)
        func_cnt = r.u16()
        return welcome, groups, func_cnt, r.remaining()

    def test_groups_and_zhuxian_byte(self):
        groups = [[], [], [], [(quests.QUEST_ID, quests.QUEST_NAME)], []]
        welcome, got, func_cnt, left = self._parse(
            quests.npc_func_list_payload("\u5c11\u4fa0", groups)
        )
        self.assertEqual(welcome, "\u5c11\u4fa0")
        self.assertEqual(left, 0)
        self.assertEqual(func_cnt, 0)
        self.assertEqual(got[3], [(quests.QUEST_ID, quests.QUEST_NAME, 1)])
        self.assertEqual([g for i, g in enumerate(got) if i != 3], [[], [], [], []])

    def test_zhuxian_zero_appends_task_tag(self):
        """ZhuXian=0 时客户端会补 [任务]，主线传 1。"""
        groups = [[] for _ in range(5)]
        groups[0].append((quests.QUEST_ID, quests.QUEST_NAME))
        _, got, _, left = self._parse(quests.npc_func_list_payload("w", groups))
        self.assertEqual(left, 0)
        self.assertEqual(got[0][0][2], 1)


class TestAcceptDeliver(unittest.TestCase):
    def test_accept_ok_carries_role_quest(self):
        body = quests.accept_payload(True, quests.role_quest_payload())
        self.assertEqual(body[0], 0)
        r = Reader(body[1:])
        self.assertEqual(r.u8(), 0)                 # RoleQuest.type
        self.assertEqual(r.i32(), quests.QUEST_ID)

    def test_accept_error_is_string(self):
        from core.buffer import Reader as R
        body = quests.accept_payload(False, error="\u5df2\u63a5")
        self.assertEqual(body[0], 1)
        self.assertEqual(R(body[1:]).string(), "\u5df2\u63a5")

    def test_deliver_no_next_quest(self):
        body = quests.deliver_payload()
        self.assertEqual(body[0], 0)
        self.assertEqual(Reader(body[1:]).i32(), 0)


class _DeliverHandler:
    def __init__(self, store, role_id):
        self.store = store
        self.role_id = role_id
        self.sent = []
        self.server = SimpleNamespace(scene_extras=False)

    def send(self, cmd, payload=b""):
        self.sent.append((int(cmd), payload))

    def bag_item(self, bag_type, slot):
        return self.store.bag(self.role_id).get((int(bag_type), int(slot)))


class TestDeliverRewardItem(unittest.TestCase):
    """Cmd 123 必须按 quests.json 的 reward_item_id/num 真发物品。"""

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        uid = self.store.login_or_create("deliver", "pw")
        self.role = self.store.create_role(uid, "交任务侠", 0, 0, 3001, 4001)
        self.role_id = int(self.role["role_id"])

    def tearDown(self):
        self.store.close()
        self.tmp.cleanup()

    def _deliver(self, quest_id: int, item_id: int, num: int):
        self.store.quest_set(self.role_id, quest_id, 1, 1)
        handler = _DeliverHandler(self.store, self.role_id)
        payload = struct.pack(">ii", 0, quest_id) + b"\x00"
        quest_npc.on_deliver_quest(handler, payload)
        items = self.store.bag(self.role_id)
        got = [(g["id"], int(g.get("num", 1))) for g in items.values()
               if int(g["id"]) == item_id]
        self.assertEqual(got, [(item_id, num)])
        self.assertEqual(self.store.quests(self.role_id)[quest_id]["state"], 2)
        self.assertIn(68, [cmd for cmd, _ in handler.sent])

    def test_first_quest_gives_newbie_sword(self):
        self._deliver(100001, 300011, 1)

    def test_high_quest_gives_dragon_sword(self):
        self._deliver(101101, 300014, 1)


if __name__ == "__main__":
    unittest.main()
