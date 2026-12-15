#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""探测 1004 襄阳城传送 NPC（千里脚、六大门派接引人）的 Cmd 120 菜单。"""
import os, struct, sys, time
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from zjh_game_client import GameSession, auth_login, DEFAULT_HOST, DEFAULT_PORT, CHANNEL, sstr, parse_npc_functions
from _crawl_live_maps import LiveCrawler

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
c.navigate_to(1004, set())
assert c.s is not None
for nid, name in [
    (704009, "千里脚"),
    (704031, "无花岛石路"),
    (704032, "天魔教宋岩"),
    (704033, "铁血门杨迅"),
    (704034, "轩辕社陆离"),
    (704035, "逍遥派孙章"),
    (704036, "飘渺宫赵大"),
]:
    c.s.send(120, struct.pack(">i", nid))
    rec = c.s.wait_for(120, 4.0)
    if rec:
        try:
            fn = parse_npc_functions(rec["payload"])
            print(f"NPC {nid} {name}: dialog={fn['dialog']!r} funcs={fn['functions']}")
        except Exception as e:
            print(f"NPC {nid} {name}: err={e} hex={rec['payload'].hex()[:120]}")
    else:
        print(f"NPC {nid} {name}: timeout")
c.navigate_to(1001, set())
c.s.close()
