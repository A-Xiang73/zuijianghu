# -*- coding: utf-8 -*-
"""_probe_quest_table.py —— 用 cmd126 直接探测任务表（不接取，只读正文）。

cmd 126 payload = i32 questId
回包 flag=0 → 有正文：i32 id | u8 star | str tag | u8 rewardCount | ...
回包 flag!=0 → 该任务不可读（未接/不存在/条件不足）

同时顺手试 cmd249（升级列表）、cmd441（功能树 window 0..9）。

用法：
    python tools/_probe_quest_table.py --ids 883000-883300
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
    CHANNEL, DEFAULT_HOST, DEFAULT_PORT, GameSession, R, auth_login, save, sstr,
)

USER, PWD, ACC, ROLE = "tongtong", "guo200173", 1131608296, 1131608296


def parse_ids(spec):
    out = []
    for part in spec.split(","):
        part = part.strip()
        if not part:
            continue
        if "-" in part:
            a, b = part.split("-", 1)
            out.extend(range(int(a), int(b) + 1))
        else:
            out.append(int(part))
    return out


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--ids", default="883000-883300")
    ap.add_argument("--deadline", type=float, default=55.0)
    ap.add_argument("--out", default="quest_table_probe.json")
    args = ap.parse_args(argv)

    ids = parse_ids(args.ids)
    end = time.time() + args.deadline

    if not auth_login(args.host, args.port, USER, PWD):
        print("auth no reply")
        return 1
    s = GameSession(args.host, args.port, verbose=False).connect()
    out = {"scanned": len(ids), "hits": [], "flags": {}, "extra": {}}
    try:
        s.send(277, struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
               + struct.pack(">i", ACC) + sstr(PWD))
        rec = s.wait_for(277, 10)
        if not (rec and rec["payload"][:1] == b"\x01"):
            print("277 failed")
            return 2
        s.send(20)
        s.wait_for(20, 6)
        s.send(6, bytes([1, 9, 0, 0x61]) + sstr(CHANNEL)
               + struct.pack(">i", ACC) + sstr(PWD) + struct.pack(">i", ROLE))
        s.pump(5.0)
        s.send(10)
        s.pump(4.0)

        for qid in ids:
            if time.time() > end:
                out["stopped_at"] = qid
                print("deadline at", qid)
                break
            s.send(126, struct.pack(">i", qid))
            rec = s.wait_for(126, 1.2)
            if rec is None:
                out["flags"]["timeout"] = out["flags"].get("timeout", 0) + 1
                continue
            p = rec["payload"]
            flag = p[0] if p else -1
            out["flags"][str(flag)] = out["flags"].get(str(flag), 0) + 1
            if flag == 0 and len(p) > 8:
                r = R(p)
                r.u8()
                d = {"questId": r.i32(), "star": r.u8(), "tag": r.s(),
                     "len": len(p), "hex": p.hex()}
                out["hits"].append(d)
                print("  HIT %d star=%d %s" % (qid, d["star"], d["tag"][:60].replace("\n", " ")))

        print("hits=%d flags=%s" % (len(out["hits"]), out["flags"]))

        # cmd249 升级列表
        s.send(249)
        rec = s.wait_for(249, 5)
        out["extra"]["249"] = ({"len": len(rec["payload"]), "hex": rec["payload"].hex()}
                               if rec else {"error": "timeout"})
        # cmd441 功能树 window 0..9
        for w in range(10):
            s.send(441, bytes([w]))
            rec = s.wait_for(441, 2)
            out["extra"]["441_%d" % w] = ({"len": len(rec["payload"]),
                                           "hex": rec["payload"].hex()[:800]}
                                          if rec else {"error": "timeout"})
        save(args.out, out)
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
