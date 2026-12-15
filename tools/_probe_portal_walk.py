#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""验证传送门是否要求角色先走到传送点：走进 area 对应坐标后再发 Cmd 45。

用法：
    python tools/_probe_portal_walk.py --scene 1004 --area 2 --expect 1005
"""

from __future__ import annotations

import argparse
import os
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd10, parse_cmd32  # noqa: E402


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--scene", type=int, default=1004)
    ap.add_argument("--area", type=int, default=2)
    ap.add_argument("--expect", type=int, default=1005)
    args = ap.parse_args(argv)

    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    c.connect()
    try:
        if c.cur_scene != args.scene:
            ok, frames = c.navigate_to(args.scene, set())
            print("nav to", args.scene, ok, "cur=", c.cur_scene)
            if not ok:
                return 2
        sc = c.data["scenes"].get(str(args.scene), {})
        portal = next((p for p in sc.get("portals", []) if int(p["area"]) == args.area), None)
        if not portal:
            print("no portal meta for", args.scene, args.area)
            return 3
        print("portal", portal, "cur pos", c.cur_pos)
        x, y = int(portal["x"]), int(portal["y"])
        c.s.send(133, encode_move(x, y))
        got = c.s.pump(0.8)
        pos = None
        for f in got:
            if f["cmd"] == 10:
                try:
                    pos = parse_cmd10(f["payload"])
                except Exception:
                    pass
        print("walked ->", pos, "frames", [(f["cmd"], len(f["payload"])) for f in got][:10])
        c.cur_pos = (pos["x"], pos["y"]) if pos else (x, y)

        c.s.send(45, bytes([args.area & 0xFF]))
        frames = []
        end = time.time() + 5
        while time.time() < end:
            rec = c.s.recv_frame(0.5)
            if not rec:
                continue
            frames.append(rec)
            if rec["cmd"] == 32:
                info = parse_cmd32(rec["payload"])
                print("cmd32 ->", info)
                if int(info["sceneId"]) == args.expect:
                    c.cur_scene = int(info["sceneId"])
                    c.cur_name = info["name"]
                    c.s.send(10)
                    ready = c.s.pump(1.5)
                    c.scan_current_scene(frames + ready)
                    print("SCAN OK", args.expect)
                    return 0
                break
        print("cmd45 frames:", [(f["cmd"], f["payload"].hex()[:80]) for f in frames])
        return 1
    finally:
        c.s.close()


if __name__ == "__main__":
    raise SystemExit(main())
