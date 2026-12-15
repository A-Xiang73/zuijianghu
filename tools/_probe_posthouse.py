#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""探测原服驿站（NPC 功能 13）传送列表与实际传送。

Cmd 77 (i32 npcId) -> u8 count + count x { u8 idx, str name, i32 money, i16 minGrade }
Cmd 8  (u8 2, i32 npcId, u8 idx) -> 传送

用法：
    python tools/_probe_posthouse.py --scene 1004
    python tools/_probe_posthouse.py --scene 1004 --go <idx>
"""

from __future__ import annotations

import argparse
import json
import os
import struct
import sys

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move  # noqa: E402
from zjh_game_client import R  # noqa: E402


def walk_to(c: LiveCrawler, tx: int, ty: int, step: int = 140) -> None:
    assert c.s is not None
    sx, sy = c.cur_pos
    n = max(1, int((abs(tx - sx) + abs(ty - sy)) // step))
    for i in range(1, n + 1):
        c.s.send(133, encode_move(sx + (tx - sx) * i // n, sy + (ty - sy) * i // n))
        c.s.pump(0.08)
    c.cur_pos = (tx, ty)


def parse_posthouse(payload: bytes) -> dict:
    r = R(payload)
    out: dict = {"count": r.u8(), "items": []}
    for _ in range(out["count"]):
        idx = r.u8()
        name = r.s()
        money = r.i32()
        grade = r.i16()
        out["items"].append({"idx": idx, "name": name, "money": money, "minGrade": grade})
    out["left"] = r.left()
    return out


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--scene", type=int, default=1004)
    ap.add_argument("--npc", default="", help="逗号分隔 npcId，默认取该图所有带旗标的 NPC")
    ap.add_argument("--go", type=int, default=-1, help="拿到列表后按 idx 传送")
    ap.add_argument("--user", default="tongtong")
    ap.add_argument("--password", default="guo200173")
    args = ap.parse_args(argv)

    maps = json.load(open(os.path.join(BASE, "work/out/live_maps_final.json"), encoding="utf-8"))
    sc = maps["scenes"].get(str(args.scene))
    c = LiveCrawler(args.user, args.password, 1131608296, 1131608296)
    c.connect()
    if c.cur_scene != args.scene:
        ok, _ = c.navigate_to(args.scene, set())
        print(f"[nav] {args.scene} ok={ok}")
    if sc is None:
        # 没有历史记录的地图：先做一次 AOI 扫描，临时拿 NPC 坐标
        rec = c.scan_current_scene([])
        sc = {"npcs": rec.get("npcs", [])}
        print(f"[scan] {args.scene} npcs={[n['name'] for n in sc['npcs']]}")
    npcs = sc["npcs"]
    if args.npc:
        want = {int(x) for x in args.npc.split(",") if x.strip()}
        npcs = [n for n in npcs if n["id"] in want]
    assert c.s is not None
    for n in npcs:
        walk_to(c, n["x"] + 15, n["y"] + 15)
        c.s.pump(0.35)
        c.s.send(77, struct.pack(">i", n["id"]))
        rec = c.s.wait_for(77, 4.0)
        if not rec:
            print(f"[{n['id']}] {n['name']}: timeout")
            continue
        try:
            ph = parse_posthouse(rec["payload"])
        except Exception as exc:
            print(f"[{n['id']}] {n['name']}: parse err {exc} hex={rec['payload'].hex()[:80]}")
            continue
        print(f"[{n['id']}] {n['name']}: count={ph['count']} left={ph['left']}")
        for it in ph["items"]:
            print(f"    idx={it['idx']:>2} lv>={it['minGrade']:<3} money={it['money']:<8} {it['name']}")
        if args.go >= 0 and ph["count"] > 0:
            c.s.send(8, bytes([2]) + struct.pack(">i", n["id"]) + bytes([args.go & 0xFF]))
            frames = c.s.pump(3.0)
            print(f"    [go {args.go}] cmds={[f['cmd'] for f in frames][:20]}")
            for f in frames:
                if f["cmd"] == 32:
                    print(f"      32 {f['payload'].hex()[:120]}")
                elif f["cmd"] == 45:
                    print(f"      45 {f['payload'].hex()[:120]}")
            break
    c.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
