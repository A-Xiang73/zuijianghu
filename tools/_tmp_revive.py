# -*- coding: utf-8 -*-
import os,sys,struct,time
BASE=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE,'tools'))
from _crawl_live_maps import LiveCrawler, parse_cmd32, parse_cmd10
c=LiveCrawler('tongtong','guo200173',1131608296,1131608296)
c.connect()
print('at',c.cur_scene,c.cur_name,c.cur_pos,'dead',c.is_dead,flush=True)
c.s.backlog.clear(); c.s.send(40, bytes([0,0])); fr=c.s.pump(3.0)
print('cmds',[f['cmd'] for f in fr],flush=True)
for f in fr:
    if f['cmd']==32: print('scene',parse_cmd32(f['payload']),flush=True)
    if f['cmd']==10: print('pos',parse_cmd10(f['payload']),flush=True)
c.s.close()
