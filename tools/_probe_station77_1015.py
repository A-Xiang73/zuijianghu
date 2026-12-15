# -*- coding: utf-8 -*-
"""导出 1015 南京外城 驿站（715008）的 Cmd77 全表：idx/目的地/费用/最低等级。"""
import json
import os
import struct
import sys

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move  # noqa: E402

NPC = 715008
POS = (540, 520)
OUT = os.path.join(BASE, "work", "out", "station_1015.json")


def main() -> int:
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    c.connect()
    if c.cur_scene != 1015:
        c.navigate_to(1015, set())
    if c.cur_scene != 1015:
        print("abort: not in 1015", c.cur_scene, flush=True)
        return 1
    sx, sy = c.cur_pos
    tx, ty = POS
    n = max(1, (abs(tx - sx) + abs(ty - sy)) // 120)
    for i in range(1, n + 1):
        c.s.send(133, encode_move(sx + (tx - sx) * i // n, sy + (ty - sy) * i // n))
        c.s.pump(0.08)
    c.cur_pos = (tx, ty)
    c.s.pump(0.7)
    c.s.backlog.clear()
    c.s.send(77, struct.pack(">i", NPC))
    fr = c.s.pump(2.5)
    tbl = [f for f in fr if f["cmd"] == 77]
    if not tbl:
        print("cmd77 timeout", flush=True)
        return 1
    p = tbl[0]["payload"]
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
    json.dump(rows, open(OUT, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    for r in rows:
        print(f"  idx={r['idx']:>3} {r['name']:<10} money={r['money']:<6} minGrade={r['minGrade']}", flush=True)
    c.s.close()
    print("saved", OUT, flush=True)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
