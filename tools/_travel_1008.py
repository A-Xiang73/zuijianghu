# -*- coding: utf-8 -*-
"""从 1022 回 1008：千里脚 idx4 -> 1015；1015 area0 -> 1009；1009 area0 -> 1008。"""
import os, sys, struct, time
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, 'tools'))
from _collect_unlocked import new_conn, walk
from _crawl_live_maps import parse_cmd32

c = new_conn()
print('at', c.cur_scene, c.cur_name, flush=True)
if c.cur_scene == 1022:
    walk(c, 900, 680)
    c.s.backlog.clear(); c.s.send(77, struct.pack('>i', 722000)); c.s.pump(1.5)
    c.s.backlog.clear(); c.s.send(8, bytes([2]) + struct.pack('>i', 722000) + bytes([4]))
    fr = c.s.pump(6.0)
    hit = [f for f in fr if f['cmd'] == 32]
    print('station->1015', bool(hit), parse_cmd32(hit[0]['payload']) if hit else [f['cmd'] for f in fr][:6], flush=True)
    if hit:
        i = parse_cmd32(hit[0]['payload']); c.cur_scene, c.cur_name = i['sceneId'], i['name']
for area, expect in ((0, 1009), (0, 1008)):
    if c.cur_scene == expect:
        continue
    ok, msg, _ = c.transfer(area)
    print(f'gate area{area} ok={ok} msg={msg} -> {c.cur_scene} {c.cur_name}', flush=True)
    time.sleep(0.8)
print('end', c.cur_scene, c.cur_name, c.cur_pos, flush=True)
c.s.close()
