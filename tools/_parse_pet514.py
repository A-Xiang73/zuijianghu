# -*- coding: utf-8 -*-
"""离线解析 514 宠物资料：22 项属性 + initDetails 段的宠物装备。

结构来源 PetManager.readPetInfo / readPetAtrrbuiteList / initDetails
以及 PetOutfitsSet.readEuipPof。
"""
from __future__ import annotations

import glob
import json
import os
import struct
import sys

BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "work", "out", "zjh_live")

PROP_IDX = [0, 1, 2, 3, 4, 32, 44, 26, 27, 53, 63, 45, 29, 10, 33, 16, 12, 13, 14, 11, 9, 62]
PROP_NAMES = {
    0: "力道", 1: "身法", 2: "根骨", 3: "悟性", 4: "意志", 5: "最大气血值", 6: "最大内力值",
    7: "元气值", 8: "怒气值", 9: "气血回复", 10: "内力回复", 11: "韧性", 12: "拆招率",
    13: "卸力率", 14: "卸力值", 15: "移动速度", 16: "躲闪率", 17: "公用CD", 18: "仇恨度",
    19: "总仇恨系数(百分比)", 20: "总仇恨加成(绝对值)", 21: "经验加成", 22: "功勋加成",
    23: "寻宝等级", 24: "寻金等级", 25: "外功免伤", 26: "外功暴击率", 27: "迅疾",
    28: "内功免伤", 29: "内功暴击率", 30: "内功迅疾(废)", 31: "总外功攻击力", 32: "外功强度",
    33: "总护甲", 34: "武器最小物理攻击力", 35: "武器最大物理攻击力", 36: "标准武器最小物理攻击力",
    37: "标准武器最大物理攻击力", 38: "物理标准最小攻击力(废)", 39: "物理标准最大攻击力(废)",
    40: "暴击伤害倍率等级", 41: "暴击伤害倍率", 42: "基本护甲值", 43: "装备护甲值",
    44: "外功命中率", 45: "内功命中率", 46: "沉默抗性", 47: "眩晕抗性", 48: "减速抗性",
    49: "恐惧抗性", 50: "定身抗性", 51: "缴械抗性", 52: "土系抗性", 53: "内功伤害",
    54: "刚猛内功伤害", 55: "阴寒内功伤害", 56: "绵柔内功伤害", 57: "纯阳内功伤害",
    58: "刚猛内功抗性", 59: "阴寒内功抗性", 60: "绵柔内容抗性", 61: "纯阳内功抗性",
    62: "通用内功抗性", 63: "治疗效果加成", 64: "兵器修为", 65: "防御修为", 66: "兵器修为等级",
    67: "迅疾等级", 68: "内功迅疾等级(废)", 69: "外功命中等级", 70: "内功命中等级",
    71: "外功爆击等级", 72: "内功爆击等级", 73: "防御修为等级", 74: "躲闪等级", 75: "拆招等级",
    76: "卸力等级", 77: "韧性等级", 78: "修为加成", 79: "点穴加成", 80: "点穴修为减少",
    81: "洗经脉修为增加", 82: "宠物经验加成", 83: "破甲", 84: "穿透",
}
# Constants.SPRITE_PROP_NAMES 是另一套顺序，这里用 PET_PROP_SHOW_LIST 的下标直接查名字
# 注意：索引来自 SPRITE_PROP_NAMES，实际名字以 Constants.java:1201 为准。
SPRITE_PROP_NAMES = [
    "力道", "身法", "根骨", "悟性", "意志", "最大气血值", "最大内力值", "元气值", "怒气值",
    "气血回复", "内力回复", "韧性", "拆招率", "卸力率", "卸力值", "移动速度", "躲闪率", "公用CD",
    "仇恨度", "总仇恨系数(百分比)", "总仇恨加成(绝对值)", "经验加成", "功勋加成", "寻宝等级",
    "寻金等级", "外功免伤", "外功暴击率", "迅疾", "内功免伤", "内功暴击率", "内功迅疾(废)",
    "总外功攻击力", "外功强度", "总护甲", "武器最小物理攻击力", "武器最大物理攻击力",
    "标准武器最小物理攻击力", "标准武器最大物理攻击力", "物理标准最小攻击力(废)",
    "物理标准最大攻击力(废)", "暴击伤害倍率等级", "暴击伤害倍率", "基本护甲值", "装备护甲值",
    "外功命中率", "内功命中率", "沉默抗性", "眩晕抗性", "减速抗性", "恐惧抗性", "定身抗性",
    "缴械抗性", "土系抗性", "内功伤害", "刚猛内功伤害", "阴寒内功伤害", "绵柔内功伤害",
    "纯阳内功伤害", "刚猛内功抗性", "阴寒内功抗性", "绵柔内容抗性", "纯阳内功抗性",
    "通用内功抗性", "治疗效果加成", "兵器修为", "防御修为", "兵器修为等级", "迅疾等级",
    "内功迅疾等级(废)", "外功命中等级", "内功命中等级", "外功爆击等级", "内功爆击等级",
    "防御修为等级", "躲闪等级", "拆招等级", "卸力等级", "韧性等级", "修为加成", "点穴加成",
    "点穴修为减少", "洗经脉修为增加", "宠物经验加成", "破甲", "穿透",
]


class R:
    def __init__(self, b: bytes):
        self.b = b
        self.p = 0

    def left(self):
        return len(self.b) - self.p

    def u8(self):
        v = self.b[self.p]
        self.p += 1
        return v

    def i16(self):
        v = struct.unpack_from(">h", self.b, self.p)[0]
        self.p += 2
        return v

    def i32(self):
        v = struct.unpack_from(">i", self.b, self.p)[0]
        self.p += 4
        return v

    def s(self):
        n = struct.unpack_from(">H", self.b, self.p)[0]
        self.p += 2
        v = self.b[self.p:self.p + n].decode("utf-8", "replace")
        self.p += n
        return v

    def rest_hex(self):
        return self.b[self.p:].hex()


GOODS_TYPE = {0: "装备", 1: "药品", 2: "材料", 3: "任务", 4: "杂物", 5: "命格", 6: "宠装", 7: "魂装"}


def read_goods(r: R) -> dict:
    g = {"type": r.u8()}
    g["typeName"] = GOODS_TYPE.get(g["type"], "?")
    g["id"] = r.i32()
    g["name"] = r.s()
    g["iconId"] = r.i16()
    g["limitUseLevel"] = r.u8()
    canuse = r.u8()
    g["jobCanUse"] = bool(canuse & 1)
    flags = r.u8()
    g["binded"] = bool(flags & 1)
    g["color"] = (flags >> 4) & 15
    g["num"] = r.u8()
    g["subType0"] = r.u8()
    if g["type"] in (0, 6):  # RoleOutfit；PetOutfit 继承 RoleOutfit，同样带这套字段
        g["maxHoleNum"] = r.u8()
        g["holeNum"] = r.u8()
        g["upGrade"] = r.u8()
        n = r.u8()
        if n:
            g["starType"] = [r.u8() for _ in range(n)]
        g["gearScore"] = r.i32()
        g["breakage"] = r.u8()
        g["imageId"] = r.i16()
    elif g["type"] == 5:
        g["curexp"] = r.i32()
        g["levelneedexp"] = r.i32()
        g["veilivalue"] = r.i32()
    elif g["type"] == 4:
        g["skillOn"] = r.u8()
        if g["skillOn"]:
            g["skillIconId"] = r.i16()
        if r.u8():
            n = r.u8()
            if n:
                g["posList"] = [r.u8() for _ in range(n)]
    elif g["type"] == 3:
        g["questId"] = r.i32()
    return g


def parse(payload: bytes) -> dict:
    r = R(payload)
    out = {"ok": r.u8()}
    if out["ok"] != 1:
        out["msg"] = r.s()
        return out
    out["objectId"] = r.i16()
    n = r.u8()
    out["imageIds"] = [r.i16() for _ in range(n)]
    out["proto"] = r.s()
    out["nick"] = r.s()
    out["sex"] = "雌" if r.u8() else "雄"
    out["level"] = r.u8()
    out["kindRaw"] = r.i32()
    out["quality"] = r.s()
    out["growthRaw"] = r.i32()
    out["understanding"] = r.u8()
    out["happiness"] = r.u8()
    out["exp"] = r.i32()
    out["expMax"] = r.i32()
    out["hp"] = r.i32()
    out["hpMax"] = r.i32()
    attrs = {}
    for idx in PROP_IDX:
        v = r.i32()
        delta = r.i32()
        attrs[SPRITE_PROP_NAMES[idx]] = {"value": v, "delta": delta}
    out["attrs"] = attrs
    out["detailRoleId"] = r.i32()
    out["detailPetId"] = r.i32()
    cnt = r.u8()
    out["outfits"] = []
    for _ in range(cnt):
        slot = r.u8() - 16
        g = read_goods(r)
        g["slot"] = slot
        out["outfits"].append(g)
    out["left"] = r.left()
    out["leftHex"] = r.rest_hex()
    return out


def main() -> int:
    path = os.path.join(BASE, "role_pets.json")
    d = json.load(open(path, encoding="utf-8"))
    rows = []
    for it in d["results"]:
        if it.get("cmd") != 514 or not it.get("parsed", {}).get("ok"):
            continue
        p = parse(bytes.fromhex(it["hex"]))
        p["roleId"] = it["roleId"]
        rows.append(p)
        print(it["roleId"], p["nick"], "Lv%s" % p["level"], "outfits", len(p["outfits"]),
              "left", p["left"], p.get("leftHex", "")[:40])
    json.dump(rows, open(os.path.join(BASE, "pet_details.json"), "w", encoding="utf-8"),
              ensure_ascii=False, indent=1)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
