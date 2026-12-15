# -*- coding: utf-8 -*-
"""第七轮混合探测：饰品类装备模板(cmd43) + 高分角色资料(cmd54) + 宠物技能效果(cmd601)。

一次连接内跑完，控制在会话锁 75s 以内。原始回包与解析都落盘。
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
    CHANNEL, DEFAULT_HOST, DEFAULT_PORT, GameSession, auth_login, save, sstr,
)
from _probe_role_info import parse_profile  # noqa: E402
from _collect_equip_table import parse_detail  # noqa: E402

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
    time.sleep(1.2)
    s.pump(1.5)
    return True


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--out", default="round7_probe.json")
    ap.add_argument("--equip-ids", default="")
    ap.add_argument("--types", default="0,6")
    ap.add_argument("--role-ids", default="")
    ap.add_argument("--pet-skills", default="")
    ap.add_argument("--wait", type=float, default=1.5)
    ap.add_argument("--gap", type=float, default=0.18)
    args = ap.parse_args(argv)

    equip_ids = [int(x) for x in args.equip_ids.split(",") if x.strip()]
    types = [int(x) for x in args.types.split(",") if x.strip()]
    role_ids = [int(x) for x in args.role_ids.split(",") if x.strip()]
    pet_skills = []
    for part in args.pet_skills.split(","):
        if part.strip():
            rid, sid = part.split(":")
            pet_skills.append((int(rid), int(sid)))
    print("equip", len(equip_ids), "x types", types, "roles", len(role_ids),
          "petSkills", pet_skills)

    if not auth_login(args.host, args.port, USER, PWD):
        print("auth no reply")
        return 1
    s = GameSession(args.host, args.port, verbose=False).connect()
    out = {"equip": [], "roles": [], "petSkills": [], "captured_at": int(time.time())}
    req = 5000
    t0 = time.time()
    try:
        if not login(s):
            print("game login failed")
            return 2
        print("[%5.1fs] in game" % (time.time() - t0), flush=True)

        for gid in equip_ids:
            for tp in types:
                s.send(43, bytes([4, tp]) + struct.pack(">i", gid))
                rec = s.wait_for(43, args.wait)
                item = {"id": gid, "type": tp}
                if not rec or len(rec["payload"]) <= 1:
                    item["empty"] = True
                else:
                    item["len"] = len(rec["payload"])
                    item["hex"] = rec["payload"].hex()
                    try:
                        item["parsed"] = parse_detail(rec["payload"].hex())
                    except Exception as exc:  # noqa: BLE001
                        item["parseError"] = repr(exc)
                out["equip"].append(item)
                print("  equip %d t%d len=%s %s" % (
                    gid, tp, item.get("len"),
                    (item.get("parsed") or {}).get("texts", [])[:3]), flush=True)
                time.sleep(args.gap)

        for rid in role_ids:
            req += 1
            s.send(54, struct.pack(">iiB", rid, req, 5))
            rec = s.wait_for(54, args.wait)
            item = {"roleId": rid, "requestId": req}
            if not rec:
                item["error"] = "timeout"
            else:
                item["len"] = len(rec["payload"])
                item["hex"] = rec["payload"].hex()
                try:
                    item["parsed"] = parse_profile(rec["payload"])
                except Exception as exc:  # noqa: BLE001
                    item["parseError"] = repr(exc)
            p = item.get("parsed") or {}
            print("  role %d status=%s len=%s grade=%s" % (
                rid, p.get("status"), item.get("len"), p.get("grade")), flush=True)
            out["roles"].append(item)
            time.sleep(args.gap)

        for rid, sid in pet_skills:
            s.send(601, struct.pack(">ih", rid, sid))
            rec = s.wait_for(601, args.wait)
            item = {"roleId": rid, "skillId": sid}
            if not rec:
                item["error"] = "timeout"
            else:
                item["len"] = len(rec["payload"])
                item["hex"] = rec["payload"].hex()
                item["text"] = rec["payload"][1:].decode("utf-8", "replace")
            print("  petSkill %d/%d %s" % (rid, sid, item.get("text")), flush=True)
            out["petSkills"].append(item)
            time.sleep(args.gap)

        save(os.path.basename(args.out), out)
        print("saved", args.out, "elapsed %.1fs" % (time.time() - t0))
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
