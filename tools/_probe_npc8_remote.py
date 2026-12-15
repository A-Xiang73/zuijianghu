# -*- coding: utf-8 -*-
"""验：在 1011（无 NPC）直接发 Cmd77/Cmd8 是否被服务端接受。"""
import os, sys, time, struct
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, parse_cmd32

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("start", c.cur_scene, c.cur_name, c.cur_pos)
NPC = 704009

# 1) 驿站列表（襄阳城千里脚）
c.s.backlog.clear(); c.s.send(77, struct.pack(">i", NPC))
rec = c.s.wait_for(77, 5)
if rec:
    p = rec["payload"]
    print("cmd77 len", len(p), "count", p[0] if p else None, p[:80].hex())
else:
    print("cmd77 timeout")

# 2) 直接发 Cmd8 回襄阳城（idx=2）
c.s.backlog.clear(); c.s.send(8, bytes([2]) + struct.pack(">i", NPC) + bytes([2]))
time.sleep(2.5)
frames = c.s.pump(2.0)
for f in frames:
    print("push", f["cmd"], f["payload"][:60].hex())
got32 = any(f["cmd"] == 32 for f in frames)
print("scene after:", c.cur_scene if not got32 else parse_cmd32(next(f for f in frames if f["cmd"]==32)["payload"]))
c.s.close()
