# -*- coding: utf-8 -*-
"""借死亡复活点跨图：在当前图被高级怪打死 → Cmd40 mode0 → 观察复活落点。"""
import os, sys, time, math
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, parse_cmd10, parse_cmd32
from _probe_fight import attack_payload, lead_payload, walk_to

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("start", c.cur_scene, c.cur_name, c.cur_pos, "dead", c.is_dead, flush=True)
s = c.s
if c.is_dead:
    s.send(40, bytes([0, 0])); s.pump(3.0)
    print("was dead, revived", flush=True)

rec = c.scan_current_scene([])
mons = rec.get("monsters") or []
if not mons:
    print("no monsters"); s.close(); raise SystemExit(1)
m = min(mons, key=lambda v: math.hypot(v["x"] - c.cur_pos[0], v["y"] - c.cur_pos[1]))
print("target", m["name"], m["grade"], (m["x"], m["y"]), flush=True)
walk_to(c, m["x"] + 15, m["y"] + 15); s.pump(0.4)

dead = False
if len(sys.argv) > 1 and sys.argv[1] == "wait":
    # 不还手，站着让高级怪打，30 秒内必死
    for f in s.pump(30.0):
        if f["cmd"] == 10:
            p = parse_cmd10(f["payload"])
            if p["isDead"]:
                dead = True
                print("died at", p, flush=True)
else:
    for i in range(30):
        s.send(143, lead_payload()); s.pump(0.05)
        s.send(136, attack_payload(m["id"], m["x"], m["y"], *c.cur_pos))
        for f in s.pump(0.5):
            if f["cmd"] == 10:
                p = parse_cmd10(f["payload"])
                if p["isDead"]:
                    dead = True
                    print("died at", p, flush=True)
        if dead:
            break
print("dead?", dead, flush=True)
if dead:
    s.send(40, bytes([0, 0]))
    for f in s.pump(5.0):
        if f["cmd"] == 32:
            print("revive ->", parse_cmd32(f["payload"]), flush=True)
        elif f["cmd"] == 10:
            print("10", parse_cmd10(f["payload"]), flush=True)
        elif f["cmd"] == 40:
            print("40", f["payload"][:60].decode("utf-8", "ignore"), flush=True)
s.close()
