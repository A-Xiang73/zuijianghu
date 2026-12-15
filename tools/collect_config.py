#!/usr/bin/env python3
"""collect_config.py — 采集醉江湖商城 / 武器 / 技能 / 任务配置。

数据源：
    server/config/items.json     物品（含武器、防具、药品）
    server/config/skills.json    技能（learned 数组）
    server/config/quests.json    任务
    server/game/handlers/activity.py  商城一级分类与分类商品（AST 静态解析）

输出（默认 work/out/zjh_config/）：
    summary.json  weapons.csv  armors.csv  skills.csv  quests.csv
    shop_menu.csv  items_all.csv

用法：
    python tools/collect_config.py
    python tools/collect_config.py --out work/out/zjh_config --probe
"""

from __future__ import annotations

import argparse
import ast
import csv
import json
import os
import sys
import time

if hasattr(sys.stdout, "reconfigure"):
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    sys.stderr.reconfigure(encoding="utf-8", errors="replace")

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CONFIG = os.path.join(BASE, "server", "config")
ACTIVITY = os.path.join(BASE, "server", "game", "handlers", "activity.py")


def load_json(name: str) -> dict:
    with open(os.path.join(CONFIG, name), encoding="utf-8") as f:
        return json.load(f)


def parse_shop() -> tuple[list[tuple[int, str]], dict[int, tuple[int, ...]]]:
    """从 activity.py 静态解析 SHOP_MENU / SHOP_MENU_ITEMS，不执行服务端代码。"""
    with open(ACTIVITY, encoding="utf-8") as f:
        tree = ast.parse(f.read())
    menu: list[tuple[int, str]] = []
    items: dict[int, tuple[int, ...]] = {}
    for node in tree.body:
        if isinstance(node, ast.AnnAssign):
            target, value = node.target, node.value
        elif isinstance(node, ast.Assign) and len(node.targets) == 1:
            target, value = node.targets[0], node.value
        else:
            continue
        if not isinstance(target, ast.Name):
            continue
        if target.id == "SHOP_MENU":
            menu = [(int(a), str(b)) for a, b in ast.literal_eval(value)]
        elif target.id == "SHOP_MENU_ITEMS":
            raw = ast.literal_eval(value)
            items = {int(k): tuple(int(x) for x in v) for k, v in raw.items()}
    return menu, items


def write_csv(path: str, rows: list[dict], fields: list[str]) -> None:
    with open(path, "w", encoding="utf-8-sig", newline="") as f:
        writer = csv.DictWriter(f, fieldnames=fields, extrasaction="ignore")
        writer.writeheader()
        writer.writerows(rows)


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--out", default=os.path.join(BASE, "work", "out", "zjh_config"))
    ap.add_argument("--probe", action="store_true", help="附认证服连通性探测")
    args = ap.parse_args()
    os.makedirs(args.out, exist_ok=True)

    items = load_json("items.json")
    skills = load_json("skills.json")
    quests = load_json("quests.json")
    menu, shop_items = parse_shop()

    item_rows = []
    for key, item in items.items():
        item_rows.append({
            "id": item.get("id", key),
            "name": item.get("name", ""),
            "type": item.get("type"),
            "sub_type": item.get("sub_type"),
            "equip_slot": item.get("equip_slot"),
            "level": item.get("level"),
            "price": item.get("price"),
            "attack": item.get("attack"),
            "heal": item.get("heal"),
            "mp_heal": item.get("mp_heal"),
            "can_use": item.get("can_use"),
            "desc": item.get("desc", ""),
        })
    item_rows.sort(key=lambda r: int(r["id"]))

    weapons = [r for r in item_rows if r["equip_slot"] == 4]
    armors = [r for r in item_rows if r["equip_slot"] not in (None, 4)]

    skill_rows = []
    for s in skills.get("learned", []):
        skill_rows.append({
            "id": s.get("id"),
            "name": s.get("name"),
            "max_level": s.get("max_level"),
            "limit_level": s.get("limit_level"),
            "cd": s.get("cd"),
            "mp": s.get("mp"),
            "mult": s.get("mult"),
            "range": s.get("range"),
            "aoe": s.get("aoe"),
            "crit_rate": s.get("crit_rate"),
            "action_id": s.get("action_id"),
            "desc": s.get("desc", ""),
        })
    skill_rows.sort(key=lambda r: int(r["id"]))

    quest_rows = []
    for key, q in quests.items():
        quest_rows.append({
            "id": q.get("id", key),
            "type": q.get("type"),
            "name": q.get("name"),
            "npc": q.get("npc_name"),
            "total": q.get("total"),
            "unit": q.get("unit"),
            "reward_exp": q.get("reward_exp"),
            "reward_money": q.get("reward_money"),
            "reward_item_id": q.get("reward_item_id"),
            "reward_item_num": q.get("reward_item_num"),
            "prereq": q.get("prereq"),
            "summary": q.get("summary", ""),
        })
    quest_rows.sort(key=lambda r: int(r["id"]))

    shop_rows = []
    menu_name = {mid: name for mid, name in menu}
    for mid, ids in shop_items.items():
        for gid in ids:
            item = items.get(str(gid), {})
            shop_rows.append({
                "menu_id": mid,
                "menu_name": menu_name.get(mid, ""),
                "goods_id": gid,
                "goods_name": item.get("name", ""),
                "type": item.get("type"),
                "level": item.get("level"),
                "price": item.get("price"),
                "currency": "银两" if int(item.get("price", 0)) > 0 else "",
                "desc": item.get("desc", ""),
            })
    shop_rows.sort(key=lambda r: (r["menu_id"], r["goods_id"]))

    write_csv(os.path.join(args.out, "items_all.csv"), item_rows,
              ["id", "name", "type", "sub_type", "equip_slot", "level", "price",
               "attack", "heal", "mp_heal", "can_use", "desc"])
    write_csv(os.path.join(args.out, "weapons.csv"), weapons,
              ["id", "name", "equip_slot", "level", "attack", "price", "desc"])
    write_csv(os.path.join(args.out, "armors.csv"), armors,
              ["id", "name", "equip_slot", "level", "attack", "heal", "price", "desc"])
    write_csv(os.path.join(args.out, "skills.csv"), skill_rows,
              ["id", "name", "max_level", "limit_level", "cd", "mp", "mult",
               "range", "aoe", "crit_rate", "action_id", "desc"])
    write_csv(os.path.join(args.out, "quests.csv"), quest_rows,
              ["id", "type", "name", "npc", "total", "unit", "reward_exp",
               "reward_money", "reward_item_id", "reward_item_num", "prereq", "summary"])
    write_csv(os.path.join(args.out, "shop_menu.csv"), shop_rows,
              ["menu_id", "menu_name", "goods_id", "goods_name", "type", "level",
               "price", "currency", "desc"])

    summary = {
        "generated_at": time.strftime("%Y-%m-%d %H:%M:%S"),
        "source": {
            "items": "server/config/items.json",
            "skills": "server/config/skills.json",
            "quests": "server/config/quests.json",
            "shop": "server/game/handlers/activity.py",
        },
        "counts": {
            "items": len(item_rows),
            "weapons": len(weapons),
            "armors": len(armors),
            "skills": len(skill_rows),
            "quests": len(quest_rows),
            "shop_categories": len(menu),
            "shop_goods": len(shop_rows),
        },
        "shop_categories": [{"id": mid, "name": name, "goods": list(shop_items.get(mid, ()))}
                            for mid, name in menu],
    }

    if args.probe:
        sys.path.insert(0, os.path.join(BASE, "tools"))
        from zjh_register import probe  # 复用同一套探测逻辑
        summary["probe"] = [
            probe("127.0.0.1", 29001, 5),
            probe("pay.zjh.open91.cc.cd", 29001, 5),
        ]

    with open(os.path.join(args.out, "summary.json"), "w", encoding="utf-8") as f:
        json.dump(summary, f, ensure_ascii=False, indent=2)

    print(json.dumps(summary["counts"], ensure_ascii=False, indent=2))
    print("输出目录:", args.out)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
