#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""_probe_npc_skill.py —— 进服后先 cmd73 打开 NPC 对话，再 cmd401 拉门派技能学习表。

用法：
    python tools/_probe_npc_skill.py
    python tools/_probe_npc_skill.py --npcs 701001,701002
"""

from __future__ import annotations

import argparse
import json
import struct
import sys

sys.path.insert(0, __import__("os").path.dirname(__import__("os").path.abspath(__file__)))

from zjh_game_client import (  # noqa: E402
    CHANNEL, DEFAULT_HOST, DEFAULT_PORT, GameSession, R, auth_login, save, sstr,
)


def parse_skill_list(payload: bytes):
    r = R(payload)
    el = r.u8()
    n = r.u8()
    out = {"elementIndex": el, "count": n, "skills": []}
    for _ in range(n):
        it = {
            "id": r.i32(),
            "name": r.s(),
            "level": r.u8(),
            "flag": r.u8(),
            "needMoney": r.i32(),
            "needLevel": r.i32(),
            "maxLevel": r.i32(),
            "icon": r.i16(),
            "actionType": r.u8(),
        }
        if it["flag"] == 1:
            it["err"] = r.s()
        out["skills"].append(it)
    out["left"] = r.left()
    return out


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--user", default="tongtong")
    ap.add_argument("--pass", dest="password", default="guo200173")
    ap.add_argument("--account-id", type=int, default=1131608296)
    ap.add_argument("--role-id", type=int, default=1131608296)
    ap.add_argument("--npcs", default="701001,701002,701003,701004,701005,701006")
    args = ap.parse_args(argv)

    if not auth_login(args.host, args.port, args.user, args.password):
        print("auth no reply")
        return 1

    npcs = [int(x) for x in args.npcs.split(",") if x.strip()]
    result = {}
    s = GameSession(args.host, args.port).connect()
    try:
        s.send(277, struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
               + struct.pack(">i", args.account_id) + sstr(args.password))
        rec = s.wait_for(277, 10)
        print("277:", rec["payload"].hex() if rec else "timeout")
        if not (rec and rec["payload"][:1] == b"\x01"):
            return 2

        s.send(20)
        s.wait_for(20, 8)

        p6 = (bytes([1, 9, 0, 0x61]) + sstr(CHANNEL)
              + struct.pack(">i", args.account_id) + sstr(args.password)
              + struct.pack(">i", args.role_id))
        s.send(6, p6)
        for f in s.pump(4):
            print("  join <-", f["cmd"], len(f["payload"]))
        s.send(10)
        for f in s.pump(6):
            pass
        print("进服完成")

        for npc in npcs:
            print("== NPC", npc)
            s.send(73, struct.pack(">i", npc))
            talk = []
            for f in s.pump(3):
                talk.append({"cmd": f["cmd"], "len": len(f["payload"]),
                             "hex": f["payload"][:200].hex()})
            print("  73 ->", [(t["cmd"], t["len"]) for t in talk])
            s.send(401, struct.pack(">i", npc))
            rec = s.wait_for(401, 8)
            if rec is None:
                print("  401 timeout")
                result[str(npc)] = {"talk": talk, "error": "timeout"}
                continue
            try:
                parsed = parse_skill_list(rec["payload"])
            except ValueError as e:
                parsed = {"error": str(e), "hex": rec["payload"].hex()}
            parsed["talk"] = talk
            parsed["raw"] = rec["payload"].hex()
            result[str(npc)] = parsed
            print("  401 element=%s count=%s left=%s" % (
                parsed.get("elementIndex"), parsed.get("count"),
                parsed.get("left")))
            for it in parsed.get("skills", []):
                print("    ", it)
        save("npc_skill_list_ctx.json", result)
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
