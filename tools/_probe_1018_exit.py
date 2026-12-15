# -*- coding: utf-8 -*-
"""1018 卡图救援：走到传送门坐标，用 Cmd45 走出当前场景。

用法: python tools/_probe_1018_exit.py <area> [<area> ...]
"""
from __future__ import annotations

import os
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler  # noqa: E402


def main() -> int:
    areas = [int(x) for x in sys.argv[1:]] or [0, 3]
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    c.connect()
    print("start", c.cur_scene, c.cur_name, c.cur_pos, flush=True)
    sc = c.data["scenes"].get(str(c.cur_scene), {})
    print("portals", sc.get("portals"), flush=True)
    for area in areas:
        ok, msg, _ = c.transfer(area)
        print(f"transfer({area}) ok={ok} msg={msg} -> {c.cur_scene} {c.cur_name} {c.cur_pos}", flush=True)
        if ok:
            break
        time.sleep(1.0)
    c.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
