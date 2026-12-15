#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""探针：连接原服，解析当前场景的 Cmd 32/10/9/132，测试移动(133)与传送门(45)。"""

from __future__ import annotations

import json
import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from zjh_game_client import (
    CHANNEL,
    DEFAULT_HOST,
    DEFAULT_PORT,
    GameSession,
    R,
    auth_login,
    sstr,
)


def parse_cmd32(payload: bytes) -> dict:
    r = R(payload)
    is_new = r.u8()
    scene_id = r.i16()
    name = r.s()
    color_idx = r.u8()
    tips = r.s()
    return {
        "isNew": is_new,
        "sceneId": scene_id,
        "name": name,
        "colorIdx": color_idx,
        "tips": tips,
    }


def parse_cmd10(payload: bytes) -> dict:
    r = R(payload)
    ok = r.u8()
    is_dead = r.u8()
    death_title = ""
    if is_dead:
        has_title = r.u8()
        if has_title:
            death_title = r.s()
    x = r.i16()
    y = r.i16()
    return {"ok": ok, "isDead": is_dead, "deathTitle": death_title, "x": x, "y": y}


def parse_cmd9(payload: bytes) -> dict:
    r = R(payload)
    op = r.u8()
    cnt = r.u8()
    items = []
    for _ in range(cnt):
        sid = r.i32()
        name = r.s()
        x = r.i16()
        y = r.i16()
        fc = r.u8()
        flags = list(r.take(fc)) if fc > 0 else []
        qual = r.u8() if r.left() > 0 else 0
        items.append({"id": sid, "name": name, "x": x, "y": y, "flags": flags, "quality": qual})
    return {"op": op, "count": cnt, "items": items, "left": r.left()}


def parse_cmd132(payload: bytes) -> dict:
    r = R(payload)
    sprite_id = r.i32()
    sprite_type = r.u8()
    appear_effect = r.u8()
    action = r.u8()
    out = {
        "id": sprite_id,
        "spriteType": sprite_type,
        "appearEffect": appear_effect,
        "action": action,
    }
    if action != 0:
        return out
    out["x"] = r.i16()
    out["y"] = r.i16()
    out["autoControlType"] = r.u8()
    out["state"] = r.u8()
    if sprite_type == 2:
        # NPC or Monster
        out["canSelect"] = r.u8()
        out["canHit"] = r.u8()
        out["relationState"] = r.u8()
        out["hp"] = r.i32()
        out["maxHp"] = r.i32()
        out["mp"] = r.i32()
        out["maxMp"] = r.i32()
        out["name"] = r.s()
        out["unused"] = r.u8()
        fc = r.u8()
        out["flags"] = list(r.take(fc)) if fc > 0 else []
        out["isTriggerEvent"] = r.u8()
        out["speed"] = r.u8()
        out["grade"] = r.u8()
        out["objId"] = r.i16()
        img_cnt = r.u8()
        out["imgs"] = [r.i16() for _ in range(img_cnt)]
        out["actType"] = r.u8()
        out["actionId"] = r.u8()
        out["dir"] = r.u8()
        out["left"] = r.left()
    return out


def parse_role_list(payload: bytes) -> list[dict]:
    r = R(payload)
    try:
        cnt = r.u8()
        roles = []
        for _ in range(cnt):
            rid = r.i32()
            name = r.s()
            roles.append({"roleId": rid, "name": name})
            # 后续字段不定，暂只取第一个
            break
        return roles
    except Exception:
        return []


def main() -> int:
    user = "tongtong"
    pwd = "guo200173"
    account_id = 1131608296
    role_id = 1131608296

    print("[1] auth_login")
    auth = auth_login(DEFAULT_HOST, DEFAULT_PORT, user, pwd)
    if not auth:
        print("auth_login failed")
        return 1
    print("auth ok, len=%d" % len(auth))

    s = GameSession(DEFAULT_HOST, DEFAULT_PORT, verbose=False).connect()
    try:
        p277 = (
            struct.pack(">h", -1)
            + bytes([1, 9, 0, 64])
            + sstr(CHANNEL)
            + struct.pack(">i", account_id)
            + sstr(pwd)
        )
        s.send(277, p277)
        rec = s.wait_for(277, 10)
        if not rec or rec["payload"][:1] != b"\x01":
            print("277 failed:", rec["payload"].hex() if rec else "timeout")
            return 2

        s.send(20)
        rec20 = s.wait_for(20, 8)
        print("cmd20 len:", len(rec20["payload"]) if rec20 else None)

        p6 = (
            bytes([1, 9, 0, 0x61])
            + sstr(CHANNEL)
            + struct.pack(">i", account_id)
            + sstr(pwd)
            + struct.pack(">i", role_id)
        )
        s.send(6, p6)
        init = s.pump(3.0)
        s.send(10)
        ready = s.pump(3.0)
        all_frames = init + ready

        scene_info = None
        pos_info = None
        cmd9_list = []
        sprites = {}

        for f in all_frames:
            cmd = f.get("cmd")
            pl = f["payload"]
            if cmd == 32:
                try:
                    scene_info = parse_cmd32(pl)
                except Exception as e:
                    print("cmd32 err:", e)
            elif cmd == 10:
                try:
                    pos_info = parse_cmd10(pl)
                except Exception as e:
                    print("cmd10 err:", e)
            elif cmd == 9:
                try:
                    cmd9_list.append(parse_cmd9(pl))
                except Exception as e:
                    print("cmd9 err:", e, pl.hex()[:120])
            elif cmd == 132:
                try:
                    sp = parse_cmd132(pl)
                    if sp.get("spriteType") == 2 and sp.get("action") == 0:
                        sprites[sp["id"]] = sp
                except Exception as e:
                    print("cmd132 err:", e, pl.hex()[:120])

        print("Scene:", scene_info)
        print("Pos:", pos_info)
        print("Cmd9 batches:", len(cmd9_list))
        for b in cmd9_list:
            print("  cmd9 op=%s count=%s left=%s" % (b["op"], b["count"], b["left"]))
            for it in b["items"]:
                print("   ", it)
        npcs = [v for v in sprites.values() if v.get("canHit") == 0]
        mons = [v for v in sprites.values() if v.get("canHit") == 1]
        print("Cmd132 NPCs (%d):" % len(npcs))
        for v in npcs:
            print("  NPC id=%d name=%s pos=(%d,%d) obj=%d imgs=%s grade=%d flags=%s" % (
                v["id"], v["name"], v["x"], v["y"], v["objId"], v["imgs"], v["grade"], v["flags"]
            ))
        print("Cmd132 Monsters (%d):" % len(mons))
        for v in mons:
            print("  MON id=%d name=%s pos=(%d,%d) obj=%d imgs=%s grade=%d hp=%d/%d spd=%d" % (
                v["id"], v["name"], v["x"], v["y"], v["objId"], v["imgs"], v["grade"], v["hp"], v["maxHp"], v["speed"]
            ))

        # 测试：如果当前在 1001，尝试传送到 1002 (area=0)；如果在 1002，看传送点
        if scene_info and scene_info["sceneId"] == 1001:
            print("\n[test] try Cmd 45 area=0 (1001 -> 1002)")
            s.send(45, bytes([0]))
            tr = s.pump(2.5)
            print("after 45 cmds:", [(f["cmd"], len(f["payload"])) for f in tr])
            for f in tr:
                if f["cmd"] == 45:
                    print("  cmd45 resp:", f["payload"].hex())
                elif f["cmd"] == 32:
                    print("  cmd32 new scene:", parse_cmd32(f["payload"]))
                    s.send(10)
                    tr2 = s.pump(2.5)
                    sp2 = {}
                    for f2 in tr2:
                        if f2["cmd"] == 132:
                            try:
                                sp = parse_cmd132(f2["payload"])
                                if sp.get("spriteType") == 2 and sp.get("action") == 0:
                                    sp2[sp["id"]] = sp
                            except Exception:
                                pass
                        elif f2["cmd"] == 9:
                            try:
                                print("  new cmd9:", parse_cmd9(f2["payload"]))
                            except Exception:
                                pass
                    print("  new scene sprites:", len(sp2))
                    for v in list(sp2.values())[:15]:
                        print("   ", v["canHit"], v["name"], v["x"], v["y"], v["objId"], v["imgs"], v["grade"])
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
