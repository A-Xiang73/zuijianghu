# -*- coding: utf-8 -*-
"""从 1008 正常走门进 1007（Cmd9 完整下发），再跑 883036：读详情 → 打秃鹫 → 交付。"""
import os, sys, time, struct, math
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd10, parse_cmd32, parse_cmd132
from _probe_fight import attack_payload, lead_payload, decode_139, walk_to

QID, NPC = 883036, 707002
c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
init, ready = c.connect()
print("start", c.cur_scene, c.cur_name, c.cur_pos, flush=True)
s = c.s

def tp3(sid):
    s.backlog.clear(); s.send(8, bytes([3]) + struct.pack(">h", sid))
    fr = s.pump(3.5)
    got = [f for f in fr if f["cmd"] == 32]
    if got:
        info = parse_cmd32(got[0]["payload"]); c.cur_scene, c.cur_name = info["sceneId"], info["name"]
        print("tp3 ->", info, flush=True); s.send(10); s.pump(1.2); return True
    print("tp3 fail", [f["payload"][:8].hex() for f in fr if f["cmd"] == 8], flush=True)
    return False

if c.cur_scene != 1008:
    tp3(1008)
if c.cur_scene == 1008:
    ok, msg, _ = c.transfer(2)
    print("gate 1008:2", ok, msg, "->", c.cur_scene, c.cur_name, flush=True)

if c.cur_scene != 1007:
    print("ABORT not in 1007", flush=True); s.close(); raise SystemExit(1)

s.backlog.clear(); s.send(126, struct.pack(">i", QID))
for f in s.pump(2.0):
    if f["cmd"] == 126:
        pl = f["payload"]
        print("126 len", len(pl), "flag", pl[0], pl[1:].decode("utf-8", "ignore")[:200].replace("\n", "|"), flush=True)

rec = c.scan_current_scene([])
mons = [m for m in (rec.get("monsters") or []) if m["name"] == "食肉秃鹫"]
print("scan", rec["monsterTotal"], "vultures", len(mons), flush=True)
if not mons:
    s.close(); raise SystemExit(1)

killed = 0
for target in sorted(mons, key=lambda v: math.hypot(v["x"] - c.cur_pos[0], v["y"] - c.cur_pos[1])):
    walk_to(c, target["x"] + 12, target["y"] + 12); s.pump(0.4)
    for i in range(120):
        s.send(143, lead_payload()); s.pump(0.04)
        s.send(136, attack_payload(target["id"], target["x"], target["y"], *c.cur_pos))
        hit = False
        for f in s.pump(0.32):
            if f["cmd"] == 139:
                print("kill", decode_139(f["payload"]), flush=True); killed += 1; hit = True
            elif f["cmd"] == 10 and parse_cmd10(f["payload"])["isDead"]:
                print("DIED", flush=True); s.close(); raise SystemExit(1)
        if hit: break
    if killed: break
print("killed", killed, flush=True)

walk_to(c, 1320, 600); s.pump(0.6)
s.backlog.clear(); s.send(123, struct.pack(">ii", NPC, QID) + bytes([0]))
for f in s.pump(4.0):
    if f["cmd"] in (123, 139, 5, 117):
        print("cmd", f["cmd"], f["payload"][:100].hex(), "|", f["payload"][1:].decode("utf-8", "ignore")[:160].replace("\n", "|"), flush=True)
print("end", c.cur_scene, c.cur_pos, flush=True)
s.close()
