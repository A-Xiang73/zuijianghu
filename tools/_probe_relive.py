#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""让角色被怪打死，然后发 Cmd40 回城复活，确认落点场景。

用法：python tools/_probe_relive.py --scene 1011
"""

from __future__ import annotations

import argparse
import math
import os
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd10, parse_cmd32  # noqa: E402


def walk_to(c: LiveCrawler, tx: int, ty: int, step: int = 150) -> None:
    assert c.s is not None
    sx, sy = c.cur_pos
    n = max(1, int((abs(tx - sx) + abs(ty - sy)) // step))
    for i in range(1, n + 1):
        c.s.send(133, encode_move(sx + (tx - sx) * i // n, sy + (ty - sy) * i // n))
        c.s.pump(0.08)
    c.cur_pos = (tx, ty)


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--scene", type=int, default=1011)
    ap.add_argument("--mode", type=int, default=2)
    ap.add_argument("--wait", type=float, default=40.0)
    ap.add_argument("--user", default="tongtong")
    ap.add_argument("--password", default="guo200173")
    args = ap.parse_args(argv)

    c = LiveCrawler(args.user, args.password, 1131608296, 1131608296)
    c.connect()
    rec = c.scan_current_scene([])
    mons = rec.get("monsters") or []
    if not mons:
        print("[stop] no monsters")
        c.s.close()
        return 1
    sx, sy = c.cur_pos
    m = min(mons, key=lambda v: math.hypot(v["x"] - sx, v["y"] - sy))
    print(f"[pick] {m['name']} lv={m['grade']} at=({m['x']},{m['y']})")
    walk_to(c, m["x"] + 30, m["y"] + 30)

    t0 = time.time()
    dead = False
    while time.time() - t0 < args.wait:
        frames = c.s.pump(1.0)
        for f in frames:
            if f["cmd"] == 10:
                try:
                    p = parse_cmd10(f["payload"])
                    c.cur_pos = (p["x"], p["y"])
                    if p.get("isDead"):
                        dead = True
                except Exception:
                    pass
            elif f["cmd"] == 137 and not dead:
                # has_role_death 在 payload 尾部；粗判即可
                pass
        if dead:
            print(f"[dead] after {time.time() - t0:.1f}s at {c.cur_pos}")
            break
        # 保持贴脸，避免怪脱战
        c.s.send(133, encode_move(m["x"] + 30, m["y"] + 30))
    if not dead:
        print("[warn] still alive; sending relive anyway may be ignored")
    c.s.send(40, bytes([args.mode & 0xFF]))
    frames = c.s.pump(4.0)
    print(f"[relive] cmds={[f['cmd'] for f in frames]}")
    for f in frames:
        if f["cmd"] == 32:
            info = parse_cmd32(f["payload"])
            print(f"[scene] {info}")
        if f["cmd"] == 40:
            print(f"[40] {f['payload'].hex()[:80]}")
    c.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
