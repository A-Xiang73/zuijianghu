# -*- coding: utf-8 -*-
"""复活 + 查等级 + 去 1003 打低怪验收经验（含 139 原始帧）。"""
import os, sys, time, struct, math
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd10, parse_cmd32
from _probe_fight import attack_payload, lead_payload, decode_139

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("start", c.cur_scene, c.cur_name, c.cur_pos, "dead", c.is_dead)
s = c.s
if c.is_dead:
    for mode in (0, 1, 2):
        s.backlog.clear(); s.send(40, bytes([mode, 0]))
        fr = s.pump(2.5)
        print("relive", mode, [(f["cmd"], f["payload"][:32].hex()) for f in fr if f["cmd"] in (40, 10, 32, 138)])
        got10 = [f for f in fr if f["cmd"] == 10]
        if got10:
            p = parse_cmd10(got10[0]["payload"]); print("  pos", p, "dead=", p["isDead"])
            c.cur_pos = (p["x"], p["y"]); c.is_dead = bool(p["isDead"])
        got32 = [f for f in fr if f["cmd"] == 32]
        if got32:
            print("  scene", parse_cmd32(got32[0]["payload"])); c.cur_scene = parse_cmd32(got32[0]["payload"])["sceneId"]
        if not c.is_dead: break
        time.sleep(0.4)

s.backlog.clear(); s.send(54, struct.pack(">iiB", 1131608296, 2, 5))
rec = s.wait_for(54, 4)
if rec:
    p = rec["payload"]
    print("54 len", len(p), "grade@12", int.from_bytes(p[12:14], "big") if len(p) > 14 else None, p[:48].hex())
time.sleep(0.3)

if c.cur_scene != 1003:
    ok, _ = c.navigate_to(1003, set())
    print("nav1003", ok, c.cur_scene, c.cur_name, c.cur_pos)
rec = c.scan_current_scene([])
mons = [m for m in (rec.get("monsters") or []) if m["name"] == "五毒蛇"] or (rec.get("monsters") or [])
print("mons", len(mons))
if mons:
    m = min(mons, key=lambda v: v["maxHp"])
    mx, my = m["x"], m["y"]
    sx, sy = c.cur_pos
    tx, ty = mx + 16, my + 16
    n = max(1, int((abs(tx - sx) + abs(ty - sy)) // 60))
    for i in range(1, n + 1):
        s.send(133, encode_move(sx + (tx - sx) * i // n, sy + (ty - sy) * i // n)); s.pump(0.05)
    c.cur_pos = (tx, ty); s.pump(0.5)
    print("target", m["name"], m["id"], "lv", m["grade"], "hp", m["maxHp"], "at", mx, my)
    t0 = time.time(); hits = 0
    while time.time() - t0 < 30:
        s.send(143, lead_payload()); s.pump(0.05)
        s.send(136, attack_payload(m["id"], mx, my, tx, ty))
        fr = s.pump(0.55); hits += 1
        for f in fr:
            if f["cmd"] == 139:
                print("139 raw", f["payload"].hex(), decode_139(f["payload"]))
            elif f["cmd"] == 137:
                print("137", f["payload"][:40].hex())
            elif f["cmd"] == 10:
                p = parse_cmd10(f["payload"])
                if p["isDead"]: print("DIED", p); raise SystemExit(0)
        if hits > 40: break
    print("hits", hits, "elapsed", round(time.time() - t0, 1))
s.close()
