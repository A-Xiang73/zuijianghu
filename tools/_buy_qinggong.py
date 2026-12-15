# -*- coding: utf-8 -*-
"""批量购买轻功丹(900411)，供 Cmd8 mode3 世界地图传送消耗。

用法: python tools/_buy_qinggong.py [数量=99]
"""
from __future__ import annotations

import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler  # noqa: E402


def main() -> int:
    want = int(sys.argv[1]) if len(sys.argv) > 1 else 99
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    c.connect()
    print("at", c.cur_scene, c.cur_name, flush=True)
    # 每次会话都要先打开商店，否则 175 回 "商品价格已更新"
    c.s.backlog.clear()
    c.s.send(173)
    if not c.s.wait_for(173, 6):
        print("open shop 173 timeout", flush=True)
        return 1
    c.s.backlog.clear()
    c.s.send(174, struct.pack(">i", 0) + bytes([0]))
    if not c.s.wait_for(174, 6):
        print("shop menu 174 timeout", flush=True)
        return 1
    time.sleep(0.3)
    def open_shop() -> None:
        c.s.backlog.clear()
        c.s.send(173)
        c.s.wait_for(173, 6)
        c.s.backlog.clear()
        c.s.send(174, struct.pack(">i", 0) + bytes([0]))
        c.s.wait_for(174, 6)
        time.sleep(0.3)

    left = want
    fails = 0
    while left > 0:
        # 服务端忽略第 3 个参数的数量，始终只买 1 个，必须逐次下单
        c.s.backlog.clear()
        c.s.send(175, struct.pack(">iii", 1, 900411, 1))
        rec = c.s.wait_for(175, 6)
        if not rec:
            print("buy timeout", flush=True)
            return 1
        txt = rec["payload"].decode("utf-8", "ignore")
        if "成功" in txt:
            left -= 1
            fails = 0
            if left % 20 == 0:
                print(f"  bought {want - left}", flush=True)
            time.sleep(0.5)
            continue
        # 频率限制：等一会儿重开商店再试
        fails += 1
        print(f"  retry at left={left}: {txt[:40]!r}", flush=True)
        if fails >= 3:
            print(f"abort: bought {want - left}/{want}", flush=True)
            c.s.close()
            return 1
        time.sleep(2.5)
        open_shop()
    print(f"bought {want} 轻功丹", flush=True)
    c.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
