# -*- coding: utf-8 -*-
"""试验：进入游戏服的握手/登录时序。"""
import os, socket, struct, sys, time
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from zjh_game_client import GameSession, auth_login, CHANNEL, sstr

HOST = "pay.zjh.open91.cc.cd"
PORT = 29001
USER, PWD, ACC, ROLE = "tongtong", "guo200173", 1131608296, 1131608296

variant = sys.argv[1] if len(sys.argv) > 1 else "wait"
print("auth:", auth_login(HOST, PORT, USER, PWD).hex())

s = GameSession(HOST, PORT, verbose=True).connect()
try:
    if variant in ("hs", "both"):
        s.send(99, b"\x00")
        time.sleep(0.6)
    if variant in ("wait", "hs", "both"):
        print("drain initial:", [f["cmd"] for f in s.pump(1.5)])
    p = struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL) \
        + struct.pack(">i", ACC) + sstr(PWD)
    s.send(277, p)
    got = s.pump(6)
    print("after 277 cmds:", [(f["cmd"], len(f["payload"]), f["payload"][:16].hex()) for f in got])
    if variant in ("ready", "both"):
        s.send(20)
        time.sleep(0.5)
        s.send(6, bytes([1, 9, 0, 0x61]) + sstr(CHANNEL) + struct.pack(">i", ACC) + sstr(PWD) + struct.pack(">i", ROLE))
        got = s.pump(4)
        print("join cmds:", [f["cmd"] for f in got])
        s.send(10)
        got = s.pump(10)
        print("after ready cmds:", [(f["cmd"], len(f["payload"])) for f in got])
finally:
    s.close()
