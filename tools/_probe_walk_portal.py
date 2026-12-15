# -*- coding: utf-8 -*-
"""验证：走坐标到传送门后 Cmd45 是否放行（不校验等级）。"""
import os, sys, time
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, encode_move

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("start", c.cur_scene, c.cur_name, c.cur_pos, "dead", c.is_dead)
area = int(sys.argv[1]) if len(sys.argv) > 1 else 0
ok, msg, frames = c.transfer(area)
print("transfer ok=", ok, "msg=", msg, "scene=", c.cur_scene, c.cur_name, "pos=", c.cur_pos)
for f in frames:
    if f["cmd"] in (32, 45):
        print(f["cmd"], f["payload"][:60].hex(), f["payload"][:40])
c.s.close()
