#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""汇总多次原服扫描快照，生成最终地图数据 work/out/live_maps_final.json。

跨会话精灵 id 会重分配，不能按 id 并集；这里按“场景 + 怪名”取各次扫描的最大数量，
坐标从所有快照合并去重后补足。NPC 取任一完整快照（静态对象）。

用法：
    python tools/_build_live_final.py
"""

from __future__ import annotations

import json
import os

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(BASE, "work", "out")
SRC = [
    os.path.join(OUT, "live_maps_audit.json"),
    os.path.join(OUT, "live_maps_audit.bak_merge_pre.json"),
    os.path.join(OUT, "live_maps_audit.bak_before_rescan.json"),
]
FINAL = os.path.join(OUT, "live_maps_final.json")
# 服务端快照里的模板属性：用于"只扫到名字没扫到对象"的历史快照补属性
SNAP_MON = os.path.join(BASE, "采集数据", "14_服务端配置快照", "monsters.json")

# 跨图 AOI 污染：相邻地图的怪被扫进当前图，按原服归属剔除
EXCLUDE = {
    "1002": {"绿蝎"},   # 五毒山 Lv10 怪，鹤渡镇为安全镇
    "1008": {"血谷剑手"},  # 陇血谷 Lv16 怪，夷陵庙主怪为 Lv19-20
    "1007": {"赤莲卒"},  # 夷陵庙 Lv19 怪，AOI 越界扫入文笔峰
    "1015": {"银甲枪卫"},  # 南京外城城防卫兵，非野怪
}


def load_srcs() -> list[dict]:
    return [json.load(open(p, encoding="utf-8")) for p in SRC if os.path.exists(p)]


def load_tpl_attrs() -> dict[str, dict]:
    if not os.path.exists(SNAP_MON):
        return {}
    data = json.load(open(SNAP_MON, encoding="utf-8"))
    out: dict[str, dict] = {}
    for m in data.get("extra_templates") or []:
        out[str(m["name"])] = {
            "objId": int(m.get("obj_id") or 0),
            "imgs": [int(v) for v in (m.get("imgs") or [])],
            "grade": int(m.get("grade") or 0),
            "maxHp": int(m.get("hp") or 0),
            "speed": int(m.get("speed") or 28),
        }
    return out


def dist(a: tuple[int, int], b: tuple[int, int]) -> int:
    return abs(a[0] - b[0]) + abs(a[1] - b[1])


def main() -> int:
    srcs = load_srcs()
    tpl_attrs = load_tpl_attrs()
    scenes: dict[str, dict] = {}
    for src_i, src in enumerate(srcs):
        for sid, sc in src.get("scenes", {}).items():
            entry = scenes.setdefault(
                sid,
                {
                    "sceneId": int(sid),
                    "liveName": sc.get("liveName", ""),
                    "localName": sc.get("localName", ""),
                    "portals": [],
                    "npcById": {},
                    "groups": {},
                    "snapMax": {},
                    "instances": {},
                    "monByName": {},
                    "snapshots": [],
                },
            )
            if not entry["portals"] and sc.get("portals"):
                entry["portals"] = sc["portals"]
            for n in sc.get("npcs", []):
                entry["npcById"][str(n["id"])] = n
            for g in sc.get("monsterGroups", []):
                key = str(g["name"])
                cur = entry["groups"].get(key)
                if cur is None or int(g["count"]) > int(cur["count"]):
                    entry["groups"][key] = dict(g)
                entry["instances"].setdefault(key, [])
                entry["instances"][key].extend(sc.get("monsters", []))
            for m in sc.get("monsters", []):
                entry["monByName"].setdefault(str(m.get("name")), m)
            # 历史快照里的数量是"当时在场"的真实峰值，跨会话 id 重分配也能用
            for sn in sc.get("snapshots") or []:
                for pair in sn.get("groups") or []:
                    nm, c = str(pair[0]), int(pair[1])
                    entry["snapMax"][nm] = max(entry["snapMax"].get(nm, 0), c)
            entry["snapshots"].append(
                {
                    "file": os.path.basename(SRC[src_i]),
                    "monsterTotal": sc.get("monsterTotal"),
                    "groups": [(g["name"], g["count"]) for g in sc.get("monsterGroups", [])],
                }
            )

    out: dict = {"generated_at": "", "scenes": {}}
    for sid, e in sorted(scenes.items(), key=lambda kv: int(kv[0])):
        groups = []
        spawns = []
        all_names = set(e["groups"]) | set(e["snapMax"])
        for name in sorted(all_names, key=lambda n: (int(e["groups"].get(n, {}).get("grade", e["monByName"].get(n, {}).get("grade", 0))), n)):
            g = e["groups"].get(name)
            if g is None:
                m0 = e["monByName"].get(name)
                if not m0:
                    m0 = tpl_attrs.get(name)
                if not m0:
                    continue
                g = {
                    "name": name,
                    "objId": m0.get("objId", 0),
                    "imgs": m0.get("imgs", []),
                    "grade": m0.get("grade", 0),
                    "maxHp": m0.get("maxHp", 0),
                    "speed": m0.get("speed", 28),
                    "count": 0,
                }
            if name in EXCLUDE.get(sid, set()):
                continue
            count = max(int(g["count"]), int(e["snapMax"].get(name, 0)))
            pool = [
                m
                for m in e["instances"].get(name, [])
                if str(m.get("name")) == name and int(m.get("objId", -1)) == int(g["objId"])
            ]
            # 坐标去重（同一只怪在不同快照的巡逻位置可能相差几十像素）
            pts: list[tuple[int, int]] = []
            used: list[dict] = []
            for m in pool:
                p = (int(m["x"]), int(m["y"]))
                if any(dist(p, q) < 35 for q in pts):
                    continue
                pts.append(p)
                used.append(m)
            synthetic = 0
            # 完全没有实例（历史快照只剩名字/数量）时，按网格铺点，保证服务端刷新数量
            if not used:
                for k in range(count):
                    used.append({
                        "name": name,
                        "x": 240 + (k % 7) * 130,
                        "y": 240 + (k // 7) * 130,
                        "objId": int(g["objId"]),
                        "imgs": g.get("imgs") or [],
                        "grade": int(g["grade"]),
                        "maxHp": int(g["maxHp"]),
                        "speed": int(g.get("speed", 28)),
                    })
                synthetic = count
            # 实例不足时循环复用已有坐标并加偏移，保证刷新数量与原服一致
            i = 0
            while len(used) < count and used:
                base = used[i % len(pool if pool else used)]
                i += 1
                dx = (i % 7) * 45 - 135
                dy = (i % 5) * 45 - 90
                clone = dict(base)
                clone["x"] = max(20, min(4000, int(base["x"]) + dx))
                clone["y"] = max(20, min(4000, int(base["y"]) + dy))
                used.append(clone)
                synthetic += 1
            groups.append(
                {
                    "name": name,
                    "objId": int(g["objId"]),
                    "imgs": [int(v) for v in g.get("imgs", [])],
                    "grade": int(g["grade"]),
                    "maxHp": int(g["maxHp"]),
                    "speed": int(g.get("speed", 28)),
                    "count": count,
                    "syntheticSpawns": synthetic,
                }
            )
            spawns.extend(
                {
                    "name": name,
                    "x": int(m["x"]),
                    "y": int(m["y"]),
                    "obj_id": int(g["objId"]),
                    "imgs": [int(v) for v in g.get("imgs", [])],
                    "grade": int(g["grade"]),
                    "hp": int(g["maxHp"]),
                    "speed": int(g.get("speed", 28)),
                }
                for m in used[:count]
            )
        out["scenes"][sid] = {
            "sceneId": int(sid),
            "liveName": e["liveName"],
            "localName": e["localName"],
            "portals": e["portals"],
            "npcs": sorted(e["npcById"].values(), key=lambda x: (x["name"], x["id"])),
            "npcCount": len(e["npcById"]),
            "monsterGroups": groups,
            "monsterTotal": sum(g["count"] for g in groups),
            "spawns": spawns,
            "snapshots": e["snapshots"],
        }

    from datetime import datetime

    out["generated_at"] = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    tmp = FINAL + ".tmp"
    with open(tmp, "w", encoding="utf-8") as fh:
        json.dump(out, fh, ensure_ascii=False, indent=1)
    os.replace(tmp, FINAL)

    print(f"{'scene':<6}{'name':<8}{'npc':>4}{'mon':>5}{'kinds':>7}  groups")
    for sid, s in out["scenes"].items():
        kinds = ", ".join(f"{g['name']}x{g['count']}(Lv{g['grade']})" for g in s["monsterGroups"])
        print(f"{sid:<6}{s['liveName']:<8}{s['npcCount']:>4}{s['monsterTotal']:>5}{len(s['monsterGroups']):>7}  {kinds}")
    print("written", FINAL)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
