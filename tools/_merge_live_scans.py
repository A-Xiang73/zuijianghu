#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""合并两份 live_maps_audit.json 的扫描结果（按精灵 id 并集，重新统计怪物分组）。

原服野怪会巡逻移动，单次 AOI 扫描存在漏计；多次扫描按 id 取并集可逼近真实刷新量。

用法：
    python tools/_merge_live_scans.py --base work/out/live_maps_audit.json \
        --extra work/out/live_maps_audit.bak_before_rescan.json --write
"""

from __future__ import annotations

import argparse
import json
import os

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))


def regroup(monsters: list[dict]) -> list[dict]:
    groups: dict[tuple, dict] = {}
    for m in monsters:
        key = (
            str(m["name"]),
            int(m["objId"]),
            tuple(int(v) for v in (m.get("imgs") or [])),
            int(m.get("grade", 0)),
            int(m.get("maxHp", 0)),
        )
        g = groups.setdefault(
            key,
            {
                "name": str(m["name"]),
                "objId": int(m["objId"]),
                "imgs": [int(v) for v in (m.get("imgs") or [])],
                "grade": int(m.get("grade", 0)),
                "maxHp": int(m.get("maxHp", 0)),
                "speed": int(m.get("speed", 28)),
                "count": 0,
            },
        )
        g["count"] += 1
    return sorted(groups.values(), key=lambda x: (x["grade"], x["name"]))


def merge_scene(old: dict, new: dict) -> dict:
    # NPC 静止，直接按 id 并集；怪物按 id 并集
    npcs = {int(n["id"]): n for n in old.get("npcs", [])}
    for n in new.get("npcs", []):
        npcs[int(n["id"])] = n
    mons = {int(m["id"]): m for m in old.get("monsters", [])}
    for m in new.get("monsters", []):
        mons[int(m["id"])] = m
    monsters = sorted(mons.values(), key=lambda x: (x["name"], x["id"]))
    rec = dict(new)
    rec["npcs"] = sorted(npcs.values(), key=lambda x: (x["name"], x["id"]))
    rec["npcCount"] = len(rec["npcs"])
    rec["monsters"] = monsters
    rec["monsterTotal"] = len(monsters)
    rec["monsterGroups"] = regroup(monsters)
    if not rec.get("portals") and old.get("portals"):
        rec["portals"] = old["portals"]
    if not rec.get("cmd9") and old.get("cmd9"):
        rec["cmd9"] = old["cmd9"]
    rec["mergedFrom"] = [old.get("probeCount"), new.get("probeCount")]
    return rec


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--base", default=os.path.join(BASE, "work", "out", "live_maps_audit.json"))
    ap.add_argument("--extra", required=True)
    ap.add_argument("--write", action="store_true")
    args = ap.parse_args(argv)

    base = json.load(open(args.base, encoding="utf-8"))
    extra = json.load(open(args.extra, encoding="utf-8"))
    changed = []
    for sid, old in extra.get("scenes", {}).items():
        if sid in base.get("scenes", {}):
            before = (base["scenes"][sid]["npcCount"], base["scenes"][sid]["monsterTotal"])
            base["scenes"][sid] = merge_scene(old, base["scenes"][sid])
            after = (base["scenes"][sid]["npcCount"], base["scenes"][sid]["monsterTotal"])
            if before != after:
                changed.append((sid, before, after))
        else:
            base["scenes"][sid] = old
            changed.append((sid, None, (old["npcCount"], old["monsterTotal"])))
    if args.write:
        tmp = args.base + ".tmp"
        with open(tmp, "w", encoding="utf-8") as fh:
            json.dump(base, fh, ensure_ascii=False, indent=2)
        os.replace(tmp, args.base)
    for sid, before, after in sorted(changed, key=lambda x: int(x[0])):
        print(f"  {sid}: {before} -> {after} (npc,mon)")
    print(f"merged {len(changed)} scenes; write={args.write}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
