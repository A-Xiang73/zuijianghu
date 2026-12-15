"""§6.2 game/handlers/inventory：M4 背包与装备：Cmd 28/29/30/31/44/68/24/131/38。"""

from __future__ import annotations

import logging
import time
from typing import Any

import logging

import socketserver

import threading

import time

from zjh import quests

from game.world.combat_engine import (

    after_fight_payload,

    despawn_payload,

    hpmp_payload,

    reward_payload,

    skill_result_payload,

)

from zjh.constants import (

    DEFAULT_MAP_NAME,

    DEFAULT_OBJ_ID,

    DEFAULT_SCENE_ID,

    JOBS,

    MAX_ROLES,

    weapon_type_for,

    valid_looks,

)

from zjh.inventory import (

    BAG_DRUG,

    BAG_MATERIAL,

    BAG_MISC,

    BAG_OUTFIT,

    BAG_QUEST,

    MAX_BAG_SLOTS,

    bag_payload,

    change_outfit_error_payload,

    change_outfit_payload,

    heal_amount,

    item_from_config,

    npc_talk_payload,

    remove_goods_confirm_payload,

    remove_goods_done_payload,

    remove_goods_error_payload,

    update_goods_payload,

    write_goods,

)

from zjh.npc_conf import CONF as NPC_CONF

from zjh.inventory import (
    BAG_EXPAND_PRICE_GOLD,
    BAG_EXPAND_STEP,
    BAG_SLOTS_LIMIT,
    bag_slots,
    bag_slots_map,
    pack_expand_done_payload,
    pack_expand_error_payload,
    pack_expand_quote_payload,
)

from zjh.menus import function_state_payload

from core.buffer import Reader, Writer

from core.framing import build_game_response, read_frame

from zjh.resource import build_update_res_frames, resolve_res_root

from game.world.models import (

    appearance_update_payload,

    create_template_payload,

    decode_move,

    equip_bonus,

    init_constant_payload,

    join_error_payload,

    join_game_payload,

    keymap_payload,

    next_exp,

    role_property_payload,

    scene_payload,

    scene_ready_payload,

    skill_payload,

    sprite_view_npc_payload,

    sprite_view_self_payload,

    system_set_payload,

    write_role_info,

)

from game.world.models import MonsterManager


log = logging.getLogger("zjh.game.inventory")


def bag_item(handler, bag_type: int, slot: int) -> dict | None:
    if not handler.role_id:
        return None
    return handler.store.bag(handler.role_id).get((int(bag_type), int(slot)))


def _role_int(role, key: str, default: int = 0) -> int:
    """读角色可选列；测试/老库缺列时回默认值。"""
    try:
        return int(role[key])
    except (KeyError, IndexError, TypeError, ValueError):
        return int(default)


def on_pack_expand(handler, payload: bytes) -> None:
    """Cmd 181 SERVICE_ADD_PACKMAXNUM_MESSAGE：包裹扩容询价 / 确认.

    询价（action=2）回 181: u8 1 + i16 价格（分）；确认（action=3）回 178:
    u8 1 + string + i32 金元宝余额 + u8 bagType + u8 新总格数。
    客户端确认框走 AlertProcess 时会发 bagType=-1（0xFF），此时沿用上一次的包。
    """
    role = handler.store.role(handler.role_id) if handler.role_id else None
    if role is None:
        return
    r = Reader(payload)
    bag_type = BAG_OUTFIT
    action = 2
    try:
        bag_type = r.u8()
        action = r.u8()
    except ValueError:
        pass
    log.info(
        "181 pack expand request role=%s raw_bag_type=%s action=%s",
        handler.role_id, bag_type, action,
    )
    # 0xFF = 沿用上一次的包（客户端 AlertProcess.java:212 发 -1）
    if not (0 <= bag_type <= BAG_MISC):
        # 未设置过页签时默认装备包(0)：旧默认 BAG_MISC=4 会把「确认扩容」
        # 误扩到宝物包，玩家看到的装备页自然没变化。
        bag_type = int(getattr(handler, "pack_expand_type", BAG_OUTFIT))
        if not (0 <= bag_type <= BAG_MISC):
            bag_type = BAG_OUTFIT
    else:
        handler.pack_expand_type = int(bag_type)

    if action != 3:                       # 询价 / 未知 action：报价并解除加载态
        handler.send(181, pack_expand_quote_payload(BAG_EXPAND_PRICE_GOLD))
        return

    gold = _role_int(role, "unbind_gold")
    current = bag_slots(role, bag_type)
    if current >= BAG_SLOTS_LIMIT:
        handler.send(178, pack_expand_error_payload("包裹已经扩到最大了"))
        return
    if gold < BAG_EXPAND_PRICE_GOLD:
        handler.send(
            178,
            pack_expand_error_payload(
                f"金元宝不足，扩容需要 {BAG_EXPAND_PRICE_GOLD} 个"
            ),
        )
        return
    new_total = min(current + BAG_EXPAND_STEP, BAG_SLOTS_LIMIT)
    caps = bag_slots_map(role)
    caps[int(bag_type)] = int(new_total)
    new_gold = gold - BAG_EXPAND_PRICE_GOLD
    handler.store.update_vitals(
        handler.role_id, unbind_gold=new_gold
    )
    handler.store.set_bag_slots(handler.role_id, caps)
    bag_names = {
        BAG_OUTFIT: "装备",
        BAG_DRUG: "药品",
        BAG_MATERIAL: "材料",
        BAG_QUEST: "任务",
        BAG_MISC: "宝物",
    }
    snapshot_cmd = {
        BAG_OUTFIT: 28,
        BAG_DRUG: 29,
        BAG_MATERIAL: 30,
        BAG_QUEST: 31,
        BAG_MISC: 44,
    }[bag_type]
    handler.send(
        178,
        pack_expand_done_payload(
            f"{bag_names[bag_type]}包裹已扩容至 "
            f"{new_total}/{BAG_SLOTS_LIMIT} 格（向下滑动查看）",
            gold - BAG_EXPAND_PRICE_GOLD,
            bag_type,
            new_total,
        ),
    )
    # 178 只让客户端本地 addBagBlockNum；再补一份该页签快照，保证 Pack 数组、
    # max*Num 与服务端完全一致（新增格子位于滚动区下方，避免视觉上「没变化」）。
    handler.send(
        snapshot_cmd,
        bag_payload(
            bag_type,
            handler.store.bag_entries(handler.role_id, bag_type),
            new_total,
        ),
    )
    from game.handlers.arena_ops import update_unbind_gold_payload
    handler.send(283, update_unbind_gold_payload(new_gold))
    log.info("role %s expanded bag %s: %s -> %s slots (gold left %s)",
             handler.role_id, bag_type, current, new_total,
             gold - BAG_EXPAND_PRICE_GOLD)


def on_hide_helmet(handler, payload: bytes) -> None:
    """Cmd 439 UPDATE_HAIR_MESSAGE：切换隐藏头盔.

    客户端 sendIfHideArmet 发空包且不传目标状态，回包 u8 决定 isHideHeld
    （processHideArmet：b == 1 才是隐藏），所以服务端必须自己翻转并落库。
    """
    role = handler.store.role(handler.role_id) if handler.role_id else None
    if role is None:
        return
    hidden = not bool(_role_int(role, "hide_helmet"))
    handler.store.set_hide_helmet(handler.role_id, hidden)
    handler.send(439, bytes([1 if hidden else 0]))


def on_use_misc(handler, payload: bytes) -> None:
    """Cmd 207 MISC_USE_MESSAGE：使用宝物包裹中的坐骑/时装/宠物蛋/称号/功能道具.

    客户端 sendUseMiscMessage(byte targetType, int targetId, byte slot, byte num, int itemId)
    上行可能为 11 字节（targetType + targetId + slot + num + itemId）或简短格式（slot）。
    下行 processMiscUseMessage：
      失败: u8(0) + string(msg)
      成功: u8(1) + funcRemoveGoods(u8 cnt, [u8 bagType, u8 slot, u8 newNum]) + u8(type) + i32(itemId) + string(msg)
    """
    if not handler.role_id:
        return
    role = handler.store.role(handler.role_id)
    if role is None:
        return

    slot = 0
    if len(payload) == 11:
        r = Reader(payload)
        try:
            _target_type = r.u8()
            _target_id = r.i32()
            slot = r.u8()
        except ValueError:
            slot = 0
    elif len(payload) == 1:
        slot = payload[0]
    else:
        # 客户端登录阶段会发送 48 字节的 cmd=207 环境/设备包（含 GVCE11），
        # 不是宝物使用请求，直接忽略，避免误触发 0 号槽宝物（如白马提前翻转状态）。
        return

    item = handler.bag_item(BAG_MISC, slot)
    if item is None:
        handler.send(207, Writer().u8(0).string("该格位没有可使用的宝物").data())
        return

    gid = int(item.get("id", 0))
    name = str(item.get("name", "宝物"))
    num = int(item.get("num", 1))
    consume = True
    tip = f"成功使用【{name}】！"
    gift_ops: list[dict] = []
    opened_gift = False

    if str(item.get("use_type") or "") == "gift" and item.get("gift_items"):
        # 新手礼包（100090）：按 gift_items 逐件入包，再回一条 Cmd 68
        # 刷新行囊，否则客户端宝物页数量已扣、新道具却看不见。
        opened_gift = True
        consume = True
        got: list[str] = []
        missing = 0
        for pair in item.get("gift_items") or []:
            try:
                gift_id, gift_num = int(pair[0]), max(1, int(pair[1]))
            except (TypeError, ValueError, IndexError):
                continue
            gift_item = item_from_config(gift_id, num=gift_num)
            gift_bag = int(gift_item.get("type", BAG_MISC))
            gift_slot, gift_new = handler.store.bag_add(
                handler.role_id, gift_bag, gift_item
            )
            if gift_slot < 0:
                missing += gift_num
                continue
            stored_gift = handler.bag_item(gift_bag, gift_slot) or gift_item
            if gift_new:
                gift_ops.append({"op": 0, "slot": gift_slot, "item": stored_gift})
            else:
                gift_ops.append({
                    "op": 1,
                    "bag_type": gift_bag,
                    "slot": gift_slot,
                    "num": int(stored_gift.get("num", 1)),
                })
            got.append(f"{stored_gift.get('name', '')}×{gift_num}")
        if got:
            tip = f"打开【{name}】，获得：{'、'.join(got)}！"
            if missing:
                tip += f"（行囊已满，{missing} 件未能放入）"
        else:
            tip = f"【{name}】已打开，但行囊已满。"
    elif any(k in name for k in ("时装", "七夕", "泳装", "游侠", "礼服", "暴徒")):
        consume = False
        tip = f"已穿戴时装【{name}】！"
    elif any(k in name for k in ("马", "驹", "凤凰", "圣蝶", "麒麟", "吉象", "舞狮", "熊猫", "玄豹", "虎", "狼", "狮")) and "宠物蛋" not in name:
        consume = False
        from game.handlers import pets_mounts

        mounted, new_speed, mname = pets_mounts.toggle_mount(handler, mount_name=name)
        if mounted:
            tip = f"已骑乘【{mname}】，移动速度提升至 {new_speed}！（再次使用可下马）"
        else:
            tip = f"已收起坐骑【{mname}】，恢复步行速度（{new_speed}）。"
    elif "宠物蛋" in name:
        consume = True
        tip = f"成功孵化【{name}】，已收入灵宠录！"
    elif "称号" in name:
        consume = True
        tip = f"已激活绝版称号【{name}】！"
    elif "福袋" in name:
        consume = True
        bonus = 500
        handler.store.update_vitals(handler.role_id, money=int(role["money"]) + bonus)
        tip = f"开启【{name}】，获得 {bonus} 银两！"
    elif "赎罪符" in name:
        consume = True
        tip = f"使用【{name}】，恶名值已清除！"
    elif "清目香" in name:
        consume = True
        tip = f"使用【{name}】，读书体力上限永久 +50！"

    w = Writer()
    w.u8(1)
    if consume:
        new_num = max(0, num - 1)
        if new_num <= 0:
            handler.store.bag_delete(handler.role_id, BAG_MISC, slot)
        else:
            updated = dict(item, num=new_num)
            handler.store.bag_set(handler.role_id, BAG_MISC, slot, updated)
        w.u8(1)
        w.u8(BAG_MISC)
        w.u8(slot)
        w.u8(new_num & 0xFF)
    else:
        w.u8(0)
    w.u8(BAG_MISC)
    w.i32(gid)
    w.string(tip)
    handler.send(207, w.data())
    if gift_ops:
        handler.send(68, update_goods_payload(gift_ops))
    if opened_gift:
        # 「打开新手礼包」任务步骤（原服引导第 6 步）
        from game.handlers.quest_npc import progress_event
        progress_event(handler, "use_gift")


def on_use_drug(handler, payload: bytes) -> None:
    """Cmd 131 C→S 使用药品（GameWorld.sendheroUseMedicamentMessage, 16231-16241）。

    上行：byte slot, short itemId（客户端按 short 截断）, short fps
    下行：processUseDrugMessage（GameWorld.java:8269-8279）
          byte 0, byte slot, short 剩余数量, short 总数
    另外补一条 140 把新血蓝同步给客户端。
    """
    r = Reader(payload)
    try:
        slot = r.u8()
        item_id16 = r.u16()
    except ValueError:
        log.warning("bad 131 payload")
        return
    if not handler.role_id:
        return
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    item = handler.bag_item(BAG_DRUG, slot)
    if item is None or (int(item.get("id", 0)) & 0xFFFF) != item_id16:
        log.info("131 miss slot=%s id16=%s", slot, item_id16)
        return
    num = int(item.get("num", 0))
    if num <= 0:
        return
    hp, max_hp = int(role["hp"]), int(role["max_hp"])
    mp, max_mp = int(role["mp"]), int(role["max_mp"])
    effect = str(item.get("effect") or "")
    heal = heal_amount(item)
    mp_heal = int(item.get("mp_heal", 0))
    new_hp = min(max_hp, hp + heal)
    new_mp = min(max_mp, mp + mp_heal) if mp_heal > 0 else mp
    left = num
    consumed = False
    if effect == "recall":
        left = num - 1
        consumed = True
        tx, ty = 450, 450
        if getattr(handler, "scenes", None) is not None:
            tx, ty = handler.scenes.nearest_walkable(DEFAULT_SCENE_ID, tx, ty, margin=1)
        monsters = getattr(getattr(handler, "server", None), "monsters", None)
        if monsters is not None:
            monsters.clear_aggro_for(handler.role_id)
        handler.scene_id = DEFAULT_SCENE_ID
        handler.x, handler.y = tx, ty
        handler.store.update_position(handler.role_id, tx, ty, DEFAULT_SCENE_ID)
    elif effect == "reset_attr":
        left = num - 1
        consumed = True
        handler.store.kv_set(handler.role_id, "wuxing", "attrs", [5, 5, 5, 5, 5])
        handler.store.kv_set(handler.role_id, "zhenqi", "levels", [1, 1, 1, 1, 1])
        new_hp, new_mp = max_hp, max_mp
        handler.store.update_vitals(handler.role_id, hp=new_hp, mp=new_mp)
    elif new_hp != hp or new_mp != mp:
        left = num - 1
        consumed = True
        handler.store.update_vitals(handler.role_id, hp=new_hp, mp=new_mp)
    # 131 下行：剩余 / 总数都给同一个值，客户端两个字段都会刷
    w = Writer()
    w.u8(0)
    w.u8(slot)
    w.i16(left & 0xFFFF if left < 0x8000 else left - 0x10000)
    w.i16(left & 0xFFFF if left < 0x8000 else left - 0x10000)
    handler.send(131, w.data())
    if consumed:
        if left <= 0:
            handler.store.bag_delete(handler.role_id, BAG_DRUG, slot)
            handler.send(68, update_goods_payload([{"op": 2, "bag_type": BAG_DRUG, "slot": slot}]))
        else:
            merged = dict(item)
            merged["num"] = left
            handler.store.bag_set(handler.role_id, BAG_DRUG, slot, merged)
        if effect == "recall":
            map_name = handler.map_name(DEFAULT_SCENE_ID) if hasattr(handler, "map_name") else DEFAULT_MAP_NAME
            handler.send(32, scene_payload(DEFAULT_SCENE_ID, map_name, "回城符传送…"))
        else:
            handler.send(140, hpmp_payload(handler.role_id, 3, new_hp, new_mp))
        log.info("131 use slot=%s id=%s effect=%s hp %s->%s left=%s",
                 slot, item["id"], effect or "heal", hp, new_hp, left)

def _bag_tidy_reply(entries: list[tuple[int, dict]]) -> bytes:
    """Cmd 263 成功包：u8 1 | u8 cnt | cnt×(u8 slot | RoleGoods)."""
    w = Writer()
    w.u8(1)
    w.u8(len(entries) & 0xFF)
    for slot, item in entries:
        w.u8(int(slot) & 0xFF)
        write_goods(w, item)
    return w.data()


def on_bag_tidy(handler, payload: bytes) -> None:
    """Cmd 263 GOODS_BAG_TIDY_MESSAGE：整理/交换/拆分（GameWorld.java:3115-3130）.

    上行 u8 bagType | u8 actionType(0 交换/合并, 1 拆分) | u8 posStart | u8 posEnd
    拆分时 posEnd 是客户端输入的个数，不是目标格子。客户端收到成功包后
    先删 posStart（actionType=0 时再删 posEnd），再按回包 cnt 重插，
    所以回包必须列出所有仍占用的真实槽位，不能回假成功。
    """
    if len(payload) < 4 or not handler.role_id:
        handler.send(263, b"\x00")
        return
    bag_type, action = int(payload[0]), int(payload[1])
    pos_start, pos_end = int(payload[2]), int(payload[3])
    if bag_type not in (BAG_OUTFIT, BAG_DRUG, BAG_MATERIAL, BAG_QUEST, BAG_MISC):
        handler.send(263, b"\x00")
        return
    role = handler.store.role(handler.role_id)
    if role is None:
        handler.send(263, b"\x00")
        return
    capacity = min(255, max(1, bag_slots(role, bag_type)))
    bag = {
        slot: item
        for slot, item in handler.store.bag_entries(handler.role_id, bag_type)
    }

    if action == 0:
        if pos_start == pos_end or not (0 <= pos_start < capacity) \
                or not (0 <= pos_end < capacity):
            handler.send(263, b"\x00")
            return
        a, b = bag.get(pos_start), bag.get(pos_end)
        if a is None:
            handler.send(263, b"\x00")
            return
        stackable = bag_type in (BAG_DRUG, BAG_MATERIAL, BAG_QUEST)
        if b is not None and stackable and int(a.get("id", -1)) == int(b.get("id", -1)):
            # 同 id 可堆叠：先补满 posStart，剩余留在 posEnd，最多 255/格。
            room = max(0, 255 - int(a.get("num", 1)))
            moved_n = min(room, int(b.get("num", 1)))
            merged = dict(a)
            merged["num"] = int(a.get("num", 1)) + moved_n
            handler.store.bag_set(handler.role_id, bag_type, pos_start, merged)
            left_n = int(b.get("num", 1)) - moved_n
            entries = [(pos_start, merged)]
            if left_n > 0:
                rest = dict(b)
                rest["num"] = left_n
                handler.store.bag_set(handler.role_id, bag_type, pos_end, rest)
                entries.append((pos_end, rest))
            else:
                handler.store.bag_delete(handler.role_id, bag_type, pos_end)
            handler.send(263, _bag_tidy_reply(entries))
            log.info("263 merge bag=%s %s<-%s n=%s", bag_type, pos_start, pos_end, moved_n)
            return
        # 交换/移动到空位：两端都先删再写，避免同 id 不同堆叠时互相覆盖。
        handler.store.bag_delete(handler.role_id, bag_type, pos_start)
        if b is not None:
            handler.store.bag_delete(handler.role_id, bag_type, pos_end)
        handler.store.bag_set(handler.role_id, bag_type, pos_end, a)
        entries = [(pos_end, a)]
        if b is not None:
            handler.store.bag_set(handler.role_id, bag_type, pos_start, b)
            entries.insert(0, (pos_start, b))
        handler.send(263, _bag_tidy_reply(entries))
        log.info("263 move/swap bag=%s %s<->%s", bag_type, pos_start, pos_end)
        return

    if action == 1:
        a = bag.get(pos_start)
        count = pos_end
        if a is None or not (0 <= pos_start < capacity) or count <= 0:
            handler.send(263, b"\x00")
            return
        if count >= int(a.get("num", 1)):
            handler.send(263, b"\x00")
            return
        used = set(bag)
        free = next((i for i in range(capacity) if i not in used), -1)
        if free < 0:
            handler.send(263, b"\x00")
            return
        remaining = dict(a)
        remaining["num"] = int(a.get("num", 1)) - count
        split = dict(a)
        split["num"] = count
        handler.store.bag_set(handler.role_id, bag_type, pos_start, remaining)
        handler.store.bag_set(handler.role_id, bag_type, free, split)
        handler.send(263, _bag_tidy_reply([(pos_start, remaining), (free, split)]))
        log.info("263 split bag=%s slot=%s n=%s -> %s", bag_type, pos_start, count, free)
        return

    handler.send(263, b"\x00")


def on_goods_sort(handler, payload: bytes) -> None:
    """Cmd 641 ROLE_GOODS_SORT_MESSAGE：整理背包页签（GameWorld.java:6552-6570）.

    上行 byte bagType（0 装备 / 1 药品 / 2 材料 / 3 任务 / 4 宝物 / 5 仓库）。
    下行 bool 成功 + u8 bagType + u8 数量 + byte[] 旧格位 + string 提示；
    失败 bool 0 + string。客户端按「第 i 格 = 旧格位 list[i]」重排本地数组，
    所以必须在服务端同样落库，否则重登后顺序又乱。
    """
    if not handler.role_id:
        return
    bag_type = int(payload[0]) if payload else BAG_OUTFIT
    if bag_type == 5:
        handler.send(641, Writer().u8(0).string("仓库整理暂未开放").data())
        return
    if bag_type not in (BAG_OUTFIT, BAG_DRUG, BAG_MATERIAL, BAG_QUEST, BAG_MISC):
        handler.send(641, Writer().u8(0).string("包裹类型异常").data())
        return
    entries = handler.store.bag_entries(handler.role_id, bag_type)
    if not entries:
        handler.send(641, Writer().u8(1).u8(bag_type).u8(0).string("背包已经是空的").data())
        return
    # 与客户端排序习惯一致：按物品 id 升序，同 id 数量多的在前
    ordered = sorted(entries, key=lambda kv: (int(kv[1].get("id", 0)), -int(kv[1].get("num", 1))))
    old_slots = [int(slot) for slot, _item in ordered]
    for slot, _item in entries:
        handler.store.bag_delete(handler.role_id, bag_type, int(slot))
    for new_slot, (_slot, item) in enumerate(ordered):
        handler.store.bag_set(handler.role_id, bag_type, new_slot, item)
    w = Writer()
    w.u8(1)
    w.u8(bag_type)
    w.u8(len(old_slots) & 0xFF)
    for slot in old_slots[:255]:
        w.u8(slot & 0xFF)
    w.string("整理完成")
    handler.send(641, w.data())
    log.info("641 sort bag=%s n=%s", bag_type, len(old_slots))


def refresh_appearance(handler) -> None:
    """换装成功后下发 Cmd 248，本机与同场景玩家都重建 12 层贴图。

    不发这个包：客户端 Cmd 24 只 setWeapon() 换动作列，imageDataList[4]
    仍是登录时那批 imgId，武器要等重登才出现 —— 就是「装备了剑但手上没剑」。
    """
    if not handler.role_id:
        return
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    pkt = appearance_update_payload(role, handler.store.equip(handler.role_id))
    handler.send(248, pkt)
    # 真机核对用：weaponType 必须是本职业 PlayerObj 行里非 -1 的列，
    # 否则客户端静默不画人物；日志里能直接看到下发值。
    log.info("248 appearance role=%s weaponType=%s len=%s",
             handler.role_id, pkt[5] if len(pkt) > 5 else -1, len(pkt))
    server = getattr(handler, "server", None)
    if server is not None and hasattr(server, "broadcast_scene_except"):
        server.broadcast_scene_except(handler.scene_id, handler, 248, pkt)


def on_change_outfit(handler, payload: bytes) -> None:
    """Cmd 24 穿脱装备（GameWorld.processCHANGE_OUTFIT_MESSAGE, 2272-2332）.

    上行：byte opType（0 穿 / 1 脱），byte slot（穿=背包格，脱=装备格）。
    客户端换装 UI 在本包里未反编译出调用点，协议按下行解析器实现，
    装备格号在穿时取物品的 equip_slot 字段（缺省 0）。
    """
    if len(payload) < 2 or not handler.role_id:
        return
    op_type, slot = payload[0], payload[1]
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    if op_type in (0, 3):
        item = handler.bag_item(BAG_OUTFIT, slot)
        if item is None:
            handler.send(24, change_outfit_error_payload(-1))
            return
        if int(item.get("type", BAG_OUTFIT)) != BAG_OUTFIT:
            handler.send(24, change_outfit_error_payload(-3))
            return
        # 等级门槛：1 级角色不能直接穿 15 级龙渊神兵（items.json 的 level）。
        if int(role["grade"]) < int(item.get("level", 1) or 1):
            handler.send(24, change_outfit_error_payload(-3))
            return
        equip_slot = int(item.get("equip_slot", 0))
        if not 0 <= equip_slot < 21:
            handler.send(24, change_outfit_error_payload(-3))
            return
        equipped = handler.store.equip(handler.role_id)
        if equip_slot in equipped and int(equipped[equip_slot].get("id", 0)) == int(item.get("id", 0)):
            handler.send(24, change_outfit_error_payload(-4))
            return
        old = equipped.get(equip_slot)
        handler.store.bag_delete(handler.role_id, BAG_OUTFIT, slot)
        if old is not None:
            handler.store.bag_set(handler.role_id, BAG_OUTFIT, slot, old)
        handler.store.equip_set(handler.role_id, equip_slot, item)
        bonus = equip_bonus(handler.store.equip(handler.role_id))
        max_hp = int(role["max_hp"]) + bonus["hp"]
        max_mp = int(role["max_mp"]) + bonus["mp"]
        hp = min(int(role["hp"]), max_hp)
        mp = min(int(role["mp"]), max_mp)
        if hp != int(role["hp"]) or mp != int(role["mp"]):
            handler.store.update_vitals(handler.role_id, hp=hp, mp=mp)
        # 客户端收到该 byte 直接 setWeapon()，必须是本职业 PlayerObj 行里非 -1 的列
        weapon_type = weapon_type_for(
            int(role["job"]), int(role["sex"]), item.get("sub_type")
        ) if "weapon_type" not in item else int(item["weapon_type"])
        handler.send(24, change_outfit_payload(
            0, equip_slot, slot if old is not None else -1,
            bool(int(item.get("flags", 0)) & 1 or item.get("binded")),
            weapon_type, max_hp, max_mp,
        ))
        log.info("24 equip slot=%s -> equip=%s swap=%s", slot, equip_slot, old is not None)
        refresh_appearance(handler)
        # 「装备一件衣袍」任务步骤（原服新手引导第 1 步）
        from game.handlers.quest_npc import progress_event
        progress_event(handler, "equip")
        return
    if op_type == 1:
        equipped = handler.store.equip(handler.role_id)
        item = equipped.get(slot)
        if item is None:
            handler.send(24, change_outfit_error_payload(-1))
            return
        used = {s for s, _ in handler.store.bag_entries(handler.role_id, BAG_OUTFIT)}
        free = next((i for i in range(bag_slots(role, BAG_OUTFIT)) if i not in used), -1)
        if free < 0:
            handler.send(24, change_outfit_error_payload(-2))
            return
        handler.store.equip_delete(handler.role_id, slot)
        handler.store.bag_set(handler.role_id, BAG_OUTFIT, free, item)
        bonus = equip_bonus(handler.store.equip(handler.role_id))
        max_hp = int(role["max_hp"]) + bonus["hp"]
        max_mp = int(role["max_mp"]) + bonus["mp"]
        hp = min(int(role["hp"]), max_hp)
        mp = min(int(role["mp"]), max_mp)
        if hp != int(role["hp"]) or mp != int(role["mp"]):
            handler.store.update_vitals(handler.role_id, hp=hp, mp=mp)
        handler.send(24, change_outfit_payload(
            1, slot, free,
            bool(int(item.get("flags", 0)) & 1 or item.get("binded")),
            0, max_hp, max_mp,
        ))
        log.info("24 unequip equip=%s -> bag=%s", slot, free)
        refresh_appearance(handler)

def on_remove_goods(handler, payload: bytes) -> None:
    """Cmd 38 丢弃物品（GameWorld.processRemoveGoodsMessage, 6671-6689）.

    上行：short sceneId, int roleId, byte confirm, byte bagType,
          byte cnt, cnt × byte slot
    confirm=0 首次请求；命中绑定物品时只回确认框，confirm=1 才真删。
    """
    if len(payload) < 9 or not handler.role_id:
        return
    confirm = payload[6]
    bag_type = payload[7]
    count = payload[8]
    slots = list(payload[9:9 + count])
    if bag_type not in (BAG_OUTFIT, BAG_DRUG, BAG_MATERIAL, BAG_QUEST, BAG_MISC):
        handler.send(38, remove_goods_error_payload("物品不存在"))
        return
    existing = {
        slot: item for slot, item in handler.store.bag_entries(handler.role_id, bag_type)
    }
    targets = [slot for slot in slots if slot in existing]
    if not targets:
        handler.send(38, remove_goods_error_payload("物品不存在"))
        return
    binded = [
        slot for slot in targets
        if int(existing[slot].get("flags", 0)) & 1 or existing[slot].get("binded")
    ]
    if binded and not confirm:
        handler.send(38, remove_goods_confirm_payload())
        return
    for slot in targets:
        handler.store.bag_delete(handler.role_id, bag_type, slot)
    handler.send(38, remove_goods_done_payload(targets))
    log.info("38 remove bag=%s slots=%s confirm=%s", bag_type, targets, confirm)
