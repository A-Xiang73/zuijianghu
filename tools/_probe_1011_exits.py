# -*- coding: utf-8 -*-
"""摸底：1011 各出口等级门槛 + 复活模式 + 是否有回城路径。"""
import os, sys, time, struct
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, parse_cmd45_err

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("start", c.cur_scene, c.cur_name, c.cur_pos)

# 1) 各出口
for area in (2, 4, 0):
    ok, msg, frames = c.transfer(area)
    print(f"area={area} ok={ok} msg={msg} now={c.cur_scene}")
    if ok:
        break

# 2) 复活模式
for mode in (0, 1, 2):
    c.s.backlog.clear()
    c.s.send(40, bytes([mode]))
    rec = c.s.wait_for(40, 3)
    print("cmd40 mode", mode, "->", rec["payload"].hex() if rec else "timeout")
    time.sleep(0.3)

# 3) 当前场景 NPC 列表（cmd9 是否为完整列表）
c.s.backlog.clear()
c.s.send(9)
time.sleep(1.0)
for f in c.s.drain():
    if f["cmd"] in (9, 32):
        print("push", f["cmd"], f["payload"][:80].hex())
c.s.close()
