# -*- coding: utf-8 -*-
"""探测原服 NPC 商店：Cmd75 列表里找轻功丹(100004)及银两价。

用法: python tools/_probe_npc_shop.py <npcId> [sceneId]
"""
from __future__ import annotations

import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move  # noqa: E402


def main() -> int:
    npc_id = int(sys.argv[1]) if len(sys.argv) > 1 else 704014
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    c.connect()
    print("at", c.cur_scene, c.cur_name, c.cur_pos, flush=True)
    # 走到 NPC 旁再开商店
    a = os.path.join(BASE, "work", "out", "live_maps_audit.json")
    import json
    audit = json.load(open(a, encoding="utf-8"))["scenes"]
    npc = None
    for sc in audit.values():
        for n in sc.get("npcs") or []:
            if int(n["id"]) == npc_id:
                npc = dict(n)
                npc["_scene"] = int(sc.get("sceneId") or 0)
    if npc:
        if npc["_scene"] and c.cur_scene != npc["_scene"]:
            c.save = lambda: None
            ok, _ = c.navigate_to(npc["_scene"], set())
            print("nav", ok, "->", c.cur_scene, c.cur_name, flush=True)
            if not ok:
                c.s.close()
                return 1
        sx, sy = c.cur_pos
        tx, ty = int(npc["x"]), int(npc["y"])
        n = max(1, (abs(tx - sx) + abs(ty - sy)) // 120)
        for k in range(1, n + 1):
            c.s.send(133, encode_move(sx + (tx - sx) * k // n, sy + (ty - sy) * k // n))
            c.s.pump(0.08)
        c.s.pump(0.6)
    # 原服商店要先打开 NPC 菜单，服务端才记录当前交谈对象
    c.s.backlog.clear()
    c.s.send(120, struct.pack(">i", npc_id))
    fr = c.s.pump(2.0)
    got = [f for f in fr if f["cmd"] == 120]
    print("cmd120", (got[0]["payload"][:24].hex() if got else "none"), flush=True)

    for label, payload in (("342-i32", struct.pack(">i", npc_id)),
                           ("342-i32-u8", struct.pack(">i", npc_id) + bytes([0]))):
        c.s.backlog.clear()
        c.s.send(342, payload)
        rec = c.s.wait_for(342, 6)
        if not rec:
            print(label, "no reply", flush=True)
            continue
        raw = rec["payload"]
        print(label, "len", len(raw), "head", raw[:64].hex(), flush=True)
        print("  has 100004:", b"\x00\x01\x86\xa4" in raw, flush=True)

    for label, payload in (("with-u8", struct.pack(">i", npc_id) + bytes([0])),
                           ("i32-only", struct.pack(">i", npc_id))):
        c.s.backlog.clear()
        c.s.send(75, payload)
        rec = c.s.wait_for(75, 6)
        if not rec:
            print(label, "no reply", flush=True)
            continue
        raw = rec["payload"]
        print(label, "len", len(raw), "head", raw[:48].hex(), flush=True)
        print("  has 100004:", b"\x00\x01\x86\xa4" in raw, flush=True)
        idx = raw.find(b"\x00\x01\x86\xa4")
        if idx >= 0:
            print("  ctx", raw[max(0, idx - 12):idx + 60].hex(), flush=True)
    c.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
