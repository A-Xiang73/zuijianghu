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
print('mons',len(mons),flush=True)
sx,sy=c.cur_pos
m=min(mons,key=lambda v: math.hypot(v['x']-sx,v['y']-sy))
print('pick',m['name'],m['grade'],m['maxHp'],(m['x'],m['y']),'self',(sx,sy),'dist',round(math.hypot(m['x']-sx,m['y']-sy)),flush=True)
for step in range(30):
    sx,sy=c.cur_pos
    d=math.hypot(m['x']-sx,m['y']-sy)
    if d<=55: break
    dx,dy=m['x']+8-sx,m['y']+8-sy
    L=max(1,max(abs(dx),abs(dy))); s=min(120,L)
    nx,ny=sx+int(dx*s/L),sy+int(dy*s/L)
    c.s.send(133,encode_move(nx,ny)); c.s.pump(0.32)
    c.s.backlog.clear(); c.s.send(10)
    for f in c.s.pump(0.5):
        if f['cmd']==10:
            p=parse_cmd10(f['payload']); 
            if p.get('x') is not None: c.cur_pos=(p['x'],p['y'])
    print(' step',step,'want',(nx,ny),'real',c.cur_pos,'dist',round(math.hypot(m['x']-c.cur_pos[0],m['y']-c.cur_pos[1])),flush=True)
print('arrived',c.cur_pos,flush=True)
hp=int(m['maxHp'] or 1)
for k in range(12):
    c.s.send(143,lead_payload()); c.s.pump(0.03)
    c.s.send(136,attack_payload(int(m['id']),m['x'],m['y'],*c.cur_pos))
    cmds=[]
    for f in c.s.pump(0.5):
        cmds.append(f['cmd'])
        if f['cmd']==140:
            st=parse_cmd140(f['payload'])
            if st and int(st['id'])==int(m['id']): hp=int(st['hp'])
        elif f['cmd']==139:
            print(' 139',decode_139(f['payload']),flush=True)
    print('hit',k+1,'cmds',cmds[:8],'hp',hp,flush=True)
    if hp<=0: print('KILL'); break
    time.sleep(0.1)
c.s.close()
