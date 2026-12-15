# -*- coding: utf-8 -*-
"""_probe_last.py —— 单连接补测：cmd249 / cmd441 窗口树 / cmd43 装备 id 段抽样。

上一轮 249/441 超时是因为会话被 cmd126 扫描耗尽（≈64s + 进服 9s 接近 75s 锁），
这里单独测。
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


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--out", default="last_probe.json")
    args = ap.parse_args(argv)

    if not auth_login(args.host, args.port, USER, PWD):
        print("auth no reply")
        return 1
    s = GameSession(args.host, args.port, verbose=False).connect()
    out = {}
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

        # cmd249 升级列表：先空载荷，再 u8 0
        for label, p in (("249_empty", b""), ("249_0", b"\x00")):
            s.send(249, p)
            rec = s.wait_for(249, 4)
            out[label] = ({"len": len(rec["payload"]), "hex": rec["payload"].hex()}
                          if rec else {"error": "timeout"})
            time.sleep(0.2)

        # cmd441 功能树 window 0..11
        for w in range(12):
            s.send(441, bytes([w]))
            rec = s.wait_for(441, 2)
            out["441_%d" % w] = ({"len": len(rec["payload"]),
                                  "hex": rec["payload"].hex()[:600]}
                                 if rec else {"error": "timeout"})

        # cmd43 装备 id 段抽样（type 0）
        samples = []
        for gid in range(700000, 800001, 5000):
            s.send(43, bytes([4, 0]) + struct.pack(">i", gid))
            rec = s.wait_for(43, 1.2)
            samples.append({"id": gid, "len": len(rec["payload"]) if rec else None,
                            "hex": rec["payload"][:40].hex() if rec else None})
        out["gear_sample"] = samples
        hits = [x for x in samples if x["len"] and x["len"] > 4]
        print("gear samples with data:", len(hits), hits[:5])

        # cmd39 角色属性
        s.send(39)
        rec = s.wait_for(39, 4)
        out["39"] = ({"len": len(rec["payload"]), "hex": rec["payload"].hex()}
                     if rec else {"error": "timeout"})

        save(args.out, out)
        print(json.dumps({k: (v if k.startswith("gear") else
                              (v.get("len") if isinstance(v, dict) else v))
                          for k, v in out.items()}, ensure_ascii=False)[:1500])
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
