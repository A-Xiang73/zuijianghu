# -*- coding: utf-8 -*-
"""Lv23 解锁验证 + 双影湖2(1024) 采集：驿站 715008 -> idx11。"""
import os, sys, struct, time
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, 'tools'))
from _collect_unlocked import new_conn, walk
from _crawl_live_maps import parse_cmd32

STATION_NPC = 715008
PORT = (540, 520)

c = new_conn()
print('at', c.cur_scene, c.cur_name, c.cur_pos, flush=True)
if c.cur_scene != 1015:
    ok, _ = c.navigate_to(1015, set())
    print('nav1015', ok, '->', c.cur_scene, flush=True)
if c.cur_scene != 1015:
    print('cannot reach 1015'); c.s.close(); raise SystemExit(1)
walk(c, *PORT)
c.s.backlog.clear(); c.s.send(77, struct.pack('>i', STATION_NPC)); c.s.pump(1.5)
for idx in (11, 10):
    c.s.backlog.clear()
    c.s.send(8, bytes([2]) + struct.pack('>i', STATION_NPC) + bytes([idx]))
    fr = c.s.pump(6.0)
    hit = [f for f in fr if f['cmd'] == 32]
    print('station idx', idx, 'cmds', [f['cmd'] for f in fr][:8], flush=True)
    if hit:
        info = parse_cmd32(hit[0]['payload'])
        print('  ->', info, flush=True)
        c.cur_scene, c.cur_name = info['sceneId'], info['name']
        break
    for f in fr:
        if f['cmd'] in (8, 45) and f['payload']:
            print('  err', f['cmd'], f['payload'][:60].decode('utf-8', 'ignore'), flush=True)
c.s.close()
