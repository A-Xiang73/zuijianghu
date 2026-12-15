# -*- coding: utf-8 -*-
"""走到 NPC -> Cmd120 菜单 -> Cmd121 对话 -> Cmd123 交付指定任务。"""
import os,sys,struct,time
BASE=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0,os.path.join(BASE,'tools'))
from _crawl_live_maps import encode_move
from _farm_spawns import connect
from _probe_npc_quests import parse_menu, parse_talk

SCENE=int(sys.argv[1]); NPC=int(sys.argv[2]); TARGET_Q=int(sys.argv[3]) if len(sys.argv)>3 else 0
c,frames=connect()
if c.cur_scene!=SCENE:
    ok,_=c.navigate_to(SCENE,set()); print('nav',ok,c.cur_scene,c.cur_name,flush=True)
    c.s.close(); time.sleep(1.2); c,frames=connect()
    print('re at',c.cur_scene,c.cur_pos,flush=True)
# 找 NPC 坐标
rec=c.scan_current_scene(frames)
npc=next((n for n in (rec.get('npcs') or []) if int(n['id'])==NPC),None)
if not npc:
    print('npc not found',NPC,[n['id'] for n in (rec.get('npcs') or [])],flush=True); c.s.close(); sys.exit(1)
print('npc',npc['name'],npc['x'],npc['y'],'self',c.cur_pos,flush=True)
# 重连拿真实位置（scan 会移动）
c.s.close(); time.sleep(1.2); c,frames=connect()
def walk(c,tx,ty,stop=24):
    for _ in range(60):
        sx,sy=c.cur_pos
        if (abs(tx-sx)+abs(ty-sy))<=stop: return True
        dx,dy=tx-sx,ty-sy
        L=max(1,max(abs(dx),abs(dy))); s=min(110,L)
        nx,ny=sx+int(dx*s/L),sy+int(dy*s/L)
        c.s.send(133,encode_move(nx,ny)); c.s.pump(0.28); c.cur_pos=(nx,ny)
    return False
walk(c,npc['x']+6,npc['y']+6)
print('at npc',c.cur_pos,flush=True)
c.s.backlog.clear(); c.s.send(120,struct.pack('>i',NPC))
fr=c.s.pump(2.5)
got=[f for f in fr if f['cmd']==120]
if not got: print('no menu',sorted({f['cmd'] for f in fr}),flush=True); c.s.close(); sys.exit(1)
menu=parse_menu(got[0]['payload'])
print('greet:',menu['greeting'][:80],flush=True)
for g in menu['groups']:
    print(' g%d'%g['group'],[(q['id'],q['name']) for q in g['quests']],flush=True)
print('funcs',[(f['id'],f['name']) for f in menu['functions']],flush=True)
ids=[q['id'] for g in menu['groups'] for q in g['quests'] if q['id']>1000]
if TARGET_Q and TARGET_Q not in ids: ids.insert(0,TARGET_Q)
for qid in ids:
    c.s.backlog.clear(); c.s.send(121,struct.pack('>ii',NPC,qid))
    tr=c.s.pump(1.8); tg=[f for f in tr if f['cmd']==121]
    if tg:
        t=parse_talk(tg[0]['payload'])
        print(' talk',qid,'status',t.get('status'),repr(t.get('text',''))[:120],flush=True)
    else:
        print(' talk',qid,'NO REPLY',sorted({f['cmd'] for f in tr}),flush=True)
if TARGET_Q:
    c.s.backlog.clear(); c.s.send(123,struct.pack('>ii',NPC,TARGET_Q)+bytes([0]))
    dr=c.s.pump(2.5)
    got=[f for f in dr if f['cmd'] in (123,139,5)]
    print('deliver',TARGET_Q,[(f['cmd'],f['payload'][:60].hex()) for f in got],flush=True)
c.s.close()
