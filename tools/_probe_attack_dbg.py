# -*- coding: utf-8 -*-
"""贴身打怪调试：贴到怪 18px 内，连发 6 次 136/143，逐帧打印回包。"""
import os, sys, time, struct, math
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd132
from _probe_fight import attack_payload, lead_payload

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("start", c.cur_scene, c.cur_name, c.cur_pos)
if c.cur_scene != 1008:
    ok, _ = c.navigate_to(1008, set()); print("nav", ok, c.cur_scene)
rec = c.scan_current_scene([])
mons = rec.get("monsters") or []
print("mons", len(mons))
m = min(mons, key=lambda v: (v["grade"], v["maxHp"]))
mx, my = m["x"], m["y"]
print("target", m["name"], m["id"], m["grade"], m["maxHp"], mx, my, "self", c.cur_pos)
s = c.s
sx, sy = c.cur_pos
tx, ty = mx + 16, my + 16
n = max(1, int((abs(tx - sx) + abs(ty - sy)) // 60))
for i in range(1, n + 1):
    s.send(133, encode_move(sx + (tx - sx) * i // n, sy + (ty - sy) * i // n))
    s.pump(0.05)
c.cur_pos = (tx, ty)
s.pump(0.6)
for k in range(6):
    s.backlog.clear()
    s.send(143, lead_payload()); s.pump(0.06)
    s.send(136, attack_payload(m["id"], mx, my, tx, ty))
    fr = s.pump(0.9)
    print(f"--- hit {k+1}")
    for f in fr:
        if f["cmd"] in (136, 137, 139, 140, 132, 8, 10):
            print("   ", f["cmd"], f["payload"][:64].hex())
s.close()
