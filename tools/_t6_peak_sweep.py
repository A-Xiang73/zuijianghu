# -*- coding: utf-8 -*-
"""T6 高峰时段角色资料补采：断线重连 + 增量落盘。

背景：cmd54 只对在线角色回 status=1；原服单账号会话锁约 75s，
连接被踢时报 WinError 10053。本脚本把候选池分批处理，
掉线后等 90s 重登，接着从当前 id 继续，命中即增量写入 role_probe_sweep_<n>.json。

用法：
    python tools/_t6_peak_sweep.py --limit 120 --start-out 14
"""
from __future__ import annotations

import argparse
import glob
import json
import os
import re
import struct
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

from zjh_game_client import (  # noqa: E402
    DEFAULT_HOST, DEFAULT_PORT, GameSession, auth_login, save,
)
from _probe_role_info import ROLE, USER, PWD, login as game_login, parse_profile  # noqa: E402
import _t6_online_sweep as t6  # noqa: E402

OUT = t6.OUT
RELOGIN_WAIT = 90


def hit_ids() -> set[str]:
    ids = set()
    for path in glob.glob(os.path.join(OUT, "role_probe_sweep*.json")):
        try:
            for it in json.load(open(path, encoding="utf-8")).get("results", []):
                if (it.get("parsed") or {}).get("status") == 1:
                    ids.add(str(it["roleId"]))
        except (OSError, ValueError):
            pass
    return ids


def scanned_ids(min_idx: int = 0) -> set[str]:
    """已扫过的 id（无论在线与否），用于断点续扫，避免重跑前几批。

    min_idx：只统计 role_probe_sweep_<n>.json 里 n >= min_idx 的批次，
    这样跨天重扫时可以把前一晚的离线 id 重新纳入。
    """
    ids = set()
    for path in glob.glob(os.path.join(OUT, "role_probe_sweep*.json")):
        m = re.search(r"role_probe_sweep_(\d+)\.json$", path)
        if m and int(m.group(1)) < min_idx:
            continue
        try:
            for it in json.load(open(path, encoding="utf-8")).get("results", []):
                ids.add(str(it["roleId"]))
        except (OSError, ValueError):
            pass
    return ids


def make_session(host, port, tries=4) -> GameSession:
    err = None
    for i in range(tries):
        try:
            if not auth_login(host, port, USER, PWD):
                raise RuntimeError("auth no reply")
            s = GameSession(host, port, verbose=False).connect()
            if not game_login(s):
                s.close()
                raise RuntimeError("game login failed")
            return s
        except (OSError, RuntimeError) as exc:
            err = exc
            print("  login#%d failed: %r, wait %ds" % (i + 1, exc, RELOGIN_WAIT), flush=True)
            time.sleep(RELOGIN_WAIT)
    raise err


def flush(name: str, results: list) -> None:
    save(name, {"self": ROLE, "results": results, "captured_at": int(time.time())})


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--limit", type=int, default=120)
    ap.add_argument("--batches", type=int, default=6)
    ap.add_argument("--gap", type=float, default=0.12)
    ap.add_argument("--wait", type=float, default=2.5)
    ap.add_argument("--start-out", type=int, default=14)
    ap.add_argument("--resume-min", type=int, default=0,
                    help="从第 n 号 sweep 文件起算已扫（跨夜重扫用）")
    args = ap.parse_args(argv)

    done = t6.captured() | hit_ids()
    scanned = scanned_ids(args.resume_min)
    pool = [x for x in t6.candidates(t6.captured())
            if x not in done and x not in scanned]
    print("pool", len(pool), "done", len(done), "scanned", len(scanned), flush=True)
    if not pool:
        print("nothing to scan")
        return 0

    s = make_session(args.host, args.port)
    print("session up", flush=True)
    req = 20000
    try:
        for b in range(args.batches):
            batch = pool[b * args.limit:(b + 1) * args.limit]
            if not batch:
                break
            name = "role_probe_sweep_%d.json" % (args.start_out + b)
            results: list = []
            t0 = time.time()
            print("[batch %d] %s  n=%d" % (b + 1, name, len(batch)), flush=True)
            for n, rid in enumerate(batch, 1):
                rec = None
                for attempt in range(3):
                    try:
                        req += 1
                        s.send(54, struct.pack(">iiB", int(rid), req, 5))
                        rec = s.wait_for(54, args.wait)
                        break
                    except (OSError, RuntimeError) as exc:
                        print("  conn lost at %d/%d (%r), relogin" % (n, len(batch), exc),
                              flush=True)
                        flush(name, results)
                        try:
                            s.close()
                        except OSError:
                            pass
                        time.sleep(RELOGIN_WAIT)
                        s = make_session(args.host, args.port)
                item = {"roleId": int(rid), "requestId": req}
                if rec is None:
                    item["error"] = "timeout"
                else:
                    item["len"] = len(rec["payload"])
                    item["hex"] = rec["payload"].hex()
                    try:
                        item["parsed"] = parse_profile(rec["payload"])
                    except (ValueError, struct.error) as exc:
                        item["parseError"] = str(exc)
                results.append(item)
                p = item.get("parsed") or {}
                if p.get("status") == 1:
                    print("  HIT %s grade=%s job=%s" % (rid, p.get("grade"), p.get("job")),
                          flush=True)
                if n % 25 == 0:
                    print("  %d/%d  %.0fs" % (n, len(batch), time.time() - t0), flush=True)
                    flush(name, results)
                time.sleep(args.gap)
            flush(name, results)
            hits = sum(1 for it in results if (it.get("parsed") or {}).get("status") == 1)
            print("[batch %d] done hits=%d elapsed=%.0fs" % (b + 1, hits, time.time() - t0),
                  flush=True)
            if b + 1 < args.batches:
                time.sleep(RELOGIN_WAIT)
    finally:
        try:
            s.close()
        except OSError:
            pass
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
