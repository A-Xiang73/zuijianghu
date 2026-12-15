# -*- coding: utf-8 -*-
"""调试：1015 驿站 Cmd77 打开菜单后再 Cmd8 mode2，观察回包。"""
import os
import struct
import sys

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move  # noqa: E402

NPC = int(sys.argv[1]) if len(sys.argv) > 1 else 715008
IDX = int(sys.argv[2]) if len(sys.argv) > 2 else 5
POS = (540, 520)

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("scene", c.cur_scene, c.cur_pos, "dead", c.is_dead)
if c.cur_scene != 1015:
    c.navigate_to(1015, set())
if c.cur_scene != 1015:
    print("not in 1015"); raise SystemExit(1)
sx, sy = c.cur_pos
tx, ty = POS
n = max(1, (abs(tx - sx) + abs(ty - sy)) // 120)
for i in range(1, n + 1):
    c.s.send(133, encode_move(sx + (tx - sx) * i // n, sy + (ty - sy) * i // n))
    c.s.pump(0.08)
c.cur_pos = (tx, ty)
c.s.pump(0.8)
print("pos", c.cur_pos)

# 1) 打开驿站菜单
c.s.backlog.clear()
c.s.send(77, struct.pack(">i", NPC))
fr = c.s.pump(2.5)
print("cmd77 frames", [f["cmd"] for f in fr], "len", len(fr))

# 2) 发送驿站传送
c.s.backlog.clear()
c.s.send(8, bytes([2]) + struct.pack(">i", NPC) + bytes([IDX]))
fr2 = c.s.pump(5.0)
print("cmd8 frames", [(f["cmd"], f["payload"][:16].hex()) for f in fr2])
c.s.close()
