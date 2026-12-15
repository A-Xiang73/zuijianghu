# -*- coding: utf-8 -*-
"""探测等级墙：mode3 世界传送带基线对照；gate 传送门单独测。"""
import os, sys, struct, time
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, 'tools'))
from _crawl_live_maps import LiveCrawler, parse_cmd32, encode_move
USER, PWD, ROLE = 'tongtong', 'guo200173', 1131608296

def conn():
    c = LiveCrawler(USER, PWD, ROLE, ROLE); c.connect(); return c

def tp3(c, sid, wait=3.0):
    c.s.backlog.clear(); c.s.send(8, bytes([3]) + struct.pack('>h', sid))
    fr = c.s.pump(wait)
    cmds = [f['cmd'] for f in fr]
    for f in fr:
        if f['cmd'] == 32:
            i = parse_cmd32(f['payload']); c.cur_scene, c.cur_name = i['sceneId'], i['name']
            return True, i, cmds
    errs = [f['payload'][:60].decode('utf-8', 'ignore') for f in fr if f['cmd'] in (8, 9, 10, 30)]
    return False, errs, cmds

c = conn()
print('at', c.cur_scene, c.cur_name, c.cur_pos, flush=True)
# 基线：低等级图必须成功
for sid in (1009, 1023, 1024, 1026, 1042, 1017, 1027):
    ok, info, cmds = tp3(c, sid)
    print('mode3', sid, 'OK' if ok else 'FAIL', info, 'cmds=', cmds[:8], flush=True)
    if ok and sid != 1023:
        tp3(c, 1008)
    if c.cur_scene == 1023:
        break
c.s.close()
