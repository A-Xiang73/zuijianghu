# -*- coding: utf-8 -*-
"""完整跑一条原服任务：883036 清除食肉秃鹫（接取 → 击杀 → 回小花交付）。"""
import os, sys, time, struct, math, json
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd10, parse_cmd132, parse_cmd32
from _probe_fight import attack_payload, lead_payload, decode_139, walk_to

QID, NPC = 883036, 707002
c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
init, ready = c.connect()
print("start", c.cur_scene, c.cur_name, c.cur_pos, flush=True)
s = c.s

if c.cur_scene != 1007:
    # 世界地图传送（消耗轻功丹）
    s.send(8, bytes([3]) + struct.pack(">h", 1007))
    fr = s.pump(3.5)
    got = [f for f in fr if f["cmd"] == 32]
    if got:
        info = parse_cmd32(got[0]["payload"]); c.cur_scene, c.cur_name = info["sceneId"], info["name"]
        print("tp3 ->", info, flush=True)
        s.send(10); init = s.pump(1.5)
    else:
        print("tp3 fail", [(f["cmd"], f["payload"][:8]) for f in fr if f["cmd"] == 8], flush=True)

# 原服 Cmd122 校验距离：必须先走到任务发布人小花旁边
walk_to(c, 1320, 600); s.pump(0.6)
s.backlog.clear(); s.send(122, struct.pack(">i", QID))
ack = s.wait_for(122, 5)
if ack:
    print("accept", ack["payload"][1:].decode("utf-8", "ignore")[:160].replace("\n", "|"), flush=True)

rec = c.scan_current_scene(init if init else [])
mons = [m for m in (rec.get("monsters") or []) if m["name"] == "食肉秃鹫"]
if not mons:
    rec = c.scan_current_scene([])
    mons = [m for m in (rec.get("monsters") or []) if m["name"] == "食肉秃鹫"]
print("vultures", len(mons), flush=True)
if not mons:
    s.close(); raise SystemExit(1)

m = min(mons, key=lambda v: math.hypot(v["x"] - c.cur_pos[0], v["y"] - c.cur_pos[1]))
walk_to(c, m["x"] + 12, m["y"] + 12); s.pump(0.4)
done = False
for i in range(200):
    s.send(143, lead_payload()); s.pump(0.04)
    s.send(136, attack_payload(m["id"], m["x"], m["y"], *c.cur_pos))
    for f in s.pump(0.35):
        if f["cmd"] == 139:
            print("kill reward", decode_139(f["payload"]), flush=True)
            done = True
        elif f["cmd"] == 10 and parse_cmd10(f["payload"])["isDead"]:
            print("DIED", flush=True); done = True
    if done:
        break
print("killed", done, "hits", i + 1, flush=True)

walk_to(c, 1320, 600); s.pump(0.5)
s.backlog.clear(); s.send(123, struct.pack(">ii", NPC, QID) + bytes([0]))
for f in s.pump(4.0):
    if f["cmd"] in (123, 139, 5):
        print("cmd", f["cmd"], f["payload"][:80].hex(), f["payload"][1:].decode("utf-8", "ignore")[:120], flush=True)
    if f["cmd"] == 10:
        p = parse_cmd10(f["payload"]); c.cur_pos = (p["x"], p["y"])
print("end", c.cur_scene, c.cur_pos, flush=True)
s.close()
