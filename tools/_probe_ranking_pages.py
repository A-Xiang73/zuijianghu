# -*- coding: utf-8 -*-
"""排行榜翻页抓取：255 请求 page 递增，收集更多高等级 roleId。

255 请求：i32 rankType | u8 lines | u8 page
"""
from __future__ import annotations

import argparse
import os
import struct
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from zjh_game_client import (  # noqa: E402
    CHANNEL, DEFAULT_HOST, DEFAULT_PORT, GameSession, auth_login, save, sstr,
)
from _probe_ranking import parse_rank  # noqa: E402

USER, PWD, ACC, ROLE = "tongtong", "guo200173", 1131608296, 1131608296


def login(s: GameSession) -> bool:
    s.send(277, struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
           + struct.pack(">i", ACC) + sstr(PWD))
    rec = s.wait_for(277, 10)
    if not (rec and rec["payload"][:1] == b"\x01"):
        return False
    s.send(20)
    s.wait_for(20, 6)
    s.send(6, bytes([1, 9, 0, 0x61]) + sstr(CHANNEL)
           + struct.pack(">i", ACC) + sstr(PWD) + struct.pack(">i", ROLE))
    s.pump(4.0)
    s.send(10)
    time.sleep(1.5)
    s.pump(2.0)
    return True


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--out", default="ranking_pages.json")
    ap.add_argument("--type", type=int, default=1)
    ap.add_argument("--pages", default="0-19")
    args = ap.parse_args(argv)
    pages: list[int] = []
    for part in args.pages.split(","):
        if "-" in part:
            a, b = part.split("-", 1)
            pages.extend(range(int(a), int(b) + 1))
        elif part.strip():
            pages.append(int(part))

    if not auth_login(args.host, args.port, USER, PWD):
        print("auth no reply")
        return 1
    s = GameSession(args.host, args.port, verbose=False).connect()
    out = {"type": args.type, "pages": {}}
    try:
        if not login(s):
            print("game login failed")
            return 2
        print("entered game", flush=True)
        for pg in pages:
            s.send(255, struct.pack(">i", args.type) + bytes([9, pg]))
            rec = s.wait_for(255, 1.8)
            if not rec:
                out["pages"][str(pg)] = {"error": "timeout"}
                print("p%d timeout" % pg, flush=True)
                continue
            parsed = parse_rank(rec["payload"])
            out["pages"][str(pg)] = parsed
            rows = parsed.get("rows") or []
            print("p%-3d n=%d %s" % (pg, len(rows),
                                     [(r["roleId"], r["cells"][0] if r["cells"] else "",
                                       r["cells"][-1] if r["cells"] else "")
                                      for r in rows[:3]]), flush=True)
            time.sleep(0.15)
        save(args.out, out)
        print("saved", args.out)
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
