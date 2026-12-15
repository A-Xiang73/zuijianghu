# -*- coding: utf-8 -*-
"""重连后扫描当前所在场景（登录回包里的 Cmd9 才是完整地图数据）。"""
import os, sys
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
init, ready = c.connect()
rec = c.scan_current_scene(init + ready)
print("npc", rec["npcCount"], [n["name"] for n in rec["npcs"]][:20], flush=True)
print("mon", rec["monsterTotal"], [(g["name"], g["grade"], g["maxHp"], g["count"]) for g in rec["monsterGroups"]], flush=True)
print("portals", [(p["area"], p["name"]) for p in rec["portals"]], flush=True)
c.s.close()
