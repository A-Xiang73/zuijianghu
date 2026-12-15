# -*- coding: utf-8 -*-
"""脱困试试：Cmd8 action=3（世界地图·地图传送）直接指定目标场景。"""
import os, sys, time, struct
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, parse_cmd32

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("start", c.cur_scene, c.cur_name, c.cur_pos)
for sid in (1001, 1002, 1004):
    if c.cur_scene == sid:
        break
    c.s.backlog.clear()
    c.s.send(8, bytes([3]) + struct.pack(">h", sid))
    fr = c.s.pump(3.0)
    print(f"action3 -> {sid}:", [(f["cmd"], f["payload"][:48].hex()) for f in fr if f["cmd"] in (8, 32, 10)][:5])
    got = [f for f in fr if f["cmd"] == 32]
    if got:
        print("SCENE NOW:", parse_cmd32(got[0]["payload"]))
        break
c.s.close()
