# -*- coding: utf-8 -*-
"""走到 NPC 身边再接任务，取 Cmd126 正文后放弃。

用法: python tools/_probe_quest_detail_near.py <scene> <npcId> <x> <y> <questId> [questId ...]
"""
from __future__ import annotations

import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move  # noqa: E402
from zjh_game_client import R, parse_quest_list  # noqa: E402


def main() -> int:
    scene = int(sys.argv[1])
    npc_id = int(sys.argv[2])
    tx, ty = int(sys.argv[3]), int(sys.argv[4])
    qids = [int(a) for a in sys.argv[5:]]

    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    c.connect()
    print("at", c.cur_scene, c.cur_name, c.cur_pos, flush=True)
    if c.cur_scene != scene:
        c.save = lambda: None
        ok, _ = c.navigate_to(scene, set())
        print("nav", ok, "->", c.cur_scene, c.cur_name, c.cur_pos, flush=True)
        if not ok:
            c.s.close()
            return 1
    sx, sy = c.cur_pos
    n = max(1, (abs(tx - sx) + abs(ty - sy)) // 120)
    for k in range(1, n + 1):
        c.s.send(133, encode_move(sx + (tx - sx) * k // n, sy + (ty - sy) * k // n))
        c.s.pump(0.08)
    c.cur_pos = (tx, ty)
    c.s.pump(0.8)

    # 打开 NPC 菜单确认就在旁边
    c.s.backlog.clear()
    c.s.send(120, struct.pack(">i", npc_id))
    fr = c.s.pump(2.0)
    got = [f for f in fr if f["cmd"] == 120]
    print("menu", "ok" if got else "no", (got[0]["payload"][:24].hex() if got else ""), flush=True)

    for qid in qids:
        c.s.backlog.clear()
        c.s.send(122, struct.pack(">i", qid))
        ack = c.s.wait_for(122, 5)
        print(f"[{qid}] accept", ack["payload"].hex()[:40] if ack else "timeout", flush=True)
        c.s.pump(1.2)

        c.s.backlog.clear()
        c.s.send(125)
        rec = c.s.wait_for(125, 5)
        ql = parse_quest_list(rec["payload"]) if rec else None
        print(f"[{qid}] list", str(ql)[:300], flush=True)

        c.s.backlog.clear()
        c.s.send(126, struct.pack(">i", qid))
        rec = c.s.wait_for(126, 5)
        if rec:
            r = R(rec["payload"])
            flag = r.u8()
            print(f"[{qid}] detail flag={flag} len={len(rec['payload'])}", flush=True)
            if flag == 0:
                print("  id", r.i32(), "star", r.u8())
                print("  text", r.s()[:800])
                rc = r.u8()
                for _ in range(rc):
                    print("  reward", r.u8(), r.i32())
        else:
            print(f"[{qid}] detail timeout", flush=True)

        c.s.backlog.clear()
        c.s.send(124, struct.pack(">i", qid) + b"\x4f")
        c.s.wait_for(124, 4)
        c.s.pump(1.0)
    c.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
