# -*- coding: utf-8 -*-
"""R99: 在原服逐环拉取新手引导任务链（只接/交引导任务，不刷怪）。

流程：登录 -> 看碧桃菜单 -> 接 883000 -> 读正文(cmd126) -> 交谈(cmd73)
      -> 交付(cmd123) -> 再看碧桃菜单与任务列表，记录下一环。
"""
from __future__ import annotations

import json
import os
import struct
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from zjh_game_client import (  # noqa: E402
    CHANNEL, GameSession, R, auth_login, sstr,
)

HOST = "pay.zjh.open91.cc.cd"
PORT = 29001
USER, PWD, ACC, ROLE = "tongtong", "guo200173", 1131608296, 1131608296
NPC_BITAO = 701001
OUT = "work/out/zjh_live/quest_chain_r99.json"


def text_of(raw: bytes) -> str:
    for enc in ("utf-8", "gbk"):
        try:
            return raw.decode(enc)
        except UnicodeDecodeError:
            continue
    return raw.decode("utf-8", "replace")


def parse_detail(p: bytes) -> dict:
    r = R(p)
    out = {"flag": r.u8()}
    if out["flag"] == 0:
        out["id"] = r.i32()
        out["star"] = r.u8()
        out["tag"] = text_of(r.s())
        out["rewardCount"] = r.u8()
        out["rest_hex"] = r.rest_hex()
    return out


def parse_npc(p: bytes) -> dict:
    r = R(p)
    out = {}
    try:
        out["dialog"] = text_of(r.s())
        out["pad"] = r.u8()
        out["count"] = r.u8()
        groups = []
        for gi in range(out["count"]):
            g = {"group": r.u8(), "quests": []}
            n = r.u8()
            for _ in range(n):
                g["quests"].append({"id": r.i32(), "name": text_of(r.s()), "zhuXian": r.u8()})
            groups.append(g)
        out["groups"] = groups
    except Exception as exc:
        out["parse_error"] = repr(exc)
        out["hex"] = p.hex()
    return out


def main() -> int:
    print("auth:", auth_login(HOST, PORT, USER, PWD).hex()[:40])
    s = GameSession(HOST, PORT, verbose=False).connect()
    rec = {"npc": [], "details": [], "lists": [], "acks": []}
    try:
        s.pump(1.0)
        p = struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL) \
            + struct.pack(">i", ACC) + sstr(PWD)
        s.send(277, p)
        time.sleep(2.0)
        s.send(20)
        time.sleep(1.0)
        s.send(6, bytes([1, 9, 0, 0x61]) + sstr(CHANNEL)
               + struct.pack(">i", ACC) + sstr(PWD) + struct.pack(">i", ROLE))
        time.sleep(2.5)
        s.send(10)
        s.pump(5)

        def npc_menu(tag):
            s.backlog.clear()
            s.send(120, struct.pack(">i", NPC_BITAO))
            m = s.wait_for(120, 5)
            d = parse_npc(m["payload"]) if m else {"error": "timeout"}
            d["tag"] = tag
            rec["npc"].append(d)
            print(f"[npc:{tag}]", json.dumps(d, ensure_ascii=False)[:600])
            return d

        def quest_list(tag):
            s.backlog.clear()
            s.send(125)
            m = s.wait_for(125, 5)
            d = {"tag": tag, "hex": m["payload"].hex() if m else ""}
            rec["lists"].append(d)
            print(f"[list:{tag}]", d["hex"][:400])
            return d

        npc_menu("before")
        quest_list("before")

        s.backlog.clear()
        s.send(122, struct.pack(">i", 883000))
        m = s.wait_for(122, 6)
        ack = {"step": "accept 883000", "len": len(m["payload"]) if m else 0,
               "hex": m["payload"].hex() if m else "", "text": text_of(m["payload"]) if m else ""}
        rec["acks"].append(ack)
        print("[accept]", ack["len"], ack["text"][:120])

        s.backlog.clear()
        s.send(126, struct.pack(">i", 883000))
        m = s.wait_for(126, 5)
        d = parse_detail(m["payload"]) if m else {"error": "timeout"}
        d["questId"] = 883000
        rec["details"].append(d)
        print("[detail 883000]", json.dumps(d, ensure_ascii=False)[:800])

        s.send(73, struct.pack(">i", NPC_BITAO))
        time.sleep(0.8)
        s.pump(0.8)

        s.backlog.clear()
        s.send(123, struct.pack(">i", NPC_BITAO) + struct.pack(">i", 883000) + b"\x00")
        m = s.wait_for(123, 6)
        ack = {"step": "deliver 883000", "len": len(m["payload"]) if m else 0,
               "hex": m["payload"].hex() if m else "", "text": text_of(m["payload"]) if m else ""}
        rec["acks"].append(ack)
        print("[deliver]", ack["len"], ack["hex"][:100])

        npc_menu("after")
        quest_list("after")

        with open(OUT, "w", encoding="utf-8") as fh:
            json.dump(rec, fh, ensure_ascii=False, indent=2)
        print("saved", OUT)
    finally:
        s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
