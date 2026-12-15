"""武学境界与特色养成系统处理器。

覆盖协议：
  - 神器：Cmd 713 (属性精炼) / 714 (神器技能)
  - 五行洗炼：Cmd 693 (DECORATE_OUTFIT_WUXING_REFRESH)
  - 时装刺绣：Cmd 723 (查看) / 724 (镶嵌) / 725 (充能)
  - 武功秘笈：Cmd 654 (详情) / 655 (查看) / 656 (保存激活)
  - 真气修炼：Cmd 702 (修炼视图) / 703 (真气技能) / 707 (真气总览)
  - 天命/精气神（FateSystem）：Cmd 636 (炼气/猎取) / 637 (切换) / 638 (吞噬升级) / 639 (升级视图)
  - 命格与命宫（MingGe）：Cmd 738 (抽取视图) / 739 (抽取) / 740 (命宫视图) / 741 (强化命宫) / 742 (镶嵌命格)
  - 血染龙图/聚魂：Cmd 680 (龙图视图) / 681 (聚魂升级)
  - 灵铸剑心（琴剑）：Cmd 765 (抽取琴魂) / 766 (琴魂背包) / 768 (镶嵌/卸下) / 769 (吞噬升级)
  - 诸子百家（读书）：Cmd 699 (书架视图) / 700 (阅读书页) / 701 (卷册升级)
  - 生活技能与生产：Cmd 454 (遗忘) / 455 (学习) / 456 (配方详情) / 457 (制造) / 458 (升级) / 461 (制药)
"""

from __future__ import annotations

import logging
import random

from core.buffer import Reader, Writer
from game.world.combat_engine import reward_payload
from zjh.inventory import BAG_DRUG, BAG_OUTFIT, item_from_config, write_goods

log = logging.getLogger("zjh.game.cultivation")

_WUXING = ("金", "木", "水", "火", "土")
_BOOKS = (
    (1, "论语", 5),
    (2, "道德经", 5),
    (3, "孙子兵法", 5),
)
_LIFE_SKILLS = {
    1: ("采药制药", 100001),
    2: ("锻造铸兵", 100002),
    3: ("炼丹调息", 100003),
}


# ---------- 神器 / 五行洗炼 / 时装刺绣 ----------


def on_artifact_refine(handler, payload: bytes) -> None:
    """Cmd 713 / 714 神器精炼与技能洗炼。"""
    if not handler.role_id:
        return
    lvl = int(handler.store.kv_get(handler.role_id, "artifact", "level", 1) or 1) + 1
    handler.store.kv_set(handler.role_id, "artifact", "level", lvl)
    handler.send(713, Writer().u8(1).u8(lvl & 0xFF).string(f"神器精炼成功！神器等级提升至 {lvl} 级").data())


def _write_icon(w: Writer, icon_obj_id: int, icon_id: int, name: str, level: int = 1, style: int = 0, state: int = 1) -> None:
    """对齐 Icon.read(IoBuffer)（Icon.java:152-154）."""
    w.i16(int(icon_obj_id))
    w.i16(int(icon_id))
    w.string(str(name))
    w.u8(int(level) & 0xFF)
    w.u8(int(style) & 0xFF)
    w.u8(int(state) & 0xFF)


def on_wuxing_refresh(handler, payload: bytes) -> None:
    """Cmd 693 DECORATE_OUTFIT_WUXING_REFRESH（WuXingXiLianSet.java:149-176）."""
    if not handler.role_id:
        return
    outfit_grid = payload[0] if payload else 0
    item = handler.bag_item(BAG_OUTFIT, outfit_grid)
    if item is None:
        item = item_from_config(300011, num=1)
    elem = random.choice(_WUXING)
    bonus = random.randint(5, 25)
    updated = dict(item)
    updated["wuxing_elem"] = elem
    updated["wuxing_bonus"] = bonus
    if handler.bag_item(BAG_OUTFIT, outfit_grid) is not None:
        handler.store.bag_set(handler.role_id, BAG_OUTFIT, outfit_grid, updated)
    handler.store.kv_set(handler.role_id, "wuxing", "attr", {"element": elem, "bonus": bonus})
    w = Writer()
    w.u8(1)                           # ok = true
    write_goods(w, updated)           # functionReadRoleGoods(true)
    w.u8(2)                           # 2 行详情
    w.string(f"五行属性：{elem}行")
    w.i32(0)                          # IntroColor idx
    w.string(f"附加攻防：+{bonus}")
    w.i32(1)
    w.string("可继续洗炼")            # stopType
    handler.send(693, w.data())


def on_fashion_cixiu_view(handler, payload: bytes) -> None:
    """Cmd 723 FASHION_CIXIU_VIEW."""
    if not handler.role_id:
        return
    st = handler.store.kv_get(handler.role_id, "cixiu", "state", {"level": 1, "energy": 100}) or {}
    handler.send(723, Writer().u8(1).u8(int(st.get("level", 1)) & 0xFF).i32(int(st.get("energy", 100))).data())


def on_fashion_cixiu_op(handler, payload: bytes) -> None:
    """Cmd 724 / 725 时装刺绣镶嵌与充能。"""
    if not handler.role_id:
        return
    st = dict(handler.store.kv_get(handler.role_id, "cixiu", "state", {"level": 1, "energy": 100}) or {})
    st["level"] = int(st.get("level", 1)) + 1
    st["energy"] = int(st.get("energy", 100)) + 50
    handler.store.kv_set(handler.role_id, "cixiu", "state", st)
    handler.send(724, Writer().u8(1).u8(st["level"] & 0xFF).string(f"时装刺绣强化成功！等级 {st['level']}").data())


# ---------- 武功秘笈（Cmd 654 / 655 / 656） ----------


def on_cheats_view(handler, payload: bytes) -> None:
    """Cmd 655 CHEATS_VIEW（RoleCheats.java:337-372）."""
    if not handler.role_id:
        return
    active = set(handler.store.kv_get(handler.role_id, "cheats", "active", [1]) or [1])
    skills = ((101, "门派绝学", "攻击威力提升"),)
    cheats = (
        (1, "九阳神功残卷", "内功伤害 +10%"),
        (2, "凌波微步心法", "闪避提升 +8%"),
    )
    w = Writer()
    w.u8(len(skills))                 # occupSkillSize
    for sid, sname, seff in skills:
        _write_icon(w, sid, 1001, sname, level=1, style=0, state=1)
        w.u8(1)                       # infoLines
        w.string(f"{sname}：可装配 2 本秘笈")
        w.string(seff)
    for _ in skills:
        w.u8(len(cheats))
        for cid, cname, cinfo in cheats:
            _write_icon(w, cid, 1002, cname, level=1, style=1, state=2 if cid in active else 1)
            w.string(cinfo)
    handler.send(655, w.data())


def on_cheats_detail_view(handler, payload: bytes) -> None:
    """Cmd 654 CHEATS_DETAIL_VIEW（RoleCheats.process_CHEATS_DETAIL_VIEW）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    skill_id = 101
    try:
        if len(payload) >= 2:
            skill_id = r.i16()
    except ValueError:
        skill_id = 101
    active = set(handler.store.kv_get(handler.role_id, "cheats", "active", [1]) or [1])
    cheats = (
        (1, "九阳神功残卷"),
        (2, "凌波微步心法"),
        (3, "北冥真气要诀"),
    )
    w = Writer()
    # setupTarget Icon
    _write_icon(w, skill_id, 1001, "门派绝学", level=1, style=0, state=1)
    w.u8(2)                           # setupSizeMax
    w.u8(6)                           # collectionMax
    w.u8(len(cheats))                 # collection
    # setups[setupSizeMax]
    for cid, cname in cheats[:2]:
        _write_icon(w, cid, 1002, cname, level=1, style=1, state=2 if cid in active else 1)
    # listSize = 1
    w.u8(1)
    w.string("门派秘笈")
    w.u8(len(cheats))
    for cid, cname in cheats:
        _write_icon(w, cid, 1002, cname, level=1, style=1, state=2 if cid in active else 1)
    handler.send(654, w.data())


def on_cheats_save(handler, payload: bytes) -> None:
    """Cmd 656 CHEATS_SAVE（RoleCheats.java:332-335, 395-403）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    ids: list[int] = []
    try:
        if payload:
            cnt = r.u8()
            for _ in range(cnt):
                ids.append(r.i16())
    except ValueError:
        ids = [1]
    handler.store.kv_set(handler.role_id, "cheats", "active", ids or [1])
    handler.send(656, Writer().string("武功秘笈配置已保存并激活！").data())
    # 「自定义战斗」任务步骤（原服新手引导第 3 步）
    from game.handlers.quest_npc import progress_event
    progress_event(handler, "cheats")


# ---------- 真气修炼（Cmd 702 / 703 / 707） ----------


def on_zhenqi_view(handler, payload: bytes) -> None:
    """Cmd 702 ZHENQI_XIULIAN_VIEW（ZhenQiFunctionSet.java:394-437 & ZhenqiTrainingClient）."""
    if not handler.role_id:
        return
    action = payload[0] if payload else 0
    element = payload[1] if len(payload) > 1 else 0
    if element < 0 or element >= 5:
        element = 0
    # 客户端 ZhenqiTrainingClient 在 29 字节请求中附带 26 字节扩展头 (0x72, 0x01, seq8, uuid16)
    has_ext = len(payload) >= 29 and payload[3] == 0x72 and payload[4] == 1
    st = dict(handler.store.kv_get(handler.role_id, "zhenqi", "state", {"level": 1, "value": 100}) or {})
    lvl = int(st.get("level", 1))
    val = int(st.get("value", 100))
    names = ("丹田", "任脉", "督脉", "冲脉", "带脉")
    w = Writer()
    if action == 1:
        lvl += 1
        val += 150
        st["level"], st["value"] = lvl, val
        handler.store.kv_set(handler.role_id, "zhenqi", "state", st)
        w.u8(1)                       # ok
        w.u8(1)                       # actionType = 1
        w.string(str(val))
        w.u8(1)                       # leveledUp = true
        w.u8(element)                 # element idx (0..4)
        w.string(f"{val}/1000")
        w.string(f"{lvl}重")
        w.string(f"{names[element]}：气血+{lvl * 20} 攻击+{lvl * 3}")
    else:
        w.u8(1)                       # ok
        w.u8(0)                       # actionType = 0
        w.u8(0)                       # ZHENQI_FU_PROP = false
        w.string(str(val))
        for idx, mname in enumerate(names):
            w.u8(idx)
            w.string(f"{val}/1000")
            w.string(f"{lvl}重")
            w.string(f"{mname}：全属性 +{lvl * 2}")
    raw = w.data()
    if has_ext:
        # 27 字节回包扩展尾：magic(0x72) + ver(1) + seq(8) + uuid(16) + status(0)
        raw += payload[3:29] + b"\x00"
    handler.send(702, raw)


def on_zhenqi_zero_view(handler, payload: bytes) -> None:
    """Cmd 707 ZHENQI_ZERO_VIEW（ZhenQiFunctionSet.java:439-459）."""
    w = Writer()
    w.u8(2)
    w.string("修炼五大经脉可大幅提升角色气血、内力与攻防。")
    w.u8(0)
    w.string("真气值可通过日常历练与挂机修炼获取。")
    w.u8(1)
    handler.send(707, w.data())


def on_zhenqi_upgrade(handler, payload: bytes) -> None:
    """Cmd 703 ZHENQI_SKILL_VIEW：真气技能查看/突破。"""
    if not handler.role_id:
        return
    st = dict(handler.store.kv_get(handler.role_id, "zhenqi", "state", {"level": 1, "value": 100}) or {})
    st["level"] = int(st.get("level", 1)) + 1
    st["value"] = int(st.get("value", 100)) + 150
    handler.store.kv_set(handler.role_id, "zhenqi", "state", st)
    handler.send(703, Writer().u8(1).u8(st["level"] & 0xFF).string(f"真气突破至第 {st['level']} 重！").data())


# ---------- 天命/炼气（Cmd 636~639） & 命格命宫（Cmd 738~742） ----------


def on_fate_hunt(handler, payload: bytes) -> None:
    """Cmd 636 FATE_HUNT_MESSAGE：炼气猎取。"""
    if not handler.role_id:
        return
    st = dict(handler.store.kv_get(handler.role_id, "fate", "state", {"realm": 1, "power": 50}) or {})
    st["power"] = int(st.get("power", 50)) + 30
    st["realm"] = max(1, st["power"] // 100 + 1)
    handler.store.kv_set(handler.role_id, "fate", "state", st)
    handler.send(636, Writer().u8(1).u8(st["realm"] & 0xFF).i32(st["power"]).string(f"炼气成功！当前境界第 {st['realm']} 层").data())


def on_mingge_fetch(handler, payload: bytes) -> None:
    """Cmd 739 DESTINY_FETCH_MSG：抽取命格。"""
    if not handler.role_id:
        return
    bag = list(handler.store.kv_get(handler.role_id, "mingge", "bag", []) or [])
    new_mg = {"id": len(bag) + 1, "name": random.choice(("破军命格", "七杀命格", "贪狼命格", "紫微命格")), "quality": random.randint(1, 3)}
    bag.append(new_mg)
    handler.store.kv_set(handler.role_id, "mingge", "bag", bag)
    handler.send(739, Writer().u8(1).i32(new_mg["id"]).string(new_mg["name"]).u8(new_mg["quality"]).data())


def on_mingge_place_upgrade(handler, payload: bytes) -> None:
    """Cmd 740 / 741 / 742 命宫视图、强化与镶嵌。"""
    if not handler.role_id:
        return
    lvl = int(handler.store.kv_get(handler.role_id, "mingge", "palace_lvl", 1) or 1) + 1
    handler.store.kv_set(handler.role_id, "mingge", "palace_lvl", lvl)
    handler.send(741, Writer().u8(1).u8(lvl & 0xFF).string(f"命宫强化至 {lvl} 级！").data())


# ---------- 血染龙图 / 聚魂（Cmd 680 / 681） ----------


def on_dragon_soul_view(handler, payload: bytes) -> None:
    """Cmd 680 COLLECT_SOUL_VIEW."""
    if not handler.role_id:
        return
    lvl = int(handler.store.kv_get(handler.role_id, "dragon", "level", 1) or 1)
    handler.send(680, Writer().u8(1).u8(lvl & 0xFF).string(f"血染龙图第 {lvl} 阶").data())


def on_dragon_soul_upgrade(handler, payload: bytes) -> None:
    """Cmd 681 COLLECT_SOUL_UPGRAGE."""
    if not handler.role_id:
        return
    lvl = int(handler.store.kv_get(handler.role_id, "dragon", "level", 1) or 1) + 1
    handler.store.kv_set(handler.role_id, "dragon", "level", lvl)
    handler.send(681, Writer().u8(1).u8(lvl & 0xFF).string(f"噬灵炼魂成功！龙图进阶至 {lvl} 阶").data())


# ---------- 灵铸剑心 / 琴剑（Cmd 765 / 766 / 768 / 769） ----------


def on_lute_get(handler, payload: bytes) -> None:
    """Cmd 765 SWORDANDLUTE_LUTE_GET：抽取琴魂。"""
    if not handler.role_id:
        return
    bag = list(handler.store.kv_get(handler.role_id, "lute", "bag", []) or [])
    soul = {"id": len(bag) + 1, "name": random.choice(("焦尾琴魂", "绿绮琴魂", "号钟琴魂", "绕梁琴魂")), "level": 1}
    bag.append(soul)
    handler.store.kv_set(handler.role_id, "lute", "bag", bag)
    handler.send(765, Writer().u8(1).i32(soul["id"]).string(soul["name"]).data())


def on_lute_bag(handler, payload: bytes) -> None:
    """Cmd 766 SWORDANDLUTE_LUTE_BAG."""
    if not handler.role_id:
        return
    bag = list(handler.store.kv_get(handler.role_id, "lute", "bag", []) or [])
    w = Writer()
    w.u8(len(bag) & 0xFF)
    for s in bag:
        w.i32(int(s["id"]))
        w.string(str(s["name"]))
        w.u8(int(s.get("level", 1)) & 0xFF)
    handler.send(766, w.data())


def on_lute_devour(handler, payload: bytes) -> None:
    """Cmd 768 / 769 琴魂镶嵌与吞噬升级。"""
    if not handler.role_id:
        return
    lvl = int(handler.store.kv_get(handler.role_id, "lute", "level", 1) or 1) + 1
    handler.store.kv_set(handler.role_id, "lute", "level", lvl)
    handler.send(769, Writer().u8(1).u8(lvl & 0xFF).string(f"剑心阵眼琴魂升级至 {lvl} 级！").data())


# ---------- 诸子百家读书（Cmd 699 / 700 / 701） ----------


def on_books_view(handler, payload: bytes) -> None:
    """Cmd 699 ROLE_BOOKS_VIEW（ReadBookSet.read → BookrackPage/BookrackItem/BookrackGrid）."""
    if not handler.role_id:
        return
    prog = dict(handler.store.kv_get(handler.role_id, "books", "progress", {}) or {})
    w = Writer()
    # pageCount = 1 ("武学典籍")
    w.u8(1)
    # BookrackPage: u8 id, str name, i16 itemCount
    w.u8(1)
    w.string("武学典籍")
    w.i16(len(_BOOKS))
    for idx, (bid, title, pages) in enumerate(_BOOKS):
        cur_p = int(prog.get(str(bid), 0))
        # BookrackItem: i32 bookId, str bookName, str bookDisc, u8 rewardSize, [u8 type, str disc], i16 gridCount
        w.i32(bid)
        w.string(title)
        w.string(f"研读《{title}》全卷可获永久内功与气血加成。")
        w.u8(1)
        w.u8(1).string("气血 +50 / 攻击 +8")
        # 2 chapters (BookrackGrid) per book
        w.i16(2)
        for ch in range(2):
            grid_id = bid * 10 + ch + 1
            pic_id = 5000 + (idx * 2 + ch) % 20
            state = 2 if cur_p >= (ch + 1) * max(1, pages // 2) else (1 if ch == 0 or cur_p > 0 else 0)
            w.i32(grid_id)
            w.i32(pic_id)
            w.string(f"{title}·第{ch + 1}卷")
            w.u8(state)
            w.string(f"研读进度 {min(cur_p, pages)}/{pages} 页")
            w.u8(1)
            w.u8(1).string("经验 +200")
    handler.send(699, w.data())


def on_books_read(handler, payload: bytes) -> None:
    """Cmd 700 ROLE_BOOKS_PAGE_READ（ReadBookSet.java:328-375）."""
    if not handler.role_id:
        return
    bid = Reader(payload).i32() if len(payload) >= 4 else 1
    prog = dict(handler.store.kv_get(handler.role_id, "books", "progress", {}) or {})
    cur = min(5, int(prog.get(str(bid), 0)) + 1)
    prog[str(bid)] = cur
    handler.store.kv_set(handler.role_id, "books", "progress", prog)
    role = handler.store.role(handler.role_id)
    if role is not None:
        handler.store.update_vitals(handler.role_id, exp=int(role["exp"]) + 120)
    w = Writer()
    w.u8(0)                           # actionFlag
    w.u8(1)                           # result = 1 (成功)
    w.string("100/100")               # tili_zhi
    w.u8(0)                           # readPageCons count = 0
    w.i32(cur)                        # curPage
    w.i32(5)                          # sumPage
    w.u8(1)                           # reward count = 1
    w.u8(0)
    w.string("经验 +120")
    w.u8(2 if cur >= 5 else 1)        # statePage
    handler.send(700, w.data())


# ---------- 生活技能与生产（Cmd 455 / 456 / 457 / 458 / 461） ----------


def on_life_skill_learn(handler, payload: bytes) -> None:
    """Cmd 455 ROLE_CREATE_LEARN_MESSAGE：学习生活技能。"""
    if not handler.role_id:
        return
    sid = payload[0] if payload else 1
    skills = dict(handler.store.kv_get(handler.role_id, "life_skills", "learned", {}) or {})
    if str(sid) not in skills:
        skills[str(sid)] = 1
        handler.store.kv_set(handler.role_id, "life_skills", "learned", skills)
    name = _LIFE_SKILLS.get(int(sid), ("采药制药", 100001))[0]
    handler.send(455, Writer().u8(1).string(f"已习得生活技能【{name}】！").data())


def on_life_skill_make(handler, payload: bytes) -> None:
    """Cmd 457 / 461 生活技能制造与制药。"""
    if not handler.role_id:
        return
    sid = payload[0] if payload else 1
    role = handler.store.role(handler.role_id)
    if role is None or int(role["money"]) < 30:
        handler.send(457, Writer().u8(0).string("银两不足，制造需要 30 两").data())
        return
    name, out_gid = _LIFE_SKILLS.get(int(sid), ("采药制药", 100001))
    item = item_from_config(out_gid, num=1)
    slot, _ = handler.store.bag_add(handler.role_id, BAG_DRUG, item)
    if slot < 0:
        handler.send(457, Writer().u8(0).string("包裹已满").data())
        return
    new_money = int(role["money"]) - 30
    handler.store.update_vitals(handler.role_id, money=new_money)
    handler.send(139, reward_payload(money=new_money))
    handler.send(457, Writer().u8(1).string(f"使用【{name}】成功制得 {item['name']} x1！").data())


def on_life_skill_levelup(handler, payload: bytes) -> None:
    """Cmd 458 ROLE_BUSINESS_LEVELUP_MESSAGE：生活技能升级。"""
    if not handler.role_id:
        return
    sid = payload[0] if payload else 1
    skills = dict(handler.store.kv_get(handler.role_id, "life_skills", "learned", {}) or {})
    lvl = int(skills.get(str(sid), 1)) + 1
    skills[str(sid)] = lvl
    handler.store.kv_set(handler.role_id, "life_skills", "learned", skills)
    handler.send(458, Writer().u8(1).u8(lvl & 0xFF).string(f"生活技能熟练度提升至 {lvl} 级！").data())


_LIFE_SKILL_TYPES = (
    (1, "锻造", 100),
    (2, "缝纫", 100),
    (3, "炼药", 100),
    (4, "工艺", 100),
)


def on_life_skill_type_list(handler, payload: bytes) -> None:
    """Cmd 588 ROLE_LIFE_SKILLS_TYPE_LIST_MESSAGE（LifeSkills.process_ROLE_LIFE_SKILLS_TYPE_LIST_MESSAGE）."""
    if not handler.role_id:
        return
    learned = dict(handler.store.kv_get(handler.role_id, "life_skills", "learned", {}) or {})
    w = Writer()
    w.u8(len(_LIFE_SKILL_TYPES))
    for sid, _sname, _cost in _LIFE_SKILL_TYPES:
        lvl = int(learned.get(str(sid), 1))
        w.string(f"{lvl}级")
    handler.send(588, w.data())


def on_life_skill_list(handler, payload: bytes) -> None:
    """Cmd 453 ROLE_LIFE_SKILLS_LIST_MESSAGE（LifeSkills.process_ROLE_LIFE_SKILLS_LIST_MESSAGE）."""
    if not handler.role_id:
        return
    recipes = (
        (101, "精铁长剑配方", 1),
        (102, "玄铁战甲配方", 1),
        (103, "大还丹配方", 1),
        (104, "虎眼宝石合成", 1),
    )
    w = Writer()
    w.u8(1)  # ok
    w.u8(1)  # maxPage
    w.u8(len(recipes))
    for rid, rname, flag in recipes:
        w.i32(rid).string(rname).u8(flag)
    handler.send(453, w.data())


_CRAFT_RECIPES: dict[int, tuple[int, int, int, str]] = {
    # recipe_id -> (need_item_id, need_qty, out_item_id, desc)
    101: (200010, 2, 300012, "以寒铁矿石锤炼百次，打造锋利精铁长剑。"),
    102: (200001, 2, 300023, "以精炼兽皮缝制加固，打造玄铁战甲。"),
    103: (200002, 2, 100006, "以强化灵石入药炼制，成丹大还丹。"),
    104: (200002, 2, 200005, "凝炼两枚强化石精华，合成虎眼攻击宝石。"),
}


def on_life_skill_detail(handler, payload: bytes) -> None:
    """Cmd 456 ROLE_CREATE_DETAIL_MESSAGE（LifeSkills.process_ROLE_CREATE_DETAIL_MESSAGE & readCrateDetail）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    recipe_id = 101
    try:
        if len(payload) >= 4:
            recipe_id = r.i32()
    except ValueError:
        recipe_id = 101
    need_gid, need_qty, out_gid, desc = _CRAFT_RECIPES.get(recipe_id, _CRAFT_RECIPES[101])
    need_item = item_from_config(need_gid, num=1)
    out_item = item_from_config(out_gid, num=1)
    # 统计玩家材料背包中该材料数量
    have_qty = 0
    for _slot, it in handler.store.bag_entries(handler.role_id, 2):
        if int(it.get("id", 0)) == need_gid:
            have_qty += int(it.get("num", 1))
    w = Writer()
    w.u8(1)                            # ok = 1
    w.u8(0)                            # subType = 0 -> state=3 (可制造详情)
    w.string(desc)
    # needGoods (1)
    w.u8(1)
    write_goods(w, need_item)
    w.i16(have_qty)
    w.i16(need_qty)
    w.i16(0)
    # createGoods (1)
    w.u8(1)
    write_goods(w, out_item)
    # conditions (1)
    w.u8(1)
    w.string("需要技艺等级：1级")
    w.u8(1)                            # met = 1 (green)
    w.u8(0)                            # bindFlag = 0 (非绑定)
    w.string("")                       # remainTime = ""
    w.i64(1)                           # DropSupplyClient.readSequence (8 bytes)
    handler.send(456, w.data())


def on_npc_life_skill_list(handler, payload: bytes) -> None:
    """Cmd 459 NPC_LIFE_SKILL_LIST_MESSAGE（LifeSkills.process_NPC_LIFE_SKILL_LIST_MESSAGE）."""
    if not handler.role_id:
        return
    learned = dict(handler.store.kv_get(handler.role_id, "life_skills", "learned", {}) or {})
    w = Writer()
    w.u8(1)  # ok
    w.u8(1)  # maxPage
    w.u8(len(_LIFE_SKILL_TYPES))
    for sid, sname, cost in _LIFE_SKILL_TYPES:
        flag = 1 if str(sid) in learned else 0
        w.string(sname).i32(sid).i32(cost).u8(flag)
    handler.send(459, w.data())


def on_npc_life_skill_study(handler, payload: bytes) -> None:
    """Cmd 460 NPC_LIEF_SKILL_STUDY_MESSAGE（LifeSkills.process_NPC_LIEF_SKILL_STUDY_MESSAGE）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    sid = 1
    try:
        if len(payload) >= 4:
            sid = r.i32()
        elif payload:
            sid = payload[0]
    except ValueError:
        sid = 1
    learned = dict(handler.store.kv_get(handler.role_id, "life_skills", "learned", {}) or {})
    learned[str(sid)] = max(1, int(learned.get(str(sid), 0)) + 1)
    handler.store.kv_set(handler.role_id, "life_skills", "learned", learned)
    sname = next((n for i, n, _c in _LIFE_SKILL_TYPES if i == sid), "锻造")
    handler.send(460, Writer().u8(1).string(f"成功研习生活技能【{sname}】！").data())
