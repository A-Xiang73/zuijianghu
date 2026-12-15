# -*- coding: utf-8 -*-
r"""自动挂机升级：无人值守跑完整个等级段。

用法:
    python tools/_auto_level.py --target 30 --scene 1008 --max-hours 12
    python tools/_auto_level.py --target 40 --scene auto

停止:
    New-Item work\out\auto_level.stop   （下一轮循环内自动退出）
    Ctrl+C

状态文件:
    work/out/auto_level.log             追加日志
    work/out/auto_level_progress.json   等级/经验/速率/ETA/死亡数
    work/out/auto_level.lock            单实例锁（PID）
"""
from __future__ import annotations

import argparse
import atexit
import json
import math
import os
import struct
import subprocess
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import (encode_move, parse_cmd10, parse_cmd132,  # noqa: E402
                              parse_cmd32)
from _probe_fight import attack_payload, lead_payload  # noqa: E402
from zjh_game_client import R  # noqa: E402

# _farm_spawns 在 import 时按 sys.argv 取 [seconds] [scene]，这里只借它的 connect/parse_cmd140。
_argv_backup = sys.argv
sys.argv = [sys.argv[0]]
from _farm_spawns import connect, parse_cmd140, step_move  # noqa: E402
sys.argv = _argv_backup

OUT = os.path.join(BASE, "work", "out")
LOG = os.path.join(OUT, "auto_level.log")
PROG = os.path.join(OUT, "auto_level_progress.json")
LOCK = os.path.join(OUT, "auto_level.lock")
STOP = os.path.join(OUT, "auto_level.stop")

# 刷怪图按「可尝试的最低等级」排序，列表顺序即难度顺序。
# 实测：Lv22-24 在 1009 弱水河会死（怪 Lv29-31），1008 夷陵庙 0 死亡；
# 所以脚本会先试最高档，死了就拉黑 30 分钟退回低档，等升级后再试。
SCENE_PLAN = [
    {"scene": 1001, "from": 1},    # 试炼野外 Lv1-5
    {"scene": 1003, "from": 9},    # 五毒山 Lv9-11
    {"scene": 1006, "from": 13},   # 陇血谷 Lv16-20
    {"scene": 1007, "from": 13},   # 文笔峰 Lv15-17
    {"scene": 1008, "from": 17},   # 夷陵庙 Lv19-30（Lv23-24 已实测安全）
    {"scene": 1009, "from": 25},   # 弱水河 Lv29-31（Lv24 实测会死）
    {"scene": 1012, "from": 30},   # 云雾岭 Lv32-34
    {"scene": 1013, "from": 33},   # 纵云峰1 Lv31-33
    {"scene": 1014, "from": 35},   # 纵云峰2 Lv32-34
]
CYCLE_SECS = 240          # 每轮打怪时长，结束后重连刷新经验条
RETRY_MAX = 30            # 连续连接失败上限
DEATH_WINDOW = 600        # 死亡统计窗口（秒）
DEATH_LIMIT = 5           # 窗口内死亡次数达到即降级换图
BLOCK_MIN = 30            # 某图死过之后拉黑多少分钟

STATS = {"kills": 0, "deaths": 0, "cycles": 0, "conn_lost": 0, "started": 0, "deaths_ts": []}


def log(msg: str) -> None:
    line = time.strftime("%m-%d %H:%M:%S ") + msg
    print(line, flush=True)
    try:
        with open(LOG, "a", encoding="utf-8", newline="\n") as fh:
            fh.write(line + "\n")
    except OSError:
        pass


def stopped() -> bool:
    return os.path.exists(STOP)


def pid_alive(pid: int) -> bool:
    try:
        out = subprocess.run(
            ["tasklist", "/FI", f"PID eq {pid}", "/NH"],
            capture_output=True, text=True, timeout=10,
        ).stdout
        return str(pid) in out and "python" in out.lower()
    except Exception:
        return False


def take_lock() -> bool:
    if os.path.exists(LOCK):
        try:
            old = json.load(open(LOCK, encoding="utf-8"))
            pid = int(old.get("pid", 0))
        except Exception:
            pid = 0
        if pid and pid_alive(pid):
            log(f"已有实例在跑 (PID {pid})，退出")
            return False
        log(f"清理过期锁 (PID {pid} 已死)")
    os.makedirs(OUT, exist_ok=True)
    with open(LOCK, "w", encoding="utf-8") as fh:
        json.dump({"pid": os.getpid(), "ts": int(time.time())}, fh)
    return True


def drop_lock() -> None:
    try:
        if os.path.exists(LOCK):
            old = json.load(open(LOCK, encoding="utf-8"))
            if int(old.get("pid", 0)) == os.getpid():
                os.remove(LOCK)
    except Exception:
        pass


def parse_login(frames: list[dict]) -> dict:
    """Cmd7 登录回包：grade / exp / next / money。"""
    for f in frames:
        if f["cmd"] != 7:
            continue
        try:
            r = R(f["payload"])
            r.u8(); r.u8(); r.u8(); r.i16()
            r.s(); r.s()
            r.i32(); r.i32(); r.s()
            r.i32(); r.i32(); r.i32()
            r.i32(); r.i32()
            r.u8(); r.u8(); r.u8(); r.u8()
            r.i64(); r.i64(); r.i64()
            grade = r.u8()
            if grade <= 30:
                mark = r.i32()
                if mark < 262143:
                    r.s(); r.s(); r.s()
            exp = r.i64(); nxt = r.i64(); money = r.i64()
            return {"grade": grade, "exp": exp, "next": nxt, "money": money}
        except Exception:
            return {}
    return {}


def parse_cmd77(p: bytes) -> list[dict]:
    """驿站菜单：u8 条数 + {u8 idx, str 名称, i32 铜钱, i16 等级}。"""
    r = R(p)
    cnt = r.u8()
    rows = []
    for _ in range(cnt):
        rows.append({"idx": r.u8(), "name": r.s(), "money": r.i32(), "minGrade": r.i16()})
    return rows


def scene_idx(c) -> dict:
    """liveName -> sceneId，用于把传送门名称还原成目标图。"""
    m = {}
    for sid, sc in c.data.get("scenes", {}).items():
        nm = sc.get("liveName") or sc.get("localName")
        if nm:
            m[nm] = int(sid)
    return m


def portals_of(c, sid: int) -> list[tuple[int, int]]:
    sc = c.data.get("scenes", {}).get(str(sid)) or {}
    idx = scene_idx(c)
    out = []
    for p in sc.get("portals") or []:
        nm = str(p.get("name") or "").replace("传送至", "").strip()
        tgt = idx.get(nm)
        if tgt:
            out.append((int(p["area"]), tgt))
    return out


def bfs(c, start: int, goal: int, bad: set[tuple[int, int]]) -> list[tuple[int, int]] | None:
    from collections import deque
    q = deque([start])
    prev = {start: None}
    while q:
        s = q.popleft()
        if s == goal:
            break
        for area, tgt in portals_of(c, s):
            if (s, area) in bad or tgt in prev:
                continue
            prev[tgt] = (s, area)
            q.append(tgt)
    if goal not in prev:
        return None
    path = []
    cur = goal
    while prev.get(cur) is not None:
        s, area = prev[cur]
        path.append((s, area))
        cur = s
    return list(reversed(path))


def walk(c, tx: int, ty: int, stop: int = 26, step: int = 60) -> bool:
    """走位必须每步用 Cmd10 回读服务端真实坐标。

    盲走（只更新本地 cur_pos）会和服务器位置漂移，之后 Cmd136 因距离校验
    全部静默——这是此前 0 击杀的直接原因。step_move 每步 120px 后回读。
    """
    return step_move(c, tx, ty)


def station_to(c, target_name: str) -> bool:
    """用当前图的千里脚（驿站 NPC）传送——1032 等深处没有连回程的门时用。"""
    sc = c.data.get("scenes", {}).get(str(c.cur_scene)) or {}
    npc = next((n for n in sc.get("npcs") or [] if n.get("name") == "千里脚"), None)
    if not npc:
        return False
    walk(c, int(npc["x"]), int(npc["y"]))
    c.s.backlog.clear()
    c.s.send(77, struct.pack(">i", int(npc["id"])))
    rows = []
    for f in c.s.pump(2.0):
        if f["cmd"] == 77:
            try:
                rows = parse_cmd77(f["payload"])
            except Exception:
                rows = []
    hit = next((r for r in rows if r["name"] == target_name), None)
    if not hit:
        return False
    log(f"  千里脚 -> {target_name} (idx {hit['idx']}, 需 Lv{hit['minGrade']})")
    c.s.backlog.clear()
    c.s.send(8, bytes([2]) + struct.pack(">i", int(npc["id"])) + bytes([hit["idx"] & 0xFF]))
    for f in c.s.pump(6.0):
        if f["cmd"] == 32:
            i = parse_cmd32(f["payload"])
            c.cur_scene, c.cur_name = i["sceneId"], i["name"]
            return True
    return False


def goto(c, target: int, bad: set[tuple[int, int]]) -> bool:
    for _ in range(16):
        if c.cur_scene == target:
            return True
        path = bfs(c, c.cur_scene, target, bad)
        if path:
            s, area = path[0]
            ok, msg, _ = c.transfer(area)
            if c.cur_scene == s:
                bad.add((s, area))
                log(f"  门 {s}:{area} 被拦 ({msg or 'timeout'})")
                if not station_to(c, "南京外城"):
                    return c.cur_scene == target
            continue
        if not station_to(c, "南京外城"):
            return c.cur_scene == target
    return c.cur_scene == target


def read_dead(c) -> bool:
    c.s.backlog.clear()
    c.s.send(10)
    for f in c.s.pump(0.45):
        if f["cmd"] == 10:
            try:
                return bool(parse_cmd10(f["payload"])["isDead"])
            except Exception:
                return False
    return False


def kill_one(c, m: dict, hp: int) -> bool:
    base = int(m.get("maxHp") or hp or 1)
    silent = 0
    stall = 0
    prev = hp
    for i in range(50):
        sx, sy = c.cur_pos
        # 服务端 Cmd136 的距离校验依赖「最近一次 Cmd133 里携带的坐标」。
        # 登录后原地不动直接攻击会被全部静默丢弃；每 6 次攻击补一个
        # 服务端按 10px 粒度逐步处理 Cmd133，单发大跨度包会被整包丢弃。
        # 每 6 次攻击补 4 个朝目标的 10px 小步，攻击就恢复命中
        # （diag 实测：不走位 10 次全空 → 补 4 个 10px 包后连续命中）。
        if i % 6 == 0:
            # 4 个 10px 小步朝目标靠近（大跨度单包会被整包丢弃）。
            # 必须朝目标方向：此前固定右移会让角色每组远离 40px，
            # 几组之后超出攻击距离，50 次攻击只剩第 1 次命中。
            dx, dy = int(m["x"]) - sx, int(m["y"]) - sy
            L = max(1, max(abs(dx), abs(dy)))
            for k in range(1, 5):
                c.s.send(133, encode_move(sx + int(dx * 10 * k / L), sy + int(dy * 10 * k / L)))
                c.s.pump(0.28)
            # diag 对照实验里唯一多出的动作：Cmd10 心跳。不发它时
            # 同一坐标连续 10 次攻击全空，发了以后第 2 次就命中。
            c.s.backlog.clear()
            c.s.send(10)
            c.s.pump(0.5)
            sx, sy = c.cur_pos
        c.s.send(143, lead_payload()); c.s.pump(0.02)
        c.s.send(136, attack_payload(int(m["id"]), m["x"], m["y"], sx, sy))
        frames = c.s.pump(0.24)
        # 服务端在高负载图会丢部分回包，但只要有任意非 133 帧就说明链路正常。
        if any(f["cmd"] != 133 for f in frames):
            silent = 0
        else:
            silent += 1
        if silent >= 20:
            raise ConnectionError("attack got no reply")
        for f in frames:
            if f["cmd"] == 140:
                st = parse_cmd140(f["payload"])
                if st and int(st["id"]) == int(m["id"]) and 0 <= int(st["hp"]) <= base:
                    hp = int(st["hp"])
            elif f["cmd"] == 132:
                # 野怪会巡逻，扫描时的坐标很快过期；132 是精灵状态推送，
                # action=0 时带最新 x/y/hp，跟着它修正目标坐标才能持续命中。
                try:
                    sp = parse_cmd132(f["payload"])
                except Exception:
                    continue
                if sp.get("action") == 0 and int(sp.get("id", -1)) == int(m["id"]):
                    m["x"], m["y"] = int(sp["x"]), int(sp["y"])
                    if sp.get("hp") is not None:
                        hp = int(sp["hp"])
        if hp <= 0:
            return True
        if hp == prev:
            stall += 1
            if stall >= 12:      # 血量长时间不动：目标已死或已走远，换下一只
                log(f"  放弃目标 {m['id']} {m.get('name')} hp={hp}/{base} stall={stall}")
                return False
        else:
            stall, prev = 0, hp
    log(f"  攻击上限 {m['id']} {m.get('name')} hp={hp}/{base}")
    return False


def revive(c):
    c.s.backlog.clear()
    c.s.send(40, bytes([0, 0]))
    c.s.pump(2.0)
    c.s.close()
    time.sleep(1.5)


def farm_cycle(c, frames: list[dict], deadline: float) -> bool:
    """在当前图打 CYCLE 秒。返回 False 表示连接已断，需要重连。"""
    kills_at_start = STATS["kills"]
    rec = c.scan_current_scene(frames)
    mons = [m for m in (rec.get("monsters") or [])
            if not str(m.get("name", "")).startswith(("【精】", "[精]"))]
    px, py = c.cur_pos
    mons.sort(key=lambda v: math.hypot(v["x"] - px, v["y"] - py))
    log(f"  扫描 {c.cur_scene} {c.cur_name} 怪={len(mons)} 累计 kills={STATS['kills']}")
    for m in mons:
        if time.time() >= deadline or stopped():
            return True
        try:
            # 和 farm_v6 一致：先逐步走位（每步 Cmd10 回读服务端坐标）。
            # 跳过「看着近就直接打」的捷径——服务端位置与本地坐标漂移时，
            # 50 次 Cmd136 只有 1 次能通过距离校验。
            walked = walk(c, m["x"] + 8, m["y"] + 8)
            if not walked and math.hypot(m["x"] - c.cur_pos[0], m["y"] - c.cur_pos[1]) > 130:
                continue
            killed = kill_one(c, m, int(m.get("maxHp") or 1))
            dead = read_dead(c)
        except (ConnectionError, OSError, TimeoutError) as e:
            STATS["conn_lost"] += 1
            log(f"  连接丢失: {e}")
            return False
        if killed:
            STATS["kills"] += 1
            if STATS["kills"] % 10 == 0:
                log(f"  kills={STATS['kills']} deaths={STATS['deaths']}")
        if dead:
            STATS["deaths"] += 1
            STATS["deaths_ts"].append(time.time())
            log(f"  死亡#{STATS['deaths']} 于 kill#{STATS['kills']}，复活")
            revive(c)
            return False
        if STATS["kills"] != kills_at_start and STATS["kills"] % 10 == 0:
            return True          # 回到外层刷新经验条
    return True


def write_progress(info: dict, scene: int, rate: float, eta_min: float) -> None:
    data = {
        "ts": int(time.time()),
        "grade": info.get("grade"),
        "exp": info.get("exp"),
        "next": info.get("next"),
        "pct": round(100.0 * info.get("exp", 0) / info["next"], 2) if info.get("next") else None,
        "money": info.get("money"),
        "scene": scene,
        "kills": STATS["kills"],
        "deaths": STATS["deaths"],
        "cycles": STATS["cycles"],
        "conn_lost": STATS["conn_lost"],
        "exp_per_sec": round(rate, 2),
        "eta_min": round(eta_min, 1),
        "runtime_min": round((time.time() - STATS["started"]) / 60.0, 1),
    }
    tmp = PROG + ".tmp"
    with open(tmp, "w", encoding="utf-8", newline="\n") as fh:
        json.dump(data, fh, ensure_ascii=False, indent=2)
    os.replace(tmp, PROG)


def pick_scene(grade: int, blocked: dict[int, float], prefer: int | None) -> int:
    if prefer:
        return prefer
    now = time.time()
    rows = [r["scene"] for r in SCENE_PLAN
            if grade >= r["from"] and blocked.get(r["scene"], 0) <= now]
    return rows[-1] if rows else SCENE_PLAN[-1]["scene"]


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--target", type=int, default=30)
    ap.add_argument("--scene", default="auto")
    ap.add_argument("--max-hours", type=float, default=12.0)
    args = ap.parse_args()

    if not take_lock():
        return 1
    atexit.register(drop_lock)
    for p in (STOP,):
        if os.path.exists(p):
            os.remove(p)

    STATS["started"] = time.time()
    deadline = STATS["started"] + args.max_hours * 3600
    prefer = None if args.scene == "auto" else int(args.scene)
    bad: set[tuple[int, int]] = set()
    blocked: dict[int, float] = {}
    last_exp, last_ts = None, None
    fail = 0

    log(f"启动 target=Lv{args.target} scene={args.scene} max={args.max_hours}h pid={os.getpid()}")
    while True:
        if stopped():
            log("收到 stop 文件，退出")
            return 0
        if time.time() >= deadline:
            log("到达最长运行时间，退出")
            return 0

        try:
            c, frames = connect()
        except Exception as e:
            fail += 1
            log(f"连接失败({fail}/{RETRY_MAX}): {e}")
            if fail >= RETRY_MAX:
                log("连续连接失败过多，退出")
                return 1
            time.sleep(min(60, 5 * fail))
            continue
        fail = 0
        info = parse_login(frames)
        grade = int(info.get("grade") or 0)
        log(f"登录 场景={c.cur_scene}({c.cur_name}) Lv{grade} exp={info.get('exp')}/{info.get('next')}")

        if grade >= args.target:
            log(f"达到目标等级 Lv{grade}，收工 kills={STATS['kills']} deaths={STATS['deaths']}")
            write_progress(info, c.cur_scene, 0.0, 0.0)
            c.s.close()
            return 0

        # 经验速率（跨轮差分，避免单轮抖动）
        now = time.time()
        if last_exp is not None and now > last_ts and info.get("exp") is not None:
            rate = max(0.0, (info["exp"] - last_exp) / max(1.0, now - last_ts))
        else:
            rate = 0.0
        if info.get("exp") is not None:
            last_exp, last_ts = info["exp"], now
        left = max(0, int(info.get("next", 0)) - int(info.get("exp", 0)))
        eta = left / rate / 60.0 if rate > 0.5 else 9999
        write_progress(info, c.cur_scene, rate, eta)

        scene = pick_scene(grade, blocked, prefer)
        if c.is_dead:
            log("  登录时已死亡，先复活")
            revive(c)
            c, frames = connect()

        if c.cur_scene != scene:
            log(f"  前往 {scene}")
            if not goto(c, scene, bad):
                log(f"  无法到达 {scene}，原地刷")
            c.s.close(); time.sleep(1.0)
            continue

        # 生存保护：窗口内死太多次就换低等级图
        STATS["deaths_ts"] = [t for t in STATS["deaths_ts"] if now - t < DEATH_WINDOW]
        if len(STATS["deaths_ts"]) >= DEATH_LIMIT:
            log(f"  {scene} 死亡过多，拉黑 {BLOCK_MIN} 分钟")
            blocked[scene] = time.time() + BLOCK_MIN * 60
            bad.clear()
            c.s.close(); time.sleep(1.0)
            STATS["deaths_ts"].clear()
            continue

        STATS["cycles"] += 1
        deaths_before = STATS["deaths"]
        ok = farm_cycle(c, frames, min(time.time() + CYCLE_SECS, deadline))
        if STATS["deaths"] > deaths_before and not prefer:
            blocked[scene] = time.time() + BLOCK_MIN * 60
            log(f"  {scene} 本轮死人，拉黑 {BLOCK_MIN} 分钟，换低档图")
        try:
            c.s.close()
        except Exception:
            pass
        time.sleep(0.8)


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except KeyboardInterrupt:
        log("手动中断")
        raise SystemExit(130)
