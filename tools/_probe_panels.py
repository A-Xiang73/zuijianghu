#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""_probe_panels.py —— 进服后逐个打开只读面板，把服务端下发的配置表抓下来。

覆盖：生活技能类型(588)、心法(405)、经脉菜单(367)/经脉树(365)、
七日成就(612)、宠物仓库(447)、天赋树(287)。
"""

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
            print("277 failed", rec["payload"].hex() if rec else "timeout")
            return 2
        s.send(20)
        s.wait_for(20, 8)
        p6 = (bytes([1, 9, 0, 0x61]) + sstr(CHANNEL)
              + struct.pack(">i", args.account_id) + sstr(args.password)
              + struct.pack(">i", args.role_id))
        s.send(6, p6)
        s.pump(4)
        s.send(10)
        s.pump(6)
        print("进服完成")

        probes = [
            ("life_skill_types", 588, b""),
            ("xinfa_list", 405, b""),
            ("meridian_menu", 367, b""),
            ("achieve7", 612, b"\x00"),
            ("pet_depot", 447, b""),
            ("genius_clan", 287, struct.pack(">h", 1101)),
            ("genius_gang", 287, struct.pack(">h", 2)),
        ]
        for i in range(1, 7):
            probes.append(("nerve_tree_%d" % i, 365, struct.pack(">h", i)))

        for name, cmd, payload in probes:
            s.send(cmd, payload)
            rec = s.wait_for(cmd, 5)
            if rec is None:
                print("== %-18s cmd %-4d timeout" % (name, cmd))
                out[name] = {"cmd": cmd, "error": "timeout"}
                continue
            print("== %-18s cmd %-4d len %4d %s" % (
                name, cmd, len(rec["payload"]), rec["payload"][:48].hex()))
            out[name] = {"cmd": cmd, "len": len(rec["payload"]),
                         "hex": rec["payload"].hex()}
            # 顺手收一下同批推送
            for f in s.pump(1.5):
                key = "%s_extra_%d" % (name, f["cmd"])
                if key not in out:
                    out[key] = {"cmd": f["cmd"], "len": len(f["payload"]),
                                "hex": f["payload"].hex()}
        save("panels.json", out)
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
