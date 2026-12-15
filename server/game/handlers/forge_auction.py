"""装备打造 / 强化 / 打孔镶嵌 / 材料提纯合成 / 拍卖行处理器。

覆盖协议：
  - 装备强化升级：Cmd 152 (详情) / Cmd 154 (执行强化) / Cmd 580 (融合预览) / Cmd 581 (融合执行)
  - 装备打孔镶嵌：Cmd 605 (ROLE_OUTFIT_MOSAIC_VIEW) / Cmd 606 (ROLE_OUTFIT_MOSAIC)
  - 材料提纯合成：Cmd 155 (旧合成详情) / Cmd 156 (旧合成执行) / Cmd 607 (提纯视图) / Cmd 608 (提纯确认)
  - 拍卖行/寄售行：Cmd 229 (列表) / 230 (竞价) / 231 (我的竞标) / 232 (一口价购买) / 233 (上架) / 234 (撤销)
"""

from __future__ import annotations

import logging
import time

from core.buffer import Reader, Writer
from game.world.models import ATTACK_SPEED, COMMON_CD, SPEED, equip_bonus
from zjh.inventory import (
    BAG_MATERIAL,
    BAG_OUTFIT,
    item_from_config,
    update_goods_payload,
    write_goods,
)

log = logging.getLogger("zjh.game.forge_auction")

MAX_UPGRADE_LEVEL = 12
MAX_MOSAIC_HOLES = 3


def _get_outfit_target(handler, flag: int, pos: int) -> dict | None:
    """flag=1 身上装备槽，flag=0 装备背包格。"""
    if flag == 1:
        return handler.store.equip(handler.role_id).get(int(pos))
    return handler.bag_item(BAG_OUTFIT, int(pos))


def _save_outfit_target(handler, flag: int, pos: int, item: dict) -> None:
    if flag == 1:
        eq = handler.store.equip(handler.role_id)
        eq[int(pos)] = item
        handler.store.update_assets(handler.role_id, equips=eq)
    else:
        handler.store.bag_set(handler.role_id, BAG_OUTFIT, int(pos), item)


# ---------- 装备强化升级（Cmd 152 / 154） ----------


def on_outfit_upgrade_detail(handler, payload: bytes) -> None:
    """Cmd 152 OUTFIT_UPGRADEDETAIL_MESSAGE（GameWorld.java:6297-6337）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        flag = r.u8()
        pos = r.u8()
    except ValueError:
        handler.send(152, Writer().u8(0).string("强化参数异常").data())
        return
    item = _get_outfit_target(handler, flag, pos)
    if item is None:
        handler.send(152, Writer().u8(0).string("未找到该装备").data())
        return
    lvl = int(item.get("upgrade", 0))
    if lvl >= MAX_UPGRADE_LEVEL:
        handler.send(152, Writer().u8(0).string("该装备已强化至最高等级").data())
        return
    cost = (lvl + 1) * 100
    rate = max(50, 100 - lvl * 4)
    w = Writer()
    w.u8(1)
    w.string(f"强化至 +{lvl + 1}，攻击与防御全面提升")
    w.i16(rate)                       # 成功率 %
    w.i16(0)                          # 额外加成
    w.i32(cost)                       # 所需银两
    w.i32(cost)                       # 折后银两
    w.u8(0)                           # 额外材料行数 = 0（可直接用银两强化）
    handler.send(152, w.data())


def on_outfit_upgrade(handler, payload: bytes) -> None:
    """Cmd 154 OUTFIT_UPGRADE_MESSAGE（GameWorld.java:6339-6400）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        flag = r.u8()
        pos = r.u8()
    except ValueError:
        handler.send(154, Writer().i8(-8).data())
        return
    role = handler.store.role(handler.role_id)
    item = _get_outfit_target(handler, flag, pos)
    if role is None or item is None:
        handler.send(154, Writer().i8(-8).data())
        return
    lvl = int(item.get("upgrade", 0))
    if lvl >= MAX_UPGRADE_LEVEL:
        handler.send(154, Writer().i8(-8).data())
        return
    cost = (lvl + 1) * 100
    cur_money = int(role["money"])
    if cur_money < cost:
        handler.send(154, Writer().i8(-8).data())
        return

    new_money = cur_money - cost
    new_lvl = lvl + 1
    updated = dict(item)
    updated["upgrade"] = new_lvl
    if int(updated.get("attack", 0)) > 0:
        updated["attack"] = int(updated["attack"]) + 3
    if int(updated.get("defense", 0)) > 0:
        updated["defense"] = int(updated["defense"]) + 2
    if int(updated.get("hp_bonus", 0)) > 0:
        updated["hp_bonus"] = int(updated["hp_bonus"]) + 15
    _save_outfit_target(handler, flag, pos, updated)
    handler.store.update_vitals(handler.role_id, money=new_money)

    w = Writer()
    w.i8(0)                           # 0 = 强化成功
    w.u8(0)                           # 消耗材料格子数 = 0
    w.i64(new_money)
    w.u8(new_lvl & 0xFF)
    if flag == 1:
        eq = handler.store.equip(handler.role_id)
        bonus = equip_bonus(eq)
        w.u8(1)                       # hasSpriteUpdateProperty = true
        w.i32(int(role["max_hp"]) + bonus["hp"])
        w.i32(int(role["max_mp"]) + bonus["mp"])
        w.u8(SPEED)
        w.u8(ATTACK_SPEED)
        w.u8(0)
        w.u8(COMMON_CD)
        w.i64(0)
        w.i64(0)
        w.i64(0)
    else:
        w.u8(0)
    w.string(f"强化成功！【{updated.get('name', '装备')}】提升至 +{new_lvl}")
    w.string("")                      # outfitStrengthen
    w.u8(0)                           # isSkip = 0
    handler.send(154, w.data())


# ---------- 装备融合 / 熔炼（Cmd 579 / 580 / 581） ----------

FUSION_COST_MONEY = 200


def _fusion_delete_target(handler, flag: int, pos: int) -> None:
    """按 579 记下的来源（身上 1 / 背包 0）删除祭品装备。"""
    if flag == 1:
        handler.store.equip_delete(handler.role_id, int(pos))
    else:
        handler.store.bag_delete(handler.role_id, BAG_OUTFIT, int(pos))


def on_outfit_fusion_chooselist(handler, payload: bytes) -> None:
    """Cmd 579 ROLE_OUTFIT_FUSION_CHOOSELIST（GameWorld.java:12822-12838）.

    上行 byte 物品类型（1=身上装备 / 0=装备背包）+ byte 格位；
    下行 u8 1 + string 说明 + u8 数量 + byte[] 祭品格位；失败 u8 0 + string。
    未注册时客户端收不到回包，熔炼界面永远停在加载圈（server.log 的 579 unhandled）。
    """
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        flag = r.u8()
        pos = r.u8()
    except ValueError:
        handler.send(579, Writer().u8(0).string("熔炼参数异常").data())
        return
    flag = 1 if int(flag) == 1 else 0
    main_item = _get_outfit_target(handler, flag, pos)
    if main_item is None:
        handler.send(579, Writer().u8(0).string("该格位没有可熔炼的装备").data())
        return

    # 580/581 只带格位，来源（身上/背包）要靠这次请求记住
    handler.fusion_flag = flag
    handler.fusion_main_pos = int(pos)

    slot_key = int(main_item.get("equip_slot", -1))
    slots: list[int] = []
    if flag == 1:
        for s, it in sorted(handler.store.equip(handler.role_id).items()):
            if int(s) == int(pos):
                continue
            if slot_key >= 0 and int(it.get("equip_slot", slot_key)) != slot_key:
                continue
            slots.append(int(s))
    else:
        for s, it in handler.store.bag_entries(handler.role_id, BAG_OUTFIT):
            if int(s) == int(pos):
                continue
            if slot_key >= 0 and int(it.get("equip_slot", slot_key)) != slot_key:
                continue
            slots.append(int(s))

    name = main_item.get("name", "装备")
    if not slots:
        handler.send(
            579,
            Writer()
            .u8(0)
            .string(f"【{name}】没有同部位的祭品装备，请先准备多余的同类装备")
            .data(),
        )
        return

    w = Writer()
    w.u8(1)
    w.string(
        f"选择一件同部位装备作为【{name}】的祭品。"
        "熔炼后祭品消失，主装备继承其部分攻击与防御。"
    )
    w.u8(len(slots) & 0xFF)
    for s in slots[:255]:
        w.u8(s & 0xFF)
    handler.send(579, w.data())


def on_outfit_fusion_preview(handler, payload: bytes) -> None:
    """Cmd 580 ROLE_OUTFIT_FUSION_PREVIEW（GameWorld.java:12840-12872）.

    上行 byte 主位 + byte 材料位 + byte 1（客户端固定多发的类型位）。
    旧实现只读 2 字节，第 3 字节残留会让后续 581 的请求被误读。
    回包末尾的 smeltOperationId 会被客户端存下并在 581 原样带回。
    """
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        main_pos = r.u8()
        sac_pos = r.u8()
        if r.remaining() >= 1:
            r.u8()                    # 客户端固定发 1，服务端不需要
    except ValueError:
        handler.send(580, Writer().u8(0).string("融合参数异常").data())
        return
    flag = int(getattr(handler, "fusion_flag", 0))
    main_item = _get_outfit_target(handler, flag, main_pos)
    sac_item = _get_outfit_target(handler, flag, sac_pos)
    if main_item is None or sac_item is None or main_pos == sac_pos:
        handler.send(580, Writer().u8(0).string("请选择两件不同的装备进行融合").data())
        return
    op_id = int(time.time() * 1000)
    handler.fusion_op_id = op_id
    handler.fusion_main_pos = int(main_pos)
    w = Writer()
    w.u8(1)
    w.u8(1)
    w.string(f"将【{sac_item.get('name', '副装备')}】属性熔入【{main_item.get('name', '主装备')}】")
    w.u8(0)                           # xiangqianType
    w.i32(FUSION_COST_MONEY)          # outfitMoney
    w.u8(int(main_item.get("color", 1)) & 0xFF)
    w.u8(0)                           # readOutFitDetail(0) 的物品数 = 0
    w.i64(op_id)                      # smeltOperationId
    handler.send(580, w.data())


def on_outfit_fusion(handler, payload: bytes) -> None:
    """Cmd 581 ROLE_OUTFIT_FUSION（GameWorld.java:12803-12820）.

    上行 byte 主位 + byte 材料位 + bool + long smeltOperationId；
    SmeltingClient.reply 只在回包尾部恰好剩 8 字节且 operationId 一致时
    才清加载态，所以成功/失败都必须把 id 原样带回。
    """
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        main_pos = r.u8()
        sac_pos = r.u8()
    except ValueError:
        handler.send(581, Writer().u8(0).string("融合参数异常").data())
        return
    client_op = 0
    has_ack = False
    if r.remaining() >= 1:
        try:
            r.u8()                    # bool：客户端是否二次确认，业务上无需区分
            if r.remaining() >= 8:
                client_op = r.i64()
                has_ack = True
        except ValueError:
            client_op = 0
            has_ack = False
    stored_op = int(getattr(handler, "fusion_op_id", 0) or 0)
    if has_ack and not client_op:
        has_ack = False
    ack_id = stored_op or client_op

    def _reply(state: int, message: str) -> None:
        w = Writer()
        w.u8(state & 0xFF)
        w.string(message)
        if has_ack or stored_op:
            w.i64(int(ack_id) & 0x7FFFFFFFFFFFFFFF)
        handler.send(581, w.data())

    flag = int(getattr(handler, "fusion_flag", 0))
    role = handler.store.role(handler.role_id)
    main_item = _get_outfit_target(handler, flag, main_pos)
    sac_item = _get_outfit_target(handler, flag, sac_pos)
    if role is None or main_item is None or sac_item is None or main_pos == sac_pos:
        _reply(0, "融合装备不存在")
        return
    if has_ack and stored_op and client_op != stored_op:
        _reply(0, "熔炼校验失败，请重新选择祭品")
        return
    if int(role["money"]) < FUSION_COST_MONEY:
        _reply(0, f"银两不足，需要 {FUSION_COST_MONEY} 两")
        return

    merged = dict(main_item)
    merged["attack"] = int(merged.get("attack", 0)) + max(1, int(sac_item.get("attack", 0)) // 2)
    merged["defense"] = int(merged.get("defense", 0)) + max(1, int(sac_item.get("defense", 0)) // 2)
    _save_outfit_target(handler, flag, main_pos, merged)
    _fusion_delete_target(handler, flag, sac_pos)
    handler.store.update_vitals(handler.role_id, money=int(role["money"]) - FUSION_COST_MONEY)
    if flag == 0:
        handler.send(
            68,
            update_goods_payload([{"op": 2, "bag_type": BAG_OUTFIT, "slot": sac_pos}]),
        )
    handler.fusion_op_id = 0
    log.info(
        "581 fusion role=%s flag=%s main=%s sac=%s cost=%s",
        handler.role_id, flag, main_pos, sac_pos, FUSION_COST_MONEY,
    )
    _reply(1, f"装备熔炼成功！【{merged.get('name', '装备')}】属性已提升")


# ---------- 装备打孔与宝石镶嵌（Cmd 605 / 606） ----------


def _ensure_holes(item: dict) -> list[dict]:
    holes = item.get("holes")
    if isinstance(holes, list) and len(holes) == MAX_MOSAIC_HOLES:
        return [dict(h) for h in holes]
    return [{"state": 0, "material_id": 0, "name": f"孔位{i + 1}", "icon": 2001, "score": 0} for i in range(MAX_MOSAIC_HOLES)]


def on_outfit_mosaic_view(handler, payload: bytes) -> None:
    """Cmd 605 ROLE_OUTFIT_MOSAIC_VIEW（OutfitMosaic.java:364-404）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        outfit_grid = r.u8()
    except ValueError:
        handler.send(605, Writer().u8(0).string("装备格位异常").data())
        return
    item = handler.bag_item(BAG_OUTFIT, outfit_grid)
    if item is None:
        handler.send(605, Writer().u8(0).string("请先选择装备背包中的装备").data())
        return
    holes = _ensure_holes(item)
    mat_slots = [s for s, _it in handler.store.bag_entries(handler.role_id, BAG_MATERIAL)]

    w = Writer()
    w.u8(1)                           # ok = true
    w.u8(len(holes))
    for h in holes:
        state = int(h.get("state", 0))
        w.string(str(h.get("name", "宝石孔")))
        w.u8(state & 0xFF)
        if state == 2:
            atk_b = int(h.get("atk", 5))
            def_b = int(h.get("def", 5))
            w.i32(int(h.get("material_id", 200001)))
            w.i16(int(h.get("icon", 2001)))
            w.i32(int(h.get("score", 20)))
            w.u8(1)
            w.string(f"攻击 +{atk_b} 防御 +{def_b}")
            op_desc = "可取下宝石"
        elif state == 1:
            op_desc = "可镶嵌材料/宝石"
        else:
            op_desc = "打孔需花费 100 两"
        w.string(op_desc)
    w.u8(len(mat_slots) & 0xFF)
    for ms in mat_slots:
        w.u8(ms & 0xFF)
    handler.send(605, w.data())


def on_outfit_mosaic(handler, payload: bytes) -> None:
    """Cmd 606 ROLE_OUTFIT_MOSAIC（OutfitMosaic.java:347-397）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        outfit_grid = r.u8()
        hole_idx = r.u8()
        action = r.u8()               # 0=打孔, 1=镶嵌, 2=取下
        mat_grid = r.u8()
        _confirmed = r.u8()
    except ValueError:
        handler.send(606, Writer().i8(0).string("操作参数异常").data())
        return
    role = handler.store.role(handler.role_id)
    item = handler.bag_item(BAG_OUTFIT, outfit_grid)
    if role is None or item is None or hole_idx >= MAX_MOSAIC_HOLES:
        handler.send(606, Writer().i8(0).string("装备或孔位不存在").data())
        return
    holes = _ensure_holes(item)
    hole = holes[hole_idx]
    updated = dict(item)

    if action == 0:
        if hole["state"] != 0:
            handler.send(606, Writer().i8(0).string("该孔位已打孔").data())
            return
        if int(role["money"]) < 100:
            handler.send(606, Writer().i8(0).string("银两不足，打孔需要 100 两").data())
            return
        hole["state"] = 1
        handler.store.update_vitals(handler.role_id, money=int(role["money"]) - 100)
        msg = "装备打孔成功！"
    elif action == 1:
        if hole["state"] != 1:
            handler.send(606, Writer().i8(0).string("请先对该孔位打孔或取下原有宝石").data())
            return
        mat = handler.bag_item(BAG_MATERIAL, mat_grid)
        if mat is None:
            handler.send(606, Writer().i8(0).string("未找到镶嵌材料").data())
            return
        cur_num = int(mat.get("num", 1))
        if cur_num <= 1:
            handler.store.bag_delete(handler.role_id, BAG_MATERIAL, mat_grid)
        else:
            rem = dict(mat)
            rem["num"] = cur_num - 1
            handler.store.bag_set(handler.role_id, BAG_MATERIAL, mat_grid, rem)
        gem_atk = int(mat.get("gem_atk", 5))
        gem_def = int(mat.get("gem_def", 5))
        hole["state"] = 2
        hole["material_id"] = int(mat["id"])
        hole["name"] = str(mat.get("name", "宝石"))
        hole["icon"] = int(mat.get("icon", 2001))
        hole["atk"] = gem_atk
        hole["def"] = gem_def
        hole["score"] = max(25, (gem_atk + gem_def) * 2)
        updated["attack"] = int(updated.get("attack", 0)) + gem_atk
        updated["defense"] = int(updated.get("defense", 0)) + gem_def
        msg = f"成功镶嵌【{hole['name']}】！"
    else:
        if hole["state"] != 2:
            handler.send(606, Writer().i8(0).string("该孔位没有镶嵌宝石").data())
            return
        gem_atk = int(hole.get("atk", 5))
        gem_def = int(hole.get("def", 5))
        hole["state"] = 1
        hole["material_id"] = 0
        hole["name"] = f"孔位{hole_idx + 1}"
        hole.pop("atk", None)
        hole.pop("def", None)
        updated["attack"] = max(0, int(updated.get("attack", 0)) - gem_atk)
        updated["defense"] = max(0, int(updated.get("defense", 0)) - gem_def)
        msg = "宝石已取下"

    holes[hole_idx] = hole
    updated["holes"] = holes
    handler.store.bag_set(handler.role_id, BAG_OUTFIT, outfit_grid, updated)
    handler.send(606, Writer().i8(1).string(msg).data())


# ---------- 材料提纯与合成（Cmd 155 / 156 / 607 / 608） ----------


def on_material_upgrade_detail(handler, payload: bytes) -> None:
    """Cmd 155 MATERIAL_UPGRADE_REQUEST_MESSAGE（GameWorld.java:3681-3703）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        mat_pos = r.u8()
    except ValueError:
        handler.send(155, Writer().u8(0).string("材料格位异常").data())
        return
    mat = handler.bag_item(BAG_MATERIAL, mat_pos)
    if mat is None or int(mat.get("num", 1)) < 2:
        handler.send(155, Writer().u8(0).string("至少需要 2 个同类材料才能合成").data())
        return
    max_make = int(mat["num"]) // 2
    w = Writer()
    w.u8(1)
    w.i32(50)                         # 合成费用
    w.u8(2)                           # 每 2 个合成 1 个
    w.i16(max_make)
    w.string(f"精炼{mat.get('name', '材料')}")
    handler.send(155, w.data())


def on_material_upgrade(handler, payload: bytes) -> None:
    """Cmd 156 MATERIAL_UPGRADE_ACCEPT_MESSAGE（GameWorld.java:3705-3726）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        mat_pos = r.u8()
        make_num = max(1, r.i16())
    except ValueError:
        handler.send(156, Writer().u8(0).string("合成参数异常").data())
        return
    role = handler.store.role(handler.role_id)
    mat = handler.bag_item(BAG_MATERIAL, mat_pos)
    if role is None or mat is None or int(mat.get("num", 1)) < make_num * 2:
        handler.send(156, Writer().u8(0).string("材料数量不足").data())
        return
    cost = 50 * make_num
    if int(role["money"]) < cost:
        handler.send(156, Writer().u8(0).string("银两不足").data())
        return
    rem_num = int(mat["num"]) - make_num * 2
    if rem_num <= 0:
        handler.store.bag_delete(handler.role_id, BAG_MATERIAL, mat_pos)
    else:
        rem = dict(mat)
        rem["num"] = rem_num
        handler.store.bag_set(handler.role_id, BAG_MATERIAL, mat_pos, rem)
    new_money = int(role["money"]) - cost
    handler.store.update_vitals(handler.role_id, money=new_money)

    out_item = dict(mat)
    out_item["name"] = f"精炼{mat.get('name', '材料')}"
    out_item["num"] = make_num
    handler.store.bag_add(handler.role_id, BAG_MATERIAL, out_item)

    w = Writer()
    w.u8(1)
    w.u8(1)
    w.u8(mat_pos & 0xFF)
    w.u8(max(0, rem_num) & 0xFF)
    w.i64(new_money)
    w.u8(0)                           # addGoodsToPack count = 0
    w.u8(min(255, make_num))
    handler.send(156, w.data())


def on_material_purify_view(handler, payload: bytes) -> None:
    """Cmd 607 MATERIAL_PURIFY_VIEW（MaterialPurify.java:71-135）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    grid_id = -1
    try:
        if payload:
            grid_id = r.i8()
    except ValueError:
        pass
    mat_slots = [s for s, _it in handler.store.bag_entries(handler.role_id, BAG_MATERIAL)]
    w = Writer()
    w.u8(1)                           # ok
    w.string("材料提纯合成")
    w.u8(1)
    w.string("每 2 个基础材料可提纯 1 个高阶材料")
    if grid_id == -1 or handler.bag_item(BAG_MATERIAL, grid_id) is None:
        w.i8(-1)
        w.string("请选择需要提纯的材料")
        w.u8(len(mat_slots) & 0xFF)
        for s in mat_slots:
            w.u8(s & 0xFF)
    else:
        mat = handler.bag_item(BAG_MATERIAL, grid_id)
        out_item = dict(mat)
        out_item["name"] = f"高阶{mat.get('name', '材料')}"
        out_item["num"] = 1
        max_make = max(0, int(mat.get("num", 1)) // 2 - 1)
        w.i8(grid_id)
        write_goods(w, out_item)
        w.u8(min(99, max_make))
        w.u8(1)
        w.string(str(mat.get("name", "材料")))
        w.i32(int(mat.get("num", 1)))
        w.i32(2)
    handler.send(607, w.data())


def on_material_purify_confirm(handler, payload: bytes) -> None:
    """Cmd 608 MATERIAL_PURIFY_COMFIRM（MaterialPurify.java:51-68, 429-437）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        grid_id = r.u8()
        num = max(1, r.u8())
    except ValueError:
        handler.send(608, Writer().i8(0).string("提纯参数异常").data())
        return
    mat = handler.bag_item(BAG_MATERIAL, grid_id)
    if mat is None or int(mat.get("num", 1)) < num * 2:
        handler.send(608, Writer().i8(0).string("原材料不足").data())
        return
    rem_num = int(mat["num"]) - num * 2
    if rem_num <= 0:
        handler.store.bag_delete(handler.role_id, BAG_MATERIAL, grid_id)
    else:
        rem = dict(mat)
        rem["num"] = rem_num
        handler.store.bag_set(handler.role_id, BAG_MATERIAL, grid_id, rem)
    out_item = dict(mat)
    out_item["name"] = f"高阶{mat.get('name', '材料')}"
    out_item["num"] = num
    handler.store.bag_add(handler.role_id, BAG_MATERIAL, out_item)
    handler.send(608, Writer().i8(1).string(f"提纯成功！获得 {out_item['name']} x{num}").data())


# ---------- 拍卖行 / 寄售行（Cmd 229~234） ----------


def _write_auction_list(w: Writer, rows: list[dict], max_page: int) -> None:
    now = int(time.time())
    w.u8(max(1, max_page) & 0xFF)
    w.u8(len(rows) & 0xFF)
    for row in rows:
        item = row["item"] or item_from_config(int(row["goods_id"]), num=int(row["num"]))
        w.u8(0)
        write_goods(w, item)
        w.i32(int(row["auction_id"]))
        w.string(str(row["seller_name"]))
        w.string(str(row["buyer_name"] or "无"))
        w.i32(int(row["bid_price"]))
        w.i32(int(row["buyout_price"]))
        w.i32(max(0, int(row["expires_at"]) - now))


def on_auction_list(handler, payload: bytes) -> None:
    """Cmd 229 AUCTION_LIST_MESSAGE（GameWorld.java:2013-2039）."""
    page = 0
    if payload:
        page = payload[0]
    page_size = 10
    total = handler.store.auction_count()
    max_page = max(1, (total + page_size - 1) // page_size)
    page = min(page, max_page - 1)
    rows = handler.store.list_auctions(limit=page_size, offset=page * page_size)
    w = Writer()
    _write_auction_list(w, rows, max_page)
    handler.send(229, w.data())


def on_auction_bid_list(handler, payload: bytes) -> None:
    """Cmd 231 AUCTION_BID_LIST_MESSAGE（GameWorld.java:1922-1948）."""
    if not handler.role_id:
        handler.send(231, b"\x01\x00")
        return
    rows = handler.store.list_auctions(seller_id=handler.role_id, limit=20, offset=0)
    w = Writer()
    _write_auction_list(w, rows, 1)
    handler.send(231, w.data())


def on_auction_bid(handler, payload: bytes) -> None:
    """Cmd 230 AUCTION_BID_MESSAGE（GameWorld.java:1950-1973）."""
    handler.send(230, Writer().i8(-4).string("").data())


def on_auction_sale(handler, payload: bytes) -> None:
    """Cmd 233 AUCTION_SALE_MESSAGE（GameWorld.java:2103-2114）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        bag_type = r.u8()
        bag_slot = r.u8()
        num = max(1, r.u8())
        bid_price = max(1, r.i32())
        buyout_price = max(bid_price, r.i32())
    except ValueError:
        handler.send(233, Writer().u8(101).string("上架参数异常").data())
        return
    role = handler.store.role(handler.role_id)
    item = handler.bag_item(bag_type, bag_slot)
    if role is None or item is None or int(item.get("num", 1)) < num:
        handler.send(233, Writer().u8(101).string("上架物品不存在或数量不足").data())
        return
    cur_num = int(item.get("num", 1))
    listed = dict(item)
    listed["num"] = num
    if cur_num <= num:
        handler.store.bag_delete(handler.role_id, bag_type, bag_slot)
        handler.send(68, update_goods_payload([{"op": 2, "bag_type": bag_type, "slot": bag_slot}]))
    else:
        rem = dict(item)
        rem["num"] = cur_num - num
        handler.store.bag_set(handler.role_id, bag_type, bag_slot, rem)
        handler.send(68, update_goods_payload([{"op": 1, "bag_type": bag_type, "slot": bag_slot, "num": rem["num"]}]))
    handler.store.create_auction(
        handler.role_id, str(role["name"]), bag_type, listed, bid_price, buyout_price
    )
    handler.send(233, Writer().u8(1).data())


def on_auction_buy(handler, payload: bytes) -> None:
    """Cmd 232 AUCTION_BUY_MESSAGE（GameWorld.java:1975-1993, 13771-13776）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        auction_id = r.i32()
    except ValueError:
        handler.send(232, Writer().u8(0).string("拍卖编号异常").data())
        return
    buyer = handler.store.role(handler.role_id)
    auc = handler.store.get_auction(auction_id)
    if buyer is None or auc is None:
        handler.send(232, Writer().u8(0).string("该商品已被购买或撤销").data())
        return
    if int(auc["seller_id"]) == int(handler.role_id):
        handler.send(232, Writer().u8(0).string("不能购买自己寄售的商品").data())
        return
    price = int(auc["buyout_price"])
    if int(buyer["money"]) < price:
        handler.send(232, Writer().u8(0).string("银两不足").data())
        return

    item = auc["item"] or item_from_config(int(auc["goods_id"]), num=int(auc["num"]))
    btype = int(auc["bag_type"])
    slot, new_slot = handler.store.bag_add(handler.role_id, btype, item)
    if slot < 0:
        handler.send(232, Writer().u8(0).string("包裹已满，无法购买").data())
        return

    if not handler.store.close_auction(auction_id, status=1, buyer_id=handler.role_id, buyer_name=str(buyer["name"])):
        handler.send(232, Writer().u8(0).string("该商品已被他人抢先购买").data())
        return

    new_money = int(buyer["money"]) - price
    handler.store.update_vitals(handler.role_id, money=new_money)
    # 卖家通过系统邮件收取货款
    handler.store.send_mail(
        int(auc["seller_id"]),
        0,
        "拍卖行",
        f"寄售成交：{item.get('name', '商品')}",
        f"您寄售的【{item.get('name', '商品')}】已被 {buyer['name']} 以 {price} 两一口价购得。",
        attach_money=price,
    )
    stored = handler.bag_item(btype, slot) or item
    if new_slot:
        handler.send(68, update_goods_payload([{"op": 0, "slot": slot, "item": stored}]))
    else:
        handler.send(68, update_goods_payload([{"op": 1, "bag_type": btype, "slot": slot, "num": int(stored.get("num", 1))}]))

    w = Writer()
    w.u8(1)
    w.u8(0)                           # 直接入包分支
    w.u8(0)
    w.i64(new_money)
    w.i32(int(buyer["unbind_gold"]))
    handler.send(232, w.data())


def on_auction_unsale(handler, payload: bytes) -> None:
    """Cmd 234 AUCTION_UNSALE_MESSAGE（GameWorld.java:2159-2170）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        auction_id = r.i32()
    except ValueError:
        return
    auc = handler.store.get_auction(auction_id)
    if auc is None or int(auc["seller_id"]) != int(handler.role_id):
        handler.send(234, Writer().u8(0).string("商品").data())
        return
    item = auc["item"] or item_from_config(int(auc["goods_id"]), num=int(auc["num"]))
    name = str(item.get("name", "商品"))
    btype = int(auc["bag_type"])
    slot, new_slot = handler.store.bag_add(handler.role_id, btype, item)
    if slot < 0:
        handler.send(234, Writer().u8(0).string(name).data())
        return
    handler.store.close_auction(auction_id, status=2)
    stored = handler.bag_item(btype, slot) or item
    if new_slot:
        handler.send(68, update_goods_payload([{"op": 0, "slot": slot, "item": stored}]))
    else:
        handler.send(68, update_goods_payload([{"op": 1, "bag_type": btype, "slot": slot, "num": int(stored.get("num", 1))}]))
    handler.send(234, Writer().u8(1).string(name).data())


def on_auction_check_goods(handler, payload: bytes) -> None:
    """Cmd 244 AUCTION_CHECK_GOODS_MESSAGE（GameWorld.processAuctionGoodsCheckMessage）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    bag_type, slot = 0, 0
    try:
        if len(payload) >= 2:
            bag_type = r.u8()
            slot = r.u8()
    except ValueError:
        pass
    item = handler.bag_item(bag_type, slot)
    if item is None:
        handler.send(244, Writer().u8(0).data())
        return
    base_price = max(50, int(item.get("price", 100)))
    deposit = max(10, base_price // 20)
    handler.send(244, Writer().u8(1).i32(deposit).i32(base_price).i32(base_price * 2).data())
