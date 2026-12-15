# -*- coding: utf-8 -*-
"""cmd54 远程查看角色资料：拿高等级角色的属性/装备名/评分。

请求：i32 roleId | i32 requestId(非0) | u8 5
回包：u8 2 | i32 requestId | i32 roleId | u8 status(1 成功)
      成功正文见 RoleInfoView.processViewOtherPlayerMessage

先用自己 roleId 做阳性对照（末尾必须正好剩 4 字节才算解析正确）。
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

OCCUPATION = ["飘渺宫", "无花岛", "铁血门", "天魔教", "逍遥派", "轩辕社"]
SEX = ["男", "女"]
GOODS_TYPE = {0: "装备", 1: "药品", 2: "材料", 3: "任务", 4: "杂物",
              5: "命格", 6: "宠装", 7: "魂装"}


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


def read_goods(r: R) -> dict:
    """RoleGoods.newInstance(type) -> readDefault + readMore"""
    g = {}
    g["type"] = r.u8()
    g["typeName"] = GOODS_TYPE.get(g["type"], "?")
    g["id"] = r.i32()
    g["name"] = r.s()
    g["iconId"] = r.i16()
    g["limitUseLevel"] = r.u8()
    canuse = r.u8()
    g["jobCanUse"] = bool(canuse & 1)
    g["miscCanUse"] = bool((canuse >> 1) & 1)
    g["hatchMarked"] = bool((canuse >> 2) & 1)
    flags = r.u8()
    g["binded"] = bool(flags & 1)
    g["limitTime"] = bool((flags >> 1) & 1)
    g["color"] = (flags >> 4) & 15
    g["num"] = r.u8()
    g["subType0"] = r.u8()
    t = g["type"]
    if t == 0:                                   # RoleOutfit
        g["maxHoleNum"] = r.u8()
        g["holeNum"] = r.u8()
        g["upGrade"] = r.u8()
        n = r.u8()
        if n > 0:
            g["starType"] = [r.u8() for _ in range(n)]
        g["gearScore"] = r.i32()
        g["breakage"] = r.u8()
        g["imageId"] = r.i16()
    elif t == 5:                                 # RoleFate
        g["curexp"] = r.i32()
        g["levelneedexp"] = r.i32()
        g["veilivalue"] = r.i32()
    elif t == 4:                                 # RoleMisc
        g["skillOn"] = r.u8()
        if g["skillOn"]:
            g["skillIconId"] = r.i16()
        if r.u8():
            n = r.u8()
            if n > 0:
                g["posList"] = [r.u8() for _ in range(n)]
    elif t == 3:                                 # RoleQuestGood
        g["questId"] = r.i32()
    return g


def parse_profile(payload: bytes) -> dict:
    r = R(payload)
    out: dict = {}
    out["kind"] = r.u8()
    out["requestId"] = r.i32()
    out["roleId"] = r.i32()
    out["status"] = r.u8()
    if out["status"] != 1:
        out["tailHex"] = r.rest_hex()
        return out
    sex = r.u8()
    out["sex"] = SEX[sex] if sex < len(SEX) else sex
    job = r.u8()
    out["job"] = OCCUPATION[job] if job < 6 else job
    out["grade"] = r.i16()
    out["title"] = r.s()
    out["redName"] = r.i16()
    out["family"] = r.s()
    out["familyJob"] = r.s()
    out["gang"] = r.s()
    out["gangJob"] = r.s()
    out["evilText"] = r.s()
    out["spouse"] = r.s()
    out["innerDamage"] = r.i32()
    out["outerAtkMin"] = r.i32()
    out["outerAtkMax"] = r.i32()
    out["powerValue"] = r.i64()
    out["yuanqi"] = r.i32()
    out["secretBook"] = r.s()
    outfits = []
    for slot in range(21):
        if r.u8() == 1:
            r.u8()                                # 固定 1 字节前缀
            g = read_goods(r)
            g["slot"] = slot
            outfits.append(g)
    out["outfits"] = outfits
    out["fitObject"] = r.i16()
    out["outlineFlag"] = r.u8()
    n = r.u8()
    out["images"] = [r.i16() for _ in range(n)]
    if r.left() != 4:
        out["parseError"] = "left=%d expect 4" % r.left()
        out["leftHex"] = r.rest_hex()
        return out
    out["gearScoreSum"] = r.i32()
    return out


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--out", default="role_info_probe.json")
    ap.add_argument("--ids", default="")
    ap.add_argument("--limit", type=int, default=0,
                    help="0 = 不限；显式 --ids 时默认全查")
    ap.add_argument("--gap", type=float, default=0.45)
    ap.add_argument("--wait", type=float, default=2.0)
    ap.add_argument("--parse-only", default="")
    args = ap.parse_args(argv)

    if args.parse_only:
        data = json.load(open(args.parse_only, encoding="utf-8"))
        for item in data.get("results", []):
            if item.get("hex"):
                item["parsed"] = parse_profile(bytes.fromhex(item["hex"]))
        save(os.path.basename(args.out), data)
        print("reparsed ->", args.out)
        return 0

    ids: list[int] = []
    if args.ids:
        for part in args.ids.split(","):
            if part.strip():
                ids.append(int(part.strip(), 0))
    else:
        rank = json.load(open(os.path.join(
            os.path.dirname(os.path.abspath(__file__)), "..", "work", "out",
            "zjh_live", "ranking_probe.json"), encoding="utf-8"))
        seen = set()
        for typ in ("1", "2", "8", "9", "10", "11", "12", "13", "14", "15"):
            for row in (rank["ranks"].get(typ, {}).get("parsed") or {}).get("rows", []):
                rid = row["roleId"]
                if rid not in seen:
                    seen.add(rid)
                    ids.append(rid)
    if args.limit > 0:
        ids = ids[:args.limit]
    print("targets:", len(ids), ids)

    if not auth_login(args.host, args.port, USER, PWD):
        print("auth no reply")
        return 1
    s = GameSession(args.host, args.port, verbose=False).connect()
    out = {"self": ROLE, "results": [], "captured_at": int(time.time())}
    req = 1000
    try:
        if not login(s):
            print("game login failed")
            return 2
        t0 = time.time()
        print("[%5.1fs] entered game" % (time.time() - t0), flush=True)
        for rid in [ROLE] + ids:
            req += 1
            s.send(54, struct.pack(">iiB", rid, req, 5))
            rec = s.wait_for(54, args.wait)
            item = {"roleId": rid, "requestId": req}
            if not rec:
                item["error"] = "timeout"
                print("  %d timeout" % rid, flush=True)
            else:
                item["len"] = len(rec["payload"])
                item["hex"] = rec["payload"].hex()
                try:
                    item["parsed"] = parse_profile(rec["payload"])
                except (ValueError, struct.error) as exc:
                    item["parseError"] = str(exc)
                p = item.get("parsed") or {}
                print("  %d status=%s len=%d grade=%s err=%s" % (
                    rid, p.get("status"), len(rec["payload"]),
                    p.get("grade"), p.get("parseError")), flush=True)
            out["results"].append(item)
            time.sleep(args.gap)
        save(os.path.basename(args.out), out)   # save() 只接受落在 work/out/zjh_live 下的文件名
        print("saved", args.out, "elapsed %.1fs" % (time.time() - t0))
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
