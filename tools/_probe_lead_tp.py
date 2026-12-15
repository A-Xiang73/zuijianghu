#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""在任意场景直接发 Cmd8 驿站传送（不要求身处 NPC 旁），验证服务端是否校验位置/等级。

用法：python tools/_probe_lead_tp.py --npc 704009 --idx 2
"""

from __future__ import annotations

import argparse
import os
import struct
import sys

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, parse_cmd32  # noqa: E402


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--npc", type=int, default=704009)
    ap.add_argument("--idx", type=int, default=2)
    ap.add_argument("--user", default="tongtong")
    ap.add_argument("--password", default="guo200173")
    args = ap.parse_args(argv)

    c = LiveCrawler(args.user, args.password, 1131608296, 1131608296)
    c.connect()
    print(f"[at] scene={c.cur_scene} pos={c.cur_pos}")
    assert c.s is not None
    c.s.send(8, bytes([2]) + struct.pack(">i", args.npc) + bytes([args.idx & 0xFF]))
    frames = c.s.pump(4.0)
    print(f"[cmds] {[f['cmd'] for f in frames]}")
    for f in frames:
        if f["cmd"] == 32:
            print(f"[32] {parse_cmd32(f['payload'])}")
        elif f["cmd"] == 45:
            print(f"[45] {f['payload'].hex()[:100]}")
        elif f["cmd"] in (5, 8, 77):
            print(f"[{f['cmd']}] {f['payload'].hex()[:100]}")
    c.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
