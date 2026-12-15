# -*- coding: utf-8 -*-
import os,sys,struct,time
BASE=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE,'tools'))
from _crawl_live_maps import LiveCrawler, parse_cmd32
c=LiveCrawler('tongtong','guo200173',1131608296,1131608296)
c.connect()
print('at',c.cur_scene,c.cur_name,c.cur_pos,flush=True)
for sid in (1008,1007,1004):
    c.s.backlog.clear()
    c.s.send(8, bytes([3])+struct.pack('>h',sid))
    fr=c.s.pump(3.0)
    got=[f for f in fr if f['cmd']==32]
    if got:
        info=parse_cmd32(got[0]['payload'])
        print('tp3',sid,'->',info,flush=True)
        c.cur_scene,c.cur_name=info['sceneId'],info['name']
        break
    else:
        print('tp3',sid,'FAIL cmds',[f['cmd'] for f in fr], [f['payload'][:30] for f in fr if f['cmd']==8],flush=True)
c.s.close()
