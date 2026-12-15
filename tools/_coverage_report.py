# -*- coding: utf-8 -*-
"""数据覆盖矩阵：把已采各表按「全量/部分/门槛挡」分类，并列出仍缺的条目。"""
from __future__ import annotations

import csv
import glob
import json
import os
import re
from collections import Counter

BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "work", "out", "zjh_live")


def load(name):
    p = os.path.join(BASE, name)
    if not os.path.exists(p):
        return None
    return json.load(open(p, encoding="utf-8"))


def main() -> int:
    out = {}

    eq = load("equip_table_full.json") or {}
    ids = sorted({int(k.split("_")[0]) for k in eq.get("items", {})})
    out["equip_templates"] = {"ids": len(ids), "min": ids[0] if ids else None,
                             "max": ids[-1] if ids else None}

    named = os.path.join(BASE, "equip_table_named.csv")
    if os.path.exists(named):
        rows = list(csv.DictReader(open(named, encoding="utf-8-sig")))
        c = Counter(r.get("name_source") or "?" for r in rows)
        out["equip_named"] = {"rows": len(rows), "by_source": dict(c)}

    names = load("equip_names.json") or {}
    out["equip_names"] = {"count": len(names)}

    shop = load("shop_full.json") or {}
    txt = json.dumps(shop, ensure_ascii=False)
    out["shop_goods_ids"] = len(set(re.findall(r'"id":\s*(\d{6,})', txt)))

    auc = load("auction_full.json") or {}
    atxt = json.dumps(auc, ensure_ascii=False)
    aids = sorted({int(x) for x in re.findall(r'"id":\s*(\d{6,})', atxt)})
    out["auction"] = {"ids": len(aids), "tier74": [i for i in aids if 740000 <= i < 750000]}

    roles = {}
    offline = 0
    for f in glob.glob(os.path.join(BASE, "role_info_probe*.json")):
        d = json.load(open(f, encoding="utf-8"))
        for it in d.get("results", []):
            p = it.get("parsed") or {}
            if p.get("status") == 1:
                roles[it["roleId"]] = p.get("grade")
            else:
                offline += 1
    out["roles"] = {"parsed": len(roles),
                    "grades": dict(sorted(Counter(roles.values()).items())),
                    "offline_hits": offline}
    out["round7_roles"] = []
    r7 = load("round7_probe.json") or {}
    for it in r7.get("roles", []):
        p = it.get("parsed") or {}
        if p.get("status") == 1:
            out["round7_roles"].append({"roleId": it["roleId"], "grade": p.get("grade"),
                                        "job": p.get("job")})

    out["round7_equip"] = [{"id": x["id"], "type": x.get("type"),
                            "texts": (x.get("parsed") or {}).get("texts", [])}
                           for x in r7.get("equip", []) if not x.get("empty")]

    pets = load("pet_details.json") or []
    out["pets"] = {"parsed": len(pets),
                   "with_outfits": sum(1 for p in pets if p.get("outfits")),
                   "sets": sorted({o["name"][:4] for p in pets for o in p.get("outfits", [])})}

    roster = load("skill_roster.json") or []
    out["skills"] = {"roster": len(roster) if isinstance(roster, list) else None}
    lv = load("skill_levels.json")
    if isinstance(lv, dict):
        out["skills"]["level_rows"] = len(lv.get("levels") or lv)
    q = load("quests.json")
    out["quests"] = len(q) if isinstance(q, list) else None

    if os.path.exists(named):
        tier = Counter()
        for r in rows:
            tier[(r.get("tier"), r.get("name_source"))] += 1
        out["equip_named"]["by_tier"] = {f"{t}-{s}": n for (t, s), n in sorted(tier.items())}

    print(json.dumps(out, ensure_ascii=False, indent=1))
    json.dump(out, open(os.path.join(BASE, "coverage_matrix.json"), "w", encoding="utf-8"),
              ensure_ascii=False, indent=1)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
