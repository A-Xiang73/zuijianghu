#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""_probe_alt_account.py —— 用无月卡账号直接走游戏服登录（cmd277），
验证月卡闸门是否只在认证服（cmd1），从而为其它门派采集开新角色。

阶段：
  auth   认证服 cmd1，记录 flag/文案（预期无卡 = 0）
  game   cmd277 游戏服登录（accountId + 明文密码）
  list   cmd20 角色列表
  create cmd16 建角（job 0-5）
  join   cmd6 进服 + cmd10 场景就绪，抓 cmd340 / cmd129

用法：
  python tools/_probe_alt_account.py --user zjha001 --account-id 1887456616 \
      --pass zjh123456 --stage game
  python tools/_probe_alt_account.py ... --stage create --job 1 --name 采集号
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
    CHANNEL, DEFAULT_HOST, DEFAULT_PORT, GameSession, auth_login, save, sstr,
)


def p277(account_id: int, password: str) -> bytes:
    return (struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
            + struct.pack(">i", account_id) + sstr(password))


def p6(account_id: int, password: str, role_id: int) -> bytes:
    return (bytes([1, 9, 0, 0x61]) + sstr(CHANNEL)
            + struct.pack(">i", account_id) + sstr(password)
            + struct.pack(">i", role_id))


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--user", required=True)
    ap.add_argument("--pass", dest="password", required=True)
    ap.add_argument("--account-id", type=int, required=True)
    ap.add_argument("--stage", default="game",
                    choices=["auth", "game", "list", "create", "join"])
    ap.add_argument("--job", type=int, default=1)
    ap.add_argument("--name", default="采集号")
    ap.add_argument("--gender", type=int, default=0)
    ap.add_argument("--hair", type=int, default=2045)
    ap.add_argument("--face", type=int, default=2038)
    ap.add_argument("--role-id", type=int, default=0)
    ap.add_argument("--probe", type=float, default=6.0)
    args = ap.parse_args(argv)

    out = {"user": args.user, "accountId": args.account_id, "stage": args.stage}

    auth = auth_login(args.host, args.port, args.user, args.password)
    out["auth_hex"] = auth.hex() if auth else None
    out["auth_flag"] = auth[1] if auth and len(auth) > 1 else None
    print("auth:", auth.hex() if auth else "no reply")
    if args.stage == "auth":
        save("alt_account_%s_auth.json" % args.user, out)
        return 0

    s = GameSession(args.host, args.port).connect()
    frames = []
    try:
        s.send(277, p277(args.account_id, args.password))
        rec = s.wait_for(277, 10)
        ok = bool(rec and rec["payload"][:1] == b"\x01")
        out["login_277"] = {"ok": ok, "hex": rec["payload"].hex() if rec else None}
        print("277:", "OK" if ok else "FAIL", rec["payload"].hex() if rec else "timeout")
        if not ok or args.stage == "game":
            save("alt_account_%s_game.json" % args.user, out)
            return 0 if ok else 2

        s.send(20, b"\x00")
        rec = s.wait_for(20, 8)
        out["role_list"] = {"hex": rec["payload"].hex() if rec else None}
        print("20:", rec["payload"].hex() if rec else "timeout")
        if args.stage == "list":
            save("alt_account_%s_list.json" % args.user, out)
            return 0

        role_id = args.role_id
        if args.stage == "create":
            payload = (sstr(args.name) + bytes([args.job, args.gender])
                       + struct.pack(">h", args.hair) + struct.pack(">h", args.face))
            print("16 ->", payload.hex())
            s.send(16, payload)
            rec = s.wait_for(17, 12)
            if rec is None:
                print("17 timeout; 期间推送:",
                      [(f["cmd"], len(f["payload"])) for f in s.pump(3)])
                out["create"] = {"timeout": True}
                save("alt_account_%s_create.json" % args.user, out)
                return 3
            out["create"] = {"result": rec["payload"][0],
                             "hex": rec["payload"].hex()}
            print("17 result=", rec["payload"][0], rec["payload"].hex())
            if rec["payload"][0] == 1:
                role_id = struct.unpack_from(">i", rec["payload"], 1)[0]
                out["roleId"] = role_id
                print("roleId =", role_id)
            save("alt_account_%s_create.json" % args.user, out)
            if not role_id:
                return 0

        if not role_id:
            print("缺 --role-id，停止")
            return 4

        s.send(6, p6(args.account_id, args.password, role_id))
        time.sleep(1.0)
        frames.extend(s.pump(args.probe))
        s.send(10)
        frames.extend(s.pump(8))
        cmds = sorted({f["cmd"] for f in frames if f["cmd"]})
        out["join"] = {"frames": len(frames), "cmds": cmds}
        print("进服帧", len(frames), cmds)
        roster = [f for f in frames if f["cmd"] == 340]
        out["cmd340"] = [f["payload"].hex() for f in roster]
        for f in roster:
            print("  340 len", len(f["payload"]), f["payload"][:24].hex())
        save("alt_account_%s_join.json" % args.user, out)
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
