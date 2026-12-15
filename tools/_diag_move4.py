# -*- coding: utf-8 -*-
import os,sys,time
BASE=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0,os.path.join(BASE,'tools'))
from _crawl_live_maps import encode_move, parse_cmd10
from _farm_spawns import connect
c,frames=connect(); p0=c.cur_pos; print('pos0',p0,flush=True)
c.s.backlog.clear()
c.s.send(133,encode_move(p0[0]+60,p0[1],direction=2,action=1))
c.s.pump(1.2)
c.s.backlog.clear(); c.s.send(10)
for f in c.s.pump(1.0):
    if f['cmd']==10: print('cmd10 after',parse_cmd10(f['payload']),flush=True)
c.s.close(); time.sleep(1.5)
c2,fr=connect(); print('pos after relogin',c2.cur_pos,flush=True); c2.s.close()
