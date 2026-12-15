#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""_probe_shop_full.py —— 商城全量翻页采集（之前每菜单只取了第 0 页）。

流程：cmd173 菜单 -> 每个菜单 cmd174(menuId, page) 逐页翻到 pageMax
      -> 对新商品 cmd223 取详情。产物：shop_full.json
"""

from __future__ import annotations

import argparse
import json
import struct
import sys
import time

sys.path.insert(0, __import__("os").path.dirname(__import__("os").path.abspath(__file__)))

from zjh_game_client import (  # noqa: E402
    CHANNEL, DEFAULT_HOST, DEFAULT_PORT, GameSession, auth_login,
    parse_goods_pay, parse_menu, parse_string_only, save, sstr,
)


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--user", default="tongtong")
    ap.add_argument("--pass", dest="password", default="guo200173")
    ap.add_argument("--account-id", type=int, default=1131608296)
    ap.add_argument("--role-id", type=int, default=1131608296)
    ap.add_argument("--max-pages", type=int, default=20)
    ap.add_argument("--skip-detail", action="store_true")
    args = ap.parse_args(argv)

    if not auth_login(args.host, args.port, args.user, args.password):
        print("auth no reply")
        return 1

    s = GameSession(args.host, args.port).connect()
    out = {"menus": None, "goods": [], "details": []}
    try:
        s.send(277, struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
               + struct.pack(">i", args.account_id) + sstr(args.password))
        rec = s.wait_for(277, 10)
        if not (rec and rec["payload"][:1] == b"\x01"):
            print("277 failed")
            return 2
        s.send(20)
        s.wait_for(20, 8)
        p6 = (bytes([1, 9, 0, 0x61]) + sstr(CHANNEL)
              + struct.pack(">i", args.account_id) + sstr(args.password)
              + struct.pack(">i", args.role_id))
        s.send(6, p6)
        s.pump(4)
        s.send(10)
        s.pump(6)
        print("进服完成")

        s.send(173)
        rec = s.wait_for(173, 8)
        if rec is None:
            print("173 timeout")
            return 3
        menu = parse_menu(rec["payload"])
        out["menus"] = menu
        print("菜单 %d 个" % menu["count"])

        targets = []
        seen = set()
        for m in menu["menus"]:
            targets.append((m["id"], m["name"]))
            for c in m["children"]:
                targets.append((c["id"], m["name"] + "/" + c["name"]))

        seen_goods = {}
        for mid, label in targets:
            if mid in seen:
                continue
            seen.add(mid)
            page = 0
            page_max = 1
            while page < min(page_max, args.max_pages):
                s.send(174, struct.pack(">i", mid) + bytes([page]))
                r = s.wait_for(174, 8)
                if r is None:
                    print("  菜单 %-4d %-22s page %d timeout" % (mid, label, page))
                    out["goods"].append({"menuId": mid, "menuName": label,
                                         "page": page, "error": "timeout"})
                    break
                if r["cmd"] == 176:
                    out["goods"].append({"menuId": mid, "menuName": label,
                                         "respCmd": 176, "hex": r["payload"].hex(),
                                         "note": "充值服务列表"})
                    break
                try:
                    p = parse_goods_pay(r["payload"])
                except ValueError as e:
                    out["goods"].append({"menuId": mid, "menuName": label,
                                         "page": page, "error": str(e),
                                         "hex": r["payload"].hex()})
                    break
                page_max = p["pageMax"] or 1
                print("  菜单 %-4d %-22s page %d/%d 商品 %d" % (
                    mid, label, page, page_max, p["count"]))
                out["goods"].append({"menuId": mid, "menuName": label,
                                     "page": page, "pageMax": page_max,
                                     "parsed": p, "hex": r["payload"].hex()})
                for g in p["goods"]:
                    seen_goods.setdefault(g["id"], (p.get("menuId", mid), g))
                page += 1
                if p["count"] == 0:
                    break
                time.sleep(0.05)
            time.sleep(0.05)

        print("唯一商品 id %d 个" % len(seen_goods))
        if not args.skip_detail:
            n = 0
            for gid, (mid, g) in seen_goods.items():
                s.send(223, struct.pack(">i", mid) + struct.pack(">i", gid))
                d = s.wait_for(223, 4)
                n += 1
                if d is None:
                    out["details"].append({"menuId": mid, "goodsId": gid,
                                           "name": g["name"], "error": "timeout"})
                    continue
                item = {"menuId": mid, "goodsId": gid, "name": g["name"],
                        "type": g["type"], "limitLevel": g["limitLevel"],
                        "prices": g.get("prices"), "num": g.get("num"),
                        "hex": d["payload"].hex()}
                item.update(parse_string_only(d["payload"]))
                out["details"].append(item)
                if n % 50 == 0:
                    print("  详情 %d/%d" % (n, len(seen_goods)))
            print("详情完成 %d 条" % len(out["details"]))
        save("shop_full.json", out)
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
