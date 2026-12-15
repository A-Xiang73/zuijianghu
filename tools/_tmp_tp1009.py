import os,sys,struct,time
BASE=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE,'tools'))
from _crawl_live_maps import LiveCrawler, parse_cmd32
c=LiveCrawler('tongtong','guo200173',1131608296,1131608296); c.connect()
print('at',c.cur_scene,c.cur_pos,flush=True)
c.s.backlog.clear(); c.s.send(8, bytes([3])+struct.pack('>h',1009)); fr=c.s.pump(3.5)
for f in fr:
    if f['cmd']==32:
        i=parse_cmd32(f['payload']); print('->',i['sceneId'],i['name'],flush=True)
c.s.close()
