# -*- coding: utf-8 -*-
"""1004 千里脚(704009) 驿站传送 → 1010 凤凰台 → 1019 燕子坞，逐图全量扫描。"""
import os, sys, time, struct
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd32, parse_cmd10
from _probe_fight import walk_to

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("start", c.cur_scene, c.cur_name, c.cur_pos, "dead", c.is_dead, flush=True)
s = c.s

if c.cur_scene != 1004:
    ok, _ = c.navigate_to(1004, set())
    print("nav 1004", ok, c.cur_scene, flush=True)
if c.cur_scene != 1004:
    print("ABORT: not in 1004", flush=True); s.close(); raise SystemExit(1)

# 走到千里脚旁
walk_to(c, 240, 640, step=140); s.pump(0.8)
s.backlog.clear(); s.send(77, struct.pack(">i", 704009))
fr = s.pump(2.0)
tbl = [f for f in fr if f["cmd"] == 77]
if tbl:
    p = tbl[0]["payload"]; n = p[0]; i = 1; rows = []
    for _ in range(n):
        idx = p[i]; i += 1
        l = struct.unpack_from(">h", p, i)[0]; i += 2
        nm = p[i:i + l].decode("utf-8", "ignore"); i += l
        money = struct.unpack_from(">i", p, i)[0]; i += 4
        mg = struct.unpack_from(">h", p, i)[0]; i += 2
        rows.append((idx, nm, money, mg))
    print("77 rows", rows, flush=True)

s.backlog.clear(); s.send(8, bytes([2]) + struct.pack(">i", 704009) + bytes([8]))
fr = s.pump(5.0)
got = [f for f in fr if f["cmd"] == 32]
if got:
    info = parse_cmd32(got[0]["payload"]); c.cur_scene, c.cur_name = info["sceneId"], info["name"]
    print("station ->", info, flush=True)
    s.send(10); s.pump(1.2)
else:
    print("station fail", [(f["cmd"], f["payload"][:32]) for f in fr if f["cmd"] in (8, 45)], flush=True)

try:
    c.scan_current_scene([])
except Exception as e:
    print("scan err", e, flush=True)

if c.cur_scene == 1010:
    ok, msg, _ = c.transfer(2)
    print("gate 1010:2", ok, msg, "->", c.cur_scene, c.cur_name, flush=True)
    try:
        c.scan_current_scene([])
    except Exception as e:
        print("scan err", e, flush=True)

print("end", c.cur_scene, c.cur_name, c.cur_pos, "dead", c.is_dead, flush=True)
s.close()
