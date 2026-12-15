"""竞技团战 / 帮派跑商 / 城战 / 比武押注 / 多货币与元宝复活 / 改名处理器。

覆盖协议：
  - 帮派跑商：Cmd 540 (跑商角色列表) / 541 (变更跑商) / 542 (取消跑商) / 543 (跑商日志)
  - 城战与联赛：Cmd 557 (设置指挥) / 558 (编辑指挥) / 559 (提交城战设置)
  - 比武大会押注：Cmd 597 (八强列表) / 598 (押注) / 617 (新版押注)
  - 多货币与充值/元宝复活：Cmd 281~285 (货币同步下行) / 289 (元宝充值) / 328 (元宝原地复活) / 600 (元宝兑换)
  - 改名服务：Cmd 356 (角色改名) / 357 (帮派改名) / 443 (家族改名)
"""

from __future__ import annotations

import logging
import time

from core.buffer import Reader, Writer
from game.world.combat_engine import hpmp_payload

log = logging.getLogger("zjh.game.arena_ops")

RELIVE_YUANBAO_COST = 10


# ---------- 多货币下行封装（Cmd 281~285） ----------


def update_money_payload(amount: int) -> bytes:
    """Cmd 281 ROLE_UPDATE_MONEY_MESSAGE."""
    return Writer().i64(int(amount)).data()


def update_unbind_gold_payload(amount: int, delta: int = 0) -> bytes:
    """Cmd 283 ROLE_UPDATE_UNBINDMONEY_MESSAGE：i32 新余额 + i16 变化量。

    客户端 processUpdateUnBingMoneyMessage 先读 i32 余额，再读 i16 delta 决定
    “获得/损失”飘字；缺 delta 会读到后续残留字节，导致提示金额随机。
    """
    d = max(-32768, min(32767, int(delta)))
    return Writer().i32(int(amount)).u16(d & 0xFFFF).data()


def update_bind_money_payload(amount: int, delta: int = 0) -> bytes:
    """Cmd 282 ROLE_UPDATE_BINDMONEY_MESSAGE：i32 新礼金 + i16 变化量。

    GameWorld.processUpdateBingMoneyMessage（GameWorld.java:8168-8173）先读
    i32 余额覆盖 user.goldCoin，再读 i16 决定“获得/损失”飘字。
    """
    d = max(-32768, min(32767, int(delta)))
    return Writer().i32(max(0, int(amount))).u16(d & 0xFFFF).data()


# ---------- 帮派跑商（Cmd 540~543） ----------


def on_gang_business_list(handler, payload: bytes) -> None:
    """Cmd 540 GANG_BUSINESS_ROLE_LIST_MESSAGE（GroupGang.java:1059-1084）."""
    if not handler.role_id:
        return
    gang = handler.store.role_gang(handler.role_id)
    if gang is None:
        handler.send(540, Writer().u8(0).string("您还没有加入帮派").data())
        return
    members = handler.store.gang_members(int(gang["gang_id"]))
    w = Writer()
    w.u8(1)
    w.u8(5)                           # gangBusinessRoleMaxNum
    w.u8(len(members) & 0xFF)
    for m in members:
        rid = int(m["role_id"])
        online = bool(getattr(handler.server, "find_handlers_by_role", lambda _: [])(rid))
        w.i32(rid)
        w.string(str(m["name"]))
        w.string(str(gang["name"]))
        w.u8(0)                       # status: 0=未开始
        w.u8(1 if online else 0)
    handler.send(540, w.data())


def on_gang_business_change(handler, payload: bytes) -> None:
    """Cmd 541 GANG_BUSINESS_ROLE_CHANGE（GroupGang.java:1035-1047）."""
    if not handler.role_id:
        return
    handler.send(541, Writer().u8(1).string("帮派跑商商人设置成功").u8(0).data())


def on_gang_business_delete(handler, payload: bytes) -> None:
    """Cmd 542 GANG_BUSINESS_ROLE_DELETE（GroupGang.java:1049-1056）."""
    if not handler.role_id:
        return
    handler.send(542, Writer().u8(1).string("已取消该成员的跑商资格").data())


def on_gang_business_info(handler, payload: bytes) -> None:
    """Cmd 543 GANG_BUSINESS_INFO_LIST（GroupGang.java:1014-1033）."""
    w = Writer()
    w.u8(0)
    w.u8(1)                           # totalPages
    w.u8(1)                           # 1 条跑商记录
    w.u8(1)
    w.string(time.strftime("%m-%d %H:%M"))
    w.string("帮派跑商系统已就绪，完成后可增加帮派资金。")
    handler.send(543, w.data())


# ---------- 城战指挥与比武大会押注（Cmd 557~559 / 597~598 / 617） ----------


def on_cwar_captain(handler, payload: bytes) -> None:
    """Cmd 557 / 558 / 559 帮派城战指挥设置。"""
    if not handler.role_id:
        return
    gang = handler.store.role_gang(handler.role_id)
    if gang is None:
        handler.send(557, Writer().u8(0).string("您尚未加入帮派").data())
        return
    handler.store.kv_set(handler.role_id, "cwar", "captain", int(handler.role_id))
    handler.send(557, Writer().u8(1).string(f"已任命为【{gang['name']}】城战指挥！").data())


def on_contest_board(handler, payload: bytes) -> None:
    """Cmd 597 BET_FORM_ELIMINATION：比武大会八强榜单。"""
    rows = handler.store.top_roles(order_by="grade", limit=8, offset=0)
    w = Writer()
    w.u8(len(rows) & 0xFF)
    for row in rows:
        w.i32(int(row["role_id"]))
        w.string(str(row["name"]))
        w.u8(int(row["grade"]) & 0xFF)
    handler.send(597, w.data())


def on_contest_bet(handler, payload: bytes) -> None:
    """Cmd 598 / 617 比武大会押注。"""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        target_id = r.i32()
        amount = max(100, r.i32()) if len(payload) >= 8 else 100
    except ValueError:
        handler.send(598, Writer().u8(0).string("押注参数异常").data())
        return
    role = handler.store.role(handler.role_id)
    if role is None or int(role["money"]) < amount:
        handler.send(598, Writer().u8(0).string("银两不足，无法押注").data())
        return
    new_money = int(role["money"]) - amount
    handler.store.update_vitals(handler.role_id, money=new_money)
    handler.store.kv_set(handler.role_id, "contest", "bet", {"target_id": target_id, "amount": amount})
    handler.send(281, update_money_payload(new_money))
    handler.send(598, Writer().u8(1).string(f"押注成功！已押注 {amount} 两").data())


# ---------- 充值 / 元宝复活（Cmd 289 / 328 / 600） ----------


def on_skymoney_charge(handler, payload: bytes) -> None:
    """Cmd 289 / 600 沙箱元宝充值与兑换，并自动累计 VIP 进度与发放达标档位奖励。"""
    if not handler.role_id:
        return
    r = Reader(payload)
    amount = 100
    try:
        if len(payload) >= 4:
            amount = max(10, min(100000, r.i32()))
    except ValueError:
        pass
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    from zjh.inventory import update_goods_payload
    from zjh.vip import apply_recharge_or_vip

    res = apply_recharge_or_vip(handler.store, handler.role_id, add_gold=amount, grant_rewards=True)
    new_gold = res["unbind_gold"]
    handler.send(283, update_unbind_gold_payload(new_gold, amount))
    if res["bag_ops"]:
        handler.send(68, update_goods_payload(res["bag_ops"]))
    msg = f"充值成功！获得 {amount} 元宝（当前 {res['vip_title']}）"
    if res["newly_unlocked_tiers"]:
        msg += f"，已自动发放 VIP{res['newly_unlocked_tiers'][-1]} 累充奖励！"
    handler.send(289, Writer().u8(1).i32(new_gold).string(msg).data())


def on_relive_by_yuanbao(handler, payload: bytes) -> None:
    """Cmd 328 RELIVE_BYYUANBAO_MESSAGE：消耗元宝原地满血复活。"""
    if not handler.role_id:
        return
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    cur_gold = int(role["unbind_gold"])
    if cur_gold < RELIVE_YUANBAO_COST:
        handler.send(328, Writer().u8(0).string(f"元宝不足，原地复活需要 {RELIVE_YUANBAO_COST} 元宝").data())
        return
    new_gold = cur_gold - RELIVE_YUANBAO_COST
    max_hp, max_mp = int(role["max_hp"]), int(role["max_mp"])
    handler.store.update_vitals(handler.role_id, hp=max_hp, mp=max_mp, unbind_gold=new_gold)
    handler.invuln_until = time.monotonic() + 6.0
    handler.send(140, hpmp_payload(handler.role_id, 3, max_hp, max_mp))
    handler.send(283, update_unbind_gold_payload(new_gold, -RELIVE_YUANBAO_COST))
    handler.send(328, Writer().u8(1).i32(new_gold).string("元宝原地复活成功！").data())


# ---------- 合服 / 改名服务（Cmd 356 / 357 / 443） ----------


def on_rename_role(handler, payload: bytes) -> None:
    """Cmd 356 HEFU_MODIFY_ROLE：角色改名。"""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        new_name = r.string().strip()
    except ValueError:
        handler.send(356, Writer().u8(0).string("名称格式错误").data())
        return
    if not new_name or len(new_name) > 12:
        handler.send(356, Writer().u8(0).string("角色名长度需为 1-12 字").data())
        return
    if not handler.store.rename_role(handler.role_id, new_name):
        handler.send(356, Writer().u8(0).string("该角色名已被占用").data())
        return
    handler.send(356, Writer().u8(1).string(new_name).data())


def on_rename_gang(handler, payload: bytes) -> None:
    """Cmd 357 HEFU_MODIFY_GANG_NAME：帮派改名。"""
    if not handler.role_id:
        return
    gang = handler.store.role_gang(handler.role_id)
    if gang is None or int(gang["leader_id"]) != int(handler.role_id):
        handler.send(357, Writer().u8(0).string("只有帮主才能修改帮派名称").data())
        return
    r = Reader(payload)
    try:
        new_name = r.string().strip()
    except ValueError:
        return
    if not handler.store.rename_gang(int(gang["gang_id"]), new_name):
        handler.send(357, Writer().u8(0).string("帮派名称已被占用").data())
        return
    handler.send(357, Writer().u8(1).string(new_name).data())


def on_rename_clan(handler, payload: bytes) -> None:
    """Cmd 443 HEFU_MODIFY_CLAN_NAME_MESSAGE：家族改名。"""
    if not handler.role_id:
        return
    clan = handler.store.role_clan(handler.role_id)
    if clan is None or int(clan["leader_id"]) != int(handler.role_id):
        handler.send(443, Writer().u8(0).string("只有族长才能修改家族名称").data())
        return
    r = Reader(payload)
    try:
        new_name = r.string().strip()
    except ValueError:
        return
    if not handler.store.rename_clan(int(clan["clan_id"]), new_name):
        handler.send(443, Writer().u8(0).string("家族名称已被占用").data())
        return
    handler.send(443, Writer().u8(1).string(new_name).data())
