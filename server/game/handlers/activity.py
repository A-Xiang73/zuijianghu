"""活动 / 首充 / 物品详情 / 快捷助手 / 聊天 / 菜单兜底协议处理。

覆盖协议：
  - 首充与商城：Cmd 726/727/728/734/43/173
  - 小柔新手引导：Cmd 495(STAR_ADD) / Cmd 498(STAR_DEAL)
  - 聊天与快捷指令：Cmd 160
  - 菜单防转圈：Cmd 362(属性称号) / Cmd 46(好友) / Cmd 297(精彩活动) / Cmd 274(江湖排行)
"""

from __future__ import annotations

import logging
import time

from core.buffer import Reader, Writer
from game.world.combat_engine import hpmp_payload
from game.world.models import scene_payload
from zjh import quests, shop
from zjh.inventory import BAG_DRUG, item_from_config, update_goods_payload

log = logging.getLogger("zjh.game.activity")

# 首充礼包展示物品：(icon_id, goods_id, goods_type, name, num, desc)
# icon_id 均已在 server/config/asset_index.json 的 pgg 范围内校验。
FIRST_RECHARGE_REWARDS = (
    (1001, 100001, 1, "金创药", 5, "行走江湖必备良药，使用后恢复气血。"),
    (1002, 100002, 1, "补气散", 5, "清神补气丹药，使用后恢复内力。"),
    (2001, 200001, 2, "精炼兽皮", 3, "打造防具所需的优质材料。"),
    (3001, 300001, 0, "新手侠客服", 1, "初入江湖的定制外装，轻便护身。"),
)

_REWARD_BY_ID = {goods_id: item for item in FIRST_RECHARGE_REWARDS for goods_id in (item[1],)}


def first_recharge_payload() -> bytes:
    """Cmd 726 FIRST_RECHARGE（FirstRecharge.java:445-460）."""
    w = Writer()
    w.i32(len(FIRST_RECHARGE_REWARDS))
    for icon_id, goods_id, goods_type, name, num, _desc in FIRST_RECHARGE_REWARDS:
        w.i32(icon_id)
        w.i32(goods_id)
        w.i32(goods_type)
        w.string(name)
        w.u8(num)
    return w.data()


def recharge_favorable_payload() -> bytes:
    """Cmd 727 RECHARGE_FAVORABLE（FirstRecharge.java:461-486）：展示 8 档累充 VIP 阶梯福利."""
    from zjh.vip import VIP_TIERS, TIER8_WEAPON_BY_JOB

    w = Writer()
    w.u8(len(VIP_TIERS))
    for tier in VIP_TIERS:
        w.string(f"{tier['title']}（累充{tier['required_gold']}元宝）")
        resolved = []
        for gid, num in tier["rewards"]:
            real_id = TIER8_WEAPON_BY_JOB[0] if gid == "JOB_T8_WEAPON" else int(gid)
            try:
                it = item_from_config(real_id, num=num)
                resolved.append((int(it.get("icon", 1001)), real_id, int(it.get("type", 1)), it["name"], int(num)))
            except KeyError:
                continue
        w.u8(len(resolved))
        for icon_id, goods_id, goods_type, name, num in resolved:
            w.i32(icon_id)
            w.i32(goods_id)
            w.i32(goods_type)
            w.string(name)
            w.u8(min(255, num))
    return w.data()


def recharge_activity_list_payload() -> bytes:
    """Cmd 728 RECHARGE_ACTIVITY_LIST（FirstRecharge.java:487-496）."""
    w = Writer()
    w.i32(1)
    w.i32(1)
    w.string("首充豪礼活动")
    return w.data()


# 商城菜单/商品数据来自原服抓包（server/config/shop.json），见 zjh.shop。
# 菜单 8 项：装备材料道具(二级 20/22/23)、坐骑时装、其他道具、道具装备(二级 3/7)、
# 礼金商店、积分商店、充值中心、绑定元宝商店；货币 0 银两 / 1 礼金 / 2 元宝 /
# 5 本期积分 / 29 绑定元宝。
SHOP_MENU = shop.SHOP_MENU
SHOP_MENU_ITEMS = shop.SHOP_MENU_ITEMS
SHOP_MENU_TO_GOODS = shop.SHOP_MENU_TO_GOODS
SHOP_ITEM_IDS = shop.SHOP_ITEM_IDS
# 175 回包 discIconID：与 174 一致填 0，客户端按货币名称绘制。
_SILVER_ICON = 0


def goods_pay_menu_payload() -> bytes:
    """Cmd 173 GET_GOODSPY_MENU_LIST_MESSAGE（GameWorld.java:2957-3018, b=0）.

    读取顺序是「名称 → u8 是否有二级 → i32 id → u8 二级项数 → 二级(name,i32 id)」。
    菜单用原服 8 项：装备材料道具/坐骑时装/其他道具/道具装备/礼金商店/
    积分商店/充值中心/绑定元宝商店，前两项（装备材料道具、道具装备）带二级页签。
    """
    return shop.menu_payload()


def goods_pay_list_payload(
    menu_id: int,
    money: int,
    unbind_gold: int = 0,
    balances: dict[int, int] | None = None,
) -> bytes:
    """Cmd 174 GET_GOODSPY_LIST_MESSAGE 回包（GameWorld.java:11821-11850）.

    balances 以货币类型为键（0 银两 / 1 礼金 / 2 元宝 / 5 本期积分 / 29 绑定元宝），
    缺省只填银两与元宝，兼容旧调用。
    """
    bal = {0: int(money), 2: int(unbind_gold)}
    if balances:
        bal.update({int(k): int(v) for k, v in balances.items()})
    return shop.list_payload(int(menu_id), bal)


def _fmt_gold(n: int) -> str:
    """元宝按客户端的金/银 100 进制文案显示：4880 -> 48金80银。"""
    n = int(n)
    if n % 100 == 0:
        return f"{n // 100}金"
    if n < 100:
        return f"{n}银"
    return f"{n // 100}金{n % 100}银"


def goods_pay_result_payload(
    ok: bool,
    message: str,
    money: int,
    money_type: int = 0,
    currency_name: str = "银两",
) -> bytes:
    """Cmd 175 PAYFOR_GOODSPY_MESSAGE 回包（GameWorld.java:6443-6480）.

    尾部 22 字节是 DropSupplyClient.buyResult 的强校验块：
    i32 BUY_MAGIC + u8 版本 + 16 字节 UUID + u8 状态，长度必须恰好 22。

    money_type 必须是本次实际扣的货币：客户端 refreshMyMoneyBy 按类型覆盖本地
    余额，用元宝付款却回 0（银两）会把银两显示成元宝余额。
    """
    w = Writer()
    w.string(message)
    w.u8(1 if ok else 0)         # 是否刷新商品/余额
    if ok:
        w.u8(1)                  # numDisc
        w.i8(money_type & 0xFF)  # 0 银两 / 2 元宝
        w.i64(max(0, int(money)))  # 购买后余额
        w.string(currency_name)
        w.i16(_SILVER_ICON)
        w.u8(0)                  # fuctionReadGoodsListForAlert count = 0
    w.i32(0x42594231)            # BUY_MAGIC
    w.u8(1)
    w.i64(0)
    w.i64(0)
    w.u8(0 if ok else 1)         # 0 成功 / 1 失败
    return w.data()


def _bag_full_tip(handler, bag_type: int) -> str:
    """满包提示带上包名与当前格数，指引玩家先去整理或扩容。"""
    names = {0: "装备", 1: "药品", 2: "材料", 3: "任务", 4: "宝物"}
    name = names.get(int(bag_type), "背包")
    try:
        cap = int(handler.store.bag_capacity(handler.role_id, int(bag_type)))
    except Exception:
        cap = 0
    return f"{name}包裹已满（{cap} 格），请先整理或扩容后再购买"


def ranking_menu_payload() -> bytes:
    """Cmd 274 SHOW_RANKING_LIST（复用 processGetPayGoodsMenuListMessage(1)）."""
    entries = (
        (1, "侠客等级榜"),
        (2, "江湖财富榜"),
    )
    w = Writer()
    w.u8(len(entries))
    for rid, name in entries:
        w.string(name)
        w.u8(0xFF)
        w.i32(rid)
        w.u8(0)
    w.string("0")
    return w.data()


def activity_menu_payload() -> bytes:
    """Cmd 297 ACTIVITY_LIST_MENU_MESSAGE（GameWorld.java:2800-2850）."""
    w = Writer()
    w.u8(2)
    w.u8(8)
    w.string("首次充值")
    w.u8(0xFF)
    w.u8(9)
    w.string("充值活动")
    w.u8(0xFF)
    return w.data()


def goods_detail_payload(goods_type: int, goods_id: int) -> bytes:
    """Cmd 43 GET_GOODS_DETAIL_MESSAGE（GameWorld.java:3061-3113, 1163-1190）."""
    item = _REWARD_BY_ID.get(int(goods_id))
    desc = item[5] if item else "江湖常用物品。"
    display_type = 1 if goods_type in (0, 5, 6, 7) else int(goods_type)
    w = Writer()
    w.u8(0)                      # result = 0（成功）
    w.u8(display_type)           # questGoodsShowIntroType
    if display_type == 4:
        w.u8(0)                  # questGoodsShowIntroSubType != 11
    w.string(desc)               # 说明正文
    w.u8(0)                      # 职业限制数 = 0
    w.i32(0)                     # 价格
    w.u8(0)                      # 附加说明行数 = 0
    return w.data()


def chat_payload(
    channel: int,
    sender_id: int,
    sender_name: str,
    content: str,
    *,
    is_gm: int = 0,
    scroll_type: int = 0,
) -> bytes:
    """Cmd 160 CHAT_MESSAGE 下行（GameWorld.processChatMessage）.

    channel: 0=全 1=私 2=队 3=族 4=帮 5=区 6=世 7=系.
    """
    ch = int(channel) & 0x0F
    w = Writer()
    w.u8(ch)
    if ch == 7:
        w.u8(int(scroll_type) & 0xFF)
        w.u8(0)                  # specialType
    w.u8(0)                      # subFlag
    w.i32(int(sender_id))
    w.u8(int(is_gm) & 0xFF)
    w.string(str(sender_name))
    w.string(str(content))
    w.u8(0)                      # goodsSize
    w.u8(0)                      # posSize
    return w.data()


def star_add_payload(
    star_id: int,
    icon_id: int,
    name: str,
    alert: str,
    *,
    quest_id: int = 0,
    show_time: int = -1,
) -> bytes:
    """Cmd 495 STAR_ADD（QuickStarManager.java:459-475 & Controller.java:238-252）."""
    cmd_type = 3 if quest_id > 0 else 2
    w = Writer()
    w.i32(int(star_id))
    w.i32(int(icon_id))
    w.i32(cmd_type)
    w.u8(0)                      # flag
    w.string(str(name))
    w.string(str(alert))
    w.i16(int(show_time))        # -1 = 保持显示直到点击处理
    if cmd_type == 3:
        w.i32(3)                 # Controller.functionType = 3 (任务快捷寻路 Cmd 504)
        w.i32(int(quest_id))
    return w.data()


def star_deal_payload(alert: str = "", quest_id: int = 0) -> bytes:
    """Cmd 498 STAR_DEAL（QuickStarManager.java:477-489）."""
    w = Writer()
    w.string(str(alert))
    # 只有 cmdType == 3 时客户端才会 setAlert(string)；其他值只清 loading，
    # 文本完全不绘制（点击小柔表现为「返回空值」）。没有可追踪任务时也走 3，
    # questId=0 时由 Cmd 504 返回「未找到对应任务目标」提示。
    w.i32(3)                     # cmdType = 3 -> 弹出 alert
    w.i32(3)                     # Controller.functionType = 3 (Cmd 504)
    w.i32(int(quest_id))
    return w.data()


def current_guide_hint(handler) -> tuple[str, int]:
    """根据当前角色等级与任务进度生成全阶段动态引导文本与目标任务 ID。"""
    stored = handler.store.quests(handler.role_id) if handler.role_id else {}
    role = handler.store.role(handler.role_id) if handler.role_id else None
    grade = int(role["grade"]) if role is not None else 1

    # 1. 有已完成待交的任务
    for q in quests.all_quests():
        if int(q.get("type", 0)) in (5, 7, 9, 10):
            continue
        qid = int(q["id"])
        entry = stored.get(qid)
        if entry and int(entry["state"]) == 1:
            loc = str(q.get("map") or q.get("chapter") or "").strip()
            loc_tip = f"前往【{loc}】" if loc else ""
            return (
                f"任务【{q['name']}】已完成！快{loc_tip}找【{q['npc_name']}】提交领赏吧。",
                qid,
            )
    # 2. 有进行中的任务
    for q in quests.all_quests():
        if int(q.get("type", 0)) in (5, 7, 9, 10):
            continue
        qid = int(q["id"])
        entry = stored.get(qid)
        if entry and int(entry["state"]) == 0:
            return (
                f"任务【{q['name']}】进度 {entry['progress']}/{q['total']}：{q['guide_text']}",
                qid,
            )
    # 3. 有可接新任务：优先挑选满足当前等级的任务，若仅有高等级任务则给出练级提示
    avail = [
        q for q in quests.available_quests(stored)
        if int(q.get("type", 0)) not in (5, 7, 9, 10)
    ]
    ready = [q for q in avail if int(q.get("req_level", 1) or 1) <= grade]
    if ready:
        # 优先当前等级段内最贴近角色等级的任务（新手 1 级仍优先 100001 初入江湖）
        ready.sort(key=lambda q: (abs(grade - int(q.get("req_level", 1) or 1)), int(q["id"])))
        q = ready[0]
        loc = str(q.get("map") or q.get("chapter") or "").strip()
        loc_tip = f"（{loc}）" if loc else ""
        return (
            f"推荐任务：找【{q['npc_name']}】{loc_tip}接取【{q['name']}】！",
            int(q["id"]),
        )

    from game.world.models import recommended_scene_for_level

    _rec_sid, rec_name, rec_band = recommended_scene_for_level(grade)
    if avail:
        avail.sort(key=lambda q: (int(q.get("req_level", 1) or 1), int(q["id"])))
        nxt = avail[0]
        nxt_lv = int(nxt.get("req_level", grade + 1) or (grade + 1))
        return (
            f"当前 {grade} 级，建议先前往【{rec_name}({rec_band}级)】打怪练级，升至 {nxt_lv} 级即可解锁任务【{nxt['name']}】。",
            int(nxt["id"]),
        )
    if grade < 40:
        return (
            f"当前 {grade} 级，推荐前往【{rec_name}({rec_band}级)】刷怪升级，并可在商城银两购买过渡装备、找技能导师学习新招。",
            0,
        )
    return (
        f"当前 {grade} 级，推荐挑战【{rec_name}({rec_band}级)】与高阶副本获取橙装/终极神兵。",
        0,
    )


def push_entry_guide(handler) -> None:
    """进场景后首次下发欢迎提示、聊天引导与小柔新手引导气泡。"""
    if not getattr(handler.server, "scene_extras", False) or not handler.role_id:
        return
    if getattr(handler, "_greeted", False):
        return
    handler._greeted = True

    hint, qid = current_guide_hint(handler)
    # 系统频道 + 区域频道各发一条，既给新手引导也让「全」页签非空
    handler.send(
        160,
        chat_payload(7, 0, "系统提示", hint, is_gm=1, scroll_type=0),
    )
    handler.send(
        160,
        chat_payload(
            5,
            0,
            "江湖小柔",
            "提示：点右上【功能】可开当前地图/世界地图；聊天请切到【区】或【世】再点输入（支持 /heal 满血、/tp 1001~1004 传送）。",
            is_gm=1,
        ),
    )
    if qid > 0:
        handler.send(
            495,
            star_add_payload(900001, 1001, "新手引导", hint, quest_id=qid, show_time=60),
        )


# ---------- 协议处理器 ----------


def on_first_recharge(handler, payload: bytes) -> None:
    handler.send(726, first_recharge_payload())


def on_recharge_favorable(handler, payload: bytes) -> None:
    handler.send(727, recharge_favorable_payload())


def on_recharge_activity_list(handler, payload: bytes) -> None:
    handler.send(728, recharge_activity_list_payload())


def on_first_recharge_flag(handler, payload: bytes) -> None:
    # 0 = 显示首充按钮，1 = 隐藏（GameWorld.java:2787-2794）
    handler.send(734, b"\x00")


def on_goods_pay_menu(handler, payload: bytes) -> None:
    handler.send(173, goods_pay_menu_payload())


def on_function_common(handler, payload: bytes) -> None:
    """Cmd 539 FUNCTION_COMMON_MEESAGE：i16 menuId + i16 functionId。

    功能菜单里带 function_id 的公共菜单项走这里（``FunctionMenu.isCommon()``）。
    客户端会先 ``setLoadingState(ONLOADING)``，服务端不回包就一直转圈，
    所以即使 functionId 未实现也要回一个空菜单把加载态清掉。
    目前只配置了「江湖商城」= functionId 1（menus.json）。
    """
    r = Reader(payload)
    try:
        menu_id = r.i16()
        function_id = r.i16()
    except ValueError:
        menu_id, function_id = -1, -1
    if function_id == 1:
        handler.send(173, goods_pay_menu_payload())
        return
    log.info("function common menu unhandled menu=%s function=%s", menu_id, function_id)
    w = Writer()
    w.u8(0)          # 一级菜单 0 项
    w.string("0")    # Channel_ID
    handler.send(173, w.data())


def _role_money_values(handler) -> dict[int, int]:
    """按货币类型取角色余额：0 银两 / 1 礼金 / 2 元宝 / 5 积分 / 29 绑定元宝。"""
    role = handler.store.role(handler.role_id) if handler.role_id else None

    def get(key: str) -> int:
        try:
            return max(0, int(role[key] or 0))
        except (KeyError, IndexError, TypeError, ValueError):
            return 0

    return {
        0: get("money"),
        1: get("lijin"),
        2: get("unbind_gold"),
        5: get("jifen"),
        29: get("bind_gold"),
    }


def on_goods_list(handler, payload: bytes) -> None:
    """Cmd 174：i32 menuId + u8 页码（GameWorld.java:14248-14257）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        menu_id = r.i32()
    except ValueError:
        menu_id = 0
    if int(menu_id) == 5:
        # 「充值中心」不是商品列表：原服对 5 号菜单回 Cmd 176 服务菜单。
        handler.send(176, shop.recharge_payload())
        return
    balances = _role_money_values(handler)
    handler.send(
        174,
        goods_pay_list_payload(
            menu_id, balances[0], balances[2], balances,
        ),
    )


def _fmt_money(money_type: int, value: int) -> str:
    """礼金/元宝按客户端金-银(100 进制)显示，其余货币直接写数字。"""
    return _fmt_gold(value) if int(money_type) in (1, 2) else str(int(value))


_CURRENCY_FIELD = {
    0: ("money", 281),
    1: ("lijin", 282),
    2: ("unbind_gold", 283),
    5: ("jifen", 0),
    29: ("bind_gold", 0),
}


def on_goods_pay(handler, payload: bytes) -> None:
    """Cmd 175：i32 数量 + i32 goodsId + i32 menuId（GameWorld.java:15013-15024）.

    定价按原服 (菜单, 商品) 条目走：同一 goods_id 在礼金店/积分店/绑定元宝店
    价格与货币都不同，只按 goods_id 查 items.json 会扣错货币。
    """
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        count = r.i32()
        goods_id = r.i32()
        menu_id = r.i32()
    except ValueError:
        handler.send(175, goods_pay_result_payload(False, "购买信息异常", 0))
        return
    count = max(1, min(99, int(count)))
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    money = int(role["money"])
    found = shop.find(menu_id, goods_id)
    if found is None:
        handler.send(175, goods_pay_result_payload(False, "商品不存在", money))
        return
    entry, _exact = found
    money_type = int(entry["money_type"])
    unit_price = max(1, int(entry["price"]))
    total = unit_price * count
    item_name = str(entry["name"])
    currency = shop.CURRENCY_NAME.get(money_type, str(entry.get("currency", "银两")))
    field, sync_cmd = _CURRENCY_FIELD.get(money_type, ("money", 281))
    try:
        cur = int(role[field] or 0)
    except (KeyError, IndexError, TypeError, ValueError):
        cur = 0
    if entry.get("direct_buy") is False:
        hint = str(entry.get("obtain_hint") or "任务、副本掉落或充值活动获取")
        handler.send(
            175,
            goods_pay_result_payload(
                False,
                f"{item_name} 为稀有装备，不可直接购买！获取途径：{hint}",
                cur, money_type, currency,
            ),
        )
        return
    if cur < total:
        handler.send(
            175,
            goods_pay_result_payload(
                False,
                f"{currency}不足，需要 {_fmt_money(money_type, total)}",
                cur, money_type, currency,
            ),
        )
        return
    try:
        item = item_from_config(goods_id, num=count)
    except KeyError:
        handler.send(175, goods_pay_result_payload(False, "商品配置缺失", cur, money_type, currency))
        return
    bag_type = int(entry.get("bag", item.get("type", BAG_DRUG)))
    slot, new_slot = handler.store.bag_add(handler.role_id, bag_type, item)
    if slot < 0:
        handler.send(
            175,
            goods_pay_result_payload(
                False, _bag_full_tip(handler, bag_type), cur, money_type, currency,
            ),
        )
        return
    new_bal = cur - total
    handler.store.update_vitals(handler.role_id, **{field: new_bal})
    if sync_cmd == 281:
        from game.handlers.arena_ops import update_money_payload
        handler.send(281, update_money_payload(new_bal))
    elif sync_cmd == 282:
        from game.handlers.arena_ops import update_bind_money_payload
        handler.send(282, update_bind_money_payload(new_bal, -total))
    elif sync_cmd == 283:
        from game.handlers.arena_ops import update_unbind_gold_payload
        handler.send(283, update_unbind_gold_payload(new_bal, -total))
    handler.send(
        175,
        goods_pay_result_payload(
            True,
            f"消耗 {_fmt_money(money_type, total)}{currency}购得 {item_name} x{count}",
            new_bal, money_type, currency,
        ),
    )
    stored = handler.bag_item(bag_type, slot) or item
    if new_slot:
        op = {"op": 0, "slot": slot, "item": stored}
    else:
        op = {"op": 1, "bag_type": bag_type, "slot": slot,
              "num": int(stored.get("num", count))}
    handler.send(68, update_goods_payload([op]))


_GOODS_PAY_INTRO = {
    100001: (
        "江湖常见外伤药，止血生肌。",
        "使用后恢复气血 50 点。",
        "售价 50 两，各大城镇药铺均有出售。",
    ),
    100002: (
        "调息理气的散剂，行功走岔时服用。",
        "使用后恢复气血 30 点、内力 50 点。",
        "售价 50 两。",
    ),
    100003: (
        "以百年药草炼成，重伤亦可回天。",
        "使用后恢复气血 120 点。",
        "售价 120 两。",
    ),
}


def goods_pay_intro_text(goods_id: int) -> str:
    """商城「详情」正文：客户端 processGET_GOODSSPY_DETAIL_MESSAGE 只读一个
    string，按 \\n 拆成多行拼进商品说明，没有 result 前缀。"""
    lines = _GOODS_PAY_INTRO.get(int(goods_id))
    if lines:
        return "\n".join(lines)
    try:
        item = item_from_config(goods_id)
    except KeyError:
        return "商品信息暂缺。"
    body = [str(item.get("desc") or f"{item.get('name', '商品')}，江湖常见之物。")]
    lvl = int(item.get("level", 1) or 1)
    atk = int(item.get("attack", 0) or 0)
    dfn = int(item.get("defense", 0) or 0)
    hpb = int(item.get("hp_bonus", 0) or 0)
    if atk > 0 or dfn > 0 or hpb > 0:
        stats = []
        if atk > 0:
            stats.append(f"攻击 +{atk}")
        if dfn > 0:
            stats.append(f"防御 +{dfn}")
        if hpb > 0:
            stats.append(f"气血 +{hpb}")
        body.append(f"装备等级：{lvl} 级｜" + "、".join(stats))
    heal = int(item.get("heal", 0) or 0)
    mp_heal = int(item.get("mp_heal", 0) or 0)
    if heal > 0:
        body.append(f"使用后恢复气血 {heal} 点。")
    if mp_heal > 0:
        body.append(f"使用后恢复内力 {mp_heal} 点。")
    found = shop.find(0, int(goods_id))
    shop_entry = found[0] if found else None
    if shop_entry and shop_entry.get("direct_buy") is False:
        hint = str(shop_entry.get("obtain_hint") or "任务、副本掉落或充值活动获取")
        body.append("【商城仅展示·不可直接购买】")
        body.append(f"【获取途径】{hint}")
    else:
        body.append(f"售价 {int(item.get('price', 0) or 0)} 两。")
    return "\n".join(body)


def on_goods_pay_detail(handler, payload: bytes) -> None:
    """Cmd 223 GET_GOODSSPY_DETAIL_MESSAGE：i32 menuId + i32 goodsId。

    客户端点「详情」时会把加载圈一直转到回包到达为止（GameWorld
    .processGET_GOODSSPY_DETAIL_MESSAGE 首行才 setLoadingState(NOLOADING)），
    旧实现没注册 223，日志里是 unhandled，界面永远停在滚动条上。
    """
    r = Reader(payload)
    try:
        menu_id = r.i32()
        goods_id = r.i32()
    except ValueError:
        menu_id, goods_id = 0, 0
    target = int(goods_id) if goods_id else int(menu_id)
    target = SHOP_MENU_TO_GOODS.get(target, target)
    w = Writer()
    w.string(goods_pay_intro_text(target))
    handler.send(223, w.data())


def on_goods_detail(handler, payload: bytes) -> None:
    r = Reader(payload)
    gtype, gid = 1, 0
    try:
        _req_type = r.u8()
        gtype = r.u8()
        gid = r.i32()
    except ValueError:
        pass
    handler.send(43, goods_detail_payload(gtype, gid))


def on_star_deal(handler, payload: bytes) -> None:
    if getattr(handler.server, "scene_extras", False) and handler.role_id:
        hint, qid = current_guide_hint(handler)
        handler.send(498, star_deal_payload(hint, qid))
        if qid <= 0:
            # 没有可追踪任务时也给一条聊天记录，方便玩家在聊天页回看。
            handler.send(160, chat_payload(7, 0, "江湖小柔", hint, is_gm=1))
        return
    handler.send(498, star_deal_payload("江湖小柔：少侠，先在村中接取任务历练一番吧。"))


def on_chat(handler, payload: bytes) -> None:
    """Cmd 160 CHAT_MESSAGE 收发与聊天指令（GameWorld.sendChatMessage:13950-13982）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        channel = r.u8() & 0x0F
        _sender_id = r.i32()
        content = r.string().strip()
    except ValueError:
        return
    if not content:
        return
    role = handler.store.role(handler.role_id)
    sender_name = str(role["name"]) if role is not None else "无名侠客"

    # 便捷单机指令：/heal、/tp <scene_id>、/help
    if content.startswith("/"):
        parts = content.split()
        cmd_word = parts[0].lower()
        if cmd_word in ("/heal", "/满血") and role is not None:
            max_hp, max_mp = int(role["max_hp"]), int(role["max_mp"])
            handler.store.update_vitals(handler.role_id, hp=max_hp, mp=max_mp)
            handler.send(140, hpmp_payload(handler.role_id, 3, max_hp, max_mp))
            handler.send(160, chat_payload(7, 0, "系统", "气血与内力已完全恢复！", is_gm=1))
            return
        if cmd_word == "/tp" and len(parts) >= 2 and handler.scenes is not None:
            try:
                target_scene = int(parts[1])
            except ValueError:
                target_scene = -1
            if handler.scenes.walk_grid(target_scene) is not None:
                from game.handlers import scene_move

                scene_move.broadcast_role_leave(handler, handler.scene_id)
                tx, ty = handler.scenes.nearest_walkable(target_scene, 320, 320, margin=1)
                handler.server.monsters.clear_aggro_for(handler.role_id)  # type: ignore[attr-defined]
                handler.scene_id = target_scene
                handler.x, handler.y = tx, ty
                handler.store.update_position(handler.role_id, tx, ty, target_scene)
                # 与传送门一致：落地先惊退附近的残留怪，避免刚换图就被围
                from game.handlers.combat import _broadcast_released

                moved = handler.server.monsters.release_near(  # type: ignore[attr-defined]
                    target_scene, tx, ty, radius=150.0, scenes=handler.scenes
                )
                _broadcast_released(handler, moved)
                handler.send(32, scene_payload(target_scene, handler.map_name(target_scene), "传送中…"))
                return
            handler.send(160, chat_payload(7, 0, "系统", "场景编号无效，可用：1001新手村 / 1002鹤渡镇 / 1003五毒山 / 1004襄阳城", is_gm=1))
            return
        if cmd_word == "/fuben" and len(parts) >= 2:
            from game.handlers import daily_events

            try:
                iid = int(parts[1])
            except ValueError:
                iid = 2001
            _ok, msg = daily_events.enter_instance(handler, iid)
            handler.send(160, chat_payload(7, 0, "系统", msg, is_gm=1))
            return
        if cmd_word == "/help":
            handler.send(160, chat_payload(7, 0, "系统", "可用指令：/heal 满血满蓝 | /tp 1001~1004 切换地图 | /fuben 2001~2003 进副本", is_gm=1))
            return

    # 禁言拦截：/ 系统指令仍然可用（上面已 return），普通聊天不再广播。
    uid = getattr(handler, "uid", None) or (int(role["uid"]) if role is not None else 0)
    if uid:
        account = handler.store.account(int(uid))
        muted_until = int(account["muted_until"] or 0) if account else 0
        if muted_until == -1 or muted_until > int(time.time()):
            if muted_until == -1:
                tail = "（永久禁言）"
            else:
                left = max(0, muted_until - int(time.time()))
                tail = "（剩余 %d 分 %d 秒）" % (left // 60, left % 60)
            handler.send(
                160,
                chat_payload(7, 0, "系统", "您已被禁言，无法发送聊天消息" + tail, is_gm=1),
            )
            log.info("chat blocked: role=%s muted_until=%s", handler.role_id, muted_until)
            return

    out_ch = channel if channel in (1, 2, 3, 4, 5, 6) else 5
    pkt = chat_payload(out_ch, handler.role_id, sender_name, content)
    if out_ch == 6:
        handler.server.broadcast_all(160, pkt)  # type: ignore[attr-defined]
    elif out_ch == 1:
        # 私聊点对点投递：_sender_id 在客户端上行中为目标 role_id
        target_id = int(_sender_id)
        if target_id > 0 and target_id != int(handler.role_id):
            if handler.store.relation_exists(target_id, handler.role_id, 1):
                handler.send(160, chat_payload(7, 0, "系统", "对方已将你加入黑名单，无法私聊。", is_gm=1))
                return
            finder = getattr(handler.server, "find_handlers_by_role", None)
            peers = finder(target_id) if finder else []
            if not peers:
                handler.send(160, chat_payload(7, 0, "系统", "对方当前不在线。", is_gm=1))
                return
            for peer in peers:
                try:
                    peer.send(160, pkt)
                except OSError:
                    pass
        handler.send(160, pkt)
    elif out_ch == 2:
        # 队伍频道：广播给所在队伍的全体成员
        teams = getattr(handler.server, "teams", None)
        members = teams.member_ids(handler.role_id) if teams is not None else []
        if not members:
            handler.send(160, chat_payload(7, 0, "系统", "您当前不在队伍中。", is_gm=1))
            return
        finder = getattr(handler.server, "find_handlers_by_role", None)
        if finder:
            for mid in members:
                for peer in finder(mid):
                    try:
                        peer.send(160, pkt)
                    except OSError:
                        pass
    elif out_ch == 3:
        # 家族频道
        clan = handler.store.role_clan(handler.role_id)
        if clan is None:
            handler.send(160, chat_payload(7, 0, "系统", "您当前没有加入家族。", is_gm=1))
            return
        finder = getattr(handler.server, "find_handlers_by_role", None)
        if finder:
            for m in handler.store.clan_members(int(clan["clan_id"])):
                for peer in finder(int(m["role_id"])):
                    try:
                        peer.send(160, pkt)
                    except OSError:
                        pass
    elif out_ch == 4:
        # 帮派频道
        gang = handler.store.role_gang(handler.role_id)
        if gang is None:
            handler.send(160, chat_payload(7, 0, "系统", "您当前没有加入帮派。", is_gm=1))
            return
        finder = getattr(handler.server, "find_handlers_by_role", None)
        if finder:
            for m in handler.store.gang_members(int(gang["gang_id"])):
                for peer in finder(int(m["role_id"])):
                    try:
                        peer.send(160, pkt)
                    except OSError:
                        pass
    else:
        handler.server.broadcast_scene(handler.scene_id, 160, pkt)  # type: ignore[attr-defined]


def on_attr_title(handler, payload: bytes) -> None:
    """Cmd 362 ROLE_POPULARITY_LIST_MESSAGE：空声望分组，避免打开属性页转圈。"""
    handler.send(362, b"\x00")


def on_friends_list(handler, payload: bytes) -> None:
    """Cmd 46 FRIENDS_LIST：0 好友 + 1 页（客户端会自动补 GM 好友）。"""
    handler.send(46, b"\x00\x01")


def on_activity_menu(handler, payload: bytes) -> None:
    """Cmd 297 ACTIVITY_LIST_MENU_MESSAGE：活动菜单。"""
    handler.send(297, activity_menu_payload())


def on_ranking_menu(handler, payload: bytes) -> None:
    """Cmd 274 SHOW_RANKING_LIST：排行菜单。"""
    handler.send(274, ranking_menu_payload())
