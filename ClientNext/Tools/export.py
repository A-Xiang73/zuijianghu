"""From a 7095177 checkout, regenerate the offline level without starting a server."""
from pathlib import Path
from types import SimpleNamespace
import os,sys,json
root=Path(__file__).resolve().parents[1]
repo=root.parent
sys.dont_write_bytecode=True
sys.path.insert(0,str(repo/'server'))
os.chdir(repo)
from game.world.scene_manager import SceneIndex,scene_npc_id,GRID
from game.handlers.scene_move import _resolve_scene_npcs
from zjh.constants import BIRTH_X,BIRTH_Y,DEFAULT_SCENE_ID
def config(k):return json.loads(Path('server/config/'+k+'.json').read_text(encoding='utf8'))
index=SceneIndex('work/res/resources/data/scn',config_path='server/config/scenes.json')
sid=DEFAULT_SCENE_ID
w,h,data=index.walk_grid(sid)
assert (sid,w,h,GRID)==(1001,45,42,20)
rows=[''.join(format(data[2*(r*w+c)]&15,'x') for c in range(w)) for r in range(h)]
assert sum(t.count('0') for t in rows)==687
out=['|'.join(map(str,[sid,w,h,GRID,BIRTH_X,BIRTH_Y]))]+rows
def emit(*items):out.append('|'.join(map(str,items)))
for i,(x,y,name,obj,grade) in enumerate(_resolve_scene_npcs(SimpleNamespace(scene_id=sid,x=BIRTH_X,y=BIRTH_Y,scenes=index))):
    emit('n',x,y,name,obj,scene_npc_id(sid,i))
a=index.areas(sid)[0]
emit('p',a['name'],a['target'],*a['center'],*(y*w+x for x,y in a['points']))
q=config('quests')['883000']
emit('q',q['name'],q['accept_text'],q['deliver_text'],q['reward_exp'],q['reward_money'],config('items')[str(q['reward_item_id'])]['name'],q['reward_item_num'])
s=next(s for s in config('skills')['learned'] if s['id']==102)
assert '14' in s['effects'][1] and '4 秒' in s['effects'][1]
m=config('menus')['trees']
for t in m[0]['items']+[m[1]]:emit('m',t['name'],*(u['name'] for u in t['items']))
(root/'Unity/Assets/Resources/Bitao.txt').write_text('\n'.join(out)+'\n',encoding='utf8')
