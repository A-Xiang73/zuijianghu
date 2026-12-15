# -*- coding: utf-8 -*-
"""_probe_auction_gear.py —— 拍卖行 + 物品库直查，给高等级装备补名字/属性。

三条通道（payload 结构取自 GameWorld.java）：
  cmd 223  商城详情：i32 menuId | i32 goodsId
  cmd 229  拍卖列表：str 关键词 | u8 type0..3 | i16 minLv | i16 maxLv | u8 type4 | u8 useful
  cmd 43   物品详情：u8 ctx | ...
           ctx=5 只带 i32；ctx=6 带 i32+u8；ctx=7 带 u8 type+i32

用法：
    python tools/_probe_auction_gear.py --mode name --ids 732681,733067,790000
    python tools/_probe_auction_gear.py --mode auction
    python tools/_probe_auction_gear.py --mode ctx --ids 732681 --ctxs 5,6,7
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


def enter(s):
    s.send(277, struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
           + struct.pack(">i", ACC) + sstr(PWD))
    rec = s.wait_for(277, 10)
    if not (rec and rec["payload"][:1] == b"\x01"):
        raise SystemExit("277 failed: %s" % (rec["payload"].hex() if rec else "timeout"))
    s.send(20)
    s.wait_for(20, 6)
    s.send(6, bytes([1, 9, 0, 0x61]) + sstr(CHANNEL)
           + struct.pack(">i", ACC) + sstr(PWD) + struct.pack(">i", ROLE))
    s.pump(5.0)
    s.send(10)
    return s.pump(4.0)


def try_cmd(s, cmd, payload, timeout=4.0):
    s.send(cmd, payload)
    rec = s.wait_for(cmd, timeout)
    if rec is None:
        return {"error": "timeout"}
    return {"cmd": rec["cmd"], "len": len(rec["payload"]), "hex": rec["payload"].hex()[:1200]}


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--mode", choices=("name", "auction", "ctx"), default="name")
    ap.add_argument("--ids", default="732681,733067,790000")
    ap.add_argument("--ctxs", default="5,6,7")
    ap.add_argument("--menu-id", type=int, default=1)
    ap.add_argument("--keyword", default="")
    ap.add_argument("--out", default=None)
    args = ap.parse_args(argv)

    if not auth_login(args.host, args.port, USER, PWD):
        print("auth no reply")
        return 1
    s = GameSession(args.host, args.port, verbose=False).connect()
    out = {"mode": args.mode, "results": {}}
    try:
        enter(s)
        ids = parse_ids(args.ids)

        if args.mode == "name":
            for gid in ids:
                out["results"][str(gid)] = try_cmd(
                    s, 223, struct.pack(">i", args.menu_id) + struct.pack(">i", gid))
                time.sleep(0.1)

        elif args.mode == "ctx":
            for ctx in parse_ids(args.ctxs):
                for gid in ids:
                    if ctx == 7:
                        p = bytes([7, 0]) + struct.pack(">i", gid)
                    elif ctx == 6:
                        p = bytes([6]) + struct.pack(">i", gid) + b"\x00"
                    else:
                        p = bytes([ctx]) + struct.pack(">i", gid)
                    out["results"]["ctx%d_%d" % (ctx, gid)] = try_cmd(s, 43, p)
                    time.sleep(0.1)

        else:  # auction —— 放最后，结构不对会被服务端 reset
            p = (sstr(args.keyword) + b"\x00\x00\x00\x00"
                 + struct.pack(">h", -1) + struct.pack(">h", -1) + b"\x00\x00")
            out["request"] = p.hex()
            out["results"]["229"] = try_cmd(s, 229, p, 6.0)
            # 若还有连接，顺手试一下拍卖物品检查（u8 页 + u8 序号）
            out["results"]["244"] = try_cmd(s, 244, b"\x00\x00", 4.0)

        name = args.out or ("auction_gear_%s.json" % args.mode)
        save(name, out)
        print(json.dumps(out, ensure_ascii=False)[:3000])
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
