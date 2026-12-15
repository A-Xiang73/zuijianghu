# -*- coding: utf-8 -*-
"""调试：登录后 dump Cmd9 的 op/count 与样本，确认野怪过滤条件。"""
import os
import sys

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, parse_cmd9  # noqa: E402

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
init, ready = c.connect()
frames = list(init) + list(ready) + c.s.pump(1.5)
print("scene", c.cur_scene, c.cur_name, c.cur_pos, "frames", len(frames))
from collections import Counter
print("cmds", Counter(f["cmd"] for f in frames))
for f in frames:
    if f["cmd"] == 9:
        try:
            p9 = parse_cmd9(f["payload"])
            print("cmd9 op", p9["op"], "count", p9["count"], "left", p9["left"])
            for it in p9["items"][:5]:
                print("   ", it)
            mon = [it for it in p9["items"] if abs(int(it["id"])) >= 10000000]
            print("   monsters(by id>=1e7)", len(mon), "first", mon[:2])
        except Exception as e:
            print("cmd9 parse err", e)
    elif f["cmd"] == 132:
        print("cmd132 len", len(f["payload"]))
c.s.close()
