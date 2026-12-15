# -*- coding: utf-8 -*-
"""用驿站（Cmd77 表 + Cmd8 mode2）跨图，不消耗轻功丹。

用法:
    python tools/_station_hop.py <npcId> <x> <y>                # 只打印表
    python tools/_station_hop.py <npcId> <x> <y> <目标场景名>   # 传送到匹配行
"""
from __future__ import annotations

import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd32  # noqa: E402


def parse_table(p: bytes) -> list[dict]:
    cnt = p[0]
    i = 1
    rows = []
    for _ in range(cnt):
        idx = p[i]; i += 1
        ln = struct.unpack_from(">h", p, i)[0]; i += 2
        nm = p[i:i + ln].decode("utf-8", "ignore"); i += ln
        money = struct.unpack_from(">i", p, i)[0]; i += 4
        mg = struct.unpack_from(">h", p, i)[0]; i += 2
        rows.append({"idx": idx, "name": nm, "money": money, "minGrade": mg})
    return rows


def main() -> int:
    npc_id = int(sys.argv[1])
    tx, ty = int(sys.argv[2]), int(sys.argv[3])
    target = sys.argv[4] if len(sys.argv) > 4 else ""
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    c.connect()
    print("at", c.cur_scene, c.cur_name, c.cur_pos, flush=True)
    sx, sy = c.cur_pos
    n = max(1, (abs(tx - sx) + abs(ty - sy)) // 120)
    for k in range(1, n + 1):
        c.s.send(133, encode_move(sx + (tx - sx) * k // n, sy + (ty - sy) * k // n))
        c.s.pump(0.08)
    c.cur_pos = (tx, ty)
    c.s.pump(0.7)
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
        print(f"  idx={r['idx']:>3} {r['name']:<10} money={r['money']:<6} minGrade={r['minGrade']}", flush=True)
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
