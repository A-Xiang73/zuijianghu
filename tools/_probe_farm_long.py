# -*- coding: utf-8 -*-
"""长时间刷怪测会话存活与经验速度：1003/1006 自选，只打能一击必杀的怪。"""
import os, sys, time, struct, math
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd10, parse_cmd132
from _probe_fight import attack_payload, lead_payload, decode_139

SECONDS = float(sys.argv[1]) if len(sys.argv) > 1 else 150.0
SCENE = int(sys.argv[2]) if len(sys.argv) > 2 else 1003
c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("start", c.cur_scene, c.cur_name, c.cur_pos, "dead", c.is_dead)
s = c.s
if c.cur_scene != SCENE:
    ok, _ = c.navigate_to(SCENE, set()); print("nav", ok, c.cur_scene)
rec = c.scan_current_scene([])
mons = rec.get("monsters") or []
print("scene", c.cur_scene, "monsters", len(mons), [(g["name"], g["grade"], g["maxHp"]) for g in rec.get("monsterGroups", [])])
if not mons:
    s.close(); raise SystemExit(1)
hp = {m["id"]: m["maxHp"] for m in mons}
pos = {m["id"]: (m["x"], m["y"]) for m in mons}
kills = 0; exp0 = None; expN = None
t0 = time.time()
seen_ids = set()
while time.time() - t0 < SECONDS:
    alive = [m for m in mons if hp.get(m["id"], 0) > 0]
    if not alive:
        # 重新扫描找新刷的怪
        rec = c.scan_current_scene([])
        mons = rec.get("monsters") or []
        for m in mons:
            hp.setdefault(m["id"], m["maxHp"]); pos[m["id"]] = (m["x"], m["y"])
        continue
    m = min(alive, key=lambda v: math.hypot(v["x"] - c.cur_pos[0], v["y"] - c.cur_pos[1]))
    mx, my = pos[m["id"]]
    sx, sy = c.cur_pos
    if math.hypot(mx - sx, my - sy) > 70:
        tx, ty = mx + 15, my + 15
        n = max(1, int((abs(tx - sx) + abs(ty - sy)) // 80))
        for i in range(1, n + 1):
            s.send(133, encode_move(sx + (tx - sx) * i // n, sy + (ty - sy) * i // n)); s.pump(0.04)
        c.cur_pos = (tx, ty); s.pump(0.35)
    s.send(143, lead_payload()); s.pump(0.04)
    s.send(136, attack_payload(m["id"], mx, my, *c.cur_pos))
    fr = s.pump(0.45)
    for f in fr:
        if f["cmd"] == 132:
            try:
                sp = parse_cmd132(f["payload"])
                if sp.get("id") in hp and sp.get("action") == 0 and "hp" in sp:
                    hp[sp["id"]] = sp["hp"]
            except Exception: pass
        elif f["cmd"] == 139:
            d = decode_139(f["payload"])
            if d.get("exp") is not None:
                if exp0 is None: exp0 = d["exp"]
                expN = d["exp"]
            if d.get("exp_gain") is not None or "grade" in d:
                print("  [lvl?]", d)
            kills += 1
        elif f["cmd"] == 10:
            p = parse_cmd10(f["payload"])
            if p["isDead"]:
                print("DIED", p); raise SystemExit(0)
    if int(time.time() - t0) % 30 == 0:
        pass
print(f"kills={kills} exp {exp0}->{expN} delta={(expN or 0)-(exp0 or 0)} elapsed={time.time()-t0:.0f}s scene={c.cur_scene}")
s.close()
