# -*- coding: utf-8 -*-
"""校准 server/config/items.json 定价、标记限定限购商品、并补齐 Lv45-60 丹药与便利消耗品。

改动内容：
1. 修正 100004 轻功丹 0 元漏配 -> 100 银两；
2. 12 件原服积分限定商品（1500003177-1500003188，原 moneyType=5）按 1 积分 = 400 银两换算，
   避免 18-138 银两买顶级坐骑/神兽/4槽翅膀的经济倒挂，并标记 limited=True, purchase_limit=1, bind=1；
3. 12 件节日/顶级稀有外观与神器称号标记 limited=True, purchase_limit=1；
4. 平滑 0-2 档（Lv1/10/20）原服 594 装备定价，使其与旧商城同级装自然衔接；
5. 新增 10 件 Lv45-60 高阶丹药与便利功能道具（100014-100023），全部使用合法 pgg icon。
"""

from __future__ import annotations

import argparse
import json
import os
import shutil

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ITEMS_CONF = os.path.join(ROOT, "server", "config", "items.json")
SNAPSHOT_ITEMS = os.path.join(ROOT, "采集数据", "14_服务端配置快照", "items.json")

INTEGRAL_RATE = 400  # 1 积分 = 400 银两

FESTIVAL_OR_RARE_LIMITED = {
    900556,  # 七夕
    900561,  # 新春时装
    900562,  # 除夕时装
    900563,  # 情人节时装
    900567,  # 龙凤时装
    901008,  # 新春舞狮
    901001,  # 熊猫
    732681,  # 剑归
    733067,  # 普通玄霜葫芦
    900321,  # 气吞山河称号
    900552,  # 金发游侠
    900568,  # 精灵礼服
}

NEW_HIGH_SUPPLIES: list[dict] = [
    {
        "type": 1, "id": 100014, "name": "玉露琼浆", "icon": 1003, "level": 45,
        "can_use": 1, "flags": 0, "num": 1, "sub_type": 0, "heal": 600, "price": 2200,
        "desc": "四十五级高阶疗伤琼浆，使用后立即恢复气血 600 点。",
    },
    {
        "type": 1, "id": 100015, "name": "紫芝凝神丹", "icon": 1002, "level": 45,
        "can_use": 1, "flags": 0, "num": 1, "sub_type": 0, "mp_heal": 500, "price": 2200,
        "desc": "四十五级凝神灵丹，使用后立即恢复内力 500 点。",
    },
    {
        "type": 1, "id": 100016, "name": "九转还魂丹", "icon": 1003, "level": 55,
        "can_use": 1, "flags": 0, "num": 1, "sub_type": 0, "heal": 1200, "price": 3800,
        "desc": "五十五级绝品疗伤圣药，使用后立即恢复气血 1200 点。",
    },
    {
        "type": 1, "id": 100017, "name": "太清聚灵散", "icon": 1002, "level": 55,
        "can_use": 1, "flags": 0, "num": 1, "sub_type": 0, "mp_heal": 1000, "price": 3800,
        "desc": "五十五级聚灵散剂，使用后立即恢复内力 1000 点。",
    },
    {
        "type": 1, "id": 100018, "name": "天山雪莲膏", "icon": 1003, "level": 60,
        "can_use": 1, "flags": 0, "num": 1, "sub_type": 0, "heal": 1800, "mp_heal": 1500, "price": 6000,
        "desc": "六十级巅峰双回圣品，使用后立即恢复气血 1800 点、内力 1500 点。",
    },
    {
        "type": 1, "id": 100019, "name": "原地复活丹", "icon": 1001, "level": 1,
        "can_use": 1, "flags": 0, "num": 1, "sub_type": 1, "revive": 1, "price": 1200,
        "desc": "江湖救急灵丹，重伤倒地时可原地复活并恢复 60% 气血。",
    },
    {
        "type": 1, "id": 100020, "name": "双倍经验丹", "icon": 1002, "level": 1,
        "can_use": 1, "flags": 0, "num": 1, "sub_type": 2, "exp_mult": 2.0, "duration": 3600, "price": 1500,
        "desc": "服用后 1 小时内打怪获得的经验翻倍，练级必备。",
    },
    {
        "type": 2, "id": 100021, "name": "千里回城符", "icon": 2001, "level": 1,
        "can_use": 1, "flags": 0, "num": 1, "sub_type": 0, "max_stack": 99, "price": 300,
        "desc": "催动符箓瞬间返回主城安全区，行侠远游必备。",
    },
    {
        "type": 2, "id": 100022, "name": "洗髓易经丹", "icon": 2005, "level": 20,
        "can_use": 1, "flags": 0, "num": 1, "sub_type": 0, "max_stack": 10, "price": 5000,
        "desc": "脱胎换骨之奇药，可重置人物属性点与门派技能加点。",
    },
    {
        "type": 2, "id": 100023, "name": "乾坤扩容石", "icon": 2006, "level": 1,
        "can_use": 1, "flags": 0, "num": 1, "sub_type": 0, "max_stack": 10, "price": 2500,
        "desc": "蕴含须弥之力的奇石，使用后永久扩充背包容量 6 格。",
    },
]


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--dry-run", action="store_true")
    args = ap.parse_args(argv)

    items = json.load(open(ITEMS_CONF, encoding="utf-8"))
    bak = ITEMS_CONF + ".bak_price"
    if not os.path.exists(bak) and not args.dry_run:
        shutil.copy2(ITEMS_CONF, bak)

    # 1. 修正 100004 轻功丹 0 元
    if "100004" in items and int(items["100004"].get("price", 0)) <= 0:
        items["100004"]["price"] = 100

    # 2. 校准 12 件积分限定商品定价（幂等：通过 integral_cost 记录原始积分）
    integral_fixed = 0
    rare_marked = 0
    equip_smoothed = 0
    for k, v in items.items():
        iid = int(v.get("id", k))
        pmap = (v.get("_map") or {}).get("price", "")
        if "moneyType=5" in pmap:
            orig_pts = int(v.get("integral_cost") or v.get("price") or 10)
            v["integral_cost"] = orig_pts
            v["price"] = orig_pts * INTEGRAL_RATE
            v["limited"] = True
            v["purchase_limit"] = 1
            v["bind"] = 1
            integral_fixed += 1
        elif iid in FESTIVAL_OR_RARE_LIMITED:
            v["limited"] = True
            v["purchase_limit"] = 1
            v["bind"] = 1
            rare_marked += 1

        # 3. 平滑 0-2 档原服装备定价（与旧商城 Lv1/10/20 对齐）
        if v.get("source") in ("live_equip", "live_stats_derived_name"):
            tier = int(v.get("tier", 0))
            gs = int(v.get("gear_score", 100))
            if tier == 0:
                v["price"] = max(160, min(380, 140 + gs))
                equip_smoothed += 1
            elif tier == 1:
                v["price"] = max(1100, min(2400, 900 + gs))
                equip_smoothed += 1
            elif tier == 2:
                v["price"] = max(2800, min(5400, 2200 + int(gs * 1.4)))
                equip_smoothed += 1

    # 4. 补齐 10 件 Lv45-60 丹药与便利消耗品
    added_supplies = 0
    for it in NEW_HIGH_SUPPLIES:
        key = str(it["id"])
        if key not in items:
            added_supplies += 1
        items[key] = it

    print(
        f"calibrated: total={len(items)}, integral_fixed={integral_fixed}, "
        f"rare_marked={rare_marked}, equip_smoothed={equip_smoothed}, added_supplies={added_supplies}"
    )

    if args.dry_run:
        return 0

    tmp = ITEMS_CONF + ".tmp"
    with open(tmp, "w", encoding="utf-8", newline="") as fh:
        json.dump(items, fh, ensure_ascii=False, indent=1)
    os.replace(tmp, ITEMS_CONF)
    shutil.copy2(ITEMS_CONF, SNAPSHOT_ITEMS)
    print("updated", ITEMS_CONF, "and synced snapshot")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
