# -*- coding: utf-8 -*-
"""在 1015 南京外城 驿站（715008）逐个探测传送目的地的等级墙。

用法：python tools/_probe_station_1015.py [idx,idx,...]
默认测 1-12。每个 idx 先回 1015（必要时走门/回城），再发 Cmd8 mode2。
结果追加到 work/out/station_1015_probe.json
"""
import json
import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd32  # noqa: E402

NPC = 715008
POS = (540, 520)
OUT = os.path.join(BASE, "work", "out", "station_1015_probe.json")


def conn() -> LiveCrawler:
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    c.connect()
    return c


def back_to_1015(c: LiveCrawler) -> bool:
    """任何场景回 1015：优先 Cmd40 mode0 回城，再导航。"""
    if c.cur_scene == 1015:
        return True
    c.s.backlog.clear()
    c.s.send(40, bytes([0, 0]))
    fr = c.s.pump(2.5)
    for f in fr:
        if f["cmd"] == 32:
            info = parse_cmd32(f["payload"])
            c.cur_scene, c.cur_name = info["sceneId"], info["name"]
    if c.cur_scene == 1015:
        return True
    ok, _ = c.navigate_to(1015, set())
    return ok and c.cur_scene == 1015


def walk_near(c: LiveCrawler, tx: int, ty: int) -> None:
    sx, sy = c.cur_pos
    n = max(1, (abs(tx - sx) + abs(ty - sy)) // 120)
    for k in range(1, n + 1):
        c.s.send(133, encode_move(sx + (tx - sx) * k // n, sy + (ty - sy) * k // n))
        c.s.pump(0.08)
    c.cur_pos = (tx, ty)
    c.s.pump(0.75)


def main() -> int:
    idxs = [int(x) for x in (sys.argv[1].split(",") if len(sys.argv) > 1 else [str(i) for i in range(1, 13)])]
    data = {}
    if os.path.exists(OUT):
        try:
            data = json.load(open(OUT, encoding="utf-8"))
        except Exception:
            data = {}
    c = conn()
    for idx in idxs:
        if not back_to_1015(c):
            print(f"idx {idx}: cannot return to 1015 (at {c.cur_scene})", flush=True)
            c.s.close()
            time.sleep(3)
            c = conn()
            if not back_to_1015(c):
                continue
        walk_near(c, *POS)
        # 服务端要求先打开驿站菜单建立交互上下文，再发 Cmd8 mode2，否则直接回 ff
        c.s.backlog.clear()
        c.s.send(77, struct.pack(">i", NPC))
        c.s.pump(2.0)
        c.s.backlog.clear()
        c.s.send(8, bytes([2]) + struct.pack(">i", NPC) + bytes([idx & 0xFF]))
        fr = c.s.pump(5.0)
        got = None
        for f in fr:
            if f["cmd"] == 32:
                got = parse_cmd32(f["payload"])
                c.cur_scene, c.cur_name = got["sceneId"], got["name"]
        raw = [f["cmd"] for f in fr]
        if got:
            print(f"idx {idx}: OK -> {got['sceneId']} {got['name']}", flush=True)
            data[str(idx)] = {"ok": True, "scene": got["sceneId"], "name": got["name"]}
        else:
            print(f"idx {idx}: FAIL cmds={raw}", flush=True)
            data[str(idx)] = {"ok": False, "cmds": raw}
        json.dump(data, open(OUT, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
        time.sleep(0.5)
    c.s.close()
    print("saved", OUT, flush=True)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
