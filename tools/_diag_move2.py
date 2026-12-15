# -*- coding: utf-8 -*-
import os,sys,time
BASE=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0,os.path.join(BASE,'tools'))
from _crawl_live_maps import encode_move, parse_cmd10
from _farm_spawns import connect
c,frames=connect()
print('start',c.cur_pos,flush=True)
def readpos(c):
    c.s.backlog.clear(); c.s.send(10)
    for f in c.s.pump(0.5):
        if f['cmd']==10:
            p=parse_cmd10(f['payload'])
            if p.get('x') is not None: return (p['x'],p['y'])
    return c.cur_pos
x0,y0=c.cur_pos
for action in (1,0,2):
    for d in range(8):
        c.s.send(133,encode_move(x0+100,y0,direction=d,action=action))
        c.s.pump(0.35)
        p=readpos(c)
        moved=(p!=(x0,y0))
        print(f'action={action} dir={d} -> {p} moved={moved}',flush=True)
        if moved: c.cur_pos=p; break
    if c.cur_pos!=(x0,y0): break
c.s.close()
