# -*- coding: utf-8 -*-
"""元宝商城买轻功丹(900411)，再用 Cmd8 mode=3 世界地图传送回 1004 襄阳城。"""
import os, sys, time, struct
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, parse_cmd32

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("start", c.cur_scene, c.cur_name, c.cur_pos)
s = c.s

# 1) 打开商城菜单 0，确认 900411 有货（可选，先直接买）
s.backlog.clear()
s.send(175, struct.pack(">iii", 1, 900411, 0))
rec = s.wait_for(175, 6)
print("buy 175:", rec["payload"].hex()[:160] if rec else "timeout")
if rec:
    try: print("   text:", rec["payload"].decode("utf-8", "ignore")[:120])
    except Exception: pass
time.sleep(0.5)

# 2) 世界地图传送到 1004 襄阳城
for sid in (1004, 1002, 1005):
    s.backlog.clear()
    s.send(8, bytes([3]) + struct.pack(">h", sid))
    fr = s.pump(3.5)
    print(f"tp -> {sid}:", [(f["cmd"], f["payload"][:32].hex()) for f in fr if f["cmd"] in (8, 32)][:4])
    got = [f for f in fr if f["cmd"] == 32]
    if got:
        print("SCENE NOW:", parse_cmd32(got[0]["payload"]))
        time.sleep(0.6); s.send(10); s.pump(1.2)
        break
s.close()
