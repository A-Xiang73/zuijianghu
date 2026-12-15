# -*- coding: utf-8 -*-
"""登录全量扫描驱动的刷怪脚本（复用 scan_current_scene 的 Cmd132 解析）。

为什么这么写：Cmd133 大步瞬移会被服务端丢弃，scan_current_scene 的网格二次扫描
在开阔图上恒为 0；但登录后的首轮扫描（Cmd9 + 登录期 Cmd132 推送）是可靠的。
所以本脚本每轮「重连 → 首轮全量扫描 → 贴身打怪」，一轮打光可见怪再重连。

用法：python tools/_farm_spawns.py [seconds=1800] [scene=1012]
"""
import math
import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import (LiveCrawler, encode_move, parse_cmd132,  # noqa: E402
                              parse_cmd10)
from _probe_fight import attack_payload, lead_payload, decode_139  # noqa: E402

SECONDS = float(sys.argv[1]) if len(sys.argv) > 1 else 1800.0
SCENE = int(sys.argv[2]) if len(sys.argv) > 2 else 1012


def parse_cmd140(payload: bytes) -> dict:
    """Cmd140 精灵状态：i32 id, u8 type, u16 0, i32 hp, [i32|i16] mp。

    实测两种长度：
      15B: 3bc9b29a 02 0000 1020 00000064 → hp 在 offset 7，mp 为 i32
      13B: 3bc9ae89 02 0000 00000000 0064 → hp 在 offset 7，mp 为 i16
    13B 是野外怪物高频推送的常规形态（此前只判 >=15 导致全部丢弃），
    攻击后的血量变化只在这个包里，Cmd132 只在出现/重生时带 hp。

    注意：hp 是 u16（offset 7），不是 i32。按 i32 读会把
    [hp_hi hp_lo 00 00] 合成 0x13B50000 这种 3 亿多的假值，
    导致血量变化全部被范围校验丢弃、只剩死亡帧 hp=0 可见。
    """
    if len(payload) < 11:
        return {}
    sid = struct.unpack_from(">i", payload, 0)[0]
    typ = payload[4]
    hp = struct.unpack_from(">H", payload, 7)[0]
    if len(payload) >= 15:
        mp = struct.unpack_from(">i", payload, 11)[0]
    elif len(payload) >= 13:
        mp = struct.unpack_from(">h", payload, 11)[0]
    else:
        mp = 0
    return {"id": sid, "type": typ, "hp": hp, "mp": mp}


def connect() -> tuple[LiveCrawler, list[dict]]:
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    init, ready = c.connect()
    return c, list(init) + list(ready)


def ensure_scene(c: LiveCrawler, frames: list[dict]) -> tuple[LiveCrawler, list[dict]]:
    if c.is_dead:
        c.s.send(40, bytes([0, 0]))
        c.s.pump(2.0)
        c.s.close()
        time.sleep(1.5)
        c, frames = connect()
    if c.cur_scene != SCENE:
        c.navigate_to(SCENE, set())
        c.s.close()
        time.sleep(1.2)
        c, frames = connect()
    return c, frames


def step_move(c: LiveCrawler, tx: int, ty: int) -> bool:
    """单步走 + Cmd10 回读真实坐标，服务端丢弃瞬移时能感知并按实际位置重算。

    关键：原服对 Cmd133 有速度限制，一次跳几百像素会被丢弃且客户端坐标与服务端
    不同步，之后所有 Cmd136 都因距离校验失败而打空。所以每步 120px 后回读坐标。
    """
    for _ in range(24):
        sx, sy = c.cur_pos
        if abs(tx - sx) + abs(ty - sy) <= 55:
            return True
        dx, dy = tx - sx, ty - sy
        L = max(1, max(abs(dx), abs(dy)))
        # 实测单步 >90px 会被服务端整包丢弃（回读坐标纹丝不动）；
        # 70px 稳定生效，配合每步 Cmd10 回读可保证与服务端同步。
        s = min(70, L)
        nx = sx + int(dx * s / L)
        ny = sy + int(dy * s / L)
        c.s.send(133, encode_move(nx, ny))
        c.s.pump(0.32)
        c.s.backlog.clear()
        c.s.send(10)
        for f in c.s.pump(0.6):
            if f["cmd"] == 10:
                try:
                    p = parse_cmd10(f["payload"])
                    c.cur_pos = (p["x"], p["y"])
                except Exception:
                    pass
    return False


def main() -> int:
    c, frames = connect()
    c, frames = ensure_scene(c, frames)
    print(f"start scene={c.cur_scene} pos={c.cur_pos} dead={c.is_dead}", flush=True)
    t0 = time.time()
    kills = 0
    exp_total = 0
    grade = None
    round_no = 0
    while time.time() - t0 < SECONDS:
        round_no += 1
        rec = c.scan_current_scene(frames)
        frames = []
        mons = list(rec.get("monsters") or [])
        print(f"  round{round_no} mons={len(mons)} kills={kills} exp={exp_total}", flush=True)
        if not mons:
            c.s.close()
            time.sleep(2.0)
            c, frames = connect()
            c, frames = ensure_scene(c, frames)
            continue
        for m in mons:
            if time.time() - t0 >= SECONDS:
                break
            sx, sy = c.cur_pos
            if math.hypot(m["x"] - sx, m["y"] - sy) > 55:
                step_move(c, m["x"] + 8, m["y"] + 8)
            hp = int(m.get("maxHp") or 1)
            hit = False
            for _ in range(40):
                sx2, sy2 = c.cur_pos
                if math.hypot(m["x"] - sx2, m["y"] - sy2) > 60:
                    step_move(c, m["x"] + 8, m["y"] + 8)
                c.s.send(143, lead_payload())
                c.s.pump(0.03)
                c.s.send(136, attack_payload(int(m["id"]), m["x"], m["y"], *c.cur_pos))
                for f in c.s.pump(0.45):
                    if f["cmd"] == 132:
                        try:
                            sp = parse_cmd132(f["payload"])
                            if int(sp.get("id", 0)) == int(m["id"]) and "hp" in sp:
                                hp = int(sp["hp"])
                                hit = True
                        except Exception:
                            pass
                    elif f["cmd"] == 140:
                        try:
                            st = parse_cmd140(f["payload"])
                            if st and int(st["id"]) == int(m["id"]):
                                hp = int(st["hp"])
                                hit = True
                        except Exception:
                            pass
                    elif f["cmd"] == 139:
                        try:
                            d = decode_139(f["payload"])
                            g = int(d.get("exp_gain") or 0)
                            if g:
                                exp_total += g
                            if d.get("grade"):
                                if grade is None or int(d["grade"]) != grade:
                                    grade = int(d["grade"])
                                print(f"    exp_gain={g} grade={d['grade']} exp={d.get('exp')}/{d.get('next_exp')}", flush=True)
                        except Exception:
                            pass
                if hp <= 0:
                    kills += 1
                    print(f"  kill {m['name']} lv{m.get('grade')} kills={kills}", flush=True)
                    break
                time.sleep(0.08)
            else:
                print(f"  giveup {m['name']} hp={hp} self={c.cur_pos} tgt=({m['x']},{m['y']})", flush=True)
            if hp > 0 and not hit:
                pass
        c.s.close()
        time.sleep(1.5)
        c, frames = connect()
        c, frames = ensure_scene(c, frames)
    c.s.close()
    print(f"finish kills={kills} exp={exp_total} grade={grade} elapsed={int(time.time()-t0)}s", flush=True)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
