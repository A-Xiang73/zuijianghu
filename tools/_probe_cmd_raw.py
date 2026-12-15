# -*- coding: utf-8 -*-
"""通用原始命令探测器：按 cmd:hexpayload 列表逐条发送，记录回包（含异 cmd 帧）。

用法：
    python tools/_probe_cmd_raw.py --cmds "218:,249:,150:"
    python tools/_probe_cmd_raw.py --cmds "309:00,309:01,311:0000000001"
"""

from __future__ import annotations

import argparse
import os
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from zjh_game_client import (  # noqa: E402
    DEFAULT_HOST, DEFAULT_PORT, GameSession, auth_login, save,
)
from _collect_equip_table import enter, split_texts  # noqa: E402


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--cmds", required=True)
    ap.add_argument("--timeout", type=float, default=2.5)
    ap.add_argument("--out", default="cmd_raw.json")
    args = ap.parse_args(argv)

    specs = []
    for part in args.cmds.split(","):
        part = part.strip()
        if not part:
            continue
        if ":" in part:
            c, h = part.split(":", 1)
            specs.append((int(c), bytes.fromhex(h.strip())))
        else:
            specs.append((int(part), b""))

    if not auth_login(args.host, args.port, "tongtong", "guo200173"):
        print("auth no reply")
        return 1
    s = GameSession(args.host, args.port, verbose=False).connect()
    t0 = time.time()
    out = {}
    try:
        enter(s)
        print("[%5.1fs] entered" % (time.time() - t0), flush=True)
        for cmd, payload in specs:
            key = "%d:%s" % (cmd, payload.hex() or "-")
            s.send(cmd, payload)
            frames = s.pump(min(args.timeout, 6.0))
            texts = []
            for f in frames:
                t, _ = split_texts(f["payload"])
                texts.extend(t[:4])
            out[key] = {"frames": [{"cmd": f["cmd"], "len": len(f["payload"]),
                                    "head": f["payload"][:24].hex()} for f in frames],
                        "texts": texts[:8]}
            print("[%5.1fs] %s -> %s %s" % (
                time.time() - t0, key,
                [(f["cmd"], len(f["payload"])) for f in frames][:6],
                " | ".join(texts[:3])[:120]), flush=True)
        save(args.out, out)
        return 0
    finally:
        s.close()


if __name__ == "__main__":
    raise SystemExit(main())
