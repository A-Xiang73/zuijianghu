# -*- coding: utf-8 -*-
"""进 1024 双影湖2（1022 gate4 -> 1023 gate2 -> 1024）并多轮扫描落库。"""
import os, sys, struct, time
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, 'tools'))
from _collect_unlocked import new_conn, walk
from _crawl_live_maps import parse_cmd32

ROUNDS = int(sys.argv[1]) if len(sys.argv) > 1 else 6
c = new_conn()
print('at', c.cur_scene, c.cur_name, flush=True)

def to_station():
    if c.cur_scene != 1015:
        ok, _ = c.navigate_to(1015, set())
        print('nav1015', ok, c.cur_scene, flush=True)
    if c.cur_scene != 1015:
        return False
    walk(c, 540, 520)
    c.s.backlog.clear(); c.s.send(77, struct.pack('>i', 715008)); c.s.pump(1.5)
    c.s.backlog.clear(); c.s.send(8, bytes([2]) + struct.pack('>i', 715008) + bytes([11]))
    fr = c.s.pump(6.0)
    hit = [f for f in fr if f['cmd'] == 32]
    if hit:
        i = parse_cmd32(hit[0]['payload']); print('  station ->', i, flush=True); return True
    return False

if c.cur_scene != 1024:
    moved = False
    if c.cur_scene == 1022:
        ok, msg, _ = c.transfer(4); print('gate4', ok, msg, c.cur_scene, flush=True)
        if c.cur_scene == 1023:
            ok, msg, _ = c.transfer(2); print('gate2', ok, msg, c.cur_scene, flush=True)
            moved = (c.cur_scene == 1024)
    if not moved:
        to_station()
    c.s.close(); time.sleep(1.0)

best = None
c = new_conn()
print('scan start scene', c.cur_scene, c.cur_name, flush=True)
for i in range(ROUNDS):
    rec = c.scan_current_scene(c.init_frames if i == 0 else [])
    kinds = [(g['name'], g['grade'], g['count']) for g in rec['monsterGroups']]
    print(f'round{i+1} scene={c.cur_scene} {c.cur_name} npc={rec["npcCount"]} mon={rec["monsterTotal"]} kinds={kinds}', flush=True)
    if best is None or rec['monsterTotal'] > best['monsterTotal']:
        best = rec
    if i + 1 < ROUNDS:
        walk(c, 300 + (i % 3) * 600, 300 + (i % 2) * 900)
        time.sleep(2.5)
        c.s.close(); time.sleep(0.8); c = new_conn()
print('BEST scene', best['sceneId'], best.get('liveName'), 'mon', best['monsterTotal'], 'npc', best['npcCount'], flush=True)
print('portals', best.get('portals'), flush=True)
print('npcs', [(n['name'], n['x'], n['y'], n.get('id')) for n in best.get('npcs', [])], flush=True)
c.s.close()
