#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""_probe_role_create.py —— cmd18 取建号模板，cmd16 建角色（用于采集其它门派技能表）。

不带 --create 时只读：解析 cmd18 的职业/发型/脸型模板，不发写操作。

用法：
    python tools/_probe_role_create.py
    python tools/_probe_role_create.py --create 采集号甲 --job 1
"""

from __future__ import annotations

import argparse
import json
import struct
import sys
import time

sys.path.insert(0, __import__("os").path.dirname(__import__("os").path.abspath(__file__)))

from zjh_game_client import (  # noqa: E402
    R, CHANNEL, DEFAULT_HOST, DEFAULT_PORT, MAGIC, GameSession,
    _recv_exact, auth_login, save, sstr,
)


class BigSession(GameSession):
    """cmd18 模板帧可能超过 8KB，原 recv_frame 会丢弃；这里放宽到 60000。"""

    def recv_frame(self, timeout=1.0):
        self.sock.settimeout(timeout)
        pre = b""
        while True:
            try:
                c = self.sock.recv(1)
            except Exception:
                return None
            if not c:
                return None
            pre += c
            if len(pre) > 8192:
                pre = pre[-2:]
            if len(pre) >= 2 and pre[-2:] == MAGIC:
                break
        head = _recv_exact(self.sock, 2)
        if head is None:
            return None
        (length,) = struct.unpack(">H", head)
        if length < 4 or length > 60000:
            return None
        body = _recv_exact(self.sock, length - 2)
        if body is None:
            return None
        if body[0] == 0xFD:
            cmd = struct.unpack(">H", body[2:4])[0]
            rec = {"server": body[1], "cmd": cmd, "payload": body[4:],
                   "raw": MAGIC + head + body}
        else:
            cmd = struct.unpack(">H", body[0:2])[0]
            rec = {"server": None, "cmd": cmd, "payload": body[2:],
                   "raw": MAGIC + head + body}
        self.rx.append(rec)
        print("  <- cmd %-4d payload %4d  %s" % (rec["cmd"], len(rec["payload"]),
                                                 rec["payload"][:20].hex()))
        return rec


def parse_anim(r):
    return {"objectDataId": r.i16(), "objectIndex": r.u8(),
            "images": [r.i16() for _ in range(r.u8())]}


def parse_role_original(payload: bytes):
    r = R(payload)
    out = {"ok": r.u8()}
    if out["ok"] != 1:
        return out
    jobs = r.u8()
    out["jobCount"] = jobs
    out["jobs"] = []
    for j in range(jobs):
        entry = {"job": j, "supportChangeImage": bool(r.u8()), "models": []}
        for sex in range(2):
            entry["models"].append(parse_anim(r))
        out["jobs"].append(entry)
    out["defaultOccupationIndex"] = r.u8()

    def hair_face(label):
        n = r.u8()
        items = []
        for _ in range(n):
            items.append({"dataId": r.i16(), "imageId": r.i16(), "name": r.s()})
        return {"label": label, "count": n, "items": items}

    out["maleHair"] = hair_face("maleHair")
    out["femaleHair"] = hair_face("femaleHair")
    out["maleFace"] = hair_face("maleFace")
    out["femaleFace"] = hair_face("femaleFace")
    out["defaultName"] = r.s()
    out["left"] = r.left()
    return out


def parse_role_info(r):
    info = {"roleId": r.i32(), "mapName": r.s(), "name": r.s(),
            "job": r.u8(), "sex": r.u8(), "grade": r.i16(),
            "supportChangeImage": bool(r.u8())}
    info["anim"] = parse_anim(r)
    info["nameIllegal"] = bool(r.u8())
    return info


def parse_role_list(payload: bytes):
    r = R(payload)
    out = {"count": r.u8(), "roles": []}
    for _ in range(out["count"]):
        out["roles"].append(parse_role_info(r))
    out["left"] = r.left()
    return out


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--user", default="tongtong")
    ap.add_argument("--pass", dest="password", default="guo200173")
    ap.add_argument("--account-id", type=int, default=1131608296)
    ap.add_argument("--create", default=None, help="新角色名；给了才发 cmd16")
    ap.add_argument("--job", type=int, default=1, help="职业索引 0-5（0=1001 门派）")
    ap.add_argument("--gender", type=int, default=0)
    args = ap.parse_args(argv)

    auth = auth_login(args.host, args.port, args.user, args.password)
    if not auth:
        print("auth no reply")
        return 1
    s = BigSession(args.host, args.port).connect()
    try:
        s.send(277, struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
               + struct.pack(">i", args.account_id) + sstr(args.password))
        rec = s.wait_for(277, 8)
        if not (rec and rec["payload"][:1] == b"\x01"):
            print("277 failed")
            return 2

        print("[cmd20] 现有角色")
        s.send(20)
        rec = s.wait_for(20, 6)
        roles = None
        if rec:
            try:
                roles = parse_role_list(rec["payload"])
            except ValueError as e:
                roles = {"error": str(e), "hex": rec["payload"].hex()}
            print(" ", json.dumps(roles, ensure_ascii=False)[:400])

        print("[cmd18] 建号模板")
        s.send(18)
        rec = s.wait_for(18, 8)
        if rec is None:
            print("  timeout")
            return 3
        tpl = parse_role_original(rec["payload"])
        hx = rec["payload"].hex()
        print("  ok=%s jobs=%s defaultJob=%s defaultName=%s left=%s" % (
            tpl.get("ok"), tpl.get("jobCount"), tpl.get("defaultOccupationIndex"),
            tpl.get("defaultName"), tpl.get("left")))
        save("role_template.json", {"template": tpl, "hex": hx})

        if not args.create:
            return 0

        hair = tpl["maleHair"]["items"][0]["dataId"] if args.gender == 0 else tpl["femaleHair"]["items"][0]["dataId"]
        face = tpl["maleFace"]["items"][0]["dataId"] if args.gender == 0 else tpl["femaleFace"]["items"][0]["dataId"]
        print("[cmd16] 创建角色 name=%s job=%d gender=%d hair=%d face=%d" % (
            args.create, args.job, args.gender, hair, face))
        s.send(16, sstr(args.create) + bytes([args.job, args.gender])
               + struct.pack(">h", hair) + struct.pack(">h", face))
        rec = s.wait_for(17, 10)
        if rec is None:
            print("  cmd17 timeout")
            return 4
        print("  <-", rec["payload"][:40].hex())
        res = rec["payload"][0]
        out = {"result": res}
        if res == 1:
            r = R(rec["payload"][1:])
            out["role"] = parse_role_info(r)
            print("  建号成功 roleId=%s name=%s job=%s" % (
                out["role"]["roleId"], out["role"]["name"], out["role"]["job"]))
        else:
            print("  建号失败 result=%d" % res)
        save("role_create_result.json", {"payload": rec["payload"].hex(), "parsed": out})

        s.send(20)
        rec = s.wait_for(20, 6)
        if rec:
            save("role_list_after_create.json", {"hex": rec["payload"].hex()})
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
