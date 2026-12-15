# -*- coding: utf-8 -*-
"""T5 补充：一次连接内扫多个排行榜 type 的若干页，带会话时间预算。

原 _probe_ranking_pages.py 一次只支持一个 type；type8-15 要逐类探页，
8 次连接 × 80s 间隔成本太高。本脚本：
  * 一次 login，按 (type, page) 顺序请求；
  * 到 --budget 秒就停（默认 55s，留出登录与收尾，避免撞 75s 会话锁）；
  * 已采过的 (type,page) 可从 --resume 目录里的 json 读入跳过，支持断点续跑。
产物：ranking_multi_<tag>.json
"""

from __future__ import annotations

import argparse
import glob
import json
import os
import struct
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from zjh_game_client import (  # noqa: E402
    CHANNEL, DEFAULT_HOST, DEFAULT_PORT, GameSession, auth_login, save, sstr,
)
from _probe_ranking import parse_rank  # noqa: E402

USER, PWD, ACC, ROLE = "tongtong", "guo200173", 1131608296, 1131608296


def login(s: GameSession) -> bool:
    s.send(277, struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
           + struct.pack(">i", ACC) + sstr(PWD))
    rec = s.wait_for(277, 10)
    if not (rec and rec["payload"][:1] == b"\x01"):
        return False
    s.send(20)
    s.wait_for(20, 6)
    s.send(6, bytes([1, 9, 0, 0x61]) + sstr(CHANNEL)
           + struct.pack(">i", ACC) + sstr(PWD) + struct.pack(">i", ROLE))
    s.pump(4.0)
    s.send(10)
    time.sleep(1.5)
    s.pump(2.0)
    return True


def load_done(resume_dirs: list[str]) -> set[tuple[int, int]]:
    done: set[tuple[int, int]] = set()
    for d in resume_dirs:
        for path in glob.glob(os.path.join(d, "ranking_*.json")):
            try:
                data = json.load(open(path, encoding="utf-8"))
            except (OSError, ValueError):
                continue
            if "types" in data:
                for t, pages in data["types"].items():
                    for pg, row in pages.items():
                        if pg.isdigit() and isinstance(row, dict) and not row.get("error"):
                            done.add((int(t), int(pg)))
                continue
            t = data.get("type")
            for pg, row in (data.get("pages") or {}).items():
                if not pg.isdigit() or not isinstance(row, dict):
                    continue
                if not row.get("error"):
                    done.add((int(t), int(pg)))
    return done


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--types", default="8,9,10,11,12,13,14,15")
    ap.add_argument("--pages", default="0-9")
    ap.add_argument("--out", default="ranking_multi.json")
    ap.add_argument("--tag", default="")
    ap.add_argument("--budget", type=float, default=55.0)
    ap.add_argument("--resume", default="")
    args = ap.parse_args(argv)

    types = [int(x) for x in args.types.split(",") if x.strip()]
    pages: list[int] = []
    for part in args.pages.split(","):
        if "-" in part:
            a, b = part.split("-", 1)
            pages.extend(range(int(a), int(b) + 1))
        elif part.strip():
            pages.append(int(part))
    done = load_done([p for p in args.resume.split(";") if p]) if args.resume else set()

    if not auth_login(DEFAULT_HOST, DEFAULT_PORT, USER, PWD):
        print("auth no reply")
        return 1
    s = GameSession(DEFAULT_HOST, DEFAULT_PORT, verbose=False).connect()
    out = {"types": {}, "captured_at": int(time.time()), "stopped": "done"}
    started = time.time()
    completed: set[tuple[int, int]] = set(done)
    try:
        if not login(s):
            print("game login failed")
            return 2
        for t in types:
            out["types"].setdefault(str(t), {})
            page_max = None
            for pg in pages:
                if (t, pg) in completed:
                    continue
                if time.time() - started > args.budget:
                    out["stopped"] = "budget"
                    print("budget reached at type %d page %d" % (t, pg))
                    raise StopIteration
                s.send(255, struct.pack(">i", t) + bytes([9, pg]))
                rec = s.wait_for(255, 1.8)
                if rec is None:
                    out["types"][str(t)][str(pg)] = {"error": "timeout"}
                    print("t%d p%d timeout" % (t, pg), flush=True)
                    continue
                parsed = parse_rank(rec["payload"])
                out["types"][str(t)][str(pg)] = parsed
                page_max = parsed.get("maxPage", page_max)
                completed.add((t, pg))
                rows = parsed.get("rows") or []
                print("t%-2d p%-2d max=%s n=%d" % (t, pg, parsed.get("maxPage"), len(rows)),
                      flush=True)
            out["types"][str(t)]["maxPage"] = page_max
    except StopIteration:
        pass
    finally:
        s.close()
        save(args.out, out)
    print("stopped:", out["stopped"], "elapsed %.1fs" % (time.time() - started))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
