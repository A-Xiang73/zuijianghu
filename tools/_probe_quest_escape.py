# -*- coding: utf-8 -*-
"""脱困：任务快速引导(504) + 任务传送(Cmd8 action=10) 是否能把角色拉出 1011。"""
import os, sys, time, struct
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, parse_cmd32, encode_move

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("start", c.cur_scene, c.cur_name, c.cur_pos)
s = c.s

def pump(t=2.0):
    return s.pump(t)

# 发送当前位置，再问任务提示
s.send(133, encode_move(*c.cur_pos))
s.pump(0.3)
s.backlog.clear()
s.send(504, struct.pack(">i", 883000))
fr = pump(2.5)
for f in fr:
    print("504->", f["cmd"], f["payload"][:120].hex())

# 解析返回的 NPC 列表
ids = []
for f in fr:
    if f["cmd"] == 504:
        p = f["payload"]; off = 4
        if len(p) >= 5:
            cnt = p[4]; off = 5
            for _ in range(cnt):
                if off + 2 > len(p): break
                nl = struct.unpack_from(">h", p, off)[0]; off += 2
                name = p[off:off+nl].decode("utf-8", "replace"); off += nl
                nid = struct.unpack_from(">i", p, off)[0]; off += 4
                ids.append((name, nid))
print("lead targets:", ids)

if ids:
    name, nid = ids[0]
    for action in (10, 9):
        s.backlog.clear()
        s.send(8, bytes([action]) + struct.pack(">h", -1) + struct.pack(">i", nid))
        fr = pump(3.0)
        print(f"action={action} ->", [(f["cmd"], f["payload"][:60].hex()) for f in fr][:10])
        got32 = [f for f in fr if f["cmd"] == 32]
        if got32:
            print("SCENE NOW:", parse_cmd32(got32[0]["payload"]))
            break
s.close()
