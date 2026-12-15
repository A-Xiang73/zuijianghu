# -*- coding: utf-8 -*-
"""cmd43 上下文/类型维度扫描：看 ctx 0-9 与 type 0-4 各返回什么。

cmd43 = u8 ctx | u8 type | i32 goodsId
"""

from __future__ import annotations

import argparse
import os
import struct
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from zjh_game_client import (  # noqa: E402
    DEFAULT_HOST, DEFAULT_PORT, GameSession, auth_login, save,
)
from _collect_equip_table import split_texts, enter  # noqa: E402


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--ids", default="741000,741004")
    ap.add_argument("--ctxs", default="0-9")
    ap.add_argument("--types", default="0-4")
    ap.add_argument("--out", default="ctx_sweep.json")
    args = ap.parse_args(argv)

    def rng(spec):
        out = []
        for p in spec.split(","):
            if "-" in p:
                a, b = p.split("-", 1)
                out.extend(range(int(a), int(b) + 1))
            elif p.strip():
                out.append(int(p))
        return out

    ids, ctxs, types = rng(args.ids), rng(args.ctxs), rng(args.types)
    if not auth_login(args.host, args.port, "tongtong", "guo200173"):
        print("auth no reply")
        return 1
    s = GameSession(args.host, args.port, verbose=False).connect()
    t0 = time.time()
    res = {}
    try:
        enter(s)
        print("[%5.1fs] entered" % (time.time() - t0), flush=True)
        for gid in ids:
            for ctx in ctxs:
                for tp in types:
                    s.send(43, bytes([ctx, tp]) + struct.pack(">i", gid))
                    rec = s.wait_for(43, 0.8)
                    key = "c%d_t%d_%d" % (ctx, tp, gid)
                    if rec is None:
                        res[key] = {"error": "timeout"}
                        continue
                    texts, _ = split_texts(rec["payload"])
                    res[key] = {"len": len(rec["payload"]), "head": rec["payload"][:16].hex(),
                                "texts": texts[:3]}
                    if len(rec["payload"]) > 1:
                        print(key, len(rec["payload"]), " | ".join(texts[:2])[:80], flush=True)
        save(args.out, res)
        print("[%5.1fs] done" % (time.time() - t0))
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
