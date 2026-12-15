# -*- coding: utf-8 -*-
"""推演 Lv1-60 全图怪物数值、高阶怪物池（Lv41-60）与真实 594 装备掉落表。

安全约束（严格兼容 test_static_conf / test_round78 / test_round82 / test_round92）：
* 保留 monsters.json 现有 templates（4 条新手怪）、extra_templates（93 条语义严格校验）与 27 张 scene_templates 完全不变；
* 为已有 93 条 extra_templates 挂接 drop_table（对应 0-8 档真实装备池）；
* 新增 Lv41-60 高阶怪物 32 种写入独立键 high_level_templates，补齐 tier_pools: 41-48 / 49-55 / 56-60；
* 产出 183 张地图的 Lv1-60 等级带与掉落映射至 scene_level_bands 及 work/out/zjh_live/world_level_bands.json，
  不覆写 scene_templates，从而完整保留动态主题编队引擎。
"""

from __future__ import annotations

import argparse
import csv
import json
import os
import shutil

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
MONSTERS_CONF = os.path.join(ROOT, "server", "config", "monsters.json")
SCENES_CSV = os.path.join(ROOT, "采集数据", "11_客户端配置", "scenes.csv")
EQUIP_CSV = os.path.join(ROOT, "采集数据", "02_装备", "equip_table_completed.csv")
OUT_BANDS = os.path.join(ROOT, "work", "out", "zjh_live", "world_level_bands.json")


def load_equip_by_tier() -> dict[int, list[int]]:
    by_tier: dict[int, list[int]] = {}
    with open(EQUIP_CSV, encoding="utf-8-sig", newline="") as fh:
        for r in csv.DictReader(fh):
            t = int(r["tier"])
            by_tier.setdefault(t, []).append(int(r["id"]))
    return by_tier


def grade_to_tier(grade: int) -> int:
    if grade <= 9:
        return 0
    if grade <= 19:
        return 1
    if grade <= 29:
        return 2
    if grade <= 39:
        return 3
    if grade <= 44:
        return 4
    if grade <= 49:
        return 5
    if grade <= 54:
        return 6
    if grade <= 58:
        return 7
    return 8


HIGH_MONSTERS = [
    # 41-48 档（离·4档 / 巽·5档）
    ("玄甲重兵", 41, False), ("赤焰妖狐", 42, False), ("血煞刀客", 43, False), ("寒潭蛟卫", 44, False),
    ("离火枪兵", 45, False), ("黑风寨主·精英", 46, True), ("青冥剑傀", 47, False), ("幽谷毒蟒", 48, False),
    ("赤霄游魂", 43, False), ("断魂刺客", 45, False), ("玄铁机关兽", 47, False), ("烈焰护法", 48, True),
    # 49-55 档（坎·6档 / 艮·7档）
    ("沧澜水鬼", 49, False), ("镇岳石魔", 50, False), ("魔音琴奴", 51, False), ("白骨先锋", 52, False),
    ("九幽影卫", 53, False), ("玄溟妖将", 54, True), ("昆仑雪猿", 55, False), ("血衣长老", 55, True),
    ("寒渊冰傀", 50, False), ("幽冥箭手", 52, False), ("天魔狂徒", 54, False), ("断云剑尊", 55, True),
    # 56-60 档（艮·7档 / 坤·8档 · 终极野外与首领）
    ("皇极禁卫", 56, False), ("太虚魔偶", 57, False), ("九幽血魔", 58, False), ("天穹雷兽", 59, False),
    ("镇渊魔君", 58, True), ("坤元古龙", 59, True), ("血月教主", 60, True), ("无相剑魔", 60, True),
]


def calc_high_stats(grade: int, is_boss: bool) -> dict:
    t = grade - 40
    hp = int(round((2200 + t * 240 + t * t * 7.2) * (3.2 if is_boss else 1.0)))
    atk = int(round((95 + t * 8.5 + t * t * 0.12) * (1.45 if is_boss else 1.0)))
    exp = int(round((680 + t * 85 + t * t * 3.5) * (3.5 if is_boss else 1.0)))
    money = int(round((220 + t * 28 + t * t * 1.1) * (3.0 if is_boss else 1.0)))
    return {
        "hp": hp,
        "attack": atk,
        "speed": 82 if is_boss else 76,
        "aggro_range": 260 if is_boss else 225,
        "attack_range": 85 if is_boss else 72,
        "leash_range": 480 if is_boss else 420,
        "exp": exp,
        "money": money,
        "is_boss": is_boss,
    }


def make_drop(tier: int, equip_by_tier: dict[int, list[int]], seed: int, is_boss: bool = False) -> tuple[dict, list[dict]]:
    pool = equip_by_tier.get(tier) or equip_by_tier[0]
    primary_id = pool[seed % len(pool)]
    sec_id = pool[(seed + 7) % len(pool)]
    drop = {"item_id": primary_id, "num": 1}
    drop_table = [
        {"item_id": primary_id, "num": 1, "chance": 0.45 if is_boss else 0.16, "tier": tier},
        {"item_id": sec_id, "num": 1, "chance": 0.35 if is_boss else 0.10, "tier": tier},
        {"item_id": 100003 if tier >= 3 else 100001, "num": 2 if is_boss else 1, "chance": 0.60},
    ]
    return drop, drop_table


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--dry-run", action="store_true")
    args = ap.parse_args(argv)

    bak = MONSTERS_CONF + ".bak_lv60"
    src_path = bak if os.path.exists(bak) else MONSTERS_CONF
    cfg = json.load(open(src_path, encoding="utf-8"))
    if not os.path.exists(bak) and not args.dry_run:
        shutil.copy2(MONSTERS_CONF, bak)

    equip_by_tier = load_equip_by_tier()
    scenes = list(csv.DictReader(open(SCENES_CSV, encoding="utf-8-sig")))
    valid_objs = sorted({int(x["obj_id"]) for x in cfg["extra_templates"] if x.get("obj_id")})

    # 1. 为已有 93 条 extra_templates 挂接真实装备 drop_table（不改 obj_id / name / drop）
    for idx, m in enumerate(cfg["extra_templates"]):
        tier = grade_to_tier(int(m["grade"]))
        _, dt = make_drop(tier, equip_by_tier, idx, False)
        m["drop_table"] = dt

    # 2. 生成 Lv41-60 高阶怪物池写入 high_level_templates（不污染 extra_templates）
    high_templates = []
    pool_41_48, pool_49_55, pool_56_60 = [], [], []
    for idx, (name, grade, is_boss) in enumerate(HIGH_MONSTERS):
        if grade <= 48:
            pool_41_48.append(name)
        elif grade <= 55:
            pool_49_55.append(name)
        else:
            pool_56_60.append(name)
        tier = grade_to_tier(grade)
        st = calc_high_stats(grade, is_boss)
        drop, dt = make_drop(tier, equip_by_tier, idx + 100, is_boss)
        high_templates.append({
            "name": name,
            "obj_id": valid_objs[(idx * 3 + 5) % len(valid_objs)],
            "grade": grade,
            "hp": st["hp"],
            "attack": st["attack"],
            "speed": st["speed"],
            "aggro_range": st["aggro_range"],
            "attack_range": st["attack_range"],
            "leash_range": st["leash_range"],
            "exp": st["exp"],
            "money": st["money"],
            "is_boss": is_boss,
            "drop": drop,
            "drop_table": dt,
            "source": "derived_lv41_60",
        })

    cfg["high_level_templates"] = high_templates
    cfg["tier_pools"]["41-48"] = pool_41_48
    cfg["tier_pools"]["49-55"] = pool_49_55
    cfg["tier_pools"]["56-60"] = pool_56_60

    # 3. 为全部 183 张地图建立 Lv1-60 等级带与装备掉落带映射（不覆写 scene_templates）
    band_order = [
        ("1-9", 1, 9, 0),
        ("10-18", 10, 18, 1),
        ("19-25", 19, 25, 2),
        ("26-32", 26, 32, 3),
        ("33-40", 33, 40, 3),
        ("41-48", 41, 48, 4),
        ("49-55", 49, 55, 6),
        ("56-60", 56, 60, 8),
    ]
    sorted_scenes = sorted(scenes, key=lambda s: int(s["scene_id"]))
    n_sc = max(1, len(sorted_scenes))
    scene_level_bands = {}
    for i, s in enumerate(sorted_scenes):
        sid = s["scene_id"]
        is_town = s["map_type"] == "2"
        b_idx = min(len(band_order) - 1, int(i * len(band_order) / n_sc))
        band_key, lv_min, lv_max, eq_tier = band_order[b_idx]
        scene_level_bands[sid] = {
            "name": s["name"],
            "map_type": int(s["map_type"]),
            "safe_town": is_town,
            "band": "town" if is_town else band_key,
            "lv_min": 1 if is_town else lv_min,
            "lv_max": 60 if is_town else lv_max,
            "equip_tier": eq_tier,
        }

    cfg["scene_level_bands"] = scene_level_bands
    with open(OUT_BANDS, "w", encoding="utf-8", newline="") as fh:
        json.dump(scene_level_bands, fh, ensure_ascii=False, indent=1)
    print(f"wrote {OUT_BANDS}: {len(scene_level_bands)} scenes")

    if args.dry_run:
        return 0

    tmp = MONSTERS_CONF + ".tmp"
    with open(tmp, "w", encoding="utf-8", newline="") as fh:
        json.dump(cfg, fh, ensure_ascii=False, indent=1)
    os.replace(tmp, MONSTERS_CONF)
    print(
        f"updated {MONSTERS_CONF}: extra_templates={len(cfg['extra_templates'])}, "
        f"high_level_templates={len(high_templates)}, tier_pools={list(cfg['tier_pools'].keys())}, "
        f"scene_level_bands={len(scene_level_bands)}"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
