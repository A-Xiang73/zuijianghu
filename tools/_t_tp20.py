# -*- coding: utf-8 -*-
import os,sys,time,struct
BASE=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0,os.path.join(BASE,'tools'))
from _crawl_live_maps import LiveCrawler, parse_cmd32
c=LiveCrawler('tongtong','guo200173',1131608296,1131608296)
c.connect()
print('start',c.cur_scene,c.cur_name,c.cur_pos,flush=True)
for sid in (1020,1021,1022,1023,1024,1017,1018,1025,1026,1042):
    c.s.backlog.clear()
    c.s.send(8,bytes([3])+struct.pack('>h',sid))
    fr=c.s.pump(2.0)
    cmds=[(f['cmd'],f['payload'][:24].hex()) for f in fr if f['cmd'] in (8,32,10,45)]
    print(sid,cmds[:4],flush=True)
    g=[f for f in fr if f['cmd']==32]
    if g:
        print('  ->',parse_cmd32(g[0]['payload']),flush=True)
        c.cur_scene=sid
    time.sleep(0.4)
c.s.close()
