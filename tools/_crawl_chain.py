# -*- coding: utf-8 -*-
"""按指定链路推进并扫描：先买轻功丹，用世界地图传送跳到起点，再逐个走传送门。"""
import os, sys, time, struct, json
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from _crawl_live_maps import LiveCrawler, parse_cmd32

c = LiveCrawler("tongtong", "guo200173", 1131608296, 1131608296)
c.connect()
print("start", c.cur_scene, c.cur_name, c.cur_pos, "dead", c.is_dead)
s = c.s

def buy_qg(n=3):
    s.backlog.clear(); s.send(173); s.wait_for(173, 4)
    s.backlog.clear(); s.send(174, struct.pack(">i", 0) + bytes([0])); s.wait_for(174, 5)
    for _ in range(n):
        s.backlog.clear()
        s.send(175, struct.pack(">iii", 1, 900411, 0))
        r = s.wait_for(175, 5)
        ok = b"\xe8\xb4\xad\xe4\xb9\xb0\xe6\x88\x90\xe5\x8a\x9f" in r["payload"] if r else False
        print("  buy qinggong:", "ok" if ok else (r["payload"][:40].hex() if r else "timeout"))

def tp3(sid):
    s.backlog.clear()
    s.send(8, bytes([3]) + struct.pack(">h", sid))
    fr = s.pump(3.5)
    err = [f["payload"][:8].hex() for f in fr if f["cmd"] == 8]
    got = [f for f in fr if f["cmd"] == 32]
    if got:
        info = parse_cmd32(got[0]["payload"])
        c.cur_scene, c.cur_name = info["sceneId"], info["name"]
        time.sleep(0.5); s.send(10); s.pump(1.0)
        print("  tp3 ->", info)
        return True
    print("  tp3 fail", err)
    return False

def gate(area):
    if c.is_dead:
        print("  dead, revive"); 
        s.send(40, bytes([0, 0])); fr = s.pump(2.5)
        for f in fr:
            if f["cmd"] == 10:
                from _crawl_live_maps import parse_cmd10
                p = parse_cmd10(f["payload"]); c.cur_pos = (p["x"], p["y"]); c.is_dead = p["isDead"]
            elif f["cmd"] == 32:
                info = parse_cmd32(f["payload"]); c.cur_scene, c.cur_name = info["sceneId"], info["name"]
    ok, msg, frames = c.transfer(area)
    print(f"  gate area={area} ok={ok} msg={msg} -> {c.cur_scene} {c.cur_name}")
    return ok

def station(idx, npc=704009):
    from _crawl_live_maps import parse_cmd32 as _p32
    s.backlog.clear()
    s.send(8, bytes([2]) + struct.pack(">i", npc) + bytes([idx & 0xFF]))
    fr = s.pump(4.0)
    got = [f for f in fr if f["cmd"] == 32]
    if got:
        info = _p32(got[0]["payload"])
        c.cur_scene, c.cur_name = info["sceneId"], info["name"]
        time.sleep(0.5); s.send(10); s.pump(1.0)
        print("  station ->", info)
        return True
    err = [f["payload"][:16] for f in fr if f["cmd"] == 8]
    print("  station fail", [e.decode("utf-8", "ignore") for e in err])
    return False

SCAN_EVERY = True
if len(sys.argv) > 1 and sys.argv[1].strip():
    steps = [[p.split(":")[0], int(p.split(":")[1])] for p in sys.argv[1].split(",") if p.strip()]
else:
    steps = [["tp3", 1011], ["gate", 2], ["gate", 0], ["gate", 2]]

if any(st[0] == "tp3" for st in steps):
    buy_qg(3)

for st in steps:
    if st[0] == "tp3":
        tp3(int(st[1]))
    elif st[0] == "station":
        station(int(st[1]))
    else:
        gate(int(st[1]))
    if str(c.cur_scene) not in c.data["scenes"] or True:
        try:
            c.scan_current_scene([])
        except Exception as e:
            print("  scan err", type(e).__name__, e)
    if time.time() - time.time() > 60:
        pass

print("end", c.cur_scene, c.cur_name, c.cur_pos, "dead", c.is_dead, "scanned", len(c.data["scenes"]))
s.close()

