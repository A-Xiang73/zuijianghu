# -*- coding: utf-8 -*-
"""批量采集一个场景内所有 NPC 的任务菜单与任务对话原文。

用法：python tools/_collect_npc_quests.py 1002 [maxNpc]
结果写 work/out/npc_quests_<scene>.json；已采过的 NPC 跳过（同文件内）。
每 220 秒主动重连一次，避免服务端 300 秒断线。
"""
import json
import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd32  # noqa: E402
from _probe_npc_quests import parse_menu, parse_talk  # noqa: E402

AUDIT = os.path.join(BASE, "work", "out", "live_maps_audit.json")


def new_conn() -> LiveCrawler:
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    c.connect()
    return c


def walk_near(c: LiveCrawler, tx: int, ty: int) -> None:
    sx, sy = c.cur_pos
    n = max(1, (abs(tx - sx) + abs(ty - sy)) // 120)
    for k in range(1, n + 1):
        c.s.send(133, encode_move(sx + (tx - sx) * k // n, sy + (ty - sy) * k // n))
        c.s.pump(0.08)
    c.cur_pos = (tx, ty)
    c.s.pump(0.45)


def main() -> int:
    scene = int(sys.argv[1])
    limit = int(sys.argv[2]) if len(sys.argv) > 2 else 999
    out_path = os.path.join(BASE, "work", "out", f"npc_quests_{scene}.json")
    data = {}
    if os.path.exists(out_path):
        try:
            data = json.load(open(out_path, encoding="utf-8"))
        except Exception:
            data = {}
    audit = json.load(open(AUDIT, encoding="utf-8"))
    npcs = audit["scenes"][str(scene)]["npcs"]
    todo = [n for n in npcs if str(n["id"]) not in data][:limit]
    print(f"scene {scene} npcs={len(npcs)} todo={len(todo)}", flush=True)

    c = new_conn()
    if c.cur_scene != scene:
        c.s.backlog.clear()
        c.s.send(8, bytes([3]) + struct.pack(">h", scene))
        fr = c.s.pump(3.5)
        for f in fr:
            if f["cmd"] == 32:
                info = parse_cmd32(f["payload"])
                c.cur_scene, c.cur_name = info["sceneId"], info["name"]
        if c.cur_scene != scene:
            print("cannot reach scene", scene, "now", c.cur_scene, flush=True)
            c.s.close()
            return 1
        time.sleep(0.8)
    t_conn = time.time()

    for n in todo:
        if time.time() - t_conn > 220:
            c.s.close()
            c = new_conn()
            t_conn = time.time()
            if c.cur_scene != scene:
                c.s.close()
                c = new_conn()
        walk_near(c, int(n["x"]), int(n["y"]))
        c.s.backlog.clear()
        c.s.send(120, struct.pack(">i", int(n["id"])))
        fr = c.s.pump(2.5)
        got = [f for f in fr if f["cmd"] == 120]
        if not got:
            print(f"  {n['id']} {n['name']} no-menu cmds={sorted({f['cmd'] for f in fr})}", flush=True)
            data[str(n["id"])] = {"name": n["name"], "x": n["x"], "y": n["y"], "menu": None}
            json.dump(data, open(out_path, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
            continue
        menu = parse_menu(got[0]["payload"])
        qids = [q["id"] for g in menu["groups"] for q in g["quests"] if q["id"] > 0]
        print(f"  {n['id']} {n['name']} greeting={menu['greeting'][:40]!r} quests={len(qids)}", flush=True)
        talk = {}
        for qid in qids[:40]:
            c.s.backlog.clear()
            c.s.send(121, struct.pack(">ii", int(n["id"]), qid))
            tr = c.s.pump(1.8)
            tg = [f for f in tr if f["cmd"] == 121]
            if tg:
                talk[str(qid)] = parse_talk(tg[0]["payload"])
                txt = talk[str(qid)].get("text", "")[:100].replace("\n", "|")
                print(f"    {qid}: {txt}", flush=True)
        data[str(n["id"])] = {
            "name": n["name"], "x": n["x"], "y": n["y"], "flags": n.get("flags") or [],
            "menu": menu, "talk": talk,
        }
        json.dump(data, open(out_path, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    c.s.close()
    print("saved", out_path, "count", len(data), flush=True)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
