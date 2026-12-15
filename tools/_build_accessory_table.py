# -*- coding: utf-8 -*-
"""round7_probe.json 里的 cmd43 饰品/背饰模板 -> accessory_templates.csv。"""
from __future__ import annotations

import csv
import json
import os

BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "work", "out", "zjh_live")


def main() -> int:
    d = json.load(open(os.path.join(BASE, "round7_probe.json"), encoding="utf-8"))
    rows = []
    for it in d.get("equip", []):
        p = it.get("parsed") or {}
        texts = p.get("texts") or []
        if not texts:
            continue
        kv = {}
        for t in texts:
            if "：" in t:
                k, v = t.split("：", 1)
                kv[k] = v
        rows.append({"id": it["id"], "type": it["type"], **kv})
    keys = ["id", "type", "防具位置", "门派", "力道", "身法", "最大外功攻击力",
            "最小外功攻击力", "外功命中等级", "外功暴击等级", "穿戴后移动速度", "耐久"]
    with open(os.path.join(BASE, "accessory_templates.csv"), "w", newline="",
              encoding="utf-8-sig") as f:
        w = csv.DictWriter(f, fieldnames=keys, extrasaction="ignore")
        w.writeheader()
        for r in rows:
            w.writerow(r)
    print("accessory_templates.csv", len(rows), "rows")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
