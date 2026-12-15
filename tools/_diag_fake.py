# -*- coding: utf-8 -*-
import os,sys,math,time
BASE=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0,os.path.join(BASE,'tools'))
from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd10
from _probe_fight import attack_payload, lead_payload, decode_139
from _farm_spawns import parse_cmd140, connect
c,frames=connect()
rec=c.scan_current_scene(frames)
mons=rec.get('monsters') or []
print('scene',c.cur_scene,'mons',len(mons),'self',c.cur_pos,flush=True)
m=min(mons,key=lambda v: math.hypot(v['x']-c.cur_pos[0],v['y']-c.cur_pos[1]))
print('pick',m['name'],m['grade'],m['maxHp'],(m['x'],m['y']),flush=True)
hp=int(m['maxHp'])
# 尝试A: 不移动，伪造自身坐标 = 目标+10
for k in range(3):
    c.s.send(143,lead_payload()); c.s.pump(0.03)
    c.s.send(136,attack_payload(int(m['id']),m['x'],m['y'],m['x']+10,m['y']+10))
    fr=c.s.pump(1.0)
    got=[f['cmd'] for f in fr if f['cmd'] not in (132,133)]
    for f in fr:
        if f['cmd']==140:
            st=parse_cmd140(f['payload'])
            if st and int(st.get('id',0))==int(m['id']): hp=st['hp']
    print('fake-coord hit',k+1,got,'hp',hp,flush=True)
    time.sleep(0.15)
c.s.close()

