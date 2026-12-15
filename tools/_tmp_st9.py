import os,sys,struct,time
BASE=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE,'tools'))
from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd32
c=LiveCrawler('tongtong','guo200173',1131608296,1131608296); c.connect()
print('at',c.cur_scene,c.cur_name,c.cur_pos,'dead',c.is_dead,flush=True)
if c.cur_scene!=1015:
    c.s.backlog.clear(); c.s.send(8, bytes([3])+struct.pack('>h',1015)); fr=c.s.pump(3.5)
    print('tp3 cmds',[f['cmd'] for f in fr],flush=True)
    for f in fr:
        if f['cmd']==32:
            i=parse_cmd32(f['payload']); c.cur_scene,c.cur_name=i['sceneId'],i['name']; print('now',i,flush=True)
# walk near
sx,sy=c.cur_pos; tx,ty=540,520; n=max(1,(abs(tx-sx)+abs(ty-sy))//120)
for k in range(1,n+1):
    c.s.send(133,encode_move(sx+(tx-sx)*k//n, sy+(ty-sy)*k//n)); c.s.pump(0.08)
c.cur_pos=(tx,ty); c.s.pump(0.6)
c.s.backlog.clear(); c.s.send(77, struct.pack('>i',715008)); fr=c.s.pump(2.5)
print('cmd77 cmds',[f['cmd'] for f in fr],flush=True)
for f in fr:
    if f['cmd']==77: print('menu raw',f['payload'][:120].hex(),flush=True)
c.s.backlog.clear(); c.s.send(8, bytes([2])+struct.pack('>i',715008)+bytes([9])); fr=c.s.pump(5.0)
print('tp cmds',[f['cmd'] for f in fr],flush=True)
for f in fr:
    print('  ',f['cmd'],f['payload'][:80].hex(),flush=True)
c.s.close()
