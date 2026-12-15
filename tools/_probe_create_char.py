#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""_probe_create_char.py —— 在原服账号下建一个角色，用于采集其它门派技能配置。

流程：auth -> cmd277 -> cmd20(角色列表) -> cmd16(建号) -> 等 cmd17。
建号成功后立刻返回 roleId，后续可进服扫该门派的 cmd129。
"""

from __future__ import annotations

import argparse
import json
import struct
import sys
import time

sys.path.insert(0, __import__("os").path.dirname(__import__("os").path.abspath(__file__)))

from zjh_game_client import (  # noqa: E402
    CHANNEL, DEFAULT_HOST, DEFAULT_PORT, GameSession, auth_login, save, sstr,
)


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--user", default="tongtong")
    ap.add_argument("--pass", dest="password", default="guo200173")
    ap.add_argument("--account-id", type=int, default=1131608296)
    ap.add_argument("--name", default="墨云归")
    ap.add_argument("--job", type=int, default=1, help="职业索引 0-5（1=1101 门派）")
    ap.add_argument("--gender", type=int, default=0)
    ap.add_argument("--hair", type=int, default=2045)
    ap.add_argument("--face", type=int, default=2038)
    ap.add_argument("--dry-run", action="store_true")
    args = ap.parse_args(argv)

    if not auth_login(args.host, args.port, args.user, args.password):
        print("auth no reply")
        return 1

    s = GameSession(args.host, args.port).connect()
    try:
        s.send(277, struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
               + struct.pack(">i", args.account_id) + sstr(args.password))
        rec = s.wait_for(277, 8)
        print("277:", rec["payload"].hex() if rec else "timeout")
        if not (rec and rec["payload"][:1] == b"\x01"):
            return 2

        s.send(20, b"\x00")
        rec = s.wait_for(20, 6)
        print("20:", rec["payload"][:8].hex() if rec else "timeout",
              "len", len(rec["payload"]) if rec else 0)

        if args.dry_run:
            print("dry-run, 不建号")
            return 0

        payload = (sstr(args.name) + bytes([args.job, args.gender])
                   + struct.pack(">h", args.hair) + struct.pack(">h", args.face))
        print("cmd16 ->", payload.hex())
        s.send(16, payload)
        rec = s.wait_for(17, 12)
        if rec is None:
            print("cmd17 timeout")
            for f in s.pump(3):
                print("  <-", f["cmd"], len(f["payload"]),
                      f["payload"][:24].hex())
            return 3
        res = rec["payload"][0]
        out = {"result": res, "hex": rec["payload"].hex()}
        print("cmd17 result=", res)
        if res == 1:
            r = rec["payload"][1:]
            role_id = struct.unpack_from(">i", r, 0)[0]
            out["roleId"] = role_id
            print("建号成功 roleId=", role_id)
        else:
            # 2=重名 4=数量上限 5=其它
            print("建号失败，末尾文本:", rec["payload"][1:].decode("utf-8", "replace"))
        save("role_create_result.json", out)
        # 列表复查
        time.sleep(0.5)
        s.send(20, b"\x00")
        rec = s.wait_for(20, 6)
        if rec:
            save("role_list_after_create.json", {"hex": rec["payload"].hex()})
            print("20 after create len", len(rec["payload"]))
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
