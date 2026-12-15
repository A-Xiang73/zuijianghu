"""实时多人交互系统：组队 / 面对面交易 / 切磋决斗 / Buff 协议。

覆盖协议：
  - 组队：Cmd 57 (移交队长) / 58 (邀请) / 59 (踢人或退队) / 60 (解散) / 63 (回复邀请) / 64 (成员同步) / 65 (血蓝同步)
  - 交易：Cmd 201 (请求) / 202 (同意/拒绝) / 203 (放物/钱) / 204 (确认/同步对方) / 205 (成交/取消) / 206 (撤物) / 304 (对方已确认)
  - 决斗：Cmd 114 (邀请/回复) / 115 (准备开始) / 117 (结算)
  - Buff：Cmd 141 (SPRITE_BUFF_MESSAGE)
"""

from __future__ import annotations

import logging
import threading
from dataclasses import dataclass, field

from core.buffer import Reader, Writer
from game.world.combat_engine import reward_payload
from game.world.models import looks_for
from zjh.inventory import BAG_DRUG, update_goods_payload, write_goods

log = logging.getLogger("zjh.game.multiplayer")

MAX_TEAM_MEMBERS = 5


# ---------- 组队管理器 ----------


@dataclass
class Team:
    team_id: int
    leader_id: int
    members: list[int] = field(default_factory=list)


class TeamManager:
    def __init__(self) -> None:
        self._lock = threading.Lock()
        self._next_id = 1
        self._teams: dict[int, Team] = {}
        self._role_team: dict[int, int] = {}

    def team_of(self, role_id: int) -> Team | None:
        with self._lock:
            tid = self._role_team.get(int(role_id))
            return self._teams.get(tid) if tid is not None else None

    def member_ids(self, role_id: int) -> list[int]:
        with self._lock:
            tid = self._role_team.get(int(role_id))
            team = self._teams.get(tid) if tid is not None else None
            return list(team.members) if team else []

    def add_member(self, leader_id: int, member_id: int) -> tuple[Team | None, str]:
        leader_id, member_id = int(leader_id), int(member_id)
        with self._lock:
            if member_id in self._role_team:
                return None, "对方已经在其他队伍中"
            tid = self._role_team.get(leader_id)
            if tid is None:
                tid = self._next_id
                self._next_id += 1
                team = Team(team_id=tid, leader_id=leader_id, members=[leader_id, member_id])
                self._teams[tid] = team
                self._role_team[leader_id] = tid
                self._role_team[member_id] = tid
                return team, ""
            team = self._teams[tid]
            if len(team.members) >= MAX_TEAM_MEMBERS:
                return None, "队伍人数已满"
            team.members.append(member_id)
            self._role_team[member_id] = tid
            return team, ""

    def remove_member(self, role_id: int) -> tuple[list[int], int | None]:
        """移除成员；返回 (原队员列表, 若队长变更返回新队长 id 否则 None)."""
        role_id = int(role_id)
        with self._lock:
            tid = self._role_team.pop(role_id, None)
            if tid is None:
                return [], None
            team = self._teams.get(tid)
            if team is None:
                return [], None
            all_members = list(team.members)
            if role_id in team.members:
                team.members.remove(role_id)
            if len(team.members) <= 1:
                for rem in team.members:
                    self._role_team.pop(rem, None)
                self._teams.pop(tid, None)
                return all_members, None
            new_leader = None
            if team.leader_id == role_id:
                team.leader_id = team.members[0]
                new_leader = team.leader_id
            return all_members, new_leader

    def change_leader(self, current_leader: int, new_leader: int) -> list[int] | None:
        current_leader, new_leader = int(current_leader), int(new_leader)
        with self._lock:
            tid = self._role_team.get(current_leader)
            if tid is None:
                return None
            team = self._teams.get(tid)
            if team is None or team.leader_id != current_leader or new_leader not in team.members:
                return None
            team.leader_id = new_leader
            return list(team.members)

    def disband(self, leader_id: int) -> list[int]:
        leader_id = int(leader_id)
        with self._lock:
            tid = self._role_team.get(leader_id)
            if tid is None:
                return []
            team = self._teams.get(tid)
            if team is None or team.leader_id != leader_id:
                return []
            members = list(team.members)
            for mid in members:
                self._role_team.pop(mid, None)
            self._teams.pop(tid, None)
            return members


def _get_teams(server) -> TeamManager:
    mgr = getattr(server, "teams", None)
    if mgr is None:
        mgr = TeamManager()
        server.teams = mgr
    return mgr


def _send_to(server, role_id: int, cmd: int, payload: bytes) -> bool:
    finder = getattr(server, "find_handlers_by_role", None)
    if finder is None:
        return False
    sent = False
    for h in finder(int(role_id)):
        try:
            h.send(cmd, payload)
            sent = True
        except OSError:
            pass
    return sent


def _team_snapshot_payload(server, team: Team) -> bytes:
    """Cmd 64 TEAM_ADD_MEMBER_TOTEAM_MESSAGE（GameWorld.java:8021-8047）."""
    w = Writer()
    w.u8(0)                               # isBigTeam = false
    w.u8(0)                               # 阵法提示 = 0
    rows = []
    for mid in team.members:
        role = server.store.role(mid)
        if role is not None:
            rows.append((mid, role))
    w.u8(len(rows) & 0xFF)
    for mid, role in rows:
        job, sex = int(role["job"]), int(role["sex"])
        hair_img, face_img = looks_for(job, sex, int(role["hair_id"]), int(role["face_id"]))
        online = bool(getattr(server, "find_handlers_by_role", lambda _: [])(mid))
        w.i16(hair_img)
        w.i16(face_img)
        w.u8(1 if mid == team.leader_id else 0)
        w.u8(job & 0xFF)
        w.u8(sex & 0xFF)
        w.string(str(role["name"]))
        w.i32(mid)
        w.i32(int(role["hp"]))
        w.i32(int(role["max_hp"]))
        w.i32(int(role["map_x"]))
        w.i32(int(role["map_y"]))
        w.i16(int(role["grade"]))
        w.u8(1 if online else 0)
    return w.data()


def _team_vitals_payload(server, members: list[int]) -> bytes:
    """Cmd 65 TEAM_MEMBER_INFO_MESSAGE（GameWorld.java:8090-8110）."""
    rows = []
    for mid in members:
        role = server.store.role(mid)
        if role is not None:
            rows.append((mid, role))
    w = Writer()
    w.u8(len(rows) & 0xFF)
    for mid, role in rows:
        online = bool(getattr(server, "find_handlers_by_role", lambda _: [])(mid))
        w.i32(mid)
        w.i32(int(role["hp"]))
        w.i32(int(role["max_hp"]))
        w.i32(int(role["mp"]))
        w.i32(int(role["max_mp"]))
        w.i16(int(role["grade"]))
        w.u8(1 if online else 0)
    return w.data()


def on_team_invite(handler, payload: bytes) -> None:
    """Cmd 58 TEAM_INVITE_MESSAGE（GameWorld.java:8009-8019, 13696-13705）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        target_name = r.string().strip()
    except ValueError:
        return
    inviter = handler.store.role(handler.role_id)
    target = handler.store.role_by_name(target_name)
    if inviter is None or target is None:
        handler.send(58, Writer().u8(0).string("对方不在线或不存在").data())
        return
    tid = int(target["role_id"])
    if tid == int(handler.role_id):
        handler.send(58, Writer().u8(0).string("不能邀请自己组队").data())
        return
    teams = _get_teams(handler.server)
    if teams.team_of(tid) is not None:
        handler.send(58, Writer().u8(0).string("对方已经在队伍中").data())
        return
    pkt = Writer().u8(1).string(str(inviter["name"])).i32(int(handler.role_id)).data()
    if not _send_to(handler.server, tid, 58, pkt):
        handler.send(58, Writer().u8(0).string("对方当前不在线").data())


def on_team_accept(handler, payload: bytes) -> None:
    """Cmd 63 TEAM_ACCEPT_MEMBER_MESSAGE（GameWorld.java:8005-8007, 13624-13633）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        accepted = r.u8() == 1
        inviter_id = r.i32()
    except ValueError:
        return
    me = handler.store.role(handler.role_id)
    if me is None:
        return
    if not accepted:
        _send_to(handler.server, inviter_id, 63, Writer().string(str(me["name"])).data())
        return
    teams = _get_teams(handler.server)
    team, err = teams.add_member(inviter_id, handler.role_id)
    if team is None:
        handler.send(58, Writer().u8(0).string(err).data())
        return
    snap = _team_snapshot_payload(handler.server, team)
    vitals = _team_vitals_payload(handler.server, team.members)
    for mid in team.members:
        _send_to(handler.server, mid, 64, snap)
        _send_to(handler.server, mid, 65, vitals)


def on_team_change_leader(handler, payload: bytes) -> None:
    """Cmd 57 TEAM_CHANGE_LEADER_MESSAGE（GameWorld.java:8049-8060, 15493-15498）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        new_leader = r.i32()
    except ValueError:
        return
    members = _get_teams(handler.server).change_leader(handler.role_id, new_leader)
    if not members:
        return
    pkt = Writer().i32(new_leader).data()
    for mid in members:
        _send_to(handler.server, mid, 57, pkt)


def on_team_remove_member(handler, payload: bytes) -> None:
    """Cmd 59 TEAM_REMOVE_MEMBER_MESSAGE（GameWorld.java:8112-8141, 15506-15512）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        reason = r.u8()
        target_id = r.i32()
    except ValueError:
        return
    teams = _get_teams(handler.server)
    team = teams.team_of(handler.role_id)
    if team is None:
        return
    # 非队长只能退出自己
    if int(target_id) != int(handler.role_id) and team.leader_id != int(handler.role_id):
        return
    members, new_leader = teams.remove_member(target_id)
    pkt = Writer().u8(reason & 0xFF).i32(int(target_id)).data()
    for mid in members:
        _send_to(handler.server, mid, 59, pkt)
    if new_leader is not None:
        lpkt = Writer().i32(new_leader).data()
        for mid in members:
            if mid != int(target_id):
                _send_to(handler.server, mid, 57, lpkt)


def on_team_disband(handler, payload: bytes) -> None:
    """Cmd 60 TEAM_DISBAND_MESSAGE（GameWorld.java:8070-8075, 15500-15504）."""
    if not handler.role_id:
        return
    members = _get_teams(handler.server).disband(handler.role_id)
    for mid in members:
        _send_to(handler.server, mid, 60, b"")


def on_role_disconnect(handler) -> None:
    """玩家断线时清理队伍、交易与决斗会话。"""
    if not handler.role_id:
        return
    rid = int(handler.role_id)
    members, new_leader = _get_teams(handler.server).remove_member(rid)
    if members:
        pkt = Writer().u8(2).i32(rid).data()  # quit/offline
        for mid in members:
            if mid != rid:
                _send_to(handler.server, mid, 59, pkt)
                if new_leader is not None:
                    _send_to(handler.server, mid, 57, Writer().i32(new_leader).data())
    _cancel_trade_for(handler.server, rid, "对方已断开连接，交易取消")
    # 断线时若正在切磋，判对方获胜
    opp_id = _get_duels(handler.server).end(rid)
    if opp_id is not None:
        me = handler.store.role(rid)
        opp = handler.store.role(opp_id)
        if me is not None and opp is not None:
            pkt = duel_result_payload(str(opp["name"]), str(me["name"]), opp_id, rid, surrender=True)
            _send_to(handler.server, opp_id, 117, pkt)


# ---------- 玩家面对面交易（Cmd 201~206 / 304） ----------


@dataclass
class TradeOffer:
    goods: dict[int, tuple[int, int, int, dict]] = field(default_factory=dict)  # trade_pos -> (bag_type, bag_slot, num, item)
    money: int = 0
    locked: bool = False
    committed: bool = False


@dataclass
class TradeSession:
    role_a: int
    role_b: int
    offers: dict[int, TradeOffer] = field(default_factory=dict)

    def peer_of(self, role_id: int) -> int:
        return self.role_b if int(role_id) == self.role_a else self.role_a


class TradeManager:
    def __init__(self) -> None:
        self._lock = threading.Lock()
        self._by_role: dict[int, TradeSession] = {}

    def get(self, role_id: int) -> TradeSession | None:
        with self._lock:
            return self._by_role.get(int(role_id))

    def start(self, a: int, b: int) -> TradeSession | None:
        a, b = int(a), int(b)
        with self._lock:
            if a in self._by_role or b in self._by_role:
                return None
            sess = TradeSession(a, b, {a: TradeOffer(), b: TradeOffer()})
            self._by_role[a] = sess
            self._by_role[b] = sess
            return sess

    def end(self, role_id: int) -> TradeSession | None:
        with self._lock:
            sess = self._by_role.pop(int(role_id), None)
            if sess is not None:
                self._by_role.pop(sess.peer_of(role_id), None)
            return sess


def _get_trades(server) -> TradeManager:
    mgr = getattr(server, "trades", None)
    if mgr is None:
        mgr = TradeManager()
        server.trades = mgr
    return mgr


def _cancel_trade_for(server, role_id: int, reason: str) -> None:
    sess = _get_trades(server).end(role_id)
    if sess is None:
        return
    pkt = Writer().u8(0).string(reason).data()
    _send_to(server, sess.role_a, 205, pkt)
    _send_to(server, sess.role_b, 205, pkt)


def on_trade_request(handler, payload: bytes) -> None:
    """Cmd 201 ROLE_TRADE_REQUEST_MESSAGE（GameWorld.java:7156-7165, 15129-15144）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        target_name = r.string().strip()
    except ValueError:
        return
    me = handler.store.role(handler.role_id)
    target = handler.store.role_by_name(target_name)
    if me is None or target is None:
        handler.send(202, Writer().u8(0).string("对方不在线或不存在").data())
        return
    tid = int(target["role_id"])
    if tid == int(handler.role_id):
        handler.send(202, Writer().u8(0).string("不能和自己交易").data())
        return
    trades = _get_trades(handler.server)
    if trades.get(handler.role_id) or trades.get(tid):
        handler.send(202, Writer().u8(0).string("当前正在交易中").data())
        return
    pkt = Writer().i32(int(handler.role_id)).string(str(me["name"])).i16(int(me["grade"])).data()
    if not _send_to(handler.server, tid, 201, pkt):
        handler.send(202, Writer().u8(0).string("对方当前不在线").data())


def on_trade_request_result(handler, payload: bytes) -> None:
    """Cmd 202 ROLE_TRADE_REQUEST_RESULT_MESSAGE（GameWorld.java:7167-7179, 15146-15151）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        accepted = r.u8() == 1
        requester_id = r.i32()
    except ValueError:
        return
    me = handler.store.role(handler.role_id)
    req_role = handler.store.role(requester_id)
    if me is None or req_role is None:
        return
    if not accepted:
        _send_to(handler.server, requester_id, 202, Writer().u8(0).string(f"{me['name']}拒绝了你的交易请求").data())
        return
    sess = _get_trades(handler.server).start(requester_id, handler.role_id)
    if sess is None:
        handler.send(202, Writer().u8(0).string("交易建立失败，双方可能已在交易中").data())
        return
    _send_to(handler.server, requester_id, 202, Writer().u8(1).i16(int(me["grade"])).data())
    handler.send(202, Writer().u8(1).i16(int(req_role["grade"])).data())


def on_trade_check_goods(handler, payload: bytes) -> None:
    """Cmd 203 ROLE_TRADE_CHECK_GOODS_MESSAGE（GameWorld.java:7062-7081, 15524-15552）."""
    if not handler.role_id:
        return
    sess = _get_trades(handler.server).get(handler.role_id)
    if sess is None:
        handler.send(203, Writer().u8(0).string("当前未处于交易中").data())
        return
    offer = sess.offers[int(handler.role_id)]
    peer_id = sess.peer_of(handler.role_id)
    role = handler.store.role(handler.role_id)
    if role is None:
        return

    r = Reader(payload)
    try:
        is_goods = r.u8() == 1
        money = max(0, r.i32())
        if is_goods:
            bag_type = r.u8()
            bag_slot = r.u8()
            trade_pos = r.u8()
            num = max(1, r.u8())
        else:
            bag_type = bag_slot = trade_pos = num = 0
    except ValueError:
        handler.send(203, Writer().u8(0).string("交易参数异常").data())
        return

    if money > int(role["money"]):
        handler.send(203, Writer().u8(0).string("银两不足").data())
        return

    offer.money = money
    offer.locked = False
    offer.committed = False
    sess.offers[peer_id].locked = False
    sess.offers[peer_id].committed = False

    w_peer = Writer()
    if is_goods:
        item = handler.bag_item(bag_type, bag_slot)
        if item is None or int(item.get("num", 1)) < num:
            handler.send(203, Writer().u8(0).string("物品不存在或数量不足").data())
            return
        cloned = dict(item)
        cloned["num"] = num
        offer.goods[trade_pos] = (bag_type, bag_slot, num, cloned)
        w_peer.u8(1)
        w_peer.u8(0)
        write_goods(w_peer, cloned)
        w_peer.u8(min(255, num))
        w_peer.u8(trade_pos & 0xFF)
    else:
        w_peer.u8(0)
    w_peer.i32(offer.money)

    handler.send(203, Writer().u8(1).data())
    _send_to(handler.server, peer_id, 204, w_peer.data())


def on_trade_delete_goods(handler, payload: bytes) -> None:
    """Cmd 206 ROLE_TRADE_DELET_GOODS_MESSAGE（GameWorld.java:7104-7118, 14080-14091）."""
    if not handler.role_id:
        return
    sess = _get_trades(handler.server).get(handler.role_id)
    if sess is None:
        return
    r = Reader(payload)
    try:
        clear_all = r.u8() == 1
        pos = 0 if clear_all else r.u8()
    except ValueError:
        return
    offer = sess.offers[int(handler.role_id)]
    peer_id = sess.peer_of(handler.role_id)
    if clear_all:
        offer.goods.clear()
        offer.money = 0
    else:
        offer.goods.pop(pos, None)
    offer.locked = False
    offer.committed = False
    sess.offers[peer_id].locked = False
    sess.offers[peer_id].committed = False

    w = Writer().u8(1 if clear_all else 0)
    if not clear_all:
        w.u8(pos & 0xFF)
    _send_to(handler.server, peer_id, 206, w.data())


def on_trade_confirm(handler, payload: bytes) -> None:
    """Cmd 204 ROLE_TRADE_CONFIRM_GOODS_MESSAGE（GameWorld.java:6156-6159, 15560-15576）."""
    if not handler.role_id:
        return
    sess = _get_trades(handler.server).get(handler.role_id)
    if sess is None:
        return
    sess.offers[int(handler.role_id)].locked = True
    peer_id = sess.peer_of(handler.role_id)
    _send_to(handler.server, peer_id, 304, b"")


def on_trade_commit(handler, payload: bytes) -> None:
    """Cmd 205 ROLE_TRADE_MESSAGE（GameWorld.java:7120-7154, 15585-15596）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        confirm = r.u8() == 1
    except ValueError:
        confirm = False
    if not confirm:
        _cancel_trade_for(handler.server, handler.role_id, "交易已取消")
        return
    sess = _get_trades(handler.server).get(handler.role_id)
    if sess is None:
        return
    rid = int(handler.role_id)
    peer_id = sess.peer_of(rid)
    sess.offers[rid].committed = True
    if not sess.offers[peer_id].committed:
        handler.send(205, Writer().i8(-1).string("等待对方确认交易").data())
        return

    # 双方均已确认：执行原子交割
    _get_trades(handler.server).end(rid)
    role_a = handler.store.role(sess.role_a)
    role_b = handler.store.role(sess.role_b)
    if role_a is None or role_b is None:
        return
    off_a = sess.offers[sess.role_a]
    off_b = sess.offers[sess.role_b]
    if off_a.money > int(role_a["money"]) or off_b.money > int(role_b["money"]):
        pkt = Writer().u8(0).string("银两不足，交易失败").data()
        _send_to(handler.server, sess.role_a, 205, pkt)
        _send_to(handler.server, sess.role_b, 205, pkt)
        return

    def _transfer_items(from_rid: int, to_rid: int, offer: TradeOffer):
        from_ops, to_ops = [], []
        for _pos, (btype, bslot, num, item) in offer.goods.items():
            # 扣发方
            cur = None
            for s, it in handler.store.bag_entries(from_rid, btype):
                if s == bslot:
                    cur = it
                    break
            if cur is None or int(cur.get("num", 1)) < num:
                continue
            cur_num = int(cur.get("num", 1))
            if cur_num <= num:
                handler.store.bag_delete(from_rid, btype, bslot)
                from_ops.append({"op": 2, "bag_type": btype, "slot": bslot})
            else:
                rem = dict(cur)
                rem["num"] = cur_num - num
                handler.store.bag_set(from_rid, btype, bslot, rem)
                from_ops.append({"op": 1, "bag_type": btype, "slot": bslot, "num": rem["num"]})
            # 加收方
            nslot, new_slot = handler.store.bag_add(to_rid, btype, item)
            if nslot >= 0:
                stored = item
                for s, it in handler.store.bag_entries(to_rid, btype):
                    if s == nslot:
                        stored = it
                        break
                if new_slot:
                    to_ops.append({"op": 0, "slot": nslot, "item": stored})
                else:
                    to_ops.append({"op": 1, "bag_type": btype, "slot": nslot, "num": int(stored.get("num", 1))})
        return from_ops, to_ops

    a_out, b_in = _transfer_items(sess.role_a, sess.role_b, off_a)
    b_out, a_in = _transfer_items(sess.role_b, sess.role_a, off_b)

    new_money_a = int(role_a["money"]) - off_a.money + off_b.money
    new_money_b = int(role_b["money"]) - off_b.money + off_a.money
    handler.store.update_vitals(sess.role_a, money=new_money_a)
    handler.store.update_vitals(sess.role_b, money=new_money_b)

    if a_out or a_in:
        _send_to(handler.server, sess.role_a, 68, update_goods_payload(a_out + a_in))
    if b_out or b_in:
        _send_to(handler.server, sess.role_b, 68, update_goods_payload(b_out + b_in))

    _send_to(handler.server, sess.role_a, 205, Writer().u8(1).i64(new_money_a).u8(0).u8(0).data())
    _send_to(handler.server, sess.role_b, 205, Writer().u8(1).i64(new_money_b).u8(0).u8(0).data())


# ---------- 切磋决斗（Cmd 114 / 115 / 117） & Buff（Cmd 141） ----------


class DuelManager:
    def __init__(self) -> None:
        self._lock = threading.Lock()
        self._pairs: dict[int, int] = {}

    def start(self, role_a: int, role_b: int) -> bool:
        a, b = int(role_a), int(role_b)
        with self._lock:
            if a in self._pairs or b in self._pairs or a == b:
                return False
            self._pairs[a] = b
            self._pairs[b] = a
            return True

    def opponent_of(self, role_id: int) -> int | None:
        with self._lock:
            return self._pairs.get(int(role_id))

    def end(self, role_id: int) -> int | None:
        rid = int(role_id)
        with self._lock:
            opp = self._pairs.pop(rid, None)
            if opp is not None:
                self._pairs.pop(opp, None)
            return opp


def _get_duels(server) -> DuelManager:
    mgr = getattr(server, "duels", None)
    if mgr is None:
        mgr = DuelManager()
        server.duels = mgr
    return mgr


def on_duel_request(handler, payload: bytes) -> None:
    """Cmd 114 DUEL_MESSAGE（GameWorld.java:2811-2817, 14165-14182）."""
    if not handler.role_id or not payload:
        return
    r = Reader(payload)
    try:
        is_req = r.u8() == 1
        me = handler.store.role(handler.role_id)
        if me is None:
            return
        if is_req:
            target_name = r.string().strip()
            target = handler.store.role_by_name(target_name)
            if target is None or int(target["role_id"]) == int(handler.role_id):
                return
            pkt = Writer().u8(1).string(str(me["name"])).i32(int(handler.role_id)).data()
            _send_to(handler.server, int(target["role_id"]), 114, pkt)
        else:
            requester_id = r.i32()
            accepted = r.u8() == 1
            if not accepted:
                _send_to(handler.server, requester_id, 114, Writer().u8(0).string(str(me["name"])).data())
                return
            if not _get_duels(handler.server).start(requester_id, handler.role_id):
                return
            # 双方进入切磋准备状态（3 秒倒计时）
            _send_to(handler.server, requester_id, 115, Writer().i32(int(handler.role_id)).u8(3).data())
            handler.send(115, Writer().i32(int(requester_id)).u8(3).data())
    except ValueError:
        return


def duel_result_payload(winner_name: str, loser_name: str, winner_id: int, loser_id: int, surrender: bool = False) -> bytes:
    """Cmd 117 DUEL_RESULT_MESSAGE（GameWorld.java:2692-2735）."""
    w = Writer()
    w.string(winner_name)
    w.string(loser_name)
    w.i32(int(winner_id))
    w.i32(int(loser_id))
    w.u8(1 if surrender else 0)
    return w.data()


def buff_payload(
    op: int,
    sprite_id: int,
    sprite_type: int,
    buff_id: int,
    *,
    buff_type: int = 1,
    stacks: int = 1,
    icon_id: int = 1001,
    name: str = "",
) -> bytes:
    """Cmd 141 SPRITE_BUFF_MESSAGE（GameWorld.java:7509-7575）.

    op: 0=新增, 1=层数更新, 2=移除, 3=刷新.
    """
    w = Writer()
    w.u8(op & 0xFF)
    w.i32(int(sprite_id))
    w.u8(sprite_type & 0xFF)
    w.i16(int(buff_id))
    if op in (0, 3):
        w.u8(buff_type & 0xFF)
        w.u8(stacks & 0xFF)
        w.i16(int(icon_id))
        w.string(str(name))
        # readBuffEffectData: skillActionObjectDataId = -1（无附加特效）
        w.u8(0)
        w.i16(-1)
    elif op == 1:
        w.u8(0)
        w.u8(stacks & 0xFF)
    return w.data()
