# -*- coding: utf-8 -*-
"""用 live_maps_final.json 回填 audit 中被误覆盖的场景记录。

背景：刷怪脚本调用 scan_current_scene 时，若该图 Cmd133 瞬移被服务端丢弃，
会把 rec 覆盖成 monsters=0 且 snapshots 全是 0（1014 就这样丢过 67 只）。
final 里的数据是历史多轮快照最大值的汇总，权威；这里反向回填 audit。

用法：python tools/_repair_audit_from_final.py [scene,...]
"""
import json
import os
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
AUDIT = os.path.join(BASE, "work", "out", "live_maps_audit.json")
FINAL = os.path.join(BASE, "work", "out", "live_maps_final.json")


def main() -> int:
    final = json.load(open(FINAL, encoding="utf-8"))
    audit = json.load(open(AUDIT, encoding="utf-8"))
    targets = [s.strip() for s in sys.argv[1].split(",")] if len(sys.argv) > 1 else list(final["scenes"])
    fixed = 0
    for sid in targets:
        fs = final["scenes"].get(sid)
        as_ = audit["scenes"].get(sid)
        if not fs or not as_:
            continue
        f_groups = fs.get("monsterGroups") or []
        a_groups = as_.get("monsterGroups") or []
        f_total = int(fs.get("monsterTotal") or 0)
        a_total = int(as_.get("monsterTotal") or len(as_.get("monsters") or []))
        if f_total <= a_total:
            continue
        # final 的 spawns 转 audit monsters 结构
        mons = []
        for m in fs.get("spawns") or []:
            mons.append({
                "id": 0,
                "name": m["name"],
                "x": m["x"],
                "y": m["y"],
                "objId": m.get("obj_id") or m.get("objId") or 0,
                "imgs": m.get("imgs") or [],
                "grade": m.get("grade") or 0,
                "maxHp": m.get("hp") or m.get("maxHp") or 0,
                "speed": m.get("speed") or 28,
            })
        snaps = list(as_.get("snapshots") or [])
        snaps.append({
            "at": time.strftime("%Y-%m-%d %H:%M:%S"),
            "probes": -1,
            "monsterTotal": f_total,
            "groups": [[g["name"], int(g["count"])] for g in f_groups],
            "note": "restored from live_maps_final",
        })
        as_["monsters"] = mons
        as_["monsterTotal"] = f_total
        as_["monsterGroups"] = f_groups
        as_["snapshots"] = snaps[-12:]
        if not as_.get("npcs") and fs.get("npcs"):
            as_["npcs"] = fs["npcs"]
            as_["npcCount"] = len(fs["npcs"])
        fixed += 1
        print(f"repaired {sid} {fs['liveName']}: {a_total} -> {f_total}")
    if fixed:
        json.dump(audit, open(AUDIT, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
    print("fixed", fixed)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
