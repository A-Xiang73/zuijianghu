#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""_probe_edge.py —— 边界与权限试探：技能等级上限、跨门派、GM 面板、经脉/成就入口。"""

from __future__ import annotations

import argparse
import json
import struct
import sys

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
    ap.add_argument("--role-id", type=int, default=1131608296)
    args = ap.parse_args(argv)

    if not auth_login(args.host, args.port, args.user, args.password):
        print("auth no reply")
        return 1

    out = {}
    s = GameSession(args.host, args.port).connect()
    try:
        s.send(277, struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
               + struct.pack(">i", args.account_id) + sstr(args.password))
        rec = s.wait_for(277, 10)
        if not (rec and rec["payload"][:1] == b"\x01"):
            print("277 failed")
            return 2
        s.send(20)
        rec = s.wait_for(20, 8)
        if rec:
            # 结构：result u8 | count u8 | count * MiniPlayer
            out["role_list"] = {"hex": rec["payload"].hex(),
                                "result": rec["payload"][0],
                                "count": rec["payload"][1]}
            print("角色列表 result=%d count=%d" % (rec["payload"][0], rec["payload"][1]))
        p6 = (bytes([1, 9, 0, 0x61]) + sstr(CHANNEL)
              + struct.pack(">i", args.account_id) + sstr(args.password)
              + struct.pack(">i", args.role_id))
        s.send(6, p6)
        s.pump(4)
        s.send(10)
        s.pump(6)
        print("进服完成")

        probes = [
            ("skill_1001_lv0", 129, struct.pack(">hh", 1001, 0), 4),
            ("skill_1001_lv9", 129, struct.pack(">hh", 1001, 9), 4),
            ("skill_1001_lv10", 129, struct.pack(">hh", 1001, 10), 4),
            ("skill_1001_lv20", 129, struct.pack(">hh", 1001, 20), 4),
            ("skill_1101_lv0", 129, struct.pack(">hh", 1101, 0), 4),
            ("skill_1101_lv1", 129, struct.pack(">hh", 1101, 1), 4),
            ("gm_panel", 253, b"", 5),
            ("test_login", 251, b"", 4),
            ("achieve7_1", 612, b"\x01", 5),
            ("nerve_tree_0", 365, struct.pack(">h", 0), 5),
            ("genius_0", 287, struct.pack(">h", 0), 5),
        ]
        for name, cmd, payload, tmo in probes:
            s.send(cmd, payload)
            r = s.wait_for(cmd, tmo)
            if r is None:
                print("== %-16s cmd %-4d timeout" % (name, cmd))
                out[name] = {"cmd": cmd, "error": "timeout"}
                continue
            print("== %-16s cmd %-4d len %4d %s" % (
                name, cmd, len(r["payload"]), r["payload"][:40].hex()))
            out[name] = {"cmd": cmd, "len": len(r["payload"]),
                         "hex": r["payload"].hex()}
        save("edge_probe.json", out)
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
