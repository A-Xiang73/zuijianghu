# -*- coding: utf-8 -*-
"""Cmd8 mode=5（轻功丹传送）跨场景传送到 NPC 旁：脱困主路线。"""
import os, sys, time, struct
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, parse_cmd32

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("start", c.cur_scene, c.cur_name, c.cur_pos)
cases = [(1001, 701001), (1004, 704009), (1002, 702001)]
for sid, nid in cases:
    c.s.backlog.clear()
    c.s.send(8, bytes([5]) + struct.pack(">h", sid) + struct.pack(">i", nid))
    fr = c.s.pump(3.0)
    print(f"mode5 -> {sid}/{nid}:", [(f["cmd"], f["payload"][:40].hex()) for f in fr if f["cmd"] in (8, 32)][:4])
    got = [f for f in fr if f["cmd"] == 32]
    if got:
        print("SCENE NOW:", parse_cmd32(got[0]["payload"]))
        time.sleep(0.5); c.s.send(10); c.s.pump(1.0)
        break
c.s.close()
