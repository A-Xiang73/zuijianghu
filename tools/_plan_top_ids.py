# -*- coding: utf-8 -*-
"""离线：汇总已采角色 + 排行榜候选，按等级/战力排出下一批 cmd54 目标。"""
from __future__ import annotations

import glob
import json
import os

BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "work", "out", "zjh_live")


def main() -> int:
    probed = set()
    for f in glob.glob(os.path.join(BASE, "role_info_probe*.json")):
        d = json.load(open(f, encoding="utf-8"))
        for it in d.get("results", []):
            if (it.get("parsed") or {}).get("status") == 1:
                probed.add(it["roleId"])
    rows = {}
    for name in ("ranking_pages_t1.json", "ranking_pages_t1b.json"):
        p = os.path.join(BASE, name)
        if not os.path.exists(p):
            continue
        d = json.load(open(p, encoding="utf-8"))
        for pg in d["pages"].values():
            for r in pg.get("rows", []):
                try:
                    lv = int(r["cells"][2])
                    pw = int(r["cells"][1])
                except (ValueError, IndexError):
                    continue
                rows[r["roleId"]] = (r["cells"][0], lv, pw)
    cand = [(rid, v[1], v[2], v[0]) for rid, v in rows.items() if rid not in probed]
    cand.sort(key=lambda x: (-x[1], -x[2]))
    print("probed", len(probed), "rank rows", len(rows), "candidates", len(cand))
    for c in cand[:15]:
        print(c)
    json.dump({"probed": sorted(probed), "candidates": cand},
              open(os.path.join(BASE, "_cand_ids.json"), "w", encoding="utf-8"),
              ensure_ascii=False, indent=1)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
