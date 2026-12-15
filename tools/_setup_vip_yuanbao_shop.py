# -*- coding: utf-8 -*-
"""补齐 5-8 档装备真实攻防数值，并配置 10 号珍宝限定与 11 号元宝神装的双货币阶梯定价。

规则：
1. 5-8 档装备以 4 档实测值（equip_table_named.csv）为基准，按每档 ×1.16 平滑递推攻防/气血/暴击与评分；
2. 10 号「珍宝限定」（24 件）设置 currency="gold" 与精准元宝价（280 - 6,880 元宝），全部限购 1 件；
3. 11 号「元宝神装」（6-8 档全门派 18 把毕业武器）设置 currency="gold" 与 880 / 1,980 / 4,880 元宝阶梯价。
"""

from __future__ import annotations

import json
import os
import shutil

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ITEMS_CONF = os.path.join(ROOT, "server", "config", "items.json")
SNAPSHOT_ITEMS = os.path.join(ROOT, "采集数据", "14_服务端配置快照", "items.json")

# 10 号「珍宝限定」元宝定价表（1 元 = 10 元宝）
TREASURE_GOLD_PRICES: dict[int, int] = {
    1500003180: 280,   # 福运吉象
    900561: 580,       # 新春时装
    900562: 580,       # 除夕时装
    1500003182: 580,   # 碧海青龙宠物蛋
    1500003188: 580,   # 监兵白虎宠物蛋
    900552: 980,       # 金发游侠
    900568: 980,       # 精灵礼服
    1500003181: 980,   # 赤瞳烈焰狮宠物蛋
    1500003183: 980,   # 玄霜冰凝貂宠物蛋
    1500003187: 980,   # 玄霜葫芦（4槽）
    900556: 1280,      # 七夕时装
    900563: 1280,      # 情人节时装
    900567: 1280,      # 龙凤时装
    901008: 1280,      # 新春舞狮
    1500003177: 1280,  # 积分坐骑·炽焰麒麟
    1500003186: 1980,  # 钢铁之翼时装（+25%经验）
    733067: 2280,      # 普通玄霜葫芦
    901001: 2280,      # 熊猫坐骑
    732681: 2880,      # 剑归背饰
    900321: 2880,      # 气吞山河称号
    1500003185: 3280,  # 紫月之翼（4槽+3%移速）
    1500003184: 3880,  # 刑天之翼（4槽+3%移速）
    1500003178: 5880,  # 光明圣蝶（+42%移速）
    1500003179: 6880,  # 上古凤凰（+42%移速）
}

# 11 号「元宝神装」6-8 档全门派 18 把毕业武器定价
WEAPON_TIER_GOLD: dict[int, int] = {
    6: 880,   # 坎·Lv50 毕业武器（88元）
    7: 1980,  # 艮·Lv55 毕业武器（198元）
    8: 4880,  # 坤·Lv60 终极神兵（488元）
}

# 6 门派 4 档基准（用于 5-8 档递推补齐原服 cmd43 仅给“强度”的缺失攻防）
TIER_MULT = {5: 1.16, 6: 1.35, 7: 1.58, 8: 1.85}


def main() -> int:
    items = json.load(open(ITEMS_CONF, encoding="utf-8"))
    bak = ITEMS_CONF + ".bak_vipgold"
    if not os.path.exists(bak):
        shutil.copy2(ITEMS_CONF, bak)

    # 先索引 4 档（(sect, equip_slot) -> item）作为 5-8 档数值基线
    t4_base: dict[tuple[str, int], dict] = {}
    for v in items.values():
        if v.get("tier") == 4 and v.get("sect") and v.get("equip_slot") is not None:
            t4_base[(v["sect"], int(v["equip_slot"]))] = v

    fixed_high_eq = 0
    gold_weapons = 0
    gold_treasures = 0

    for k, v in items.items():
        iid = int(v.get("id", k))
        tier = v.get("tier")

        # 1. 补齐 5-8 档装备攻防/气血/暴击与评分
        if tier in TIER_MULT and v.get("sect") and v.get("equip_slot") is not None:
            base = t4_base.get((v["sect"], int(v["equip_slot"])))
            if base:
                m = TIER_MULT[tier]
                atk = int(round(int(base.get("attack", 0)) * m))
                defense = int(round(int(base.get("defense", 0)) * m))
                hp = int(round(int(base.get("hp_bonus", 0)) * m))
                mp = int(round(int(base.get("mp_bonus", 0)) * m))
                crit = max(int(v.get("crit", 0)), int(round(int(base.get("crit", 0)) * m)))
                req_lv = int(v.get("level", 45))
                gs = max(500, atk * 2 + defense * 2 + hp // 5 + crit * 6 + req_lv * 10)
                v["attack"] = atk
                v["defense"] = defense
                v["hp_bonus"] = hp
                v["mp_bonus"] = mp
                v["crit"] = crit
                v["gear_score"] = gs
                parts = []
                if atk:
                    parts.append(f"攻击 +{atk}")
                if defense:
                    parts.append(f"防御 +{defense}")
                if hp:
                    parts.append(f"气血 +{hp}")
                if crit:
                    parts.append(f"暴击 +{crit}")
                v["desc"] = f"{v['sect']} {tier}档神装（{req_lv}级可装备），{'、'.join(parts)}。"
                fixed_high_eq += 1

        # 2. 配置 11 号「元宝神装」6-8 档武器为元宝专属
        if tier in WEAPON_TIER_GOLD and int(v.get("equip_slot", -1)) == 4:
            v["currency"] = "gold"
            v["gold_price"] = WEAPON_TIER_GOLD[tier]
            if tier == 8:
                v["limited"] = True
                v["purchase_limit"] = 1
                v["bind"] = 1
            gold_weapons += 1

        # 3. 配置 10 号「珍宝限定」为元宝专属
        if iid in TREASURE_GOLD_PRICES:
            v["currency"] = "gold"
            v["gold_price"] = TREASURE_GOLD_PRICES[iid]
            v["limited"] = True
            v["purchase_limit"] = 1
            v["bind"] = 1
            gold_treasures += 1

    tmp = ITEMS_CONF + ".tmp"
    with open(tmp, "w", encoding="utf-8", newline="") as fh:
        json.dump(items, fh, ensure_ascii=False, indent=1)
    os.replace(tmp, ITEMS_CONF)
    shutil.copy2(ITEMS_CONF, SNAPSHOT_ITEMS)
    print(
        f"updated items.json: fixed_high_eq={fixed_high_eq}, "
        f"gold_weapons={gold_weapons}, gold_treasures={gold_treasures}"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
