# -*- coding: utf-8 -*-
"""多场景 NPC 任务菜单批量采集（走门 + 重连全量刷新）。

用法：
    python tools/_collect_quests_multi.py 1002 1001 1003
    python tools/_collect_quests_multi.py all

输出 work/out/npc_quests_all.json，key = "<scene>:<npcId>"。
已采过的 NPC 默认跳过（--force 重采）。
每 220 秒主动重连一次，避免服务端约 450 秒断线。
"""
import json
import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd32  # noqa: E402
from _probe_npc_quests import parse_menu, parse_talk  # noqa: E402

AUDIT = os.path.join(BASE, "work", "out", "live_maps_audit.json")
OUT = os.path.join(BASE, "work", "out", "npc_quests_all.json")

# 20 级下已确认可达的场景（含主城）
DEFAULT_SCENES = [1001, 1002, 1003, 1004, 1005, 1006, 1007, 1008,
                  1009, 1010, 1011, 1012, 1013, 1014, 1015, 1016, 1019]


def new_conn() -> LiveCrawler:
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    c.connect()
    return c


def walk_near(c: LiveCrawler, tx: int, ty: int) -> None:
    sx, sy = c.cur_pos
    n = max(1, (abs(tx - sx) + abs(ty - sy)) // 120)
    for k in range(1, n + 1):
        c.s.send(133, encode_move(sx + (tx - sx) * k // n, sy + (ty - sy) * k // n))
        c.s.pump(0.08)
    c.cur_pos = (tx, ty)
    c.s.pump(0.45)


def goto(c: LiveCrawler, scene: int) -> bool:
    """走门到目标场景，到点后重连拿全量精灵数据。"""
    if c.cur_scene == scene:
        return True
    ok, _ = c.navigate_to(scene, set())
    if not ok or c.cur_scene != scene:
        print(f"  [nav] {scene} failed, at {c.cur_scene}", flush=True)
        return False
    # 切图后 AOI 不全，断开重连让服务端下发 Cmd9 全量
    c.s.close()
    time.sleep(1.2)
    c.connect()
    time.sleep(0.6)
    return c.cur_scene == scene


def main() -> int:
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    force = "--force" in sys.argv
    if not args or args[0] == "all":
        scenes = DEFAULT_SCENES
    else:
        scenes = [int(a) for a in args]

    data = {}
    if os.path.exists(OUT):
        try:
            data = json.load(open(OUT, encoding="utf-8"))
        except Exception:
            data = {}
    audit = json.load(open(AUDIT, encoding="utf-8"))

    c = new_conn()
    t_conn = time.time()
    for scene in scenes:
        npcs = audit["scenes"].get(str(scene), {}).get("npcs", [])
        if not npcs:
            print(f"[skip] scene {scene} no npcs", flush=True)
            continue
        print(f"[scene] {scene} npcs={len(npcs)} at={c.cur_scene}", flush=True)
        if not goto(c, scene):
            continue
        t_conn = time.time()
        for n in npcs:
            key = f"{scene}:{n['id']}"
            if not force and key in data:
                continue
            if time.time() - t_conn > 220:
                c.s.close()
                time.sleep(2.0)
                c = new_conn()
                t_conn = time.time()
                if c.cur_scene != scene:
                    print(f"  [recon] back at {c.cur_scene}, re-goto {scene}", flush=True)
                    if not goto(c, scene):
                        break
            walk_near(c, int(n["x"]), int(n["y"]))
            c.s.backlog.clear()
            c.s.send(120, struct.pack(">i", int(n["id"])))
            fr = c.s.pump(2.2)
            got = [f for f in fr if f["cmd"] == 120]
            if not got:
                print(f"  {n['id']} {n['name']} no-menu cmds={sorted({f['cmd'] for f in fr})}", flush=True)
                data[key] = {"scene": scene, "id": n["id"], "name": n["name"],
                             "x": n["x"], "y": n["y"],
                             "flags": n.get("flags") or [], "menu": None, "talk": {}}
                json.dump(data, open(OUT, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
                continue
            menu = parse_menu(got[0]["payload"])
            # 只取 qid>1000 的真任务；qid<=1000 是活动/功能槽（如龙门阵 id=1）
            qids = [q["id"] for g in menu["groups"] for q in g["quests"] if q["id"] > 1000]
            print(f"  {n['id']} {n['name']} greet={menu['greeting'][:26]!r} quests={len(qids)}", flush=True)
            talk = {}
            for qid in qids[:40]:
                c.s.backlog.clear()
                c.s.send(121, struct.pack(">ii", int(n["id"]), qid))
                tr = c.s.pump(1.6)
                tg = [f for f in tr if f["cmd"] == 121]
                if tg:
                    talk[str(qid)] = parse_talk(tg[0]["payload"])
            data[key] = {"scene": scene, "id": n["id"], "name": n["name"],
                         "x": n["x"], "y": n["y"],
                         "flags": n.get("flags") or [], "menu": menu, "talk": talk}
            json.dump(data, open(OUT, "w", encoding="utf-8"), ensure_ascii=False, indent=1)

    c.s.close()
    nq = sum(1 for v in data.values() if v.get("menu"))
    print(f"saved {OUT} npc={len(data)} with_menu={nq}", flush=True)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
