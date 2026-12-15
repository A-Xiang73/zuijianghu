# -*- coding: utf-8 -*-
"""探针：进服后对若干技能 id 发 cmd129，记录全部回包 cmd，确认服务端是否下发技能详情。"""
import os, struct, sys, time
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from zjh_game_client import GameSession, auth_login, CHANNEL, sstr

HOST = "pay.zjh.open91.cc.cd"
PORT = 29001
USER, PWD, ACC, ROLE = "tongtong", "guo200173", 1131608296, 1131608296

print("auth:", auth_login(HOST, PORT, USER, PWD).hex())
s = GameSession(HOST, PORT, verbose=False).connect()
try:
    s.pump(1.0)
    p = struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL) + struct.pack(">i", ACC) + sstr(PWD)
    s.send(277, p)
    time.sleep(2.0)
    s.send(20)
    time.sleep(1.0)
    s.send(6, bytes([1, 9, 0, 0x61]) + sstr(CHANNEL) + struct.pack(">i", ACC) + sstr(PWD) + struct.pack(">i", ROLE))
    time.sleep(2.5)
    s.send(10)
    got = s.pump(6)
    print("ready frames:", sorted({f["cmd"] for f in got}), "total", len(got))

    for sid in (1001, 1002, 1101, 1):
        print("--- cmd129 skill=%d" % sid)
        s.send(129, struct.pack(">h", sid) + struct.pack(">h", 0))
        frames = s.pump(3.5)
        print("   frames:", [(f["cmd"], len(f["payload"]), f["payload"][:32].hex()) for f in frames])
finally:
    s.close()
