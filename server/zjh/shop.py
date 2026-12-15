"""原服商店（Cmd 173 / 174 / 175 / 176）的菜单与商品数据。

数据来自原服抓包 `work/out/zjh_live/shop_menu.json`：
  - 8 个一级菜单，其中「装备材料道具」「道具装备」带二级页签；
  - 379 条商品，货币四种：礼金(1) / 元宝(2) / 本期积分(5) / 绑定元宝(29)，
    另有少数银两(0) 商品；
  - 「充值中心」不是商品列表，点进去服务端回 Cmd 176 服务菜单。
价格、绑定标记一律以原服响应为准，不按 items.json 重算。
"""

from __future__ import annotations

from .protocol import Writer
from .static_conf import load as _load_static

_DATA = _load_static("shop.json")

# 一级菜单：[{name, next, id, children:[{name, id}]}]
# next == 0 表示有二级页签（客户端点一级只展开二级），255 表示直接拉商品。
MENUS: list[dict] = list(_DATA["menus"])

# 商品：{menu_id: [{id,name,icon,bag,level,money_type,price,currency,bind}]}
GOODS: dict[int, list[dict]] = {int(k): list(v) for k, v in _DATA["goods"].items()}

# 兼容旧接口：[(menu_id, name)] 与 {menu_id: (goods_id, ...)}
SHOP_MENU = tuple((int(m["id"]), str(m["name"])) for m in MENUS)
SHOP_MENU_ITEMS = {mid: tuple(int(g["id"]) for g in items) for mid, items in GOODS.items()}
SHOP_MENU_TO_GOODS = {mid: int(items[0]["id"]) for mid, items in GOODS.items() if items}
SHOP_ITEM_IDS = {int(g["id"]) for items in GOODS.values() for g in items}

# 请求的 PayGoodsMenuId -> 商品表键。
# 原服一级菜单「装备材料道具」的 id 是 0，但 174 回包里的 PayGoodsMenuId 是 1
# （抓包 0 号菜单请求返回 menuId=1），客户端后续 175 也回传 1。
REQ_ALIAS = {0: 1}

# 货币类型 -> 名称。与客户端 ClientConstants.REWAED_STR 对应：
# 0 金钱 / 1 礼金 / 2 元宝 / 5 自定义图标货币（本期积分）/ 29 绑定元宝。
CURRENCY_NAME = {
    0: "银两",
    1: "礼金",
    2: "元宝",
    5: "本期积分",
    29: "绑定元宝",
}

# 原服 174 每行 discIconID 一律为 0（货币图标由客户端按名称绘制），
# 这里保持 0，换成自定义图标 id 反而会覆盖客户端内置货币图标。
_ICON = {0: 0, 1: 0, 2: 0, 5: 0, 29: 0}

# Cmd 176 服务菜单（充值中心）：原服抓包 428 字节，loadBackType=2 走
# T4gameRecharge.processChargeList_Message：字符串描述 + 字符串 uiType + i32 状态，
# uiType 为 WAP 时再跟 u8 选项数 + 选项文本。
RECHARGE_TITLE = "充值中心"
RECHARGE_DESC = (
    "基础充值：1元=1.25金元宝。本服未接入在线支付通道，元宝与礼金通过活动奖励"
    "或管理员发放；如需充值请联系管理员。"
)
RECHARGE_ACTION = "WAP:00000000-0000-4000-8000-000000000000"
RECHARGE_OPTIONS = ("支付宝", "微信支付（暂未开放）", "打开卡密", "卡密充值", "查询最近订单")


def menu_payload() -> bytes:
    """Cmd 173：u8 一级数 + 每项(name, u8 next, i32 id, u8 二级数[, 二级]) + Channel_ID."""
    w = Writer()
    w.u8(len(MENUS))
    for menu in MENUS:
        w.string(str(menu["name"]))
        w.u8(int(menu["next"]) & 0xFF)
        w.i32(int(menu["id"]))
        children = menu.get("children") or []
        w.u8(len(children))
        for child in children:
            w.string(str(child["name"]))
            w.i32(int(child["id"]))
    w.string("0")
    return w.data()


def items_for(menu_id: int) -> list[dict]:
    return GOODS.get(REQ_ALIAS.get(int(menu_id), int(menu_id)), [])


def resp_menu_id(menu_id: int) -> int:
    """请求菜单号 -> 174 回包里的 PayGoodsMenuId（客户端 175 原样回传）。"""
    return REQ_ALIAS.get(int(menu_id), int(menu_id))


def find(menu_id: int, goods_id: int) -> tuple[dict, bool] | None:
    """按 (菜单, 商品) 查条目。

    同一 goods_id 会出现在多个菜单且货币不同（例如 900104 在元宝店 50 元宝、
    礼金店 50 礼金、绑定元宝店 50 绑定元宝），所以不能只按 goods_id 定价。
    菜单不匹配时回退到「任一菜单」，避免客户端回传旧 PayGoodsMenuId 时买不了。
    """
    for entry in items_for(menu_id):
        if int(entry["id"]) == int(goods_id):
            return entry, True
    for mid, items in GOODS.items():
        if mid == resp_menu_id(menu_id):
            continue
        for entry in items:
            if int(entry["id"]) == int(goods_id):
                return entry, False
    return None


def list_payload(menu_id: int, balances: dict[int, int]) -> bytes:
    """Cmd 174：SPECIAL_SHOP + PayGoodsMenuId + bagType + 页码 + 商品行。

    balances 以货币类型为键（0 银两 / 1 礼金 / 2 元宝 / 5 积分 / 29 绑定元宝），
    客户端按 discMoneyType 覆盖本地余额，填错会把一种货币显示成另一种。
    """
    items = items_for(menu_id)
    bag_type = int(items[0]["bag"]) if items else 4
    w = Writer()
    w.u8(0)                       # SPECIAL_SHOP = 0：普通列表（绑定元宝商店也走这里）
    w.i32(resp_menu_id(menu_id))  # PayGoodsMenuId：Cmd 175 会原样回传
    w.u8(bag_type & 0xFF)
    w.u8(1)                       # shopPageMax
    w.u8(len(items) & 0xFF)
    for entry in items:
        money_type = int(entry["money_type"])
        w.i32(int(entry["id"]))
        w.i16(int(entry["icon"]) & 0xFFFF)
        w.u8(int(entry["bag"]) & 0xFF)
        w.string(str(entry["name"]))
        w.u8(int(entry["level"]) & 0xFF)
        w.u8(1)                   # numDisc
        w.i8(money_type & 0xFF)
        w.i32(max(1, int(entry["price"])))
        w.string(CURRENCY_NAME.get(money_type, str(entry["currency"])))
        w.i16(_ICON.get(money_type, 0))
        w.i64(max(0, int(balances.get(money_type, 0))))
        w.u8(int(entry.get("bind", 0)) & 0xFF)
        w.i16(int(entry.get("num", 1)) & 0xFFFF)
    return w.data()


def recharge_payload() -> bytes:
    """Cmd 176 SERVICE_LIST_MESSAGE：充值中心菜单（GameWorld.java:7416-7440）。"""
    w = Writer()
    w.u8(1)                     # 成功标志
    w.u8(2)                     # loadBackType = 2：充值列表（走 T4gameRecharge）
    w.string(RECHARGE_TITLE)
    w.string(RECHARGE_DESC)
    w.string(RECHARGE_ACTION)
    w.i32(0)                    # 状态 0 = 正常，非 0 时客户端只弹描述
    w.u8(len(RECHARGE_OPTIONS))
    for opt in RECHARGE_OPTIONS:
        w.string(opt)
    return w.data()
