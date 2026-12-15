# -*- coding: utf-8 -*-
import os,sys,math,time
BASE=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0,os.path.join(BASE,'tools'))
from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd10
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
for i in range(8):
    tx,ty=800+120*(i+1),1100
    c.s.send(133,encode_move(tx,ty))
    c.s.pump(0.4)
    p=readpos(c); print('sent',(tx,ty),'-> real',p,flush=True)
    time.sleep(0.2)
c.s.close()
