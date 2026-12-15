# -*- coding: utf-8 -*-
"""抓取 cmd39 角色属性完整回包，同时保留查询时下发的 cmd609 常量表。

cmd39 本身不带属性名，属性布局由服务端在查询瞬间下发的 cmd609
SPRITE_PROP_UPDATE_LIST 决定，因此必须同会话一起落盘。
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
    ap.add_argument("--out", default="role_props_probe.json")
    ap.add_argument("--timeout", type=float, default=6.0)
    args = ap.parse_args(argv)
    t0 = time.time()

    if not auth_login(args.host, args.port, USER, PWD):
        print("auth no reply")
        return 1
    s = GameSession(args.host, args.port, verbose=False).connect()
    frames: list[dict] = []
    try:
        if not login(s):
            print("game login failed")
            return 2
        print("[%5.1fs] entered game" % (time.time() - t0), flush=True)
        s.send(39)
        deadline = time.time() + args.timeout
        while time.time() < deadline:
            rec = s.recv_frame(timeout=min(1.0, max(0.05, deadline - time.time())))
            if not rec:
                continue
            cmd = rec.get("cmd")
            if cmd in (132, 133):
                # 场景广播噪声，不进结果但避免误判会话锁死
                continue
            frames.append({"cmd": cmd, "server": rec.get("server"),
                           "len": len(rec["payload"]),
                           "hex": rec["payload"].hex()})
            print("[%5.1fs] <- cmd %s %dB" %
                  (time.time() - t0, cmd, len(rec["payload"])), flush=True)
            if cmd == 39:
                break
        out = {"user": USER, "role": ROLE, "frames": frames,
               "captured_at": int(time.time())}
        save(args.out, out)
        print("saved", args.out, "frames:", [f["cmd"] for f in frames])
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
