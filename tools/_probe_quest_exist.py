# -*- coding: utf-8 -*-
"""批量判定 166 个任务 ID 在原服是否真实存在：cmd122 接取 → ack 文本 →（成功则读正文后放弃）。"""
import io, json, os, struct, sys, time
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "tools"))
from zjh_game_client import GameSession, auth_login, CHANNEL, sstr, R

HOST, PORT = "pay.zjh.open91.cc.cd", 29001
USER, PWD, ACC, ROLE = "tongtong", "guo200173", 1131608296, 1131608296
IDS_FILE = os.path.join(BASE, "work", "out", "zjh_live", "quest_ids_existing.json")
OUT = os.path.join(BASE, "work", "out", "zjh_live", "quest_exist_scan.json")

ids = json.load(open(IDS_FILE, encoding="utf-8"))["ids"]
auth_login(HOST, PORT, USER, PWD)
s = GameSession(HOST, PORT, verbose=False).connect()
results = []
try:
    s.pump(1.0)
    s.send(277, struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL)
           + struct.pack(">i", ACC) + sstr(PWD))
    s.wait_for(277, 8)
    s.send(20); s.wait_for(20, 6)
    s.send(6, bytes([1, 9, 0, 0x61]) + sstr(CHANNEL) + struct.pack(">i", ACC)
           + sstr(PWD) + struct.pack(">i", ROLE))
    s.pump(3.0)
    s.send(10); s.pump(2.0)

    for qid in ids:
        s.backlog.clear()
        s.send(122, struct.pack(">i", qid))
        rec = s.wait_for(122, 4)
        item = {"id": qid, "ack_len": len(rec["payload"]) if rec else 0}
        if not rec:
            item["state"] = "timeout"
            results.append(item); print(qid, "timeout", flush=True); continue
        pl = rec["payload"]
        text = pl[1:].decode("utf-8", "ignore")
        item["ack_text"] = text
        if "不存在" in text:
            item["state"] = "absent"
        elif "条件" in text:
            item["state"] = "locked"
        else:
            item["state"] = "accepted"
            s.backlog.clear(); s.send(126, struct.pack(">i", qid))
            d = s.wait_for(126, 4)
            if d:
                dp = d["payload"]
                item["detail_hex"] = dp.hex()
                try:
                    r = R(dp); flag = r.u8()
                    item["flag"] = flag
                    if flag == 0:
                        item["detail_id"] = r.i32(); item["star"] = r.u8()
                        item["tag"] = r.s()
                        rc = r.u8(); item["rewardCount"] = rc
                        item["rest"] = r.rest_hex()
                except Exception as e:
                    item["parse_error"] = repr(e)
            s.backlog.clear(); s.send(124, struct.pack(">i", qid) + b"\x4f")
            s.wait_for(124, 3)
        results.append(item)
        print(qid, item["state"], (item.get("ack_text") or "")[:30], flush=True)
        time.sleep(0.2)
finally:
    s.close()
    json.dump({"results": results}, open(OUT, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    print("saved", OUT, flush=True)
    from collections import Counter
    print(Counter(r["state"] for r in results), flush=True)
