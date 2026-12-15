# -*- coding: utf-8 -*-
"""实测：驿站进 1023 后走 area2 传送门，看服务端是否按等级拦截 1024。"""
import os, sys, time
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, 'tools'))
from _collect_unlocked import new_conn, station, tp3, walk

c = new_conn()
print('start', c.cur_scene, c.cur_name, c.cur_pos, flush=True)
if c.cur_scene != 1023:
    if c.cur_scene != 1004:
        ok = station(c, 10)
        print('station10 ok=', ok, '->', c.cur_scene, c.cur_name, flush=True)
    if c.cur_scene == 1023:
        walk(c, 90, 1590)
        time.sleep(1.0)
        c.s.close()
        c = new_conn()
        print('after walk scene=', c.cur_scene, c.cur_name, c.cur_pos, flush=True)
    else:
        # 尝试直接 gate 传送（从当前图 area2）
        ok, msg, _ = c.transfer(2)
        print('gate2 from', c.cur_scene, 'ok=', ok, 'msg=', msg, '->', c.cur_scene, c.cur_name, flush=True)
c.s.close()
