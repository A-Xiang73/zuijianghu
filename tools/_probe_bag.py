# -*- coding: utf-8 -*-
"""查背包里有没有轻功丹（跨场景传送消耗品）。"""
import os, sys, time, struct, re
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("start", c.cur_scene, c.cur_pos)
for cmd in (29, 30, 44, 31, 28, 640):
    c.s.backlog.clear()
    c.s.send(cmd, struct.pack(">i", 1131608296))
    fr = c.s.pump(1.2)
    p = [f["payload"] for f in fr if f["cmd"] == cmd]
    if not p:
        c.s.send(cmd, b"")
        fr = c.s.pump(1.2)
        p = [f["payload"] for f in fr if f["cmd"] == cmd]
    if p:
        raw = p[0]
        txt = raw.decode("utf-8", "ignore")
        print(f"cmd{cmd} len={len(raw)} text={txt[:200]!r}")
    else:
        print(f"cmd{cmd} no reply, cmds={sorted({f['cmd'] for f in fr})}")
c.s.close()
