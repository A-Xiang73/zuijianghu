"""Export review sheets from the pinned server checkout without starting a game service."""
import ast,csv,json,sys
from pathlib import Path
from collections import Counter,defaultdict
main=Path(__file__).resolve().parents[1]
repo=main.parent
out=main/'Docs'/'Inventory'
out.mkdir(parents=True,exist_ok=True)
def config(name):
    return json.loads((repo/'server/config'/(name+'.json')).read_text(encoding='utf-8-sig'))
def write(name,header,rows):
    with (out/(name+'.csv')).open('w',encoding='utf-8-sig',newline='') as stream:
        sink=csv.writer(stream);sink.writerow(header.split('|'))
        for row in rows:
            sink.writerow(["'"+v if isinstance(v,str) and v.startswith(('=','+','-','@')) else v for v in row])
    print(name,len(rows))
scenes=config('scenes')
edges=scenes['edges']
npcs=config('npcs')['scene_npcs']
outgoing=Counter(str(e['from']) for e in edges)
mol=config('monsters')['scene_templates']
rank={'1001':'0 原型','1002':'1 首次跨图','1003':'2 野外样板','1004':'2 城市场景样板'}
rows=[]
for k,s in scenes['scenes'].items():
    f=repo/'work/res/resources/data/scn'/(k+'.scn')
    rows.append([k,s['name'],'碧桃山' if k=='1001' else s['name'],s['gw'],s['gh'],s['map_type'],s['music'],outgoing[k],
                len(npcs.get(k,[])),'有' if k in mol else '无','有' if f.is_file() else '缺',rank.get(k,'3 待排期'),
                '离线可走，需遮挡校准' if k=='1001' else '未迁移'])
write('Scenes','场景ID|配置名|建议显示名|列|行|类型值|音乐ID|出边数|NPC配置数|怪物配置|SCN|建议批次|客户端状态',rows)
write('Edges','起点|出口区|目标|目标区|目标显示名|中心XY|落点XY|状态',[[e['from'],e['area'],e['to'],e['to_area'],e['name'],e['center'],e['spawn'],'仅山口触发' if e['from']==1001 else '待走查'] for e in edges])
qs=config('quests')
write('Quests','任务ID|名称|NPC|来源|事件|前置|等级|本期状态|联调重点',[[i,q['name'],q.get('npc_name'),q.get('source'),q.get('event'),q.get('prereq'),q.get('req_level'),'本地交付' if i=='883000' else '待迁移','核对事件推断及触发条件' if not q.get('event') else '接取、进度、重登及防重'] for i,q in qs.items()])
game=repo/'server/game'
def tree(path):return ast.parse(path.read_text(encoding='utf-8-sig'))
commands=next(ast.literal_eval(n.value) for n in tree(game/'router.py').body if isinstance(n,ast.Assign) and any(getattr(t,'id',None)=='COMMANDS' for t in n.targets))
defs=defaultdict(list)
for file in sorted(game.rglob('*.py')):
    for node in ast.walk(tree(file)):
        if isinstance(node,ast.FunctionDef) and node.name in commands.values():
            defs[node.name].append(file.relative_to(repo).as_posix()+'#L'+str(node.lineno))
batches=[{277,20,18,16,6,10,133,39,45,1,217},{118,120,121,122,123,125,73,124,8,136,129,143,34,131,40,24,263,43,207}]
def batch(cmd,method):
    if method=='on_ignore':return '忽略处理，核对用途'
    if cmd in batches[0]:return '1 登录与世界'
    if cmd in batches[1]:return '2 核心玩法'
    return '3 按系统联调'
write('Commands','命令ID|注册方法|仓库定义位置（候选）|建议批次|在线验证',[[i,m,' / '.join(defs[m]) or '需查动态绑定',batch(i,m),'待验证'] for i,m in sorted(commands.items())])
m=config('menus')['trees'][0]['items']
links={'人物属性':'本地数值','武功技能':'本地列表','药品':'本地数量','任务明细':'指引','当前地图':'可操作','常规设定':'操作说明','设置按键':'操作说明'}
write('Menus','分类|入口|旧ID|原型表现|建议联调模块',[[g['name'],e['name'],e['id'],links.get(e['name'],'保留入口'),module] for g,module in zip(m,['角色与技能','物品与穿戴','任务与世界','经济与运营','社交','组织与关系','养成','设置与会话']) for e in g['items']])
print('missing scene assets',sum(row[10]=='缺' for row in rows),'unknown bindings',sum(not defs[h] for h in commands.values()))
