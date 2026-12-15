#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""_probe_skill_scan.py —— 扫描技能 id 空间，确认服务端对未学技能是否仍回配置。

用法：
    python tools/_probe_skill_scan.py --ids 1101-1509 --levels 1
    python tools/_probe_skill_scan.py --ids 1-100,1001-1600 --levels 1,9 --out skill_scan.json
"""

from __future__ import annotations

import argparse
import json
import os
import struct
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from zjh_game_client import (  # noqa: E402
    BASE, OUT, CHANNEL, DEFAULT_HOST, DEFAULT_PORT, GameSession,
    auth_login, parse_skill_detail, save, sstr,
)


def parse_ids(spec: str):
    ids = []
    for part in spec.split(","):
        part = part.strip()
        if not part:
            continue
        if "-" in part:
            a, b = part.split("-", 1)
            ids.extend(range(int(a), int(b) + 1))
        else:
            ids.append(int(part))
    return ids


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--user", default="tongtong")
    ap.add_argument("--pass", dest="password", default="guo200173")
    ap.add_argument("--account-id", type=int, default=1131608296)
    ap.add_argument("--role-id", type=int, default=1131608296)
    ap.add_argument("--ids", default="1001-1600")
    ap.add_argument("--levels", default="1")
    ap.add_argument("--probe", type=float, default=3.0)
    ap.add_argument("--timeout", type=float, default=1.5)
    ap.add_argument("--deadline", type=float, default=65.0)
    ap.add_argument("--out", default="skill_scan.json")
    ap.add_argument("--keep-hex", action="store_true")
    args = ap.parse_args(argv)

    ids = parse_ids(args.ids)
    levels = parse_ids(args.levels)
    t0 = time.time()
    end = t0 + args.deadline

    auth = auth_login(args.host, args.port, args.user, args.password)
    if not auth:
        print("auth no reply")
        return 1
    s = GameSession(args.host, args.port, verbose=False).connect()
    hits = []
    try:
        s.send(277, struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
               + struct.pack(">i", args.account_id) + sstr(args.password))
        rec = s.wait_for(277, 8)
        if not (rec and rec["payload"][:1] == b"\x01"):
            print("277 failed")
            return 2
        s.send(20)
        s.wait_for(20, 6)
        s.send(6, bytes([1, 9, 0, 0x61]) + sstr(CHANNEL)
               + struct.pack(">i", args.account_id) + sstr(args.password)
               + struct.pack(">i", args.role_id))
        time.sleep(0.8)
        s.pump(args.probe)
        s.send(10)
        s.pump(3)
        print("in game, scan %d ids x %d levels" % (len(ids), len(levels)))

        for sid in ids:
            for lv in levels:
                if end - time.time() < 6:
                    print("deadline reached at id %d" % sid)
                    break
                s.send(129, struct.pack(">h", sid) + struct.pack(">h", lv))
                rec = s.wait_for(129, args.timeout)
                if rec is None:
                    continue
                if len(rec["payload"]) <= 1:
                    continue          # 0x00 = 服务端无此技能/无权限
                d = {"skillId": sid, "reqLevel": lv, "len": len(rec["payload"])}
                try:
                    d.update(parse_skill_detail(rec["payload"]))
                except ValueError as e:
                    d["parse_error"] = str(e)
                if args.keep_hex:
                    d["hex"] = rec["payload"].hex()
                hits.append(d)
                print("  hit %d L%d len=%d %s" % (sid, lv, d["len"], d.get("name")))
            if end - time.time() < 6:
                break
    finally:
        s.close()

    save(args.out, {"scanned": ids, "levels": levels, "hitCount": len(hits), "hits": hits})
    print("done %.1fs, hits %d" % (time.time() - t0, len(hits)))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
