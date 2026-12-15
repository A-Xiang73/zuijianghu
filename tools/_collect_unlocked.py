# -*- coding: utf-8 -*-
"""按步骤推进并逐图重连采集：station:<idx>, gate:<area>, tp3:<scene>。

每一步传送成功后断开重连（登录回包 Cmd9 才是全量地图数据），再对当前图
做 rounds 轮 AOI 扫描，快照写入 work/out/live_maps_audit.json。

用法：
    python tools/_collect_unlocked.py "station:121,gate:2,gate:6" [rounds=3]
"""
from __future__ import annotations

import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd32  # noqa: E402

USER, PWD, ROLE = "tongtong", "guo200173", 1131608296


def new_conn() -> LiveCrawler:
    c = LiveCrawler(USER, PWD, ROLE, ROLE)
    init, ready = c.connect()
    # 登录回包里的 Cmd9/Cmd132 是首轮全量数据，首轮扫描必须带上
    c.init_frames = list(init) + list(ready)
    return c


def walk(c: LiveCrawler, tx: int, ty: int) -> None:
    sx, sy = c.cur_pos
    n = max(1, (abs(tx - sx) + abs(ty - sy)) // 140)
    for i in range(1, n + 1):
        c.s.send(133, encode_move(sx + (tx - sx) * i // n, sy + (ty - sy) * i // n))
        c.s.pump(0.08)
    c.cur_pos = (tx, ty)
    c.s.pump(0.6)


def station(c: LiveCrawler, idx: int) -> bool:
    if c.cur_scene != 1004:
        ok, _ = c.navigate_to(1004, set())
        print("  nav 1004", ok, flush=True)
    if c.cur_scene != 1004:
        return False
    walk(c, 240, 640)
    c.s.backlog.clear()
    c.s.send(8, bytes([2]) + struct.pack(">i", 704009) + bytes([idx & 0xFF]))
    fr = c.s.pump(5.0)
    got = [f for f in fr if f["cmd"] == 32]
    if got:
        info = parse_cmd32(got[0]["payload"])
        print(f"  station {idx} -> {info}", flush=True)
        c.cur_scene, c.cur_name = info["sceneId"], info["name"]
        time.sleep(0.6)
        return True
    err = [f["payload"][:40].decode("utf-8", "ignore") for f in fr if f["cmd"] == 8]
    print(f"  station {idx} FAIL {err}", flush=True)
    return False


def tp3(c: LiveCrawler, sid: int) -> bool:
    c.s.backlog.clear()
    c.s.send(8, bytes([3]) + struct.pack(">h", sid))
    fr = c.s.pump(3.5)
    got = [f for f in fr if f["cmd"] == 32]
    if got:
        info = parse_cmd32(got[0]["payload"])
        print(f"  tp3 {sid} -> {info}", flush=True)
        c.cur_scene, c.cur_name = info["sceneId"], info["name"]
        time.sleep(0.6)
        return True
    err = [f["payload"][:40].hex() for f in fr if f["cmd"] == 8]
    # fe=死亡/无轻功丹, ff=参数非法（同图/未开放）
    print(f"  tp3 {sid} FAIL {err}", flush=True)
    return False


def rescan(c: LiveCrawler, rounds: int) -> LiveCrawler:
    sid = c.cur_scene
    c.s.close()
    c2 = new_conn()
    for i in range(rounds):
        rec = c2.scan_current_scene(c2.init_frames if i == 0 else [])
        print(
            f"  [scan {c2.cur_scene}] round{i + 1} npc={rec['npcCount']} mon={rec['monsterTotal']} "
            f"kinds={[(g['name'], g['grade'], g['count']) for g in rec['monsterGroups']]}",
            flush=True,
        )
        if i + 1 < rounds:
            walk(c2, 300 + (i % 2) * 1200, 300 + (i % 2) * 900)
            time.sleep(3)
    return c2


def main() -> int:
    steps = [s.strip() for s in (sys.argv[1] if len(sys.argv) > 1 else "").split(",") if s.strip()]
    rounds = int(sys.argv[2]) if len(sys.argv) > 2 else 3
    c = new_conn()
    print("start", c.cur_scene, c.cur_name, c.cur_pos, flush=True)
    for step in steps:
        kind, _, val = step.partition(":")
        ok = False
        if kind == "station":
            ok = station(c, int(val))
        elif kind == "tp3":
            ok = tp3(c, int(val))
        elif kind == "gate":
            ok, msg, _ = c.transfer(int(val))
            print(f"  gate {val} ok={ok} msg={msg} -> {c.cur_scene} {c.cur_name}", flush=True)
        if not ok:
            print("  stop on failed step", step, flush=True)
            break
        c = rescan(c, rounds)
    print("end", c.cur_scene, c.cur_name, c.cur_pos, flush=True)
    c.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
