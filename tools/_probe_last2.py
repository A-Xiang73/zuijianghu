# -*- coding: utf-8 -*-
"""单连接补测器（可控预算版）：
   --only 249,441,43,39
每个探测带耗时，全程压在 75s 会话锁内。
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

USER, PWD, ACC, ROLE = "tongtong", "guo200173", 1131608296, 1131608296


def login(s):
    s.send(277, struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
           + struct.pack(">i", ACC) + sstr(PWD))
    rec = s.wait_for(277, 10)
    if not (rec and rec["payload"][:1] == b"\x01"):
        return False
    s.send(20)
    s.wait_for(20, 6)
    s.send(6, bytes([1, 9, 0, 0x61]) + sstr(CHANNEL)
           + struct.pack(">i", ACC) + sstr(PWD) + struct.pack(">i", ROLE))
    s.pump(5.0)
    s.send(10)
    s.pump(3.0)
    return True


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--only", default="249,441,43,39")
    ap.add_argument("--out", default="last_probe2.json")
    args = ap.parse_args(argv)
    only = set(x.strip() for x in args.only.split(",") if x.strip())
    t0 = time.time()

    def mark(label):
        print("[%5.1fs] %s" % (time.time() - t0, label), flush=True)

    if not auth_login(args.host, args.port, USER, PWD):
        print("auth no reply")
        return 1
    s = GameSession(args.host, args.port, verbose=False).connect()
    out = {}
    try:
        if not login(s):
            print("game login failed")
            return 2
        mark("entered game")

        if "249" in only:
            for label, p in (("249_empty", b""), ("249_0", b"\x00"),
                             ("249_role", struct.pack(">i", ROLE))):
                s.send(249, p)
                rec = s.wait_for(249, 3)
                out[label] = ({"len": len(rec["payload"]), "hex": rec["payload"].hex()}
                              if rec else {"error": "timeout"})
                mark(label + " " + ("%dB" % len(rec["payload"]) if rec else "timeout"))
                time.sleep(0.15)

        if "441" in only:
            for w in range(12):
                s.send(441, bytes([w]))
                rec = s.wait_for(441, 1.2)
                out["441_%d" % w] = ({"len": len(rec["payload"]),
                                      "hex": rec["payload"].hex()[:800]}
                                     if rec else {"error": "timeout"})
                mark("441_%d %s" % (w, len(rec["payload"]) if rec else "timeout"))

        if "43" in only:
            samples = []
            for gid in range(700000, 800001, 5000):
                s.send(43, bytes([4, 0]) + struct.pack(">i", gid))
                rec = s.wait_for(43, 0.9)
                samples.append({"id": gid,
                                "len": len(rec["payload"]) if rec else None,
                                "hex": rec["payload"][:60].hex() if rec else None})
            out["gear_sample"] = samples
            mark("43 samples done, hits=%d" % len([x for x in samples if x["len"]]))

        if "39" in only:
            s.send(39)
            rec = s.wait_for(39, 3)
            out["39"] = ({"len": len(rec["payload"]), "hex": rec["payload"].hex()}
                         if rec else {"error": "timeout"})
            mark("39 done")

        save(args.out, out)
        for k, v in out.items():
            if k == "gear_sample":
                print("gear_sample:", [(x["id"], x["len"]) for x in v])
            elif isinstance(v, dict):
                print(k, v.get("error") or ("%dB" % v["len"]))
        mark("saved " + args.out)
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
