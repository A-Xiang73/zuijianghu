# -*- coding: utf-8 -*-
"""实测：Cmd77 开场 -> 驿站 idx10 进 1023 -> 走 area2 传送门试 1024（Lv22）。"""
import os, sys, struct, time
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, 'tools'))
from _collect_unlocked import new_conn, walk

c = new_conn()
print('start', c.cur_scene, c.cur_name, c.cur_pos, flush=True)
if c.cur_scene != 1004:
    c.navigate_to(1004, set())
walk(c, 240, 640)
c.s.backlog.clear(); c.s.send(77, struct.pack('>i', 704009)); fr = c.s.pump(1.5)
print('cmd77 frames', [f['cmd'] for f in fr][:10], flush=True)
c.s.backlog.clear()
c.s.send(8, bytes([2]) + struct.pack('>i', 704009) + bytes([10]))
fr = c.s.pump(5.0)
got = [f for f in fr if f['cmd'] == 32]
print('station10 cmds', [f['cmd'] for f in fr][:10], flush=True)
for f in fr:
    if f['cmd'] == 32:
        from _crawl_live_maps import parse_cmd32
        print('  ->', parse_cmd32(f['payload']), flush=True)
    if f['cmd'] == 8 and f['payload']:
        print('  err', f['payload'][:60].decode('utf-8', 'ignore'), flush=True)
c.s.close()
