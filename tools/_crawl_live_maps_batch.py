#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""批量续采原服地图（单会话预算内）。

复用 _crawl_live_maps.LiveCrawler 的登录 / 传送 / 全图 AOI 扫描：
从当前角色所在地图出发，按 scenes.json 的最短传送路径，扫描所有尚未采集的场景。
每扫完一张就落盘 work/out/live_maps_audit.json，因此脚本可以反复运行续采；
单次会话受原服约 75 秒锁限制，默认 55 秒后主动断开，避免被踢。

用法：
    python tools/_crawl_live_maps_batch.py                # 默认预算 55s
    python tools/_crawl_live_maps_batch.py --budget 65 --max-scenes 6
    python tools/_crawl_live_maps_batch.py --retry-blocked # 重试历史 blocked 边（等级提升后用）
"""

from __future__ import annotations

import argparse
import json
import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler  # noqa: E402


def pick_nearest(crawler: LiveCrawler, targets: list[int], blocked: set[tuple[int, int]]):
    best = None
    best_len = 10 ** 9
    for sid in targets:
        path = crawler.find_path(crawler.cur_scene, sid, blocked)
        if path is not None and len(path) < best_len:
            best, best_len = sid, len(path)
    return best


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--budget", type=float, default=55.0, help="连接后采集预算（秒）")
    ap.add_argument("--max-scenes", type=int, default=0, help="本轮最多扫描张数，0=不限")
    ap.add_argument("--retry-blocked", action="store_true", help="忽略历史 blocked 记录重新尝试")
    ap.add_argument("--rescan", default="", help="逗号分隔的场景 ID，先删除本地记录再重扫")
    ap.add_argument("--redo", default="", help="逗号分隔的场景 ID，保留旧记录做合并式重扫")
    ap.add_argument("--user", default="tongtong")
    ap.add_argument("--password", default="guo200173")
    ap.add_argument("--profile", action="store_true", help="登录后查一次自身角色等级(cmd54)")
    args = ap.parse_args(argv)

    crawler = LiveCrawler(args.user, args.password, 1131608296, 1131608296)
    for sid in [s.strip() for s in args.rescan.split(",") if s.strip()]:
        crawler.data["scenes"].pop(str(sid), None)
    redo = {int(s.strip()) for s in args.redo.split(",") if s.strip()}
    crawler.connect()
    t0 = time.time()
    scanned_now: list[int] = []

    if args.profile:
        crawler.s.backlog.clear()
        crawler.s.send(54, struct.pack(">iiB", 1131608296, 1, 5))
        rec = crawler.s.wait_for(54, 4)
        if rec and len(rec["payload"]) >= 14 and rec["payload"][9] == 1:
            grade = int.from_bytes(rec["payload"][12:14], "big")
            print(f"[profile] role=1131608296 grade={grade}")
        else:
            print(f"[profile] no reply: {rec['payload'].hex()[:64] if rec else 'timeout'}")

    # 已采集场景
    done = {int(k) for k in crawler.data["scenes"]}
    done -= redo
    all_scenes = sorted(crawler.scn_meta)

    # 本会话 blocked：默认忽略旧记录（等级提升后旧拦截不成立）
    blocked: set[tuple[int, int]] = set()
    if not args.retry_blocked:
        blocked = {(int(e["from"]), int(e["area"])) for e in crawler.data.get("blocked_edges", [])}

    # 当前场景未采集则先扫
    if str(crawler.cur_scene) not in crawler.data["scenes"] or crawler.cur_scene in redo:
        crawler.scan_current_scene([])
        done.add(crawler.cur_scene)
        scanned_now.append(crawler.cur_scene)

    while time.time() - t0 < args.budget:
        if args.max_scenes and len(scanned_now) >= args.max_scenes:
            print(f"[stop] max-scenes={args.max_scenes} reached")
            break
        targets = [sid for sid in all_scenes if sid not in done]
        if not targets:
            print("[done] all scenes scanned")
            break
        target = pick_nearest(crawler, targets, blocked)
        if target is None:
            print(f"[stop] no reachable unscanned target; left={targets}")
            break
        left = args.budget - (time.time() - t0)
        if left < 8:
            print(f"[stop] budget nearly used ({left:.1f}s)")
            break
        try:
            ok, frames = crawler.navigate_to(target, blocked)
            if ok and (str(crawler.cur_scene) not in crawler.data["scenes"] or target in redo):
                crawler.scan_current_scene(frames)
            if ok:
                done.add(target)
        except Exception as exc:  # 掉线/会话锁：记录后退出，下次续采
            print(f"[err] {type(exc).__name__}: {exc}")
            break
        if ok:
            print(f"[ok] reached {target} ({time.time() - t0:.1f}s), scanned={len(crawler.data['scenes'])}")
        else:
            print(f"[miss] {target} unreachable in this session")

    # 汇总本轮新增
    for sid in sorted({int(k) for k in crawler.data["scenes"]} - done):
        scanned_now.append(sid)

    print(
        f"[finish] elapsed={time.time() - t0:.1f}s scanned_total={len(crawler.data['scenes'])}"
        f" new={sorted(set(scanned_now))} blocked_edges={len(crawler.data.get('blocked_edges', []))}"
    )
    if crawler.s:
        crawler.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
