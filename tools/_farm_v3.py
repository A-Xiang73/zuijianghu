# -*- coding: utf-8 -*-
"""长时刷级（跨会话自动重连版）：每 ~300 秒主动重连，断线自动续。

用法：python tools/_farm_v3.py [seconds=1800] [scene=1003]
以 Cmd139 经验回包为准计数；无怪 3 次重扫后换点；连续打不到就跳过目标。
"""
import math
import os
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd132  # noqa: E402
from _probe_fight import attack_payload, lead_payload, decode_139  # noqa: E402

SECONDS = float(sys.argv[1]) if len(sys.argv) > 1 else 1800.0
SCENE = int(sys.argv[2]) if len(sys.argv) > 2 else 1003


def connect() -> tuple[LiveCrawler, list]:
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    init, ready = c.connect()
    return c, list(init) + list(ready)


def ensure_ready(c: LiveCrawler, frames: list) -> tuple[LiveCrawler, list]:
    """死亡则复活，跑错图则导航回目标图；每次状态变更后重连拿全量。"""
    if c.is_dead:
        try:
            c.s.send(40, bytes([0, 0]))
            c.s.pump(2.0)
        except Exception:
            pass
        try:
            c.s.close()
        except Exception:
            pass
        c, frames = connect()
        print("  revived ->", c.cur_scene, c.cur_name, flush=True)
    if c.cur_scene != SCENE:
        c.navigate_to(SCENE, set())
        try:
            c.s.close()
        except Exception:
            pass
        c, frames = connect()
        print("  back to scene", c.cur_scene, flush=True)
    return c, frames


def main() -> int:
    c, frames = connect()
    print("start", c.cur_scene, c.cur_name, c.cur_pos, "dead", c.is_dead, flush=True)
    c, frames = ensure_ready(c, frames)

    kills = 0
    expN = None
    t0 = time.time()
    last_conn = time.time()
    mons, hp, pos = [], {}, {}
    last_scan = 0.0
    empty = 0
    fails = 0
    while time.time() - t0 < SECONDS:
        if time.time() - last_conn > 300:
            try:
                c.s.close()
            except Exception:
                pass
            try:
                c, frames = connect()
            except Exception as exc2:
                print(f"  active reconnect failed: {exc2}", flush=True)
                time.sleep(6)
                last_conn = time.time() - 280
                continue
            last_conn = time.time()
            c, frames = ensure_ready(c, frames)
            mons, last_scan = [], 0.0
            print(f"  reconnect at kills={kills} exp={expN}", flush=True)
        try:
            if time.time() - last_scan > 40 or not mons:
                rec = c.scan_current_scene(frames if frames else [])
                frames = []
                mons = rec.get("monsters") or []
                hp = {m["id"]: int(m.get("maxHp") or 0) for m in mons}
                pos = {m["id"]: (m["x"], m["y"]) for m in mons}
                last_scan = time.time()
                if not mons:
                    empty += 1
                    print(f"  scan empty ({empty})", flush=True)
                    if empty >= 3:
                        sx, sy = c.cur_pos
                        tx, ty = 400 + (empty % 3) * 600, 400 + (empty % 2) * 700
                        n = max(1, (abs(tx - sx) + abs(ty - sy)) // 160)
                        for k in range(1, n + 1):
                            c.s.send(133, encode_move(sx + (tx - sx) * k // n, sy + (ty - sy) * k // n))
                            c.s.pump(0.08)
                        c.cur_pos = (tx, ty)
                        empty = 0
                        last_scan = 0.0
                    else:
                        time.sleep(1.0)
                    continue
                empty = 0
            target = None
            for m in sorted(mons, key=lambda v: math.hypot(v["x"] - c.cur_pos[0], v["y"] - c.cur_pos[1])):
                if hp.get(m["id"], 0) > 0:
                    target = m
                    break
            if target is None:
                mons, last_scan = [], 0.0
                continue
            mx, my = pos[target["id"]]
            sx, sy = c.cur_pos
            if math.hypot(mx - sx, my - sy) > 60:
                n = max(1, int((abs(mx + 12 - sx) + abs(my + 12 - sy)) // 140))
                for i in range(1, n + 1):
                    c.s.send(133, encode_move(sx + (mx + 12 - sx) * i // n, sy + (my + 12 - sy) * i // n))
                    c.s.pump(0.07)
                c.cur_pos = (mx + 12, my + 12)
                c.s.pump(0.3)
            before = hp.get(target["id"], 0)
            got139 = False
            dmg = False
            for _ in range(6):
                c.s.send(143, lead_payload())
                c.s.pump(0.04)
                c.s.send(136, attack_payload(target["id"], mx, my, *c.cur_pos))
                for f in c.s.pump(0.35):
                    if f["cmd"] == 132:
                        try:
                            sp = parse_cmd132(f["payload"])
                            if sp.get("id") == target["id"] and "hp" in sp:
                                hp[target["id"]] = sp["hp"]
                                dmg = True
                        except Exception:
                            pass
                    elif f["cmd"] == 139:
                        d = decode_139(f["payload"])
                        got139 = True
                        if d.get("exp") is not None:
                            expN = d["exp"]
                        if d.get("grade"):
                            print(f"  LEVELUP grade={d['grade']} next={d.get('next_exp')}", flush=True)
                if got139:
                    break
            if got139:
                kills += 1
                fails = 0
                hp[target["id"]] = 0
                if kills % 10 == 0:
                    print(f"  kills={kills} exp={expN} t={time.time() - t0:.0f}s", flush=True)
                # 每 40 杀脱战回血，降低长时间挂机被围殴致死的概率
                if kills % 40 == 0:
                    sx, sy = c.cur_pos
                    for k in range(1, max(1, (abs(250 - sx) + abs(250 - sy)) // 160) + 1):
                        n = max(1, (abs(250 - sx) + abs(250 - sy)) // 160)
                        c.s.send(133, encode_move(sx + (250 - sx) * k // n, sy + (250 - sy) * k // n))
                        c.s.pump(0.08)
                    c.cur_pos = (250, 250)
                    print("  rest 18s", flush=True)
                    for _ in range(18):
                        c.s.pump(1.0)
                    last_scan = 0.0
                    mons = []
            elif not dmg:
                hp[target["id"]] = 0
            else:
                hp[target["id"]] = max(0, hp.get(target["id"], before)) if before else 0
        except (ConnectionResetError, ConnectionAbortedError, OSError) as exc:
            fails += 1
            wait = min(25.0, 4.0 * fails)
            print(f"  net {type(exc).__name__}: {exc}; reconnect in {wait:.0f}s (fail {fails})", flush=True)
            try:
                c.s.close()
            except Exception:
                pass
            if fails >= 6:
                print("  too many consecutive failures, stop", flush=True)
                break
            time.sleep(wait)
            try:
                c, frames = connect()
            except Exception as exc2:
                print(f"  reconnect failed: {exc2}", flush=True)
                last_conn = time.time() - 280
                mons, last_scan = [], 0.0
                continue
            last_conn = time.time()
            c, frames = ensure_ready(c, frames)
            mons, last_scan = [], 0.0
    print(f"finish kills={kills} exp={expN} elapsed={time.time() - t0:.0f}s scene={c.cur_scene}", flush=True)
    try:
        c.s.close()
    except Exception:
        pass
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
