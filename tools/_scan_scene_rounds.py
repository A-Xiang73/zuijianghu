# -*- coding: utf-8 -*-
"""对当前所在场景做 N 轮全图 AOI 扫描并合并（同一会话内巡逻位置不同）。

用法：python tools/_scan_scene_rounds.py [rounds=3] [gap=4]
每轮 scan_current_scene 会把快照 append 到 live_maps_audit.json 的 snapshots，
后续 _build_live_final.py 按"场景+怪名"取历史最大值。
"""
import os
import sys
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))

from _crawl_live_maps import LiveCrawler, encode_move  # noqa: E402


def main() -> int:
    rounds = int(sys.argv[1]) if len(sys.argv) > 1 else 3
    gap = float(sys.argv[2]) if len(sys.argv) > 2 else 4.0
    c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
    init, ready = c.connect()
    print("scene", c.cur_scene, c.cur_name, "pos", c.cur_pos, flush=True)
    for i in range(rounds):
        rec = c.scan_current_scene(init + ready if i == 0 else [])
        print(
            f"round{i + 1} npc={rec['npcCount']} mon={rec['monsterTotal']} "
            f"kinds={[(g['name'], g['grade'], g['maxHp'], g['count']) for g in rec['monsterGroups']]}",
            flush=True,
        )
        # 换一个观察点，减少巡逻怪漏扫
        x, y = c.cur_pos
        nx = 300 + (i % 2) * 1200
        ny = 300 + (i % 2) * 900
        n = max(1, (abs(nx - x) + abs(ny - y)) // 160)
        for k in range(1, n + 1):
            c.s.send(133, encode_move(x + (nx - x) * k // n, y + (ny - y) * k // n))
            c.s.pump(0.08)
        c.cur_pos = (nx, ny)
        time.sleep(gap)
    c.s.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
