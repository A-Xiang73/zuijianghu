# -*- coding: utf-8 -*-
"""采集原服某个 NPC 的任务菜单与任务对话原文（Cmd120 / Cmd121）。

用法：python tools/_probe_npc_quests.py <npcId> <x> <y>
输出 work/out/npc_quests_probe.json（多次运行会合并）。
"""
import json
import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move  # noqa: E402
from zjh_game_client import R  # noqa: E402

OUT = os.path.join(BASE, "work", "out", "npc_quests_probe.json")


def walk_near(c: LiveCrawler, tx: int, ty: int) -> None:
    sx, sy = c.cur_pos
    n = max(1, (abs(tx - sx) + abs(ty - sy)) // 120)
    for k in range(1, n + 1):
        c.s.send(133, encode_move(sx + (tx - sx) * k // n, sy + (ty - sy) * k // n))
        c.s.pump(0.08)
    c.cur_pos = (tx, ty)
    c.s.pump(0.6)


def parse_menu(payload: bytes) -> dict:
    r = R(payload)
    out = {"greeting": r.s(), "groups": [], "functions": []}
    for gi in range(5):
        cnt = r.u8()
        rows = []
        for _ in range(cnt):
            qid = r.i32()
            name = r.s()
            zhu = r.u8() if gi in (0, 3, 4) else None
            rows.append({"id": qid, "name": name, "zhuXian": zhu})
        out["groups"].append({"group": gi, "count": cnt, "quests": rows})
    fn = r.i16()
    for _ in range(max(0, fn)):
        flag = r.u8()
        fid = r.i16()
        name = r.s()
        out["functions"].append({"flag": flag, "id": fid, "name": name})
    out["left"] = r.left()
    return out


def parse_talk(payload: bytes) -> dict:
    r = R(payload)
    status = r.u8()
    out = {"status": status}
    if status == 0:
        out["text"] = r.s()
        out["npcFlag"] = r.i32()
    else:
        out["text"] = r.s()
    return out


def main() -> int:
    npc = int(sys.argv[1])
    tx = int(sys.argv[2])
    ty = int(sys.argv[3])
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    c.connect()
    print("at", c.cur_scene, c.cur_name, c.cur_pos, flush=True)
    walk_near(c, tx, ty)
    c.s.backlog.clear()
    c.s.send(120, struct.pack(">i", npc))
    fr = c.s.pump(3.0)
    got = [f for f in fr if f["cmd"] == 120]
    if not got:
        print("cmd120 no reply cmds=", sorted({f["cmd"] for f in fr}), flush=True)
        print(got, flush=True)
        c.s.close()
        return 1
    menu = parse_menu(got[0]["payload"])
    print("greeting:", menu["greeting"], flush=True)
    for g in menu["groups"]:
        print(f" group{g['group']} n={g['count']}:",
              [(q["id"], q["name"]) for q in g["quests"]], flush=True)
    print("functions:", [(f["id"], f["name"]) for f in menu["functions"]], flush=True)
    print("left", menu["left"], flush=True)

    talk = {}
    ids = [q["id"] for g in menu["groups"] for q in g["quests"] if q["id"] > 0]
    for qid in ids[:40]:
        c.s.backlog.clear()
        c.s.send(121, struct.pack(">ii", npc, qid))
        fr = c.s.pump(2.0)
        got = [f for f in fr if f["cmd"] == 121]
        if got:
            talk[str(qid)] = parse_talk(got[0]["payload"])
            print(f" talk {qid}:", talk[str(qid)].get("text", "")[:120].replace("\n", "|"), flush=True)
        time.sleep(0.2)

    data = {}
    if os.path.exists(OUT):
        try:
            data = json.load(open(OUT, encoding="utf-8"))
        except Exception:
            data = {}
    data[str(npc)] = {"scene": c.cur_scene, "x": tx, "y": ty, "menu": menu, "talk": talk}
    json.dump(data, open(OUT, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    print("saved", OUT, flush=True)
    c.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
