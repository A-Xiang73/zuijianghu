"""Recreate the legacy art references from the full 7095177 checkout."""
from pathlib import Path as P
import os,sys
base=P(__file__).resolve().parents[1]
repo=base.parent
target=base/'Build'/'Legacy'
target.mkdir(parents=True,exist_ok=True)
sys.dont_write_bytecode=True
sys.path[:0]=[str(repo/'tools'),str(repo/'server')]
os.chdir(repo)
from extract_scn import Reader,parse_scene
from obj_render import read_obj
from img_decode import decode_file
import game.world.models as m
import json,base64
root=P("work/res/resources/data")
r=Reader((root/'scn/1001.scn').read_bytes())
meta=parse_scene(r.data)
gw,gh,nt=r.u16()&16383,r.u16(),r.u16()
tiles={}
for _ in range(r.u8()):
 iid=r.u16()
 for j in range(r.u16()):
  b,x,y,a=r.take(4)
  tiles[16*y+x]=[iid,b&15,b>>4]
  assert a==255
assert r.u8()==0
cells=list(r.take(gw*gh*2))
oid=[r.u16() for _ in range(r.u8())]
dood=[[(r.i16(),r.i16(),r.u16(),r.u8()) for i in range(r.u16())] for _ in range(4)]
iid=[r.u16() for i in range(r.u8())]
clips=[[(r.i16(),r.i16(),r.u16()) for i in range(r.u16())] for _ in range(3)]
assert r.u8()==1
r.take(4);r.utf8();r.u8();r.take(r.u8()*2)
r.take(8);assert r.utf8()=='碧桃山';r.u16()
bgw,bgh=r.u16(),r.u16()
assert not r.u8()
n=r.u8();bid=r.u16()
bclips=[(r.i16(),r.i16(),r.u16()) for _ in range(n)]
fills=[r.i32()&0xffffff for _ in range(r.u8())]
mini=r.take(r.i32())
if mini.startswith(b'\x89PNG'):(target/"oldmini.png").write_bytes(mini)
assert r.remaining()==0
npcs=json.load(open('server/config/npcs.json',encoding='utf8'))['scene_npcs']['1001']
ms=json.load(open('server/config/monsters.json',encoding='utf8'))['scene_live_spawns']['1001']
print('minimap',len(mini),'bg',bgw,bgh,bid)
print([(q['name'],q['obj_id'],q['imgs'])for q in npcs])
players=[]
for j in range(6):
 for s in (0,1):
  hair,face=m.looks_for(j,s,0,0)
  players.append(dict(obj_id=m.sprite_obj_id(j,s,255),imgs=m._slot_images(hair,face,j,s,False)))
objs={}
resources=set([*iid,bid]+[d[0] for d in tiles.values()])
for actor in players+npcs+ms:
 resources.update(actor['imgs'])
def add(k):
 if k in objs:return
 o=read_obj(root/('obj/%s.obj'%k))
 imgs=[x[0] for x in o['imgs']]
 resources.update(imgs)
 frames=[list(o['frameData'][i+3:i+3+4*o['frameData'][i+2]]) for i in o['frameOffs']]
 anims=[list(o['animData'][i+3:i+3+2*o['animData'][i+2]])for i in o['animOffs']]
 objs[k]=dict(imgs=imgs,frames=frames,anims=anims,aal=o.get('aal',[]),type=o['objectType'],subs=o['subs'])
 for sub in o['subs']:add(sub)
for k in set(oid+[a['obj_id'] for a in players+npcs+ms]):add(k)
imgs={}
for k in (resources-{-1,65535}):
 b=decode_file(str(root/('img/%s.img'%k)))
 imgs[k]=dict(png=base64.b64encode(b['png']).decode(),clips=list(b.get('clips',b'')),x=b.get('xnum',0),y=b.get('ynum',0))
print('resources',len(imgs))
(target/'scene-data.json').write_text(json.dumps(dict(tiles=tiles,cells=cells,oid=oid,dood=dood,clips=clips,iid=iid,bid=bid,bclips=bclips,fills=fills,objs=objs,players=players,npcs=npcs,mobs=ms,imgs=imgs),ensure_ascii=False),encoding='utf8')
