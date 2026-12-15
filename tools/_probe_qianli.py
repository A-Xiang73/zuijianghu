# -*- coding: utf-8 -*-
"""探 1022 千里脚(722000) 的驿站菜单，找回 1015 的入口。"""
import os, sys, struct, time
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, 'tools'))
from _collect_unlocked import new_conn, walk
from _crawl_live_maps import parse_cmd10

c = new_conn()
print('at', c.cur_scene, c.cur_name, c.cur_pos, flush=True)
if c.cur_scene != 1022:
    print('not in 1022'); c.s.close(); raise SystemExit(1)
walk(c, 900, 680)
c.s.backlog.clear(); c.s.send(77, struct.pack('>i', 722000)); fr = c.s.pump(2.0)
print('cmds', [f['cmd'] for f in fr], flush=True)
for f in fr:
    if f['cmd'] == 77:
        p = f['payload']; print('raw77', p[:200], flush=True)
c.s.close()
