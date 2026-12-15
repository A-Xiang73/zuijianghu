# -*- coding: utf-8 -*-
r"""tp3 批量探图：一条连接连发 Cmd8 mode3，看当前等级能进哪些场景。

用法:
    python tools/_probe_tp3_sweep.py 1025-1043 2000-2005 3001-3059
输出:
    work/out/tp3_access.json   {sceneId: name} 可进场景
"""
from __future__ import annotations

import io as _io
import json
import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, parse_cmd32  # noqa: E402

OUT = os.path.join(BASE, "work", "out", "tp3_access.json")


def expand(args: list[str]) -> list[int]:
    ids: list[int] = []
    for a in args:
        if "-" in a:
            lo, hi = a.split("-", 1)
            ids.extend(range(int(lo), int(hi) + 1))
        else:
            ids.append(int(a))
    return ids


def main() -> int:
    ids = expand(sys.argv[1:])
    if not ids:
        print("usage: _probe_tp3_sweep.py 1025-1043 ...")
        return 2

    def new_conn() -> LiveCrawler:
        cc = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
        cc.connect()
        return cc

    c = new_conn()
    print(f"start scene={c.cur_scene} pos={c.cur_pos}", flush=True)

    ok: dict[str, str] = {}
    for sid in ids:
        c.s.backlog.clear()
        c.s.send(8, bytes([3]) + struct.pack(">h", sid))
        fr = c.s.pump(6.0)
        got = [f for f in fr if f["cmd"] == 32]
        if got:
            info = parse_cmd32(got[0]["payload"])
            ok[str(sid)] = info["name"]
            print(f"  {sid} OK  {info['name']}", flush=True)
            # 传送成功后必须重连，否则后续 Cmd8 mode3 会被服务端忽略
            c.s.close()
            time.sleep(1.0)
            c = new_conn()
        else:
            err = [f["payload"][:20].decode("utf-8", "ignore")
                   for f in fr if f["cmd"] == 8]
            print(f"  {sid} --  {err}", flush=True)
        time.sleep(0.4)

    c.s.close()
    old = {}
    if os.path.exists(OUT):
        try:
            old = json.load(_io.open(OUT, encoding="utf-8"))
        except Exception:
            old = {}
    old.update(ok)
    with _io.open(OUT, "w", encoding="utf-8", newline="\n") as fh:
        json.dump(old, fh, ensure_ascii=False, indent=2)
    print(f"accessible {len(ok)}/{len(ids)} -> {sorted(int(k) for k in ok)}", flush=True)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
