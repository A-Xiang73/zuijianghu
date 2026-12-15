# -*- coding: utf-8 -*-
"""接取新手任务 883000 取回任务正文，随后放弃并确认回滚。
cmd122 接取: i32 questId
cmd125 任务列表
cmd126 任务详情: u8 flag(0=有) + i32 id + u8 star + str tag + u8 rewardCount + reward...
cmd124 放弃: i32 questId + u8 79
"""
import json, os, struct, sys, time
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from zjh_game_client import (GameSession, auth_login, CHANNEL, sstr,
                             parse_quest_list, R)

HOST = "pay.zjh.open91.cc.cd"
PORT = 29001
USER, PWD, ACC, ROLE = "tongtong", "guo200173", 1131608296, 1131608296
QUEST = 883000


def main():
    print("auth:", auth_login(HOST, PORT, USER, PWD).hex()[:40])
    s = GameSession(HOST, PORT, verbose=True).connect()
    try:
        s.pump(1.0)
        p = struct.pack(">h", -1) + bytes([1, 9, 0, 64]) + sstr(CHANNEL) + struct.pack(">i", ACC) + sstr(PWD)
        s.send(277, p)
        time.sleep(2.0)
        s.send(20)
        time.sleep(1.0)
        s.send(6, bytes([1, 9, 0, 0x61]) + sstr(CHANNEL) + struct.pack(">i", ACC) + sstr(PWD) + struct.pack(">i", ROLE))
        time.sleep(2.5)
        s.send(10)
        s.pump(5)

        print("[1] cmd122 接取任务 %d" % QUEST)
        s.backlog.clear()
        s.send(122, struct.pack(">i", QUEST))
        rec = s.wait_for(122, 6)
        print("    accept ack:", rec["payload"].hex() if rec else "timeout")
        s.pump(1.5)

        print("[2] cmd125 任务列表")
        s.backlog.clear()
        s.send(125)
        rec = s.wait_for(125, 6)
        ql = parse_quest_list(rec["payload"]) if rec else None
        print("    list:", json.dumps(ql, ensure_ascii=False)[:300] if ql else "timeout")

        print("[3] cmd126 任务详情 %d" % QUEST)
        s.backlog.clear()
        s.send(126, struct.pack(">i", QUEST))
        rec = s.wait_for(126, 6)
        if rec:
            import io
            io.open("work/out/zjh_live/quest_detail_883000.hex", "w", encoding="utf-8").write(rec["payload"].hex())
            print("    detail len:", len(rec["payload"]))
            r = R(rec["payload"])
            flag = r.u8()
            print("    flag:", flag)
            if flag == 0:
                print("    id:", r.i32(), "star:", r.u8())
                print("    tag:", r.s()[:600])
                rc = r.u8()
                print("    rewardCount:", rc, "rest:", r.rest_hex()[:120])
        else:
            print("    timeout")

        print("[4] cmd124 放弃任务 %d" % QUEST)
        s.backlog.clear()
        s.send(124, struct.pack(">i", QUEST) + b"\x4f")
        rec = s.wait_for(124, 6)
        print("    giveup ack:", rec["payload"].hex() if rec else "timeout")
        s.pump(1.5)

        print("[5] cmd125 确认回滚")
        s.backlog.clear()
        s.send(125)
        rec = s.wait_for(125, 6)
        print("    list after:", parse_quest_list(rec["payload"]) if rec else "timeout")
    finally:
        s.close()


if __name__ == "__main__":
    main()
