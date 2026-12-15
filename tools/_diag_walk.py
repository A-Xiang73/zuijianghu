# -*- coding: utf-8 -*-
"""对比：不走位直接攻击 vs 先发 Cmd133 再攻击，验证移动包是否是命中前提。"""
import math
import os
import sys

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
import _auto_level as A  # noqa: E402
from _farm_spawns import connect, parse_cmd140  # noqa: E402


def shot(c, m, hp, tag, n=10):
    for i in range(1, n + 1):
        sx, sy = c.cur_pos
        c.s.send(143, A.lead_payload()); c.s.pump(0.02)
        c.s.send(136, A.attack_payload(int(m["id"]), m["x"], m["y"], sx, sy))
        fr = c.s.pump(0.24)
        for f in fr:
            if f["cmd"] == 140:
                st = parse_cmd140(f["payload"])
                if st and int(st["id"]) == int(m["id"]):
                    hp = int(st["hp"])
        print(f"{tag} #{i} hp={hp} frames={[f['cmd'] for f in fr][:5]}", flush=True)
        if hp <= 0:
            break
    return hp


c, frames = connect()
rec = c.scan_current_scene(frames)
mons = [m for m in rec.get("monsters") or [] if not str(m.get("name", "")).startswith(("【精】", "[精]"))]
mons.sort(key=lambda v: math.hypot(v["x"] - c.cur_pos[0], v["y"] - c.cur_pos[1]))
m = mons[0]
print("scene", c.cur_scene, "pos", c.cur_pos, "target", m["name"], m["id"], m["x"], m["y"], flush=True)
hp = shot(c, m, int(m.get("maxHp") or 1), "no-walk")
for k in range(4):
    c.s.send(133, A.encode_move(c.cur_pos[0] + (k + 1) * 10, c.cur_pos[1]))
    c.s.pump(0.3)
print("sent 133, pos", c.cur_pos, flush=True)
hp = shot(c, m, hp, "after-133")
c.s.close()
