# -*- coding: utf-8 -*-
"""采集排行榜（cmd274 菜单 + cmd255 榜单），目标是从榜单回包里拿高等级角色 id。

255 请求：i32 rankType | u8 lines | u8 page
255 回包：u8 rankType | u8 count | [u8 maxPage | u8 colCount | u8 hasTitle
          | colCount x string | count x (i32 roleId | colCount x string)]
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


def parse_rank(payload: bytes) -> dict:
    r = {"type": payload[0] if payload else None,
         "count": payload[1] if len(payload) > 1 else None}
    if len(payload) < 2 or payload[1] == 0:
        return r
    i = 2

    def u8():
        nonlocal i
        v = payload[i]
        i += 1
        return v

    def i32():
        nonlocal i
        v = struct.unpack_from(">i", payload, i)[0]
        i += 4
        return v

    def s():
        nonlocal i
        n = struct.unpack_from(">H", payload, i)[0]
        i += 2
        v = payload[i:i + n].decode("utf-8", "replace")
        i += n
        return v

    try:
        r["maxPage"] = u8()
        cols = u8()
        r["cols"] = cols
        r["titles"] = [s() for _ in range(cols)] if u8() == 1 else []
        rows = []
        for _ in range(payload[1]):
            rid = i32()
            rows.append({"roleId": rid, "cells": [s() for _ in range(cols)]})
        r["rows"] = rows
    except (IndexError, struct.error) as exc:
        r["parseError"] = str(exc)
        r["tail"] = payload[i:].hex()
    return r


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--out", default="ranking_probe.json")
    ap.add_argument("--types", default="0-15")
    args = ap.parse_args(argv)
    types: list[int] = []
    for part in args.types.split(","):
        if "-" in part:
            a, b = part.split("-", 1)
            types.extend(range(int(a), int(b) + 1))
        elif part.strip():
            types.append(int(part))

    if not auth_login(args.host, args.port, USER, PWD):
        print("auth no reply")
        return 1
    s = GameSession(args.host, args.port, verbose=False).connect()
    out = {"menu": None, "ranks": {}}
    try:
        if not login(s):
            print("game login failed")
            return 2
        print("entered game", flush=True)
        s.send(274)
        rec = s.wait_for(274, 5)
        if rec:
            out["menu"] = {"len": len(rec["payload"]),
                           "hex": rec["payload"].hex()}
            print("274 menu", len(rec["payload"]), rec["payload"][:60].hex())
        else:
            # 274 可能被 176 之类替代，收集一下再继续
            frames = s.pump(1.0)
            out["menu_frames"] = [
                {"cmd": f["cmd"], "len": len(f["payload"]),
                 "hex": f["payload"][:120].hex()} for f in frames]
            print("274 no direct reply", [(f["cmd"], len(f["payload"]))
                                          for f in frames])

        for typ in types:
            s.send(255, struct.pack(">i", typ) + bytes([9, 0]))
            rec = s.wait_for(255, 1.6)
            if rec:
                parsed = parse_rank(rec["payload"])
                out["ranks"][str(typ)] = {"raw": rec["payload"].hex(),
                                          "parsed": parsed}
                print("255 type=%d count=%s rows=%s" %
                      (typ, parsed.get("count"),
                       [(x["roleId"], x["cells"]) for x in
                        parsed.get("rows", [])][:5]), flush=True)
            else:
                out["ranks"][str(typ)] = {"error": "timeout"}
        save(args.out, out)
        print("saved", args.out)
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
