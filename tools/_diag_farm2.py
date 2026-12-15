# -*- coding: utf-8 -*-
import os,sys,math,time
BASE=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0,os.path.join(BASE,'tools'))
from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd132, parse_cmd10
from _probe_fight import attack_payload, lead_payload, decode_139
from _farm_spawns import parse_cmd140, connect
c,frames=connect()
rec=c.scan_current_scene(frames)
mons=rec.get('monsters') or []
sx,sy=c.cur_pos
m=min(mons,key=lambda v: math.hypot(v['x']-sx,v['y']-sy))
print('pick',m['name'],m['grade'],m['maxHp'],(m['x'],m['y']),'self',(sx,sy),flush=True)
def walk(tx,ty,maxt=20):
    for i in range(maxt):
        sx,sy=c.cur_pos
        if math.hypot(tx-sx,ty-sy)<=40: return
        dx,dy=tx-sx,ty-sy; L=max(1,max(abs(dx),abs(dy))); s=min(120,L)
        c.s.send(133,encode_move(sx+int(dx*s/L),sy+int(dy*s/L))); c.s.pump(0.25)
        c.s.backlog.clear(); c.s.send(10)
        for f in c.s.pump(0.4):
            if f['cmd']==10:
                p=parse_cmd10(f['payload'])
                if p.get('x') is not None: c.cur_pos=(p['x'],p['y'])
walk(m['x']+10,m['y']+10)
print('near',c.cur_pos,'dist',round(math.hypot(m['x']-c.cur_pos[0],m['y']-c.cur_pos[1])),flush=True)
time.sleep(0.3)
for k in range(5):
    c.s.send(143,lead_payload()); c.s.pump(0.05)
    c.s.send(136,attack_payload(int(m['id']),m['x'],m['y'],*c.cur_pos))
    fr=c.s.pump(2.0)
    print('hit',k+1,[(f['cmd'],f['payload'][:40].hex()) for f in fr if f['cmd'] not in (132,133)][:6],flush=True)
    if any(f['cmd']==140 for f in fr): print(' got 140!',flush=True)
    time.sleep(0.3)
c.s.close()
