"""社交关系（好友 / 黑名单 / 仇人）与邮件系统处理器。

覆盖协议：
  - 好友：Cmd 46 (FRIENDS_LIST) / Cmd 47 (FRIENDS_ONLINE_INFORM) / Cmd 48 (FRIENDS_MANAGE)
  - 黑名单：Cmd 49 (ROLE_BLACK_LIST) / Cmd 50 (BLACK_LIST_MANAGE)
  - 仇人：Cmd 51 (ROLE_ENEMY_LIST) / Cmd 52 (ENEMY_LIST_MANAGE)
  - 邮件：Cmd 209~215 (含客服邮件 214 与新邮件提醒 215) / Cmd 436 (领取附件)
"""

from __future__ import annotations

import logging
import time

from core.buffer import Reader, Writer
from game.world.combat_engine import reward_payload
from zjh.constants import JOBS
from zjh.inventory import (
    BAG_DRUG,
    item_from_config,
    update_goods_payload,
    write_goods,
)

log = logging.getLogger("zjh.game.social")

REL_FRIEND = 0
REL_BLACK = 1
REL_ENEMY = 2
MAX_RELATIONS = 50
ATTACH_MONEY_GRID = 120  # ClientConstants.ATTACH_MONEY_GRID


def _is_online(handler, role_id: int) -> bool:
    finder = getattr(handler.server, "find_handlers_by_role", None)
    if finder is None:
        return False
    return bool(finder(int(role_id)))


_JOB_NAMES = ("少林", "武当", "峨眉", "丐帮", "唐门", "五毒")


def _job_name(job_id: int) -> str:
    idx = int(job_id)
    if 0 <= idx < len(_JOB_NAMES):
        return _JOB_NAMES[idx]
    return "江湖侠客"


# ---------- 好友 / 黑名单 / 仇人 ----------


def on_friends_list(handler, payload: bytes) -> None:
    """Cmd 46 FRIENDS_LIST（GameWorld.java:2819-2841, 14204-14210）."""
    if not handler.role_id:
        handler.send(46, b"\x00\x01")
        return
    r = Reader(payload)
    page, page_size = 0, 10
    try:
        if len(payload) >= 2:
            page = r.u8()
            page_size = max(1, min(50, r.u8()))
    except ValueError:
        pass
    rows = handler.store.relations(handler.role_id, REL_FRIEND)
    total = len(rows)
    max_page = max(1, (total + page_size - 1) // page_size)
    page = min(page, max_page - 1)
    chunk = rows[page * page_size : (page + 1) * page_size]

    w = Writer()
    w.u8(len(chunk))
    w.u8(max_page)
    for row in chunk:
        rid = int(row["role_id"])
        w.i32(rid)
        w.string(str(row["name"]))
        w.u8(0)                                       # relation = 普通好友
        w.u8(0)                                       # subRelation
        w.u8(1 if _is_online(handler, rid) else 0)    # online
    handler.send(46, w.data())


def notify_friends_online(handler, online: bool = True) -> int:
    """角色上线/下线时通知当前在线的好友（系统频道提示 + Cmd 47 同步），返回通知人数."""
    if not handler.role_id:
        return 0
    finder = getattr(handler.server, "find_handlers_by_role", None)
    if finder is None:
        return 0
    role = handler.store.role(handler.role_id)
    rname = str(role["name"]) if role is not None else f"侠客{handler.role_id}"
    from game.handlers.activity import chat_payload

    state_txt = "已上线" if online else "已下线"
    pkt_chat = chat_payload(7, 0, "系统", f"您的好友 {rname} {state_txt}。", is_gm=1)
    notified = 0
    for row in handler.store.relations(handler.role_id, REL_FRIEND):
        fid = int(row["role_id"])
        peers = finder(fid)
        if not peers:
            continue
        for peer in peers:
            try:
                peer.send(160, pkt_chat)
            except OSError:
                pass
        notified += 1
    return notified


def on_friends_online_inform(handler, payload: bytes) -> None:
    """Cmd 47 FRIENDS_ONLINE_INFORM_MESSAGE（GameWorld.java:3762 历史空分支）.

    若客户端或测试工具主动查询好友在线态，下发在线好友数量与 (role_id, online) 明细。
    """
    if not handler.role_id:
        handler.send(47, b"\x00")
        return
    rows = handler.store.relations(handler.role_id, REL_FRIEND)
    online_rows = [row for row in rows if _is_online(handler, int(row["role_id"]))]
    w = Writer()
    w.u8(len(online_rows) & 0xFF)
    for row in online_rows:
        w.i32(int(row["role_id"]))
        w.string(str(row["name"]))
        w.u8(1)
    handler.send(47, w.data())


def on_friends_manage(handler, payload: bytes) -> None:
    """Cmd 48 FRIENDS_MANAGE（GameWorld.java:3530-3625, 13672-13682）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        op = r.u8()               # 0=添加, 1=删除（客户端 putBoolean(!isAdd)）
        target_name = r.string().strip()
    except ValueError:
        return
    target = handler.store.role_by_name(target_name)
    if target is None:
        handler.send(48, Writer().i8(-2).data())      # 人物不存在
        return
    tid = int(target["role_id"])
    tname = str(target["name"])
    if tid == int(handler.role_id):
        handler.send(48, Writer().i8(-5).data())      # 不能加自己
        return
    if op == 0:
        if handler.store.relation_exists(handler.role_id, tid, REL_FRIEND):
            handler.send(48, Writer().i8(-1).data())  # 已经添加过
            return
        if handler.store.relation_exists(handler.role_id, tid, REL_BLACK):
            handler.send(48, Writer().i8(-4).data())  # 黑名单内
            return
        if handler.store.relation_exists(handler.role_id, tid, REL_ENEMY):
            handler.send(48, Writer().i8(-6).data())  # 仇人
            return
        if len(handler.store.relations(handler.role_id, REL_FRIEND)) >= MAX_RELATIONS:
            handler.send(48, Writer().i8(-3).data())  # 空间已满
            return
        handler.store.add_relation(handler.role_id, tid, REL_FRIEND)
    else:
        handler.store.remove_relation(handler.role_id, tid, REL_FRIEND)

    w = Writer()
    w.i8(0)
    w.u8(op & 0xFF)
    w.i32(tid)
    w.string(tname)
    w.u8(0)                                           # relation
    w.u8(0)                                           # subRelation
    w.u8(1 if _is_online(handler, tid) else 0)
    handler.send(48, w.data())


def on_black_list(handler, payload: bytes) -> None:
    """Cmd 49 ROLE_BLACK_LIST（GameWorld.java:2224-2270）."""
    if not handler.role_id:
        handler.send(49, b"\x00")
        return
    rows = handler.store.relations(handler.role_id, REL_BLACK)
    w = Writer()
    w.u8(len(rows) & 0xFF)
    for row in rows:
        rid = int(row["role_id"])
        w.i32(rid)
        w.string(str(row["name"]))
        w.u8(1)                                       # relation = 屏蔽
        w.u8(1 if _is_online(handler, rid) else 0)
    handler.send(49, w.data())


def on_black_manage(handler, payload: bytes) -> None:
    """Cmd 50 BLACK_LIST_MANAGE（GameWorld.java:3464-3528, 13655-13661）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        op = r.u8()               # 0=添加, 1=删除
        target_name = r.string().strip()
    except ValueError:
        return
    target = handler.store.role_by_name(target_name)
    if target is None:
        handler.send(50, Writer().i8(-2).data())
        return
    tid = int(target["role_id"])
    tname = str(target["name"])
    if tid == int(handler.role_id):
        handler.send(50, Writer().i8(-4).data())
        return
    if op == 0:
        if handler.store.relation_exists(handler.role_id, tid, REL_BLACK):
            handler.send(50, Writer().i8(-1).data())
            return
        if handler.store.relation_exists(handler.role_id, tid, REL_FRIEND):
            handler.send(50, Writer().i8(-5).data())  # 不能将好友加入黑名单
            return
        if len(handler.store.relations(handler.role_id, REL_BLACK)) >= MAX_RELATIONS:
            handler.send(50, Writer().i8(-3).data())
            return
        handler.store.add_relation(handler.role_id, tid, REL_BLACK)
    else:
        handler.store.remove_relation(handler.role_id, tid, REL_BLACK)

    w = Writer()
    w.i8(0)
    w.u8(op & 0xFF)
    w.i32(tid)
    w.string(tname)
    if op == 0:
        w.u8(1 if _is_online(handler, tid) else 0)
    handler.send(50, w.data())


def on_enemy_list(handler, payload: bytes) -> None:
    """Cmd 51 ROLE_ENEMY_LIST（GameWorld.java:2737-2756, 14113-14119）."""
    if not handler.role_id:
        handler.send(51, b"\x00\x00\x01")
        return
    r = Reader(payload)
    page, page_size = 0, 10
    try:
        if len(payload) >= 2:
            page = r.u8()
            page_size = max(1, min(50, r.u8()))
    except ValueError:
        pass
    rows = handler.store.relations(handler.role_id, REL_ENEMY)
    total = len(rows)
    max_page = max(1, (total + page_size - 1) // page_size)
    page = min(page, max_page - 1)
    chunk = rows[page * page_size : (page + 1) * page_size]

    w = Writer()
    w.u8(page & 0xFF)
    w.u8(len(chunk) & 0xFF)
    w.u8(max_page & 0xFF)
    for row in chunk:
        rid = int(row["role_id"])
        online = 1 if _is_online(handler, rid) else 0
        w.i32(rid)
        w.string(str(row["name"]))
        w.u8(online)
        if online:
            w.u8(int(row["grade"]) & 0xFF)
            w.string(_job_name(int(row["job"])))
    handler.send(51, w.data())


def on_enemy_operate(handler, payload: bytes) -> None:
    """Cmd 52 ENEMY_LIST_MANAGE（GameWorld.java:17040-17086, 14121-14127）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        op = r.u8()
        target_id = r.i32()
    except ValueError:
        return
    target = handler.store.role(int(target_id))
    tname = str(target["name"]) if target is not None else ""
    ok = True
    err = ""
    if target is None:
        ok, err = False, "人物不存在"
    elif int(target_id) == int(handler.role_id):
        ok, err = False, "不能操作自己"
    elif op == 1:
        if handler.store.relation_exists(handler.role_id, target_id, REL_ENEMY):
            ok, err = False, "已在仇人列表中"
        else:
            handler.store.add_relation(handler.role_id, target_id, REL_ENEMY)
    else:
        if not handler.store.remove_relation(handler.role_id, target_id, REL_ENEMY):
            ok, err = False, "对方不在仇人列表中"

    w = Writer()
    w.u8(op & 0xFF)
    w.u8(1 if ok else 0)
    if not ok:
        w.string(err)
    w.i32(int(target_id))
    w.string(tname)
    handler.send(52, w.data())


# ---------- 邮件系统 ----------


def _format_mail_time(ts: int) -> str:
    if ts <= 0:
        return ""
    return time.strftime("%m-%d %H:%M", time.localtime(ts))


def on_email_receive(handler, payload: bytes) -> None:
    """Cmd 209 EMAIL_RECEIVE_MESSAGE（GameWorld.java:8703-8723）."""
    if not handler.role_id:
        handler.send(209, Writer().i16(0).data())
        return
    mails = handler.store.mails(handler.role_id)
    w = Writer()
    w.i16(len(mails))
    for m in mails:
        has_attach = bool(m["attachments"] or int(m["attach_money"]) > 0)
        w.i32(int(m["mail_id"]))
        w.u8(1 if has_attach else 0)                  # text_color
        w.string(str(m["title"] or "无标题"))
        w.string(_format_mail_time(int(m["created_at"])))
        w.u8(1 if int(m["is_locked"]) else 0)
        w.u8(1 if int(m["is_read"]) else 0)
    handler.send(209, w.data())


def on_email_read(handler, payload: bytes) -> None:
    """Cmd 210 EMAIL_READ_MESSAGE（GameWorld.java:8679-8701）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        mail_id = r.i32()
    except ValueError:
        return
    m = handler.store.mail(handler.role_id, mail_id)
    if m is None:
        w = Writer()
        w.u8(0)
        w.string("邮件不存在或已被删除")
        handler.send(210, w.data())
        return
    handler.store.mark_mail_read(handler.role_id, mail_id)
    attachments = list(m["attachments"])
    attach_money = int(m["attach_money"])
    has_attach = bool(attachments or attach_money > 0)

    w = Writer()
    w.u8(1)
    w.string(str(m["from_name"]))
    w.string(str(m["content"]))
    w.u8(1 if has_attach else 0)
    if has_attach:
        w.u8(len(attachments) & 0xFF)
        for idx, item in enumerate(attachments):
            w.u8(idx & 0xFF)
            write_goods(w, item)
        w.i64(attach_money)
    handler.send(210, w.data())


def on_email_write(handler, payload: bytes) -> None:
    """Cmd 211 EMAIL_WRITE_MESSAGE（GameWorld.java:8725-8731, 15779-15801）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        to_name = r.string().strip()
        title = r.string().strip()
        content = r.string().strip()
        goods_cnt = r.u8()
        req_goods: list[tuple[int, int, int]] = []
        for _ in range(goods_cnt):
            slot = r.u8()
            bag_type = r.u8()
            num = r.i16()
            req_goods.append((slot, bag_type, max(1, num)))
        attach_money = max(0, r.i32())
        _flag = r.u8() if len(payload) > r.pos else 0
    except ValueError:
        handler.send(211, Writer().u8(0).string("邮件格式异常").data())
        return

    sender = handler.store.role(handler.role_id)
    if sender is None:
        return
    target = handler.store.role_by_name(to_name)
    if target is None:
        handler.send(211, Writer().u8(0).string("收件人不存在").data())
        return
    to_rid = int(target["role_id"])
    if handler.store.relation_exists(to_rid, handler.role_id, REL_BLACK):
        handler.send(211, Writer().u8(0).string("对方已将你加入黑名单").data())
        return

    cur_money = int(sender["money"])
    if attach_money > cur_money:
        handler.send(211, Writer().u8(0).string("银两不足，无法附带该金额").data())
        return

    # 校验附件物品是否都在背包中
    bag_items: list[tuple[int, int, int, dict]] = []
    for slot, bag_type, num in req_goods:
        item = handler.bag_item(bag_type, slot)
        if item is None or int(item.get("num", 1)) < num:
            handler.send(211, Writer().u8(0).string("附件物品不存在或数量不足").data())
            return
        bag_items.append((bag_type, slot, num, item))

    # 扣除背包物品与银两
    attachments: list[dict] = []
    bag_ops: list[dict] = []
    for bag_type, slot, num, item in bag_items:
        cur_num = int(item.get("num", 1))
        sent_item = dict(item)
        sent_item["num"] = num
        attachments.append(sent_item)
        if cur_num <= num:
            handler.store.bag_delete(handler.role_id, bag_type, slot)
            bag_ops.append({"op": 2, "bag_type": bag_type, "slot": slot})
        else:
            rem = dict(item)
            rem["num"] = cur_num - num
            handler.store.bag_set(handler.role_id, bag_type, slot, rem)
            bag_ops.append({"op": 1, "bag_type": bag_type, "slot": slot, "num": rem["num"]})

    if attach_money > 0:
        new_money = cur_money - attach_money
        handler.store.update_vitals(handler.role_id, money=new_money)
        handler.send(139, reward_payload(money=new_money))
    if bag_ops:
        handler.send(68, update_goods_payload(bag_ops))

    handler.store.send_mail(
        to_rid,
        handler.role_id,
        str(sender["name"]),
        title or "江湖飞鸽",
        content,
        attachments=attachments,
        attach_money=attach_money,
    )
    handler.send(211, Writer().u8(1).string("邮件发送成功").data())

    # 对方在线时推送新邮件红点 Cmd 215
    finder = getattr(handler.server, "find_handlers_by_role", None)
    if finder is not None:
        for peer in finder(to_rid):
            try:
                peer.send(215, b"")
            except OSError:
                pass


def on_email_lock(handler, payload: bytes) -> None:
    """Cmd 212 EMAIL_LOCK_MESSAGE（GameWorld.java:8662-8667）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        mail_id = r.i32()
    except ValueError:
        return
    res = handler.store.toggle_mail_lock(handler.role_id, mail_id)
    if res is None:
        handler.send(212, Writer().u8(0).string("邮件不存在").data())
        return
    msg = "邮件已锁定" if res else "邮件已解锁"
    handler.send(212, Writer().u8(1).string(msg).data())


def on_email_delete(handler, payload: bytes) -> None:
    """Cmd 213 EMAIL_DELETE_MESSAGE（GameWorld.java:8652-8660, 15744-15752）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        cnt = r.u8()
        mids = [r.i32() for _ in range(cnt)]
    except ValueError:
        handler.send(213, Writer().u8(0).string("请求参数错误").data())
        return
    deleted, err = handler.store.delete_mails(handler.role_id, mids)
    if err:
        handler.send(213, Writer().u8(0).string(err).data())
        return
    if deleted <= 0:
        handler.send(213, Writer().u8(0).string("没有可删除的邮件").data())
        return
    handler.send(213, Writer().u8(1).data())


def notify_unread_mail(handler) -> bool:
    """若角色存在未读邮件，下发 Cmd 215 EMAIL_HADNEW_MESSAGE（GameWorld.java:8669 无载荷）."""
    if not handler.role_id:
        return False
    mails = handler.store.mails(handler.role_id)
    has_unread = any(not int(m.get("is_read", 0)) for m in mails)
    if has_unread:
        handler.send(215, b"")
    return has_unread


def on_email_service(handler, payload: bytes) -> None:
    """Cmd 214 EMAIL_SERVICE_MESSAGE（GameWorld.java:3821 客服/系统邮件入口）.

    支持玩家提交反馈并自动投递一封系统回执邮件，同时触发 Cmd 215 红点提示。
    """
    if not handler.role_id:
        return
    content = ""
    if payload:
        r = Reader(payload)
        try:
            content = r.string().strip()
        except ValueError:
            content = ""
    reply = (
        f"您的留言「{content[:40]}」已收到，江湖驿馆将尽快处理。"
        if content
        else "欢迎使用醉江湖驿馆客服信箱，如有问题可随时留言。"
    )
    handler.store.send_mail(
        handler.role_id,
        0,
        "江湖驿馆",
        "客服回执",
        reply,
        attachments=[],
        attach_money=0,
    )
    handler.send(214, Writer().u8(1).string("客服信件已投递至收件箱").data())
    handler.send(215, b"")


def on_email_hadnew(handler, payload: bytes) -> None:
    """Cmd 215 EMAIL_HADNEW_MESSAGE（GameWorld.java:4530, 8669 process_EMAIL_NEW）.

    客户端收到 215 即点亮新邮件红点（无载荷）；当存在未读邮件时下发空包。
    """
    notify_unread_mail(handler)


def on_email_attach_receive(handler, payload: bytes) -> None:
    """Cmd 436 EMAIL_ATTACH_RECEIVE_MESSAGE（GameWorld.java:12476-12498, 15737-15742）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        mail_id = r.i32()
        grid_idx = r.i8()
    except ValueError:
        return
    m = handler.store.mail(handler.role_id, mail_id)
    if m is None:
        handler.send(436, Writer().u8(0).string("邮件不存在").data())
        return

    attachments = list(m["attachments"])
    attach_money = int(m["attach_money"])
    if not attachments and attach_money <= 0:
        handler.send(436, Writer().u8(0).string("该邮件没有可领取的附件").data())
        return

    role = handler.store.role(handler.role_id)
    if role is None:
        return
    bag_ops: list[dict] = []
    money_claimed = 0

    def _give_item(item: dict) -> bool:
        btype = int(item.get("type", BAG_DRUG))
        slot, new_slot = handler.store.bag_add(handler.role_id, btype, item)
        if slot < 0:
            return False
        stored = handler.bag_item(btype, slot) or item
        if new_slot:
            bag_ops.append({"op": 0, "slot": slot, "item": stored})
        else:
            bag_ops.append({"op": 1, "bag_type": btype, "slot": slot, "num": int(stored.get("num", 1))})
        return True

    if grid_idx == -1:
        # 一键全领
        remaining: list[dict] = []
        for item in attachments:
            if not _give_item(item):
                remaining.append(item)
        if remaining:
            handler.store.update_mail_attachments(handler.role_id, mail_id, remaining, attach_money)
            if bag_ops:
                handler.send(68, update_goods_payload(bag_ops))
            handler.send(436, Writer().u8(0).string("包裹空间不足，部分附件未能领取").data())
            return
        money_claimed = attach_money
        attachments = []
        attach_money = 0
    elif grid_idx == ATTACH_MONEY_GRID:
        if attach_money <= 0:
            handler.send(436, Writer().u8(0).string("没有可领取的银两").data())
            return
        money_claimed = attach_money
        attach_money = 0
    else:
        if grid_idx < 0 or grid_idx >= len(attachments):
            handler.send(436, Writer().u8(0).string("指定附件不存在").data())
            return
        if not _give_item(attachments[grid_idx]):
            handler.send(436, Writer().u8(0).string("包裹已满，无法领取").data())
            return
        attachments.pop(grid_idx)

    handler.store.update_mail_attachments(handler.role_id, mail_id, attachments, attach_money)
    if money_claimed > 0:
        new_money = int(role["money"]) + money_claimed
        handler.store.update_vitals(handler.role_id, money=new_money)
        handler.send(139, reward_payload(money=new_money))
    if bag_ops:
        handler.send(68, update_goods_payload(bag_ops))

    w = Writer()
    w.u8(1)
    w.i8(grid_idx)
    w.u8(0)                                           # alertCnt = 0
    if grid_idx == ATTACH_MONEY_GRID:
        w.string(f"已领取附件银两 {money_claimed} 两")
    w.u8(0)                                           # addGoodsToPack count = 0（已由 Cmd 68 刷新）
    handler.send(436, w.data())
