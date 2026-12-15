# -*- coding: utf-8 -*-
"""离线把 equip_table_full.json 重解析成 CSV（不联网）。
上次抓包的 tail 字段等于整包 hex，直接用新 split_texts 重抽正文。
"""

from __future__ import annotations

import csv
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from _collect_equip_table import SECTS, PARTS, split_texts  # noqa: E402

SRC = "work/out/zjh_live/equip_table_full.json"
CSV_OUT = "work/out/zjh_live/equip_table.csv"
JSON_OUT = "work/out/zjh_live/equip_table_parsed.json"


def parse(hexstr):
    b = bytes.fromhex(hexstr)
    texts, _ = split_texts(b)
    stats = {}
    last = None
    for t in texts:
        if "：" in t:
            k, v = t.split("：", 1)
            stats[k] = v
            last = k
        elif t.startswith("实际+") and last:
            stats[last + "·实际"] = t
    return texts, stats


def main():
    d = json.load(open(SRC, encoding="utf-8"))
    rows, parsed = [], {}
    for key, v in d["items"].items():
        gid = int(key.split("_")[0])
        texts, stats = parse(v["tail"])
        tier = (gid - 740000) // 1000 if 740000 <= gid < 790000 else 0
        sect_i = (gid // 100) % 10 if gid >= 740000 and gid < 790000 else (gid // 1000) % 10
        part_i = gid % 100
        rec = {"id": gid, "tier": tier, "sectId": sect_i, "partId": part_i,
               "sect": stats.get("门派") or (SECTS[sect_i] if sect_i < 6 else None),
               "slot": stats.get("防具位置") or PARTS.get(part_i),
               "stats": stats, "texts": texts, "len": v["len"]}
        parsed[key] = rec
        row = {"id": gid, "tier": tier, "sect": rec["sect"], "slot": rec["slot"]}
        for k, val in stats.items():
            if k in ("门派", "防具位置"):
                continue
            row[k] = val
        rows.append(row)
    rows.sort(key=lambda r: r["id"])
    cols = ["id", "tier", "sect", "slot"]
    for r in rows:
        for k in r:
            if k not in cols:
                cols.append(k)
    with open(CSV_OUT, "w", newline="", encoding="utf-8-sig") as f:
        w = csv.DictWriter(f, fieldnames=cols, extrasaction="ignore")
        w.writeheader()
        w.writerows(rows)
    json.dump(parsed, open(JSON_OUT, "w", encoding="utf-8"),
              ensure_ascii=False, indent=1)
    print("rows", len(rows), "cols", len(cols))
    print("样本 748000:", json.dumps(parsed["748000_0"], ensure_ascii=False)[:400])
    print("空正文:", len([r for r in parsed.values() if not r["texts"]]))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
