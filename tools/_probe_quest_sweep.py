# -*- coding: utf-8 -*-
"""T9：批量试探 questId 能否直接取详情（cmd126 只读，不接取）。

用法：
    python tools/_probe_quest_sweep.py --ids 883001,883002,... --out quest_sweep_1.json

cmd126 载荷 i32 questId；回包 u8 flag（0=有正文）+ i32 id + u8 star + str tag + ...
flag!=0 视为无此任务/无权查看。不调用 cmd122/124，不改角色任务状态。
"""

from __future__ import annotations

import argparse
import json
import os
import struct
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from zjh_game_client import (CHANNEL, GameSession, R, auth_login, save, sstr)  # noqa: E402

HOST = "pay.zjh.open91.cc.cd"
PORT = 29001
USER, PWD, ACC, ROLE = "tongtong", "guo200173", 1131608296, 1131608296


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--ids", default="")
    ap.add_argument("--range", dest="qrange", default="",
                    help="闭区间，如 883001-883100")
    ap.add_argument("--out", default="quest_sweep.json")
    ap.add_argument("--gap", type=float, default=0.35)
    ap.add_argument("--accept", action="store_true",
                    help="走 cmd122 接取→cmd126 读→cmd124 放弃（会临时改变任务状态）")
    args = ap.parse_args(argv)

    ids = [int(x) for x in args.ids.replace(" ", "").split(",") if x]
    if args.qrange:
        lo, hi = (int(x) for x in args.qrange.split("-"))
        ids = list(range(lo, hi + 1))
    if not ids:
        ap.error("需要 --ids 或 --range")
    print("auth:", auth_login(HOST, PORT, USER, PWD).hex()[:40])
    s = GameSession(HOST, PORT, verbose=False).connect()
    results = []
    try:
        s.pump(1.0)
        p = struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL) \
            + struct.pack(">i", ACC) + sstr(PWD)
        s.send(277, p)
        time.sleep(2.0)
        s.send(20)
        time.sleep(1.0)
        s.send(6, bytes([1, 9, 0, 0x61]) + sstr(CHANNEL) + struct.pack(">i", ACC)
               + sstr(PWD) + struct.pack(">i", ROLE))
        time.sleep(2.5)
        s.send(10)
        s.pump(5)

        for qid in ids:
            if args.accept:
                s.backlog.clear()
                s.send(122, struct.pack(">i", qid))
                ack = s.wait_for(122, 4)
                acc_item = {"questId": qid,
                            "ack_len": len(ack["payload"]) if ack else 0,
                            "ack_hex": (ack["payload"][:200].hex() if ack else ""),
                            "ack_error": "" if ack else "timeout"}
                results.append(acc_item)
                print("accept", qid, acc_item["ack_len"], acc_item["ack_error"])
                if ack:
                    print("  ack text", ack["payload"][:120].decode("utf-8", "ignore").replace("\n", "|"))
                if not ack or len(ack["payload"]) <= 10:
                    continue
                # 接取成功后立刻读详情：未接取时 cmd126 只回 flag=1，接取后才有正文
                s.backlog.clear()
                s.send(126, struct.pack(">i", qid))
                drec = s.wait_for(126, 4)
                if drec:
                    dpl = drec["payload"]
                    acc_item["detail_len"] = len(dpl)
                    acc_item["detail_hex"] = dpl.hex()
                    dr = R(dpl)
                    try:
                        dflag = dr.u8()
                        acc_item["detail_flag"] = dflag
                        if dflag == 0:
                            acc_item["detail_id"] = dr.i32()
                            acc_item["detail_star"] = dr.u8()
                            acc_item["detail_tag"] = dr.s()
                            acc_item["detail_rewardCount"] = dr.u8()
                            acc_item["detail_rest"] = dr.rest_hex()
                    except Exception as exc:
                        acc_item["detail_parse_error"] = repr(exc)
                    print("  detail", qid, acc_item.get("detail_flag"), len(dpl))
                s.backlog.clear()
                s.send(124, struct.pack(">i", qid) + b"\x4f")
                s.wait_for(124, 3)
                time.sleep(args.gap)
                continue
            s.backlog.clear()
            s.send(126, struct.pack(">i", qid))
            rec = s.wait_for(126, 4)
            item = {"questId": qid}
            if not rec:
                item["error"] = "timeout"
            else:
                pl = rec["payload"]
                item["len"] = len(pl)
                item["hex"] = pl.hex() if len(pl) < 400 else pl[:200].hex()
                r = R(pl)
                try:
                    flag = r.u8()
                    item["flag"] = flag
                    if flag == 0:
                        item["id"] = r.i32()
                        item["star"] = r.u8()
                        item["tag"] = r.s()
                        item["rewardCount"] = r.u8()
                        item["rest"] = r.rest_hex()
                except Exception as exc:
                    item["parse_error"] = repr(exc)
            results.append(item)
            print(qid, item.get("flag"), (item.get("tag") or "")[:60].replace("\n", "|"),
                  item.get("error", ""))
            time.sleep(args.gap)
    finally:
        s.close()
        save(args.out, {"ids": ids, "results": results})
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
