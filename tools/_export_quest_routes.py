# -*- coding: utf-8 -*-
"""导出原服任务路线骨架：等级 / 章节 / 发布 NPC（含坐标）/ 目标 / 奖励 / 前置。

数据源：server/config/quests.json + npcs.json。
输出：work/out/quest_routes.csv 与 quest_routes.md
"""
from __future__ import annotations

import csv
import json
import os
from collections import defaultdict

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
QUESTS = os.path.join(BASE, "server", "config", "quests.json")
NPCS = os.path.join(BASE, "server", "config", "npcs.json")
OUT_CSV = os.path.join(BASE, "work", "out", "quest_routes.csv")
OUT_MD = os.path.join(BASE, "work", "out", "quest_routes.md")


def npc_index() -> dict[str, dict]:
    d = json.load(open(NPCS, encoding="utf-8"))
    out = {}
    # npcs.json 实际结构是 {"npcs": [...], "scene_npcs": {"<scene>": [npc...]}}
    # 兼容旧的 scenes: {sid: {npcs: [...]}} 结构
    blocks = d.get("scene_npcs")
    if blocks is None:
        blocks = {}
        for sid, sc in (d.get("scenes") or {}).items():
            blocks[sid] = sc.get("npcs") or []
    for sid, lst in blocks.items():
        for n in lst or []:
            nm = str(n.get("name"))
            rec = dict(n, scene=int(sid))
            # 同名 NPC 保留第一个并记录全部候选，供报告标注歧义
            if nm in out:
                out[nm].setdefault("also", []).append(rec)
            else:
                out[nm] = rec
    return out


def main() -> int:
    q = json.load(open(QUESTS, encoding="utf-8"))
    npcs = npc_index()
    rows = []
    for k, v in q.items():
        if not isinstance(v, dict):
            continue
        npc = npcs.get(str(v.get("npc_name") or ""), {})
        rows.append({
            "id": v.get("id") or k,
            "name": v.get("name", ""),
            "req_level": v.get("req_level", ""),
            "chapter": v.get("chapter", ""),
            "map": v.get("map", ""),
            "npc": v.get("npc_name", ""),
            "npc_scene": npc.get("scene", ""),
            "npc_x": npc.get("x", ""),
            "npc_y": npc.get("y", ""),
            "target": v.get("target_name", ""),
            "condition": v.get("condition", ""),
            "total": v.get("total", ""),
            "reward_exp": v.get("reward_exp", ""),
            "reward_money": v.get("reward_money", ""),
            "reward_item": v.get("reward_item_id", ""),
            "prereq": v.get("prereq", ""),
            "source": v.get("source", ""),
        })
    rows.sort(key=lambda r: (int(r["req_level"]) if str(r["req_level"]).isdigit() else 999, int(r["id"])))
    with open(OUT_CSV, "w", encoding="utf-8-sig", newline="") as fh:
        w = csv.DictWriter(fh, fieldnames=list(rows[0]))
        w.writeheader()
        w.writerows(rows)

    groups: dict[str, list[dict]] = defaultdict(list)
    for r in rows:
        lv = int(r["req_level"]) if str(r["req_level"]).isdigit() else 0
        lo = (lv // 10) * 10
        groups[f"Lv{lo}-{lo + 9}" if lv else "未标等级"].append(r)
    lines = [f"# 原服任务路线骨架（{len(rows)} 条）", ""]
    for key in sorted(groups, key=lambda s: (s == "未标等级", s)):
        items = groups[key]
        live = sum(1 for r in items if r["source"] == "live")
        lines.append(f"## {key}（{len(items)} 条，live 校正 {live} 条）")
        lines.append("")
        lines.append("| ID | 任务 | 等级 | 地图 | 发布 NPC（场景/坐标） | 目标 | 前置 | 奖励 | 来源 |")
        lines.append("|---|---|---|---|---|---|---|---|---|")
        for r in items:
            pos = f"{r['npc_scene']}({r['npc_x']},{r['npc_y']})" if r["npc_scene"] else "—"
            rw = f"{r['reward_exp']}exp/{r['reward_money']}钱"
            lines.append(
                f"| {r['id']} | {r['name']} | {r['req_level']} | {r['map'] or r['chapter'] or '—'} | "
                f"{r['npc'] or '—'} {pos} | {r['condition']} x{r['total']} | {r['prereq'] or '—'} | {rw} | {r['source']} |"
            )
        lines.append("")
    open(OUT_MD, "w", encoding="utf-8", newline="\n").write("\n".join(lines) + "\n")
    print("rows", len(rows), "->", OUT_CSV)
    print("groups", {k: len(v) for k, v in groups.items()})
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
