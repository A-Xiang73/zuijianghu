"""T3 社交协议全覆盖单测：Cmd 46~52（好友/上下线/黑名单/仇人）与 Cmd 160（多频道聊天）。"""

from __future__ import annotations

import os
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
BASE = os.path.dirname(HERE)
sys.path.insert(0, BASE)

from core.buffer import Reader, Writer  # noqa: E402
from core.db import Store  # noqa: E402
from game import router  # noqa: E402
from game.handlers import activity, social  # noqa: E402
from game.server import GameHandler  # noqa: E402
from tests.test_p0_features import FakeHandler, FakeServer  # noqa: E402


class TestSocialProtocols(unittest.TestCase):
    def setUp(self) -> None:
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        self.server = FakeServer(self.store)
        u1 = self.store.login_or_create("soc_a", "pw")
        u2 = self.store.login_or_create("soc_b", "pw")
        u3 = self.store.login_or_create("soc_c", "pw")
        self.rid_a = int(self.store.create_role(u1, "令狐冲", job=0, sex=0)["role_id"])
        self.rid_b = int(self.store.create_role(u2, "任盈盈", job=1, sex=1)["role_id"])
        self.rid_c = int(self.store.create_role(u3, "东方不败", job=2, sex=0)["role_id"])
        self.ha = FakeHandler(self.server, self.rid_a, scene_id=1001, x=300, y=300)
        self.hb = FakeHandler(self.server, self.rid_b, scene_id=1001, x=320, y=300)
        self.hc = FakeHandler(self.server, self.rid_c, scene_id=1002, x=300, y=300)

    def tearDown(self) -> None:
        self.store.close()
        self.tmp.cleanup()

    def test_social_cmds_registered_and_bound(self) -> None:
        for cid in (46, 47, 48, 49, 50, 51, 52, 160):
            self.assertIn(cid, router.COMMANDS, f"Cmd {cid} missing in router.COMMANDS")
            method_name = router.COMMANDS[cid]
            self.assertTrue(
                hasattr(GameHandler, method_name),
                f"GameHandler missing {method_name} for Cmd {cid}",
            )

    def test_friends_list_manage_and_online_inform(self) -> None:
        # 1. Cmd 48: 添加不存在角色 -> -2；添加自己 -> -5
        social.on_friends_manage(self.ha, Writer().u8(0).string("不存在侠").data())
        self.assertEqual(Reader(self.ha.pop_sent(48)[0][1]).i8(), -2)

        social.on_friends_manage(self.ha, Writer().u8(0).string("令狐冲").data())
        self.assertEqual(Reader(self.ha.pop_sent(48)[0][1]).i8(), -5)

        # 2. Cmd 48: 正常添加好友任盈盈 -> 0, op=0, rid_b, name, 0, 0, online=1
        social.on_friends_manage(self.ha, Writer().u8(0).string("任盈盈").data())
        r = Reader(self.ha.pop_sent(48)[0][1])
        self.assertEqual((r.i8(), r.u8(), r.i32(), r.string()), (0, 0, self.rid_b, "任盈盈"))
        self.assertEqual((r.u8(), r.u8(), r.u8()), (0, 0, 1))

        # 重复添加 -> -1
        social.on_friends_manage(self.ha, Writer().u8(0).string("任盈盈").data())
        self.assertEqual(Reader(self.ha.pop_sent(48)[0][1]).i8(), -1)

        # 3. Cmd 46: 好友列表分页查询
        social.on_friends_list(self.ha, bytes([0, 10]))
        r46 = Reader(self.ha.pop_sent(46)[0][1])
        self.assertEqual((r46.u8(), r46.u8()), (1, 1))
        self.assertEqual((r46.i32(), r46.string()), (self.rid_b, "任盈盈"))
        self.assertEqual((r46.u8(), r46.u8(), r46.u8()), (0, 0, 1))

        # 4. Cmd 47: 好友在线态查询 + 上下线系统提醒
        social.on_friends_online_inform(self.ha, b"")
        r47 = Reader(self.ha.pop_sent(47)[0][1])
        self.assertEqual(r47.u8(), 1)
        self.assertEqual((r47.i32(), r47.string(), r47.u8()), (self.rid_b, "任盈盈", 1))

        notified = social.notify_friends_online(self.ha, online=True)
        self.assertEqual(notified, 1)
        chat_frames = self.hb.pop_sent(160)
        self.assertEqual(len(chat_frames), 1)
        self.assertIn("令狐冲 已上线".encode("utf-8"), chat_frames[0][1])

        # 5. Cmd 48: 删除好友 -> op=1，之后列表为 0
        social.on_friends_manage(self.ha, Writer().u8(1).string("任盈盈").data())
        r_del = Reader(self.ha.pop_sent(48)[0][1])
        self.assertEqual((r_del.i8(), r_del.u8(), r_del.i32()), (0, 1, self.rid_b))
        social.on_friends_list(self.ha, bytes([0, 10]))
        self.assertEqual(Reader(self.ha.pop_sent(46)[0][1]).u8(), 0)

    def test_blacklist_and_enemy_manage_and_mutex(self) -> None:
        # 先加东方不败进黑名单（Cmd 50）
        social.on_black_manage(self.ha, Writer().u8(0).string("东方不败").data())
        r50 = Reader(self.ha.pop_sent(50)[0][1])
        self.assertEqual((r50.i8(), r50.u8(), r50.i32(), r50.string(), r50.u8()), (0, 0, self.rid_c, "东方不败", 1))

        # 黑名单内角色不可加为好友 -> Cmd 48 返回 -4
        social.on_friends_manage(self.ha, Writer().u8(0).string("东方不败").data())
        self.assertEqual(Reader(self.ha.pop_sent(48)[0][1]).i8(), -4)

        # Cmd 49: 查询黑名单列表
        social.on_black_list(self.ha, b"")
        r49 = Reader(self.ha.pop_sent(49)[0][1])
        self.assertEqual(r49.u8(), 1)
        self.assertEqual((r49.i32(), r49.string(), r49.u8(), r49.u8()), (self.rid_c, "东方不败", 1, 1))

        # Cmd 52: 添加仇人 & Cmd 51: 仇人列表（含在线等级与门派名）
        social.on_enemy_operate(self.ha, Writer().u8(1).i32(self.rid_b).data())
        r52 = Reader(self.ha.pop_sent(52)[0][1])
        self.assertEqual((r52.u8(), r52.u8(), r52.i32(), r52.string()), (1, 1, self.rid_b, "任盈盈"))

        social.on_enemy_list(self.ha, bytes([0, 10]))
        r51 = Reader(self.ha.pop_sent(51)[0][1])
        self.assertEqual((r51.u8(), r51.u8(), r51.u8()), (0, 1, 1))
        self.assertEqual((r51.i32(), r51.string(), r51.u8()), (self.rid_b, "任盈盈", 1))
        self.assertGreaterEqual(r51.u8(), 1)
        self.assertEqual(r51.string(), "武当")

        # 移除仇人（Cmd 52 op=0）与移除黑名单（Cmd 50 op=1）
        social.on_enemy_operate(self.ha, Writer().u8(0).i32(self.rid_b).data())
        self.assertEqual(Reader(self.ha.pop_sent(52)[0][1]).u8(), 0)
        social.on_black_manage(self.ha, Writer().u8(1).string("东方不败").data())
        self.assertEqual(Reader(self.ha.pop_sent(50)[0][1]).i8(), 0)

    def test_chat_channels_private_blacklist_and_world(self) -> None:
        # 1. 世界频道 (channel=6)：全服 3 人均收到
        activity.on_chat(self.ha, Writer().u8(6).i32(self.rid_a).string("华山论剑见！").data())
        for h in (self.ha, self.hb, self.hc):
            msgs = h.pop_sent(160)
            self.assertEqual(len(msgs), 1)
            self.assertIn("华山论剑见！".encode("utf-8"), msgs[0][1])

        # 2. 私聊 (channel=1)：A -> B 点对点投递，C 不应收到
        activity.on_chat(self.ha, Writer().u8(1).i32(self.rid_b).string("密语测试").data())
        self.assertEqual(len(self.ha.pop_sent(160)), 1)
        self.assertEqual(len(self.hb.pop_sent(160)), 1)
        self.assertEqual(len(self.hc.pop_sent(160)), 0)

        # 3. B 将 A 拉黑后，A 私聊 B 被拦截，B 不收到消息
        self.store.add_relation(self.rid_b, self.rid_a, social.REL_BLACK)
        activity.on_chat(self.ha, Writer().u8(1).i32(self.rid_b).string("被拦截消息").data())
        self.assertEqual(len(self.hb.pop_sent(160)), 0)
        blocked = self.ha.pop_sent(160)
        self.assertEqual(len(blocked), 1)
        self.assertIn("黑名单".encode("utf-8"), blocked[0][1])

        # 4. 便捷系统指令 /help
        activity.on_chat(self.ha, Writer().u8(5).i32(self.rid_a).string("/help").data())
        help_msgs = self.ha.pop_sent(160)
        self.assertEqual(len(help_msgs), 1)
        self.assertIn("/heal".encode("utf-8"), help_msgs[0][1])


if __name__ == "__main__":
    unittest.main()
