#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""_collect_sect_rotation.py —— 账号内角色轮换，采集 6 个门派的技能逐级配置。

原理（实测定论）：
  * 月卡绑定在**账号**上（TLS cmd40 state=2），与角色无关；
  * 游戏服是**一号一角色**，cmd16 在已有角色时只回「已存在角色」；
  * cmd129 技能详情**按门派放行**，非本门派技能一律回 1 字节 00；
  * 277 回包尾字节 curStateOfSecurityPW = 0 → 账号未设高级密码，
    cmd22 删角只需传空串（客户端此时走 "输入 delete 确认" 分支）。

所以：删掉当前角色 → 用目标门派重建 → 进服 → 抓 cmd340/129 → 落盘。

用法：
    # 只侦察，不删不建
    python tools/_collect_sect_rotation.py --stage inspect
    # 单轮：删当前角色，建 job=1 的角色并采集
    python tools/_collect_sect_rotation.py --stage one --job 1
    # 全量：job 1..5 轮流采，最后恢复 job 0
    python tools/_collect_sect_rotation.py --stage all

每次会话间隔 ≥ 80 秒（服务端会话锁约 75 秒）。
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
    BASE, OUT, CHANNEL, DEFAULT_HOST, DEFAULT_PORT, GameSession, R,
    auth_login, parse_skill_add, parse_skill_detail, save, sstr,
)

JOB_SEG = {0: 100, 1: 110, 2: 120, 3: 130, 4: 140, 5: 150}
JOB_NAME = {0: "飘渺宫", 1: "无花岛", 2: "铁血门", 3: "天魔教", 4: "逍遥派", 5: "轩辕社"}

HOST_DEFAULT = DEFAULT_HOST
PORT_DEFAULT = DEFAULT_PORT
USER_DEFAULT = "tongtong"
PASS_DEFAULT = "guo200173"
ACC_DEFAULT = 1131608296

# 建号模板（cmd18 的实际取值，见 role_original.json）
HAIR_MALE, FACE_MALE = 2045, 2038
HAIR_FEMALE, FACE_FEMALE = 2040, 2038


def parse_role_list(payload: bytes):
    """cmd20 回包：u8 ok(=1) + u8 count + count × RoleInfo。

    RoleInfo 尾部还带外观/位置等字段，这里只取前段（roleId/mapName/name/job/sex/grade），
    一号一角色，够用即停。
    """
    r = R(payload)
    ok = r.u8()
    n = r.u8()
    roles = []
    for _ in range(min(n, 4)):
        info = {"roleId": r.i32(), "mapName": r.s(), "name": r.s(),
                "job": r.u8(), "sex": r.u8(), "grade": r.i16()}
        roles.append(info)
        break                       # 一号一角色，解析首个即可
    return {"ok": ok, "count": n, "roles": roles, "left": r.left()}


def send_277(s, account_id, password, timeout=10):
    s.send(277, struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
           + struct.pack(">i", account_id) + sstr(password))
    return s.wait_for(277, timeout)


def enter_game(s, account_id, password, role_id, probe=6.0):
    """cmd6 进服 + cmd10 就绪，返回收到的全部帧。"""
    s.send(6, bytes([1, 9, 0, 0x61]) + sstr(CHANNEL)
           + struct.pack(">i", account_id) + sstr(password)
           + struct.pack(">i", role_id))
    frames = s.pump(probe)
    s.send(10)
    frames += s.pump(5.0)
    return frames


def collect_skills(s, job, frames, deadline_s=40.0):
    """从 cmd340 取本门派技能 id，用 cmd129 扫 1..9 级。"""
    roster = []
    for f in frames:
        if f.get("cmd") != 340:
            continue
        try:
            p = parse_skill_add(f["payload"])
        except ValueError:
            continue
        if p["op"] == 1:
            roster.extend(p["skills"])

    seg = JOB_SEG[job]
    mine = [x for x in roster if seg * 10 <= x.get("id", 0) < (seg + 1) * 10]
    if not mine:                    # 340 缺失时按 id 段兜底
        mine = [{"id": seg * 10 + i} for i in range(1, 10)]

    end = time.time() + deadline_s
    levels = []
    for sk in mine:
        sid = sk["id"]
        for lv in range(1, 10):
            if time.time() > end:
                print("  [deadline] skill %d lv%d 未采" % (sid, lv))
                break
            s.send(129, struct.pack(">h", sid) + struct.pack(">h", lv))
            rec = s.wait_for(129, 2.0)
            if rec is None:
                levels.append({"skillId": sid, "reqLevel": lv, "error": "timeout"})
                continue
            if len(rec["payload"]) <= 1:
                levels.append({"skillId": sid, "reqLevel": lv, "empty": True})
                continue
            d = {"skillId": sid, "reqLevel": lv, "len": len(rec["payload"]),
                 "hex": rec["payload"].hex()}
            try:
                d.update(parse_skill_detail(rec["payload"]))
            except ValueError as e:
                d["parse_error"] = str(e)
            levels.append(d)
    return {"roster": roster, "seg": seg, "mine": mine, "levels": levels}


def collect_sect_skill_table(s, npc_ids=(701001, 701002, 701003, 701004, 701005, 701006)):
    """cmd401 门派技能学习表：先用 cmd73 打开对话再请求。"""
    out = {}
    for npc in npc_ids:
        s.backlog.clear()
        s.send(73, struct.pack(">i", npc))
        s.pump(1.2)
        s.send(401, struct.pack(">i", npc))
        rec = s.wait_for(401, 3.0)
        out[str(npc)] = ({"len": len(rec["payload"]),
                          "hex": rec["payload"].hex()} if rec else {"error": "timeout"})
    return out


def run_cycle(args, job, name, restore_role_name=None):
    """一轮：auth → 277 → 20 → 22 删 → 16 建 → 6 进服 → 采 → 落盘。"""
    stamp = time.strftime("%H:%M:%S")
    print("\n===== [%s] job=%d(%s) name=%s =====" % (stamp, job, JOB_NAME[job], name))
    rec_out = {"job": job, "jobName": JOB_NAME[job], "name": name, "steps": {}}

    auth = auth_login(args.host, args.port, args.user, args.password)
    rec_out["steps"]["auth"] = auth.hex() if auth else None
    if not auth:
        print("auth no reply")
        return rec_out

    s = GameSession(args.host, args.port, verbose=False).connect()
    try:
        rec = send_277(s, args.account_id, args.password)
        ok = bool(rec and rec["payload"][:1] == b"\x01")
        rec_out["steps"]["277"] = {"ok": ok,
                                   "hex": rec["payload"].hex() if rec else None}
        print("277:", "OK" if ok else "FAIL", rec["payload"].hex() if rec else "timeout")
        if not ok:
            return rec_out

        # 277 尾字节是高级密码状态：0 = 未设置，删角传空串即可
        payload = rec["payload"]
        rec_out["steps"]["securityPwState"] = payload[-1] if payload else None

        s.send(20)
        rec20 = s.wait_for(20, 6)
        roles = None
        if rec20:
            try:
                roles = parse_role_list(rec20["payload"])
            except ValueError as e:
                roles = {"parse_error": str(e), "hex": rec20["payload"].hex()}
        rec_out["steps"]["roleList"] = roles
        print("20:", json.dumps(roles, ensure_ascii=False)[:300])
        if not roles or not roles.get("roles"):
            print("角色列表为空或解析失败，终止本轮")
            return rec_out

        cur = roles["roles"][0]
        rec_out["steps"]["currentRole"] = cur
        print("当前角色:", cur["roleId"], cur["name"], "job", cur["job"], "Lv", cur["grade"])

        # ---- 删角（不可逆）----
        s.send(22, struct.pack(">i", cur["roleId"]) + sstr(""))
        rec22 = s.wait_for(22, 10)
        deleted = bool(rec22 and rec22["payload"][:1] == b"\x01")
        msg = ""
        if rec22 and not deleted:
            try:
                msg = R(rec22["payload"][1:]).s()
            except ValueError:
                msg = rec22["payload"][1:].decode("utf-8", "replace")
        rec_out["steps"]["deleteRole"] = {"ok": deleted,
                                          "hex": rec22["payload"].hex() if rec22 else None,
                                          "message": msg}
        print("22 删角:", "成功" if deleted else "失败 " + msg)
        if not deleted:
            return rec_out
        time.sleep(1.0)

        # ---- 建号 ----
        gender = 0
        hair = HAIR_MALE if gender == 0 else HAIR_FEMALE
        face = FACE_MALE if gender == 0 else FACE_FEMALE
        p16 = (sstr(name) + bytes([job, gender])
               + struct.pack(">h", hair) + struct.pack(">h", face))
        s.send(16, p16)
        rec17 = s.wait_for(17, 12)
        if rec17 is None:
            rec_out["steps"]["createRole"] = {"error": "cmd17 timeout"}
            print("16 建号: cmd17 超时")
            # 落盘删角结果，角色已没了，必须让调用方知道
            return rec_out
        res = rec17["payload"][0]
        created = {"result": res, "hex": rec17["payload"].hex()}
        if res == 1:
            r = R(rec17["payload"][1:])
            created["roleId"] = r.i32()
            created["mapName"] = r.s()
            created["name"] = r.s()
        else:
            try:
                created["message"] = R(rec17["payload"][1:]).s()
            except ValueError:
                created["message"] = rec17["payload"][1:].decode("utf-8", "replace")
        rec_out["steps"]["createRole"] = created
        print("16 建号:", json.dumps(created, ensure_ascii=False)[:300])
        if res != 1:
            return rec_out

        role_id = created["roleId"]
        time.sleep(0.6)

        # ---- 进服 + 采集 ----
        frames = enter_game(s, args.account_id, args.password, role_id, probe=args.probe)
        cmds = sorted({f["cmd"] for f in frames if f.get("cmd")})
        print("进服帧 %d 条 cmds=%s" % (len(frames), cmds))
        rec_out["steps"]["join"] = {"frames": len(frames), "cmds": cmds}
        rec_out["frames"] = [
            {"cmd": f["cmd"], "len": len(f["payload"]), "payload": f["payload"].hex()}
            for f in frames if f.get("cmd") not in (132, 133)
        ]

        skills = collect_skills(s, job, frames, deadline_s=args.skill_deadline)
        ok_levels = [x for x in skills["levels"] if x.get("name")]
        print("cmd129 命中 %d 条（技能 %d 个）" % (len(ok_levels), len(skills["mine"])))
        rec_out["skills"] = skills

        if not args.no_401:
            rec_out["sectTable"] = collect_sect_skill_table(s)

        # 顺手拉一遍角色属性/称号/生活技能，等级不同可能解锁新表
        extra = {}
        for cmd, key in ((39, "property"), (362, "titles"), (453, "lifeSkills")):
            s.send(cmd)
            r2 = s.wait_for(cmd, 4)
            extra[key] = ({"len": len(r2["payload"]), "hex": r2["payload"].hex()}
                          if r2 else {"error": "timeout"})
        rec_out["extra"] = extra
        return rec_out
    finally:
        s.close()


def inspect_only(args):
    auth = auth_login(args.host, args.port, args.user, args.password)
    print("auth:", auth.hex() if auth else "no reply")
    if not auth:
        return 1
    s = GameSession(args.host, args.port, verbose=False).connect()
    try:
        rec = send_277(s, args.account_id, args.password)
        print("277:", rec["payload"].hex() if rec else "timeout")
        s.send(20)
        rec20 = s.wait_for(20, 6)
        print("20:", json.dumps(parse_role_list(rec20["payload"]),
                               ensure_ascii=False) if rec20 else "timeout")
    finally:
        s.close()
    return 0


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=HOST_DEFAULT)
    ap.add_argument("--port", type=int, default=PORT_DEFAULT)
    ap.add_argument("--user", default=USER_DEFAULT)
    ap.add_argument("--pass", dest="password", default=PASS_DEFAULT)
    ap.add_argument("--account-id", type=int, default=ACC_DEFAULT)
    ap.add_argument("--stage", choices=("inspect", "one", "all"), default="inspect")
    ap.add_argument("--job", type=int, default=1)
    ap.add_argument("--name", default=None, help="角色名；缺省按 job 生成")
    ap.add_argument("--probe", type=float, default=6.0)
    ap.add_argument("--skill-deadline", type=float, default=40.0)
    ap.add_argument("--gap", type=float, default=85.0, help="两轮之间的等待秒数")
    ap.add_argument("--no-401", action="store_true")
    args = ap.parse_args(argv)

    if args.stage == "inspect":
        return inspect_only(args)

    jobs = [args.job] if args.stage == "one" else [1, 2, 3, 4, 5, 0]
    name_pool = ["无花客", "铁血郎", "天魔影", "逍遥子", "轩辕客", "tongtong"]
    results = []
    for idx, job in enumerate(jobs):
        name = args.name or name_pool[job]
        if job == 0:
            name = args.name or "tongtong"
        rec = run_cycle(args, job, name)
        results.append(rec)
        save("sect_cycle_job%d.json" % job, rec)
        if idx < len(jobs) - 1:
            print("等待 %.0f 秒释放会话锁..." % args.gap)
            time.sleep(args.gap)

    summary = [{"job": r["job"], "jobName": r["jobName"], "name": r["name"],
                "deleted": r["steps"].get("deleteRole", {}).get("ok"),
                "created": r["steps"].get("createRole", {}).get("roleId"),
                "skillHits": len([x for x in r.get("skills", {}).get("levels", [])
                                  if x.get("name")])}
               for r in results]
    save("sect_cycle_summary.json", summary)
    print(json.dumps(summary, ensure_ascii=False, indent=2))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
