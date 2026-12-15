# -*- coding: utf-8 -*-
"""打开商城 -> 买轻功丹(900411) -> 世界地图传送回主城。"""
import os, sys, time, struct
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, parse_cmd32

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("start", c.cur_scene, c.cur_name, c.cur_pos)
s = c.s

s.backlog.clear(); s.send(173)
m = s.wait_for(173, 5)
print("173 menus:", (m["payload"][:120].hex() if m else "timeout"))

s.backlog.clear(); s.send(174, struct.pack(">i", 0) + bytes([0]))
g = s.wait_for(174, 6)
if g:
    raw = g["payload"]
    print("174 len", len(raw), "head", raw[:40].hex())
    # 找 900411 位置
    idx = raw.find(struct.pack(">i", 900411))
    print("900411 at", idx, "ctx", raw[max(0, idx - 8):idx + 40].hex() if idx >= 0 else "-")
else:
    print("174 timeout")

s.backlog.clear(); s.send(175, struct.pack(">iii", 1, 900411, 0))
r = s.wait_for(175, 6)
print("175:", (r["payload"][:80].hex(), r["payload"].decode("utf-8", "ignore")[:80]) if r else "timeout")
time.sleep(0.6)

for sid in (1004, 1002):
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
