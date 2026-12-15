#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""全图遍历采集原服所有可达地图的 NPC 与野怪（数量、种类、模型 objId/imgs、等级、血量、坐标）。

结果增量保存到 work/out/live_maps_audit.json。
"""

from __future__ import annotations

import json
import os
import struct
import sys
import time
from collections import Counter, deque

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

SCENES_PATH = os.path.join(BASE, "server", "config", "scenes.json")
OUT_PATH = os.path.join(BASE, "work", "out", "live_maps_audit.json")


def encode_move(x: int, y: int, direction: int = 2, action: int = 1) -> bytes:
    x = max(0, min(4095, int(x)))
    y = max(0, min(4095, int(y)))
    b0 = (((y >> 8) & 0x0F) << 4) | ((x >> 8) & 0x0F)
    b1 = x & 0xFF
    b2 = y & 0xFF
    b3 = ((direction & 0x07) << 5) | (action & 0x0F)
    return bytes([b0, b1, b2, b3])


def parse_cmd32(payload: bytes) -> dict:
    r = R(payload)
    is_new = r.u8()
    scene_id = r.i16()
    name = r.s()
    color_idx = r.u8()
    tips = r.s()
    return {"isNew": is_new, "sceneId": scene_id, "name": name, "colorIdx": color_idx, "tips": tips}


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
    return out


def parse_cmd45_err(payload: bytes) -> str:
    if not payload:
        return "empty"
    if payload[0] == 1:
        return "ok"
    try:
        r = R(payload[1:])
        return r.s()
    except Exception:
        return payload.hex()


class LiveCrawler:
    def __init__(self, user: str, pwd: str, account_id: int, role_id: int):
        self.user = user
        self.pwd = pwd
        self.account_id = account_id
        self.role_id = role_id
        self.s: GameSession | None = None
        self.cur_scene: int = 0
        self.cur_name: str = ""
        self.cur_pos: tuple[int, int] = (0, 0)
        self.is_dead: bool = False
        # 登录 Cmd9 里的野怪代表点：后续轮次没有 init_frames 时继续沿用，
        # 否则 has_monsters=False 会把网格步长放大到 700，扫描覆盖骤降。
        self._last_cmd9_items: list[dict] = []

        scn_raw = json.load(open(SCENES_PATH, encoding="utf-8"))
        self.scn_meta: dict[int, dict] = {int(k): v for k, v in scn_raw["scenes"].items()}
        # adj[from_scene][area_id] = to_scene
        self.adj: dict[int, dict[int, int]] = {}
        # edge_meta[(from, area)] = 客户端地图里的传送门中心坐标（原服 Cmd9 有时不带传送点）
        self.edge_meta: dict[tuple[int, int], dict] = {}
        for e in scn_raw["edges"]:
            self.adj.setdefault(int(e["from"]), {})[int(e["area"])] = int(e["to"])
            self.edge_meta[(int(e["from"]), int(e["area"]))] = e

        # 加载已有增量数据
        self.data: dict = {
            "scenes": {},
            "blocked_edges": [],
            "live_edges": {},
        }
        if os.path.exists(OUT_PATH):
            try:
                old = json.load(open(OUT_PATH, encoding="utf-8"))
                if isinstance(old, dict) and "scenes" in old:
                    self.data = old
            except Exception:
                pass

    def save(self) -> None:
        os.makedirs(os.path.dirname(OUT_PATH), exist_ok=True)
        tmp = OUT_PATH + ".tmp"
        with open(tmp, "w", encoding="utf-8") as f:
            json.dump(self.data, f, ensure_ascii=False, indent=2)
        os.replace(tmp, OUT_PATH)

    def connect(self) -> tuple[list[dict], list[dict]]:
        if self.s:
            self.s.close()
        auth = auth_login(DEFAULT_HOST, DEFAULT_PORT, self.user, self.pwd)
        if not auth:
            raise RuntimeError("auth_login failed")
        self.s = GameSession(DEFAULT_HOST, DEFAULT_PORT, verbose=False).connect()
        p277 = (
            struct.pack(">h", -1)
            + bytes([1, 9, 0, 64])
            + sstr(CHANNEL)
            + struct.pack(">i", self.account_id)
            + sstr(self.pwd)
        )
        self.s.send(277, p277)
        rec = self.s.wait_for(277, 10)
        if not rec or rec["payload"][:1] != b"\x01":
            raise RuntimeError("cmd277 failed")
        self.s.send(20)
        self.s.wait_for(20, 8)
        p6 = (
            bytes([1, 9, 0, 0x61])
            + sstr(CHANNEL)
            + struct.pack(">i", self.account_id)
            + sstr(self.pwd)
            + struct.pack(">i", self.role_id)
        )
        self.s.send(6, p6)
        init = self.s.pump(2.0)
        self.s.send(10)
        ready = self.s.pump(1.8)
        for f in init + ready:
            if f["cmd"] == 32:
                info = parse_cmd32(f["payload"])
                self.cur_scene = info["sceneId"]
                self.cur_name = info["name"]
            elif f["cmd"] == 10:
                p = parse_cmd10(f["payload"])
                self.cur_pos = (p["x"], p["y"])
                self.is_dead = bool(p["isDead"])
        print(f"[conn] connected: scene={self.cur_scene}({self.cur_name}) pos={self.cur_pos} dead={self.is_dead}")
        return init, ready

    def transfer(self, area_id: int) -> tuple[bool, str, list[dict]]:
        """发 Cmd 45 切换传送门，成功时自动发 Cmd 10 并返回收到的帧。"""
        assert self.s is not None
        # 原服传送门有距离校验：先走到传送点坐标再发 Cmd 45，否则服务端只重发当前场景
        sc = self.data["scenes"].get(str(self.cur_scene))
        portal = None
        if sc:
            portal = next((p for p in sc.get("portals", []) if int(p["area"]) == int(area_id)), None)
        if portal is None:
            # 回退到客户端 .scn 的传送门坐标：原服进图后 Cmd9 可能不再下发传送点，
            # 但 Cmd45 仍有距离校验，必须走到门坐标才生效。
            em = self.edge_meta.get((int(self.cur_scene), int(area_id)))
            if em and em.get("center"):
                portal = {"area": area_id, "x": int(em["center"][0]), "y": int(em["center"][1])}
        if portal:
            tx, ty = int(portal["x"]), int(portal["y"])
            sx, sy = self.cur_pos
            # 分段移动，避免一步瞬移被服务端丢弃；到位后留出服务端结算时间
            steps = max(1, (abs(tx - sx) + abs(ty - sy)) // 180)
            for i in range(1, steps + 1):
                self.s.send(133, encode_move(sx + (tx - sx) * i // steps, sy + (ty - sy) * i // steps))
                self.s.pump(0.1)
            self.cur_pos = (tx, ty)
            self.s.pump(0.5)
        self.s.send(45, bytes([int(area_id) & 0xFF]))
        end = time.time() + 6.0
        frames = []
        got32 = False
        err_msg = ""
        while time.time() < end:
            rec = self.s.recv_frame(0.5)
            if not rec:
                if got32:
                    break
                continue
            frames.append(rec)
            if rec["cmd"] == 45:
                msg = parse_cmd45_err(rec["payload"])
                if msg != "ok":
                    return False, msg, frames
            elif rec["cmd"] == 32:
                info = parse_cmd32(rec["payload"])
                self.cur_scene = info["sceneId"]
                self.cur_name = info["name"]
                got32 = True
                break
        if not got32:
            return False, err_msg or "timeout_cmd32", frames
        self.s.send(10)
        ready = self.s.pump(1.3)
        for f in ready:
            if f["cmd"] == 10:
                try:
                    p = parse_cmd10(f["payload"])
                    self.cur_pos = (p["x"], p["y"])
                    self.is_dead = bool(p["isDead"])
                except Exception:
                    pass
        return True, "ok", frames + ready

    def scan_current_scene(self, initial_frames: list[dict]) -> dict:
        """在当前场景做全图 AOI 扫描，采集完整 NPC + 野怪。"""
        assert self.s is not None
        sid = self.cur_scene
        # 登录恢复场景时 Cmd 9/132 可能略晚于登录回包，先补收一轮
        initial_frames = list(initial_frames) + self.s.pump(0.8)
        cmd9_items = []
        sprites: dict[int, dict] = {}

        def ingest(frames: list[dict]) -> int:
            added = 0
            for f in frames:
                cmd = f.get("cmd")
                pl = f["payload"]
                if cmd == 9:
                    try:
                        p9 = parse_cmd9(pl)
                        if p9["op"] == 0:
                            cmd9_items.extend(p9["items"])
                    except Exception:
                        pass
                elif cmd == 132:
                    try:
                        sp = parse_cmd132(pl)
                        if sp.get("spriteType") == 2 and sp.get("action") == 0:
                            if sp["id"] not in sprites:
                                added += 1
                            sprites[sp["id"]] = sp
                    except Exception:
                        pass
            return added

        ingest(initial_frames)

        # 本轮没有 Cmd9 时沿用上一次登录拿到的全量条目（同一角色同一场景）
        if cmd9_items:
            self._last_cmd9_items = list(cmd9_items)
        elif self._last_cmd9_items:
            cmd9_items = list(self._last_cmd9_items)
            ingest([])

        # 计算地图宽高（像素）
        meta = self.scn_meta.get(sid, {})
        w_px = int(meta.get("gw", 70)) * 20
        h_px = int(meta.get("gh", 60)) * 20
        if cmd9_items:
            max_x = max(it["x"] for it in cmd9_items)
            max_y = max(it["y"] for it in cmd9_items)
            w_px = max(w_px, max_x + 120)
            h_px = max(h_px, max_y + 120)

        # 判断是否有野怪（Cmd 9 中 id >= 10000000 的条目，或已有 canHit==1 的精灵）
        cmd9_mon_pts = [(it["x"], it["y"]) for it in cmd9_items if it["id"] >= 10000000]
        has_monsters = bool(cmd9_mon_pts) or any(v.get("canHit") == 1 for v in sprites.values())

        # 生成网格探测点
        # 视野半径约 400~450px，按 420px 步长覆盖全图；无怪地图（主城）只探 4 个象限中心确认是否有隐藏怪/远处NPC
        step = 300 if has_monsters else 700
        xs = list(range(200, max(201, w_px - 100), step))
        if not xs or xs[-1] < w_px - 220:
            xs.append(max(200, w_px - 180))
        ys = list(range(200, max(201, h_px - 100), step))
        if not ys or ys[-1] < h_px - 220:
            ys.append(max(200, h_px - 180))

        probe_pts: list[tuple[int, int]] = []
        # 优先扫 Cmd 9 怪物代表点
        for pt in cmd9_mon_pts:
            probe_pts.append(pt)
        # 蛇形网格扫描
        for row_i, y in enumerate(ys):
            row_xs = xs if row_i % 2 == 0 else list(reversed(xs))
            for x in row_xs:
                # 若与已规划点过近（< 180px）则跳过
                if any(abs(x - px) < 180 and abs(y - py) < 180 for px, py in probe_pts):
                    continue
                probe_pts.append((x, y))

        # 执行 Cmd 133 移动扫描
        for px, py in probe_pts:
            self.s.send(133, encode_move(px, py))
            got = self.s.pump(0.32)
            ingest(got)

        # 分类整理 NPC 与野怪
        npcs = sorted(
            [v for v in sprites.values() if v.get("canHit") == 0],
            key=lambda x: (x["id"], x["name"]),
        )
        mons = sorted(
            [v for v in sprites.values() if v.get("canHit") == 1],
            key=lambda x: (x["name"], x["id"]),
        )

        # 汇总野怪种类与数量
        mon_groups: dict[str, dict] = {}
        for m in mons:
            key = f"{m['name']}|obj={m['objId']}|imgs={m['imgs']}|lv={m['grade']}|hp={m['maxHp']}"
            g = mon_groups.setdefault(
                key,
                {
                    "name": m["name"],
                    "objId": m["objId"],
                    "imgs": m["imgs"],
                    "grade": m["grade"],
                    "maxHp": m["maxHp"],
                    "speed": m["speed"],
                    "count": 0,
                },
            )
            g["count"] += 1

        # 记录 Cmd 9 里的真实传送点
        portals = []
        for it in cmd9_items:
            if it["id"] <= -1000:
                area_id = -1000 - it["id"]
                portals.append({"area": area_id, "name": it["name"], "x": it["x"], "y": it["y"]})

        rec = {
            "sceneId": sid,
            "liveName": self.cur_name,
            "localName": meta.get("name", ""),
            "sizePx": [w_px, h_px],
            "probeCount": len(probe_pts),
            "portals": portals,
            "cmd9": cmd9_items,
            "npcCount": len(npcs),
            "npcs": [
                {
                    "id": v["id"],
                    "name": v["name"],
                    "x": v["x"],
                    "y": v["y"],
                    "objId": v["objId"],
                    "imgs": v["imgs"],
                    "grade": v["grade"],
                    "flags": v["flags"],
                }
                for v in npcs
            ],
            "monsterTotal": len(mons),
            "monsterGroups": sorted(mon_groups.values(), key=lambda x: (x["grade"], x["name"])),
            "monsters": [
                {
                    "id": v["id"],
                    "name": v["name"],
                    "x": v["x"],
                    "y": v["y"],
                    "objId": v["objId"],
                    "imgs": v["imgs"],
                    "grade": v["grade"],
                    "maxHp": v["maxHp"],
                    "speed": v["speed"],
                }
                for v in mons
            ],
        }
        # 每次扫描保留单次快照（跨会话精灵 id 会重分配，不能直接按 id 并集）；
        # 历史快照只记录各组数量，应用时取各次扫描的最大值逼近真实刷新量。
        old = self.data["scenes"].get(str(sid))
        snaps: list[dict] = []
        if old:
            snaps = list(old.get("snapshots") or [])
            # 登录恢复场景时下发不完整，保留旧的完整 NPC / 传送点
            if rec["npcCount"] == 0 and old.get("npcCount", 0) > 0:
                rec["npcs"] = old["npcs"]
                rec["npcCount"] = old["npcCount"]
            if not rec["portals"] and old.get("portals"):
                rec["portals"] = old["portals"]
            # 单轮扫描可能只覆盖局部 AOI；总数反而变少时保留更完整的一次结果
            if old.get("monsterTotal", 0) > rec["monsterTotal"]:
                rec["monsters"] = old.get("monsters") or rec["monsters"]
                rec["monsterGroups"] = old.get("monsterGroups") or rec["monsterGroups"]
                rec["monsterTotal"] = old["monsterTotal"]
        snaps.append(
            {
                "at": time.strftime("%Y-%m-%d %H:%M:%S"),
                "probes": len(probe_pts),
                "monsterTotal": len(mons),
                "groups": [[g["name"], int(g["count"])] for g in mon_groups.values()],
            }
        )
        rec["snapshots"] = snaps[-8:]
        self.data["scenes"][str(sid)] = rec
        self.save()
        print(
            f"[scan] {sid} {self.cur_name} (local={meta.get('name','')}) | "
            f"NPC={len(npcs)} MON={len(mons)} ({len(mon_groups)} kinds) | "
            f"portals={[p['area'] for p in portals]} probes={len(probe_pts)}"
        )
        return rec

    def find_path(self, src: int, dst: int, blocked: set[tuple[int, int]]) -> list[tuple[int, int, int]] | None:
        """BFS 找从 src 到 dst 的最短传送门路径 [(from_sid, area_id, to_sid), ...]。"""
        if src == dst:
            return []
        q = deque([(src, [])])
        vis = {src}
        while q:
            u, path = q.popleft()
            for area_id, v in self.adj.get(u, {}).items():
                if (u, area_id) in blocked:
                    continue
                if v == dst:
                    return path + [(u, area_id, v)]
                if v not in vis:
                    vis.add(v)
                    q.append((v, path + [(u, area_id, v)]))
        return None

    def navigate_to(self, target_sid: int, blocked: set[tuple[int, int]]) -> tuple[bool, list[dict]]:
        """沿最短路径传送到 target_sid。"""
        path = self.find_path(self.cur_scene, target_sid, blocked)
        if path is None:
            return False, []
        last_frames: list[dict] = []
        for u, area_id, expected_v in path:
            if self.cur_scene != u:
                return False, []
            ok, msg, frames = self.transfer(area_id)
            if not ok:
                blocked.add((u, area_id))
                self.data["blocked_edges"].append(
                    {"from": u, "area": area_id, "expectedTo": expected_v, "reason": msg}
                )
                self.save()
                print(f"[blocked] {u} area={area_id} -> {expected_v}: {msg}")
                return False, []
            # 记录原服真实连通边
            self.adj.setdefault(u, {})[area_id] = self.cur_scene
            self.data["live_edges"][f"{u}:{area_id}"] = self.cur_scene
            last_frames = frames
            # 如果中转图还没扫描过，顺路扫描！
            if str(self.cur_scene) not in self.data["scenes"]:
                self.scan_current_scene(last_frames)
        return self.cur_scene == target_sid, last_frames

    def run(self) -> int:
        init, ready = self.connect()
        start_scene = self.cur_scene
        if str(self.cur_scene) not in self.data["scenes"]:
            self.scan_current_scene(init + ready)

        # 构建所有从 1001 可达的候选地图集合
        reachable: list[int] = []
        q = deque([1001])
        vis = {1001}
        while q:
            u = q.popleft()
            reachable.append(u)
            for _, v in sorted(self.adj.get(u, {}).items()):
                if v not in vis:
                    vis.add(v)
                    q.append(v)

        blocked: set[tuple[int, int]] = {
            (e["from"], e["area"]) for e in self.data.get("blocked_edges", [])
        }

        print(f"[plan] total reachable scenes from 1001: {len(reachable)}, already scanned: {len(self.data['scenes'])}")

        # 贪心：每次选距离当前场景最近的未扫描目标
        max_retries = 3
        retries = 0
        while True:
            unvisited = [sid for sid in reachable if str(sid) not in self.data["scenes"]]
            if not unvisited:
                break
            # 找最近的未访问地图
            best_target = None
            best_len = 999999
            for cand in unvisited:
                p = self.find_path(self.cur_scene, cand, blocked)
                if p is not None and len(p) < best_len:
                    best_len = len(p)
                    best_target = cand
            if best_target is None:
                print(f"[done] remaining {len(unvisited)} scenes unreachable due to blocked edges: {unvisited}")
                break
            try:
                ok, frames = self.navigate_to(best_target, blocked)
                if ok and str(best_target) not in self.data["scenes"]:
                    self.scan_current_scene(frames)
                retries = 0
            except Exception as e:
                print(f"[err] {type(e).__name__}: {e}, reconnecting...")
                retries += 1
                if retries > max_retries:
                    print("[abort] too many consecutive errors")
                    break
                time.sleep(2.0)
                self.connect()

        # 最后把角色切回 1001（新手村）
        try:
            if self.cur_scene != 1001:
                print("[cleanup] returning to scene 1001...")
                self.navigate_to(1001, blocked)
        except Exception as e:
            print(f"[cleanup] warn: {e}")
        finally:
            if self.s:
                self.s.close()

        print(f"[finish] total scanned scenes: {len(self.data['scenes'])}, blocked edges: {len(self.data['blocked_edges'])}")
        return 0


if __name__ == "__main__":
    crawler = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    raise SystemExit(crawler.run())
