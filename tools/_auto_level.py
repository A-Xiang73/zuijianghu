# -*- coding: utf-8 -*-
r"""自动挂机升级（调度器 v3）。

用法:
    python tools/_auto_level.py --target 30
    python tools/_auto_level.py --target 40 --scene 1008 --max-hours 24
    python tools/_auto_level.py --target 50 --trial-secs 120 --no-trial

停止:
    New-Item work\out\auto_level.stop      （下一段开始前退出）

状态:
    work/out/auto_level.log               追加日志
    work/out/auto_level_progress.json     等级/经验/速率/ETA/击杀/死亡
    work/out/auto_level_tried.json        试水失败记录（该图需更高等级）
    work/out/auto_level_valid.json        已验证可打的图 + 最低安全等级
    work/out/auto_level.lock              单实例锁（PID）

设计:
    内层刷怪复用 tools/_farm_v6.py —— 它已验证能稳定击杀（逐只走位 + Cmd10
    回读服务端坐标 + 自愈重连）。外层只做四件事：
      1. 每段前重连读等级/经验（单账号会话锁，读和刷严格串行）
      2. 按等级挑最高档图；没验证过的图先跑试水段，死 1 次就记「需 grade+N」
      3. 分段跑 farm_v6，死亡超限拉黑降档
      4. 用相邻两次读到的经验算 exp/s 和到下一级的 ETA
"""
from __future__ import annotations

import argparse
import atexit
import json
import os
import re
import subprocess
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PY = sys.executable
FARM = os.path.join(BASE, "tools", "_farm_v6.py")
PROBE = os.path.join(BASE, "tools", "_diag_login_exp2.py")
OUT = os.path.join(BASE, "work", "out")
LOG = os.path.join(OUT, "auto_level.log")
PROG = os.path.join(OUT, "auto_level_progress.json")
TRIED = os.path.join(OUT, "auto_level_tried.json")
VALID = os.path.join(OUT, "auto_level_valid.json")
STATS = os.path.join(OUT, "auto_level_stats.json")
LOCK = os.path.join(OUT, "auto_level.lock")
STOP = os.path.join(OUT, "auto_level.stop")

# 按「最低等级」升序；pick_scene 取当前等级能进的最高档。
# 试水失败会自动把该图的 need 抬高，无需手工改这张表。
SCENE_PLAN = [
    {"scene": 1001, "from": 1,  "note": "试炼野外 Lv1-5"},
    {"scene": 1003, "from": 9,  "note": "五毒山 Lv9-11"},
    {"scene": 1006, "from": 13, "note": "陇血谷 Lv16-20"},
    {"scene": 1007, "from": 13, "note": "文笔峰 Lv15-17"},
    {"scene": 1008, "from": 17, "note": "夷陵庙 Lv19-20（93 只，Lv27 实测 ~10k/h）"},
    {"scene": 1019, "from": 19, "note": "燕子坞 Lv19-36（89 只，混合等级）"},
    {"scene": 1009, "from": 27, "note": "弱水河 Lv29-31（Lv25 实测 4 杀即死）"},
    {"scene": 1011, "from": 28, "note": "龙脉山 Lv28-31（55 只）"},
    {"scene": 1010, "from": 29, "note": "凤凰台 Lv30-32（90 只）"},
    {"scene": 1013, "from": 31, "note": "纵云峰1 Lv31-33"},
    {"scene": 1012, "from": 32, "note": "云雾岭 Lv32-34"},
    {"scene": 1014, "from": 35, "note": "纵云峰2 Lv32-34"},
]

SEG_SECS = 600        # 正常段时长
TRIAL_SECS = 150      # 试水段时长
DEATH_LIMIT = 2       # 正常段死亡达到即拉黑 + 取消验证
BLOCK_MIN = 30        # 拉黑时长（分钟）
EXPLORE_EVERY = 6     # 每隔 N 段拿一段去测次优图，防止选图锁死在旧数据上


def log(msg: str) -> None:
    line = time.strftime("%m-%d %H:%M:%S ") + msg
    print(line, flush=True)
    try:
        with open(LOG, "a", encoding="utf-8", newline="\n") as fh:
            fh.write(line + "\n")
    except OSError:
        pass


def load_json(path: str, default):
    try:
        with open(path, encoding="utf-8") as fh:
            return json.load(fh)
    except Exception:
        return default


def save_json(path: str, data) -> None:
    tmp = path + ".tmp"
    with open(tmp, "w", encoding="utf-8", newline="\n") as fh:
        json.dump(data, fh, ensure_ascii=False, indent=2)
    os.replace(tmp, path)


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
    os.makedirs(OUT, exist_ok=True)
    if os.path.exists(LOCK):
        old = load_json(LOCK, {})
        pid = int(old.get("pid", 0) or 0)
        if pid and pid_alive(pid):
            log(f"已有实例在跑 (PID {pid})，退出")
            return False
        log(f"清理过期锁 (PID {pid} 已死)")
    save_json(LOCK, {"pid": os.getpid(), "ts": int(time.time())})
    return True


def drop_lock() -> None:
    old = load_json(LOCK, {})
    if int(old.get("pid", 0) or 0) == os.getpid():
        try:
            os.remove(LOCK)
        except OSError:
            pass


def run(cmd: list[str], timeout: int) -> tuple[int, str]:
    env = dict(os.environ)
    env["PYTHONIOENCODING"] = "utf-8"
    try:
        p = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8",
                           errors="replace", timeout=timeout, env=env)
        return p.returncode, (p.stdout or "") + (p.stderr or "")
    except subprocess.TimeoutExpired:
        return -9, "timeout"
    except Exception as e:  # noqa: BLE001
        return -1, repr(e)


def read_status() -> dict:
    """登录读等级/经验（占账号约 3-5 秒，跑前必须没有刷怪进程）。"""
    rc, out = run([PY, PROBE], 180)
    g = re.search(r"grade (\d+)", out)
    e = re.search(r"exp (\d+) next (\d+)", out)
    m = re.search(r"money (\d+)", out)
    return {
        "rc": rc,
        "ts": time.time(),
        "grade": int(g.group(1)) if g else None,
        "exp": int(e.group(1)) if e else None,
        "next": int(e.group(2)) if e else None,
        "money": int(m.group(1)) if m else None,
        "raw": out[-300:],
    }


def run_farm(secs: int, scene: int, target: int) -> dict:
    rc, out = run([PY, FARM, str(secs), str(scene), str(target)], secs + 180)
    kills = [int(x) for x in re.findall(r"kills=(\d+)", out)]
    grades = [int(x) for x in re.findall(r"grade=(\d+)", out)]
    return {
        "rc": rc,
        "kills": max(kills) if kills else 0,
        "deaths": out.count("DEAD#"),
        "grade": max(grades) if grades else None,
        "tail": out[-400:],
    }


def scene_need(scene: int, tried: dict) -> int:
    return int(tried.get(str(scene), {}).get("need", 0) or 0)


def pick_scene(grade: int, blocked: dict, tried: dict, stats: dict,
               prefer: int | None, segments: int) -> int:
    """按实测经验/小时选图，不按「等级最高」选。

    这游戏高等级图怪少、血厚、分布散：1009 弱水河 Lv27 只有 ~5.5k exp/h，
    而 1008 夷陵庙同级还有 ~9k exp/h。谁快打谁，数据说话。
    """
    if prefer:
        return prefer
    now = time.time()
    rows = []
    for r in SCENE_PLAN:
        s = r["scene"]
        if grade < max(r["from"], scene_need(s, tried)):
            continue
        if blocked.get(s, 0) > now:
            continue
        rows.append(r)
    if not rows:
        return SCENE_PLAN[0]["scene"]

    measured = [r for r in rows if stats.get(str(r["scene"]), {}).get("rate")]
    if not measured:
        return rows[-1]["scene"]
    measured.sort(key=lambda r: stats[str(r["scene"])]["rate"], reverse=True)

    # 次优图定期复测一段：等级涨了，各图的相对收益会变
    if segments and segments % EXPLORE_EVERY == 0 and len(measured) >= 2:
        return measured[1]["scene"]

    # 同档位里还没测过的图，先跑试水段拿数据（只测离当前等级 8 级以内的图）
    def fresh_ok(s: int) -> bool:
        e = stats.get(str(s)) or {}
        if "rate" not in e:
            return True
        if e.get("rate"):
            return False
        # 试水 0 击杀的图，隔 3 级以上再给一次机会
        return grade - int(e.get("grade", 0) or 0) >= 3

    fresh = [r for r in rows if fresh_ok(r["scene"]) and r["from"] >= grade - 8]
    if fresh:
        return fresh[-1]["scene"]
    return measured[0]["scene"]


def note_of(scene: int) -> str:
    for r in SCENE_PLAN:
        if r["scene"] == scene:
            return r["note"]
    return ""


def need_trial(scene: int, grade: int, valid: dict) -> bool:
    """图只要验证过一次（任意等级）就不再试水 —— 等级越高只会更安全。"""
    return str(scene) not in valid


def write_progress(grade, exp, nxt, money, scene, kills, deaths,
                   exp_per_sec=None, eta_min=None) -> None:
    save_json(PROG, {
        "ts": int(time.time()),
        "grade": grade,
        "exp": exp,
        "next": nxt,
        "pct": round(100.0 * exp / nxt, 2) if nxt else None,
        "money": money,
        "scene": scene,
        "scene_note": note_of(scene),
        "kills": kills,
        "deaths": deaths,
        "exp_per_sec": round(exp_per_sec, 2) if exp_per_sec else None,
        "exp_per_hour": round(exp_per_sec * 3600) if exp_per_sec else None,
        "eta_min": round(eta_min, 1) if eta_min else None,
        "runtime_min": round((time.time() - STARTED) / 60.0, 1),
    })


STARTED = time.time()


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--target", type=int, default=30)
    ap.add_argument("--scene", default="auto")
    ap.add_argument("--max-hours", type=float, default=12.0)
    ap.add_argument("--trial-secs", type=int, default=TRIAL_SECS)
    ap.add_argument("--no-trial", action="store_true", help="跳过试水，直接按表开打")
    args = ap.parse_args()

    if not take_lock():
        return 1
    atexit.register(drop_lock)
    if os.path.exists(STOP):
        os.remove(STOP)

    deadline = time.time() + args.max_hours * 3600
    prefer = None if args.scene == "auto" else int(args.scene)
    blocked: dict[int, float] = {}
    tried: dict = load_json(TRIED, {})
    valid: dict = load_json(VALID, {"1001": 1, "1003": 9, "1006": 13, "1007": 15, "1008": 20})
    stats: dict = load_json(STATS, {
        "1008": {"rate": 9500.0, "ts": int(time.time()), "grade": 27, "kills": 0},
        "1009": {"rate": 5522.0, "ts": int(time.time()), "grade": 27, "kills": 0},
    })
    total_kills = total_deaths = 0
    prev = None            # 上一次读到的 (grade, exp, ts)，用来算速率
    rate = None            # exp/s，跨段平滑
    last_scene = None      # 上一段打的是哪张图，用来把经验增量记到它头上
    last_kills = 0
    segments = 0

    log(f"启动 target=Lv{args.target} scene={args.scene} trial={args.trial_secs}s "
        f"max={args.max_hours}h pid={os.getpid()}")

    while True:
        if stopped():
            log("收到 stop 文件，退出")
            return 0
        if time.time() >= deadline:
            log("到达最长运行时间，退出")
            return 0

        st = read_status()
        if not st.get("grade"):
            log(f"读等级失败 rc={st['rc']}，30 秒后重试")
            time.sleep(30)
            continue
        grade, exp, nxt, money = st["grade"], st["exp"], st["next"], st["money"]

        # 经验速率：只在同一等级内计算，避免升级后 exp 归零把速率算成负数
        if prev and prev[0] == grade and exp and prev[1] is not None:
            dt = max(1.0, st["ts"] - prev[2])
            dexp = exp - prev[1]
            if dexp >= 0:
                inst = dexp / dt
                rate = inst if rate is None else rate * 0.6 + inst * 0.4
                # 记到上一段那张图头上，作为选图依据
                if last_scene:
                    inst_h = inst * 3600.0          # 统一按「经验/小时」存
                    old = stats.get(str(last_scene), {}).get("rate")
                    stats[str(last_scene)] = {
                        "rate": round(inst_h if old is None else old * 0.5 + inst_h * 0.5, 1),
                        "ts": int(time.time()),
                        "grade": grade,
                        "kills": last_kills,
                    }
                    save_json(STATS, stats)
        prev = (grade, exp, st["ts"])
        eta = (nxt - exp) / rate / 60.0 if rate and nxt and rate > 0 else None
        eta_s = f" ETA {eta:.0f}min" if eta else ""
        log(f"当前 Lv{grade} exp={exp}/{nxt} money={money}{eta_s}")

        if grade >= args.target:
            log(f"达到目标等级 Lv{grade}，收工 kills={total_kills} deaths={total_deaths}")
            write_progress(grade, exp, nxt, money, 0, total_kills, total_deaths, rate, eta)
            return 0

        scene = pick_scene(grade, blocked, tried, stats, prefer, segments)
        tgt = min(grade + 2, args.target)

        # 试水：没在「当前等级或更低」验证过的图，先打一小段看会不会死
        if not prefer and not args.no_trial and need_trial(scene, grade, valid):
            t = min(args.trial_secs, int(deadline - time.time()))
            if t < 45:
                log("剩余时间不足以试水，退出")
                return 0
            log(f"试水 scene={scene} {note_of(scene)} Lv{grade} 时长{t}s")
            r = run_farm(t, scene, tgt)
            last_scene, last_kills = scene, r["kills"]
            segments += 1
            total_kills += r["kills"]
            total_deaths += r["deaths"]
            if r["deaths"] > 0:
                need = max(grade + 2, scene_need(scene, tried))
                tried[str(scene)] = {"need": need, "grade": grade,
                                     "deaths": r["deaths"], "kills": r["kills"],
                                     "ts": int(time.time())}
                save_json(TRIED, tried)
                blocked[scene] = time.time() + BLOCK_MIN * 60
                log(f"试水失败 {scene}: Lv{grade} 死 {r['deaths']} 次，"
                    f"记为该图需 Lv{need}，回退低档图")
                write_progress(grade, exp, nxt, money, scene,
                               total_kills, total_deaths, rate, eta)
                time.sleep(2)
                continue
            if r["kills"] <= 0 and t >= 90:
                # 0 击杀说明这张图当前进不去或怪够不着，记 0 收益别反复试
                stats[str(scene)] = {"rate": 0.0, "ts": int(time.time()),
                                     "grade": grade, "kills": 0}
                save_json(STATS, stats)
                log(f"试水无击杀 {scene}，记 0 收益，1 小时后再试")
                blocked[scene] = time.time() + 60 * 60
                time.sleep(2)
                continue
            valid[str(scene)] = grade
            save_json(VALID, valid)
            log(f"试水通过 {scene}: Lv{grade} kills={r['kills']} deaths=0")
            # 试水已消耗时间，直接进入下一轮（下一轮跑整段）
            write_progress(grade, exp, nxt, money, scene,
                           total_kills, total_deaths, rate, eta)
            time.sleep(2)
            continue

        seg = min(SEG_SECS, int(deadline - time.time()))
        if seg < 60:
            log("剩余时间不足 60 秒，退出")
            return 0
        log(f"段启动 scene={scene} {note_of(scene)} 目标Lv{tgt} 时长{seg}s")

        r = run_farm(seg, scene, tgt)
        last_scene, last_kills = scene, r["kills"]
        segments += 1
        total_kills += r["kills"]
        total_deaths += r["deaths"]
        log(f"段结束 rc={r['rc']} kills={r['kills']} deaths={r['deaths']} "
            f"累计kills={total_kills}")

        if r["deaths"] >= DEATH_LIMIT and not prefer:
            blocked[scene] = time.time() + BLOCK_MIN * 60
            if int(valid.get(str(scene), 0) or 0) >= grade:
                valid.pop(str(scene), None)
                save_json(VALID, valid)
            log(f"  {scene} 单段死亡 {r['deaths']} 次，拉黑 {BLOCK_MIN} 分钟")

        write_progress(grade, exp, nxt, money, scene, total_kills, total_deaths, rate, eta)
        time.sleep(2)


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except KeyboardInterrupt:
        log("手动中断")
        raise SystemExit(130)
