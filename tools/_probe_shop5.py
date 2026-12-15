# -*- coding: utf-8 -*-
"""T3：单独打 cmd174(menuId=5, page=0)（充值中心），记录回包长度/错误码/原文。

商城全量脚本 _probe_shop_full.py 跑到菜单 5 必 timeout，本脚本把它单独拆出来：
  1. 一次连接只发 login + cmd174(5,0)，不超过 10 秒；
  2. 回包为空 / 解析失败都原样落盘到 shop5.json，便于判定是服务端不下发
     还是解析层问题；
  3. 顺带发一次 cmd174(0,0) 作对照（同会话内，菜单 0 已知可用）。
"""

from __future__ import annotations

import argparse
import os
import struct
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from zjh_game_client import (  # noqa: E402
    CHANNEL, DEFAULT_HOST, DEFAULT_PORT, GameSession, auth_login, parse_goods_pay,
    save, sstr,
)

USER, PWD, ACC, ROLE = "tongtong", "guo200173", 1131608296, 1131608296


def login(s: GameSession) -> bool:
    s.send(277, struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
           + struct.pack(">i", ACC) + sstr(PWD))
    rec = s.wait_for(277, 10)
    if not (rec and rec["payload"][:1] == b"\x01"):
        return False
    s.send(20)
    s.wait_for(20, 8)
    s.send(6, bytes([1, 9, 0, 0x61]) + sstr(CHANNEL)
           + struct.pack(">i", ACC) + sstr(PWD) + struct.pack(">i", ROLE))
    s.pump(4.0)
    s.send(10)
    time.sleep(1.2)
    s.pump(1.5)
    return True


def probe(s: GameSession, mid: int, page: int, wait: float) -> dict:
    t0 = time.time()
    s.send(174, struct.pack(">i", mid) + bytes([page]))
    rec = s.wait_for(174, wait)
    row = {"menuId": mid, "page": page, "elapsed": round(time.time() - t0, 2)}
    if rec is None:
        row["error"] = "timeout"
        return row
    row["len"] = len(rec["payload"])
    row["hex"] = rec["payload"].hex()
    try:
        row["parsed"] = parse_goods_pay(rec["payload"])
        row["count"] = len(row["parsed"].get("goods") or [])
    except Exception as exc:  # noqa: BLE001
        row["parseError"] = repr(exc)
    return row


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--out", default="shop5.json")
    ap.add_argument("--wait", type=float, default=12.0)
    args = ap.parse_args(argv)

    if not auth_login(DEFAULT_HOST, DEFAULT_PORT, USER, PWD):
        print("auth no reply")
        return 1
    s = GameSession(DEFAULT_HOST, DEFAULT_PORT, verbose=False).connect()
    out = {"captured_at": int(time.time())}
    try:
        if not login(s):
            print("game login failed")
            return 2
        out["ctrl_menu0"] = probe(s, 0, 0, args.wait)
        print("menu0:", out["ctrl_menu0"].get("count"), out["ctrl_menu0"].get("error"))
        out["menu5"] = probe(s, 5, 0, args.wait)
        print("menu5:", out["menu5"].get("count"), out["menu5"].get("error"),
              "len", out["menu5"].get("len"))
        save(args.out, out)
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
