# -*- coding: utf-8 -*-
"""站到怪堆里等死：观察 137/140/10 帧，确认高等级怪是否会造成伤害。"""
import os, sys, time, struct
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, encode_move, parse_cmd10

TARGET = (int(sys.argv[1]), int(sys.argv[2])) if len(sys.argv) > 2 else (913, 404)
c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("start", c.cur_scene, c.cur_pos)
c.s.send(133, encode_move(*TARGET)); c.s.pump(0.4)
c.s.send(133, encode_move(*TARGET)); c.s.pump(0.4)
t0 = time.time()
seen = {}
while time.time() - t0 < 58:
    fr = c.s.pump(0.5)
    for f in fr:
        cmd = f["cmd"]
        seen[cmd] = seen.get(cmd, 0) + 1
        if cmd in (10, 137, 140, 139, 45):
            print(f"{time.time()-t0:5.1f}s cmd={cmd} {f['payload'][:40].hex()}")
    # 每 15 秒重发一次位置，避免被服务端判定静止
    if int(time.time() - t0) % 15 == 0 and fr == []:
        c.s.send(133, encode_move(*TARGET)); c.s.pump(0.2)
print("cmd counts:", dict(sorted(seen.items())))
# 最后确认死亡状态
c.s.backlog.clear(); c.s.send(10); time.sleep(1.2)
for f in c.s.pump(1.2):
    if f["cmd"] == 10:
        print("final cmd10", parse_cmd10(f["payload"]))
c.s.close()
