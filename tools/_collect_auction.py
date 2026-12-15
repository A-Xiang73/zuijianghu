# -*- coding: utf-8 -*-
"""_collect_auction.py —— 拍卖行全量翻页采集 + 装备属性回查。

协议（GameWorld.java）：
  cmd 229 AUCTION_LIST：str 关键词 | u8 t0..t3 | i16 minLv | i16 maxLv | u8 t4 | u8 useful
  cmd 236 ACUTION_LIST_PAGE：u8 page
  回包 229/236：u8 page | u8 count | count × {
        u8 丢弃 | u8 goodsType | RoleGoods | i32 auctionId
        str saler | str buyer | i32 bid | i32 sale | i32 endTime }
  RoleGoods = i32 id | str name | i16 icon | u8 lv | u8 canUse | u8 flags
              | u8 num | u8 subtype | 按 type 追加

用法：
    python tools/_collect_auction.py                 # 全量翻页
    python tools/_collect_auction.py --detail        # 顺带 cmd43 查装备属性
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


def read_goods(r: R):
    t = r.u8()
    g = {"type": t, "id": r.i32(), "name": r.s(), "icon": r.i16(),
         "limitLevel": r.u8(), "canUse": r.u8()}
    flags = r.u8()
    g["binded"] = bool(flags & 1)
    g["limitTime"] = bool((flags >> 1) & 1)
    g["color"] = (flags >> 4) & 15
    g["num"] = r.u8()
    g["subType0"] = r.u8()
    if t == 0:                      # RoleOutfit
        g["maxHole"] = r.u8()
        g["hole"] = r.u8()
        g["upGrade"] = r.u8()
        n = r.u8()
        g["starType"] = list(r.take(n)) if n else []
        g["gearScore"] = r.i32()
        g["breakage"] = r.u8()
        g["imageId"] = r.i16()
    elif t == 3:                    # RoleQuestGood
        g["questId"] = r.i32()
    elif t == 4:                    # RoleMisc
        g["skillOn"] = r.u8()
        if g["skillOn"]:
            g["skillIcon"] = r.i16()
        if r.u8():
            n = r.u8()
            g["posList"] = list(r.take(n)) if n > 0 else []
    return g


def parse_list(payload: bytes):
    r = R(payload)
    page = r.u8()
    n = r.u8()
    items = []
    for _ in range(n):
        try:
            r.u8()                  # 丢弃字节（客户端同样读后丢掉）
            g = read_goods(r)
            g["auctionId"] = r.i32()
            g["saler"] = r.s()
            g["buyer"] = r.s()
            g["bid"] = r.i32()
            g["sale"] = r.i32()
            g["endTime"] = r.i32()
            items.append(g)
        except ValueError as e:
            items.append({"parse_error": str(e), "at": r.i})
            break
    return {"page": page, "count": n, "items": items, "left": r.left()}


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--pages", default="0-11")
    ap.add_argument("--detail", action="store_true")
    ap.add_argument("--out", default="auction_full.json")
    args = ap.parse_args(argv)

    pages = []
    for part in args.pages.split(","):
        if "-" in part:
            a, b = part.split("-", 1)
            pages.extend(range(int(a), int(b) + 1))
        elif part.strip():
            pages.append(int(part))

    if not auth_login(args.host, args.port, USER, PWD):
        print("auth no reply")
        return 1
    s = GameSession(args.host, args.port, verbose=False).connect()
    out = {"request_page": pages, "lists": {}, "all": []}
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

        # 先按无过滤条件发 229，确认页数与返回
        p229 = (sstr("") + b"\x00\x00\x00\x00"
                + struct.pack(">h", -1) + struct.pack(">h", -1) + b"\x00\x00")
        s.send(229, p229)
        rec = s.wait_for(229, 8)
        if rec is None:
            print("229 timeout")
            return 3
        first = parse_list(rec["payload"])
        out["lists"]["229"] = first
        print("229: page=%s count=%s left=%s" % (first["page"], first["count"], first["left"]))
        if first["items"]:
            print("  first:", json.dumps(first["items"][0], ensure_ascii=False)[:200])

        for pg in pages:
            s.send(236, bytes([pg]))
            rec = s.wait_for(236, 6)
            if rec is None:
                out["lists"][str(pg)] = {"error": "timeout"}
                continue
            parsed = parse_list(rec["payload"])
            out["lists"][str(pg)] = parsed
            print("236 page=%d -> serverPage=%s count=%s left=%s" % (
                pg, parsed["page"], parsed["count"], parsed["left"]))
            time.sleep(0.15)

        # 汇总去重
        seen = set()
        for lst in out["lists"].values():
            for it in lst.get("items", []):
                key = it.get("auctionId")
                if key is None or key in seen:
                    continue
                seen.add(key)
                out["all"].append(it)
        print("去重后 %d 件，装备 %d 件" % (
            len(out["all"]), len([x for x in out["all"] if x.get("type") == 0])))

        # 装备属性回查
        if args.detail:
            for it in out["all"]:
                if it.get("type") != 0:
                    continue
                s.send(43, bytes([4, 0]) + struct.pack(">i", it["id"]))
                d = s.wait_for(43, 3)
                it["detailHex"] = d["payload"].hex() if d else None
                if d:
                    try:
                        it["detailText"] = R(d["payload"]).s()
                    except ValueError:
                        pass
                time.sleep(0.1)

        save(args.out, out)
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
