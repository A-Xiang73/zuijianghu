# -*- coding: utf-8 -*-
"""用 Cmd8 mode3 逐个试场景，反推实际等级墙（Lv22）。"""
import os, sys, struct
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, 'tools'))
from _crawl_live_maps import LiveCrawler, parse_cmd32
from _crawl_live_maps import parse_cmd45_err  # noqa

USER, PWD, ROLE = 'tongtong', 'guo200173', 1131608296
c = LiveCrawler(USER, PWD, ROLE, ROLE); c.connect()
print('at', c.cur_scene, c.cur_name, flush=True)
for sid in (1016, 1019, 1020, 1021, 1022, 1023, 1024, 1027, 1042, 1026):
    c.s.backlog.clear(); c.s.send(8, bytes([3]) + struct.pack('>h', sid))
    fr = c.s.pump(2.5)
    hit = [f for f in fr if f['cmd'] == 32]
    if hit:
        i = parse_cmd32(hit[0]['payload'])
        print(f'{sid} OK -> {i["sceneId"]} {i["name"]}', flush=True)
        c.cur_scene, c.cur_name = i['sceneId'], i['name']
    else:
        err = [f['payload'] for f in fr if f['cmd'] == 8]
        print(f'{sid} FAIL payload={err} cmds={[f["cmd"] for f in fr]}', flush=True)
c.s.close()
