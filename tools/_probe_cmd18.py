#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""_probe_cmd18.py —— 试探 cmd18（建号模板）的触发条件，只读。"""

from __future__ import annotations

import os
import struct
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from zjh_game_client import (  # noqa: E402
    CHANNEL, DEFAULT_HOST, DEFAULT_PORT, GameSession, auth_login, sstr,
)


def login(s, account_id, password):
    s.send(277, struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
           + struct.pack(">i", account_id) + sstr(password))
    rec = s.wait_for(277, 8)
    return bool(rec and rec["payload"][:1] == b"\x01")


def main():
    host, port = DEFAULT_HOST, DEFAULT_PORT
    acct, pwd = 1131608296, "guo200173"
    print("auth", bool(auth_login(host, port, "tongtong", pwd)))

    # A. 277 之后立刻 cmd18（不发 cmd20）
    s = GameSession(host, port).connect()
    try:
        print("== A: 277 -> cmd18(empty)")
        if not login(s, acct, pwd):
            print("277 failed")
            return
        s.send(18)
        for f in s.pump(6):
            print("   A<-%d %d" % (f["cmd"], len(f["payload"])))
    finally:
        s.close()
    time.sleep(5)

    # B. 277 -> cmd20 -> cmd18(payload 00)
    s = GameSession(host, port).connect()
    try:
        print("== B: 277 -> 20 -> cmd18(00)")
        if not login(s, acct, pwd):
            print("277 failed")
            return
        s.send(20)
        for f in s.pump(3):
            print("   B<-%d %d" % (f["cmd"], len(f["payload"])))
        s.send(18, b"\x00")
        for f in s.pump(6):
            print("   B2<-%d %d" % (f["cmd"], len(f["payload"])))
    finally:
        s.close()


if __name__ == "__main__":
    main()
