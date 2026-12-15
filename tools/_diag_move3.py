# -*- coding: utf-8 -*-
import os,sys,time
BASE=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0,os.path.join(BASE,'tools'))
from _crawl_live_maps import encode_move, parse_cmd10, parse_cmd32
from _farm_spawns import connect
c,frames=connect()
print('start',c.cur_pos,flush=True)
c.s.backlog.clear()
c.s.send(133,encode_move(c.cur_pos[0]+80,c.cur_pos[1],direction=2,action=1))
fr=c.s.pump(3.0)
print([(f['cmd'],f['payload'][:36].hex()) for f in fr if f['cmd'] in (133,10,5,45,32,516,322)][:20],flush=True)
c.s.close()
