# -*- coding: utf-8 -*-
import os,sys,struct,time
BASE=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0,os.path.join(BASE,'tools'))
from _crawl_live_maps import LiveCrawler, parse_cmd10
sys.path.insert(0,os.path.join(BASE,'tools'))
from _probe_fight import decode_139
c=LiveCrawler('tongtong','guo200173',1131608296,1131608296)
init,ready=c.connect()
for f in list(init)+list(ready):
    if f['cmd']==139:
        print('139 login', decode_139(f['payload']), f['payload'].hex())
    if f['cmd']==54:
        print('54 login', f['payload'].hex())
c.s.backlog.clear()
c.s.send(54, struct.pack('>iiB',1131608296,1,5))
r=c.s.wait_for(54,3)
if r: print('54', r['payload'].hex(), len(r['payload']))
c.s.send(10); 
for f in c.s.pump(1.2):
    if f['cmd']==10: print('10',parse_cmd10(f['payload']))
c.s.close()
