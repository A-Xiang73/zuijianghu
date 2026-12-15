"""个人仓库 / 装备修理 / 技能学习升级 / 真实排行榜 / 称号系统处理器。

覆盖协议：
  - 个人仓库：Cmd 78 (列表) / 79 (存入) / 80 (取出) / 81 (删除)
  - 装备修理：Cmd 158 (OUTFIT_REPAIR_MESSAGE)
  - 技能学习：Cmd 401 (SKILL_STUDY_LIST) / Cmd 402 (SKILL_STUDY_AND_UPGRADE)
  - 排行榜：Cmd 255 (RANKING_LIST)
  - 称号：Cmd 423 (ROLE_TITLE_LIST) / 424 (ROLE_TITLE_DETAIL) / 425 (ROLE_TITLE_CHANGE)
"""

from __future__ import annotations

import logging

from core.buffer import Reader, Writer
from game.world.models import (
    ATTACK_SPEED,
    COMMON_CD,
    SPEED,
    equip_bonus,
    skill_payload,
    skills_for_job,
)
from zjh.constants import JOBS
from zjh.inventory import (
    BAG_DRUG,
    BAG_MATERIAL,
    BAG_MISC,
    BAG_OUTFIT,
    BAG_QUEST,
    update_goods_payload,
    write_goods,
)

log = logging.getLogger("zjh.game.progression")

MAX_DEPOT_SLOTS = 30
VALID_BAG_TYPES = (BAG_OUTFIT, BAG_DRUG, BAG_MATERIAL, BAG_QUEST, BAG_MISC)

_TITLE_DESCRIPTIONS = {
    1001: ("初入江湖的历练称号。", "创建角色后自动获得。", "江湖阅历 +10", ("气血上限 +10",)),
    1002: ("在江湖中小有名气的侠士。", "角色等级达到 10 级获得。", "江湖阅历 +30", ("气血上限 +30", "攻击 +3")),
    1003: ("行侠仗义、名动一方的游侠。", "角色等级达到 20 级获得。", "江湖阅历 +60", ("气血上限 +60", "攻击 +6", "防御 +4")),
}


_JOB_NAMES = ("少林", "武当", "峨眉", "丐帮", "唐门", "五毒")


def _job_name(job_id: int) -> str:
    idx = int(job_id)
    if 0 <= idx < len(_JOB_NAMES):
        return _JOB_NAMES[idx]
    return "江湖侠客"


# ---------- 个人仓库（Cmd 78 / 79 / 80 / 81） ----------


def on_depot_list(handler, payload: bytes) -> None:
    """Cmd 78 NPC_FUNCTION_DEPOT_LIST_MESSAGE（GameWorld.java:5417-5424）."""
    if not handler.role_id:
        handler.send(78, bytes([MAX_DEPOT_SLOTS, 0]))
        return
    items = handler.store.depot_items(handler.role_id)
    w = Writer()
    w.u8(MAX_DEPOT_SLOTS)
    w.u8(len(items) & 0xFF)
    for slot, item in sorted(items.items()):
        w.u8(slot & 0xFF)
        write_goods(w, item)
    handler.send(78, w.data())


def on_depot_putin(handler, payload: bytes) -> None:
    """Cmd 79 NPC_FUNCTION_DEPOT_PUTIN_MESSAGE（GameWorld.java:5426-5442, 14777-14789）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        bag_type = r.u8()
        cnt = r.u8()
        bag_slots = [r.u8() for _ in range(cnt)]
    except ValueError:
        handler.send(79, Writer().u8(0).string("存入参数异常").data())
        return
    if bag_type not in VALID_BAG_TYPES or not bag_slots:
        handler.send(79, Writer().u8(0).string("未选择有效物品").data())
        return

    moved: list[tuple[int, int, int]] = []  # (depot_slot, bag_slot, num)
    for bslot in bag_slots:
        item = handler.bag_item(bag_type, bslot)
        if item is None:
            continue
        dslot = handler.store.depot_put(handler.role_id, item, max_slots=MAX_DEPOT_SLOTS)
        if dslot < 0:
            if not moved:
                handler.send(79, Writer().u8(0).string("仓库空间已满").data())
                return
            break
        handler.store.bag_delete(handler.role_id, bag_type, bslot)
        moved.append((dslot, bslot, max(1, int(item.get("num", 1)))))

    if not moved:
        handler.send(79, Writer().u8(0).string("未找到可存入的物品").data())
        return

    w = Writer()
    w.u8(1)
    w.u8(len(moved) & 0xFF)
    for dslot, bslot, num in moved:
        w.u8(dslot & 0xFF)
        w.u8(bslot & 0xFF)
        w.u8(min(255, num))
    handler.send(79, w.data())


def on_depot_getout(handler, payload: bytes) -> None:
    """Cmd 80 NPC_FUNCTION_DEPOT_GETOUT_MESSAGE（GameWorld.java:5396-5415, 14758-14768）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        cnt = r.u8()
        depot_slots = [r.u8() for _ in range(cnt)]
    except ValueError:
        handler.send(80, Writer().u8(0).string("取出参数异常").data())
        return
    if not depot_slots:
        handler.send(80, Writer().u8(0).string("未选择仓库物品").data())
        return

    moved: list[tuple[int, int, int]] = []  # (bag_slot, depot_slot, num)
    for dslot in depot_slots:
        item = handler.store.depot_items(handler.role_id).get(dslot)
        if item is None:
            continue
        btype = int(item.get("type", BAG_OUTFIT))
        bslot, _new_slot = handler.store.bag_add(handler.role_id, btype, item)
        if bslot < 0:
            if not moved:
                handler.send(80, Writer().u8(0).string("包裹空间不足").data())
                return
            break
        handler.store.depot_take(handler.role_id, dslot)
        moved.append((bslot, dslot, max(1, int(item.get("num", 1)))))

    if not moved:
        handler.send(80, Writer().u8(0).string("未找到可取出的物品").data())
        return

    w = Writer()
    w.u8(1)
    w.u8(len(moved) & 0xFF)
    for bslot, dslot, num in moved:
        w.u8(bslot & 0xFF)
        w.u8(dslot & 0xFF)
        w.u8(min(255, num))
    handler.send(80, w.data())


def on_depot_delete(handler, payload: bytes) -> None:
    """Cmd 81 NPC_FUNCTION_DEPOT_DELET_MESSAGE（GameWorld.java:5375-5394, 14746-14756）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        _confirm = r.u8()
        cnt = r.u8()
        slots = [r.u8() for _ in range(cnt)]
    except ValueError:
        handler.send(81, Writer().u8(0).string("删除参数异常").data())
        return
    deleted = 0
    for s in slots:
        if handler.store.depot_delete(handler.role_id, s):
            deleted += 1
    if deleted <= 0:
        handler.send(81, Writer().u8(0).string("未找到可丢弃的仓库物品").data())
        return
    w = Writer()
    w.u8(1)     # ok
    w.u8(0)     # 不需要二次确认
    handler.send(81, w.data())


# ---------- 装备修理（Cmd 158） ----------


def on_outfit_repair(handler, payload: bytes) -> None:
    """Cmd 158 OUTFIT_REPAIR_MESSAGE（GameWorld.java:5578-5607, 14850-14869）."""
    if not handler.role_id:
        return
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    r = Reader(payload)
    try:
        action = r.i8()       # -1=询价，0/1=确认修理
    except ValueError:
        return

    equip = handler.store.equip(handler.role_id)
    cost = max(10, len(equip) * 20) if equip else 0
    cur_money = int(role["money"])

    if action == -1:
        w = Writer()
        w.i8(-1)
        if cost <= 0:
            w.i8(-1)          # 不需要修理
        elif cur_money < cost:
            w.i8(-2)          # 金钱不足
        else:
            w.i8(0)
            w.i32(cost)
        handler.send(158, w.data())
        return

    if cost <= 0:
        handler.send(158, Writer().i8(-1).i8(-1).data())
        return
    if cur_money < cost:
        handler.send(158, Writer().i8(-1).i8(-2).data())
        return

    new_money = cur_money - cost
    handler.store.update_vitals(handler.role_id, money=new_money)
    bonus = equip_bonus(equip)
    w = Writer()
    w.i8(0)                   # 非 -1 → 确认修理分支
    w.i8(0)                   # 0 = 修理成功
    w.i64(new_money)
    # readSpriteUpdateProperty(user, 3)
    w.i32(int(role["max_hp"]) + bonus["hp"])
    w.i32(int(role["max_mp"]) + bonus["mp"])
    w.u8(SPEED)
    w.u8(ATTACK_SPEED)
    w.u8(0)                   # doubleExpFlag
    w.u8(COMMON_CD)
    w.i64(0)                  # xiuWei
    w.i64(0)                  # maxXiuWei
    w.i64(0)                  # danTian
    handler.send(158, w.data())


# ---------- 技能学习与升级（Cmd 401 / 402） ----------


def _write_npc_skill_list(w: Writer, role, levels: dict[int, int]) -> None:
    job = int(role["job"])
    grade = int(role["grade"])
    money = int(role["money"])
    job_skills = skills_for_job(job)
    w.u8(len(job_skills) & 0xFF)
    for sk in job_skills:
        sid = int(sk["id"])
        cur_lvl = int(levels.get(sid, int(sk.get("level", 1))))
        max_lvl = max(cur_lvl, int(sk.get("max_level", 10)))
        need_lvl = max(int(sk.get("limit_level", 1)), cur_lvl * 2)
        need_money = cur_lvl * 100
        err = ""
        if cur_lvl >= max_lvl:
            err = "已达到最高等级"
        elif grade < need_lvl:
            err = f"需要角色达到 {need_lvl} 级"
        elif money < need_money:
            err = f"需要银两 {need_money} 两"
        flag = 1 if err else 0

        w.i32(sid)
        w.string(str(sk.get("name", f"技能{sid}")))
        w.u8(cur_lvl & 0xFF)
        w.u8(flag)
        w.i32(need_money)
        w.i32(need_lvl)
        w.i32(max_lvl)
        w.i16(int(sk.get("icon", 1001)))
        w.u8(int(sk.get("type", 0)) & 0xFF)
        if flag == 1:
            w.string(err)


def on_skill_study_list(handler, payload: bytes) -> None:
    """Cmd 401 SKILL_STUDY_LIST（GameWorld.java:11867-11883, 14702-14707）."""
    if not handler.role_id:
        return
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    levels = handler.store.skill_levels(handler.role_id)
    w = Writer()
    w.u8(int(role["job"]) % 5)   # occupationAttr index into ELEMENT_PROPERTY_TYPE
    _write_npc_skill_list(w, role, levels)
    handler.send(401, w.data())


def on_skill_study_upgrade(handler, payload: bytes) -> None:
    """Cmd 402 SKILL_STUDY_AND_UPGRADE（GameWorld.java:11885-11894, 14709-14715）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        _npc_id = r.i32()
        skill_id = r.i32()
    except ValueError:
        handler.send(402, Writer().u8(0).string("技能参数异常").data())
        return
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    job_skills = {int(s["id"]): s for s in skills_for_job(int(role["job"]))}
    sk = job_skills.get(skill_id)
    if sk is None:
        handler.send(402, Writer().u8(0).string("非本门技能，无法学习").data())
        return

    levels = handler.store.skill_levels(handler.role_id)
    cur_lvl = int(levels.get(skill_id, int(sk.get("level", 1))))
    max_lvl = max(cur_lvl, int(sk.get("max_level", 10)))
    need_lvl = max(int(sk.get("limit_level", 1)), cur_lvl * 2)
    need_money = cur_lvl * 100
    if cur_lvl >= max_lvl:
        handler.send(402, Writer().u8(0).string("该技能已达最高等级").data())
        return
    if int(role["grade"]) < need_lvl:
        handler.send(402, Writer().u8(0).string(f"角色等级不足，需要 {need_lvl} 级").data())
        return
    if int(role["money"]) < need_money:
        handler.send(402, Writer().u8(0).string(f"银两不足，需要 {need_money} 两").data())
        return

    new_money = int(role["money"]) - need_money
    new_lvl = cur_lvl + 1
    handler.store.update_vitals(handler.role_id, money=new_money)
    levels = handler.store.set_skill_level(handler.role_id, skill_id, new_lvl)
    role = handler.store.role(handler.role_id)

    w = Writer()
    w.u8(1)
    w.string(f"成功将【{sk.get('name', skill_id)}】提升至 {new_lvl} 级")
    _write_npc_skill_list(w, role, levels)
    w.i64(new_money)
    handler.send(402, w.data())
    # 同步刷新客户端已学技能列表 Cmd 27
    handler.send(27, skill_payload(int(role["job"]), skill_levels=levels))


# ---------- 真实排行榜（Cmd 255） ----------


def on_ranking_list(handler, payload: bytes) -> None:
    """Cmd 255 RANKING_LIST（GameWorld.java:7326-7350, 15358-15366）."""
    r = Reader(payload)
    rank_id, page_size, page = 1, 10, 0
    try:
        rank_id = r.i32()
        page_size = max(1, min(20, r.u8()))
        page = r.u8()
    except ValueError:
        pass

    order_by = "money" if rank_id == 2 else "grade"
    total = handler.store.active_role_count()
    max_page = max(1, (total + page_size - 1) // page_size)
    page = min(page, max_page - 1)
    rows = handler.store.top_roles(order_by=order_by, limit=page_size, offset=page * page_size)

    w = Writer()
    w.u8(rank_id & 0xFF)              # SeniorityType
    w.u8(len(rows) & 0xFF)            # sizeOfCurrentPage
    if rows:
        w.u8(max_page & 0xFF)         # maxPageNum
        w.u8(4)                       # SeniorityListColum = 4 列
        w.u8(1)                       # hasTitle = 1
        w.string("名次")
        w.string("侠客名称")
        w.string("门派")
        w.string("银两" if order_by == "money" else "等级")
        base_rank = page * page_size
        for idx, row in enumerate(rows, 1):
            w.i32(int(row["role_id"]))
            w.string(str(base_rank + idx))
            w.string(str(row["name"]))
            w.string(_job_name(int(row["job"])))
            w.string(f"{row['money']}两" if order_by == "money" else f"{row['grade']}级")
    handler.send(255, w.data())


# ---------- 称号系统（Cmd 423 / 424 / 425） ----------


def on_title_list(handler, payload: bytes) -> None:
    """Cmd 423 ROLE_TITLE_LIST（GameWorld.java:12208-12236, 15249-15254）."""
    if not handler.role_id:
        return
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    titles = handler.store.ensure_default_titles(handler.role_id, int(role["grade"]))
    r = Reader(payload)
    page = 0
    try:
        if payload:
            page = r.u8()
    except ValueError:
        pass
    page_size = 10
    max_page = max(1, (len(titles) + page_size - 1) // page_size)
    page = min(page, max_page - 1)
    chunk = titles[page * page_size : (page + 1) * page_size]

    active_idx = -1
    for i, t in enumerate(chunk):
        if int(t["active"]):
            active_idx = i
            break

    w = Writer()
    w.i32(len(titles) * 10)           # titleScore
    w.u8(len(chunk) & 0xFF)           # titleSize
    if chunk:
        w.u8(page & 0xFF)
        w.u8(max_page & 0xFF)
        w.i8(active_idx)
        for t in chunk:
            w.i32(int(t["title_id"]))
            w.string(str(t["name"]))
            w.u8(int(t["quality"]) & 0xFF)
    handler.send(423, w.data())


def on_title_detail(handler, payload: bytes) -> None:
    """Cmd 424 ROLE_TITLE_DETAIL（GameWorld.java:12874-12886, 15264-15269）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        title_id = r.i32()
    except ValueError:
        return
    desc, how, score_str, attrs = _TITLE_DESCRIPTIONS.get(
        title_id, ("江湖历练荣誉称号。", "完成江湖历练获得。", "江湖阅历 +10", ("气血上限 +10",))
    )
    w = Writer()
    w.u8(1)                           # titleRareGrade
    w.string(desc)
    w.string(how)
    w.string(score_str)
    w.u8(len(attrs) & 0xFF)
    for a in attrs:
        w.string(a)
    handler.send(424, w.data())


def on_title_change(handler, payload: bytes) -> None:
    """Cmd 425 ROLE_TITLE_CHANGE（GameWorld.java:12238-12241, 15256-15262）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        title_id = r.i32()
    except ValueError:
        return
    role = handler.store.role(handler.role_id)
    if role is not None:
        handler.store.ensure_default_titles(handler.role_id, int(role["grade"]))
    msg = handler.store.set_active_title(handler.role_id, title_id)
    if msg is None:
        handler.send(425, Writer().string("未拥有该称号").data())
        return
    handler.send(425, Writer().string(msg).data())
    # 立即回推 Cmd 423 刷新称号界面中的「已装载/未装载」状态
    on_title_list(handler, b"\x00")
