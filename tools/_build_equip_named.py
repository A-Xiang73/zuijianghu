# -*- coding: utf-8 -*-
"""给 594 条装备模板补名字：实测优先，其次按套装命名规则推导，其余标 unknown。

命名规则（实测反推，见 round7_report.md）：
  74LSSPP: L=1 乾 / 2 兑 / 3 震，SS 门派，PP 部位
  79KSSPP: K=0 新手Ⅰ / 1 新手Ⅱ / 2 新手Ⅲ
  部位后缀: 0冠 1衣 2裳 3履 4武器 5肩 6腕 7带 8戒 10佩 12氅
"""
from __future__ import annotations

import csv
import json
import os

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(BASE, "work", "out", "zjh_live")

SECTS = ["飘渺宫", "无花岛", "铁血门", "天魔教", "逍遥派", "轩辕社"]
SLOT_SUFFIX = {0: "冠", 1: "衣", 2: "裳", 3: "履", 4: None, 5: "肩", 6: "腕",
               7: "带", 8: "戒", 10: "佩", 12: "氅"}
WEAPON = {0: "剑", 1: "刀", 2: "枪", 3: "琴", 4: "扇", 5: "弓"}
SETS = {
    1: {"飘渺宫": "太清流霜", "无花岛": "霁天断尘", "铁血门": "天关破阵",
        "天魔教": "九霄玄音", "逍遥派": "天游扶光", "轩辕社": "苍穹逐日"},
    2: {"飘渺宫": "玉泽回雪", "无花岛": "秋池剪月", "铁血门": "泽野横秋",
        "天魔教": "玉沼清徽", "逍遥派": "兰泽回风", "轩辕社": "玉津流辉"},
    3: {"飘渺宫": "惊雷照影", "无花岛": "奔雷斩浪", "铁血门": "雷门荡寇",
        "天魔教": "三江望舒", "逍遥派": "雷吟散华", "轩辕社": "霆野穿云"},
}
TIER_PREFIX = {1: "乾", 2: "兑", 3: "震"}
NEWBIE_PREFIX = {0: "新手Ⅰ", 1: "新手Ⅱ", 2: "新手Ⅲ"}


def infer(i: int, sect: str, slot: int) -> tuple[str, str]:
    """返回 (名字, 来源)。"""
    if 790000 <= i < 800000:
        # 79 | S(门派 0-5) | K(新手套 0-2) | PP(部位)
        ss = (i // 1000) % 10
        tier = (i // 100) % 10
        pp = i % 100
        if ss < 6 and pp in SLOT_SUFFIX:
            suf = "主手" if pp == 4 else SLOT_SUFFIX[pp]
            pre = NEWBIE_PREFIX.get(tier)
            if pre:
                return "%s·%s" % (pre, suf), "inferred"
    if 740000 <= i < 744000:
        tier = (i // 1000) % 10
        ss = (i // 100) % 10
        pp = i % 100
        name_set = SETS.get(tier, {}).get(SECTS[ss]) if ss < 6 else None
        if name_set and pp in SLOT_SUFFIX:
            suf = WEAPON[ss] if pp == 4 else SLOT_SUFFIX[pp]
            return "%s·%s%s" % (TIER_PREFIX[tier], name_set, suf), "inferred"
    return "", "unknown"


def main() -> int:
    names = json.load(open(os.path.join(OUT, "equip_names.json"), encoding="utf-8"))
    measured = {int(k): v["name"] for k, v in names.items()}
    rows = list(csv.DictReader(open(os.path.join(OUT, "equip_table.csv"),
                                    encoding="utf-8-sig")))
    dest = os.path.join(OUT, "equip_table_named.csv")
    stats = {"measured": 0, "inferred": 0, "unknown": 0}
    with open(dest, "w", newline="", encoding="utf-8-sig") as f:
        w = csv.writer(f)
        header = ["id", "tier", "sect", "slot", "name", "name_source"] + \
                 [c for c in rows[0] if c not in ("id", "tier", "sect", "slot")]
        w.writerow(header)
        for r in rows:
            i = int(r["id"])
            if i in measured:
                nm, src = measured[i], "measured"
            else:
                nm, src = infer(i, r["sect"], 0)
            stats[src] += 1
            w.writerow([r["id"], r["tier"], r["sect"], r["slot"], nm, src] +
                       [r[c] for c in rows[0] if c not in ("id", "tier", "sect", "slot")])
    json.dump(stats, open(os.path.join(OUT, "equip_name_stats.json"), "w",
                          encoding="utf-8"), ensure_ascii=False, indent=1)
    print("saved", dest, stats)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
