# -*- coding: utf-8 -*-
"""定位攻击距离阈值：把角色依次放到目标 120/80/50/20px 处各打 3 次。"""
import math
import os
import sys

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
import _auto_level as A  # noqa: E402
from _crawl_live_maps import encode_move, parse_cmd10  # noqa: E402
from _farm_spawns import connect, parse_cmd140  # noqa: E402


def read_pos(c):
    c.s.backlog.clear()
    c.s.send(10)
    for f in c.s.pump(0.5):
        if f["cmd"] == 10:
            try:
                p = parse_cmd10(f["payload"])
                return (p["x"], p["y"], p["isDead"])
            except Exception:
                pass
    return None


def move_near(c, tx, ty, hold=90):
    """先大步瞬移，再 10px 小步逼近，每次回读 Cmd10。"""
    for gap in (hold + 60, hold + 30, hold):
        px = max(0, tx - gap)
        for k in range(1, 5):
            c.s.send(133, encode_move(px + k * 8, ty))
            c.s.pump(0.3)
    return read_pos(c)


c, frames = connect()
rec = c.scan_current_scene(frames)
mons = [m for m in rec.get("monsters") or [] if not str(m.get("name", "")).startswith(("【精】", "[精]"))]
mons.sort(key=lambda v: math.hypot(v["x"] - c.cur_pos[0], v["y"] - c.cur_pos[1]))
m = mons[0]
print("login pos", c.cur_pos, "target", m["name"], m["id"], m["x"], m["y"], flush=True)
print("after scan read_pos", read_pos(c), flush=True)

hp = int(m.get("maxHp") or 1)
for gap in (120, 80, 50, 20):
    px = max(0, int(m["x"]) - gap)
    for k in range(1, 5):
        c.s.send(133, encode_move(px + k * 8, int(m["y"])))
        c.s.pump(0.3)
    pos = read_pos(c)
    print(f"--- gap={gap} send=({px+32},{m['y']}) read={pos}", flush=True)
    for i in range(1, 4):
        sx, sy = c.cur_pos
        c.s.send(143, A.lead_payload()); c.s.pump(0.02)
        c.s.send(136, A.attack_payload(int(m["id"]), m["x"], m["y"], sx, sy))
        fr = c.s.pump(0.24)
        for f in fr:
            if f["cmd"] == 140:
                st = parse_cmd140(f["payload"])
                if st and int(st["id"]) == int(m["id"]):
                    hp = int(st["hp"])
        print(f"  hit{i} hp={hp} frames={[f['cmd'] for f in fr][:5]}", flush=True)
c.s.close()
