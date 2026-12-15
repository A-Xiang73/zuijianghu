"""帮派 / 家族 / 结婚 / 师徒 / 结义系统处理器。

覆盖协议：
  - 家族：Cmd 370 (建族) / 371 (邀请) / 372 (接受) / 373 (成员列表) / 374 (踢人) / 375 (解散) / 377 (退族) / 378 (升职) / 381 (家族信息) / 385 (建设) / 387 (升级)
  - 帮派：Cmd 96 (建帮) / 97 (邀请) / 98 (接受) / 103 (解散) / 105 (退帮) / 107 (建设) / 226 (升级) / 537 (成员列表)
  - 结婚：Cmd 189 (检查) / 190 (求婚邀请) / 191 (同意结婚) / 192 (离婚)
  - 师徒：Cmd 194 (拜师收徒邀请) / 195 (接受) / 196 (解除) / 199 (师徒列表)
  - 结义：Cmd 182 (检查) / 183 (确认结义) / 186 (加入结义)
"""

from __future__ import annotations

import logging

from core.buffer import Reader, Writer

log = logging.getLogger("zjh.game.org_bonds")

BOND_MARRY = 0
BOND_TEACHER = 1
BOND_SWORN = 2

CLAN_CREATE_COST = 500
GANG_CREATE_COST = 1000


def _send_to(server, role_id: int, cmd: int, payload: bytes) -> bool:
    finder = getattr(server, "find_handlers_by_role", None)
    if finder is None:
        return False
    ok = False
    for h in finder(int(role_id)):
        try:
            h.send(cmd, payload)
            ok = True
        except OSError:
            pass
    return ok


def _write_member(w: Writer, server, m: dict) -> None:
    """对齐 AbstractGroup.readMember 格式：id, name, grade, job, duty, online."""
    rid = int(m["role_id"])
    online = bool(getattr(server, "find_handlers_by_role", lambda _: [])(rid))
    w.i32(rid)
    w.string(str(m["name"]))
    w.u8(int(m["grade"]) & 0xFF)
    w.u8(int(m["job"]) & 0xFF)
    w.u8(int(m["duty"]) & 0xFF)
    w.u8(1 if online else 0)


# ---------- 家族系统（Cmd 370~387） ----------


def on_clan_new(handler, payload: bytes) -> None:
    """Cmd 370 NPC_FUNCTION_CLAN_NEW_MESSAGE（GroupClan.java:1276-1288）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        name = r.string().strip()
    except ValueError:
        handler.send(370, Writer().u8(0).string("家族名称格式异常").data())
        return
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    if not name or len(name) > 12:
        handler.send(370, Writer().u8(0).string("家族名称长度需为 1-12 字").data())
        return
    if handler.store.role_clan(handler.role_id) is not None:
        handler.send(370, Writer().u8(0).string("您已经加入了家族").data())
        return
    if int(role["money"]) < CLAN_CREATE_COST:
        handler.send(370, Writer().u8(0).string(f"银两不足，创建家族需要 {CLAN_CREATE_COST} 两").data())
        return
    cid = handler.store.create_clan(name, handler.role_id)
    if cid is None:
        handler.send(370, Writer().u8(0).string("该家族名称已被使用").data())
        return
    new_money = int(role["money"]) - CLAN_CREATE_COST
    handler.store.update_vitals(handler.role_id, money=new_money)
    handler.send(370, Writer().u8(1).i32(cid).string(name).i64(new_money).data())


def on_clan_invite(handler, payload: bytes) -> None:
    """Cmd 371 NPC_FUNCTION_CLAN_INVITE_MESSAGE（GroupClan.java:1220-1226, 1441-1445）."""
    if not handler.role_id:
        return
    clan = handler.store.role_clan(handler.role_id)
    if clan is None:
        handler.send(371, Writer().u8(0).string("您还没有加入家族").data())
        return
    r = Reader(payload)
    try:
        target_name = r.string().strip()
    except ValueError:
        return
    target = handler.store.role_by_name(target_name)
    if target is None:
        handler.send(371, Writer().u8(0).string("目标玩家不存在").data())
        return
    tid = int(target["role_id"])
    if handler.store.role_clan(tid) is not None:
        handler.send(371, Writer().u8(0).string("对方已有家族").data())
        return
    handler.send(371, Writer().u8(1).data())
    # 向被邀请者推送 Cmd 372 弹窗
    _send_to(
        handler.server,
        tid,
        372,
        Writer().u8(2).i32(int(clan["clan_id"])).string(f"邀请您加入家族【{clan['name']}】").i32(int(handler.role_id)).data(),
    )


def on_clan_accept(handler, payload: bytes) -> None:
    """Cmd 372 NPC_FUNCTION_CLAN_ACCEPT_MESSAGE（GroupClan.java:1419-1426）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        accepted = r.u8() == 1
        _inviter_id = r.i32()
        clan_id = r.i32()
    except ValueError:
        return
    if not accepted:
        return
    if handler.store.role_clan(handler.role_id) is not None:
        return
    handler.store.add_clan_member(clan_id, handler.role_id, duty=0)
    handler.send(372, Writer().u8(1).i32(clan_id).string("成功加入家族").i32(int(handler.role_id)).data())


def on_clan_member_list(handler, payload: bytes) -> None:
    """Cmd 373 NPC_FUNCTION_CLAN_MEMBER_MESSAGE（GroupClan.java:1252-1274）."""
    if not handler.role_id:
        handler.send(373, b"\x00")
        return
    clan = handler.store.role_clan(handler.role_id)
    if clan is None:
        handler.send(373, b"\x00")
        return
    members = handler.store.clan_members(int(clan["clan_id"]))
    w = Writer()
    w.u8(len(members) & 0xFF)
    w.i32(int(clan["clan_id"]))
    w.string(str(clan["name"]))
    w.u8(int(clan["duty"]) & 0xFF)
    w.u8(1)                           # maxPage
    for m in members:
        _write_member(w, handler.server, m)
    handler.send(373, w.data())


def on_clan_kickout(handler, payload: bytes) -> None:
    """Cmd 374 NPC_FUNCTION_CLAN_KICKOUT_MESSAGE（GroupClan.java:1228-1238）."""
    if not handler.role_id:
        return
    clan = handler.store.role_clan(handler.role_id)
    if clan is None or int(clan["duty"]) < 1:
        handler.send(374, Writer().u8(0).string("权限不足").data())
        return
    r = Reader(payload)
    try:
        target_id = r.i32()
    except ValueError:
        return
    if target_id == int(handler.role_id):
        handler.send(374, Writer().u8(0).string("不能踢出自己").data())
        return
    ok = handler.store.remove_clan_member(int(clan["clan_id"]), target_id)
    handler.send(374, Writer().u8(1 if ok else 0).string("" if ok else "踢出失败").data())


def on_clan_dismiss(handler, payload: bytes) -> None:
    """Cmd 375 NPC_FUNCTION_CLAN_DISMISS_MESSAGE."""
    if not handler.role_id:
        return
    clan = handler.store.role_clan(handler.role_id)
    if clan is None or int(clan["leader_id"]) != int(handler.role_id):
        handler.send(375, Writer().u8(0).u8(0).string("只有族长才能解散家族").data())
        return
    confirmed = bool(payload and payload[0] == 1)
    if not confirmed:
        handler.send(375, Writer().u8(1).u8(0).data())
        return
    handler.store.dismiss_clan(int(clan["clan_id"]))
    handler.send(375, Writer().u8(1).u8(1).data())


def on_clan_unchain(handler, payload: bytes) -> None:
    """Cmd 377 NPC_FUNCTION_CLAN_UNCHAIN_MESSAGE（GroupClan.java:1362-1371）."""
    if not handler.role_id:
        return
    clan = handler.store.role_clan(handler.role_id)
    if clan is None:
        handler.send(377, Writer().u8(0).string("您当前没有家族").data())
        return
    if int(clan["leader_id"]) == int(handler.role_id):
        handler.send(377, Writer().u8(0).string("族长请使用解散家族功能").data())
        return
    handler.store.remove_clan_member(int(clan["clan_id"]), handler.role_id)
    handler.send(377, Writer().u8(1).data())


def on_clan_promotion(handler, payload: bytes) -> None:
    """Cmd 378 NPC_FUNCTION_CLAN_PROMOTION_MESSAGE（GroupClan.java:1294-1305）."""
    if not handler.role_id:
        return
    clan = handler.store.role_clan(handler.role_id)
    if clan is None or int(clan["leader_id"]) != int(handler.role_id):
        handler.send(378, Writer().u8(0).string("只有族长才能任免职务").data())
        return
    r = Reader(payload)
    try:
        target_id = r.i32()
        duty = r.u8()
    except ValueError:
        return
    handler.store.set_clan_duty(int(clan["clan_id"]), target_id, duty)
    handler.send(378, Writer().u8(1).u8(duty & 0xFF).data())


def on_clan_info(handler, payload: bytes) -> None:
    """Cmd 381 CLAN_INFO_MESSAGE（GroupClan.java:1199-1218）."""
    if not handler.role_id:
        return
    clan = handler.store.role_clan(handler.role_id)
    if clan is None:
        handler.send(381, Writer().u8(0).string("您还没有加入家族").data())
        return
    leader = handler.store.role(int(clan["leader_id"]))
    members = handler.store.clan_members(int(clan["clan_id"]))
    w = Writer()
    w.u8(1)
    w.string(str(clan["name"]))
    w.string(str(leader["name"]) if leader else "")
    w.i16(len(members))
    w.string(str(clan["bulletin"]))
    w.i32(int(clan["bank_roll"]))
    w.i32(100)                        # dailyBankRoll
    w.u8(int(clan["level"]) & 0xFF)
    w.i32(int(clan["liveness"]))
    w.i32(10)                         # dailyLiveness
    w.u8(0)                           # skill count = 0
    handler.send(381, w.data())


def on_clan_build(handler, payload: bytes) -> None:
    """Cmd 385 NPC_FUNCTION_CLAN_BUILD_MESSAGE."""
    if not handler.role_id:
        return
    clan = handler.store.role_clan(handler.role_id)
    if clan is None:
        handler.send(385, Writer().u8(0).string("您还没有加入家族").data())
        return
    members = handler.store.clan_members(int(clan["clan_id"]))
    w = Writer()
    w.u8(1)
    w.string(str(clan["name"]))
    w.u8(int(clan["level"]) & 0xFF)
    w.i16(len(members))
    w.i32(int(clan["bank_roll"]))
    w.i32(100)
    handler.send(385, w.data())


def on_clan_level_up(handler, payload: bytes) -> None:
    """Cmd 387 NPC_FUNCTION_CLAN_LEVEL_UP（GroupClan.java:1240-1250）."""
    if not handler.role_id:
        return
    clan = handler.store.role_clan(handler.role_id)
    if clan is None or int(clan["leader_id"]) != int(handler.role_id):
        handler.send(387, Writer().u8(0).u8(1).string("只有族长才能升级家族").data())
        return
    new_lvl = handler.store.level_up_clan(int(clan["clan_id"]))
    if new_lvl is None:
        handler.send(387, Writer().u8(0).u8(1).string("家族经费不足（需要 500）").data())
        return
    handler.send(387, Writer().u8(1).data())


# ---------- 帮派系统（Cmd 96 / 97 / 98 / 103 / 105 / 107 / 226 / 537） ----------


def on_gang_new(handler, payload: bytes) -> None:
    """Cmd 96 NPC_FUNCTION_GANG_NEW_MESSAGE（GroupGang.java:1117-1131）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        name = r.string().strip()
        nick = r.string().strip() if len(payload) > r.pos else name[:2]
    except ValueError:
        handler.send(96, Writer().u8(0).string("帮派名称格式异常").data())
        return
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    if not name or len(name) > 12:
        handler.send(96, Writer().u8(0).string("帮派名称长度需为 1-12 字").data())
        return
    if handler.store.role_gang(handler.role_id) is not None:
        handler.send(96, Writer().u8(0).string("您已经加入帮派").data())
        return
    if int(role["money"]) < GANG_CREATE_COST:
        handler.send(96, Writer().u8(0).string(f"银两不足，创建帮派需要 {GANG_CREATE_COST} 两").data())
        return
    gid = handler.store.create_gang(name, nick or name[:2], handler.role_id)
    if gid is None:
        handler.send(96, Writer().u8(0).string("该帮派名称已被使用").data())
        return
    new_money = int(role["money"]) - GANG_CREATE_COST
    handler.store.update_vitals(handler.role_id, money=new_money)
    handler.send(96, Writer().u8(1).i32(gid).string(name).string(nick or name[:2]).i64(new_money).data())


def on_gang_invite(handler, payload: bytes) -> None:
    """Cmd 97 NPC_FUNCTION_GANG_INVITE_MESSAGE（GroupGang.java:1086-1092, 1233-1238）."""
    if not handler.role_id:
        return
    gang = handler.store.role_gang(handler.role_id)
    if gang is None:
        handler.send(97, Writer().u8(0).string("您还没有加入帮派").data())
        return
    r = Reader(payload)
    try:
        _flag = r.u8()
        target_name = r.string().strip()
    except ValueError:
        return
    target = handler.store.role_by_name(target_name)
    if target is None:
        handler.send(97, Writer().u8(0).string("目标玩家不存在").data())
        return
    tid = int(target["role_id"])
    if handler.store.role_gang(tid) is not None:
        handler.send(97, Writer().u8(0).string("对方已有帮派").data())
        return
    handler.send(97, Writer().u8(1).data())
    _send_to(
        handler.server,
        tid,
        98,
        Writer()
        .u8(2)
        .i32(int(gang["gang_id"]))
        .string(f"邀请您加入帮派【{gang['name']}】")
        .i32(int(handler.role_id))
        .string(str(gang["name"]))
        .string(str(gang["nick_name"]))
        .data(),
    )


def on_gang_accept(handler, payload: bytes) -> None:
    """Cmd 98 NPC_FUNCTION_GANG_ACCEPT_MESSAGE（GroupGang.java:926-951, 1180-1188）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        accepted = r.u8() == 1
        inviter_id = r.i32()
        gang_id = r.i32()
    except ValueError:
        return
    if not accepted or handler.store.role_gang(handler.role_id) is not None:
        return
    handler.store.add_gang_member(gang_id, handler.role_id, duty=0)
    gang = handler.store.role_gang(handler.role_id)
    if gang is None:
        return
    w = Writer()
    w.u8(1)
    w.i32(gang_id)
    w.string(f"成功加入帮派【{gang['name']}】")
    w.i32(inviter_id)
    w.string(str(gang["name"]))
    w.string(str(gang["nick_name"]))
    w.i32(int(handler.role_id))
    w.u8(int(gang["level"]) & 0xFF)
    w.u8(len(handler.store.gang_members(gang_id)) & 0xFF)
    w.string(str(gang["name"]))
    handler.send(98, w.data())


def on_gang_dismiss(handler, payload: bytes) -> None:
    """Cmd 103 NPC_FUNCTION_GANG_DISMISS_MESSAGE（GroupGang.java:1000-1012）."""
    if not handler.role_id:
        return
    gang = handler.store.role_gang(handler.role_id)
    if gang is None or int(gang["leader_id"]) != int(handler.role_id):
        handler.send(103, Writer().u8(0).u8(0).string("只有帮主才能解散帮派").data())
        return
    confirmed = bool(payload and payload[0] == 1)
    if not confirmed:
        handler.send(103, Writer().u8(1).u8(0).data())
        return
    handler.store.dismiss_gang(int(gang["gang_id"]))
    handler.send(103, Writer().u8(1).u8(1).data())


def on_gang_unchain(handler, payload: bytes) -> None:
    """Cmd 105 NPC_FUNCTION_GANG_UNCHAIN_MESSAGE（GroupGang.java:1133-1142）."""
    if not handler.role_id:
        return
    gang = handler.store.role_gang(handler.role_id)
    if gang is None:
        handler.send(105, Writer().u8(0).string("您当前没有帮派").data())
        return
    if int(gang["leader_id"]) == int(handler.role_id):
        handler.send(105, Writer().u8(0).string("帮主请使用解散帮派功能").data())
        return
    handler.store.remove_gang_member(int(gang["gang_id"]), handler.role_id)
    handler.send(105, Writer().u8(1).data())


def on_gang_build(handler, payload: bytes) -> None:
    """Cmd 107 NPC_FUNCTION_GANG_BUILD_MESSAGE（GroupGang.java:953-964）."""
    if not handler.role_id:
        return
    gang = handler.store.role_gang(handler.role_id)
    if gang is None:
        handler.send(107, Writer().u8(0).string("您还没有加入帮派").data())
        return
    members = handler.store.gang_members(int(gang["gang_id"]))
    w = Writer()
    w.u8(1)
    w.string(str(gang["name"]))
    w.u8(int(gang["level"]) & 0xFF)
    w.i16(len(members))
    w.i32(int(gang["bank_roll"]))
    w.i32(200)
    handler.send(107, w.data())


def on_gang_level_up(handler, payload: bytes) -> None:
    """Cmd 226 NPC_FUNCTION_GANG_LEVEL_UP（GroupGang.java:1094-1104）."""
    if not handler.role_id:
        return
    gang = handler.store.role_gang(handler.role_id)
    if gang is None or int(gang["leader_id"]) != int(handler.role_id):
        handler.send(226, Writer().u8(0).u8(1).string("只有帮主才能升级帮派").data())
        return
    new_lvl = handler.store.level_up_gang(int(gang["gang_id"]))
    if new_lvl is None:
        handler.send(226, Writer().u8(0).u8(1).string("帮派资金不足（需要 1000）").data())
        return
    handler.send(226, Writer().u8(1).data())


def on_gang_member_list(handler, payload: bytes) -> None:
    """Cmd 537 NPC_FUNCTION_GANG_CLAN_MEMBER_MESSAGE（GroupGang.java:966-995）."""
    if not handler.role_id:
        handler.send(537, b"\x00")
        return
    gang = handler.store.role_gang(handler.role_id)
    if gang is None:
        handler.send(537, b"\x00")
        return
    leader = handler.store.role(int(gang["leader_id"]))
    members = handler.store.gang_members(int(gang["gang_id"]))
    w = Writer()
    w.u8(len(members) & 0xFF)
    w.i32(int(gang["gang_id"]))
    w.u8(int(gang["duty"]) & 0xFF)
    w.string(str(gang["name"]))
    w.string(str(gang["nick_name"]))
    w.string(str(leader["name"]) if leader else "")
    w.string("核心家族")
    w.u8(1)                           # maxPage
    for m in members:
        _write_member(w, handler.server, m)
    handler.send(537, w.data())


# ---------- 结婚 / 师徒 / 结义（Cmd 182~199） ----------


def on_marry_check(handler, payload: bytes) -> None:
    """Cmd 189 MARRY_CHECK_MESSAGE."""
    if not handler.role_id:
        return
    bonds = handler.store.bonds_for(handler.role_id, BOND_MARRY)
    if bonds:
        handler.send(189, Writer().u8(0).string("您已经结为侠侣了").data())
        return
    handler.send(189, Writer().u8(1).string("符合结婚条件，可向心仪侠士求婚").data())


def on_marry_invite(handler, payload: bytes) -> None:
    """Cmd 190 MARRY_INVITE_MESSAGE."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        target_name = r.string().strip()
    except ValueError:
        return
    me = handler.store.role(handler.role_id)
    target = handler.store.role_by_name(target_name)
    if me is None or target is None or int(target["role_id"]) == int(handler.role_id):
        handler.send(190, Writer().u8(0).string("对方不在线或不存在").data())
        return
    tid = int(target["role_id"])
    if handler.store.bonds_for(handler.role_id, BOND_MARRY) or handler.store.bonds_for(tid, BOND_MARRY):
        handler.send(190, Writer().u8(0).string("双方必须均为单身").data())
        return
    handler.send(190, Writer().u8(1).string("求婚邀请已发出").data())
    _send_to(handler.server, tid, 190, Writer().u8(2).i32(int(handler.role_id)).string(str(me["name"])).data())


def on_marry_accept(handler, payload: bytes) -> None:
    """Cmd 191 MARRY_ACCEPT_MESSAGE."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        accepted = r.u8() == 1
        proposer_id = r.i32()
    except ValueError:
        return
    me = handler.store.role(handler.role_id)
    prop = handler.store.role(proposer_id)
    if me is None or prop is None:
        return
    if not accepted:
        _send_to(handler.server, proposer_id, 191, Writer().u8(0).string(f"{me['name']}婉拒了你的求婚").data())
        return
    handler.store.add_bond(BOND_MARRY, proposer_id, handler.role_id, title="神雕侠侣")
    msg = f"恭喜 {prop['name']} 与 {me['name']} 喜结良缘！"
    handler.send(191, Writer().u8(1).string(msg).data())
    _send_to(handler.server, proposer_id, 191, Writer().u8(1).string(msg).data())


def on_marry_unchain(handler, payload: bytes) -> None:
    """Cmd 192 MARRY_UNCHAIN_MESSAGE."""
    if not handler.role_id:
        return
    removed = handler.store.remove_bond(handler.role_id, BOND_MARRY)
    if removed <= 0:
        handler.send(192, Writer().u8(0).string("您当前没有伴侣").data())
        return
    handler.send(192, Writer().u8(1).string("已解除侠侣关系").data())


def on_teacher_invite(handler, payload: bytes) -> None:
    """Cmd 194 TEACHER_INVITE_MESSAGE."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        target_name = r.string().strip()
    except ValueError:
        return
    me = handler.store.role(handler.role_id)
    target = handler.store.role_by_name(target_name)
    if me is None or target is None or int(target["role_id"]) == int(handler.role_id):
        handler.send(194, Writer().u8(0).string("目标玩家不存在").data())
        return
    handler.send(194, Writer().u8(1).string("师徒邀请已发出").data())
    _send_to(handler.server, int(target["role_id"]), 194, Writer().u8(2).i32(int(handler.role_id)).string(str(me["name"])).data())


def on_teacher_accept(handler, payload: bytes) -> None:
    """Cmd 195 TEACHER_ACCEPT_MESSAGE."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        accepted = r.u8() == 1
        master_id = r.i32()
    except ValueError:
        return
    if not accepted:
        return
    handler.store.add_bond(BOND_TEACHER, master_id, handler.role_id, title="师徒")
    handler.send(195, Writer().u8(1).string("拜师成功！").data())
    _send_to(handler.server, master_id, 195, Writer().u8(1).string("收徒成功！").data())


def on_teacher_unchain(handler, payload: bytes) -> None:
    """Cmd 196 TEACHER_UNCHAIN_MESSAGE."""
    if not handler.role_id:
        return
    r = Reader(payload)
    peer_id = None
    try:
        if len(payload) >= 4:
            peer_id = r.i32()
    except ValueError:
        pass
    removed = handler.store.remove_bond(handler.role_id, BOND_TEACHER, peer_id)
    handler.send(196, Writer().u8(1 if removed else 0).string("已解除师徒关系" if removed else "未找到师徒关系").data())


def on_sworn_brother(handler, payload: bytes) -> None:
    """Cmd 183 SWORN_COMMIT_BROTHER_MESSAGE：与目标结义。"""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        peer_id = r.i32()
        title = r.string().strip() if len(payload) > r.pos else "桃园结义"
    except ValueError:
        return
    if peer_id == int(handler.role_id) or handler.store.role(peer_id) is None:
        handler.send(183, Writer().u8(0).string("结义对象无效").data())
        return
    handler.store.add_bond(BOND_SWORN, handler.role_id, peer_id, title=title or "桃园结义")
    handler.send(183, Writer().u8(1).string(f"结义成功！名号：【{title or '桃园结义'}】").data())


def on_teacher_group_list(handler, payload: bytes) -> None:
    """Cmd 450 TEACHING_RELATION_LIST_MESSAGE（GameWorld.processTeacherGroupListMessage）."""
    if not handler.role_id:
        return
    bonds = handler.store.bonds_for(handler.role_id, BOND_TEACHER)
    rows: list[tuple[int, str, int, int]] = []
    finder = getattr(handler.server, "find_handlers_by_role", lambda _: [])
    for b in bonds:
        ra, rb = int(b["role_a"]), int(b["role_b"])
        if ra == int(handler.role_id):
            peer_id, rel = rb, 2  # 徒弟
        else:
            peer_id, rel = ra, 1  # 师傅
        peer = handler.store.role(peer_id)
        if peer is None:
            continue
        online = 1 if finder(peer_id) else 0
        rows.append((peer_id, str(peer["name"]), rel, online))
    if not rows:
        handler.send(450, Writer().u8(0).string("您当前还没有师徒关系").data())
        return
    w = Writer().u8(1).u8(len(rows) & 0xFF)
    for pid, name, rel, online in rows:
        w.i32(pid).string(name).u8(rel & 0xFF).u8(online & 0xFF)
    handler.send(450, w.data())


_JOB_NAMES = {
    0: "飘渺宫",
    1: "天音寺",
    2: "凌烟阁",
    3: "武当山",
    4: "天山派",
    5: "五毒教",
}


def on_marry_show(handler, payload: bytes) -> None:
    """Cmd 510 MARRY_SHOW_MESSAGE（GameWorld.process_MARRY_SHOW_MESSAGE）."""
    if not handler.role_id:
        return
    bonds = handler.store.bonds_for(handler.role_id, BOND_MARRY)
    if not bonds:
        handler.send(510, Writer().u8(0).data())
        return
    b = bonds[0]
    ra, rb = int(b["role_a"]), int(b["role_b"])
    peer_id = rb if ra == int(handler.role_id) else ra
    peer = handler.store.role(peer_id)
    if peer is None:
        handler.send(510, Writer().u8(0).data())
        return
    finder = getattr(handler.server, "find_handlers_by_role", lambda _: [])
    online_str = "在线" if finder(peer_id) else "离线"
    job_str = _JOB_NAMES.get(int(peer["job"]), "江湖散人")
    clan = handler.store.role_clan(peer_id)
    gang = handler.store.role_gang(peer_id)
    w = Writer().u8(1)
    # spouseBase (4): 名称, 在线, 门派, 等级
    w.string(str(peer["name"])).string(online_str).string(job_str).string(f"{int(peer['grade'])}级")
    # spouseDetail (8): 关系, 家族, 地位, 帮派, 职务, 订婚日期, 结婚日期, 姻缘值
    w.string(str(b.get("title") or "神雕侠侣"))
    w.string(str(clan["name"]) if clan else "无")
    w.string("成员" if clan else "无")
    w.string(str(gang["name"]) if gang else "无")
    w.string("帮众" if gang else "无")
    w.string("江湖良辰").string("喜结良缘").string("999")
    # hasMiniPlayer = false
    w.u8(0)
    handler.send(510, w.data())


def on_see_gang_info(handler, payload: bytes) -> None:
    """Cmd 264 SEE_GANG_INFO_MESSAGE（GameWorld.processSeeGangInfoMessage）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    target_id = 0
    try:
        if len(payload) >= 4:
            target_id = r.i32()
    except ValueError:
        target_id = 0
    gang = handler.store.role_gang(target_id) if target_id > 0 else None
    if gang is None:
        handler.send(264, Writer().u8(0).string("该侠客暂未加入帮派").data())
        return
    members = handler.store.gang_members(int(gang["gang_id"]))
    master = next((m for m in members if int(m.get("duty", 0)) == 1), None)
    master_name = str(master["name"]) if master else "帮主"
    w = Writer().u8(1)
    w.string(str(gang.get("nick_name") or gang["name"]))
    w.string(str(gang["name"]))
    w.string(str(gang.get("core_clan") or "无"))
    w.string(master_name)
    w.u8(int(gang.get("level", 1)) & 0xFF)
    w.i16(len(members))
    w.i32(int(gang.get("funds", 0)))
    w.i32(100)
    handler.send(264, w.data())
