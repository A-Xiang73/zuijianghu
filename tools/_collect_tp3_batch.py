# -*- coding: utf-8 -*-
r"""按场景号批量采集：tp3 传过去 -> 重连 -> N 轮 AOI 扫描，逐图落 live_maps_audit.json。

用法:
    python tools/_collect_tp3_batch.py 1 1017 1018 1025 ...
退出时打印 DONE/SKIP 清单。
"""
from __future__ import annotations

import os
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _collect_unlocked import new_conn, rescan, tp3  # noqa: E402
from _crawl_live_maps import parse_cmd10, parse_cmd32  # noqa: E402


def revive_if_dead(c) -> None:
    """扫描期间被高级地图野怪打死时，Cmd40 复活，避免后续传送全部失效。"""
    if not c.is_dead:
        return
    print("  DEAD -> revive", flush=True)
    for mode in (2, 0, 1):
        c.s.backlog.clear()
        c.s.send(40, bytes([mode, 0]))
        for f in c.s.pump(2.5):
            if f["cmd"] == 10:
                try:
                    p = parse_cmd10(f["payload"])
                    c.cur_pos = (p["x"], p["y"])
                    c.is_dead = bool(p["isDead"])
                except Exception:
                    pass
            elif f["cmd"] == 32:
                try:
                    info = parse_cmd32(f["payload"])
                    c.cur_scene, c.cur_name = info["sceneId"], info["name"]
                except Exception:
                    pass
        print(f"  revive mode{mode} -> {c.cur_scene} {c.cur_name} dead={c.is_dead}", flush=True)
        if not c.is_dead:
            return
        time.sleep(0.5)


def collect(sid: int, rounds: int) -> bool:
    try:
        c = new_conn()
        # 死亡状态会让 Cmd8 mode3 直接回 0xfe，传送前必须先复活
        revive_if_dead(c)
        if c.cur_scene != sid:
            if not tp3(c, sid):
                c.s.close()
                return False
        c = rescan(c, rounds)
        revive_if_dead(c)
        name = c.cur_name
        c.s.close()
        print(f"DONE {sid} {name}", flush=True)
        return True
    except Exception as e:  # noqa: BLE001
        print(f"ERR {sid} {type(e).__name__}: {e}", flush=True)
        return False


def main() -> int:
    if len(sys.argv) < 3:
        print("usage: _collect_tp3_batch.py <rounds> <sid> [sid ...]")
        return 2
    rounds = int(sys.argv[1])
    ids = [int(x) for x in sys.argv[2:]]
    ok, bad = [], []
    for sid in ids:
        if collect(sid, rounds):
            ok.append(sid)
        else:
            # 失败重试一次：多半是连线没站稳
            time.sleep(1.5)
            if collect(sid, rounds):
                ok.append(sid)
            else:
                bad.append(sid)
        time.sleep(0.8)
    print(f"SUMMARY ok={len(ok)}/{len(ids)} bad={bad}", flush=True)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
