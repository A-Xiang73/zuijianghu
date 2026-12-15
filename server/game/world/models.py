"""§6.2 game/world/models：怪物状态 + Role/场景报文模型与序列化。

前半：怪物出生/扣血/死亡/重生（原 zjh/world.py）。
后半：Role 报文构造（原 zjh/role.py），字段顺序见各函数 docstring 的客户端行号。
"""

from __future__ import annotations

import math
import random
import threading
import time
from dataclasses import dataclass, field

from zjh.static_conf import load as _load_static

# ---------------- 怪物状态 ----------------

_MONSTERS = _load_static("monsters.json")
_SCENES_CFG = _load_static("scenes.json")["scenes"]

# 模板顺序：山贼 / 野狼 / 毒蛛 / 流寇，objId 全部取自真实 .obj（见 §6.1 配置化）。
TEMPLATES = tuple(_MONSTERS["templates"])
MONSTER_OBJ_IDS = tuple(int(t["obj_id"]) for t in TEMPLATES)
EXTRA_TEMPLATES = tuple(_MONSTERS.get("extra_templates") or ())
HIGH_LEVEL_TEMPLATES = tuple(_MONSTERS.get("high_level_templates") or ())
ALL_TEMPLATES = TEMPLATES + EXTRA_TEMPLATES + HIGH_LEVEL_TEMPLATES
TEMPLATE_BY_NAME = {str(t["name"]): t for t in ALL_TEMPLATES}
SCENE_TEMPLATES = {
    int(sid): tuple(str(name) for name in names)
    for sid, names in (_MONSTERS.get("scene_templates") or {}).items()
}
SCENE_MAP_TYPE = {
    int(sid): int((scene or {}).get("map_type", 0) or 0)
    for sid, scene in _SCENES_CFG.items()
}
SCENE_NAME = {
    int(sid): str((scene or {}).get("name", "") or "")
    for sid, scene in _SCENES_CFG.items()
}
SCENE_LEVEL_BANDS: dict[int, dict] = {
    int(sid): dict(info)
    for sid, info in (_MONSTERS.get("scene_level_bands") or {}).items()
}
SPAWN_OFFSETS = tuple(tuple(int(v) for v in p) for p in _MONSTERS["spawn_offsets"])
SCENE_SPAWNS = {
    int(sid): tuple((int(p[0]), int(p[1])) for p in pts)
    for sid, pts in (_MONSTERS.get("scene_spawns") or {}).items()
}
SCENE_LIVE_SPAWNS: dict[int, tuple[dict, ...]] = {
    int(sid): tuple(dict(m) for m in items)
    for sid, items in (_MONSTERS.get("scene_live_spawns") or {}).items()
}
DEFAULT_RESPAWN_SECONDS = float(_MONSTERS.get("respawn_seconds", 8.0))

# 安全区：村庄/城镇中心，怪物不进入、也不主动索敌区内的玩家。
# 1001 碧桃山是新手出生地，村中心 (450,450) 是安全区（复活点/出生点已统一到
# zjh.constants.BIRTH_X/BIRTH_Y，在村口，不再落进安全区）；旧版怪物
# home 距村中心只有 270px、leash 300，被路过玩家拉进村后能在复活点
# 围杀，玩家挂机就会陷入「回城复活 → 被咬死 → 再复活」的死循环。
# 半径 210 覆盖村内主要活动区，村外 210px 起才会遇到主动怪。
SAFE_ZONES: dict[int, tuple[int, int, float]] = {
    1001: (450, 450, 210.0),
}


def safe_zone(scene_id: int) -> tuple[int, int, float] | None:
    """返回场景安全区 (中心 x, 中心 y, 半径)，没有则 None."""
    return SAFE_ZONES.get(int(scene_id))


# 1005+ 场景推荐野怪等级区间 (min_lv, max_lv)，依据原服实测(1001-1003)、
# 襄阳驿站门槛(南京20/燕京40/洛阳60)及原服公告(1023/1024 双影湖 39-40级) 编排。
# 1001-1004 使用 SCENE_LIVE_SPAWNS 原服真值，不走此表。
SCENE_LEVEL_RANGE: dict[int, tuple[int, int]] = {
    # 襄阳周边初级野外 (12-33)
    1005: (12, 15),   # 寂静岭
    1006: (14, 17),   # 陇血谷
    1007: (16, 19),   # 文笔峰
    1008: (18, 21),   # 夷陵庙
    1011: (20, 23),   # 龙脉山
    1009: (22, 25),   # 弱水河
    1010: (24, 27),   # 凤凰台
    1012: (26, 29),   # 云雾岭
    1013: (28, 31),   # 纵云峰1
    1014: (30, 33),   # 纵云峰2
    # 南京周边中级野外 (32-40，对齐原服 1023/1024 双影湖 39-40级)
    1019: (32, 35),   # 燕子坞
    1020: (34, 37),   # 琅嬛玉洞
    1021: (35, 38),   # 苏樱滩
    1022: (36, 39),   # 月影荷塘
    1023: (37, 39),   # 双影湖1 ([首]双影龙王 39级)
    1024: (38, 40),   # 双影湖2 ([首]双影青面 40级)
    # 燕京周边中高级野外 (41-64)
    1027: (41, 44),   # 南枝淀
    1028: (43, 46),   # 留香谷
    1029: (44, 47),   # 上品斋
    1030: (46, 49),   # 长白山
    1031: (47, 50),   # 卧花岗
    1032: (48, 51),   # 松雪林
    1033: (50, 53),   # 秋涧泉
    1034: (51, 54),   # 还剑谷
    1035: (52, 55),   # 绕云峰
    1038: (53, 56),   # 滴水溶洞1
    1039: (55, 58),   # 滴水溶洞2
    1036: (57, 60),   # 滴水溶洞3
    1037: (59, 62),   # 滴水溶洞4
    1040: (61, 64),   # 滴水溶洞5
    1041: (54, 57),   # 武当山
    1042: (56, 59),   # 还施水阁
    # 六大门派主图 (15-18) 与外围/秘境 (25-35)
    1043: (15, 18), 1045: (15, 18), 1046: (15, 18),
    1047: (15, 18), 1048: (15, 18), 1049: (15, 18),
    1050: (25, 28), 1051: (28, 31), 1052: (25, 28), 1053: (28, 31),
    1054: (25, 28), 1055: (25, 28), 1056: (25, 28), 1057: (25, 28),
    1058: (30, 33), 1059: (30, 33), 1060: (30, 33), 1061: (30, 33),
    # 洛阳 / 终南 / 古墓 / 五行塔 / 昆仑 / 身毒古道 (58-85)
    1099: (58, 61),   # 小镜湖
    1100: (60, 63),   # 终南山
    1101: (62, 65),   # 凌波竹海
    1102: (63, 66),   # 浮云荡
    1103: (64, 67),   # 古墓一
    1104: (66, 69),   # 古墓二
    1105: (68, 71),   # 古墓三
    1106: (70, 73),   # 古墓四
    1107: (72, 75),   # 古墓五
    1108: (70, 73),   # 恶人谷
    1109: (65, 68),   # 少林寺
    1110: (66, 69),   # 土之塔
    1111: (69, 72),   # 木之塔
    1112: (72, 75),   # 水之塔
    1113: (75, 78),   # 火之塔
    1114: (78, 81),   # 金之塔
    1115: (74, 77),   # 小天池
    1116: (76, 79),   # 鱼肠宫
    1117: (78, 81),   # 无量山
    1118: (80, 83),   # 昆仑山
    1119: (82, 85),   # 身毒古道
    # 副本 (3004-3059)
    3004: (30, 34), 3005: (45, 50),   # 黑木崖 简单/困难
    3006: (40, 45),                   # 龙门阵
    3008: (35, 39), 3009: (50, 55),   # 琅嬛福地 简单/困难
    3010: (40, 44), 3011: (55, 60),   # 鹤云山 简单/困难
    3013: (48, 52), 3014: (48, 52), 3015: (48, 52),
    3020: (50, 55), 3021: (65, 70),   # 塔林副本 简单/困难
    3022: (45, 50),                   # 木人巷
    3053: (54, 58), 3054: (54, 58), 3055: (54, 58),
    3056: (55, 59), 3057: (58, 62),   # 大理城郊 / 山洞
    3058: (70, 75), 3059: (73, 78),   # 大理城郊 / 山洞（困难）
}


def scene_entry_level(scene_id: int) -> int:
    """返回进入该场景所需的最低等级；安全城镇与初级图（lv_min <= 10）返回 1（无门槛）。"""
    sid = int(scene_id)
    info = SCENE_LEVEL_BANDS.get(sid)
    if not info:
        return 1
    if info.get("safe_town") or SCENE_MAP_TYPE.get(sid, 0) == 2:
        return 1
    lv_min = int(info.get("lv_min", 1) or 1)
    return lv_min if lv_min > 10 else 1


def check_scene_level_gate(scene_id: int, role_grade: int) -> tuple[bool, int, str]:
    """校验角色等级是否达到场景准入门槛，返回 (allowed, req_lv, message)。"""
    sid = int(scene_id)
    grade = max(1, int(role_grade))
    req_lv = scene_entry_level(sid)
    if grade >= req_lv:
        return True, req_lv, ""
    info = SCENE_LEVEL_BANDS.get(sid) or {}
    name = str(info.get("name") or SCENE_NAME.get(sid) or f"地图{sid}")
    rec_sid, rec_name, rec_band = recommended_scene_for_level(grade)
    return (
        False,
        req_lv,
        f"【{name}】需达到 {req_lv} 级方可进入（当前 {grade} 级，建议先前往【{rec_name}({rec_band}级)】历练）",
    )


def recommended_scene_for_level(role_grade: int) -> tuple[int, str, str]:
    """按当前等级返回推荐练级地图 (scene_id, scene_name, band)。"""
    lv = max(1, int(role_grade))
    if lv < 10:
        return 1003, "五毒山", "1-9"
    if lv < 19:
        return 1005, "寂静岭", "10-18"
    if lv < 26:
        return 1009, "弱水河", "19-25"
    if lv < 33:
        return 1012, "云雾岭", "26-32"
    if lv < 41:
        return 1099, "小镜湖", "33-40"
    if lv < 49:
        return 1118, "昆仑山", "41-48"
    if lv < 56:
        return 3020, "塔林副本", "49-55"
    return 3058, "大理城郊（困难）", "56-60"


_LEVEL_MILESTONES: tuple[tuple[int, str], ...] = (
    (10, "恭喜达到 10 级！已解锁【寂静岭/留香谷】等 10-18 级野外图，可在襄阳城找技能导师学新招，并在商城银两购买 10 级绿装过渡。"),
    (20, "恭喜达到 20 级！已解锁 20 级蓝装与中级野外图，可通过驿站前往南京周边历练，并体验武功秘笈与真气修炼。"),
    (30, "恭喜达到 30 级！可换穿 30 级紫装并挑战黑木崖等副本，记得给装备强化、打孔与镶嵌宝石提升战力。"),
    (40, "恭喜达到 40 级！40 级传说橙装已开放获取（通过 40 级主支线任务与高级 BOSS 掉落，商城可预览详情）。"),
    (50, "恭喜达到 50 级！已解锁【塔林副本/光明顶】等高阶挑战，可争夺 50-55 级高阶神兵与绝世养成。"),
    (56, "恭喜达到 56 级！已解锁【龙九子/四象阵/大理城郊困难】终极地图，向 60 级 8 档终极神兵冲刺吧！"),
)


def milestone_guide_for_level(old_grade: int, new_grade: int) -> str | None:
    """跨过关键等级里程碑时返回对应阶段引导文案，否则返回 None。"""
    if new_grade <= old_grade:
        return None
    hit: str | None = None
    for lv, msg in _LEVEL_MILESTONES:
        if old_grade < lv <= new_grade:
            hit = msg
    return hit


def scene_level_range(scene_id: int) -> tuple[int, int] | None:
    """返回 1005+ 场景对应的 (min_lv, max_lv)；1001-1004 返回 None（沿用原服真值）。"""
    sid = int(scene_id)
    if sid <= 1004:
        return None
    if sid in SCENE_LEVEL_RANGE:
        return SCENE_LEVEL_RANGE[sid]
    # 门派 6 连试炼图 (1063-1098)：每门派 6 张图从 35 级递增到 63 级
    if 1063 <= sid <= 1098:
        tier = (sid - 1063) % 6
        lo = 35 + tier * 5
        return (lo, lo + 3)
    # 龙九子 (3036-3045) 与四象阵 (3049-3052)
    if 3036 <= sid <= 3045:
        lo = 62 + (sid - 3036) * 2
        return (lo, lo + 3)
    if 3049 <= sid <= 3052:
        return (68, 72)
    # 其余未显式列出的 3000+ 活动/副本图
    if sid >= 3000:
        name = SCENE_NAME.get(sid, "")
        if "困难" in name:
            return (60, 65)
        return (35, 40)
    return (20, 25)


def _scale_stats_for_level(
    grade: int,
    *,
    is_elite: bool = False,
    is_boss: bool = False,
) -> tuple[int, int, int, int]:
    """按等级计算 (hp, attack, exp, money)，平滑衔接原服 1-11 级与 39-40 级曲线。"""
    lv = max(1, int(grade))
    hp = int(round(12 * lv + 2.8 * lv * lv))
    atk = int(round(4 + lv * 2.4))
    exp = int(round(20 + lv * 28 + 0.6 * lv * lv))
    money = int(round(10 + lv * 10 + 0.2 * lv * lv))
    if is_boss:
        hp = int(round(hp * 3.5))
        atk = int(round(atk * 1.55))
        exp = int(round(exp * 4.0))
        money = int(round(money * 3.5))
    elif is_elite:
        hp = int(round(hp * 2.5))
        atk = int(round(atk * 1.3))
        exp = int(round(exp * 2.5))
        money = int(round(money * 2.2))
    return max(14, hp), max(4, atk), max(20, exp), max(10, money)

# 按地形/场景名分配怪群。每个主题给 16 个偏好模板；templates_for_scene
# 还会混入全量模板池（主题名权重 x2），因此 173 张非城镇图的 4 怪组合
# 互相之间基本不重复，不会每张图都看到同一批山贼/野狼/毒蛛。
_THEME_POOLS = {
    # 名称必须与 monsters.json 的模板名一一对应；模型逐张对照 work/objprev/sheet_*.png
    # 校准过（4136=猴 / 4139=狐 / 4159=白幽灵 / 4169=蓝紫蛟），改名前先确认新名字在 config 里存在。
    "snow": ("雪狼", "霜狼", "雪原狼", "冰甲蟹", "寒晶", "寒甲虫", "玄甲龟",
             "沧甲龟", "冰霜兽人", "牛头怪", "银发剑客", "蓝袍弓手",
             "玉兔", "幽魂", "赤羽鹰", "树精", "雪山魔猿", "[精]暗月妖将"),
    "cave": ("毒蛛", "赤蝎", "毒棘妖", "青蛇", "幽蛛", "灰甲蟹", "黑羽枭",
             "暗影兽", "魔化兽", "毒菇妖", "藤妖", "赤膊蛮徒",
             "赤缨刀客", "灰袍枪师", "黑衣弓手", "山野游侠",
             "古墓机关傀儡", "[精]暗月妖将", "[首]夷陵古刹魔僧"),
    "water": ("水蛟", "碧水蛟", "蓝蟹", "碧蟹", "水母妖", "蓝甲兽",
              "青蛟", "碧蟾", "幻蝶", "月灵", "蓝月兽", "青月卫",
              "玄龟", "灵鹊", "蓝龙", "蓝灵兔", "[精]弱水蛟龙"),
    "desert": ("流寇", "赤蝎", "赤焰狮", "金甲蛇", "金甲力士", "蓝晶兽",
               "金甲武将", "金甲武师", "灰袍枪师", "赤缨刀客", "赤衣双刀",
               "黑衣弓手", "草精", "幽蛾", "毒菇妖", "魔化兽",
               "沙海妖兽", "南诏巫祝"),
    "demon": ("赤膊蛮徒", "赤魔", "火魔", "熔岩魔", "赤焰狮", "赤面魔弓",
              "赤衣弓手", "赤衣双刀", "幽冥武将", "紫衣魔女", "暗影兽",
              "幽魂", "黑羽枭", "青蛇", "毒棘妖", "火凤",
              "赤煞刀手", "幽冥刺客", "[精]恶人谷首领", "[首]幽冥鬼王"),
    "wild": ("山贼", "流寇", "野狼", "灵鹿", "霜狐", "牛头怪", "赤羽鹰",
             "树精", "藤妖", "绿林弓手", "青衫鞭手", "蓝晶兽",
             "灵鹊", "山野游侠", "玉兔", "草精", "[精]五毒毒王", "[首]黑风寨主"),
    # 门派/塔/副本：人形高手与异兽占比更高，避免和野外完全撞车
    "sect": ("赤膊蛮徒", "金甲武师", "金甲扇卫", "金扇武士", "银发剑客",
             "蓝刃刀客", "红袍枪客", "赤缨刀客", "灰袍枪师", "青衫鞭手",
             "蓝袍巨刃", "黑甲武士", "金甲武将", "紫衣魔女", "山野游侠",
             "树精", "玄冰剑灵", "金刀护卫", "[精]凤凰台妖卫"),
    "tower": ("毒蛛", "赤蝎", "蓝龙", "青蛟", "水蛟", "月灵", "青月卫",
              "蓝月兽", "寒晶", "冰甲蟹", "黑甲武士", "幽冥武将", "魔化兽",
              "金甲扇卫", "金甲武师", "金甲力士", "火凤", "古墓机关傀儡", "[首]镇魔塔灵王", "[首]幽冥鬼王"),
}


def scene_theme(scene_id: int) -> str:
    sid = int(scene_id)
    map_type = SCENE_MAP_TYPE.get(sid, 0)
    if map_type == 2:
        return "town"
    name = SCENE_NAME.get(sid, "")
    # 塔/门派/洞府优先按名字判定，避免"土之塔"落到 cave 后又和别处重样
    if any(k in name for k in ("塔",)):
        return "tower"
    if any(k in name for k in ("教", "派", "门", "社", "宫", "阁", "庄", "寨")):
        return "sect"
    if any(k in name for k in ("雪", "冰", "寒", "霜", "长白", "飘渺")):
        return "snow"
    if any(k in name for k in ("洞", "窟", "墓", "殿", "庙", "寺", "塔", "宫", "牢", "狱", "深渊")):
        return "cave"
    if any(k in name for k in ("河", "湖", "滩", "岛", "湾", "泉", "池", "海", "溪", "江", "渡", "坞", "淀")):
        return "water"
    # 「血」在 demon 的判定里，沙漠图名（铁血·沙漠之路）会先命中 demon。
    # 黄沙/戈壁图单独归 desert，才有对应的蝎/犀/流寇模型。
    if any(k in name for k in ("沙", "漠", "戈壁")):
        return "desert"
    if any(k in name for k in ("荒", "血", "赤", "焰", "火", "魔", "鬼", "冥", "幽")):
        return "demon"
    return "wild"


def _probe_sample(
    scene_id: int, pool: list[str], want: int, used: set[tuple[str, ...]]
) -> list[str]:
    """按 scene_id 确定性取样；若与同主题已用组合撞车，换盐重抽。

    旧实现只做了「同主题内取样」，但两种子仍可能算出同一组 4 只怪
    （实测 1060 与 3011 都是 牛头怪/碧蟾/绿林弓手/蓝鬃猪），玩家跨图会
    看到一模一样的怪群。这里按 scene_id 升序逐张分配，保证同主题内
    每张非城镇图的组合互不重复。
    """
    base = int(scene_id) * 7919 + 17
    cand = list(pool)
    for salt in range(0, 256):
        rnd = random.Random(base + salt * 104729)
        cand = rnd.sample(pool, want)
        if tuple(sorted(cand)) not in used:
            return cand
    return cand


def templates_for_scene(scene_id: int) -> tuple[dict, ...]:
    """返回该场景应刷的模板序列；城镇返回空元组。"""
    sid = int(scene_id)
    if sid in SCENE_TEMPLATES:
        chosen = [TEMPLATE_BY_NAME[n] for n in SCENE_TEMPLATES[sid] if n in TEMPLATE_BY_NAME]
        return tuple(chosen[: len(SPAWN_OFFSETS)])
    theme = scene_theme(sid)
    if theme == "town":
        return ()
    pool = list(dict.fromkeys(_THEME_POOLS.get(theme) or _THEME_POOLS["wild"]))
    want = min(len(SPAWN_OFFSETS), 4)
    rnd = random.Random(sid * 7919 + 17)
    # 4 只怪全部来自本主题池：每张图的怪群与地形一致（雪原不会刷赤焰狮），
    # 同主题的 16 个模板按 scene_id 确定性抽样，仍能保证各图组合不重复。
    # 旧实现只取一半主题池，另外两只全量随机，导致跨图看到同一批怪。
    themed = min(len(pool), want)
    if themed < want:
        chosen = rnd.sample(pool, themed)
    else:
        used: set[tuple[str, ...]] = set()
        chosen = None
        for other in sorted(SCENE_MAP_TYPE):
            if other in SCENE_TEMPLATES or scene_theme(other) != theme:
                continue
            pick = _probe_sample(other, pool, themed, used)
            used.add(tuple(sorted(pick)))
            if other == sid:
                chosen = pick
        if chosen is None:
            chosen = _probe_sample(sid, pool, themed, used)
    if len(chosen) < want:
        # 主题池不足 4 个时才从全量模板补齐（当前 8 个主题池都 >= 16，走不到这里）。
        rest = [n for n in TEMPLATE_BY_NAME if n not in chosen]
        rnd.shuffle(rest)
        chosen += rest[: want - len(chosen)]
    return tuple(TEMPLATE_BY_NAME[n] for n in chosen if n in TEMPLATE_BY_NAME)


@dataclass
class Monster:
    sprite_id: int
    scene_id: int
    index: int
    obj_id: int
    name: str
    grade: int
    x: int
    y: int
    max_hp: int
    hp: int
    exp: int
    money: int
    home_x: int
    home_y: int
    alive: bool = True
    respawn_at: float = 0.0
    drop: dict = field(default_factory=dict)
    attack: int = 6
    speed: int = 65
    # 仇恨/攻击/脱战半径：来自 monsters.json 模板，避免魔法数字散落在 step_ai
    aggro_range: float = 95.0
    attack_range: float = 95.0
    leash_range: float = 300.0
    aggro_role_id: int | None = None
    next_patrol_at: float = 0.0
    next_attack_at: float = 0.0
    # 复活/回城后被「惊退」的免战窗口：期间不主动索敌（被玩家攻击仍会反击）。
    # 旧实现只清仇恨，怪站在复活点脚下，10 秒保护期一过立刻重新咬人，
    # 原地复活会陷入「复活→被围殴→再死」的死循环。
    passive_until: float = 0.0
    # role_id -> accumulated hate; highest value inside leash wins
    threat: dict[int, float] = field(default_factory=dict)
    imgs: tuple[int, ...] = ()


class MonsterManager:
    def __init__(
        self,
        respawn_seconds: float | None = None,
        clock=time.monotonic,
        active_aggro: bool = False,
    ):
        self.respawn_seconds = (
            DEFAULT_RESPAWN_SECONDS if respawn_seconds is None else float(respawn_seconds)
        )
        # 默认关闭野怪主动攻击：玩家路过不主动索敌，只有被玩家攻击建立仇恨后才追击反击。
        self.active_aggro = bool(active_aggro)
        self._clock = clock
        self._lock = threading.Lock()
        self._scenes: dict[int, list[Monster]] = {}

    # ---------- spawn ----------

    def ensure_scene(
        self,
        scene_id: int,
        base_x: int,
        base_y: int,
        scenes=None,
        avoid: list[tuple[int, int]] | tuple[tuple[int, int], ...] = (),
    ) -> list[Monster]:
        scene_id = int(scene_id)
        with self._lock:
            if scene_id in self._scenes:
                return list(self._scenes[scene_id])
            live_spawns = SCENE_LIVE_SPAWNS.get(scene_id)
            if live_spawns is not None:
                out: list[Monster] = []
                for i, item in enumerate(live_spawns):
                    name = str(item["name"])
                    tpl = TEMPLATE_BY_NAME.get(name) or {}
                    x = int(item["x"])
                    y = int(item["y"])
                    if scenes is not None and not scenes.is_walkable(scene_id, x, y, margin=0):
                        x, y = scenes.nearest_walkable(scene_id, x, y, margin=0)
                    # 原服采集到的是怪当时站的位置（巡逻中），可能正落在本地安全区里：
                    # 1001 的 (481,250) 距村中心 202px < 210 的安全半径。安全区是本服
                    # 的玩法约定（出生点不被围杀），所以按圆心方向推出区外，数量不减少。
                    x, y = self._push_out_of_safe_zone(scene_id, x, y)
                    if scenes is not None and not scenes.is_walkable(scene_id, x, y, margin=0):
                        x, y = scenes.nearest_walkable(scene_id, x, y, margin=0)
                    hp = int(item.get("hp", tpl.get("hp", 50)))
                    grade = int(item.get("grade", tpl.get("grade", 1)))
                    raw_imgs = item.get("imgs") if item.get("imgs") is not None else tpl.get("imgs")
                    imgs = tuple(int(v) for v in raw_imgs) if raw_imgs else ()
                    # 同名怪跨图出现时（如食肉秃鹫 1007 Lv15 vs 1073 Lv30），
                    # 若当前场景实测等级与共享模板不同，按本图实际等级派生攻/经/钱。
                    tpl_grade = int(tpl.get("grade", grade))
                    if tpl and tpl_grade == grade:
                        exp_val = int(tpl.get("exp", max(25, grade * 22)))
                        money_val = int(tpl.get("money", max(12, grade * 11)))
                        atk_val = int(tpl.get("attack", max(4, int(round(grade * 2.8)))))
                    else:
                        is_elite = name.startswith("【精】") or name.startswith("[精]") or name.startswith("【首】") or name.startswith("[首]")
                        exp_val = max(25, int(round(grade * (55 if is_elite else 22))))
                        money_val = max(12, int(round(grade * (28 if is_elite else 11))))
                        atk_val = max(4, int(round(grade * (4.5 if is_elite else 2.8))))
                    out.append(
                        Monster(
                            sprite_id=800000 + scene_id * 100 + i,
                            scene_id=scene_id,
                            index=i,
                            obj_id=int(item.get("obj_id", tpl.get("obj_id", 4138))),
                            name=name,
                            grade=grade,
                            x=x,
                            y=y,
                            max_hp=hp,
                            hp=hp,
                            exp=exp_val,
                            money=money_val,
                            home_x=x,
                            home_y=y,
                            drop=dict(tpl.get("drop") or {}),
                            attack=atk_val,
                            speed=int(item.get("speed", tpl.get("speed", 28))),
                            aggro_range=float(tpl.get("aggro_range", 95) or 0),
                            attack_range=float(tpl.get("attack_range", 95)),
                            leash_range=float(tpl.get("leash_range", 300)),
                            next_patrol_at=self._clock() + 1.5 + (i % 10) * 0.7,
                            imgs=imgs,
                        )
                    )
                self._scenes[scene_id] = out
                return list(out)
            if scenes is None and scene_id not in SCENE_TEMPLATES and scene_id not in SCENE_MAP_TYPE:
                templates = TEMPLATES          # 离线测试/未知场景保持旧行为
            else:
                templates = templates_for_scene(scene_id)
            if not templates:
                self._scenes[scene_id] = []
                return []
            # 1005+ 野外地图按原服密度规律扩容，并按地图等级区间缩放野怪等级与数值：
            # 普通怪每种刷 6 只（等级从 lv_min 递增），精英/首领刷 1 只（等级取 lv_max）；
            # 离线无 .scn 单测保持旧的 4 只上限，1001-1004 走 SCENE_LIVE_SPAWNS 不经过这里。
            lv_range = scene_level_range(scene_id)
            spawn_specs: list[tuple[dict, int | None, bool, bool]] = []
            normal_idx = 0
            selected = list(templates) if (scenes is not None and scene_id > 1004) else list(templates[: len(SPAWN_OFFSETS)])
            for tpl in selected:
                tname = str(tpl.get("name", ""))
                is_boss = bool(tpl.get("is_boss") or tname.startswith("[首]"))
                is_elite = bool(
                    not is_boss
                    and (tpl.get("is_elite") or tname.startswith("[精]") or tname.startswith("【精】"))
                )
                is_special = is_boss or is_elite
                target_lv: int | None = None
                if lv_range is not None:
                    lo, hi = lv_range
                    raw_lv = int(tpl.get("grade", lo))
                    if is_special:
                        target_lv = hi
                    else:
                        target_lv = min(hi, lo + normal_idx)
                        normal_idx += 1
                repeat = (1 if is_special else 6) if (scenes is not None and scene_id > 1004) else 1
                for _ in range(repeat):
                    spawn_specs.append((tpl, target_lv, is_elite, is_boss))
            count = len(spawn_specs)
            if count <= 0:
                self._scenes[scene_id] = []
                return []
            base_x = max(20, min(1980, int(base_x)))
            base_y = max(20, min(1980, int(base_y)))
            fixed_pts = SCENE_SPAWNS.get(scene_id) if count <= len(SPAWN_OFFSETS) else None
            if fixed_pts:
                coords = list(fixed_pts[:count])
            elif scenes is not None:
                # 至少 2 只刷在玩家 170~500px、直线可走的环带里；其余怪按整图均匀采样。
                coords = scenes.pick_spawn_points(
                    scene_id, count, min_dist=95 if count > 8 else 120, avoid=avoid, seed_offset=2,
                    near=(base_x, base_y), near_count=min(2, count),
                )
            else:
                coords = []
            out: list[Monster] = []
            for i in range(count):
                dx, dy = SPAWN_OFFSETS[i % len(SPAWN_OFFSETS)]
                tpl, target_lv, is_elite, is_boss = spawn_specs[i]
                if i < len(coords):
                    x, y = int(coords[i][0]), int(coords[i][1])
                else:
                    x = max(10, min(1990, base_x + dx))
                    y = max(10, min(1990, base_y + dy))
                if scenes is not None and not scenes.is_walkable(scene_id, x, y, margin=0):
                    x, y = scenes.nearest_walkable(scene_id, x, y, margin=1)
                # 村口安全区内不刷怪：固定点/近点环带都可能落进村中心（1001 的
                # scene_spawns 距出生点只有 270px），先沿圆心方向推到区外再校正可走。
                x, y = self._push_out_of_safe_zone(scene_id, x, y)
                if scenes is not None and not scenes.is_walkable(scene_id, x, y, margin=0):
                    x, y = scenes.nearest_walkable(scene_id, x, y, margin=1)
                if target_lv is not None:
                    grade = target_lv
                    hp, atk, exp, money = _scale_stats_for_level(
                        grade, is_elite=is_elite, is_boss=is_boss
                    )
                else:
                    grade = int(tpl["grade"])
                    hp = int(tpl["hp"])
                    atk = int(tpl.get("attack", max(4, grade * 4)))
                    exp = int(tpl["exp"])
                    money = int(tpl["money"])
                out.append(
                    Monster(
                        sprite_id=800000 + scene_id * 100 + i,
                        scene_id=scene_id,
                        index=i,
                        obj_id=int(tpl["obj_id"]),
                        name=str(tpl["name"]),
                        grade=grade,
                        x=x,
                        y=y,
                        max_hp=hp,
                        hp=hp,
                        exp=exp,
                        money=money,
                        home_x=x,
                        home_y=y,
                        drop=dict(tpl.get("drop") or {}),
                        attack=atk,
                        speed=int(tpl.get("speed", 65)),
                        aggro_range=float(tpl.get("aggro_range", 95) or 0),
                        attack_range=float(tpl.get("attack_range", 95)),
                        leash_range=float(tpl.get("leash_range", 300)),
                        next_patrol_at=self._clock() + 1.5 + (i % 10) * 0.7,
                        imgs=tuple(int(v) for v in tpl["imgs"]) if tpl.get("imgs") else (),
                    )
                )
            self._scenes[scene_id] = out
            return list(out)

    def scene(self, scene_id: int) -> list[Monster]:
        with self._lock:
            return list(self._scenes.get(int(scene_id), ()))

    def alive(self, scene_id: int) -> list[Monster]:
        return [m for m in self.scene(scene_id) if m.alive]

    def _find_locked(self, sprite_id: int) -> Monster | None:
        for monsters in self._scenes.values():
            for m in monsters:
                if m.sprite_id == int(sprite_id):
                    return m
        return None

    def get(self, sprite_id: int) -> Monster | None:
        with self._lock:
            return self._find_locked(sprite_id)

    # ---------- combat ----------

    def damage(self, sprite_id: int, amount: int) -> tuple[Monster | None, bool]:
        """扣血，返回 (怪物, 本次是否击杀)。"""
        with self._lock:
            monster = self._find_locked(sprite_id)
            if monster is None or not monster.alive:
                return monster, False
            monster.hp = max(0, monster.hp - max(1, int(amount)))
            if monster.hp == 0:
                monster.alive = False
                monster.aggro_role_id = None
                monster.threat.clear()
                monster.respawn_at = self._clock() + self.respawn_seconds
                return monster, True
            return monster, False

    def set_aggro(self, sprite_id: int, role_id: int) -> None:
        now = self._clock()
        with self._lock:
            for monsters in self._scenes.values():
                for m in monsters:
                    if m.sprite_id == int(sprite_id) and m.alive:
                        rid = int(role_id)
                        # 玩家连续出手会反复调用 set_aggro；只有"刚进战斗"才排首击，
                        # 否则每次攻击都把冷却重置成 0.9s，怪会按玩家攻速加速反击。
                        engaged = m.aggro_role_id is not None
                        m.aggro_role_id = rid
                        m.threat.setdefault(rid, 1.0)
                        if not engaged:
                            m.next_attack_at = max(m.next_attack_at, now + 0.9)
                            m.next_patrol_at = min(m.next_patrol_at, now + 0.3)
                        return

    def add_threat(self, sprite_id: int, role_id: int, amount: float = 1.0) -> None:
        """Damage adds hate; target selection reads this table."""
        with self._lock:
            m = self._find_locked(sprite_id)
            if m is None or not m.alive:
                return
            rid = int(role_id)
            m.threat[rid] = m.threat.get(rid, 0.0) + max(0.0, float(amount))

    def positions(self, scene_id: int) -> list[tuple[int, int]]:
        """当前场景所有存活怪物的坐标，供 NPC 生成时避让。"""
        with self._lock:
            return [
                (int(m.x), int(m.y))
                for m in self._scenes.get(int(scene_id), ())
                if m.alive
            ]

    def clear_aggro_for(self, role_id: int) -> None:
        rid = int(role_id)
        now = self._clock()
        with self._lock:
            for monsters in self._scenes.values():
                for m in monsters:
                    if m.aggro_role_id == rid:
                        m.aggro_role_id = None
                    m.threat.pop(rid, None)
                    # 死亡/复活/跨图时立刻解除接战冷却，下一帧就能走回出生点，
                    # 否则残留的 next_attack_at 会让怪贴着复活点继续挥刀。
                    m.next_attack_at = max(m.next_attack_at, now + 0.9)
                    m.next_patrol_at = min(m.next_patrol_at, now)

    def release_near(
        self,
        scene_id: int,
        x: int,
        y: int,
        radius: float = 260.0,
        scenes=None,
    ) -> list[Monster]:
        """复活/传送后把落点附近的怪从接战状态踢回巡逻态。

        原地复活时只清仇恨不够：怪仍站在玩家身边，保护期一过立刻重新仇恨，
        形成「复活→被围殴→再死」的死循环。这里同时把 home 距离内的怪标记成
        立即回位（step_ai 下一帧分步走回，不会瞬移）。

        返回被移出免战半径的怪，调用方需要广播 Cmd 133 让客户端同步位置。
        """
        now = self._clock()
        r2 = float(radius) ** 2
        moved: list[Monster] = []
        with self._lock:
            for m in self._scenes.get(int(scene_id), ()):
                if not m.alive:
                    continue
                dx = m.x - int(x)
                dy = m.y - int(y)
                if dx * dx + dy * dy > r2:
                    continue
                m.aggro_role_id = None
                m.threat.clear()
                m.next_attack_at = max(m.next_attack_at, now + 0.9)
                m.next_patrol_at = min(m.next_patrol_at, now)
                # 免战窗口比客户端 10 秒保护期多 3 秒，避免边界上刚好卡帧。
                m.passive_until = now + 13.0
                # 把怪推开到免战半径之外：仍留在脚下的话，玩家一停手就会
                # 在保护期结束后重新被锁。沿「玩家→怪」方向退，怪正好压
                # 在落点上时沿它回 home 的方向退，避免零向量。
                dist = math.hypot(dx, dy)
                if dist < 1.0:
                    hx, hy = m.home_x - m.x, m.home_y - m.y
                    hd = math.hypot(hx, hy)
                    ux, uy = (hx / hd, hy / hd) if hd >= 1.0 else (1.0, 0.0)
                else:
                    ux, uy = dx / dist, dy / dist
                target = float(radius) + 60.0
                nx = int(round(int(x) + ux * target))
                ny = int(round(int(y) + uy * target))
                nx = max(1, min(1999, nx))
                ny = max(1, min(1999, ny))
                if scenes is not None and not scenes.is_walkable(
                    int(scene_id), nx, ny, margin=0
                ):
                    nx, ny = scenes.nearest_walkable(
                        int(scene_id), nx, ny, margin=1
                    )
                # 推开的终点也不能落进安全区，否则怪会在村口来回抖动
                nx, ny = self._push_out_of_safe_zone(int(scene_id), nx, ny)
                if (int(nx), int(ny)) != (m.x, m.y):
                    m.x, m.y = int(nx), int(ny)
                    moved.append(m)
        return moved

    @staticmethod
    def _in_safe_zone(scene_id: int, x: float, y: float, margin: float = 0.0) -> bool:
        zone = SAFE_ZONES.get(int(scene_id))
        if zone is None:
            return False
        zx, zy, radius = zone
        return math.hypot(float(x) - zx, float(y) - zy) <= radius + margin

    @staticmethod
    def _push_out_of_safe_zone(scene_id: int, x: int, y: int) -> tuple[int, int]:
        """把落在安全区内的刷怪点沿圆心方向推到区外，保留原来的方位。"""
        zone = SAFE_ZONES.get(int(scene_id))
        if zone is None:
            return int(x), int(y)
        zx, zy, radius = zone
        dx, dy = float(x) - zx, float(y) - zy
        dist = math.hypot(dx, dy)
        if dist > radius:
            return int(x), int(y)
        if dist < 1.0:
            dx, dy, dist = 1.0, 0.0, 1.0
        target = radius + 40.0
        return (
            max(1, min(1999, int(round(zx + dx / dist * target)))),
            max(1, min(1999, int(round(zy + dy / dist * target)))),
        )

    @staticmethod
    def _line_clear(scenes, scene_id: int, x0: int, y0: int, x1: int, y1: int) -> bool:
        """怪物与玩家之间是否有可走通的直线。

        旧索敌只比距离，隔墙/隔水也会建立仇恨，怪贴着障碍物原地抖动。
        采样步长取 8px：28px 会跨过窄墙/窄水道，出现「隔墙照样仇恨」。
        端点本身允许不可走（玩家可能站在门/水边）。
        """
        if scenes is None:
            return True
        dx, dy = float(x1) - float(x0), float(y1) - float(y0)
        dist = math.hypot(dx, dy)
        if dist < 1.0:
            return True
        steps = max(1, int(dist // 8.0))
        for i in range(1, steps):
            t = i / steps
            sx = int(round(x0 + dx * t))
            sy = int(round(y0 + dy * t))
            try:
                if not scenes.is_walkable(int(scene_id), sx, sy, margin=0):
                    return False
            except (AttributeError, TypeError):
                return True
        return True

    @staticmethod
    def _dir_between(x0: int, y0: int, x1: int, y1: int) -> int:
        dx, dy = x1 - x0, y1 - y0
        if abs(dx) >= abs(dy):
            return 1 if dx >= 0 else 3
        return 2 if dy >= 0 else 0

    def step_ai(
        self,
        players_by_scene: dict[int, dict[int, tuple[int, int]]],
        scenes=None,
        protected: set[int] | None = None,
    ) -> list[dict]:
        """推进野怪巡逻、仇恨追击、反击与脱战回位，返回待广播事件列表。"""
        now = self._clock()
        events: list[dict] = []
        # 复活保护期内的玩家仍保留仇恨（不脱战回血），但怪物不索敌、不反击。
        protected = protected or set()
        with self._lock:
            # 以已加载怪物场景为准，而不是以“有没有玩家”为准：
            # 玩家跨图/下线后场景仍需推进脱战归位与回血，否则残血怪会一直留在原地。
            for scene_id, monsters in self._scenes.items():
                if not monsters:
                    continue
                players = players_by_scene.get(int(scene_id)) or {}
                for m in monsters:
                    if not m.alive:
                        continue
                    if m.aggro_role_id is not None:
                        # decay hate and re-pick the highest-threat player in leash
                        for rid in list(m.threat):
                            m.threat[rid] *= 0.995
                        target = None
                        # 只允许真正造成过伤害（threat > 0）的玩家接管仇恨，
                        # 否则路过的无仇恨玩家会把怪从原目标身上"抢走"。
                        best_threat = 0.0
                        for rid, ppos in players.items():
                            dd = math.hypot(ppos[0] - m.x, ppos[1] - m.y)
                            if dd > m.leash_range:
                                continue
                            tv = m.threat.get(rid, 0.0)
                            if tv <= 0.0:
                                continue
                            if tv > best_threat:
                                best_threat = tv
                                target = rid
                        if target is not None:
                            m.aggro_role_id = target
                        pos = players.get(m.aggro_role_id)
                        dist = math.hypot(pos[0] - m.x, pos[1] - m.y) if pos else 9999.0
                        home_dist = math.hypot(m.x - m.home_x, m.y - m.home_y)
                        leash = min(float(m.leash_range), 180.0)
                        eff_attack_range = min(float(m.attack_range), 56.0)
                        in_safe = bool(pos) and self._in_safe_zone(scene_id, pos[0], pos[1])
                        if target is None or pos is None or in_safe or dist > leash or home_dist > leash:
                            # 目标死亡/跨图/进安全区/跑出拴绳：清仇恨，下一帧分步走回并回血。
                            m.aggro_role_id = None
                            m.threat.clear()
                            m.next_attack_at = 0.0
                            continue
                        px, py = pos
                        d = self._dir_between(m.x, m.y, px, py)
                        # 停在贴身攻击距离内，避免隔空出刀；本 tick 移动时不立即同帧攻击，
                        # 等客户端平滑走到位后再判定攻击，防止画面里怪还在远处却掉血。
                        stop_dist = max(24.0, min(36.0, eff_attack_range * 0.72))
                        moved_this_tick = False
                        if dist > stop_dist and now >= m.next_patrol_at:
                            step = min(40.0, max(18.0, dist - stop_dist))
                            nx = int(round(m.x + (px - m.x) * step / dist))
                            ny = int(round(m.y + (py - m.y) * step / dist))
                            m.next_patrol_at = now + 0.75
                            if (
                                (nx, ny) != (m.x, m.y)
                                and not self._in_safe_zone(scene_id, nx, ny, margin=4)
                                and (scenes is None or (
                                    scenes.is_walkable(scene_id, nx, ny, margin=0)
                                    and self._line_clear(scenes, scene_id, m.x, m.y, nx, ny)
                                ))
                            ):
                                m.x, m.y = nx, ny
                                moved_this_tick = True
                                events.append({
                                    "kind": "move", "monster": m,
                                    "x": nx, "y": ny, "dir": d,
                                })
                        dist = math.hypot(px - m.x, py - m.y)
                        if (
                            not moved_this_tick
                            and dist <= eff_attack_range
                            and now >= m.next_attack_at
                            and m.aggro_role_id not in protected
                            and not self._in_safe_zone(scene_id, px, py)
                            and self._line_clear(scenes, scene_id, m.x, m.y, px, py)
                        ):
                            m.next_attack_at = now + 1.8
                            events.append({
                                "kind": "attack",
                                "monster": m,
                                "role_id": m.aggro_role_id,
                                "dir": d,
                            })
                    else:
                        # 仇恨被清掉（玩家死亡 / 跨图）后，怪必须自己走回出生点并回血。
                        # 旧逻辑直接进入随机巡逻，可能一步瞬移回 home，且残血永远不回满。
                        home_dist = math.hypot(m.x - m.home_x, m.y - m.home_y)
                        if m.hp < m.max_hp or home_dist > 12.0:
                            if now >= m.next_patrol_at:
                                if home_dist > 12.0:
                                    step = min(48.0, max(20.0, home_dist))
                                    nx = int(round(m.x + (m.home_x - m.x) * step / home_dist))
                                    ny = int(round(m.y + (m.home_y - m.y) * step / home_dist))
                                    if scenes is not None and not scenes.is_walkable(
                                        scene_id, nx, ny, margin=0
                                    ):
                                        nx, ny = scenes.nearest_walkable(
                                            scene_id, nx, ny, margin=1
                                        )
                                    d = self._dir_between(m.x, m.y, nx, ny)
                                    if (nx, ny) != (m.x, m.y):
                                        m.x, m.y = nx, ny
                                        events.append({
                                            "kind": "move", "monster": m,
                                            "x": nx, "y": ny, "dir": d,
                                        })
                                    m.next_patrol_at = now + 0.9
                                else:
                                    m.x, m.y = m.home_x, m.home_y
                                    if m.hp < m.max_hp:
                                        m.hp = m.max_hp
                                        events.append({"kind": "heal", "monster": m})
                                    m.next_patrol_at = now + 3.0
                            continue
                        # 空场景只做归位/回血，不巡逻也不索敌，避免无人时产生无意义广播。
                        if not players:
                            continue
                        # 主动索敌仅在 active_aggro=True 时启用；默认关闭，
                        # 怪物保持被动，仅在受击建立仇恨（set_aggro / add_threat）后追击反击。
                        if self.active_aggro and m.aggro_range > 0 and now >= m.passive_until:
                            victim = None
                            victim_dist = m.aggro_range
                            for rid, ppos in players.items():
                                if rid in protected:
                                    continue
                                # 安全区内的玩家不拉仇恨：新手站在村里挂机不该被
                                # 追到村口的怪锁定（1001 复活点就在安全区内）。
                                if self._in_safe_zone(scene_id, ppos[0], ppos[1]):
                                    continue
                                dd = math.hypot(ppos[0] - m.x, ppos[1] - m.y)
                                if dd <= victim_dist:
                                    # 隔墙/隔水不建立仇恨：否则怪会对着障碍物原地追击。
                                    if not self._line_clear(
                                        scenes, scene_id, m.x, m.y, ppos[0], ppos[1]
                                    ):
                                        continue
                                    victim_dist = dd
                                    victim = rid
                            if victim is not None:
                                m.aggro_role_id = int(victim)
                                m.threat[int(victim)] = m.threat.get(int(victim), 0.0) + 1.0
                                m.next_attack_at = max(m.next_attack_at, now + 0.9)
                                m.next_patrol_at = min(m.next_patrol_at, now + 0.3)
                                continue
                        if now >= m.next_patrol_at:
                            m.next_patrol_at = now + random.uniform(3.5, 6.0)
                            for _ in range(6):
                                nx = max(20, min(1980, m.home_x + random.randint(-75, 75)))
                                ny = max(20, min(1980, m.home_y + random.randint(-75, 75)))
                                if math.hypot(nx - m.x, ny - m.y) < 20.0:
                                    continue
                                if self._in_safe_zone(scene_id, nx, ny, margin=4):
                                    continue
                                if scenes is not None and not scenes.is_walkable(scene_id, nx, ny, margin=1):
                                    continue
                                d = self._dir_between(m.x, m.y, nx, ny)
                                m.x, m.y = nx, ny
                                events.append({
                                    "kind": "move", "monster": m,
                                    "x": nx, "y": ny, "dir": d,
                                })
                                break
        return events

    # ---------- respawn ----------

    def collect_respawns(self) -> list[Monster]:
        now = self._clock()
        revived: list[Monster] = []
        with self._lock:
            for monsters in self._scenes.values():
                for m in monsters:
                    if not m.alive and m.respawn_at <= now:
                        m.alive = True
                        m.hp = m.max_hp
                        m.x, m.y = m.home_x, m.home_y
                        m.aggro_role_id = None
                        m.next_attack_at = 0.0
                        m.respawn_at = 0.0
                        m.next_patrol_at = now + 2.5
                        revived.append(m)
        return revived

    def respawn_scene(self, scene_id: int) -> list[Monster]:
        """GM「一键刷怪」：立即复活指定场景内全部死亡怪物，回到出生点满血。"""
        now = self._clock()
        revived: list[Monster] = []
        with self._lock:
            for m in self._scenes.get(int(scene_id), ()):
                if m.alive:
                    continue
                m.alive = True
                m.hp = m.max_hp
                m.x, m.y = m.home_x, m.home_y
                m.aggro_role_id = None
                m.threat.clear()
                m.next_attack_at = 0.0
                m.respawn_at = 0.0
                m.next_patrol_at = now + 2.5
                revived.append(m)
        return revived

    def reset(self) -> None:
        with self._lock:
            self._scenes.clear()


# ---------------- Role / 场景序列化 ----------------

from zjh.constants import (
    BODY_OBJ,
    BODY_OUTFITS,
    BODY_WEAPON_IDX,
    DEFAULT_FEMALE_OBJ_ID,
    DEFAULT_MAP_NAME,
    DEFAULT_OBJ_ID,
    DEFAULT_SCENE_ID,
    FACE_FEMALE,
    FACE_MALE,
    HAIR_FEMALE,
    HAIR_MALE,
    IMG_SLOT_COUNT,
    JOBS,
    OUTFIT_IMAGEPOS_MAPPING,
    PROPS,
    SPEED,
    ATTACK_SPEED,
    normalized_weapon_sub_type,
    player_obj_id,
    weapon_type_for,
    COMMON_CD,
    body_index,
    looks_for,
)
from zjh.inventory import item_image, write_goods
from core.buffer import Writer
from zjh.static_conf import load as _load_static

_SKILLS = _load_static("skills.json")


def next_exp(grade: int) -> int:
    return max(100, int(grade) * int(grade) * 100)


def _slot_images(
    hair_img: int,
    face_img: int,
    job: int = 0,
    sex: int = 0,
    include_weapon: bool = True,
    equip: dict[int, dict] | None = None,
) -> list[int]:
    ids = [-1] * IMG_SLOT_COUNT
    chest, leg, foot, weapon, wrist = BODY_OUTFITS[body_index(job, sex)]
    ids[0] = hair_img
    ids[1] = chest
    ids[2] = leg
    ids[3] = foot
    if include_weapon and weapon >= 0:
        ids[4] = weapon
    if wrist >= 0:
        ids[8] = wrist
    ids[11] = face_img
    if equip:
        for eq_slot, item in equip.items():
            if not item:
                continue
            # item_image 会回查 items.json：老存档行内没有 image，只改配置不够。
            img_id = item_image(item)
            if img_id < 0:
                continue
            slot_idx = int(eq_slot)
            if 0 <= slot_idx < len(OUTFIT_IMAGEPOS_MAPPING):
                mapped = OUTFIT_IMAGEPOS_MAPPING[slot_idx]
                if 0 <= mapped < IMG_SLOT_COUNT and mapped not in (5, 6):
                    ids[mapped] = img_id
    return ids


def sprite_obj_id(job: int, sex: int, weapon_type: int) -> int:
    """与客户端 GUser.changeObject 同源取模型 id（GameWorld/PlayerObj 表）。

    客户端 col = weaponType + 1（空手 weaponType = -1 落 col 0）：
      - col 1 / col 2 才有武器子层 150，手上才会画 imageList[4]；
      - col 0（117/116）是空手模型，只有身体子层 149。
    服务端以前固定下 117，空手看着没问题，但穿武器后模型层不存在，
    剑就被吞掉；这里按 weaponType 取同一列，与客户端计算结果保持一致。
    该职业没有这一列时退回 BODY_OBJ，避免下发 -1 让整只 sprite 隐身。
    """
    wt = int(weapon_type) & 0xFF
    # 协议里 0xFF 表示空手；PlayerObj 表的空手列是 col 0（weaponType = -1）。
    obj = player_obj_id(job, sex, -1 if wt == 0xFF else wt)
    if obj >= 0:
        return obj
    return int(BODY_OBJ[body_index(job, sex)])


def _weapon_type_of(job: int, sex: int, equip: dict[int, dict] | None) -> int:
    """已穿 slot4 的客户端武器列；空手返回 0xFF（落空手列）。"""
    item = (equip or {}).get(4)
    if not item:
        return 0xFF
    return weapon_type_for(job, sex, int(item.get("sub_type", 0)))


def write_anim(w: Writer, job: int, sex: int, hair_img: int, face_img: int) -> None:
    """MiniPlayer.readAnim（MiniPlayer.java:83-90）."""
    idx = body_index(job, sex)
    w.i16(BODY_OBJ[idx])
    w.u8(BODY_WEAPON_IDX[idx])
    w.u8(IMG_SLOT_COUNT)
    for img in _slot_images(hair_img, face_img, job=job, sex=sex, include_weapon=True):
        w.i16(img)


def write_role_info(w: Writer, role, map_name: str = DEFAULT_MAP_NAME) -> None:
    """RoleLogin.readRoleInfo（RoleLogin.java:1286-1298）."""
    job = int(role["job"])
    sex = int(role["sex"])
    hair_img, face_img = looks_for(
        job, sex, int(role["hair_id"]), int(role["face_id"])
    )
    w.i32(int(role["role_id"]))
    w.string(map_name)
    w.string(str(role["name"]))
    w.u8(job)
    w.u8(sex)
    w.i16(int(role["grade"]))
    w.u8(1)                       # supportChangeImage = true
    write_anim(w, job, sex, hair_img, face_img)
    w.u8(0)                       # is_roll_name_illegal = false


def _default_looks(job: int, sex: int):
    hair = HAIR_FEMALE if sex else HAIR_MALE
    face = FACE_FEMALE if sex else FACE_MALE
    return hair, face


def create_template_payload() -> bytes:
    """Cmd 18 建角模板（RoleLogin.java:1233-1284, 1440-1456）."""
    w = Writer()
    w.u8(1)                       # ok
    w.u8(JOBS)
    for job in range(JOBS):
        w.u8(1)                   # supportChangeImage = true
        for sex in (0, 1):
            hair, face = _default_looks(job, sex)
            write_anim(w, job, sex, hair[0][1], face[0][1])
    w.u8(0)                       # defaultOccupation
    for group in (HAIR_MALE, HAIR_FEMALE, FACE_MALE, FACE_FEMALE):
        w.u8(len(group))
        for data_id, img_id, name in group:
            w.i16(data_id)
            w.i16(img_id)
            w.string(name)
    w.string("无名侠客")           # defaultRandomName
    return w.data()


def join_game_payload(role, map_name: str = DEFAULT_MAP_NAME,
                      equip: dict[int, dict] | None = None) -> bytes:
    """Cmd 7 JOIN_GAME_RSP_MESSAGE（GameWorld.java:3237-3362）."""
    w = Writer()
    equip = equip or {}
    job = int(role["job"])
    sex = int(role["sex"])
    idx = body_index(job, sex)
    hp = int(role["hp"])
    mp = int(role["mp"])
    max_hp = int(role["max_hp"])
    max_mp = int(role["max_mp"])
    grade = int(role["grade"])
    exp = int(role["exp"])
    # 登录时客户端 getFitObject() 仍会按 PlayerObj 表自己算一遍模型，
    # 这里下同一列：空手 = 117/116（无武器层），持械 = 该武器列（含子层 150）。
    login_weapon_type = _weapon_type_of(job, sex, equip)

    w.u8(0)                       # result = 0
    w.u8(job)
    w.u8(sex)
    w.i16(sprite_obj_id(job, sex, login_weapon_type))
    w.string(str(role["name"]))
    w.string("")                  # title
    w.i32(0)                      # clanId
    w.i32(0)                      # gangId
    w.string("")                  # gangNickName
    w.i32(hp)
    w.i32(mp)
    w.i32(-1)                     # petId = 无宠
    # readSpriteUpdateProperty(user, 3)
    w.i32(max_hp)
    w.i32(max_mp)
    w.u8(SPEED)
    w.u8(ATTACK_SPEED)
    w.u8(0)                       # doubleExpFlag
    w.u8(COMMON_CD)
    w.i64(0)                      # xiuWei
    w.i64(0)                      # maxXiuWei
    w.i64(0)                      # danTian
    w.u8(grade)
    # verifyGuide()（GameWorld.java:10483-10489）：grade<=30 时必读
    #   i32 标记；标记 < 262143 再读 3 个 string。
    # 漏掉这段会让 exp/nextExp/money/装备槽整体错位，装备 boolean 误判为 1，
    # 客户端在 setRoleOutfit 里对 null 调 getGearScore() 抛 NPE。
    if grade <= 30:
        w.i32(0)
        w.string("")
        w.string("")
        w.string("")
    w.i64(exp)
    w.i64(next_exp(grade))
    w.i64(int(role["money"]))
    # 装备槽 0..20（GameWorld.java:3316-3328）：
    #   bool present + byte binded + RoleGoods + [slot4] byte weaponType
    #   + readOutfitSpecialEffectDataList count
    for slot in range(21):
        item = equip.get(slot)
        if not item:
            w.u8(0)
            continue
        weapon_byte = 0
        if slot == 4:
            sub = int(item.get("sub_type", 0))
            # 客户端 getFitObject 直接用 RoleOutfit.getSubTypeHigh() 取模型，
            # 高 4 位落在本职业 -1 列时人物整只隐身，这里下发前先收敛。
            weapon_byte = weapon_type_for(job, sex, sub) & 0xFF
            item = dict(item)
            item["sub_type"] = normalized_weapon_sub_type(job, sex, sub)
        w.u8(1)
        w.u8(int(item.get("binded", 0)) & 0xFF)
        write_goods(w, item)
        if slot == 4:
            w.u8(weapon_byte)     # weaponTyte：客户端只存字段，不参与模型
        w.u8(0)                   # 装备特效组数
    w.u8(1)                       # outlineFlag = 1（支持换装），客户端按 PlayerObj 表取模型
    # 槽 0=头发、槽 11=脸（RoleLogin.setHairFace, RoleLogin.java:1330-1340）；
    # 不发这批 imgId 时客户端只画 obj 白模，就是"裸体"。
    hair_img, face_img = looks_for(job, sex, int(role["hair_id"]), int(role["face_id"]))
    imgs = _slot_images(hair_img, face_img, job=job, sex=sex, include_weapon=False, equip=equip)
    w.u8(len(imgs))
    for img in imgs:
        w.i16(img)
    w.u8(0)                       # fateSlotCount
    w.string("")                  # overrideChannels
    w.string("")                  # overrideWapGotoUrl
    # isHideHeld：客户端登录时直接灌进 GUser；必须读角色当前状态，
    # 否则隐藏头盔后重登又变回显示（Cmd 439 已落库）。
    try:
        hide_helmet = int(role["hide_helmet"])
    except (KeyError, IndexError, TypeError, ValueError):
        hide_helmet = 0
    w.u8(1 if hide_helmet else 0)
    return w.data()


def join_error_payload(code: int) -> bytes:
    """Cmd 7 失败分支：result 非 0 时客户端只读 result（GameWorld.java:3237-3263）."""
    return bytes([code & 0xFF])


def init_constant_payload() -> bytes:
    """Cmd 609 INIT_GAME_CONSTANT（GameWorld.java:8772-8788）."""
    w = Writer()
    w.u8(10)                      # boundariesNormal
    w.u8(0)                       # boundariesCobolli
    w.u16(len(PROPS))
    for prop_id, fmt, size_type in PROPS:
        w.u16(3)
        w.u8(prop_id)
        w.u8(fmt)
        w.u8(size_type)
    # 客户端 QuickStarManager.drawMenuOrAlert 用 alertTitle 做面板标题并据此
    # 计算正文起始行；空串会把正文顶出面板，表现为「点小柔返回空值」。
    w.string("江湖小柔")          # starAlertTitle
    w.string("小柔提示")          # starTitle
    return w.data()


def system_set_payload() -> bytes:
    """Cmd 2 SYSTEM_SET_MESSAGE（GameWorld.java:7838-7854）."""
    return b"\x00"


def skills_for_job(job: int | None = None) -> list[dict]:
    """返回指定门派的技能列表（缺省回退 learned）."""
    by_job = _SKILLS.get("by_job") or {}
    return list((by_job.get(str(int(job))) if job is not None else None) or _SKILLS.get("learned") or [])


def skill_payload(job: int | None = None, skill_levels: dict[int, int] | None = None) -> bytes:
    """Cmd 27 ROLE_SKILL_MESSAGE (GameWorld.java:7054-7060).

    按角色门派 job（0–5）下发专属武功技能；未传或越界时回退到 learned。
    """
    atk = _SKILLS["normal_attack"]
    learned = skills_for_job(job)
    w = Writer()
    w.u8(1 + len(learned))             # skill count：普攻 1 + 已学技能
    w.u8(1)                            # getBoolean() = true: normal attack part
    w.i16(int(atk["id"]))              # normalAttackSkillId
    w.i16(int(atk["hit_distance"]))    # normalAttackHitDistance
    w.u8(1)                            # weapon group count
    w.u8(int(atk["find"]))             # normalAttackFind[0]
    w.u8(int(atk["effect_type"]))      # RoleSkillEffectData leading byte
    # RoleSkillEffectData(type=0).init：先读 1 字节，再读 5 个 effect 列表。
    # 普攻必须给 typeAttack 一条 (actionId, objId=-1)，否则客户端
    # normalAttackAction0[b].typeAttack == null，heroAttack 完全不出手。
    action_id = int(atk.get("action_id", 9)) & 0xFF
    w.u8(0)                            # typeCast 0 条
    w.u8(1)                            # typeAttack 1 条
    w.u8(action_id)                    # skillActionId = 9
    w.i16(int(atk.get("attack_obj_id", -1)))  # skillActionObjectDataId = -1
    w.u8(0)                            # typeBeattack 0 条
    w.u8(0)                            # typeTarget 0 条
    w.u8(0)                            # typeBuff 0 条
    for skill in learned:
        weapons = skill.get("weapons") or []
        w.u8(0)                                    # getBoolean() = false
        w.i16(int(skill["id"]))                    # id
        w.string(str(skill["name"]))               # name
        w.u8(int(skill.get("max_level", 10)) & 0xFF)
        w.u8(int(skill.get("limit_level", 1)) & 0xFF)
        w.u8(int(skill.get("action_type", 0)) & 0xFF)
        cur_lvl = int((skill_levels or {}).get(int(skill["id"]), skill.get("level", 1)))
        w.u8(cur_lvl & 0xFF)
        w.i16(int(skill["icon"]))                  # iconId
        w.u8(len(weapons) & 0xFF)                  # 武器限制数
        for weapon in weapons:
            w.u8(int(weapon) & 0xFF)
    return w.data()


def _skill_by_id(skill_id: int) -> dict | None:
    sid = int(skill_id)
    for skill in _SKILLS.get("learned") or []:
        if int(skill.get("id", -1)) == sid:
            return skill
    for group in (_SKILLS.get("by_job") or {}).values():
        for skill in group or []:
            if int(skill.get("id", -1)) == sid:
                return skill
    # 原服 54 技能逐级表（by_job_live）：客户端发的是 1001-1609 段 id
    for group in (_SKILLS.get("by_job_live") or {}).values():
        for skill in group or []:
            if int(skill.get("id", -1)) == sid:
                return skill
    return None


def _write_skill_stats(w: Writer, skill: dict | None) -> None:
    """写「范围/吟唱/冷却/内力/生命 + 效果行」。

    GameWorld.processSkillDetail 先读 range(byte)，再读吟唱(byte)、冷却(short/10)、
    内力(short)、生命(short)，最后是效果行数 + 每行 string；顺序错一个字节
    就会把后面的「下一等级」块读成乱码。首块与下一等级块共用这段。
    """
    skill = skill or {}
    w.u8(int(skill.get("range", 0)) & 0xFF)     # 尺
    w.u8(int(skill.get("cast", 0)) & 0xFF)      # 0.1 秒
    w.i16(int(skill.get("cd", 0)))              # 0.1 秒
    w.i16(int(skill.get("mp", 0)))              # 内力消耗
    w.i16(int(skill.get("hp", 0)))              # 生命消耗
    effects = skill.get("effects") or []
    w.u8(len(effects) & 0xFF)
    for line in effects:
        w.string(str(line))


def skill_detail_payload(skill_id: int, sub: int = 0) -> bytes:
    """Cmd 129 ROLE_SKILL_DETAILS_MESSAGE（GameWorld.processSkillDetail 12308）.

    客户端先读 status：1 才进 processSkillDetail，否则提示「没有详细信息」并
    关掉加载态。未知 skillId 也必须回 status=1 的兜底包，否则技能详情一直转圈。
    sub 用于 NPC 技能列表（dialog 117），当前只影响下一等级的「需要等级」判断，
    服务端按同一份配置回包即可。
    """
    skill = _skill_by_id(skill_id)
    w = Writer()
    w.u8(1)                                     # status: 有详情
    if skill is None:
        w.u8(0)                                 # type = 主动
        w.string("未知技能")
        w.u8(1)                                 # 当前等级
        w.u8(0)                                 # 武器数
        w.u8(0); w.u8(0)                        # 范围 / 吟唱
        w.i16(0); w.i16(0); w.i16(0)            # 冷却 / 内力 / 生命
        w.u8(0)                                 # 效果行数
        w.u8(0)                                 # 无下一等级
        return w.data()

    # by_job_live 的技能带 levels[9]，sub=1..9 表示查看该等级视图；
    # 老配置走原来的单级逻辑，两种技能共用同一段回包结构。
    levels = skill.get("levels") or []
    if levels:
        idx = sub - 1 if 1 <= sub <= len(levels) else 0
        cur = levels[idx]
        level = int(cur.get("level", idx + 1))
        max_level = max(level, int(skill.get("max_level", len(levels))))
        stats = {**skill, **{k: cur.get(k, skill.get(k, 0))
                             for k in ("range", "cast", "cd", "mp", "hp", "effects")}}
        desc = (cur.get("effects") or [skill.get("desc", "")])[0]
        next_stats = levels[idx + 1] if idx + 1 < len(levels) else None
    else:
        level = max(1, int(skill.get("level", 1)))
        max_level = max(level, int(skill.get("max_level", level)))
        stats = skill
        desc = str(skill.get("desc", ""))
        next_stats = None
    w.u8(int(skill.get("type", 0)) & 0xFF)      # 0 主动 / 1 被动
    w.string(str(desc))
    weapons = skill.get("weapons") or []
    w.u8(level & 0xFF)                          # 当前等级
    w.u8(len(weapons) & 0xFF)                   # 武器限制数
    for weapon in weapons:
        w.u8(int(weapon) & 0xFF)
    _write_skill_stats(w, stats)

    # by_job_live：下一级直接取 levels[idx+1]，与当前级同构
    if next_stats is not None:
        w.u8(int(next_stats.get("level", level + 1)) & 0xFF)
        w.u8((level * 2 + int(skill.get("limit_level", 1))) & 0xFF)
        _write_skill_stats(w, {**skill, **{k: next_stats.get(k, skill.get(k, 0))
                                           for k in ("range", "cast", "cd", "mp", "hp", "effects")}})
        return w.data()

    # 下一等级块：客户端只读一层（readBuffer），字段与首块同构。
    # 没有配置 next_level 时按 等级+1 合成，需要等级沿用客户端公式
    # level*2 + limitLevel；已满级则回 0 表示没有下一级。
    nxt = skill.get("next_level")
    if level >= max_level:
        w.u8(0)
        return w.data()
    if isinstance(nxt, dict):
        nxt_level = int(nxt.get("level", level + 1))
        w.u8(nxt_level & 0xFF)
        need = int(nxt.get("need_level", level * 2 + int(skill.get("limit_level", 1))))
        w.u8(need & 0xFF)
        _write_skill_stats(w, {**skill, **nxt})
    else:
        nxt_level = level + 1
        w.u8(nxt_level & 0xFF)
        w.u8((level * 2 + int(skill.get("limit_level", 1))) & 0xFF)
        _write_skill_stats(w, skill)
    return w.data()


def keymap_payload(overrides: dict | None = None) -> bytes:
    """Cmd 33 ROLE_KEYMAP_MESSAGE (GameWorld.java:6829-6836).

    Values come from server/config/skills.json ("keymap"). Slot 5 is the first
    visible quick bar slot: getQuickuseStart() = 5 when quickUse_Skill_Misc is
    true (GameWorld.java:11024-11026, 466). readRoleQuickAction type=2
    (GameWorld.java:9439-9524) needs the exact field order below.
    """
    if overrides:
        # 登录时回放玩家保存过的自定义快捷栏；客户端 Cmd 33 支持一次下发多格。
        from game.handlers.quick_use import _action_payload

        slots: dict[int, tuple[int, int]] = {}
        for raw_slot, raw in overrides.items():
            try:
                slot = int(raw_slot)
                action_type = int(raw.get("type", -1))
                skill_id = int(raw.get("id", -1))
            except (TypeError, ValueError, AttributeError):
                continue
            # 客户端 QuickAction[23]（GameWorld.java:467），槽位 0..22 都合法；
            # 旧实现只回放 0..11，玩家在 12..22 设的自定义攻击一重登就消失。
            if 0 <= slot <= 22:
                slots[slot] = (action_type, skill_id)
        default_slot = int(_SKILLS["keymap"]["slot"])
        slots.setdefault(default_slot, (int(_SKILLS["keymap"]["type"]), int(_SKILLS["keymap"]["id"])))
        w = Writer()
        w.u8(len(slots))
        for slot in sorted(slots):
            action_type, skill_id = slots[slot]
            w.raw(_action_payload(slot, action_type, skill_id))
        return w.data()

    from game.handlers.quick_use import _action_payload

    km = _SKILLS["keymap"]
    w = Writer()
    # 默认普攻槽直接复用 Cmd 34 的组装逻辑，避免两处字段/特效数据漂移。
    w.u8(1)                                      # one slot
    w.raw(_action_payload(int(km["slot"]), int(km["type"]), int(km["id"])))
    return w.data()


def empty_bag_payload(max_slots: int = 20) -> bytes:
    w = Writer()
    w.u8(max_slots)
    w.u8(0)
    return w.data()


def quest_list_payload() -> bytes:
    """Cmd 125（GameWorld.java:6930-6944）."""
    w = Writer()
    w.u8(0)
    w.u8(0)
    w.u8(20)
    w.u8(0)
    return w.data()


def scene_payload(scene_id: int = DEFAULT_SCENE_ID, name: str = DEFAULT_MAP_NAME,
                  tips: str = "", resources=None) -> bytes:
    """Cmd 32 ROLE_ENTERSCENE_MESSAGE（GameWorld.java:6718-6748）.

    末尾不是普通字段，而是 processUpdateSceneResourceList 的资源清单：
        u8 count, count * (u8 type, i16 id, i16 version)
    count=0 时客户端立即 initScene()，之后才异步补场景文件，导致
    GScene.init 读到的是上一张图的 scn（地面/NPC/怪全是旧图）。
    默认把本场景 scn (type=2) 列进去：客户端已有该文件时 state=3，
    不触发请求，等价旧行为；缺文件时等 Cmd 11 回包后再 initScene。
    """
    if resources is None:
        resources = ((2, int(scene_id)),)
    w = Writer()
    w.u8(1)                       # isNewScene
    w.i16(int(scene_id))
    w.string(name)
    w.u8(0)                       # smallMapColorIdx
    w.string(tips)
    items = [tuple(item) for item in resources]
    w.u8(len(items) & 0xFF)       # resUpdateCount
    for dtype, did in items:
        w.u8(int(dtype) & 0xFF)
        w.i16(int(did))
        w.i16(0)                  # version，客户端忽略
    return w.data()


def scene_ready_payload(x: int, y: int, dead: bool = False,
                        death_title: str = "",
                        death_menu=()) -> bytes:
    """Cmd 10 ENTERSCENE_READY_MESSAGE（GameWorld.java:6750-6799）.

    字段顺序（不可调换）：ok, isDead, [hasTitle + deathTitle], x, y,
    readRoleDeath(deathTitle + menuCount + menus)。
    旧实现把 deathTitle/count 放在 x,y 之后且不带 isDead，客户端会错位。
    """
    w = Writer()
    w.u8(1)                       # ok
    w.u8(1 if dead else 0)        # isDead
    if dead:
        w.u8(1 if death_title else 0)
        if death_title:
            w.string(str(death_title))
    w.i16(int(x))
    w.i16(int(y))
    # readRoleDeath() 无条件读：title + 菜单数
    w.string("")
    menu = list(death_menu) if dead else []
    w.u8(len(menu))
    for menu_id, label in menu:
        w.u8(int(menu_id) & 0xFF)
        w.string(str(label))
    return w.data()


# 原版 Q 版纸娃娃 NPC 单贴图精确映射（来自 APK objects.csv 1007-1049）
Q_NPC_BODY_BY_OBJ: dict[int, int] = {
    1007: 4048, 1011: 4050, 1012: 4009, 1013: 4016, 1014: 4048, 1015: 4050,
    1016: 4028, 1017: 4030, 1018: 4029, 1019: 4032, 1020: 4033, 1021: 4034,
    1022: 4062, 1024: 4063, 1025: 4064, 1026: 4065, 1028: 4069, 1029: 4070,
    1030: 4071, 1031: 4072, 1032: 4073, 1033: 4074, 1034: 4075, 1035: 4076,
    1036: 4077, 1037: 4078, 1038: 4079, 1039: 4080, 1040: 4081, 1041: 4082,
    1042: 4083, 1043: 4084, 1044: 4085, 1045: 4086, 1046: 4087, 1047: 4088,
    1049: 4089,
}


def sprite_view_npc_payload(
    sprite_id: int,
    name: str,
    x: int,
    y: int,
    obj_id: int = DEFAULT_OBJ_ID,
    hp: int = 100,
    max_hp: int | None = None,
    speed: int = 0,
    grade: int = 1,
    can_hit: int = 0,
    flag: int | list[int] | tuple[int, ...] | None = None,
    imgs: tuple[int, ...] | list[int] | None = None,
) -> bytes:
    """Cmd 132 SPRITE_VIEW_MESSAGE，仅 NPC/怪（spriteType=2, action=0）."""
    max_hp = int(hp if max_hp is None else max_hp)
    w = Writer()
    w.i32(int(sprite_id))
    w.u8(2)
    w.u8(1)                       # appearEffect = 无特效
    w.u8(0)                       # action = 出现
    w.i16(int(x))
    w.i16(int(y))
    w.u8(0)                       # autoControlType
    w.u8(0)                       # state
    # readSpriteView
    w.u8(1)                       # canSelect
    w.u8(int(can_hit) & 0xFF)     # canHit：1 -> GNPC 可被攻击
    w.u8(0)                       # relationState
    w.i32(int(hp))
    w.i32(max_hp)
    w.i32(0)                      # mp
    w.i32(0)                      # maxMp
    w.string(name)
    w.u8(0)                       # unused
    # ReadNpcFlagFuction：flagCnt + 标志位。Flag 为 null 时客户端走到跟前也不会发 120，
    # 所以 NPC 必须至少带一个标志；怪物传 None 保持无标志。
    if flag is None:
        w.u8(0)
    elif isinstance(flag, (list, tuple)):
        w.u8(len(flag))
        for fl in flag:
            w.u8(int(fl) & 0xFF)
    else:
        w.u8(1)
        w.u8(int(flag) & 0xFF)
    w.u8(0)                       # isTriggerEvent
    w.u8(speed)
    w.u8(grade)
    oid = int(obj_id)
    w.i16(oid)
    # readSpriteView1：原服 Q 版纸娃娃 NPC / 多图层 NPC / 野怪均需按槽位原样下发 imgId（含 -1 空槽）
    if imgs:
        img_list = [int(i) for i in imgs]
    elif can_hit == 0 and oid in Q_NPC_BODY_BY_OBJ:
        img_list = [Q_NPC_BODY_BY_OBJ[oid]]
    elif can_hit == 0 and 1000 <= oid < 2000:
        img_list = [4048]
    else:
        img_list = []
    w.u8(len(img_list))
    for img_id in img_list:
        w.i16(img_id)
    w.u8(0)                       # actType
    w.u8(0)                       # actionId
    w.u8(2)                       # dir
    w.u8(0xFF)                    # horse = -1（与原服 session_frames 一致，不读 horse objId）
    w.u8(0)                       # buff count
    w.u8(0)
    w.u8(0)
    w.u8(0xFF)
    return w.data()


def sprite_view_self_payload(role, x: int, y: int, equip: dict[int, dict] | None = None) -> bytes:
    """Cmd 132 自身角色（spriteType=3，GameWorld.java:8362-8440）."""
    job = int(role["job"])
    sex = int(role["sex"])
    idx = body_index(job, sex)
    hair_img, face_img = looks_for(job, sex, int(role["hair_id"]), int(role["face_id"]))
    weapon_item = (equip or {}).get(4)
    weapon_type = (
        weapon_type_for(job, sex, int(weapon_item.get("sub_type", 0)))
        if weapon_item else 0xFF
    )
    base_obj = sprite_obj_id(job, sex, weapon_type)
    w = Writer()
    w.i32(int(role["role_id"]))
    w.u8(3)                       # spriteType = 玩家
    w.u8(1)                       # appearEffect = 无特效
    w.u8(0)                       # action = 出现
    w.i16(int(x))
    w.i16(int(y))
    w.u8(0)                       # state
    # readSpriteView
    w.u8(1)                       # canSelect
    w.u8(0)                       # canHit
    w.u8(0)                       # relationState
    w.i32(int(role["hp"]))
    w.i32(int(role["max_hp"]))
    w.i32(int(role["mp"]))
    w.i32(int(role["max_mp"]))
    w.string(str(role["name"]))
    # type=3 专属：sex / job / 帮派昵称 / 速度 / 等级
    w.u8(sex)
    w.u8(job)
    w.string("")                  # gangNickName
    w.u8(SPEED)
    w.u8(int(role["grade"]))
    w.i16(base_obj)               # objDataId：男 117 / 女 116
    w.u8(1)                       # outlineFlag：bit0=1 → 客户端按 PlayerObj 表取模型
    w.u8(weapon_type)             # weaponType：无武器 0xFF 落空手列 col 0
    w.u8(0)                       # 装备特效组数
    w.u8(0)                       # 命格特效 count（readRoleGasESMessage）
    # readSpriteView1（GameWorld.java:9607-9646）
    imgs = _slot_images(hair_img, face_img, job=job, sex=sex, include_weapon=bool(weapon_item), equip=equip)
    w.u8(len(imgs))
    for img in imgs:
        w.i16(img)
    w.u8(0)                       # actType
    w.u8(0)                       # actionId
    w.u8(2)                       # dir
    w.u8(0)                       # horse flag，>=0 才会读 horseObjId
    w.i16(-1)                     # horseObjId
    w.u8(0)                       # type==3 专属：hasAnotherSprite=false
    w.u8(0)                       # buffCnt
    w.u8(0)
    w.u8(0)
    w.u8(0)                       # >=0 才会读尾部 short
    w.i16(0)
    # 称号 / 宠物
    w.u8(0)                       # hasTitle = false
    w.i32(-1)                     # petId = 无宠物
    return w.data()


def appearance_update_payload(role, equip: dict[int, dict] | None = None) -> bytes:
    """Cmd 248 SPRITE_OUTLINE_CHANGED_MESSAGE：换装后重灌纸娃娃贴图。

    客户端 processSpriteOutlineChangedMessage（GameWorld.java:7684-7704）：
        byte spriteType, int spriteId, byte weaponType, short objDataId,
        byte outlineFlag, byte 层数, 层数 × short imageId
    它对本机玩家同样生效（spriteId == user.intId 时直接取 this.user），
    是换装后不重登就能看到新武器的唯一通道：Cmd 24 只调 setWeapon()，
    不会改 imageDataList[4]。
    """
    job = int(role["job"])
    sex = int(role["sex"])
    hair_img, face_img = looks_for(job, sex, int(role["hair_id"]), int(role["face_id"]))
    weapon_item = (equip or {}).get(4)
    weapon_type = (
        weapon_type_for(job, sex, int(weapon_item.get("sub_type", 0)))
        if weapon_item else 0xFF
    )
    base_obj = sprite_obj_id(job, sex, weapon_type)
    imgs = _slot_images(
        hair_img, face_img, job=job, sex=sex,
        include_weapon=bool(weapon_item), equip=equip,
    )
    w = Writer()
    w.u8(3)                       # spriteType = 3 玩家
    w.i32(int(role["role_id"]))
    w.u8(weapon_type & 0xFF)      # 0xFF = 空手列
    w.i16(base_obj)
    w.u8(1)                       # outlineFlag：bit0=1 支持换装，outlineType=0
    w.u8(len(imgs))
    for img in imgs:
        w.i16(int(img))
    return w.data()


def equip_bonus(equip: dict | None) -> dict:
    """汇总已穿装备的攻/防/血蓝加成。

    roles.max_hp / max_mp 只存基础值，装备加成必须每次派生计算，
    不能写回库：否则反复穿脱会把 hp_bonus 累加进基础血量。
    """
    out = {"hp": 0, "mp": 0, 0: 0, 1: 0, 2: 0, 3: 0}
    for item in (equip or {}).values():
        if not isinstance(item, dict):
            continue
        for key, value in item.items():
            if not isinstance(value, (int, float)):
                continue
            if key == "hp_bonus":
                out["hp"] += int(value)
            elif key == "mp_bonus":
                out["mp"] += int(value)
            elif key == "attack":
                out[0] += int(value)
            elif key == "defense":
                out[1] += int(value)
            elif key in ("hit", "accuracy"):
                out[2] += int(value)
            elif key in ("crit", "crit_rate"):
                # crit 在 items.json 里是整数点数；crit_rate 是概率小数，
                # 不能直接加进面板，留给战斗引擎处理。
                if key == "crit":
                    out[3] += int(value)
    return out


def property_stats(role, equip: dict | None = None) -> dict[int, int]:
    grade = int(role["grade"])
    bonus = equip_bonus(equip)
    return {
        5: max(0, int(role["max_hp"]) + bonus["hp"]),
        6: max(0, int(role["max_mp"]) + bonus["mp"]),
        0: 10 + grade * 2 + bonus[0],
        1: 5 + grade + bonus[1],
        2: 3 + grade + bonus[2],
        3: 1 + grade // 5 + bonus[3],
    }


def role_property_payload(role, equip: dict | None = None) -> bytes:
    """Cmd 39 ROLE_PROPERTY_MESSAGE（GameWorld.java:6861-6909）.

    顺序必须与 Cmd 609 下发的 SPRITE_PROP_UPDATE_LIST 完全一致。
    """
    stats = property_stats(role, equip)
    w = Writer()
    for prop_id, _fmt, _size in PROPS:
        w.i32(stats.get(prop_id, 0))
    # readElmentAttr：Constants.ELEMENT_PROPERTY_TYPE.length == 3
    for idx in range(3):
        w.u8(idx)
        w.string("0")
    # unbindGoldCoin 必须读角色真实值：Cmd 178 扩容回包也是 i32（单位「个」），
    # 登录时写死 0 会让玩家扩容后重登又看到 0 金元宝。
    try:
        unbind_gold = int(role["unbind_gold"])
    except (KeyError, IndexError, TypeError, ValueError):
        unbind_gold = 0
    # goldCoin 在客户端就是「礼金」（GameScreen.java:2655 用 user.goldCoin 画HUD）。
    # 写死 0 会让登录后 HUD 礼金显示 0，礼金商店买完才跳变。
    try:
        lijin = int(role["lijin"])
    except (KeyError, IndexError, TypeError, ValueError):
        lijin = 0
    w.i32(unbind_gold)            # unbindGoldCoin
    w.i32(lijin)                  # goldCoin（礼金）
    w.i32(0)                      # skyMoney
    w.string("")                  # title
    w.string("")                  # clanName
    w.string("")                  # gangName
    w.string("")                  # PeiOu
    for _ in range(15):           # atrrbuiteStringRongYu.length
        w.string("")
    w.u8(0)                       # roleBufOn count
    w.i16(0)                      # jingLi cur
    w.i16(0)                      # jingLi max
    for _ in range(3):            # RolePropertyAddedType 3 组
        w.u8(0)
    return w.data()


def decode_move(payload: bytes) -> dict | None:
    """Cmd 133 SPRITE_MOVE_MESSAGE 请求解码（GameWorld.java:15394-15409）."""
    if len(payload) < 4:
        return None
    b0, b1, b2, b3 = payload[0], payload[1], payload[2], payload[3]
    world_x = ((b0 & 0x0F) << 8) | b1
    world_y = (((b0 >> 4) & 0x0F) << 8) | b2
    has_ts = bool(b3 & 0x10)
    timestamp = None
    if has_ts and len(payload) >= 8:
        timestamp = int.from_bytes(payload[4:8], "big", signed=True)
    return {
        "x": world_x,
        "y": world_y,
        "dir": (b3 >> 5) & 0x07,
        "action": b3 & 0x0F,
        "timestamp": timestamp,
    }


def sprite_move_payload(
    sprite_id: int,
    sprite_type: int,
    x: int,
    y: int,
    move_type: int = 0,
    dir_byte: int = 2,
) -> bytes:
    """Cmd 133 SPRITE_MOVE_MESSAGE 下行（GameWorld.processSpriteMoveMessage）.

    格式：i32 spriteId + u16 ((spriteType<<12)|(x&0xFFF))
          + u16 ((moveType<<12)|(y&0xFFF)) + u8 dirOrSpeed.
    """
    w = Writer()
    w.i32(int(sprite_id))
    w.u16(((int(sprite_type) & 0xF) << 12) | (int(x) & 0xFFF))
    w.u16(((int(move_type) & 0xF) << 12) | (int(y) & 0xFFF))
    w.u8(int(dir_byte) & 0xFF)
    return w.data()


def see_role_info_error_payload(target_role_id: int, request_id: int, status: int = 0) -> bytes:
    """Cmd 54 SEE_ROLE_INFO_MESSAGE 失败回包（RoleInfoView.java:497-535）."""
    w = Writer()
    w.u8(2)                       # 协议类型 = 2
    w.i32(int(request_id))
    w.i32(int(target_role_id))
    w.u8(int(status) & 0xFF)      # 0=不在线，2=重试，3=恶名超限
    return w.data()


def see_role_info_payload(
    role,
    equip: dict[int, dict] | None = None,
    request_id: int = 1,
    *,
    title: str = "",
) -> bytes:
    """Cmd 54 SEE_ROLE_INFO_MESSAGE 成功回包（RoleInfoView.java:497-598）.

    尾部必须恰好剩余 4 字节（gearScoreSum），否则客户端判定报文错位。
    """
    equip = equip or {}
    job = int(role["job"])
    sex = int(role["sex"])
    grade = int(role["grade"])
    hair_img, face_img = looks_for(job, sex, int(role["hair_id"]), int(role["face_id"]))
    weapon_item = equip.get(4)
    weapon_type = (
        weapon_type_for(job, sex, int(weapon_item.get("sub_type", 0)))
        if weapon_item else 0xFF
    )
    base_obj = sprite_obj_id(job, sex, weapon_type)
    stats = property_stats(role, equip)
    atk = int(stats.get(0, 10))
    dfn = int(stats.get(1, 5))
    gear_score = sum(
        int(it.get("attack", 0)) * 2 + int(it.get("defense", 0)) * 2 + int(it.get("hp_bonus", 0)) // 5
        for it in equip.values() if isinstance(it, dict)
    )
    power = grade * 100 + atk * 10 + dfn * 8 + gear_score

    w = Writer()
    w.u8(2)                                # 协议类型 = 2
    w.i32(int(request_id))
    w.i32(int(role["role_id"]))
    w.u8(1)                                # status = 1 (成功)
    w.u8(sex & 0xFF)
    w.u8(job & 0xFF)
    w.i16(grade)
    w.string(str(title))                   # 称号
    w.i16(0)                               # 红名值
    w.string("无")                         # 家族名
    w.string("无")                         # 家族职务
    w.string("无")                         # 帮派名
    w.string("无")                         # 帮派职务
    w.string("")                           # 附加/恶名串
    w.string("无")                         # 伴侣
    w.i32(atk)                             # 内功伤害
    w.i32(max(1, atk - 2))                 # 外功攻强下限
    w.i32(atk + 2)                         # 外功攻强上限
    w.i64(power)                           # 功力值
    w.i32(grade * 10)                      # 元气值
    w.string("0/0")                        # 秘笈收集
    for slot in range(21):
        item = equip.get(slot)
        if not item:
            w.u8(0)
            continue
        if slot == 4:
            item = dict(item)
            item["sub_type"] = normalized_weapon_sub_type(job, sex, int(item.get("sub_type", 0)))
        w.u8(1)
        w.u8(int(item.get("binded", 0)) & 0xFF)
        write_goods(w, item)
    w.i16(base_obj)
    w.u8(weapon_type & 0xFF)
    imgs = _slot_images(hair_img, face_img, job=job, sex=sex, include_weapon=bool(weapon_item), equip=equip)
    w.u8(len(imgs))
    for img in imgs:
        w.i16(img)
    w.i32(max(0, int(gear_score)))         # 尾部 4 字节 gearScoreSum
    return w.data()
