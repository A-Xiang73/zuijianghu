# -*- coding: utf-8 -*-
"""走到指定场景的驿站 NPC，打印 Cmd77 目的地表；可选按名字传送。

不消耗轻功丹：跨图优先走传送门（Cmd45），城内走到 NPC 坐标。

用法:
    python tools/_station_route.py <scene> <npcId> <x> <y>            # 只打表
    python tools/_station_route.py <scene> <npcId> <x> <y> <目标子串>  # 打表并传送
"""
from __future__ import annotations

import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd32  # noqa: E402
from _station_hop import parse_table  # noqa: E402


def walk(c: LiveCrawler, tx: int, ty: int) -> None:
    sx, sy = c.cur_pos
    n = max(1, (abs(tx - sx) + abs(ty - sy)) // 120)
    for k in range(1, n + 1):
        c.s.send(133, encode_move(sx + (tx - sx) * k // n, sy + (ty - sy) * k // n))
        c.s.pump(0.08)
    c.cur_pos = (tx, ty)
    c.s.pump(0.6)


def main() -> int:
    scene = int(sys.argv[1])
    npc_id = int(sys.argv[2])
    tx, ty = int(sys.argv[3]), int(sys.argv[4])
    target = sys.argv[5] if len(sys.argv) > 5 else ""

    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    c.connect()
    print("at", c.cur_scene, c.cur_name, c.cur_pos, flush=True)
    if c.cur_scene != scene:
        c.save = lambda: None  # 失败别写 blocked_edges
        ok, _ = c.navigate_to(scene, set())
        print("nav", ok, "->", c.cur_scene, c.cur_name, c.cur_pos, flush=True)
        if not ok:
            c.s.close()
            return 1
        c.s.pump(0.8)

    walk(c, tx, ty)
    c.s.backlog.clear()
    c.s.send(77, struct.pack(">i", npc_id))
    fr = c.s.pump(2.5)
    tbl = [f for f in fr if f["cmd"] == 77]
    if not tbl:
        print("cmd77 timeout", flush=True)
        c.s.close()
        return 1
    rows = parse_table(tbl[0]["payload"])
    for r in rows:
        print(f"  idx={r['idx']:>3} {r['name']:<12} money={r['money']:<6} minGrade={r['minGrade']}", flush=True)

    if target:
        row = next((r for r in rows if target in r["name"]), None)
        if not row:
            print("target not in table", flush=True)
            c.s.close()
            return 2
        c.s.backlog.clear()
        c.s.send(8, bytes([2]) + struct.pack(">i", npc_id) + bytes([row["idx"] & 0xFF]))
        fr = c.s.pump(5.0)
        got = [f for f in fr if f["cmd"] == 32]
        if got:
            print("SCENE", parse_cmd32(got[0]["payload"]), flush=True)
        else:
            err = [f["payload"][:30].decode("utf-8", "ignore") for f in fr if f["cmd"] == 8]
            print("station FAIL", err, flush=True)
    c.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
