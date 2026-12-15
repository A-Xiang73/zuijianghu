# -*- coding: utf-8 -*-
import os,sys,math,time
BASE=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0,os.path.join(BASE,'tools'))
from _crawl_live_maps import LiveCrawler
from _probe_fight import attack_payload, lead_payload, decode_139
from _farm_spawns import parse_cmd140, connect
c,frames=connect()
rec=c.scan_current_scene(frames)
mons=rec.get('monsters') or []
m=min(mons,key=lambda v: math.hypot(v['x']-c.cur_pos[0],v['y']-c.cur_pos[1]))
print('pick id=%d'%m['id'],m['name'],m['grade'],m['maxHp'],(m['x'],m['y']),flush=True)
for k in range(3):
    c.s.send(143,lead_payload()); c.s.pump(0.03)
    c.s.send(136,attack_payload(int(m['id']),m['x'],m['y'],m['x']+10,m['y']+10))
    fr=c.s.pump(1.0)
    for f in fr:
        if f['cmd'] in (137,140,139):
            print(' ',f['cmd'],len(f['payload']),f['payload'].hex()[:180],flush=True)
    time.sleep(0.2)
c.s.close()
