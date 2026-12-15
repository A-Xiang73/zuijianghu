#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""探查原服战斗链路：走到怪旁发 Cmd136，观察 137/140/139 回包与实际经验增长。

用法：
    python tools/_probe_fight.py --scene 1008 --hits 6
"""

from __future__ import annotations

import argparse
import math
import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move  # noqa: E402


def attack_payload(target_id: int, tx: int, ty: int, sx: int, sy: int,
                   action_id: int = 1, skill_id: int = 0, direction: int = 2,
                   speed: int = 100) -> bytes:
    """Cmd 136：i32 targetId, u8 type, i16 tx, i16 ty, u8 1, u8 action, u8 dir,
    i16 skillId, i16 x, i16 y, u8 speed."""
    return (
        struct.pack(">i", target_id)
        + bytes([2])
        + struct.pack(">hh", tx, ty)
        + bytes([1, action_id & 0xFF, direction & 0xFF])
        + struct.pack(">h", skill_id)
        + struct.pack(">hh", sx, sy)
        + bytes([speed & 0xFF])
    )


def lead_payload(action_id: int = 1, direction: int = 2, skill_id: int = 0) -> bytes:
    """Cmd 143：u8 0, u8 actionId, u8 dir, i16 skillId。"""
    return bytes([0, action_id & 0xFF, direction & 0xFF]) + struct.pack(">h", skill_id)


def walk_to(c: LiveCrawler, tx: int, ty: int, step: int = 150) -> None:
    assert c.s is not None
    sx, sy = c.cur_pos
    n = max(1, int((abs(tx - sx) + abs(ty - sy)) // step))
    for i in range(1, n + 1):
        c.s.send(133, encode_move(sx + (tx - sx) * i // n, sy + (ty - sy) * i // n))
        c.s.pump(0.08)
    c.cur_pos = (tx, ty)


def decode_139(payload: bytes) -> dict:
    out: dict = {}
    if not payload:
        return out
    mask = payload[0]
    i = 1
    if mask & 1:
        out["money"] = int.from_bytes(payload[i:i + 8], "big", signed=True)
        i += 8
    if mask & 4:
        out["exp"] = int.from_bytes(payload[i:i + 8], "big", signed=True)
        i += 8
    if mask & 8 and i + 15 <= len(payload):
        out["grade"] = int.from_bytes(payload[i:i + 2], "big", signed=True)
        out["next_exp"] = int.from_bytes(payload[i + 2:i + 10], "big", signed=True)
        out["max_hp"] = int.from_bytes(payload[i + 10:i + 14], "big", signed=True)
        out["max_mp"] = int.from_bytes(payload[i + 14:i + 18], "big", signed=True)
        out["exp_gain"] = int.from_bytes(payload[i + 19:i + 21], "big", signed=True)
    return out


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--scene", type=int, default=1008)
    ap.add_argument("--hits", type=int, default=6)
    ap.add_argument("--user", default="tongtong")
    ap.add_argument("--password", default="guo200173")
    args = ap.parse_args(argv)

    c = LiveCrawler(args.user, args.password, 1131608296, 1131608296)
    c.connect()
    if c.cur_scene != args.scene:
        ok, _ = c.navigate_to(args.scene, set())
        print(f"[nav] {args.scene} ok={ok} cur={c.cur_scene}")
    rec = c.scan_current_scene([])
    mons = rec.get("monsters") or []
    print(f"[scan] monsters={len(mons)} groups={[g['name'] for g in rec.get('monsterGroups', [])]}")
    if not mons:
        print("[stop] no monsters here")
        c.s.close()
        return 1
    sx, sy = c.cur_pos
    m = min(mons, key=lambda v: math.hypot(v["x"] - sx, v["y"] - sy))
    print(f"[pick] {m['name']} id={m['id']} lv={m['grade']} hp={m['maxHp']} at=({m['x']},{m['y']}) self=({sx},{sy})")

    walk_to(c, m["x"] + 20, m["y"] + 20)
    c.s.pump(0.3)
    for k in range(args.hits):
        assert c.s is not None
        c.s.send(143, lead_payload())
        c.s.pump(0.08)
        c.s.send(136, attack_payload(m["id"], m["x"], m["y"], *c.cur_pos))
        frames = c.s.pump(0.45)
        got = {f["cmd"]: f["payload"] for f in frames}
        print(f"[hit {k + 1}] cmds={[f['cmd'] for f in frames]}")
        if 137 in got:
            print(f"   137 {got[137].hex()[:120]}")
        if 140 in got:
            print(f"   140 {got[140].hex()[:80]}")
        if 139 in got:
            print(f"   139 {decode_139(got[139])}")
        if 132 in got:
            print(f"   132 desp {got[132].hex()[:60]}")
        time.sleep(0.15)
    c.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
