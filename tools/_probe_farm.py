# -*- coding: utf-8 -*-
"""原服刷怪：主城驿站 -> 1008 夷陵庙 -> 连续攻击，量伤害/经验/升级速度。"""
import os, sys, time, struct, math, json
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd10, parse_cmd132
from _probe_fight import attack_payload, lead_payload, decode_139

SECONDS = float(sys.argv[1]) if len(sys.argv) > 1 else 60.0
TARGET_SCENE = int(sys.argv[2]) if len(sys.argv) > 2 else 1008

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("start", c.cur_scene, c.cur_name, c.cur_pos)
s = c.s

def walk(tx, ty, step=150):
    sx, sy = c.cur_pos
    n = max(1, int((abs(tx - sx) + abs(ty - sy)) // step))
    for i in range(1, n + 1):
        s.send(133, encode_move(sx + (tx - sx) * i // n, sy + (ty - sy) * i // n))
        s.pump(0.06)
    c.cur_pos = (tx, ty)

if c.cur_scene != TARGET_SCENE:
    ok, frames = c.navigate_to(TARGET_SCENE, set())
    print("nav", ok, "scene", c.cur_scene, c.cur_name)

rec = c.scan_current_scene([])
mons = rec.get("monsters") or []
print(f"[scan] {c.cur_scene} {c.cur_name} monsters={len(mons)} groups={[(g['name'],g['grade'],g['maxHp']) for g in rec.get('monsterGroups',[])]}")
if not mons:
    print("no monsters"); s.close(); raise SystemExit(1)

hp = {m["id"]: m["maxHp"] for m in mons}
pos = {m["id"]: (m["x"], m["y"]) for m in mons}
lv = {m["id"]: m["grade"] for m in mons}
order = sorted(mons, key=lambda m: (m["grade"], m["maxHp"]))
kills = 0
t0 = time.time(); last_log = 0
while time.time() - t0 < SECONDS and order:
    m = order.pop(0)
    if hp.get(m["id"], 0) <= 0:
        continue
    mx, my = pos[m["id"]]
    if math.hypot(mx - c.cur_pos[0], my - c.cur_pos[1]) > 260:
        walk(mx, my)
        s.pump(0.25)
    hits = 0
    while time.time() - t0 < SECONDS and hp.get(m["id"], 0) > 0:
        s.send(143, lead_payload()); s.pump(0.05)
        s.send(136, attack_payload(m["id"], mx, my, *c.cur_pos))
        fr = s.pump(0.5); hits += 1
        for f in fr:
            cmd = f["cmd"]
            if cmd == 132:
                try:
                    sp = parse_cmd132(f["payload"])
                    if sp.get("id") in hp and sp.get("action") == 0 and "hp" in sp:
                        hp[sp["id"]] = sp["hp"]
                except Exception: pass
            elif cmd == 137:
                pass
            elif cmd == 139:
                d = decode_139(f["payload"])
                kills += 1
                print(f"[kill] {m['name']} lv{lv.get(m['id'])} hits={hits} exp={d.get('exp_gain')} grade={d.get('grade')} next={d.get('next_exp')}")
            elif cmd == 10:
                p = parse_cmd10(f["payload"])
                if p.get("isDead"):
                    print("[death]", p); raise SystemExit(0)
        if hits > 60:
            print(f"  giveup {m['name']} hp={hp.get(m['id'])}"); break
    if hp.get(m["id"], 0) <= 0:
        pass
    if time.time() - t0 - last_log > 10:
        last_log = time.time() - t0
        print(f"  t={last_log:.0f}s kills={kills}")

print("done kills=", kills, "scene", c.cur_scene, "pos", c.cur_pos)
s.close()

