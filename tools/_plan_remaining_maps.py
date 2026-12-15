# -*- coding: utf-8 -*-
"""未还原地图规划表：对比客户端 183 场景、原服已采快照、驿站等级门槛。

输出 work/out/restore_plan.json 与 restore_plan.md：
  - 每张主线图（1001-1121）的已采/未采状态
  - 从已采图出发的连通路径（按 scenes.json areas）
  - 驿站 minGrade 与相邻已采图野怪等级推出的参考解锁等级
  - 分组：当前等级可达 / 20 级 / 40 级 / 60 级
"""
from __future__ import annotations

import json
import os
from collections import deque

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SCENES = os.path.join(BASE, "server", "config", "scenes.json")
FINAL = os.path.join(BASE, "work", "out", "live_maps_final.json")
STATION = os.path.join(BASE, "work", "out", "station_table.json")
OUT_JSON = os.path.join(BASE, "work", "out", "restore_plan.json")
OUT_MD = os.path.join(BASE, "work", "out", "restore_plan.md")

# 驿站 minGrade 直接映射到场景；其余图按入口所在世界地图与邻居怪等级估值
STATION_SCENE = {
    1: 1003, 2: 1004, 3: 1005, 4: 1006, 5: 1007, 6: 1008,
    7: 1009, 8: 1010, 9: 1011, 121: 1016, 122: 1017, 123: 1026,
}


def main() -> int:
    scn = json.load(open(SCENES, encoding="utf-8"))["scenes"]
    final = json.load(open(FINAL, encoding="utf-8"))
    station = json.load(open(STATION, encoding="utf-8"))
    done = {int(k) for k in final.get("scenes", {})}
    grade = int(station.get("grade") or 0)
    min_grade = {}
    for row in station.get("rows", []):
        sid = STATION_SCENE.get(int(row["idx"]))
        if sid:
            min_grade[sid] = int(row["minGrade"])

    # 连通图（只走 areas）
    adj: dict[int, list[tuple[int, int]]] = {}
    for sid, sc in scn.items():
        i = int(sid)
        for a in sc.get("areas", []):
            adj.setdefault(i, []).append((int(a["id"]), int(a["target"])))

    # BFS：从当前已采图集合扩散，记录到达每张图的最短边链
    origin = 1007
    path_to: dict[int, list[str]] = {origin: []}
    q = deque([origin])
    while q:
        cur = q.popleft()
        for area, tgt in adj.get(cur, []):
            if tgt in path_to:
                continue
            if tgt not in scn:
                continue
            path_to[tgt] = path_to[cur] + [f"{cur}:gate{area}->{tgt}"]
            q.append(tgt)

    rows = []
    for sid in sorted(int(k) for k in scn):
        if not (1001 <= sid <= 1121):
            continue
        sc = scn[str(sid)]
        rows.append({
            "sceneId": sid,
            "name": sc.get("name"),
            "worldMap": sc.get("world_map"),
            "done": sid in done,
            "minGrade": min_grade.get(sid),
            "path": path_to.get(sid),
            "areas": [(int(a["id"]), int(a["target"]), a.get("name")) for a in sc.get("areas", [])],
        })

    # 相邻已采图的怪等级作为参考等级（未在驿站表中的图）
    mon_lv = {}
    for sid, sc in final.get("scenes", {}).items():
        lvs = [int(g.get("grade") or 0) for g in sc.get("monsterGroups", []) if int(g.get("grade") or 0) > 0]
        if lvs:
            mon_lv[int(sid)] = min(lvs)
    for r in rows:
        if r["minGrade"] is None:
            cand = [mon_lv[t] for _a, t, _n in [(0, x, "") for x in []]]
            neigh = [mon_lv[int(a[1])] for a in r["areas"] if int(a[1]) in mon_lv]
            if neigh:
                # 入口图怪等级下限 ≈ 本图解锁等级（原服按级区推进）
                r["refGrade"] = min(neigh)
            else:
                r["refGrade"] = None
        else:
            r["refGrade"] = r["minGrade"]

    def bucket(r):
        g = r["refGrade"]
        if r["done"]:
            return "done"
        if g is None:
            return "unknown"
        if g <= grade:
            return "now"
        if g <= 20:
            return "lv20"
        if g <= 40:
            return "lv40"
        return "lv60"

    for r in rows:
        r["bucket"] = bucket(r)

    groups = {}
    for r in rows:
        groups.setdefault(r["bucket"], []).append(r)

    out = {"grade": grade, "doneCount": len(done), "mainCount": len(rows), "groups": groups}
    with open(OUT_JSON, "w", encoding="utf-8", newline="\n") as fh:
        json.dump(out, fh, ensure_ascii=False, indent=2)
        fh.write("\n")

    label = {
        "done": "已还原", "now": f"当前 Lv{grade} 可达", "lv20": "需 Lv20",
        "lv40": "需 Lv40", "lv60": "需 Lv60", "unknown": "等级未知",
    }
    lines = [f"# 主线地图还原规划（当前 Lv{grade}，已采 {len(done)}/183）", ""]
    for key in ["now", "lv20", "lv40", "lv60", "unknown", "done"]:
        items = groups.get(key) or []
        lines.append(f"## {label[key]}（{len(items)} 图）")
        lines.append("")
        lines.append("| 场景 | 名称 | 世界 | 参考等级 | 到达路径 |")
        lines.append("|---|---|---|---|---|")
        for r in items:
            path = " → ".join(r["path"]) if r["path"] else "—"
            lines.append(f"| {r['sceneId']} | {r['name']} | {r['worldMap']} | {r['refGrade'] or '—'} | {path} |")
        lines.append("")
    with open(OUT_MD, "w", encoding="utf-8", newline="\n") as fh:
        fh.write("\n".join(lines) + "\n")

    for key in ["now", "lv20", "lv40", "lv60", "unknown", "done"]:
        items = groups.get(key) or []
        print(f"{label[key]}: {len(items)} -> {[r['sceneId'] for r in items][:20]}")
    print("saved", OUT_MD)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
