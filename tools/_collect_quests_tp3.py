# -*- coding: utf-8 -*-
"""全图 NPC 任务菜单采集：能走门就走门，走不到再用 tp3 传送（消耗轻功丹）。

用法:
    python tools/_collect_quests_tp3.py [--force] [scene ...]
默认遍历 live_maps_audit.json 里所有有 NPC 的场景，按 NPC 数量从多到少。
输出 work/out/npc_quests_all.json，key = "<scene>:<npcId>"。
"""
from __future__ import annotations

import json
import os
import struct
import sys
import time
from collections import deque

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move  # noqa: E402
from _probe_npc_quests import parse_menu, parse_talk  # noqa: E402
from _collect_unlocked import tp3  # noqa: E402
from _collect_tp3_batch import revive_if_dead  # noqa: E402

AUDIT = os.path.join(BASE, "work", "out", "live_maps_audit.json")
OUT = os.path.join(BASE, "work", "out", "npc_quests_all.json")


def new_conn() -> LiveCrawler:
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    c.connect()
    try:
        c.init_frames = []
    except Exception:
        pass
    return c


def walk_near(c: LiveCrawler, tx: int, ty: int) -> None:
    sx, sy = c.cur_pos
    n = max(1, (abs(tx - sx) + abs(ty - sy)) // 120)
    for k in range(1, n + 1):
        c.s.send(133, encode_move(sx + (tx - sx) * k // n, sy + (ty - sy) * k // n))
        c.s.pump(0.08)
    c.cur_pos = (tx, ty)
    c.s.pump(0.45)


def reachable_from(c: LiveCrawler, src: int) -> set[int]:
    vis = {src}
    q = deque([src])
    while q:
        u = q.popleft()
        for _, v in c.adj.get(u, {}).items():
            if v not in vis:
                vis.add(v)
                q.append(v)
    return vis


def goto(c: LiveCrawler, scene: int) -> bool:
    if c.cur_scene == scene:
        return True
    if scene in reachable_from(c, c.cur_scene):
        c.save = lambda: None  # 试走失败不要污染 blocked_edges
        ok, _ = c.navigate_to(scene, set())
        if ok and c.cur_scene == scene:
            c.s.close()
            time.sleep(1.0)
            c2 = new_conn()
            c.__dict__.update(c2.__dict__)
            time.sleep(0.5)
            return c.cur_scene == scene
    ok = tp3(c, scene)
    if not ok:
        return False
    c.s.close()
    time.sleep(1.0)
    c2 = new_conn()
    c.__dict__.update(c2.__dict__)
    time.sleep(0.5)
    return c.cur_scene == scene


def main() -> int:
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    force = "--force" in sys.argv
    audit = json.load(open(AUDIT, encoding="utf-8"))
    scenes = sorted(
        (int(k) for k, v in audit["scenes"].items() if v.get("npcs")),
        key=lambda s: -len(audit["scenes"][str(s)]["npcs"]),
    )
    if args:
        scenes = [int(a) for a in args]

    data = {}
    if os.path.exists(OUT):
        try:
            data = json.load(open(OUT, encoding="utf-8"))
        except Exception:
            data = {}

    c = new_conn()
    t_conn = time.time()
    for scene in scenes:
        npcs = audit["scenes"].get(str(scene), {}).get("npcs", [])
        todo = [n for n in npcs if force or f"{scene}:{n['id']}" not in data]
        if not todo:
            continue
        print(f"[scene] {scene} npcs={len(npcs)} todo={len(todo)} at={c.cur_scene}", flush=True)
        if time.time() - t_conn > 240:
            c.s.close()
            time.sleep(2.0)
            c = new_conn()
            t_conn = time.time()
        revive_if_dead(c)
        if not goto(c, scene):
            print(f"  [skip] {scene} unreachable", flush=True)
            continue
        t_conn = time.time()
        for n in todo:
            key = f"{scene}:{n['id']}"
            walk_near(c, int(n["x"]), int(n["y"]))
            c.s.backlog.clear()
            c.s.send(120, struct.pack(">i", int(n["id"])))
            fr = c.s.pump(2.2)
            got = [f for f in fr if f["cmd"] == 120]
            if not got:
                print(f"  {n['id']} {n['name']} no-menu", flush=True)
                data[key] = {"scene": scene, "id": n["id"], "name": n["name"],
                             "x": n["x"], "y": n["y"],
                             "flags": n.get("flags") or [], "menu": None, "talk": {}}
            else:
                menu = parse_menu(got[0]["payload"])
                qids = [q["id"] for g in menu["groups"] for q in g["quests"] if q["id"] > 1000]
                print(f"  {n['id']} {n['name']} greet={menu['greeting'][:20]!r} quests={len(qids)}", flush=True)
                talk = {}
                for qid in qids[:40]:
                    c.s.backlog.clear()
                    c.s.send(121, struct.pack(">ii", int(n["id"]), qid))
                    tr = c.s.pump(1.6)
                    tg = [f for f in tr if f["cmd"] == 121]
                    if tg:
                        talk[str(qid)] = parse_talk(tg[0]["payload"])
                data[key] = {"scene": scene, "id": n["id"], "name": n["name"],
                             "x": n["x"], "y": n["y"],
                             "flags": n.get("flags") or [], "menu": menu, "talk": talk}
            json.dump(data, open(OUT, "w", encoding="utf-8"), ensure_ascii=False, indent=1)

    c.s.close()
    nq = sum(1 for v in data.values() if v.get("menu"))
    print(f"saved {OUT} npc={len(data)} with_menu={nq}", flush=True)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
