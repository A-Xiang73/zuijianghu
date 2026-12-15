# -*- coding: utf-8 -*-
"""查看当前任务列表（Cmd125）并打印状态。"""
import json,os,sys
BASE=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0,os.path.join(BASE,'tools'))
from _farm_spawns import connect
from zjh_game_client import parse_quest_list
c,frames=connect()
c.s.backlog.clear(); c.s.send(125)
r=c.s.wait_for(125,5)
if not r: print('no 125'); c.s.close(); sys.exit(1)
ql=parse_quest_list(r['payload'])
print('daily',ql['dailyNum'],'max',ql['maxNum'],'count',ql['count'],'left',ql['left'])
for q in ql['quests']:
    print(json.dumps(q,ensure_ascii=False))
c.s.close()
