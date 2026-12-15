# -*- coding: utf-8 -*-
"""诊断：走到最近怪后打印血量变化与坐标，定位 0 击杀原因。"""
import os, sys, math, time
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, 'tools'))
import _auto_level as A
from _farm_spawns import connect, parse_cmd140

c, frames = connect()
rec = c.scan_current_scene(frames)
mons = [m for m in rec.get('monsters') or [] if not str(m.get('name','')).startswith(('【精】','[精]'))]
print('scene', c.cur_scene, 'pos', c.cur_pos, 'mons', len(mons), flush=True)
mons.sort(key=lambda v: math.hypot(v['x']-c.cur_pos[0], v['y']-c.cur_pos[1]))
for m in mons[:2]:
    print('target', m['name'], m['id'], 'at', m['x'], m['y'], 'hp', m.get('maxHp'), flush=True)
    ok = A.walk(c, m['x']+8, m['y']+8)
    print('  walk ok=', ok, 'pos', c.cur_pos, 'dist', round(math.hypot(m['x']-c.cur_pos[0], m['y']-c.cur_pos[1])), flush=True)
    hp = int(m.get('maxHp') or 1)
    for i in range(1, 33):
        sx, sy = c.cur_pos
        c.s.send(143, A.lead_payload()); c.s.pump(0.02)
        c.s.send(136, A.attack_payload(int(m['id']), m['x'], m['y'], sx, sy))
        fr = c.s.pump(0.24)
        got = [f['cmd'] for f in fr]
        for f in fr:
            if f['cmd'] == 140:
                st = parse_cmd140(f['payload'])
                if st and int(st['id']) == int(m['id']):
                    hp = int(st['hp'])
        print(f'  #{i} hp={hp} frames={got[:6]}', flush=True)
        if hp <= 0: break
c.s.close()
