"""P0 核心功能（多人视野/查看资料/好友黑名单仇人/私聊/邮件/仓库/修理/技能升级/排行/称号）单元测试。"""

from __future__ import annotations

import os
import sys
import tempfile
import unittest

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from core.buffer import Reader, Writer
from core.db import Store
from game.handlers import activity, multiplayer, progression, scene_move, social
from game.router import COMMANDS
from game.world.models import MonsterManager
from zjh.inventory import BAG_DRUG, BAG_OUTFIT, item_from_config


class FakeServer:
    def __init__(self, store: Store):
        self.store = store
        self.scenes = None
        self.monsters = MonsterManager()
        self.scene_extras = False
        self.cfg = {}
        self.handlers: list[FakeHandler] = []

    def register(self, h: FakeHandler) -> None:
        if h not in self.handlers:
            self.handlers.append(h)

    def unregister_handler(self, h: FakeHandler) -> None:
        if h in self.handlers:
            self.handlers.remove(h)

    def scene_handlers(self, scene_id: int, exclude=None):
        return [
            h for h in self.handlers
            if h is not exclude and h.role_id and h.scene_id == scene_id
        ]

    def broadcast_scene(self, scene_id: int, cmd: int, payload: bytes) -> None:
        for h in self.handlers:
            if h.scene_id == scene_id:
                h.send(cmd, payload)

    def broadcast_scene_except(self, scene_id: int, exclude, cmd: int, payload: bytes) -> int:
        sent = 0
        for h in self.scene_handlers(scene_id, exclude=exclude):
            h.send(cmd, payload)
            sent += 1
        return sent

    def broadcast_all(self, cmd: int, payload: bytes) -> int:
        for h in self.handlers:
            if h.role_id:
                h.send(cmd, payload)
        return len(self.handlers)

    def find_handlers_by_role(self, role_id: int):
        return [h for h in self.handlers if h.role_id and int(h.role_id) == int(role_id)]


class FakeHandler:
    def __init__(self, server: FakeServer, role_id: int, scene_id: int = 1001, x: int = 200, y: int = 200):
        self.server = server
        self.store = server.store
        self.scenes = None
        self.role_id = role_id
        self.uid = None
        self.scene_id = scene_id
        self.x = x
        self.y = y
        self._await_scene_ready = False
        self._transfer_at = 0.0
        self._last_action_echo = 0.0
        self.sent: list[tuple[int, bytes]] = []
        server.register(self)

    def send(self, cmd: int, payload: bytes = b"") -> None:
        self.sent.append((cmd, payload))

    def pop_sent(self, cmd: int | None = None) -> list[tuple[int, bytes]]:
        if cmd is None:
            out = list(self.sent)
            self.sent.clear()
            return out
        out = [p for p in self.sent if p[0] == cmd]
        self.sent = [p for p in self.sent if p[0] != cmd]
        return out

    def bag_item(self, bag_type: int, slot: int) -> dict | None:
        for s, it in self.store.bag_entries(self.role_id, bag_type):
            if s == slot:
                return it
        return None


class TestP0Features(unittest.TestCase):
    def setUp(self) -> None:
        self.tmpdir = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmpdir.name, "test.db"))
        self.server = FakeServer(self.store)
        uid1 = self.store.login_or_create("u1", "pw")
        uid2 = self.store.login_or_create("u2", "pw")
        self.r1 = int(self.store.create_role(uid1, "侠客甲", job=0, sex=0)["role_id"])
        self.r2 = int(self.store.create_role(uid2, "侠客乙", job=1, sex=1)["role_id"])
        self.store.update_vitals(self.r1, grade=12, money=5000)
        self.store.update_vitals(self.r2, grade=5, money=8000)
        self.h1 = FakeHandler(self.server, self.r1, scene_id=1001, x=200, y=200)
        self.h2 = FakeHandler(self.server, self.r2, scene_id=1001, x=260, y=260)

    def tearDown(self) -> None:
        self.store.close()
        self.tmpdir.cleanup()

    def test_router_contains_all_new_commands(self) -> None:
        for cmd in (46, 48, 49, 50, 51, 52, 54, 78, 79, 80, 81, 158, 209, 210, 211, 212, 213, 255, 401, 402, 423, 424, 425, 436):
            self.assertIn(cmd, COMMANDS)

    def test_multiplayer_visibility_move_and_leave(self) -> None:
        scene_move.broadcast_role_enter(self.h1)
        # h1 收到 h2 的 132，h2 收到 h1 的 132
        p1 = self.h1.pop_sent(132)
        p2 = self.h2.pop_sent(132)
        self.assertEqual(len(p1), 1)
        self.assertEqual(len(p2), 1)
        self.assertEqual(Reader(p1[0][1]).i32(), self.r2)
        self.assertEqual(Reader(p2[0][1]).i32(), self.r1)

        # h1 移动，h2 收到 Cmd 133
        x, y = 300, 320
        b0 = ((y >> 8) & 0x0F) << 4 | ((x >> 8) & 0x0F)
        move_req = bytes([b0, x & 0xFF, y & 0xFF, (2 << 5) | 1])
        scene_move.on_move(self.h1, move_req)
        m2 = self.h2.pop_sent(133)
        self.assertEqual(len(m2), 1)
        rr = Reader(m2[0][1])
        self.assertEqual(rr.i32(), self.r1)

        # h1 离场，h2 收到 Cmd 132 action=1
        scene_move.broadcast_role_leave(self.h1, 1001)
        l2 = self.h2.pop_sent(132)
        self.assertEqual(len(l2), 1)
        lr = Reader(l2[0][1])
        self.assertEqual(lr.i32(), self.r1)
        self.assertEqual(lr.u8(), 3)
        _eff = lr.u8()
        self.assertEqual(lr.u8(), 1)

    def test_see_role_info_cmd54(self) -> None:
        # 给 r2 佩戴称号并查询
        progression.on_title_change(self.h2, Writer().i32(1001).data())
        self.h2.pop_sent()

        req = Writer().i32(self.r2).i32(77).u8(5).data()
        scene_move.on_see_role_info(self.h1, req)
        resp = self.h1.pop_sent(54)
        self.assertEqual(len(resp), 1)
        r = Reader(resp[0][1])
        self.assertEqual(r.u8(), 2)
        self.assertEqual(r.i32(), 77)
        self.assertEqual(r.i32(), self.r2)
        self.assertEqual(r.u8(), 1)
        self.assertEqual(r.u8(), 1)      # sex
        self.assertEqual(r.u8(), 1)      # job
        self.assertEqual(r.i16(), 5)     # grade
        self.assertEqual(r.string(), "初出茅庐")

        # 不存在的角色返回 status=0
        scene_move.on_see_role_info(self.h1, Writer().i32(99999).i32(88).data())
        err_resp = self.h1.pop_sent(54)[0][1]
        er = Reader(err_resp)
        self.assertEqual(er.u8(), 2)
        self.assertEqual(er.i32(), 88)
        self.assertEqual(er.i32(), 99999)
        self.assertEqual(er.u8(), 0)

    def test_friends_black_enemy_and_private_chat(self) -> None:
        # 添加好友
        social.on_friends_manage(self.h1, Writer().u8(0).string("侠客乙").data())
        fr = Reader(self.h1.pop_sent(48)[0][1])
        self.assertEqual(fr.i8(), 0)
        self.assertEqual(fr.u8(), 0)
        self.assertEqual(fr.i32(), self.r2)
        self.assertEqual(fr.string(), "侠客乙")

        # 好友列表应包含 1 人且在线
        social.on_friends_list(self.h1, bytes([0, 10]))
        fl = Reader(self.h1.pop_sent(46)[0][1])
        self.assertEqual(fl.u8(), 1)
        self.assertEqual(fl.u8(), 1)
        self.assertEqual(fl.i32(), self.r2)
        self.assertEqual(fl.string(), "侠客乙")
        _rel, _sub, online = fl.u8(), fl.u8(), fl.u8()
        self.assertEqual(online, 1)

        # 私聊点对点投递给 h2 并回显给 h1
        activity.on_chat(self.h1, Writer().u8(1).i32(self.r2).string("你好呀").data())
        self.assertEqual(len(self.h1.pop_sent(160)), 1)
        c2 = self.h2.pop_sent(160)
        self.assertEqual(len(c2), 1)
        self.assertIn("你好呀".encode("utf-8"), c2[0][1])

        # 好友不能直接加黑名单（err=-5）
        social.on_black_manage(self.h1, Writer().u8(0).string("侠客乙").data())
        self.assertEqual(Reader(self.h1.pop_sent(50)[0][1]).i8(), -5)

        # 删除好友后再加黑名单
        social.on_friends_manage(self.h1, Writer().u8(1).string("侠客乙").data())
        self.h1.pop_sent(48)
        social.on_black_manage(self.h1, Writer().u8(0).string("侠客乙").data())
        self.assertEqual(Reader(self.h1.pop_sent(50)[0][1]).i8(), 0)
        # h2 私聊被 h1 黑名单拦截
        activity.on_chat(self.h2, Writer().u8(1).i32(self.r1).string("能看到吗").data())
        self.assertEqual(len(self.h1.pop_sent(160)), 0)
        self.assertIn("黑名单".encode("utf-8"), self.h2.pop_sent(160)[0][1])

        # 仇人添加与列表
        social.on_enemy_operate(self.h1, Writer().u8(1).i32(self.r2).data())
        self.h1.pop_sent(52)
        social.on_enemy_list(self.h1, bytes([0, 10]))
        el = Reader(self.h1.pop_sent(51)[0][1])
        self.assertEqual(el.u8(), 0)
        self.assertEqual(el.u8(), 1)

    def test_mail_full_lifecycle(self) -> None:
        # 给 h1 放一瓶金创药
        drug = item_from_config(100001, num=3)
        slot, _ = self.store.bag_add(self.r1, BAG_DRUG, drug)
        self.assertGreaterEqual(slot, 0)

        # h1 给 h2 写信，附带 2 瓶金创药 + 500 两
        w = Writer()
        w.string("侠客乙").string("江湖补给").string("拿去防身")
        w.u8(1).u8(slot).u8(BAG_DRUG).i16(2)
        w.i32(500).u8(0)
        social.on_email_write(self.h1, w.data())
        wr = Reader(self.h1.pop_sent(211)[0][1])
        self.assertEqual(wr.u8(), 1)
        # h2 收到新邮件红点 215
        self.assertEqual(len(self.h2.pop_sent(215)), 1)
        self.assertEqual(int(self.store.role(self.r1)["money"]), 4500)

        # h2 查收件箱
        social.on_email_receive(self.h2, b"")
        rl = Reader(self.h2.pop_sent(209)[0][1])
        self.assertEqual(rl.i16(), 1)
        mail_id = rl.i32()

        # 读信
        social.on_email_read(self.h2, Writer().i32(mail_id).data())
        rd = Reader(self.h2.pop_sent(210)[0][1])
        self.assertEqual(rd.u8(), 1)
        self.assertEqual(rd.string(), "侠客甲")
        self.assertEqual(rd.string(), "拿去防身")
        self.assertEqual(rd.u8(), 1)

        # 未领附件不允许删除
        social.on_email_delete(self.h2, Writer().u8(1).i32(mail_id).data())
        self.assertEqual(Reader(self.h2.pop_sent(213)[0][1]).u8(), 0)

        # 一键领取附件
        social.on_email_attach_receive(self.h2, Writer().i32(mail_id).i8(-1).data())
        self.assertEqual(Reader(self.h2.pop_sent(436)[0][1]).u8(), 1)
        self.assertEqual(int(self.store.role(self.r2)["money"]), 8500)

        # 锁定后禁止删除，解锁后删除成功
        social.on_email_lock(self.h2, Writer().i32(mail_id).data())
        self.assertEqual(Reader(self.h2.pop_sent(212)[0][1]).u8(), 1)
        social.on_email_delete(self.h2, Writer().u8(1).i32(mail_id).data())
        self.assertEqual(Reader(self.h2.pop_sent(213)[0][1]).u8(), 0)

        social.on_email_lock(self.h2, Writer().i32(mail_id).data())
        self.h2.pop_sent(212)
        social.on_email_delete(self.h2, Writer().u8(1).i32(mail_id).data())
        self.assertEqual(Reader(self.h2.pop_sent(213)[0][1]).u8(), 1)

    def test_depot_put_list_get_delete(self) -> None:
        item = item_from_config(100001, num=2)
        bslot, _ = self.store.bag_add(self.r1, BAG_DRUG, item)

        # 存入仓库
        progression.on_depot_putin(self.h1, Writer().u8(BAG_DRUG).u8(1).u8(bslot).data())
        pr = Reader(self.h1.pop_sent(79)[0][1])
        self.assertEqual(pr.u8(), 1)
        self.assertEqual(pr.u8(), 1)
        dslot = pr.u8()

        # 查仓库列表
        progression.on_depot_list(self.h1, Writer().i32(900001).data())
        dl = Reader(self.h1.pop_sent(78)[0][1])
        self.assertEqual(dl.u8(), progression.MAX_DEPOT_SLOTS)
        self.assertEqual(dl.u8(), 1)

        # 取出回背包
        progression.on_depot_getout(self.h1, Writer().u8(1).u8(dslot).data())
        gr = Reader(self.h1.pop_sent(80)[0][1])
        self.assertEqual(gr.u8(), 1)
        self.assertEqual(gr.u8(), 1)
        self.assertEqual(len(self.store.depot_items(self.r1)), 0)

    def test_outfit_repair_skill_upgrade_ranking_titles(self) -> None:
        # 无装备修理提示不需要
        progression.on_outfit_repair(self.h1, Writer().i8(-1).data())
        r = Reader(self.h1.pop_sent(158)[0][1])
        self.assertEqual(r.i8(), -1)
        self.assertEqual(r.i8(), -1)

        # 穿一件装备后询价 & 修理
        eq = item_from_config(300011, num=1)
        self.store.update_assets(self.r1, equips={4: eq})
        progression.on_outfit_repair(self.h1, Writer().i8(-1).data())
        q = Reader(self.h1.pop_sent(158)[0][1])
        self.assertEqual(q.i8(), -1)
        self.assertEqual(q.i8(), 0)
        cost = q.i32()
        self.assertGreater(cost, 0)

        progression.on_outfit_repair(self.h1, Writer().i8(0).data())
        cf = Reader(self.h1.pop_sent(158)[0][1])
        self.assertEqual(cf.i8(), 0)
        self.assertEqual(cf.i8(), 0)
        self.assertEqual(cf.i64(), 5000 - cost)

        # 技能学习列表与升级
        progression.on_skill_study_list(self.h1, Writer().i32(900001).data())
        sl = Reader(self.h1.pop_sent(401)[0][1])
        _attr = sl.u8()
        cnt = sl.u8()
        self.assertGreater(cnt, 0)
        first_sid = sl.i32()

        progression.on_skill_study_upgrade(self.h1, Writer().i32(900001).i32(first_sid).data())
        up = Reader(self.h1.pop_sent(402)[0][1])
        self.assertEqual(up.u8(), 1)
        self.assertEqual(self.store.skill_levels(self.r1)[first_sid], 2)
        self.assertEqual(len(self.h1.pop_sent(27)), 1)

        # 排行榜：等级榜 r1(12级) 排第一；财富榜 r2(8000两) 排第一
        progression.on_ranking_list(self.h1, Writer().i32(1).u8(10).u8(0).data())
        rk1 = Reader(self.h1.pop_sent(255)[0][1])
        self.assertEqual(rk1.u8(), 1)
        self.assertEqual(rk1.u8(), 2)
        _mp, _col, _ht = rk1.u8(), rk1.u8(), rk1.u8()
        for _ in range(4):
            rk1.string()
        self.assertEqual(rk1.i32(), self.r1)

        progression.on_ranking_list(self.h1, Writer().i32(2).u8(10).u8(0).data())
        rk2 = Reader(self.h1.pop_sent(255)[0][1])
        self.assertEqual(rk2.u8(), 2)
        self.assertEqual(rk2.u8(), 2)
        _mp, _col, _ht = rk2.u8(), rk2.u8(), rk2.u8()
        for _ in range(4):
            rk2.string()
        self.assertEqual(rk2.i32(), self.r2)

        # 称号列表 & 详情 & 切换
        progression.on_title_list(self.h1, b"\x00")
        tl = Reader(self.h1.pop_sent(423)[0][1])
        _score = tl.i32()
        self.assertGreaterEqual(tl.u8(), 2)  # 12 级应有 初出茅庐 + 江湖新秀
        progression.on_title_detail(self.h1, Writer().i32(1002).data())
        td = Reader(self.h1.pop_sent(424)[0][1])
        self.assertEqual(td.u8(), 1)
        self.assertIn("江湖", td.string())
        progression.on_title_change(self.h1, Writer().i32(1002).data())
        self.assertEqual(self.store.active_title(self.r1), "江湖新秀")

    def test_team_invite_chat_leader_disband(self) -> None:
        # 邀请组队 -> 对方收到 Cmd 58
        multiplayer.on_team_invite(self.h1, Writer().string("侠客乙").data())
        inv = self.h2.pop_sent(58)
        self.assertEqual(len(inv), 1)
        ir = Reader(inv[0][1])
        self.assertEqual(ir.u8(), 1)
        self.assertEqual(ir.string(), "侠客甲")
        self.assertEqual(ir.i32(), self.r1)

        # 接受组队 -> 双方均收到 Cmd 64 + 65
        multiplayer.on_team_accept(self.h2, Writer().u8(1).i32(self.r1).data())
        self.assertEqual(len(self.h1.pop_sent(64)), 1)
        self.assertEqual(len(self.h2.pop_sent(64)), 1)
        self.assertEqual(len(self.h1.pop_sent(65)), 1)
        self.assertEqual(len(self.h2.pop_sent(65)), 1)

        # 队伍频道聊天（channel 2）双方都收到
        activity.on_chat(self.h1, Writer().u8(2).i32(0).string("集合打怪").data())
        self.assertIn("集合打怪".encode("utf-8"), self.h1.pop_sent(160)[0][1])
        self.assertIn("集合打怪".encode("utf-8"), self.h2.pop_sent(160)[0][1])

        # 移交队长 -> 双方收到 Cmd 57
        multiplayer.on_team_change_leader(self.h1, Writer().i32(self.r2).data())
        self.assertEqual(Reader(self.h1.pop_sent(57)[0][1]).i32(), self.r2)
        self.assertEqual(Reader(self.h2.pop_sent(57)[0][1]).i32(), self.r2)

        # 新队长解散队伍 -> 双方收到 Cmd 60
        multiplayer.on_team_disband(self.h2, b"")
        self.assertEqual(len(self.h1.pop_sent(60)), 1)
        self.assertEqual(len(self.h2.pop_sent(60)), 1)

    def test_trade_full_exchange_and_duel_buff(self) -> None:
        # h1 有金创药 x3，发起与 h2 交易
        slot, _ = self.store.bag_add(self.r1, BAG_DRUG, item_from_config(100001, num=3))
        multiplayer.on_trade_request(self.h1, Writer().string("侠客乙").data())
        self.assertEqual(Reader(self.h2.pop_sent(201)[0][1]).i32(), self.r1)

        # h2 同意交易
        multiplayer.on_trade_request_result(self.h2, Writer().u8(1).i32(self.r1).data())
        self.assertEqual(Reader(self.h1.pop_sent(202)[0][1]).u8(), 1)
        self.assertEqual(Reader(self.h2.pop_sent(202)[0][1]).u8(), 1)

        # h1 放 2 瓶金创药，h2 放 1000 银两
        multiplayer.on_trade_check_goods(
            self.h1,
            Writer().u8(1).i32(0).u8(BAG_DRUG).u8(slot).u8(0).u8(2).data(),
        )
        self.assertEqual(Reader(self.h1.pop_sent(203)[0][1]).u8(), 1)
        self.assertEqual(len(self.h2.pop_sent(204)), 1)

        multiplayer.on_trade_check_goods(self.h2, Writer().u8(0).i32(1000).data())
        self.assertEqual(Reader(self.h2.pop_sent(203)[0][1]).u8(), 1)
        self.assertEqual(len(self.h1.pop_sent(204)), 1)

        # 双方锁定 & 最终提交
        multiplayer.on_trade_confirm(self.h1, b"")
        self.assertEqual(len(self.h2.pop_sent(304)), 1)
        multiplayer.on_trade_confirm(self.h2, b"")
        self.assertEqual(len(self.h1.pop_sent(304)), 1)

        multiplayer.on_trade_commit(self.h1, b"\x01")
        self.assertEqual(Reader(self.h1.pop_sent(205)[0][1]).i8(), -1)
        multiplayer.on_trade_commit(self.h2, b"\x01")
        r1_done = Reader(self.h1.pop_sent(205)[0][1])
        r2_done = Reader(self.h2.pop_sent(205)[0][1])
        self.assertEqual(r1_done.u8(), 1)
        self.assertEqual(r1_done.i64(), 6000)
        self.assertEqual(r2_done.u8(), 1)
        self.assertEqual(r2_done.i64(), 7000)

        # 切磋决斗邀请 & 同意 -> 双方收到 Cmd 115
        multiplayer.on_duel_request(self.h1, Writer().u8(1).string("侠客乙").u8(2).data())
        self.assertEqual(Reader(self.h2.pop_sent(114)[0][1]).u8(), 1)
        multiplayer.on_duel_request(self.h2, Writer().u8(0).i32(self.r1).u8(1).u8(2).data())
        self.assertEqual(Reader(self.h1.pop_sent(115)[0][1]).i32(), self.r2)
        self.assertEqual(Reader(self.h2.pop_sent(115)[0][1]).i32(), self.r1)

        # Buff 协议编码检查
        bp = multiplayer.buff_payload(0, self.r1, 3, 2001, name="金钟罩")
        br = Reader(bp)
        self.assertEqual(br.u8(), 0)
        self.assertEqual(br.i32(), self.r1)
        self.assertEqual(br.u8(), 3)
        self.assertEqual(br.i16(), 2001)


if __name__ == "__main__":
    unittest.main()
