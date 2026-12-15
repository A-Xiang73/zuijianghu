# -*- coding: utf-8 -*-
"""补齐 4-8 档 330 条装备八卦命名，并将 594 件全量原服装备模板并入 server/config/items.json。

规则依据：
* 1 档实测前缀：乾·（天）
* 2 档实测前缀：兑·（泽）
* 3 档实测前缀：震·（雷）
* 4-8 档承接八卦序：离·（火）/ 巽·（风）/ 坎·（水）/ 艮·（山）/ 坤·（地）
* 所有 594 件装备的 40 维属性均来自原服 cmd43 实测（equip_table_named.csv），100% 保留。
"""

from __future__ import annotations

import argparse
import csv
import json
import os
import shutil

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LIVE_DIR = os.path.join(ROOT, "work", "out", "zjh_live")
COLLECTED_EQ = os.path.join(ROOT, "采集数据", "02_装备")
SRC_CSV = os.path.join(COLLECTED_EQ, "equip_table_named.csv")
ITEMS_CONF = os.path.join(ROOT, "server", "config", "items.json")

# 4-8 档八卦套装名（6 门派 × 5 档 = 30 套 × 11 部位 = 330 条）
BAGUA_SETS: dict[int, dict[str, str]] = {
    4: {  # 离·（火/炎/耀）
        "飘渺宫": "离·赤霄焚霜",
        "无花岛": "离·绯焰斩霞",
        "铁血门": "离·烈火破军",
        "天魔教": "离·朱炎魔音",
        "逍遥派": "离·丹霞流芳",
        "轩辕社": "离·炎阳落日",
    },
    5: {  # 巽·（风/青冥/扶摇）
        "飘渺宫": "巽·青冥御风",
        "无花岛": "巽·疾风掠影",
        "铁血门": "巽·长风定关",
        "天魔教": "巽·幽风摄魂",
        "逍遥派": "巽·扶摇万里",
        "轩辕社": "巽·朔风穿杨",
    },
    6: {  # 坎·（水/玄溟/沧澜）
        "飘渺宫": "坎·玄溟映雪",
        "无花岛": "坎·沧澜断水",
        "铁血门": "坎·怒海镇渊",
        "天魔教": "坎·冥泉绝响",
        "逍遥派": "坎·碧海生潮",
        "轩辕社": "坎·寒江惊鸿",
    },
    7: {  # 艮·（山/昆仑/镇岳）
        "飘渺宫": "艮·昆仑问道",
        "无花岛": "艮·孤峰断云",
        "铁血门": "艮·镇岳铁壁",
        "天魔教": "艮·幽岳裂空",
        "逍遥派": "艮·云崖鹤唳",
        "轩辕社": "艮·天山射雕",
    },
    8: {  # 坤·（地/皇极/太虚）
        "飘渺宫": "坤·太虚归真",
        "无花岛": "坤·无相斩尘",
        "铁血门": "坤·皇极霸业",
        "天魔教": "坤·九幽玄天",
        "逍遥派": "坤·乾坤逍遥",
        "轩辕社": "坤·九州一统",
    },
}

WEAPON_SUFFIX = {
    "飘渺宫": "剑",
    "无花岛": "刀",
    "铁血门": "枪",
    "天魔教": "琴",
    "逍遥派": "扇",
    "轩辕社": "弓",
}

SLOT_SUFFIX = {
    "头部": "冠",
    "胸部": "衣",
    "腿部": "裳",
    "脚部": "履",
    "肩部": "肩",
    "腕部": "腕",
    "腰部": "带",
    "戒指1": "戒",
    "饰品1": "佩",
    "背部": "氅",
}

# 映射到服务端 equip_slot 与合法 icon（均在现有 3001-3011 范围内）
SLOT_META = {
    "头部": (0, 3001),
    "胸部": (1, 3003),
    "腿部": (2, 3004),
    "脚部": (3, 3005),
    "武器": (4, 3002),
    "肩部": (5, 3006),
    "腕部": (6, 3007),
    "腰部": (7, 3008),
    "戒指1": (9, 3009),
    "饰品1": (10, 3010),
    "背部": (11, 3011),
}

TIER_LEVEL = {0: 1, 1: 10, 2: 20, 3: 30, 4: 40, 5: 45, 6: 50, 7: 55, 8: 60}
TIER_COLOR = {0: 1, 1: 2, 2: 2, 3: 3, 4: 3, 5: 4, 6: 4, 7: 5, 8: 5}
SECT_JOB = {"飘渺宫": 0, "无花岛": 1, "铁血门": 2, "天魔教": 3, "逍遥派": 4, "轩辕社": 5}


def _int(v: str) -> int:
    v = (v or "").strip()
    if not v:
        return 0
    try:
        return int(float(v))
    except ValueError:
        return 0


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--dry-run", action="store_true")
    args = ap.parse_args(argv)

    with open(SRC_CSV, encoding="utf-8-sig", newline="") as fh:
        reader = csv.DictReader(fh)
        fieldnames = list(reader.fieldnames or [])
        rows = list(reader)

    filled_count = 0
    for r in rows:
        tier = int(r["tier"])
        sect = r["sect"]
        slot = r["slot"]
        if not (r.get("name") or "").strip():
            prefix = BAGUA_SETS[tier][sect]
            suffix = WEAPON_SUFFIX[sect] if slot == "武器" else SLOT_SUFFIX[slot]
            r["name"] = prefix + suffix
            r["name_source"] = "derived_bagua"
            filled_count += 1

    # 写出补全后的 CSV 到 work/out/zjh_live 与 采集数据/02_装备
    for out_dir in (LIVE_DIR, COLLECTED_EQ):
        out_csv = os.path.join(out_dir, "equip_table_completed.csv")
        with open(out_csv, "w", encoding="utf-8-sig", newline="") as fh:
            w = csv.DictWriter(fh, fieldnames=fieldnames)
            w.writeheader()
            w.writerows(rows)
        print("wrote", out_csv, f"rows={len(rows)} newly_named={filled_count}")

    if args.dry_run:
        return 0

    items = json.load(open(ITEMS_CONF, encoding="utf-8"))
    bak = ITEMS_CONF + ".bak_eq594"
    if not os.path.exists(bak):
        shutil.copy2(ITEMS_CONF, bak)

    added = 0
    updated = 0
    for r in rows:
        eid = int(r["id"])
        key = str(eid)
        tier = int(r["tier"])
        sect = r["sect"]
        slot = r["slot"]
        equip_slot, icon = SLOT_META[slot]
        req_lv = TIER_LEVEL[tier]

        hp = _int(r.get("最大气血值")) or _int(r.get("最大气血值·实际"))
        mp = _int(r.get("最大内力值")) or _int(r.get("最大内力值·实际"))
        armor = _int(r.get("护甲")) or _int(r.get("护甲·实际"))
        mres = _int(r.get("内抗")) or _int(r.get("内抗·实际"))
        out_atk = _int(r.get("最大外功攻击力"))
        in_atk = _int(r.get("最大内功攻击力"))
        out_crit = _int(r.get("外功暴击等级")) or _int(r.get("外暴击等级"))
        in_crit = _int(r.get("内功暴击等级")) or _int(r.get("内暴击等级"))
        out_hit = _int(r.get("外功命中等级")) or _int(r.get("外命中等级"))
        in_hit = _int(r.get("内功命中等级")) or _int(r.get("内命中等级"))

        atk = max(out_atk, in_atk)
        defense = armor + mres // 2
        crit = max(out_crit, in_crit)
        gear_score = max(20, atk * 2 + defense * 2 + hp // 5 + crit * 6 + req_lv * 8)
        price = max(150, (tier + 1) * (tier + 1) * 400 + gear_score * 3)

        parts = []
        if atk:
            parts.append(f"攻击 +{atk}")
        if defense:
            parts.append(f"防御 +{defense}")
        if hp:
            parts.append(f"气血 +{hp}")
        if mp:
            parts.append(f"内力 +{mp}")
        if crit:
            parts.append(f"暴击 +{crit}")
        stat_str = "、".join(parts) if parts else "基础防护"
        desc = f"{sect} {tier}档{slot}（{req_lv}级可装备），{stat_str}。"

        entry = {
            "type": 0,
            "id": eid,
            "name": r["name"],
            "icon": icon,
            "level": req_lv,
            "color": TIER_COLOR[tier],
            "can_use": 1,
            "flags": 0,
            "num": 1,
            "sub_type": SECT_JOB[sect],
            "equip_slot": equip_slot,
            "tier": tier,
            "sect": sect,
            "job": SECT_JOB[sect],
            "attack": atk,
            "defense": defense,
            "hp_bonus": hp,
            "mp_bonus": mp,
            "crit": crit,
            "hit": max(out_hit, in_hit),
            "gear_score": gear_score,
            "price": price,
            "desc": desc,
            "source": "live_equip" if r["name_source"] != "derived_bagua" else "live_stats_derived_name",
        }
        if key in items:
            updated += 1
        else:
            added += 1
        items[key] = entry

    tmp = ITEMS_CONF + ".tmp"
    with open(tmp, "w", encoding="utf-8", newline="") as fh:
        json.dump(items, fh, ensure_ascii=False, indent=1)
    os.replace(tmp, ITEMS_CONF)
    print(f"updated {ITEMS_CONF}: total={len(items)} added={added} updated={updated}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
