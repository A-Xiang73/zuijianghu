# -*- coding: utf-8 -*-
"""刷怪 v7：连接/扫描全异常自愈；每只后查死亡，死则复活重进；85px 步长。

用法: python tools/_farm_v6.py [seconds] [scene] [target_grade]
退出码: 3=达到目标等级, 0=时间到, 1=失败
"""
import math, os, struct, sys, time
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, 'tools'))
from _crawl_live_maps import encode_move, parse_cmd10
from _probe_fight import attack_payload, lead_payload
from _farm_spawns import parse_cmd140, connect

SECONDS = float(sys.argv[1]) if len(sys.argv) > 1 else 600
SCENE = int(sys.argv[2]) if len(sys.argv) > 2 else 1007
TARGET_GRADE = int(sys.argv[3]) if len(sys.argv) > 3 else 23

STATS = {'kills': 0, 'deaths': 0}


def grade_now(c):
    c.s.backlog.clear()
    c.s.send(54, struct.pack('>iiB', 1131608296, 1, 5))
    r = c.s.wait_for(54, 3)
    if r and len(r['payload']) >= 16:
        return int.from_bytes(r['payload'][12:14], 'big')
    return None


def read_dead(c):
    c.s.backlog.clear(); c.s.send(10)
    for f in c.s.pump(0.45):
        if f['cmd'] == 10:
            try:
                return bool(parse_cmd10(f['payload'])['isDead'])
            except Exception:
                return False
    return False


def walk(c, tx, ty, stop=24):
    for _ in range(60):
        sx, sy = c.cur_pos
        if math.hypot(tx - sx, ty - sy) <= stop:
            return True
        dx, dy = tx - sx, ty - sy
        L = max(1, max(abs(dx), abs(dy))); s = min(85, L)
        nx, ny = sx + int(dx * s / L), sy + int(dy * s / L)
        c.s.send(133, encode_move(nx, ny)); c.s.pump(0.28)
        c.cur_pos = (nx, ny)
    return False


def kill_one(c, m, hp):
    base = int(m.get('maxHp') or hp)
    silent = 0
    for k in range(50):
        sx, sy = c.cur_pos
        c.s.send(143, lead_payload()); c.s.pump(0.02)
        c.s.send(136, attack_payload(int(m['id']), m['x'], m['y'], sx, sy))
        frames = c.s.pump(0.24)
        silent = 0 if frames else silent + 1
        if silent >= 8:
            raise ConnectionError('attack got no reply')
        for f in frames:
            if f['cmd'] == 140:
                st = parse_cmd140(f['payload'])
                if st and int(st['id']) == int(m['id']) and 0 <= int(st['hp']) <= base:
                    hp = int(st['hp'])
        if hp <= 0:
            return True
    return False


def enter_scene(c):
    if c.is_dead:
        try:
            c.s.backlog.clear(); c.s.send(40, bytes([0, 0])); c.s.pump(2.0)
        except Exception:
            pass
        c.s.close(); time.sleep(1.2)
        c, _ = connect()
    if c.cur_scene == SCENE:
        return c
    c.navigate_to(SCENE, set())
    c.s.close(); time.sleep(1.0)
    c, _ = connect()
    return c


def session(deadline):
    c, frames = connect()
    c = enter_scene(c)
    g = grade_now(c)
    print(f'start scene={c.cur_scene} pos={c.cur_pos} grade={g}', flush=True)
    if g and g >= TARGET_GRADE:
        print(f'finish kills={STATS["kills"]} grade={g} deaths={STATS["deaths"]}', flush=True)
        sys.exit(3)
    while time.time() < deadline:
        rec = c.scan_current_scene(frames); frames = []
        mons = [m for m in (rec.get('monsters') or [])
                if not str(m.get('name', '')).startswith(('【精】', '[精]'))]
        mons.sort(key=lambda v: math.hypot(v['x'] - c.cur_pos[0], v['y'] - c.cur_pos[1]))
        print(f' scan mons={len(mons)} kills={STATS["kills"]} deaths={STATS["deaths"]} '
              f't={int(time.time()-(deadline-SECONDS))}s', flush=True)
        conn_t = time.time()
        for m in mons:
            if time.time() >= deadline:
                break
            if time.time() - conn_t > 300:
                c.s.close(); time.sleep(1.0); c, frames = connect(); c = enter_scene(c)
                conn_t = time.time(); break
            try:
                if not walk(c, m['x'] + 10, m['y'] + 10):
                    continue
                killed = kill_one(c, m, int(m.get('maxHp') or 1))
                dead = read_dead(c)
            except (ConnectionError, OSError, TimeoutError) as e:
                print(f'  conn lost: {e}', flush=True)
                try:
                    c.s.close()
                except Exception:
                    pass
                time.sleep(1.5)
                c, frames = connect(); c = enter_scene(c)
                conn_t = time.time(); break
            if killed:
                STATS['kills'] += 1
                if STATS['kills'] % 10 == 0:
                    print(f'  kills={STATS["kills"]} deaths={STATS["deaths"]} '
                          f't={int(time.time()-(deadline-SECONDS))}s', flush=True)
            if dead:
                STATS['deaths'] += 1
                print(f'  DEAD#{STATS["deaths"]} at kill#{STATS["kills"]}, reviving', flush=True)
                try:
                    c.s.backlog.clear(); c.s.send(40, bytes([0, 0])); c.s.pump(1.5)
                except Exception:
                    pass
                c.s.close(); time.sleep(1.2)
                c, frames = connect(); c = enter_scene(c)
                conn_t = time.time(); break
            if STATS['kills'] and STATS['kills'] % 20 == 0:
                try:
                    g = grade_now(c)
                except Exception:
                    g = None
                if g and g >= TARGET_GRADE:
                    c.s.close()
                    print(f'finish kills={STATS["kills"]} grade={g} deaths={STATS["deaths"]}', flush=True)
                    sys.exit(3)
        if time.time() < deadline:
            c.s.close(); time.sleep(1.0); c, frames = connect(); c = enter_scene(c)


def main():
    deadline = time.time() + SECONDS
    while time.time() < deadline:
        try:
            session(deadline)
        except SystemExit:
            raise
        except BaseException as e:
            print(f'RESTART after {e!r}', flush=True)
            time.sleep(2.0)
    print(f'finish kills={STATS["kills"]} deaths={STATS["deaths"]} (timeout)', flush=True)
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
