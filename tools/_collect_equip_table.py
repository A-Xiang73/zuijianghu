# -*- coding: utf-8 -*-
"""装备表全量枚举（cmd43 ctx=4）。

id 编码（实测）：
    74LSSPP  -> 74 | L(档位1-8) | SS(门派 0-5) | PP(部位 0-12)
    79SSPP   -> 79 | SS(门派 0-5) | PP(部位 0-12)   新手套
回包正文 = 若干 (u16 len + utf8 "标签：数值")，末尾附耐久与二进制尾。

用法：
    python tools/_collect_equip_table.py --levels 1-8 --sects 0-5 --parts 0-12
    python tools/_collect_equip_table.py --only 741000,745004 --types 0,1,2,3,4
"""

from __future__ import annotations

import argparse
import json
import os
import re
import struct
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from zjh_game_client import (  # noqa: E402
    CHANNEL, DEFAULT_HOST, DEFAULT_PORT, GameSession, auth_login, save, sstr,
)

USER, PWD, ACC, ROLE = "tongtong", "guo200173", 1131608296, 1131608296
BUDGET = 56.0
SECTS = ["飘渺宫", "无花岛", "铁血门", "天魔教", "逍遥派", "轩辕社"]
PARTS = {0: "头部", 1: "胸部", 2: "腿部", 3: "脚部", 4: "武器", 5: "肩部",
         6: "腕部", 7: "腰部", 8: "戒指1", 9: "戒指2", 10: "饰品1",
         11: "饰品2", 12: "背部"}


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


def _run_at(b: bytes, start: int):
    out, i = [], start
    while i + 2 <= len(b):
        n = struct.unpack_from(">H", b, i)[0]
        if n == 0:                       # 条目间的 2 字节 0 分隔
            i += 2
            continue
        if not (3 <= n <= 120) or i + 2 + n > len(b):
            break
        chunk = b[i + 2:i + 2 + n]
        try:
            t = chunk.decode("utf-8")
        except UnicodeDecodeError:
            break
        if not all(c.isprintable() for c in t) or not t.strip():
            break
        out.append(t)
        i += 2 + n
    return out, i


def split_texts(b: bytes):
    """头部含 u8 字段与角色名，正文串块在中间；取最长的一串连续串作为正文。"""
    best, best_end = [], 0
    for start in range(0, max(0, len(b) - 2)):
        run, end = _run_at(b, start)
        if len(run) > len(best) or (len(run) == len(best) and end > best_end):
            best, best_end = run, end
    if len(best) <= 1:
        best, best_end = scan_texts(b)
    return best, b[best_end:]


def scan_texts(b: bytes):
    """兜底：滑窗扫描 u16 len + 文本，接受含「：」或「实际+」的条目。"""
    out, i, last_end = [], 0, 0
    while i + 2 <= len(b):
        n = struct.unpack_from(">H", b, i)[0]
        if 3 <= n <= 120 and i + 2 + n <= len(b):
            chunk = b[i + 2:i + 2 + n]
            try:
                t = chunk.decode("utf-8")
            except UnicodeDecodeError:
                t = None
            if (t and t.strip() and all(c.isprintable() for c in t)
                    and ("：" in t or t.startswith("实际+"))):
                out.append(t)
                i += 2 + n
                last_end = i
                continue
        i += 1
    return out, last_end


def parse_detail(hexstr):
    b = bytes.fromhex(hexstr)
    texts, tail = split_texts(b)
    rec = {"texts": texts, "tail": tail.hex()}
    stats = {}
    for t in texts:
        if "：" in t:
            k, v = t.split("：", 1)
            stats[k] = v
    rec["stats"] = stats
    rec["slot"] = stats.get("防具位置")
    rec["sect"] = stats.get("门派")
    dur = stats.get("耐久")
    if dur and "/" in dur:
        a, b2 = dur.split("/", 1)
        rec["durNow"], rec["durMax"] = int(a), int(b2)
    return rec


def ids_matrix(levels, sects, parts, starter):
    ids = []
    for lv in levels:
        for sc in sects:
            for pt in parts:
                ids.append(740000 + lv * 1000 + sc * 100 + pt)
    if starter:
        for sc in sects:
            for pt in parts:
                ids.append(790000 + sc * 1000 + pt)
    return ids


def parse_range(spec):
    out = []
    for p in spec.split(","):
        p = p.strip()
        if not p:
            continue
        if "-" in p:
            a, b = p.split("-", 1)
            out.extend(range(int(a), int(b) + 1))
        else:
            out.append(int(p))
    return out


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--levels", default="1-8")
    ap.add_argument("--sects", default="0-5")
    ap.add_argument("--parts", default="0-12")
    ap.add_argument("--no-starter", action="store_true")
    ap.add_argument("--only", default="")
    ap.add_argument("--types", default="0")
    ap.add_argument("--timeout", type=float, default=0.9)
    ap.add_argument("--out", default="equip_table.json")
    args = ap.parse_args(argv)

    types = parse_range(args.types)
    if args.only:
        ids = parse_range(args.only)
    else:
        ids = ids_matrix(parse_range(args.levels), parse_range(args.sects),
                         parse_range(args.parts), not args.no_starter)

    if not auth_login(args.host, args.port, USER, PWD):
        print("auth no reply")
        return 1
    s = GameSession(args.host, args.port, verbose=False).connect()
    t0 = time.time()
    items, missing, timeouts = {}, [], []
    try:
        enter(s)
        print("[%5.1fs] entered, %d ids, types=%s" %
              (time.time() - t0, len(ids), types), flush=True)
        for gid in ids:
            if time.time() - t0 > BUDGET:
                print("budget hit before id %d" % gid, flush=True)
                break
            for tp in types:
                s.send(43, bytes([4, tp]) + struct.pack(">i", gid))
                rec = s.wait_for(43, args.timeout)
                key = "%d_%d" % (gid, tp)
                if rec is None:
                    timeouts.append(key)
                    continue
                if len(rec["payload"]) <= 1:
                    missing.append(key)
                    continue
                d = parse_detail(rec["payload"].hex())
                d["id"], d["type"], d["len"] = gid, tp, len(rec["payload"])
                items[key] = d
        print("[%5.1fs] hits=%d missing=%d timeout=%d" %
              (time.time() - t0, len(items), len(missing), len(timeouts)), flush=True)
        save(args.out, {"items": items, "missing": missing, "timeouts": timeouts,
                        "elapsed": round(time.time() - t0, 1)})
        # 按档位汇总命中率
        from collections import Counter
        c = Counter(v["id"] // 1000 for v in items.values())
        print("hits by thousand:", dict(sorted(c.items())))
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
