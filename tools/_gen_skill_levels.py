# -*- coding: utf-8 -*-
"""T4 升级版：飘渺宫原服实测 + 另 5 门派 45 招差异化机制与原服 0.70→1.00 成长曲线。

数据来源：
* 飘渺宫 1001-1009（9 招 × 9 级）：原服 cmd129 实测（source="live"），原样保留。
* 无花岛 / 铁血门 / 天魔教 / 逍遥派 / 轩辕社（45 招 × 9 级）：
  依据原服武器主属性（外功三派：飘渺/无花/铁血；内功三派：天魔/逍遥/轩辕）、
  真实招式名/学习等级与原服实测 Lv1→Lv9 线性斜率（0.70 → 1.00）推演重构（source="derived"）。

产物：
1. work/out/zjh_live/skill_levels_all.json（54 × 9，含 source 与 role_tag）
2. server/config/skills.json 更新 by_job_live（保留 by_job，不动现有 7 条）

用法：
    python tools/_gen_skill_levels.py            # 生成 + 写配置
    python tools/_gen_skill_levels.py --dry-run
"""

from __future__ import annotations

import argparse
import json
import os
import shutil
from typing import Callable

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "work", "out", "zjh_live")
CONF = os.path.join(ROOT, "server", "config", "skills.json")


def lv_scale(lv: int) -> float:
    """原服实测 Lv1→Lv9 精确线性斜率：Lv1=0.70，Lv9=1.00。"""
    return 0.70 + (lv - 1) * 0.30 / 8.0


def fmt(v: float) -> str:
    r = round(v, 2)
    if abs(r - round(r)) < 1e-6:
        return str(int(round(r)))
    return f"{r:.2f}".rstrip("0").rstrip(".")


def pct(max_val: float, lv: int) -> str:
    return fmt(max_val * lv_scale(lv)) + "%"


def flat(max_val: float, lv: int) -> str:
    return str(int(round(max_val * lv_scale(lv))))


def mp_curve(base: int, step_every: int, lv: int) -> int:
    return base + (lv - 1) // step_every


# 每个技能定义为 (role_tag, range_ft, cast_tenths, cd_tenths, mp_base, mp_step, desc_fn)
# desc_fn(lv) -> list[str]
SkillSpec = tuple[str, int, int, int, int, int, Callable[[int], list[str]]]

DERIVED_SPECS: dict[int, SkillSpec] = {
    # ==================== 无花岛（刀 · 高身法外功刺客/花刃连击） ====================
    1101: (
        "外功起手·花印", 64, 0, 50, 1, 5,
        lambda lv: [
            "说明：迅捷挥刀斩击单体目标，造成外功伤害并为目标叠加1层「落花印」，最多3层，持续12秒。",
            f"对目标造成外功伤害，攻击系数{pct(145, lv)}，附加1层落花印。",
        ],
    ),
    1102: (
        "团队光环·身法内抗", 240, 0, 450, 2, 5,
        lambda lv: [
            "说明：花瓣纷飞庇护全队，为240尺内含自身至多5名队友提升身法、外功暴击与内功抗性，持续30分钟；同名增益不叠加。",
            f"队伍获得增益，外功暴击{pct(5.0, lv)}，身法{pct(5.2, lv)}，内功抗性{pct(5.4, lv)}，持续1800秒。",
        ],
    ),
    1103: (
        "突进破防·必中", 96, 0, 100, 1, 4,
        lambda lv: [
            "说明：化影突进至目标身前发动穿刺一刀，必中、不可闪避，并降低目标护甲6秒。",
            f"对目标造成外功伤害，攻击系数{pct(195, lv)}。",
            f"目标护甲降低{pct(14, lv)}，持续6秒。",
        ],
    ),
    1104: (
        "扇形群攻·叠印", 84, 0, 80, 1, 4,
        lambda lv: [
            "说明：回旋刀气化作飞花横扫前方84尺内至多5个目标，命中附加1层「落花印」。",
            f"对范围内敌人造成外功伤害，攻击系数{pct(160, lv)}，附加1层落花印。",
        ],
    ),
    1105: (
        "身法爆发·闪避", 0, 0, 180, 2, 4,
        lambda lv: [
            "说明：催动无花身法，短时间内大幅提升移速、闪避与外功暴击伤害，持续8秒。",
            f"自身获得增益，移动速度{pct(20, lv)}，闪避率{pct(18, lv)}，暴击伤害{pct(22, lv)}，持续8秒。",
        ],
    ),
    1106: (
        "双段连斩·暴击", 64, 0, 70, 1, 4,
        lambda lv: [
            "说明：刀光如双蝶缠绕，对单体目标连续发动2次外功斩击，第二击额外提高暴击率。",
            f"对目标造成2次外功伤害，总攻击系数{pct(210, lv)}，第二击暴击率提升{pct(20, lv)}。",
        ],
    ),
    1107: (
        "引爆花印·回血", 100, 0, 200, 2, 4,
        lambda lv: [
            "说明：引爆目标身上全部「落花印」，每层额外造成高额斩杀伤害并定身目标1.5秒，同时按层数回复自身气血。",
            f"对目标造成外功伤害，攻击系数{pct(185, lv)}，每消耗1层落花印额外提升{pct(35, lv)}伤害。",
            f"自身回复最大气血{pct(14, lv)}＋{flat(2800, lv)}，目标定身1.5秒。",
        ],
    ),
    1108: (
        "范围减速·流血", 100, 0, 110, 2, 4,
        lambda lv: [
            "说明：挥出环形刀幕攻击周围100尺内至多5名敌人，附加流血与减速效果，持续6秒。",
            f"对目标造成外功伤害，攻击系数{pct(165, lv)}，移动速度降低{pct(30, lv)}。",
            f"目标每2秒受到外功流血伤害，系数{pct(42, lv)}，持续6秒。",
        ],
    ),
    1109: (
        "残血斩杀·收割", 72, 0, 120, 2, 4,
        lambda lv: [
            "说明：无花岛绝技，对单体目标造成致命外功斩击；若目标气血低于35%，本次伤害大幅提升并刷新「裂空」冷却。",
            f"对目标造成外功伤害，攻击系数{pct(245, lv)}，斩杀线以下额外提高{pct(40, lv)}伤害。",
        ],
    ),

    # ==================== 铁血门（枪 · 高力道重甲战士/主坦） ====================
    1201: (
        "外功破甲·枪刺", 64, 0, 50, 1, 5,
        lambda lv: [
            "说明：沉稳挺枪直刺单体目标，造成外功伤害并产生高额仇恨，同时附加「破甲」效果，持续8秒。",
            f"对目标造成外功伤害，攻击系数{pct(155, lv)}，产生200%额外仇恨。",
            f"目标护甲降低{pct(10, lv)}，持续8秒。",
        ],
    ),
    1202: (
        "团队光环·气血护甲", 240, 0, 450, 2, 5,
        lambda lv: [
            "说明：铁血军魂鼓舞全队，为240尺内含自身至多5名队友提升最大气血、外功与护甲，持续30分钟；同名增益不叠加。",
            f"队伍获得增益，最大气血{pct(6.0, lv)}，外功攻击{pct(5.2, lv)}，护甲{pct(6.5, lv)}，持续1800秒。",
        ],
    ),
    1203: (
        "重枪横扫·击退", 72, 0, 80, 1, 4,
        lambda lv: [
            "说明：挥舞长枪横扫面前72尺内至多5名敌人，造成高额外功伤害并打断目标施法。",
            f"对范围内敌人造成外功伤害，攻击系数{pct(185, lv)}，打断吟唱并产生高额仇恨。",
        ],
    ),
    1204: (
        "群体嘲讽·强控", 110, 0, 140, 2, 4,
        lambda lv: [
            "说明：发出一声冷笑震慑周围110尺内至多5名敌人，强制其攻击自身并降低目标外功/内功攻击力，持续4秒。",
            f"强制嘲讽范围内目标4秒，并使目标攻击力降低{pct(15, lv)}。",
        ],
    ),
    1205: (
        "重甲减伤·霸体", 0, 0, 220, 2, 4,
        lambda lv: [
            "说明：如铁马金戈岿然不动，免疫定身与减速，并大幅降低自身受到的所有伤害，持续8秒。",
            f"自身获得霸体与减伤，受到伤害降低{pct(30, lv)}，护甲提高{pct(25, lv)}，持续8秒。",
        ],
    ),
    1206: (
        "格挡反伤·固守", 0, 0, 160, 1, 4,
        lambda lv: [
            "说明：立枪成壁，提升自身格挡与内功抗性10秒；期间每次受击对近身攻击者反弹外功伤害。",
            f"自身获得增益，护甲提高{pct(18, lv)}，内功抗性提高{pct(18, lv)}，反伤系数{pct(45, lv)}，持续10秒。",
        ],
    ),
    1207: (
        "破防重劈·眩晕", 64, 0, 150, 2, 4,
        lambda lv: [
            "说明：蓄力猛砸长枪，对单体目标造成沉重外功伤害并眩晕目标2秒。",
            f"对目标造成外功伤害，攻击系数{pct(235, lv)}，目标眩晕2秒。",
        ],
    ),
    1208: (
        "长枪冲锋·范围震慑", 120, 0, 180, 2, 4,
        lambda lv: [
            "说明：疾驰冲向120尺内目标区域，落地造成范围外功伤害并定身周围至多5名敌人1.5秒。",
            f"冲锋并对落点范围造成外功伤害，攻击系数{pct(200, lv)}，定身1.5秒。",
        ],
    ),
    1209: (
        "战意回血·背水", 0, 0, 240, 2, 4,
        lambda lv: [
            "说明：激燃铁血战意，立即回复自身大量气血，并在8秒内按已损失气血比例提高外功攻击力。",
            f"立即回复最大气血{pct(26, lv)}＋{flat(4500, lv)}。",
            f"自身外功攻击提升{pct(18, lv)}，持续8秒。",
        ],
    ),

    # ==================== 天魔教（琴 · 内功诅咒/持续毒伤/控制爆发） ====================
    1301: (
        "内功起手·音刃", 100, 0, 50, 1, 4,
        lambda lv: [
            "说明：拨动魔琴发出无形音刃，对100尺内单体目标造成内功伤害，并附加1层「魔音」易伤，持续10秒。",
            f"对目标造成内功伤害，攻击系数{pct(150, lv)}，目标受到内功伤害提高{pct(8, lv)}。",
        ],
    ),
    1302: (
        "团队光环·内攻暴击", 240, 0, 450, 2, 5,
        lambda lv: [
            "说明：禅音诡变激发潜能，为240尺内含自身至多5名队友提升内功攻击、内功暴击与护甲，持续30分钟。",
            f"队伍获得增益，内功攻击{pct(5.8, lv)}，内功暴击{pct(5.0, lv)}，护甲{pct(4.8, lv)}，持续1800秒。",
        ],
    ),
    1303: (
        "持续诅咒·化骨", 110, 0, 80, 2, 4,
        lambda lv: [
            "说明：以邪咒侵蚀目标经脉，造成一次内功伤害并在10秒内持续造成内功毒伤，同时降低目标受治疗效果。",
            f"立即造成内功伤害，攻击系数{pct(115, lv)}；每2秒造成内功伤害{pct(46, lv)}，持续10秒。",
            f"目标受治疗效果降低{pct(25, lv)}，持续10秒。",
        ],
    ),
    1304: (
        "范围蚀魂·降抗", 110, 0, 100, 2, 4,
        lambda lv: [
            "说明：魔音扩散腐蚀110尺内至多5名敌人，造成范围内功伤害并大幅削弱目标内功抗性8秒。",
            f"对范围内敌人造成内功伤害，攻击系数{pct(170, lv)}。",
            f"目标内功抗性降低{pct(18, lv)}，持续8秒。",
        ],
    ),
    1305: (
        "灼血持续·吸血", 100, 0, 120, 2, 4,
        lambda lv: [
            "说明：吟诵焚血辞灼烧目标气血，持续8秒造成内功伤害并将部分实际伤害转化为自身气血。",
            f"每2秒对目标造成内功伤害，系数{pct(55, lv)}，持续8秒；伤害的{pct(40, lv)}回复自身气血。",
        ],
    ),
    1306: (
        "范围沉默·恐惧", 100, 0, 180, 2, 4,
        lambda lv: [
            "说明：骤弹摄魄魔音，使周围100尺内至多5名敌人陷入沉默与定身2秒，无法施放技能。",
            f"对范围内敌人造成内功伤害，攻击系数{pct(135, lv)}，沉默并定身2秒。",
        ],
    ),
    1307: (
        "魔音增幅·爆发态", 0, 0, 200, 2, 4,
        lambda lv: [
            "说明：运转天魔心法「桃夭诀」，8秒内大幅提升自身内功攻击、内功暴击与施法速度。",
            f"自身获得增益，内功攻击提升{pct(22, lv)}，内功暴击提升{pct(15, lv)}，持续8秒。",
        ],
    ),
    1308: (
        "引爆诅咒·高伤", 110, 10, 160, 2, 4,
        lambda lv: [
            "说明：冷笑引动目标身上全部持续负面状态，造成高额单体爆发内功伤害；目标每带1个负面状态额外增伤。",
            f"对目标造成内功伤害，攻击系数{pct(240, lv)}，每个负面状态额外提升{pct(18, lv)}伤害。",
        ],
    ),
    1309: (
        "血雾领域·群攻保命", 120, 0, 240, 3, 4,
        lambda lv: [
            "说明：以自身为中心展开血雾领域，持续6秒灼烧周围120尺内敌人并提高自身闪避与吸血。",
            f"对范围内敌人造成总计{pct(230, lv)}内功伤害，自身闪避提高{pct(20, lv)}，伤害的{pct(30, lv)}转为气血。",
        ],
    ),

    # ==================== 逍遥派（扇 · 轻灵内功/治疗/净化/机动） ====================
    1401: (
        "范围群疗·回春", 140, 10, 160, 2, 4,
        lambda lv: [
            "说明：挥扇洒下芳华清辉，立即治疗140尺内本队至多5名友方目标，并附加持续6秒的回春效果。",
            f"为友方回复气血，内功治疗系数{pct(185, lv)}＋{flat(3200, lv)}。",
            f"目标获得持续治疗，每2秒按内功系数{pct(40, lv)}回复气血，持续6秒。",
        ],
    ),
    1402: (
        "内功起手·折梅", 100, 0, 45, 1, 5,
        lambda lv: [
            "说明：折梅手化作劲风点向100尺内单体目标，造成内功伤害并小幅降低目标移动速度4秒。",
            f"对目标造成内功伤害，攻击系数{pct(140, lv)}，移动速度降低{pct(20, lv)}。",
        ],
    ),
    1403: (
        "团队光环·内功移速", 240, 0, 420, 2, 5,
        lambda lv: [
            "说明：行云流水滋养全队，为240尺内含自身至多5名队友提升内功攻击、内功抗性与移动速度，持续30分钟。",
            f"队伍获得增益，内功攻击{pct(5.2, lv)}，内功抗性{pct(5.5, lv)}，移动速度{pct(6.0, lv)}，持续1800秒。",
        ],
    ),
    1404: (
        "轻功解控·移速", 0, 0, 150, 1, 4,
        lambda lv: [
            "说明：踏出凌波微步，立即解除自身定身与减速状态，并在6秒内大幅提升移动速度与闪避率。",
            f"解除定身/减速，移动速度提升{pct(32, lv)}，闪避率提升{pct(20, lv)}，持续6秒。",
        ],
    ),
    1405: (
        "驱散净化·护盾", 140, 0, 140, 2, 4,
        lambda lv: [
            "说明：清风拂过为友方单体驱散至多2个负面状态，并施加吸收伤害的内力护盾，持续8秒。",
            f"驱散至多2个负面效果，赋予护盾吸收{pct(18, lv)}最大气血＋{flat(3000, lv)}伤害，持续8秒。",
        ],
    ),
    1406: (
        "单体大疗·救急", 140, 5, 80, 2, 4,
        lambda lv: [
            "说明：凝聚玉水清气迅速治疗140尺内单个友方目标，目标气血越低治疗量越高。",
            f"为友方回复气血，内功治疗系数{pct(230, lv)}＋{flat(4200, lv)}，低血量额外提升{pct(25, lv)}。",
        ],
    ),
    1407: (
        "范围扇风·击退", 110, 0, 90, 2, 4,
        lambda lv: [
            "说明：展扇卷起梧桐劲风，攻击110尺内至多5名敌人，造成内功伤害并定身1秒。",
            f"对范围内敌人造成内功伤害，攻击系数{pct(175, lv)}，目标定身1秒。",
        ],
    ),
    1408: (
        "穿透连击·减速", 120, 0, 70, 1, 4,
        lambda lv: [
            "说明：连续挥出三道穿透劲风攻击直线路径上的敌人，造成内功伤害并叠加减速。",
            f"对路径敌人造成内功伤害，总攻击系数{pct(195, lv)}，移动速度降低{pct(28, lv)}。",
        ],
    ),
    1409: (
        "大招·疗伤反打", 140, 0, 220, 3, 4,
        lambda lv: [
            "说明：落英缤纷化作沧澜气场，同时对周围140尺内敌人造成内功伤害并为本队队友持续大额回血。",
            f"对敌人造成内功伤害{pct(190, lv)}；为队友回复{pct(22, lv)}最大气血并提升双防{pct(12, lv)}，持续6秒。",
        ],
    ),

    # ==================== 轩辕社（弓 · 超远内功射手/控场箭雨） ====================
    1501: (
        "远程起手·疾射", 160, 0, 50, 1, 5,
        lambda lv: [
            "说明：挽弓速射160尺内单体目标，造成内功箭伤并提升自身下一次攻击的命中与暴击。",
            f"对目标造成内功伤害，攻击系数{pct(148, lv)}，自身暴击率提高{pct(8, lv)}，持续5秒。",
        ],
    ),
    1502: (
        "团队光环·双防命中", 240, 0, 450, 2, 5,
        lambda lv: [
            "说明：轩辕正气护佑全队，为240尺内含自身至多5名队友提升护甲、内功抗性与命中等级，持续30分钟。",
            f"队伍获得增益，护甲{pct(6.2, lv)}，内功抗性{pct(5.8, lv)}，命中率{pct(5.0, lv)}，持续1800秒。",
        ],
    ),
    1503: (
        "蓄力终结·穿透", 180, 12, 200, 3, 4,
        lambda lv: [
            "说明：轩辕社镇派箭技，凝神蓄力射出贯穿长空的一箭，无视目标部分内功抗性并造成极高单体伤害。",
            f"对180尺内目标造成内功伤害，攻击系数{pct(265, lv)}，无视目标{pct(25, lv)}内功抗性。",
        ],
    ),
    1504: (
        "战阵增益·减伤射程", 0, 0, 180, 2, 4,
        lambda lv: [
            "说明：展开江山画卷护体，8秒内提升自身内功攻击、护甲与抗控能力。",
            f"自身获得增益，内功攻击提升{pct(16, lv)}，护甲提升{pct(20, lv)}，受到伤害降低{pct(12, lv)}，持续8秒。",
        ],
    ),
    1505: (
        "范围箭雨·冰寒减速", 160, 0, 100, 2, 4,
        lambda lv: [
            "说明：朝160尺内指定区域倾泻漫天寒箭，对范围内至多5名敌人造成内功伤害并大幅减速5秒。",
            f"对范围内敌人造成内功伤害，攻击系数{pct(178, lv)}，移动速度降低{pct(35, lv)}，持续5秒。",
        ],
    ),
    1506: (
        "震慑终极·范围晕", 150, 0, 240, 3, 4,
        lambda lv: [
            "说明：箭鸣如寂灭心钟响彻战场，对150尺内大范围敌人造成高额内功伤害并眩晕1.5秒，自身获得护盾。",
            f"对范围内敌人造成内功伤害，攻击系数{pct(230, lv)}，目标眩晕1.5秒。",
            f"自身获得吸收{pct(15, lv)}最大气血伤害的护盾，持续6秒。",
        ],
    ),
    1507: (
        "远距狙击·必中", 170, 0, 70, 1, 4,
        lambda lv: [
            "说明：锁定170尺内目标射出追魂一箭，必中、不可闪避，并附加5秒持续内伤。",
            f"对目标造成内功伤害，攻击系数{pct(172, lv)}，后续每2秒造成{pct(28, lv)}内功伤害。",
        ],
    ),
    1508: (
        "霜箭定身·拉距", 150, 0, 120, 2, 4,
        lambda lv: [
            "说明：射出寒霜重箭击退近身敌人并定身2秒，为射手拉开安全输出距离。",
            f"对目标造成内功伤害，攻击系数{pct(165, lv)}，目标定身2秒并降低移速{pct(25, lv)}。",
        ],
    ),
    1509: (
        "连珠箭雨·高额群伤", 160, 5, 140, 2, 4,
        lambda lv: [
            "说明：连续齐射三波怒箭覆盖160尺内区域，对至多5名敌人造成密集范围爆发伤害。",
            f"对范围内敌人造成3段内功伤害，总攻击系数{pct(220, lv)}。",
        ],
    ),
}


def load_template() -> dict[int, list[dict]]:
    rows = json.load(open(os.path.join(OUT, "skill_levels_parsed.json"), encoding="utf-8"))
    tpl: dict[int, list[dict]] = {}
    for r in rows:
        sid = int(r["skillId"])
        tpl.setdefault(sid, []).append({
            "level": int(r.get("reqLevel") or r.get("level") or 0),
            "range": int(r.get("rangeFeet") or 0),
            "cast": int(r.get("castTenths") or 0),
            "cd": int(r.get("cooldownTenths") or 0),
            "mp": int(r.get("neili") or 0),
            "hp": int(r.get("hp") or 0),
            "effects": list(r.get("effects") or []),
        })
    for sid in tpl:
        tpl[sid].sort(key=lambda x: x["level"])
    return tpl


def build_derived_levels(sid: int) -> tuple[str, list[dict]]:
    role_tag, rng, cast, cd, mp_base, mp_step, desc_fn = DERIVED_SPECS[sid]
    levels = []
    for lv in range(1, 10):
        levels.append({
            "level": lv,
            "range": rng,
            "cast": cast,
            "cd": cd,
            "mp": mp_curve(mp_base, mp_step, lv),
            "hp": 0,
            "effects": desc_fn(lv),
        })
    return role_tag, levels


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--dry-run", action="store_true")
    args = ap.parse_args(argv)

    roster = json.load(open(os.path.join(OUT, "skill_roster.json"), encoding="utf-8"))
    tpl = load_template()
    by_sect: dict[str, list[dict]] = {}
    for x in roster:
        by_sect.setdefault(x["sect"], []).append(x)
    for sect in by_sect:
        by_sect[sect].sort(key=lambda x: x["skillId"])

    sects = ["飘渺宫", "无花岛", "铁血门", "天魔教", "逍遥派", "轩辕社"]
    all_skills = []
    by_job_live = {}

    for job, sect in enumerate(sects):
        group = []
        for meta in by_sect[sect]:
            sid = int(meta["skillId"])
            if sect == "飘渺宫":
                levels = tpl.get(sid, [])
                source = "live"
                role_tag = "外功剑气·原服实测"
            else:
                role_tag, levels = build_derived_levels(sid)
                source = "derived"
            item = {
                "id": sid,
                "name": meta["name"],
                "sect": sect,
                "role_tag": role_tag,
                "max_level": int(meta.get("maxLevel") or 9),
                "limit_level": int(meta.get("learnLevel") or 1),
                "action_type": int(meta.get("actionType") or 0),
                "icon": int(meta.get("icon") or 0),
                "weapons": list(meta.get("weaponLimit") or []),
                "source": source,
                "desc": (levels[0]["effects"][0] if levels and levels[0]["effects"] else ""),
                "levels": levels,
            }
            group.append(item)
            all_skills.append(item)
        by_job_live[str(job)] = group

    out_path = os.path.join(OUT, "skill_levels_all.json")
    with open(out_path, "w", encoding="utf-8", newline="") as fh:
        json.dump({
            "generated_at": "2026-12-04",
            "source_note": "飘渺宫=原服实测(live)；另5门派=按门派主属性/招式名/原服0.70→1.00成长曲线重构(derived)",
            "count": len(all_skills),
            "skills": all_skills,
        }, fh, ensure_ascii=False, indent=1)
    print("wrote", out_path, len(all_skills), "skills")

    if args.dry_run:
        return 0

    cfg = json.load(open(CONF, encoding="utf-8-sig"))
    cfg["by_job_live"] = by_job_live
    cfg["_by_job_live_note"] = (
        "原服 54 技能逐级表：飘渺宫 source=live（cmd129 实测），"
        "另 5 门派 45 招 source=derived（差异化门派机制 + 原服 0.70→1.00 成长曲线）。by_job 保留未改动。"
    )
    bak = CONF + ".bak_r8t4"
    if not os.path.exists(bak):
        shutil.copy2(CONF, bak)
    tmp = CONF + ".tmp"
    with open(tmp, "w", encoding="utf-8", newline="") as fh:
        json.dump(cfg, fh, ensure_ascii=False, indent=1)
    os.replace(tmp, CONF)
    print("updated", CONF, "by_job_live", {k: len(v) for k, v in by_job_live.items()})
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
