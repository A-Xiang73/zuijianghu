# -*- coding: utf-8 -*-
"""对 npc_quests_all.json 里出现的任务逐个取正文：Cmd122 接取 -> Cmd126 读 -> Cmd124 放弃。

用法:
    python tools/_collect_quest_detail.py [--limit N] [--gap 0.6]
输出 work/out/quest_details_live.json  {questId: {name, scene, npc, text, rewards, star}}
已采过的 id 默认跳过。
"""
from __future__ import annotations

import json
import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler  # noqa: E402
from zjh_game_client import R  # noqa: E402

SRC = os.path.join(BASE, "work", "out", "npc_quests_all.json")
OUT = os.path.join(BASE, "work", "out", "quest_details_live.json")


def parse_detail(payload: bytes) -> dict:
    r = R(payload)
    flag = r.u8()
    if flag != 0:
        return {"flag": flag}
    qid = r.i32()
    star = r.u8()
    text = r.s()
    n = r.u8()
    rewards = []
    for _ in range(n):
        t = r.u8()
        v = r.i32()
        rewards.append({"type": t, "value": v})
    return {"flag": 0, "questId": qid, "star": star, "text": text,
            "rewards": rewards, "rest": r.rest_hex()}


def main() -> int:
    limit = 0
    gap = 0.6
    argv = sys.argv[1:]
    for i, a in enumerate(argv):
        if a == "--limit":
            limit = int(argv[i + 1])
        elif a == "--gap":
            gap = float(argv[i + 1])

    menus = json.load(open(SRC, encoding="utf-8"))
    done = {}
    if os.path.exists(OUT):
        try:
            done = json.load(open(OUT, encoding="utf-8"))
        except Exception:
            done = {}

    todo: dict[int, dict] = {}
    for v in menus.values():
        menu = v.get("menu") or {}
        for g in menu.get("groups") or []:
            for q in g.get("quests") or []:
                qid = int(q.get("id") or 0)
                name = str(q.get("name") or "")
                if qid <= 1000 or str(qid) in done or qid in todo:
                    continue
                if "兑换" in name:
                    continue
                todo[qid] = {"name": name, "scene": v.get("scene"), "npc": v.get("name")}

    ids = sorted(todo)
    if limit:
        ids = ids[:limit]
    print(f"todo quest ids={len(ids)} (already={len(done)})", flush=True)
    if not ids:
        return 0

    def new_conn() -> LiveCrawler:
        cc = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
        cc.connect()
        return cc

    c = new_conn()
    print("at", c.cur_scene, flush=True)
    t0 = time.time()
    for qid in ids:
        if time.time() - t0 > 240:
            c.s.close()
            time.sleep(2.0)
            c = new_conn()
            t0 = time.time()
        c.s.backlog.clear()
        c.s.send(122, struct.pack(">i", qid))
        ack = c.s.wait_for(122, 4)
        if not ack or len(ack["payload"]) < 10:
            done[str(qid)] = dict(todo[qid], accepted=False,
                                  ack=(ack["payload"][:80].decode("utf-8", "ignore") if ack else "timeout"))
            print(f"{qid} accept FAIL", flush=True)
            time.sleep(gap)
            continue
        c.s.backlog.clear()
        c.s.send(126, struct.pack(">i", qid))
        rec = c.s.wait_for(126, 4)
        detail = parse_detail(rec["payload"]) if rec else {"flag": -1}
        done[str(qid)] = dict(todo[qid], accepted=True, detail=detail)
        print(f"{qid} {(detail.get('text') or '')[:36]!r} rw={len(detail.get('rewards') or [])}", flush=True)
        c.s.backlog.clear()
        c.s.send(124, struct.pack(">i", qid) + b"\x4f")
        c.s.wait_for(124, 3)
        json.dump(done, open(OUT, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
        time.sleep(gap)

    json.dump(done, open(OUT, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    print(f"saved {OUT} n={len(done)}", flush=True)
    c.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
