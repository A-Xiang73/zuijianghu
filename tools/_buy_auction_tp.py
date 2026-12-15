# -*- coding: utf-8 -*-
"""从拍卖行用银两收购轻功丹(900411)，补足传送消耗。

用法: python tools/_buy_auction_tp.py [最多购买组数=3]
Cmd229 查询列表（空条件），Cmd236 翻页，Cmd232 一口价购买（i32 auctionId）。
"""
from __future__ import annotations

import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler  # noqa: E402
from zjh_game_client import sstr  # noqa: E402
from _collect_auction import parse_list  # noqa: E402


def fetch(c, page: int = 0):
    if page == 0:
        c.s.backlog.clear()
        c.s.send(229, sstr("") + b"\x00\x00\x00\x00"
                 + struct.pack(">h", -1) + struct.pack(">h", -1) + b"\x00\x00")
    else:
        c.s.backlog.clear()
        c.s.send(236, bytes([page]))
    rec = c.s.wait_for(229 if page == 0 else 236, 8)
    if not rec:
        return None
    try:
        return parse_list(rec["payload"])
    except Exception as e:  # noqa: BLE001
        print("parse fail", e, flush=True)
        return None


def main() -> int:
    want = int(sys.argv[1]) if len(sys.argv) > 1 else 3
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    c.connect()
    print("at", c.cur_scene, c.cur_name, flush=True)
    bought = 0
    for page in range(0, 12):
        data = fetch(c, page)
        if not data:
            print(f"  page{page}: no reply", flush=True)
            break
        print(f"  page{page}: count={data['count']} left={data.get('left', '-')}", flush=True)
        if page == 0:
            print("    first items:", [(it.get("name"), it.get("id"), it.get("sale"), it.get("num"),
                                        it.get("parse_error")) for it in data["items"]], flush=True)
        for it in data["items"]:
            if bought >= want:
                break
            if it["name"] != "轻功丹" or it["id"] != 900411:
                continue
            if it["buyer"]:
                continue
            price = int(it["sale"] or it["bid"])
            print(f"  listing #{it['auctionId']} x{it['num']} price={price}", flush=True)
            c.s.backlog.clear()
            c.s.send(232, struct.pack(">i", int(it["auctionId"])))
            rec = c.s.wait_for(232, 8)
            if rec:
                txt = rec["payload"][:120].decode("utf-8", "ignore")
                print(f"    buy -> {txt!r}", flush=True)
                if "成功" in txt or rec["payload"][:1] == b"\x01":
                    bought += 1
            else:
                print("    buy timeout", flush=True)
            time.sleep(0.6)
        if bought >= want:
            break
    print(f"bought stacks={bought}", flush=True)
    c.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
