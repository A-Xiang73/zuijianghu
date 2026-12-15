# -*- coding: utf-8 -*-
"""探测 Cmd8 mode3（世界地图传送）可达性，输出每个 sceneId 的成功/失败与回包。

用法：python tools/_probe_tp_bypass.py 1013-1045 [out=work/out/tp_bypass.json]
成功切图即记录场景名；失败打印 Cmd8/Cmd324 原文。
"""
import json
import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, parse_cmd32  # noqa: E402

OUT = os.path.join(BASE, "work", "out", "tp_bypass.json")


def parse_ids(arg: str) -> list[int]:
    out = []
    for part in arg.split(","):
        part = part.strip()
        if not part:
            continue
        if "-" in part:
            a, b = part.split("-", 1)
            out.extend(range(int(a), int(b) + 1))
        else:
            out.append(int(part))
    return out


def new_conn() -> LiveCrawler:
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    c.connect()
    return c


def main() -> int:
    ids = parse_ids(sys.argv[1] if len(sys.argv) > 1 else "1016")
    c = new_conn()
    print("start", c.cur_scene, c.cur_name, c.cur_pos, "dead", c.is_dead, flush=True)
    result = {}
    if os.path.exists(OUT):
        try:
            result = json.load(open(OUT, encoding="utf-8"))
        except Exception:
            result = {}
    for sid in ids:
        if c.is_dead:
            c.s.send(40, bytes([0, 0]))
            c.s.pump(2.0)
            c.s.close()
            c = new_conn()
        c.s.backlog.clear()
        c.s.send(8, bytes([3]) + struct.pack(">h", sid))
        fr = c.s.pump(3.5)
        moved = None
        err8 = b""
        extra = {}
        for f in fr:
            if f["cmd"] == 8 and f["payload"]:
                if f["payload"][0] != 1:
                    err8 = f["payload"]
            elif f["cmd"] == 32:
                moved = parse_cmd32(f["payload"])
            elif f["cmd"] == 324:
                extra["324"] = f["payload"].hex()
        if moved:
            c.cur_scene, c.cur_name = moved["sceneId"], moved["name"]
            result[str(sid)] = {"ok": True, "scene": moved["sceneId"], "name": moved["name"]}
            print(f"  {sid} OK {moved['sceneId']} {moved['name']}", flush=True)
            time.sleep(0.4)
        else:
            txt = ""
            if err8:
                try:
                    txt = err8[1:].decode("utf-8", "ignore")
                except Exception:
                    txt = err8.hex()
            result[str(sid)] = {"ok": False, "err": txt or err8.hex(), "extra": extra}
            print(f"  {sid} FAIL err={txt!r} {extra} cmds={sorted(set(f['cmd'] for f in fr))}", flush=True)
        json.dump(result, open(OUT, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    print("end", c.cur_scene, c.cur_name, "dead", c.is_dead, flush=True)
    c.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
