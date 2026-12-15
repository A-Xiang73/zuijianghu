"""背包报文：RoleGoods 序列化与 28/29/30/31/44/68 下行.

布局依据：
  AbstractRoleGoods.readDefault (AbstractRoleGoods.java:29-41)
  RoleOutfit.readMore          (RoleOutfit.java:96-111)
  RoleDrug/RoleMaterial/RoleQuestGood.readMore
  GameWorld.processRoleOutFitBagMessage  (GameWorld.java:6853-6859)  先 Goods 后 slot
  GameWorld.processRoleDrugbagMessage    (GameWorld.java:6707-6716)  先 slot 后 Goods
  GameWorld.processRoleMaterialbagMessage(831-8348)
  GameWorld.processRoleQuestbagMessage   (GameWorld.java:7013-7022)
  CampaignBoxClient.snapshot             (CampaignBoxClient.java:119-203)
  GameWorld.processRemoveGoodsFromPack   (GameWorld.java:6613-6669)
"""

from __future__ import annotations

import json

from .constants import ATTACK_SPEED, COMMON_CD, SPEED
from .protocol import Writer
from .static_conf import load as _load_static

BAG_OUTFIT = 0
BAG_DRUG = 1
BAG_MATERIAL = 2
BAG_QUEST = 3
BAG_MISC = 4

# 每包默认容量；实际容量按角色 bag_slots_json 覆盖（扩容后写回）。
DEFAULT_BAG_SLOTS = 20
MAX_BAG_SLOTS = DEFAULT_BAG_SLOTS
# 单个包的容量上限：178 的「新总格数」是 u8，留出余量避免溢出。
BAG_SLOTS_LIMIT = 60

# 包裹扩容：39 金元宝换 5 格（截图「包裹扩容 39● 5●」）。价格按「分」下发。
BAG_EXPAND_PRICE_GOLD = 39
BAG_EXPAND_STEP = 5


def bag_slots_map(role) -> dict[int, int]:
    """解析角色的每包容量；坏数据/缺列一律回默认 20。"""
    raw = None
    try:
        raw = role["bag_slots_json"]
    except (KeyError, IndexError, TypeError):
        raw = None
    caps: dict[int, int] = {}
    if raw:
        try:
            parsed = json.loads(raw)
        except (TypeError, ValueError):
            parsed = None
        if isinstance(parsed, dict):
            for key, value in parsed.items():
                try:
                    caps[int(key)] = int(value)
                except (TypeError, ValueError):
                    continue
    return caps


def bag_slots(role, bag_type: int) -> int:
    """角色某个包当前的总格数（20 起，扩容 +5）。"""
    caps = bag_slots_map(role) if role is not None else {}
    value = caps.get(int(bag_type), DEFAULT_BAG_SLOTS)
    return max(1, min(int(value), BAG_SLOTS_LIMIT))

# 服务端会下发的物品图标（掉落 / 任务奖励 / 初始药品共用）。启动期由
# asset_check 校验它们都落在 pgg 索引内。
_ITEMS = _load_static("items.json")

DEFAULT_ICONS = tuple(sorted({int(it["icon"]) for it in _ITEMS.values()}))


def make_item(
    goods_type: int,
    goods_id: int,
    name: str,
    icon: int,
    num: int = 1,
    level: int = 1,
    can_use: int = 1,
    flags: int = 0,
    sub_type: int = 0,
    **extra,
) -> dict:
    item = {
        "type": int(goods_type),
        "id": int(goods_id),
        "name": name,
        "icon": int(icon),
        "level": int(level),
        "can_use": int(can_use),
        "flags": int(flags),
        "num": int(num),
        "sub_type": int(sub_type),
    }
    item.update(extra)
    return item


def item_from_config(item_id: int, num: int | None = None) -> dict:
    """Build a RoleGoods dict from server/config/items.json.

    Missing id is a config bug: fail loudly instead of inventing fields.
    """
    key = str(int(item_id))
    if key not in _ITEMS:
        raise KeyError("items.json missing item " + key)
    item = dict(_ITEMS[key])
    if num is not None:
        item["num"] = int(num)
    return item


def heal_amount(item: dict) -> int:
    """HP restored when the drug is used.

    Rows written before items.json existed carry no heal field, so fall back
    to the config entry for that id before the legacy 30.
    """
    if "heal" in item:
        return int(item["heal"])
    conf = _ITEMS.get(str(int(item.get("id", 0))))
    return int(conf.get("heal", 30)) if conf else 30


def item_image(item: dict) -> int:
    """装备贴图 id：items.json 是权威，配置没有 image 才回退行内快照。

    早期入库的物品快照（inventory.extra_json / roles.equips_json）行内可能存着
    一个坏 image —— 例如 104.img 只有 24 clip，站立帧引用的 21/22/23 是 1×1
    占位，客户端直接跳过不画，表现就是「装备了剑但人物手上没有剑」。
    只改 items.json 不够：行内 image 一旦存在就会盖住配置，所以这里必须先读
    配置。配置没有 image 时才用行内值（活动/特殊物品才有这种情况）。
    """
    try:
        item_id = int(item.get("id", 0))
    except (TypeError, ValueError):
        item_id = 0
    conf = _ITEMS.get(str(item_id))
    if conf:
        try:
            conf_img = int(conf.get("image", -1))
        except (TypeError, ValueError):
            conf_img = -1
        if conf_img >= 0:
            return conf_img
    try:
        return int(item.get("image", -1))
    except (TypeError, ValueError):
        return -1


def write_goods(w: Writer, item: dict) -> None:
    """写一个 RoleGoods（含 type 字节）。"""
    gtype = int(item.get("type", 0))
    w.u8(gtype)
    w.i32(int(item["id"]))
    w.string(str(item.get("name", "")))
    w.i16(int(item.get("icon", 0)))
    w.u8(int(item.get("level", 1)))
    w.u8(int(item.get("can_use", 1)))
    w.u8(int(item.get("flags", 0)))
    w.u8(int(item.get("num", 1)) & 0xFF)
    w.u8(int(item.get("sub_type", 0)) & 0xFF)
    if gtype == BAG_OUTFIT:
        w.u8(int(item.get("max_hole", 0)))
        w.u8(int(item.get("holes", 0)))
        w.u8(int(item.get("up_grade", 0)))
        stars = item.get("stars") or []
        w.u8(len(stars))
        for star in stars:
            w.u8(int(star))
        w.i32(int(item.get("gear_score", 0)))
        w.u8(int(item.get("breakage", 0)))
        w.i16(item_image(item))
    elif gtype == BAG_QUEST:
        w.i32(int(item.get("quest_id", -1)))
    elif gtype == BAG_MISC:
        # RoleMisc.readMore：skillOn(bool) + [short] + posList(bool, byte cnt, bytes)
        w.u8(0)
        w.u8(0)


def bag_payload(
    bag_type: int,
    entries: list[tuple[int, dict]],
    max_slots: int = DEFAULT_BAG_SLOTS,
) -> bytes:
    """28/29/30/31/44 的背包快照。entries = [(slot, item)].

    首字节是总格数，客户端 getMaxBagBlockNumBy 直接拿它当包容量；扩容后必须
    下发角色当前容量，否则本地格子数回落到 20，扩容等于没做。
    """
    max_slots = max(1, min(int(max_slots), BAG_SLOTS_LIMIT))
    w = Writer()
    w.u8(max_slots)
    entries = [(int(slot), item) for slot, item in entries if 0 <= int(slot) < max_slots]
    w.u8(len(entries))
    for slot, item in entries:
        if int(bag_type) == BAG_OUTFIT:
            write_goods(w, item)
            w.u8(slot)
        else:
            w.u8(slot)
            write_goods(w, item)
    return w.data()


def empty_bag_payload(
    bag_type: int = BAG_OUTFIT,
    max_slots: int = DEFAULT_BAG_SLOTS,
) -> bytes:
    return bytes([max(1, min(int(max_slots), BAG_SLOTS_LIMIT)), 0])


# ---------- 181 / 178 包裹扩容 ----------

def pack_expand_quote_payload(price_gold: int = BAG_EXPAND_PRICE_GOLD) -> bytes:
    """Cmd 181 询价回包（GameWorld.processServiceAddPackMaxNumMessage）.

    u8 1 + i16 价格（分，金元宝*100）；首字节非 1 时客户端提示「你没有足够的钱！」。
    """
    w = Writer()
    w.u8(1)
    w.i16(max(0, int(price_gold)) * 100)
    return w.data()


def pack_expand_quote_denied_payload() -> bytes:
    return bytes([0])


def pack_expand_done_payload(
    message: str,
    gold: int,
    bag_type: int,
    total_slots: int,
) -> bytes:
    """Cmd 178（GameWorld.processServiveListCommitMessage, 15153-15165）.

    u8 1 + string 提示 + i32 金元宝余额 + u8 bagType + u8 新总格数。
    客户端用「新总格数 - 当前格数」做本地扩容，所以这里必须是扩容后的总数。
    """
    w = Writer()
    w.u8(1)
    w.string(message)
    w.i32(int(gold))
    w.u8(int(bag_type) & 0xFF)
    w.u8(max(0, min(int(total_slots), 255)))
    return w.data()


def pack_expand_error_payload(reason: str) -> bytes:
    """Cmd 178 失败：u8 0 + string 原因."""
    w = Writer()
    w.u8(0)
    w.string(reason)
    return w.data()


def update_goods_payload(ops: list[dict]) -> bytes:
    """68 ROLE_UPDATE_GOODSITEM_MESSAGE（GameWorld.java:6613-6669）.

    op0 新增:     byte slot + RoleGoods
    op1 改数量:   byte bagType + byte slot + byte num
    op2 删除:     byte bagType + byte slot
    op3 静默新增: byte slot + RoleGoods
    """
    w = Writer()
    w.u8(len(ops))
    for op in ops:
        kind = int(op["op"])
        w.u8(kind)
        if kind in (0, 3):
            w.u8(int(op["slot"]))
            write_goods(w, op["item"])
        elif kind == 1:
            w.u8(int(op["bag_type"]))
            w.u8(int(op["slot"]))
            w.u8(int(op["num"]) & 0xFF)
        elif kind == 2:
            w.u8(int(op["bag_type"]))
            w.u8(int(op["slot"]))
        else:
            raise ValueError(f"unknown goods update op {kind}")
    return w.data()


# ---------- 24 穿脱装备 ----------

def change_outfit_payload(
    op_type: int,
    equip_slot: int,
    bag_slot: int,
    binded: bool,
    weapon_type: int,
    max_hp: int,
    max_mp: int,
    *,
    speed: int = SPEED,
    attack_speed: int = ATTACK_SPEED,
    double_exp: int = 0,
    common_cd: int = COMMON_CD,
    xiuwei: int = 0,
    max_xiuwei: int = 0,
    dantian: int = 0,
) -> bytes:
    """24 成功包（GameWorld.processCHANGE_OUTFIT_MESSAGE, 2272-2332）.

    byte 1
    byte opType         0/3 穿，1 脱
    byte equipSlot
    byte bagSlot        -1(0xFF) 表示没有旧装备要放回背包
    bool binded
    [equipSlot==4] byte weaponType
    readSpriteUpdateProperty(user, 3)：
      i32 maxHp, i32 maxMp, u8 speed, u8 attackSpeed, u8 doubleExp,
      u8 commonCd, i64 xiuWei, i64 maxXiuWei, i64 danTian
    """
    w = Writer()
    w.u8(1)
    w.u8(int(op_type) & 0xFF)
    w.u8(int(equip_slot) & 0xFF)
    w.u8(int(bag_slot) & 0xFF)
    # 客户端只在"穿/换"(0/3) 分支读 binded；卸装(1) 分支不读。
    # 多发一个字节会让随后的 readSpriteUpdateProperty 整段错位（HP/MP 显示乱值）。
    if int(op_type) in (0, 3):
        w.u8(1 if binded else 0)
        if int(equip_slot) == 4:
            w.u8(int(weapon_type) & 0xFF)
    w.i32(int(max_hp))
    w.i32(int(max_mp))
    w.u8(int(speed) & 0xFF)
    w.u8(int(attack_speed) & 0xFF)
    w.u8(int(double_exp) & 0xFF)
    w.u8(int(common_cd) & 0xFF)
    w.i64(int(xiuwei))
    w.i64(int(max_xiuwei))
    w.i64(int(dantian))
    return w.data()


def change_outfit_error_payload(code: int) -> bytes:
    """24 失败包：只有 status 字节，-1 没有装备 / -2 背包满 / -3 不可装备 / -4 已装备."""
    return bytes([int(code) & 0xFF])


# ---------- 38 丢弃物品 ----------

def remove_goods_confirm_payload() -> bytes:
    """38 首次请求命中绑定物品：status=1 + bool true，客户端弹确认框."""
    return bytes([1, 1])


def remove_goods_done_payload(slots: list[int]) -> bytes:
    """38 删除成功：status=1 + bool false + count + slots."""
    w = Writer()
    w.u8(1)
    w.u8(0)
    w.u8(len(slots) & 0xFF)
    for slot in slots:
        w.u8(int(slot) & 0xFF)
    return w.data()


def remove_goods_error_payload(message: str) -> bytes:
    """38 失败：status=0 + string（客户端 alertManager.addMsg）."""
    w = Writer()
    w.u8(0)
    w.string(message)
    return w.data()


# ---------- 73 NPC 闲聊 ----------

def npc_talk_payload(pairs: list[tuple[str, str]]) -> bytes:
    """73（GameWorld.processNpcFunctionTalkMessage, 5609-5625）.

    byte 0 + byte pairCnt + pairCnt × (string 标题, string 正文)
    """
    w = Writer()
    w.u8(0)
    w.u8(len(pairs) & 0xFF)
    for label, text in pairs:
        w.string(label)
        w.string(text)
    return w.data()


def item_payload(item: dict) -> bytes:
    w = Writer()
    write_goods(w, item)
    return w.data()
