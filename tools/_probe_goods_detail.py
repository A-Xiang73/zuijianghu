#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""_probe_goods_detail.py —— 用 cmd43 按「上下文+类型+物品id」直接向服务端要
物品/装备详情，验证能否脱离商城（cmd223）枚举整张物品表。

cmd43 结构（GameWorld.java:14436 sendGoodsDetailMessage）：
    u8 ctx | u8 type | i32 goodsId [| i32 extra]
ctx=4 为背包物品详情，9 为查看他人装备。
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
    CHANNEL, DEFAULT_HOST, DEFAULT_PORT, GameSession, auth_login, sstr,
)
from _probe_alt_account import p277, p6  # noqa: E402


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--user", default="tongtong")
    ap.add_argument("--pass", dest="password", default="guo200173")
    ap.add_argument("--account-id", type=int, default=1131608296)
    ap.add_argument("--role-id", type=int, default=1131608296)
    ap.add_argument("--ids", default="900321,10001,100001")
    ap.add_argument("--types", default="0,1,2,3,4")
    ap.add_argument("--ctx", default="4")
    args = ap.parse_args(argv)

    auth = auth_login(DEFAULT_HOST, DEFAULT_PORT, args.user, args.password)
    print("auth", auth.hex()[:32] if auth else None)

    s = GameSession(DEFAULT_HOST, DEFAULT_PORT, verbose=False).connect()
    out = []
    try:
        s.send(277, p277(args.account_id, args.password))
        if not s.wait_for(277, 8):
            print("277 timeout")
            return 1
        s.send(6, p6(args.account_id, args.password, args.role_id))
        time.sleep(1.0)
        s.pump(4)
        s.send(10)
        s.pump(6)

        ids = [int(x) for x in args.ids.split(",") if x]
        types = [int(x) for x in args.types.split(",") if x]
        ctxs = [int(x) for x in args.ctx.split(",") if x]
        for ctx in ctxs:
            for typ in types:
                for gid in ids:
                    p = bytes([ctx, typ]) + struct.pack(">i", gid)
                    s.send(43, p)
                    rec = s.wait_for(43, 3)
                    item = {"ctx": ctx, "type": typ, "goodsId": gid,
                            "ok": bool(rec),
                            "hex": rec["payload"].hex() if rec else None}
                    if rec:
                        # 详情正文：前两字节之后是 u16 长度 + utf8
                        b = rec["payload"]
                        if len(b) > 4:
                            n = struct.unpack_from(">H", b, 2)[0]
                            item["text"] = b[4:4 + n].decode("utf-8", "replace")
                    out.append(item)
                    print(ctx, typ, gid, "->", (item.get("text") or item["hex"] or "timeout")[:80].replace("\n", " / "))
                    time.sleep(0.12)
        json.dump(out, open("work/out/zjh_live/goods_detail_probe.json", "w",
                            encoding="utf-8"), ensure_ascii=False, indent=2)
        print("saved work/out/zjh_live/goods_detail_probe.json")
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
