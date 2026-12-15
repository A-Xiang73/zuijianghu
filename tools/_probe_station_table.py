# -*- coding: utf-8 -*-
"""原服驿站表（Cmd77）全量导出：idx / 目的地 / 费用 / 最低等级。

用途：地图等级门槛的权威来源（服务端 Cmd77 回包自带 minGrade），
用于规划从当前等级出发的可采集顺序。
"""
import json
import os
import struct
import sys

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move  # noqa: E402

NPC = 704009  # 1004 襄阳城 千里脚


def main() -> int:
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    c.connect()
    print("start", c.cur_scene, c.cur_name, c.cur_pos, flush=True)
    s = c.s
    # 等级
    s.backlog.clear()
    s.send(54, struct.pack(">iiB", 1131608296, 1, 5))
    rec = s.wait_for(54, 4)
    grade = int.from_bytes(rec["payload"][12:14], "big") if rec and len(rec["payload"]) >= 14 else -1
    print("grade", grade, flush=True)

    if c.cur_scene != 1004:
        ok, _ = c.navigate_to(1004, set())
        print("nav 1004", ok, c.cur_scene, flush=True)
    if c.cur_scene != 1004:
        print("abort: not in 1004", flush=True)
        return 1

    # 走到千里脚旁（驿站菜单有距离校验）
    sx, sy = c.cur_pos
    tx, ty = 240, 640
    n = max(1, (abs(tx - sx) + abs(ty - sy)) // 140)
    for i in range(1, n + 1):
        s.send(133, encode_move(sx + (tx - sx) * i // n, sy + (ty - sy) * i // n))
        s.pump(0.1)
    c.cur_pos = (tx, ty)
    s.pump(0.8)

    s.backlog.clear()
    s.send(77, struct.pack(">i", NPC))
    fr = s.pump(2.5)
    tbl = [f for f in fr if f["cmd"] == 77]
    if not tbl:
        print("cmd77 timeout", flush=True)
        s.close()
        return 1
    p = tbl[0]["payload"]
    cnt = p[0]
    i = 1
    rows = []
    for _ in range(cnt):
        idx = p[i]; i += 1
        ln = struct.unpack_from(">h", p, i)[0]; i += 2
        nm = p[i:i + ln].decode("utf-8", "ignore"); i += ln
        money = struct.unpack_from(">i", p, i)[0]; i += 4
        mg = struct.unpack_from(">h", p, i)[0]; i += 2
        rows.append({"idx": idx, "name": nm, "money": money, "minGrade": mg})
    out = {"grade": grade, "rows": rows}
    dst = os.path.join(BASE, "work", "out", "station_table.json")
    with open(dst, "w", encoding="utf-8", newline="\n") as fh:
        json.dump(out, fh, ensure_ascii=False, indent=2)
        fh.write("\n")
    for r in rows:
        print(f"  [{r['idx']}] {r['name']} money={r['money']} minGrade={r['minGrade']}", flush=True)
    print("saved", dst, flush=True)
    s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
