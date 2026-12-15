#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""zjh_game_client.py —— 原服游戏服会话客户端（29001 同端口，游戏帧 0xFD 头）。

一条 TCP 连接内完成：cmd277 登录游戏 → cmd20 角色列表 → cmd6 进服 →
drain 初始场景推送 → cmd173/174 商城 → cmd27/125 技能/任务 → 落盘原始帧 + 解析 JSON。

用法：
    python tools/zjh_game_client.py --user tongtong --pass guo200173
    python tools/zjh_game_client.py --user tongtong --pass guo200173 --probe 20
    python tools/zjh_game_client.py --user tongtong --pass guo200173 --skip-detail

帧格式：
    游戏 24 25 | u16(len=payload+4) | FD | u8 serverId | u16 cmd | payload
    认证 24 25 | u16(len=payload+3) | u8 type(0/3) | u16 cmd | payload
    string = u16(len) + UTF-8
"""

from __future__ import annotations

import argparse
import json
import os
import socket
import struct
import sys
import time

if hasattr(sys.stdout, "reconfigure"):
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    sys.stderr.reconfigure(encoding="utf-8", errors="replace")

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(BASE, "work", "out", "zjh_live")
MAGIC = b"\x24\x25"
DEFAULT_HOST = "pay.zjh.open91.cc.cd"
DEFAULT_PORT = 29001
CHANNEL = "0001"
DEVICE = ("zjh-pc#zjh-pc#zjh-pc#10#10#unknown#10#unknown#unknown"
          "#zjh-device-v1:a:9f4c7b0dc72824d8984b205e577add7ae0a42328f48764f90c14667cd845802c")


def sstr(text: str) -> bytes:
    raw = text.encode("utf-8")
    return struct.pack(">H", len(raw)) + raw


def _recv_exact(sock, n: int):
    buf = bytearray()
    while len(buf) < n:
        chunk = sock.recv(n - len(buf))
        if not chunk:
            return None
        buf.extend(chunk)
    return bytes(buf)


class R:
    """IoBuffer 读取器：读越界抛 ValueError，便于判定解析失败。"""

    def __init__(self, data: bytes):
        self.d = data
        self.i = 0

    def left(self):
        return len(self.d) - self.i

    def take(self, n):
        if n < 0 or self.i + n > len(self.d):
            raise ValueError("read overflow at %d (+%d > %d)" % (self.i, n, len(self.d)))
        v = self.d[self.i:self.i + n]
        self.i += n
        return v

    def u8(self):
        return self.take(1)[0]

    def i8(self):
        return struct.unpack(">b", self.take(1))[0]

    def u16(self):
        return struct.unpack(">H", self.take(2))[0]

    def i16(self):
        return struct.unpack(">h", self.take(2))[0]

    def i32(self):
        return struct.unpack(">i", self.take(4))[0]

    def u32(self):
        return struct.unpack(">I", self.take(4))[0]

    def i64(self):
        return struct.unpack(">q", self.take(8))[0]

    def s(self):
        n = self.i16()
        if n <= 0:
            return ""
        return self.take(n).decode("utf-8", "replace")

    def rest_hex(self):
        return self.d[self.i:].hex()


def login_payload(user: str, pwd: str) -> bytes:
    return (bytes([2, 1, 9, 0, 61]) + sstr(CHANNEL) + sstr(user) + sstr(pwd)
            + sstr("") + b"\x00" + sstr(DEVICE))


def auth_login(host, port, user, pwd):
    s = socket.create_connection((host, port), timeout=8)
    s.sendall(MAGIC + struct.pack(">H", len(login_payload(user, pwd)) + 3) + b"\x00"
              + struct.pack(">H", 1) + login_payload(user, pwd))
    try:
        body = _recv_exact(s, 2)
        if body and body == MAGIC:
            head = _recv_exact(s, 2)
            (length,) = struct.unpack(">H", head)
            rest = _recv_exact(s, length - 2) or b""
        else:
            rest = b""
    finally:
        s.close()
    return rest


class GameSession:
    def __init__(self, host, port, server_id=1, verbose=True):
        self.host = host
        self.port = port
        self.server_id = server_id
        self.verbose = verbose
        self.sock = None
        self.backlog = []
        self.rx = []          # 全部收到的帧（dict）

    def connect(self):
        self.sock = socket.create_connection((self.host, self.port), timeout=8)
        self.sock.settimeout(1.0)
        return self

    def close(self):
        if self.sock:
            try:
                self.sock.close()
            except OSError:
                pass
            self.sock = None

    def send(self, cmd, payload=b""):
        frame = (MAGIC + struct.pack(">H", len(payload) + 4) + b"\xfd"
                 + bytes([self.server_id]) + struct.pack(">H", cmd) + payload)
        self.sock.sendall(frame)
        if self.verbose:
            print("  -> cmd %-4d payload %3d  %s" % (cmd, len(payload), frame[:24].hex()))
        return frame

    def recv_frame(self, timeout=1.0):
        self.sock.settimeout(timeout)
        pre = b""
        while True:
            try:
                c = self.sock.recv(1)
            except socket.timeout:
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
        if length < 4 or length > 8192:
            return None
        body = _recv_exact(self.sock, length - 2)
        if body is None:
            return None
        # PageIo.opcode：0xFD 前缀时 cmd 在 body[2:4]，否则直接在 body[0:2]
        if body[0] == 0xFD:
            cmd = struct.unpack(">H", body[2:4])[0]
            rec = {"server": body[1], "cmd": cmd, "payload": body[4:],
                   "raw": MAGIC + head + body}
        else:
            cmd = struct.unpack(">H", body[0:2])[0]
            rec = {"server": None, "cmd": cmd, "payload": body[2:],
                   "raw": MAGIC + head + body}
        self.rx.append(rec)
        if self.verbose and rec.get("cmd") is not None and rec["cmd"] not in (132, 133, 334):
            print("  <- cmd %-4d payload %4d  %s" % (rec["cmd"], len(rec["payload"]),
                                                     rec["payload"][:20].hex()))
        return rec

    def pump(self, seconds):
        end = time.time() + seconds
        got = []
        while time.time() < end:
            rec = self.recv_frame(min(0.8, max(0.05, end - time.time())))
            if rec:
                got.append(rec)
        return got

    def wait_for(self, cmd, timeout=8.0):
        for i, rec in enumerate(self.backlog):
            if rec.get("cmd") == cmd:
                return self.backlog.pop(i)
        end = time.time() + timeout
        while time.time() < end:
            rec = self.recv_frame(min(0.8, max(0.05, end - time.time())))
            if rec is None:
                continue
            if rec.get("cmd") == cmd:
                return rec
            self.backlog.append(rec)
        return None


# ---------------- 解析器 ----------------

def parse_menu(payload: bytes):
    r = R(payload)
    n = r.u8()
    out = []
    for _ in range(n):
        item = {"name": r.s(), "next": r.u8(), "id": r.i32(), "children": []}
        k = r.u8()
        for _ in range(k):
            item["children"].append({"name": r.s(), "id": r.i32()})
        out.append(item)
    return {"count": n, "menus": out, "left": r.left()}


def parse_goods_pay(payload: bytes):
    r = R(payload)
    special = r.u8()
    special_time = None
    if special == 1:
        special_time = r.i32()
    menu_id = r.i32()
    bag_type = r.i8()
    page_max = r.u8()
    page = 0
    goods = []
    if page < page_max:
        cnt = r.u8()
        for _ in range(cnt):
            g = {}
            g["id"] = r.i32()
            g["icon"] = r.i16()
            g["type"] = r.u8()
            g["name"] = r.s()
            g["limitLevel"] = r.u8()
            nd = r.u8()
            prices = []
            for _ in range(nd):
                prices.append({"moneyType": r.i8(), "sellMoney": r.i32(),
                               "discName": r.s(), "discIcon": r.i16(),
                               "myMoney": r.i64()})
            g["prices"] = prices
            g["binded"] = r.u8()
            g["num"] = r.i16()
            goods.append(g)
    return {"special": special, "specialTime": special_time, "menuId": menu_id,
            "bagType": bag_type, "pageMax": page_max, "count": len(goods),
            "goods": goods, "left": r.left()}


def _effect(r):
    d = {"action": r.u8(), "objId": r.i16()}
    if d["objId"] != -1:
        d["specialId"] = r.i16()
    return d


def _effect_list(r):
    n = r.u8()
    return [_effect(r) for _ in range(n)]


def _skill_effect(r, typ):
    if typ == 1:
        return {"attack": _effect_list(r), "target": _effect_list(r),
                "beattack": _effect_list(r)}
    r.u8()
    return {"cast": _effect_list(r), "attack": _effect_list(r),
            "beattack": _effect_list(r), "target": _effect_list(r),
            "buff": _effect_list(r)}


def parse_skill_list(payload: bytes):
    r = R(payload)
    n = r.u8()
    skills = []
    for _ in range(n):
        if r.u8() != 0:
            entry = {"normalAttack": {"skillId": r.i16(), "hitDistance": r.i16()}}
            k = r.u8()
            entry["normalAttack"]["actions"] = []
            for _ in range(k):
                idx = r.u8()
                entry["normalAttack"]["actions"].append({"index": idx, "data": _skill_effect(r, 0)})
            skills.append(entry)
            continue
        s = {"id": r.i16(), "name": r.s(), "maxLevel": r.u8(), "limitLevel": r.u8(),
             "actionType": r.i8(), "level": r.u8(), "icon": r.i16()}
        m = r.u8()
        s["weaponLimit"] = list(r.take(m)) if m > 0 else []
        skills.append(s)
    return {"count": n, "skills": skills, "left": r.left()}


def parse_skill_add(payload: bytes):
    """cmd340 ROLE_SKILL_CHANGE_MESSAGE：u8 op(1=add) + u8 count + RoleSkill..."""
    r = R(payload)
    op = r.u8()
    n = r.u8()
    skills = []
    if op == 1:
        for _ in range(n):
            s = {"id": r.i16(), "name": r.s(), "maxLevel": r.u8(), "limitLevel": r.u8(),
                 "actionType": r.i8(), "level": r.u8(), "icon": r.i16()}
            m = r.u8()
            s["weaponLimit"] = list(r.take(m)) if m > 0 else []
            skills.append(s)
    else:
        for _ in range(n):
            skills.append({"id": r.i16()})
    return {"op": op, "count": n, "skills": skills, "left": r.left()}


def parse_quest_list(payload: bytes):
    r = R(payload)
    daily = [r.u8(), r.u8()]
    max_num = r.u8()
    n = r.u8()
    quests = []
    for _ in range(n):
        q = {"type": r.u8(), "id": r.i32(), "star": r.u8(), "name": r.s(), "intro": r.s(),
             "level": r.u8()}
        b = r.u8()
        q["state"] = b & 15
        q["typeTime"] = bool(b & 0x80)
        q["normalType"] = bool(b & 0x40)
        q["shareFlag"] = bool(b & 0x20)
        if q["typeTime"]:
            q["timeTotalMin"] = r.u16() * 10
        k = r.u8()
        q["conditions"] = []
        for _ in range(k):
            q["conditions"].append({"name": r.s(), "total": r.i32(),
                                    "done": r.i32(), "unit": r.s()})
        m = r.u8()
        q["npcs"] = []
        for _ in range(m):
            q["npcs"].append({"name": r.s(), "x": r.i16(), "y": r.i16(), "dir": r.i16()})
        quests.append(q)
    return {"dailyNum": daily, "maxNum": max_num, "count": n, "quests": quests, "left": r.left()}


def parse_quest_detail(payload: bytes):
    r = R(payload)
    flag = r.u8()
    if flag != 0:
        return {"flag": flag, "error": "no detail"}
    out = {"flag": 0, "questId": r.i32(), "star": r.u8(), "tag": r.s()}
    out["rewardCount"] = r.u8()
    out["rewardHex"] = r.rest_hex()
    return out


def parse_string_only(payload: bytes):
    r = R(payload)
    try:
        return {"text": r.s(), "left": r.left(), "tail": r.rest_hex()[:160]}
    except ValueError:
        return {"raw": payload.hex()}


def parse_skill_detail(payload: bytes):
    """cmd129 回包：GameWorld.processSkillDetail 的读取顺序。
    1字节 flag；flag=1 时：1字节 b(0主动/1被动) + str名称 + u8当前等级
    + u8武器个数+bytes + u8射程 + u8吟唱(0.1秒) + u16冷却(0.1秒)
    + i16内力 + i16生命 + u8效果条数+str*n + u8下一条数[+u8需求等级 + 同级属性+u8效果条数+str*n]
    """
    r = R(payload)
    flag = r.u8()
    if flag != 1:
        return {"flag": flag, "hasDetail": False}
    out = {"flag": 1, "hasDetail": True, "passive": r.u8() == 1, "name": r.s(),
           "level": r.u8()}
    wc = r.u8()
    out["weaponTypes"] = list(r.take(wc)) if wc else []
    out["rangeFeet"] = r.u8()
    out["castTenths"] = r.u8()
    out["cooldownTenths"] = r.u16()
    out["neili"] = r.i16()
    out["hp"] = r.i16()
    ec = r.u8()
    out["effects"] = [r.s() for _ in range(ec)]
    nl = r.u8()
    out["nextLevelPresent"] = nl > 0
    if nl > 0:
        out["nextNeedLevel"] = r.u8()
        out["nextRangeFeet"] = r.u8()
        out["nextCastTenths"] = r.u8()
        out["nextCooldownTenths"] = r.u16()
        out["nextNeili"] = r.i16()
        out["nextHp"] = r.i16()
        nec = r.u8()
        out["nextEffects"] = [r.s() for _ in range(nec)]
    out["left"] = r.left()
    return out


def parse_quest_offers(payload: bytes):
    """cmd118 回包：MainlineTaskList.receive。
    首字节 0x83(-125) + i32 seq + i32 roleId + u16 count
    每条：u8 type(0主线/1支线) + i32 questId + u16(未用) + str任务名 + str发布NPC名
    """
    r = R(payload)
    if r.u8() != 0x83:
        return {"ok": False, "raw": payload.hex()[:200]}
    out = {"ok": True, "seq": r.i32(), "roleId": r.i32()}
    n = r.u16()
    out["count"] = n
    out["offers"] = []
    if n == 0xFFFF:
        out["note"] = "服务端返回 65535：暂时无法读取可接任务"
        return out
    for _ in range(n):
        item = {"type": r.u8(), "questId": r.i32(), "pad": r.u16(),
                "name": r.s(), "npc": r.s()}
        out["offers"].append(item)
    out["left"] = r.left()
    return out


def parse_npc_flags(payload: bytes):
    r = R(payload)
    n = r.u8()
    out = []
    for _ in range(n):
        npc = {"npcId": r.i32()}
        k = r.u8()
        npc["flags"] = list(r.take(k)) if k > 0 else []
        out.append(npc)
    return {"count": n, "npcs": out, "left": r.left()}


def parse_npc_functions(payload: bytes):
    r = R(payload)
    out = {"dialog": r.s(), "groups": [], "functions": []}
    for gi in range(5):
        k = r.u8()
        g = {"group": gi, "quests": []}
        for _ in range(k):
            q = {"id": r.i32(), "name": r.s()}
            if gi in (0, 3, 4):
                q["zhuXian"] = r.u8()
            g["quests"].append(q)
        out["groups"].append(g)
    fc = r.u16()
    for _ in range(fc):
        out["functions"].append({"flag": r.u8(), "id": r.i16(), "name": r.s()})
    out["left"] = r.left()
    return out


def save(name, obj):
    os.makedirs(OUT, exist_ok=True)
    path = os.path.join(OUT, name)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)
    print("saved", os.path.relpath(path, BASE))
    return path


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--user", default="tongtong")
    ap.add_argument("--pass", dest="password", default="guo200173")
    ap.add_argument("--account-id", type=int, default=1131608296)
    ap.add_argument("--role-id", type=int, default=1131608296)
    ap.add_argument("--probe", type=float, default=8.0, help="进服后 drain 秒数")
    ap.add_argument("--skip-detail", action="store_true", help="不逐个请求商品/技能/任务详情")
    args = ap.parse_args(argv)

    report = {"host": args.host, "port": args.port, "user": args.user,
              "steps": {}, "frames": []}

    print("[1] 认证登录")
    t0 = time.time()
    auth = auth_login(args.host, args.port, args.user, args.password)
    report["steps"]["auth_login"] = {"ok": bool(auth), "hex": auth.hex(),
                                     "ms": int((time.time() - t0) * 1000)}
    if not auth:
        save("connectivity.json", report)
        print("认证登录无回包，终止")
        return 1
    print("  认证回包", auth[:40].hex())

    s = GameSession(args.host, args.port).connect()
    frames = []
    try:
        print("[2] cmd277 登录游戏")
        p277 = struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL) \
            + struct.pack(">i", args.account_id) + sstr(args.password)
        s.send(277, p277)
        rec = s.wait_for(277, 10)
        ok = bool(rec and rec["payload"][:1] == b"\x01")
        report["steps"]["login_game"] = {"ok": ok,
                                         "payload": rec["payload"].hex() if rec else None}
        print("  277", "成功" if ok else "失败", rec["payload"].hex() if rec else "timeout")
        if not ok:
            print("  会话被占用或凭据被拒，终止")
            save("connectivity.json", report)
            return 2

        print("[3] cmd20 角色列表")
        s.send(20)
        rec20 = s.wait_for(20, 8)
        report["steps"]["role_list"] = {"hex": rec20["payload"].hex() if rec20 else None}
        print("  20", rec20["payload"].hex() if rec20 else "timeout")

        print("[4] cmd6 进服")
        p6 = bytes([1, 9, 0, 0x61]) + sstr(CHANNEL) + struct.pack(">i", args.account_id) \
            + sstr(args.password) + struct.pack(">i", args.role_id)
        s.send(6, p6)
        time.sleep(1.0)
        init = s.pump(args.probe)
        frames.extend(init)
        print("  进服后推送帧 %d 条: %s" % (len(init), sorted({f['cmd'] for f in init if f['cmd']})))
        report["steps"]["join_game"] = {"frames": len(init),
                                        "cmds": sorted({f["cmd"] for f in init if f["cmd"]})}

        # cmd10 = 场景资源加载完成，服务端收到后才下发技能/任务/背包等完整状态
        print("[5] cmd10 场景就绪")
        s.send(10)
        ready = s.pump(8)
        frames.extend(ready)
        print("  就绪后推送帧 %d 条: %s" % (len(ready), sorted({f['cmd'] for f in ready if f['cmd']})))
        report["steps"]["scene_ready"] = {"frames": len(ready),
                                          "cmds": sorted({f["cmd"] for f in ready if f["cmd"]})}

        # 119 = NPC 功能位（含任务/SM 标记），据此向 NPC 要功能与任务列表
        npc_quests = []
        flag_frames = [f for f in ready + init if f.get("cmd") == 119]
        npcs = []
        for f in flag_frames:
            try:
                npcs.extend(parse_npc_flags(f["payload"])["npcs"])
            except ValueError:
                pass
        if npcs:
            print("[q] cmd119 NPC 功能位 %d 个: %s" % (len(npcs), [(n["npcId"], n["flags"]) for n in npcs]))
        for npc in npcs[:6]:
            print("[q] cmd120 NPC %d 功能/任务列表" % npc["npcId"])
            s.send(120, struct.pack(">i", npc["npcId"]))
            rec = s.wait_for(120, 6)
            if rec is None:
                npc_quests.append({"npcId": npc["npcId"], "flags": npc["flags"], "error": "timeout"})
                continue
            frames.append(rec)
            d = {"npcId": npc["npcId"], "flags": npc["flags"], "hex": rec["payload"].hex()}
            try:
                d.update(parse_npc_functions(rec["payload"]))
            except ValueError as e:
                d["parse_error"] = str(e)
            npc_quests.append(d)
        save("npc_quests.json", npc_quests)

        # 主动查询
        queries = [
            ("shop_menu", 173, b"", 173, 8),
            ("role_property", 39, b"", 39, 8),
            ("role_titles", 362, b"", 362, 8),
            ("life_skills", 453, b"", 453, 8),
        ]
        results = {}
        for name, cmd, payload, expect, tmo in queries:
            print("[q] cmd %d (%s)" % (cmd, name))
            s.send(cmd, payload)
            rec = s.wait_for(expect, tmo)
            if rec is None:
                results[name] = {"cmd": cmd, "ok": False, "error": "timeout"}
                print("  timeout")
                continue
            frames.append(rec)
            results[name] = {"cmd": cmd, "ok": True, "hex": rec["payload"].hex()}
            print("  <- %d bytes" % len(rec["payload"]))

        # 商城菜单
        menu = None
        if results.get("shop_menu", {}).get("ok"):
            try:
                menu = parse_menu(bytes.fromhex(results["shop_menu"]["hex"]))
                results["shop_menu"]["parsed"] = menu
                print("  菜单 %d 个" % menu["count"])
            except ValueError as e:
                results["shop_menu"]["parse_error"] = str(e)

        # 商品列表（含二级菜单 id）
        goods_all = []
        details = []
        if menu:
            targets = []
            seen = set()
            for m in menu["menus"]:
                targets.append((m["id"], m["name"]))
                for c in m["children"]:
                    targets.append((c["id"], m["name"] + "/" + c["name"]))
            for mid, label in targets:
                if mid in seen:
                    continue
                seen.add(mid)
                print("[q] cmd174 菜单 %d %s" % (mid, label))
                s.send(174, struct.pack(">i", mid) + b"\x00")
                rec = s.wait_for(174, 6) or s.wait_for(176, 1)
                if rec is None:
                    goods_all.append({"menuId": mid, "menuName": label, "error": "timeout"})
                    print("  timeout")
                    continue
                frames.append(rec)
                item = {"menuId": mid, "menuName": label, "respCmd": rec["cmd"],
                        "hex": rec["payload"].hex()}
                if rec["cmd"] == 176:
                    item["note"] = "充值中心下发服务列表(cmd176)，非商品表"
                    goods_all.append(item)
                    continue
                try:
                    item["parsed"] = parse_goods_pay(rec["payload"])
                    print("  商品 %d 件" % item["parsed"]["count"])
                except ValueError as e:
                    item["parse_error"] = str(e)
                    print("  解析失败", e)
                goods_all.append(item)
                time.sleep(0.08)

                # 详情必须在该菜单为“当前菜单”时请求：174 之后紧跟 223(menuId, goodsId)
                p = item.get("parsed")
                if p and p.get("count") and not args.skip_detail:
                    real_mid = p.get("menuId", mid)
                    for it in p["goods"]:
                        s.send(223, struct.pack(">i", real_mid) + struct.pack(">i", it["id"]))
                        drec = s.wait_for(223, 3)
                        if drec is None:
                            details.append({"menuId": real_mid, "goodsId": it["id"],
                                            "name": it["name"], "type": it["type"],
                                            "price": it.get("prices"), "error": "timeout"})
                            continue
                        frames.append(drec)
                        d = {"menuId": real_mid, "goodsId": it["id"], "name": it["name"],
                             "type": it["type"], "prices": it.get("prices"),
                             "limitLevel": it.get("limitLevel"), "num": it.get("num"),
                             "hex": drec["payload"].hex()}
                        d.update(parse_string_only(drec["payload"]))
                        details.append(d)
                    print("  详情 %d 条" % len(p["goods"]))

        save("shop_menu.json", {"menu": menu, "goods": goods_all})
        save("shop_goods_detail.json", details)
        save("connectivity.json", report)

        # 技能列表（若推送里没有 cmd27，用 401 尝试）
        skill_frames = [f for f in frames if f.get("cmd") == 27]
        add_frames = [f for f in frames if f.get("cmd") == 340]
        skills = None
        if skill_frames:
            try:
                skills = parse_skill_list(skill_frames[0]["payload"])
                print("技能 %d 条" % skills["count"])
            except ValueError as e:
                skills = {"error": str(e), "hex": skill_frames[0]["payload"].hex()}
        added = []
        for f in add_frames:
            try:
                p = parse_skill_add(f["payload"])
                if p["op"] == 1:
                    added.extend(p["skills"])
            except ValueError as e:
                added.append({"error": str(e), "hex": f["payload"].hex()})
        if added:
            print("cmd340 追加技能 %d 条" % len(added))
        save("skills.json", {"source_cmd": 27, "parsed": skills,
                             "skill_add_cmd340": added,
                             "raw_cmd27": [f["payload"].hex() for f in skill_frames],
                             "raw_cmd340": [f["payload"].hex() for f in add_frames]})

        # 任务列表
        quest_frames = [f for f in frames if f.get("cmd") == 125]
        quests = None
        if quest_frames:
            try:
                quests = parse_quest_list(quest_frames[0]["payload"])
                print("任务 %d 条" % quests["count"])
            except ValueError as e:
                quests = {"error": str(e), "hex": quest_frames[0]["payload"].hex()}
        save("quests.json", {"source_cmd": 125, "parsed": quests,
                             "raw": [f["payload"].hex() for f in quest_frames]})

        # 可接任务列表 cmd118：MainlineTaskList 协议 i32 序号 + u8 79，回包 0x83 开头
        offers = None
        if not args.skip_detail:
            s.backlog.clear()
            s.send(118, struct.pack(">i", 1) + b"\x4f")
            rec = s.wait_for(118, 8)
            if rec is None:
                offers = {"ok": False, "error": "timeout"}
            else:
                frames.append(rec)
                offers = parse_quest_offers(rec["payload"])
                offers["hex"] = rec["payload"].hex()
                print("[q] cmd118 可接任务 %s 条" % offers.get("count"))
            save("quest_offers.json", offers)

        # 任务详情：已接任务(cmd125) + NPC 可接任务(cmd120)，仅查询不下接
        qdetails = []
        if not args.skip_detail:
            targets = []
            if quests and "quests" in quests:
                targets.extend((q["id"], q["name"]) for q in quests["quests"])
            seen = {t[0] for t in targets}
            for nq in npc_quests:
                for g in nq.get("groups", []):
                    for q in g.get("quests", []):
                        if q["id"] not in seen:
                            seen.add(q["id"])
                            targets.append((q["id"], q["name"]))
            for qid, qname in targets:
                print("[q] cmd126 任务 %d %s" % (qid, qname))
                s.send(126, struct.pack(">i", qid))
                rec = s.wait_for(126, 6)
                if rec is None:
                    qdetails.append({"questId": qid, "name": qname, "error": "timeout"})
                    continue
                frames.append(rec)
                d = {"questId": qid, "name": qname, "hex": rec["payload"].hex()}
                try:
                    d.update(parse_quest_detail(rec["payload"]))
                except ValueError as e:
                    d["parse_error"] = str(e)
                qdetails.append(d)
                time.sleep(0.2)
            save("quest_details.json", qdetails)

        # 技能详情：cmd340 下发的是技能库(54条)，未学技能服务端回 1 字节 0x00
        sdetails = []
        if added and not args.skip_detail:
            for sk in added:
                sid = sk.get("id")
                if not sid:
                    continue
                s.send(129, struct.pack(">h", sid) + struct.pack(">h", 0))
                rec = s.wait_for(129, 3.0)
                if rec is None:
                    sdetails.append({"skillId": sid, "name": sk.get("name"), "error": "timeout"})
                    continue
                frames.append(rec)
                d = {"skillId": sid, "name": sk.get("name"), "hex": rec["payload"].hex()}
                try:
                    d.update(parse_skill_detail(rec["payload"]))
                except ValueError as e:
                    d["parse_error"] = str(e)
                sdetails.append(d)
                time.sleep(0.12)
            save("skill_details.json", sdetails)

        # 武器/装备：商品 type=0 的条目 + 详情文本
        weapons = []
        for d in details:
            if d.get("type") == 0:
                weapons.append(d)
        save("weapons.json", {"count": len(weapons), "items": weapons})

        # 其它推送里出现的背包/属性类帧，原文落盘（133/132 是场景实体洪泛，只留样本）
        raw = []
        flood = {}
        for f in frames:
            cmd = f.get("cmd")
            if cmd in (132, 133):
                flood[cmd] = flood.get(cmd, 0) + 1
                if flood[cmd] > 3:
                    continue
            raw.append({"cmd": f.get("cmd"), "server": f.get("server"),
                        "len": len(f["payload"]), "payload": f["payload"].hex()})
        raw.append({"flood_omitted": flood})
        save("session_frames.json", raw)
        report["steps"]["frames_total"] = len(frames)
        save("connectivity.json", report)
        print("[done] 帧 %d 条，输出目录 %s" % (len(frames), os.path.relpath(OUT, BASE)))
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
