# -*- coding: utf-8 -*-
"""T6：按“在线才回包”的特性做多时段扫描。

cmd54 只对在线角色返回 status=1（protocol.md §13.6），所以角色资料只能反复采样。
本脚本把排行榜里**尚未采到档案**的 roleId 按“榜位越靠前越可能在线”排序，
每轮取前 N 个扫一遍，命中即写入 role_probe_sweep_<round>.json。

用法：
    python tools/_t6_online_sweep.py --limit 110 --out role_probe_sweep_1.json
    # 峰值时段每 5-10 分钟跑一次，round 递增；跑完再执行：
    python tools/_build_role_tables.py && python tools/_gap_report.py
"""

from __future__ import annotations

import argparse
import csv
import glob
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(os.path.dirname(HERE), "work", "out", "zjh_live")


def captured() -> set[str]:
    ids = set()
    for path in glob.glob(os.path.join(OUT, "role_info_probe_*.json")):
        for it in json.load(open(path, encoding="utf-8")).get("results", []):
            if (it.get("parsed") or {}).get("status") == 1:
                ids.add(str(it["roleId"]))
    try:
        for row in csv.DictReader(open(os.path.join(OUT, "role_profiles.csv"),
                                       encoding="utf-8-sig")):
            ids.add(row["roleId"])
    except OSError:
        pass
    return ids


def candidates(known: set[str]) -> list[str]:
    """按 (榜单页, 行序) 排序，页越前 = 等级越高 = 越可能在线。"""
    seen: dict[str, tuple[int, int]] = {}
    for path in glob.glob(os.path.join(OUT, "ranking*.json")):
        try:
            d = json.load(open(path, encoding="utf-8"))
        except (OSError, ValueError):
            continue
        blocks = []
        for pg, v in (d.get("pages") or {}).items():
            blocks.append((int(pg), v))
        for t, ps in (d.get("types") or {}).items():
            for k, v in ps.items():
                if k.isdigit():
                    blocks.append((int(k), v))
        for pg, v in blocks:
            for i, r in enumerate(v.get("rows") or []):
                rid = str(r["roleId"])
                if rid in known:
                    continue
                key = (pg, i)
                if rid not in seen or key < seen[rid]:
                    seen[rid] = key
    return [rid for rid, _ in sorted(seen.items(), key=lambda kv: kv[1])]


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--limit", type=int, default=110)
    ap.add_argument("--out", default="role_probe_sweep.json")
    ap.add_argument("--gap", type=float, default=0.12)
    ap.add_argument("--offset", type=int, default=0)
    args = ap.parse_args(argv)

    pool = candidates(captured())
    batch = pool[args.offset:args.offset + args.limit]
    print("pool", len(pool), "batch", len(batch))
    if not batch:
        return 0

    sys.argv = ["_probe_role_info.py", "--out", args.out, "--ids", ",".join(batch),
                "--gap", str(args.gap)]
    from _probe_role_info import main as probe_main  # noqa: E402
    return probe_main(sys.argv[1:])


if __name__ == "__main__":
    raise SystemExit(main())
