#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""_probe_high_level.py —— 高等级配置采集：cmd129 逐级技能 / cmd287 天赋树 / cmd401 门派技能表。

复用 zjh_game_client 的帧编解码与解析器，不重复实现登录。

用法：
    python tools/_probe_high_level.py
    python tools/_probe_high_level.py --probe 4 --deadline 65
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
    BASE, OUT, R, CHANNEL, DEFAULT_HOST, DEFAULT_PORT, GameSession,
    auth_login, parse_skill_detail, save, sstr,
)


def parse_genius_tree(payload: bytes):
    """cmd287 回包 = GBaseSkillTree.readTree。

    i16 treeId + str name + u16(blobLen) + blob
    blob = u8 count + count * (i16 id + i8 col + i8 row + 4*i16 nextIds
                               + u8 childCount + childCount*i16 childIds)
    之后紧跟 count 条：str name + i8 maxPoint + u8 levelLimit + i16 icon
                      + i8 levelInterval + i8 limitedNum
                      + limitedNum * (i8 satisfied + str condition)
    """
    r = R(payload)
    tree = {"treeId": r.i16(), "name": r.s()}
    blob_len = r.u16()
    blob = R(r.take(blob_len))
    n = blob.u8()
    nodes = []
    for _ in range(n):
        node = {"id": blob.i16(), "col": blob.i8(), "row": blob.i8(),
                "nextGeniusIds": [blob.i16() for _ in range(4)]}
        cc = blob.u8()
        node["childIds"] = [blob.i16() for _ in range(cc)]
        nodes.append(node)
    tree["blobLeft"] = blob.left()
    if r.left() >= n:
        for node in nodes:
            node["name"] = r.s()
            node["maxPoint"] = r.i8()
            node["levelLimit"] = r.u8()
            node["icon"] = r.i16()
            node["levelInterval"] = r.i8()
            ln = r.i8()
            node["limits"] = []
            for _ in range(max(ln, 0)):
                node["limits"].append({"satisfied": r.i8(), "condition": r.s()})
    tree["count"] = n
    tree["skills"] = nodes
    tree["left"] = r.left()
    return tree


def parse_npc_skill_list(payload: bytes):
    """cmd401 回包 = processNPC_SKILL_STUDY_LIST + readNpcSkillList。"""
    r = R(payload)
    element = r.u8()
    n = r.u8()
    out = {"elementIndex": element, "count": n, "skills": []}
    if n == 0:
        out["note"] = "不是本门弟子或该 NPC 无技能学习功能"
        out["left"] = r.left()
        return out
    for _ in range(n):
        s = {"id": r.i32(), "name": r.s(), "level": r.u8(), "flag": r.u8(),
             "needMoney": r.i32(), "needLevel": r.i32(), "maxLevel": r.i32(),
             "icon": r.i16(), "actionType": r.u8()}
        if s["flag"] == 1:
            s["flagText"] = r.s()
        out["skills"].append(s)
    out["left"] = r.left()
    return out


def parse_function_tree(payload: bytes):
    """cmd441 = process_FUNCTION_STATE_MESSAGE，FunctionMenuTree/FunctionMenu 递归。"""
    r = R(payload)

    def read_menu(top_id):
        if r.u8() == 0:
            return None
        m = {"on": bool(r.u8())}
        if r.u8():
            m["id"] = r.i16()
            m["nameFromConst"] = True
        else:
            m["id"] = r.i16()
            m["name"] = r.s()
            m["functionId"] = r.i16()
        m["sub"] = []
        if r.u8():
            k = r.u8()
            for _ in range(k):
                child = read_menu(m["id"])
                if child:
                    m["sub"].append(child)
        return m

    trees = []
    n = r.u8()
    for _ in range(n):
        tid = r.u8()
        k = r.u8()
        tree = {"id": tid, "menus": []}
        for _ in range(k):
            m = read_menu(tid)
            if m:
                tree["menus"].append(m)
        trees.append(tree)
    return {"count": n, "trees": trees, "left": r.left()}


def parse_service_list(payload: bytes):
    """cmd176 = processServiveListMessage。"""
    r = R(payload)
    ok = r.u8()
    out = {"ok": ok == 1}
    if ok != 1:
        out["message"] = r.s()
        return out
    out["loadBackType"] = r.u8()
    out["intro"] = r.s()
    if out["loadBackType"] == 0:
        n = r.u8()
        out["services"] = []
        for _ in range(n):
            out["services"].append({"id": r.i32(), "name": r.s()})
    out["left"] = r.left()
    return out


def parse_npc_lead_list(payload: bytes):
    """cmd9 = processNpcLeadListInSceneMessage（仅 0 分支：新增/全量列表）。"""
    r = R(payload)
    flag = r.u8()
    out = {"flag": flag, "npcs": []}
    if flag != 0:
        k = r.u8()
        out["removed"] = [r.i32() for _ in range(k)]
        out["left"] = r.left()
        return out
    n = r.u8()
    for _ in range(n):
        npc = {"id": r.i32(), "name": r.s(), "x": r.i16(), "y": r.i16()}
        fc = r.u8()
        npc["flags"] = list(r.take(fc)) if fc > 0 else []
        npc["quality"] = r.u8()
        out["npcs"].append(npc)
    out["count"] = n
    out["left"] = r.left()
    return out


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--user", default="tongtong")
    ap.add_argument("--pass", dest="password", default="guo200173")
    ap.add_argument("--account-id", type=int, default=1131608296)
    ap.add_argument("--role-id", type=int, default=1131608296)
    ap.add_argument("--probe", type=float, default=4.0)
    ap.add_argument("--deadline", type=float, default=65.0, help="连接后总预算秒数")
    args = ap.parse_args(argv)

    t0 = time.time()
    end = t0 + args.deadline

    def budget(left_need=0.0):
        return end - time.time() - left_need

    print("[1] 认证登录")
    auth = auth_login(args.host, args.port, args.user, args.password)
    print("  auth", auth[:32].hex() if auth else "no reply")
    if not auth:
        return 1

    s = GameSession(args.host, args.port).connect()
    frames = []
    misc = {}
    try:
        print("[2] cmd277 登录游戏")
        s.send(277, struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
               + struct.pack(">i", args.account_id) + sstr(args.password))
        rec = s.wait_for(277, 8)
        if not (rec and rec["payload"][:1] == b"\x01"):
            print("  277 失败/超时")
            return 2
        frames.append(rec)

        print("[3] cmd20 角色列表")
        s.send(20)
        rec = s.wait_for(20, 6)
        if rec:
            frames.append(rec)
        print("[4] cmd6 进服")
        s.send(6, bytes([1, 9, 0, 0x61]) + sstr(CHANNEL)
               + struct.pack(">i", args.account_id) + sstr(args.password)
               + struct.pack(">i", args.role_id))
        time.sleep(0.8)
        join = s.pump(args.probe)
        frames.extend(join)
        print("  join 帧 %d 条 %s" % (len(join), sorted({f["cmd"] for f in join if f["cmd"]})))

        print("[5] cmd10 场景就绪")
        s.send(10)
        ready = s.pump(4)
        frames.extend(ready)
        print("  ready 帧 %d 条 %s" % (len(ready), sorted({f["cmd"] for f in ready if f["cmd"]})))

        # 被动下发的三张表：先解析掉，避免后面 backlog 堆积
        for f in join + ready:
            c = f.get("cmd")
            if c in (441, 176, 9) and c not in misc:
                try:
                    if c == 441:
                        misc[c] = parse_function_tree(f["payload"])
                    elif c == 176:
                        misc[c] = parse_service_list(f["payload"])
                    else:
                        misc[c] = parse_npc_lead_list(f["payload"])
                    misc[c]["_len"] = len(f["payload"])
                    print("  解析 cmd %d  ok  left=%s" % (c, misc[c].get("left")))
                except ValueError as e:
                    misc[c] = {"error": str(e), "hex": f["payload"].hex()}
                    print("  解析 cmd %d 失败 %s" % (c, e))

        # ---- A. cmd129 逐级技能详情 ----
        skill_ids = list(range(1001, 1010))          # 已学门派 1001 的 9 招
        levels = list(range(1, 10))
        rows = []
        print("[A] cmd129 技能逐级：%d 技能 x %d 级" % (len(skill_ids), len(levels)))
        for sid in skill_ids:
            for lv in levels:
                if budget(8) <= 0:
                    rows.append({"skillId": sid, "reqLevel": lv, "error": "deadline"})
                    continue
                s.send(129, struct.pack(">h", sid) + struct.pack(">h", lv))
                rec = s.wait_for(129, 2.0)
                if rec is None:
                    rows.append({"skillId": sid, "reqLevel": lv, "error": "timeout"})
                    continue
                frames.append(rec)
                d = {"skillId": sid, "reqLevel": lv, "len": len(rec["payload"]),
                     "hex": rec["payload"].hex()}
                try:
                    d.update(parse_skill_detail(rec["payload"]))
                except ValueError as e:
                    d["parse_error"] = str(e)
                rows.append(d)
                time.sleep(0.05)
            ok = sum(1 for x in rows if x["skillId"] == sid and x.get("hasDetail"))
            print("  %d 有正文 %d/%d" % (sid, ok, len(levels)))
        save("skill_levels.json", rows)

        # ---- B. cmd287 天赋树 ----
        print("[B] cmd287 天赋树")
        trees = []
        for tree_id in (1101, 2):
            if budget(10) <= 0:
                trees.append({"treeId": tree_id, "error": "deadline"})
                continue
            s.send(287, struct.pack(">h", tree_id))
            rec = s.wait_for(287, 5)
            if rec is None:
                trees.append({"treeId": tree_id, "error": "timeout"})
                print("  %d timeout" % tree_id)
                continue
            frames.append(rec)
            d = {"treeId": tree_id, "len": len(rec["payload"]), "hex_head": rec["payload"][:48].hex()}
            try:
                d.update(parse_genius_tree(rec["payload"]))
                print("  %d ok 节点 %s left=%s" % (tree_id, d.get("count"), d.get("left")))
            except ValueError as e:
                d["parse_error"] = str(e)
                d["hex"] = rec["payload"].hex()
                print("  %d 解析失败 %s" % (tree_id, e))
            trees.append(d)
        save("genius_tree.json", trees)

        # ---- C. cmd401 门派技能学习表 ----
        print("[C] cmd401 门派技能表")
        npc_ids = [701004, 701002, 701003, 701005, 701006, 701001]
        study = []
        for npc in npc_ids:
            if budget(6) <= 0:
                study.append({"npcId": npc, "error": "deadline"})
                continue
            s.send(401, struct.pack(">i", npc))
            rec = s.wait_for(401, 2.5)
            if rec is None:
                study.append({"npcId": npc, "error": "timeout"})
                print("  %d timeout" % npc)
                continue
            frames.append(rec)
            d = {"npcId": npc, "len": len(rec["payload"]),
                 "hex_head": rec["payload"][:40].hex()}
            try:
                d.update(parse_npc_skill_list(rec["payload"]))
                print("  %d 技能 %s 条 left=%s" % (npc, d.get("count"), d.get("left")))
            except ValueError as e:
                d["parse_error"] = str(e)
                d["hex"] = rec["payload"].hex()
                print("  %d 解析失败 %s" % (npc, e))
            study.append(d)
            time.sleep(0.15)
        save("npc_skill_list.json", study)

        save("misc_tables.json", misc)
        save("high_level_frames.json", [
            {"cmd": f["cmd"], "len": len(f["payload"]), "payload": f["payload"].hex()}
            for f in frames if f.get("cmd") in (129, 287, 401, 441, 176, 9)
        ])
        print("[done] %.1fs" % (time.time() - t0))
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
