# -*- coding: utf-8 -*-
"""cmd43 物品/装备 id 段扫描器。

cmd43 = u8 ctx | u8 type | i32 goodsId [| i32 extra]
  ctx=4 为背包物品详情、9 为查看他人装备（GameWorld.java sendGoodsDetailMessage）
服务端对不存在的 id 回 1 字节（00），存在则回完整详情，因此可当存在性 oracle 用。

用法：
  python tools/_probe_gear_scan.py --start 700000 --end 810000 --step 500
  python tools/_probe_gear_scan.py --ids 744900-745100,789900-790100 --type 0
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
BUDGET = 55.0  # 75s 会话锁，登录约 9s，留 10s 余量


def enter(s):
    s.send(277, struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
           + struct.pack(">i", ACC) + sstr(PWD))
    rec = s.wait_for(277, 10)
    if not (rec and rec["payload"][:1] == b"\x01"):
        raise SystemExit("277 failed")
    s.send(20)
    s.wait_for(20, 6)
    s.send(6, bytes([1, 9, 0, 0x61]) + sstr(CHANNEL)
           + struct.pack(">i", ACC) + sstr(PWD) + struct.pack(">i", ROLE))
    s.pump(5.0)
    s.send(10)
    s.pump(2.0)


def decode_goods(hexstr):
    """尽量把详情正文里的可见串抽出来，结构未定死前先按 u16 长度串扫描。"""
    b = bytes.fromhex(hexstr)
    r = R(b)
    texts = []
    i = 0
    while i + 2 <= len(b):
        n = struct.unpack_from(">H", b, i)[0]
        if 1 <= n <= 300 and i + 2 + n <= len(b):
            chunk = b[i + 2:i + 2 + n]
            try:
                t = chunk.decode("utf-8")
                if t.isprintable() and any("\u4e00" <= c <= "\u9fff" for c in t):
                    texts.append(t)
                    i += 2 + n
                    continue
            except UnicodeDecodeError:
                pass
        i += 1
    return {"len": len(b), "texts": texts}


def parse_ids(spec):
    """支持 '740000-742000:100,741000-741200,900321' 之类混排。"""
    out = []
    for part in spec.split(","):
        part = part.strip()
        if not part:
            continue
        step = 1
        if ":" in part:
            part, st = part.rsplit(":", 1)
            step = int(st)
        if "-" in part:
            a, b = part.split("-", 1)
            out.extend(range(int(a), int(b) + 1, step))
        else:
            out.append(int(part))
    return out


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--ids", default="")
    ap.add_argument("--plan", default="", help="同 --ids，支持 step 语法")
    ap.add_argument("--start", type=int, default=0)
    ap.add_argument("--end", type=int, default=0)
    ap.add_argument("--step", type=int, default=1000)
    ap.add_argument("--ctx", type=int, default=4)
    ap.add_argument("--type", type=int, default=0)
    ap.add_argument("--extra", type=int, default=None)
    ap.add_argument("--timeout", type=float, default=0.9)
    ap.add_argument("--out", default="gear_scan.json")
    args = ap.parse_args(argv)

    if args.ids or args.plan:
        ids = parse_ids(args.ids or args.plan)
    else:
        ids = list(range(args.start, args.end + 1, args.step))

    if not auth_login(args.host, args.port, USER, PWD):
        print("auth no reply")
        return 1
    s = GameSession(args.host, args.port, verbose=False).connect()
    t0 = time.time()
    hits, misses, timeouts = [], [], []
    try:
        enter(s)
        print("[%5.1fs] entered, probing %d ids" % (time.time() - t0, len(ids)), flush=True)
        for gid in ids:
            if time.time() - t0 > BUDGET:
                print("budget reached at id %d" % gid, flush=True)
                break
            p = bytes([args.ctx, args.type]) + struct.pack(">i", gid)
            if args.extra is not None:
                p += struct.pack(">i", args.extra)
            s.send(43, p)
            rec = s.wait_for(43, args.timeout)
            if rec is None:
                timeouts.append(gid)
                continue
            h = rec["payload"].hex()
            if len(rec["payload"]) <= 1:
                misses.append(gid)
            else:
                hits.append({"id": gid, "len": len(rec["payload"]), "hex": h,
                             "decoded": decode_goods(h)})
        print("[%5.1fs] done hits=%d miss=%d timeout=%d" %
              (time.time() - t0, len(hits), len(misses), len(timeouts)), flush=True)
        for h in hits[:40]:
            print(h["id"], h["len"], " | ".join(h["decoded"]["texts"][:4])[:120])
        save(args.out, {"args": vars(args), "hits": hits, "timeouts": timeouts,
                        "miss_count": len(misses)})
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
