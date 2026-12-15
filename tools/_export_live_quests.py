# -*- coding: utf-8 -*-
"""把原服采集到的 NPC 菜单/任务清单导成独立数据文件。

输入: work/out/npc_quests_all.json
输出: work/out/live_npc_quests.json
     work/out/live_quest_ids.json  (去重后的任务 id -> 名称/发布NPC/场景)
"""
from __future__ import annotations

import json
import os

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(BASE, "work", "out")
SRC = os.path.join(OUT, "npc_quests_all.json")


def main() -> int:
    data = json.load(open(SRC, encoding="utf-8"))
    npcs = []
    quests: dict[str, dict] = {}
    for key, v in sorted(data.items(), key=lambda kv: (kv[1]["scene"], kv[1]["id"])):
        menu = v.get("menu") or {}
        groups = menu.get("groups") or []
        qs = [q for g in groups for q in g.get("quests") or []]
        npcs.append(
            {
                "scene": v["scene"],
                "npcId": v["id"],
                "name": v["name"],
                "x": v["x"],
                "y": v["y"],
                "flags": v.get("flags") or [],
                "greeting": menu.get("greeting", ""),
                "functions": menu.get("functions") or [],
                "quests": qs,
                "hasMenu": bool(menu),
            }
        )
        for q in qs:
            qid = int(q.get("id") or 0)
            if qid <= 0:
                continue
            quests.setdefault(
                str(qid),
                {"id": qid, "name": q.get("name", ""), "npc": v["name"],
                 "npcId": v["id"], "scene": v["scene"]},
            )
    with open(os.path.join(OUT, "live_npc_quests.json"), "w", encoding="utf-8") as fh:
        json.dump({"generated_at": "", "npcs": npcs}, fh, ensure_ascii=False, indent=1)
    with open(os.path.join(OUT, "live_quest_ids.json"), "w", encoding="utf-8") as fh:
        json.dump({"total": len(quests), "quests": quests}, fh, ensure_ascii=False, indent=1)
    print(f"npcs={len(npcs)} quests={len(quests)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
