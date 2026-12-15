# -*- coding: utf-8 -*-
"""诊断 Cmd8 mode3：打印所有回包命令与 payload，确认服务端到底回了什么。"""
from __future__ import annotations

import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler  # noqa: E402


def main() -> int:
    sid = int(sys.argv[1]) if len(sys.argv) > 1 else 1008
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    c.connect()
    print("at", c.cur_scene, c.cur_name, c.cur_pos, flush=True)
    for rep in range(2):
        c.s.backlog.clear()
        c.s.send(8, bytes([3]) + struct.pack(">h", sid))
        fr = c.s.pump(4.0)
        print(f"--- rep{rep} frames={len(fr)}", flush=True)
        for f in fr:
            print("   cmd", f["cmd"], f["payload"][:60].hex(), repr(f["payload"][:60]), flush=True)
        time.sleep(2.0)
    c.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
