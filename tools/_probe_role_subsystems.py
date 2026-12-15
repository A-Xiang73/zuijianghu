# -*- coding: utf-8 -*-
"""对高等级角色抓取高级子系统数据：命格(643)/宠物(514)/宠物技能(594)/坐骑(668)。

643 请求 = i32 roleId            回 = bool ok | 15 x (bool has | RoleFate(id,name,icon,lv,canUse,bind,num,subType,curexp,levelneedexp,veilivalue))
594 请求 = i32 roleId            回 = u8 cnt | cnt x (i32 skillId | i16 icon | str name | u8 curLv | u8 maxLv)
514 请求 = i32 roleId            回 = bool ok | PetManager.readPetInfo(...)  -> 只留原始 hex
668 请求 = i32 roleId | i32 horseId(0)  回 = bool ok | u8 n x Icon | u8 m x string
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


def parse_fate(payload: bytes) -> dict:
    r = R(payload)
    out = {"ok": r.u8()}
    if out["ok"] != 1:
        out["msg"] = r.s()
        return out
    slots = []
    for i in range(15):
        if r.u8():
            g = {}
            g["type"] = r.u8()
            g["id"] = r.i32()
            g["name"] = r.s()
            g["iconId"] = r.i16()
            g["limitUseLevel"] = r.u8()
            flags = r.u8()
            g["canUse"] = flags
            fl2 = r.u8()
            g["binded"] = bool(fl2 & 1)
            g["limitTime"] = bool((fl2 >> 1) & 1)
            g["color"] = (fl2 >> 4) & 15
            g["num"] = r.u8()
            g["subType0"] = r.u8()
            g["curexp"] = r.i32()
            g["levelneedexp"] = r.i32()
            g["veilivalue"] = r.i32()
            g["slot"] = i
            slots.append(g)
    out["slots"] = slots
    out["tail"] = r.rest_hex()
    return out


def parse_pet_skill(payload: bytes) -> dict:
    r = R(payload)
    n = r.u8()
    if n == 0 or n > 100:
        return {"ok": False, "n": n, "msg": r.s(), "tail": r.rest_hex()}
    out = {"ok": True, "skills": []}
    try:
        for _ in range(n):
            out["skills"].append({
                "skillId": r.i32(), "iconId": r.i16(), "name": r.s(),
                "curLevel": r.u8(), "maxLevel": r.u8()})
    except ValueError:
        out["parseError"] = True
    out["tail"] = r.rest_hex()
    return out


def parse_pet(payload: bytes) -> dict:
    """514 回包：bool ok | PetManager.readPetInfo 前段（属性表之前）。"""
    r = R(payload)
    out = {"ok": r.u8()}
    if out["ok"] != 1:
        out["msg"] = r.s()
        return out
    out["objectId"] = r.i16()
    n = r.u8()
    out["imageIds"] = [r.i16() for _ in range(n)]
    out["proto"] = r.s()
    out["nick"] = r.s()
    out["sex"] = r.u8()
    out["level"] = r.u8()
    out["kind"] = r.i32()
    out["quality"] = r.s()
    out["growth"] = r.i32()
    out["understanding"] = r.u8()
    out["happiness"] = r.u8()
    out["exp"] = r.i32()
    out["expMax"] = r.i32()
    out["hp"] = r.i32()
    out["hpMax"] = r.i32()
    out["attrRawLen"] = r.left()
    out["attrRawHex"] = r.rest_hex()
    return out


def parse_horse(payload: bytes) -> dict:
    r = R(payload)
    out = {"ok": r.u8()}
    if out["ok"] != 1:
        out["msg"] = r.s()
        return out
    n = r.u8()
    out["icons"] = []
    for _ in range(n):
        # Icon.read: 结构未知，先记录 hex 切片
        out["icons"].append({"note": "icon"})
    out["raw"] = payload.hex()
    return out


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--out", default="role_subsystems.json")
    ap.add_argument("--ids", default="483725939,1927742857,1261358195")
    ap.add_argument("--cmds", default="643,594,514,668")
    ap.add_argument("--wait", type=float, default=1.6)
    args = ap.parse_args(argv)
    ids = [int(x) for x in args.ids.split(",") if x.strip()]
    cmds = [int(x) for x in args.cmds.split(",") if x.strip()]
    print("ids", ids, "cmds", cmds)

    if not auth_login(args.host, args.port, USER, PWD):
        print("auth no reply")
        return 1
    s = GameSession(args.host, args.port, verbose=False).connect()
    out = {"results": []}
    try:
        if not login(s):
            print("game login failed")
            return 2
        print("entered game", flush=True)
        for rid in ids:
            for cmd in cmds:
                if cmd == 668:
                    payload = struct.pack(">ii", rid, 0)
                elif cmd == 601:
                    payload = struct.pack(">ih", rid, 0)
                else:
                    payload = struct.pack(">i", rid)
                s.send(cmd, payload)
                rec = s.wait_for(cmd, args.wait)
                item = {"roleId": rid, "cmd": cmd}
                if not rec:
                    item["error"] = "timeout"
                    print("  %d cmd%d timeout" % (rid, cmd), flush=True)
                else:
                    item["len"] = len(rec["payload"])
                    item["hex"] = rec["payload"].hex()
                    try:
                        if cmd == 643:
                            item["parsed"] = parse_fate(rec["payload"])
                        elif cmd == 594:
                            item["parsed"] = parse_pet_skill(rec["payload"])
                        elif cmd == 514:
                            item["parsed"] = parse_pet(rec["payload"])
                        elif cmd == 668:
                            item["parsed"] = parse_horse(rec["payload"])
                    except (ValueError, struct.error) as exc:
                        item["parseError"] = str(exc)
                    p = item.get("parsed") or {}
                    print("  %d cmd%d len=%d %s" % (
                        rid, cmd, len(rec["payload"]),
                        json.dumps(p, ensure_ascii=False)[:160]), flush=True)
                out["results"].append(item)
                time.sleep(0.25)
        save(os.path.basename(args.out), out)
        print("saved", args.out)
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
