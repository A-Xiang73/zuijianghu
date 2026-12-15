#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""_probe_port2888.py —— 探 DNS_4_WAP(pay.zjh.open91.cc.cd:2888) 是否走同一套帧/命令。

只读：认证 + 277 + 20 + 18，不发任何写命令。
"""

from __future__ import annotations

import argparse
import struct
import sys

sys.path.insert(0, __import__("os").path.dirname(__import__("os").path.abspath(__file__)))

from zjh_game_client import (  # noqa: E402
    CHANNEL, DEFAULT_HOST, GameSession, auth_login, sstr,
)


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=2888)
    ap.add_argument("--user", default="tongtong")
    ap.add_argument("--pass", dest="password", default="guo200173")
    ap.add_argument("--account-id", type=int, default=1131608296)
    args = ap.parse_args(argv)

    print("== auth on %s:%d" % (args.host, args.port))
    auth = auth_login(args.host, args.port, args.user, args.password)
    print("auth:", auth.hex() if auth else "no reply")

    s = GameSession(args.host, args.port).connect()
    try:
        s.send(277, struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
               + struct.pack(">i", args.account_id) + sstr(args.password))
        rec = s.wait_for(277, 8)
        print("277:", rec["payload"].hex() if rec else "timeout")
        if rec is None:
            return 1
        s.send(20)
        r20 = s.wait_for(20, 6)
        print("20:", r20["payload"][:24].hex() if r20 else "timeout")
        s.send(18)
        r18 = s.wait_for(18, 10)
        print("18:", ("len %d %s" % (len(r18["payload"]), r18["payload"][:32].hex()))
              if r18 else "timeout")
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
