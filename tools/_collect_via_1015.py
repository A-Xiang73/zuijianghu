# -*- coding: utf-8 -*-
"""从 1015 南京外城驿站（715008）进入高等级图并采集 NPC/野怪。

用法: python tools/_collect_via_1015.py <idx> [rounds]
流程: 回 1015 -> 走到驿站 -> Cmd77 开菜单 -> Cmd8 mode2 传送 -> 重连 -> N 轮全图 AOI。
"""
import os, struct, sys, time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, 'tools'))
from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd32

NPC, POS = 715008, (540, 520)


def conn():
    c = LiveCrawler('tongtong', 'guo200173', 1131608296, 1131608296)
    init, ready = c.connect()
    c.init_frames = list(init) + list(ready)
    return c


def to_1015(c):
    if c.cur_scene == 1015:
        return True
    # 先试 Cmd8 mode3 世界传送（低等级图通常放行）
    c.s.backlog.clear()
    c.s.send(8, bytes([3]) + struct.pack('>h', 1015))
    fr = c.s.pump(3.5)
    got = [f for f in fr if f['cmd'] == 32]
    if got:
        info = parse_cmd32(got[0]['payload'])
        c.cur_scene, c.cur_name = info['sceneId'], info['name']
        return True
    # 回城复活点通常就是 1015
    c.s.backlog.clear(); c.s.send(40, bytes([0, 0])); fr = c.s.pump(2.5)
    for f in fr:
        if f['cmd'] == 32:
            info = parse_cmd32(f['payload'])
            c.cur_scene, c.cur_name = info['sceneId'], info['name']
    return c.cur_scene == 1015


def walk(c, tx, ty):
    sx, sy = c.cur_pos
    n = max(1, (abs(tx - sx) + abs(ty - sy)) // 120)
    for k in range(1, n + 1):
        c.s.send(133, encode_move(sx + (tx - sx) * k // n, sy + (ty - sy) * k // n))
        c.s.pump(0.08)
    c.cur_pos = (tx, ty)
    c.s.pump(0.6)


def main():
    idx = int(sys.argv[1])
    rounds = int(sys.argv[2]) if len(sys.argv) > 2 else 4
    c = conn()
    if not to_1015(c):
        print('cannot reach 1015, at', c.cur_scene, flush=True)
        return 1
    walk(c, *POS)
    c.s.backlog.clear()
    c.s.send(77, struct.pack('>i', NPC)); c.s.pump(2.0)
    c.s.backlog.clear()
    c.s.send(8, bytes([2]) + struct.pack('>i', NPC) + bytes([idx & 0xFF]))
    fr = c.s.pump(5.0)
    got = [f for f in fr if f['cmd'] == 32]
    if not got:
        err = [f['payload'][:60].decode('utf-8', 'ignore') for f in fr if f['cmd'] == 8]
        print('station', idx, 'FAIL', [f['cmd'] for f in fr], err, flush=True)
        return 1
    info = parse_cmd32(got[0]['payload'])
    print('station', idx, '->', info, flush=True)
    c.s.close(); time.sleep(1.2)
    c = conn()
    for i in range(rounds):
        rec = c.scan_current_scene(c.init_frames if i == 0 else [])
        print(f"round{i+1} {c.cur_scene} {c.cur_name} npc={rec['npcCount']} mon={rec['monsterTotal']} "
              f"kinds={[(g['name'], g['grade'], g['count']) for g in rec['monsterGroups']]}", flush=True)
        if i + 1 < rounds:
            x, y = c.cur_pos
            nx, ny = 300 + (i % 2) * 1200, 300 + (i % 3) * 700
            n = max(1, (abs(nx - x) + abs(ny - y)) // 160)
            for k in range(1, n + 1):
                c.s.send(133, encode_move(x + (nx - x) * k // n, y + (ny - y) * k // n))
                c.s.pump(0.08)
            c.cur_pos = (nx, ny)
            time.sleep(3)
    c.s.close()
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
