# -*- coding: utf-8 -*-
"""打印当前角色状态：场景 / 坐标 / 等级 / 血量 / 死亡。死亡时可选复活。

用法：python tools/_status.py [revive]
"""
import os
import struct
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, parse_cmd10, parse_cmd32  # noqa: E402


def main() -> int:
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    init, ready = c.connect()
    print("scene", c.cur_scene, c.cur_name, "pos", c.cur_pos, "dead", c.is_dead, flush=True)
    if c.is_dead and "revive" in sys.argv:
        c.s.backlog.clear()
        c.s.send(40, bytes([0, 0]))
        fr = c.s.pump(2.5)
        for f in fr:
            if f["cmd"] == 10:
                p = parse_cmd10(f["payload"])
                print("revived", p, flush=True)
                c.cur_pos = (p["x"], p["y"])
            elif f["cmd"] == 32:
                info = parse_cmd32(f["payload"])
                print("revived scene", info, flush=True)
                c.cur_scene, c.cur_name = info["sceneId"], info["name"]
    c.s.backlog.clear()
    c.s.send(54, struct.pack(">iiB", 1131608296, 1, 5))
    rec = c.s.wait_for(54, 4)
    if rec and len(rec["payload"]) >= 14:
        print("grade", int.from_bytes(rec["payload"][12:14], "big"), flush=True)
    c.s.backlog.clear()
    c.s.send(10)
    fr = c.s.pump(1.5)
    for f in fr:
        if f["cmd"] == 10:
            print("cmd10", parse_cmd10(f["payload"]), flush=True)
    c.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
