# -*- coding: utf-8 -*-
"""高效刷怪：站桩攻击（Cmd136 自身坐标填目标附近），逐只判定 Cmd140 血量。

用法: python tools/_farm_v4.py [seconds] [scene]
"""
import math, os, struct, sys, time
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, 'tools'))
from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd10
from _probe_fight import attack_payload, lead_payload, decode_139
from _farm_spawns import parse_cmd140, connect

SECONDS = float(sys.argv[1]) if len(sys.argv) > 1 else 600
SCENE = int(sys.argv[2]) if len(sys.argv) > 2 else 1003


def grade_now(c):
    c.s.backlog.clear()
    c.s.send(54, struct.pack('>iiB', 1131608296, 1, 5))
    r = c.s.wait_for(54, 3)
    if r and len(r['payload']) >= 16:
        return int.from_bytes(r['payload'][12:14], 'big')
    return None


def kill_one(c, m, hp):
    """对单只怪连击，返回(剩余hp, 是否击杀, 获得经验)。"""
    exp = 0
    for k in range(24):
        c.s.send(143, lead_payload()); c.s.pump(0.02)
        c.s.send(136, attack_payload(int(m['id']), m['x'], m['y'], m['x'] + 6, m['y'] + 6))
        for f in c.s.pump(0.30):
            if f['cmd'] == 140:
                st = parse_cmd140(f['payload'])
                if st and int(st['id']) == int(m['id']):
                    hp = int(st['hp'])
            elif f['cmd'] == 139:
                d = decode_139(f['payload'])
                g = int(d.get('exp_gain') or 0)
                if g: exp += g
        if hp <= 0:
            return hp, True, exp
        if k >= 3 and hp >= int(m.get('maxHp') or hp):
            # 3 刀无变化 = 服务端拒绝攻击（距离/状态），放弃该目标
            return hp, False, exp
    return hp, False, exp


def main():
    c, frames = connect()
    if c.cur_scene != SCENE:
        c.navigate_to(SCENE, set()); c.s.close(); time.sleep(1.2); c, frames = connect()
    print('start', c.cur_scene, c.cur_name, c.cur_pos, flush=True)
    t0 = time.time(); kills = 0; exp_total = 0; grade = grade_now(c)
    print('grade', grade, flush=True)
    round_no = 0
    while time.time() - t0 < SECONDS:
        round_no += 1
        rec = c.scan_current_scene(frames); frames = []
        mons = list(rec.get('monsters') or [])
        mons.sort(key=lambda v: math.hypot(v['x'] - c.cur_pos[0], v['y'] - c.cur_pos[1]))
        print(f' round{round_no} mons={len(mons)} kills={kills} exp={exp_total} t={int(time.time()-t0)}s', flush=True)
        for m in mons:
            if time.time() - t0 >= SECONDS: break
            hp, ok, e = kill_one(c, m, int(m.get('maxHp') or 1))
            exp_total += e
            if ok:
                kills += 1
                if kills % 10 == 0:
                    print(f'  kills={kills} exp={exp_total} last={m["name"]} lv{m.get("grade")}', flush=True)
            if kills % 40 == 0 and kills:
                g = grade_now(c)
                if g and g != grade:
                    grade = g; print(f'  ** GRADE {grade} **', flush=True)
                    if grade >= 21:
                        c.s.close(); print(f'finish kills={kills} exp={exp_total} grade={grade}', flush=True); return
        c.s.close(); time.sleep(1.2); c, frames = connect()
    c.s.close()
    print(f'finish kills={kills} exp={exp_total} grade={grade}', flush=True)

main()
