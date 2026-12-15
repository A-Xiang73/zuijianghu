# -*- coding: utf-8 -*-
"""刷怪 v5：scan 后重连拿真实坐标；移动只按本地推算（Cmd10 位置反馈滞后不可信）。

用法: python tools/_farm_v5.py [seconds] [scene]
"""
import math, os, struct, sys, time
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, 'tools'))
from _crawl_live_maps import encode_move, parse_cmd10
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


def walk(c, tx, ty, stop=26):
    """按本地推算位置移动，每步 <=110px。服务端会接受连续小步。"""
    for _ in range(80):
        sx, sy = c.cur_pos
        if math.hypot(tx - sx, ty - sy) <= stop:
            return True
        dx, dy = tx - sx, ty - sy
        L = max(1, max(abs(dx), abs(dy))); s = min(110, L)
        nx, ny = sx + int(dx * s / L), sy + int(dy * s / L)
        c.s.send(133, encode_move(nx, ny))
        c.s.pump(0.26)
        c.cur_pos = (nx, ny)
    return False


def kill_one(c, m, hp):
    exp = 0
    base = int(m.get('maxHp') or hp)
    for k in range(30):
        sx, sy = c.cur_pos
        c.s.send(143, lead_payload()); c.s.pump(0.02)
        c.s.send(136, attack_payload(int(m['id']), m['x'], m['y'], sx, sy))
        for f in c.s.pump(0.26):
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
    return hp, False, exp


def check_dead(c):
    """Cmd10 查是否死亡（位置字段会滞后，isDead 是实时的）。"""
    c.s.backlog.clear()
    c.s.send(10)
    for f in c.s.pump(0.5):
        if f['cmd'] == 10:
            try:
                return bool(parse_cmd10(f['payload'])['isDead'])
            except Exception:
                return False
    return False


def revive(c):
    c.s.backlog.clear()
    c.s.send(40, bytes([0, 0]))
    c.s.pump(1.6)


def main():
    c, frames = connect()
    if c.cur_scene != SCENE:
        c.navigate_to(SCENE, set()); c.s.close(); time.sleep(1.2); c, frames = connect()
    print('start', c.cur_scene, c.cur_name, c.cur_pos, flush=True)
    t0 = time.time(); kills = 0; exp_total = 0; grade = grade_now(c)
    print('grade', grade, flush=True)
    while time.time() - t0 < SECONDS:
        rec = c.scan_current_scene(frames)
        mons = list(rec.get('monsters') or [])
        # scan 会移动角色，重连拿回服务端真实坐标
        c.s.close(); time.sleep(1.2)
        c, frames = connect()
        mons.sort(key=lambda v: math.hypot(v['x'] - c.cur_pos[0], v['y'] - c.cur_pos[1]))
        print(f' scan mons={len(mons)} kills={kills} exp={exp_total} pos={c.cur_pos} t={int(time.time()-t0)}s', flush=True)
        conn_t = time.time()
        idx = 0
        for m in mons:
            if time.time() - t0 >= SECONDS: break
            idx += 1
            # 原服 ~450s 断线，每 200s 主动重连一次（怪列表位置略有偏差可接受）
            if time.time() - conn_t > 200:
                c.s.close(); time.sleep(1.2)
                c, frames = connect()
                if c.cur_scene != SCENE:
                    c.navigate_to(SCENE, set()); c.s.close(); time.sleep(1.2)
                    c, frames = connect()
                conn_t = time.time()
            if kills and kills % 5 == 0 and check_dead(c):
                print('  DEAD -> revive', flush=True)
                revive(c)
                c.s.close(); time.sleep(1.5)
                c, frames = connect()
                if c.cur_scene != SCENE:
                    c.navigate_to(SCENE, set()); c.s.close(); time.sleep(1.2)
                    c, frames = connect()
            walked = walk(c, m['x'] + 10, m['y'] + 10)
            hp, ok, e = kill_one(c, m, int(m.get('maxHp') or 1))
            exp_total += e
            if ok:
                kills += 1
                print(f'  kill#{kills} {m["name"]} lv{m.get("grade")} exp={exp_total} t={int(time.time()-t0)}s', flush=True)
            elif walked:
                print(f'  miss {m["name"]} hp={hp}/{m.get("maxHp")}', flush=True)
            if kills and kills % 25 == 0:
                g = grade_now(c)
                if g and g != grade:
                    grade = g; print(f'  ** GRADE {grade} **', flush=True)
                    if grade >= 21:
                        c.s.close(); print(f'finish kills={kills} exp={exp_total} grade={grade}', flush=True); return
        c.s.close(); time.sleep(1.2); c, frames = connect()
    c.s.close()
    print(f'finish kills={kills} exp={exp_total} grade={grade}', flush=True)

main()
