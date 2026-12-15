# -*- coding: utf-8 -*-
"""稳健刷经验：每轮重扫，目标连续未掉血就换下一个；命中以 139(经验) 为准。"""
import os, sys, time, struct, math
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd10, parse_cmd132
from _probe_fight import attack_payload, lead_payload, decode_139

SECONDS = float(sys.argv[1]) if len(sys.argv) > 1 else 300.0
SCENE = int(sys.argv[2]) if len(sys.argv) > 2 else 1003
c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("start", c.cur_scene, c.cur_name, c.cur_pos, "dead", c.is_dead, flush=True)
s = c.s
if c.cur_scene != SCENE:
    ok, _ = c.navigate_to(SCENE, set())
    print("nav", ok, c.cur_scene, flush=True)

def scan():
    rec = c.scan_current_scene([])
    ms = rec.get("monsters") or []
    hp = {m["id"]: m["maxHp"] for m in ms}
    pos = {m["id"]: (m["x"], m["y"]) for m in ms}
    return ms, hp, pos

mons, hp, pos = scan()
print("scan", len(mons), flush=True)
kills = 0; exp0 = None; expN = None; cur_hp = None; empty = 0
t0 = time.time()
last_scan = time.time()
while time.time() - t0 < SECONDS:
    if time.time() - last_scan > 45 or not mons:
        mons, hp, pos = scan(); last_scan = time.time()
        if not mons:
            empty += 1
            if empty >= 3:
                print("  no monsters after 3 rescans, stop", flush=True)
                break
            time.sleep(1.0); continue
        empty = 0
    target = None
    for m in sorted(mons, key=lambda v: math.hypot(v["x"] - c.cur_pos[0], v["y"] - c.cur_pos[1])):
        if hp.get(m["id"], 0) > 0:
            target = m; break
    if target is None:
        mons, hp, pos = scan(); last_scan = time.time(); continue
    mx, my = pos[target["id"]]
    sx, sy = c.cur_pos
    if math.hypot(mx - sx, my - sy) > 60:
        tx, ty = mx + 12, my + 12
        n = max(1, int((abs(tx - sx) + abs(ty - sy)) // 140))
        for i in range(1, n + 1):
            s.send(133, encode_move(sx + (tx - sx) * i // n, sy + (ty - sy) * i // n)); s.pump(0.07)
        c.cur_pos = (tx, ty); s.pump(0.3)
    before = hp.get(target["id"], 0); got139 = False; dmg = False
    for _ in range(6):
        s.send(143, lead_payload()); s.pump(0.05)
        s.send(136, attack_payload(target["id"], mx, my, *c.cur_pos))
        fr = s.pump(0.4)
        for f in fr:
            if f["cmd"] == 132:
                try:
                    sp = parse_cmd132(f["payload"])
                    if sp.get("id") == target["id"] and "hp" in sp:
                        hp[target["id"]] = sp["hp"]; dmg = True
                except Exception: pass
            elif f["cmd"] == 139:
                d = decode_139(f["payload"]); got139 = True
                if d.get("max_hp"):
                    cur_hp = d["max_hp"]
                if d.get("exp") is not None: expN = d["exp"]
                if exp0 is None and d.get("exp") is not None: exp0 = d["exp"] - d.get("exp_gain", 0)
                if "grade" in d: print("  LEVELUP", d, flush=True)
        if got139: break
    if got139:
        kills += 1; hp[target["id"]] = 0
        if kills % 5 == 0:
            print(f"  kills={kills} exp={expN} hp={cur_hp} t={time.time()-t0:.0f}s", flush=True)
    elif not dmg:
        hp[target["id"]] = 0   # 打不到就放弃，换下一个
    else:
        hp[target["id"]] = max(0, hp.get(target["id"], before)) if before else 0

print(f"kills={kills} exp {exp0}->{expN} elapsed={time.time()-t0:.0f}s scene={c.cur_scene}", flush=True)
s.close()
