# -*- coding: utf-8 -*-
"""买 1 个轻功丹后立刻 tp3，验证 0xfe 是否等于“没有轻功丹”。

用法: python tools/_probe_pill_then_tp.py <sceneId>
"""
from __future__ import annotations

import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, parse_cmd32  # noqa: E402


def main() -> int:
    sid = int(sys.argv[1]) if len(sys.argv) > 1 else 1026
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    c.connect()
    print("at", c.cur_scene, flush=True)
    c.s.backlog.clear()
    c.s.send(173)
    print("173", bool(c.s.wait_for(173, 6)), flush=True)
    c.s.backlog.clear()
    c.s.send(174, struct.pack(">i", 0) + bytes([0]))
    print("174", bool(c.s.wait_for(174, 6)), flush=True)
    time.sleep(0.3)
    c.s.backlog.clear()
    c.s.send(175, struct.pack(">iii", 1, 900411, 1))
    r = c.s.wait_for(175, 6)
    print("buy1", r["payload"].decode("utf-8", "ignore")[:40] if r else "timeout", flush=True)
    time.sleep(0.5)
    c.s.backlog.clear()
    c.s.send(8, bytes([3]) + struct.pack(">h", sid))
    fr = c.s.pump(4.0)
    for f in fr:
        if f["cmd"] in (8, 32):
            print("  cmd", f["cmd"], f["payload"][:40].hex(), flush=True)
    got = [f for f in fr if f["cmd"] == 32]
    if got:
        print("SCENE", parse_cmd32(got[0]["payload"]), flush=True)
    c.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
