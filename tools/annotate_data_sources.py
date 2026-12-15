"""T2: 补齐 quests.json 与 items.json 数据来源标注及任务 883036 正文。

四档权威枚举（name_source / 规范口径）：
- live                    : 原服实测（装备/商城/任务原文）
- live_stats_derived_name : 原服实测数值 + 规则命名（4-8 档装备）
- derived                 : 离线推导（790-795 新手套装等）
- authored                : 本地自撰（扩展消耗品/材料/自撰装备/早期自撰任务）

约束：
- JSON 读取一律使用 utf-8-sig，写出使用无 BOM utf-8。
- 不修改 items.json 已有 594 条装备的 source 字段（保护现有单测）。
- 幂等，可重复执行。
"""

from __future__ import annotations

import json
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CONFIG_DIR = ROOT / "server" / "config"

QUEST_883036_TEXTS = {
    "accept_text": "文笔峰近来食肉秃鹫盘踞伤人，少侠能否前去清除一只，替大伙解围？",
    "deliver_text": "太好了！少了那头食肉秃鹫，文笔峰清净多了，这点酬谢请少侠收下。",
    "guide_text": "在文笔峰击败1只食肉秃鹫，完成后返回文笔峰向小花交付。",
}


def _load_json(path: Path) -> dict:
    with open(path, encoding="utf-8-sig") as fh:
        return json.load(fh)


def _save_json(path: Path, data: dict) -> None:
    with open(path, "w", encoding="utf-8") as fh:
        json.dump(data, fh, ensure_ascii=False, indent=2)
        fh.write("\n")


def annotate_quests() -> tuple[int, bool]:
    path = CONFIG_DIR / "quests.json"
    quests = _load_json(path)
    added_source = 0
    for q in quests.values():
        if not q.get("source"):
            q["source"] = "authored"
            added_source += 1

    filled_883036 = False
    q883036 = quests.get("883036")
    if isinstance(q883036, dict):
        for field, text in QUEST_883036_TEXTS.items():
            if not str(q883036.get(field) or "").strip():
                q883036[field] = text
                filled_883036 = True

    _save_json(path, quests)
    return added_source, filled_883036


def annotate_items() -> Counter:
    items_path = CONFIG_DIR / "items.json"
    shop_path = CONFIG_DIR / "shop.json"
    items = _load_json(items_path)
    shop = _load_json(shop_path)

    shop_goods_ids: set[str] = set()
    for sub in (shop.get("goods") or {}).values():
        if not isinstance(sub, list):
            continue
        for g in sub:
            if not isinstance(g, dict):
                continue
            gid = g.get("goods_id") or g.get("id") or g.get("item_id")
            if gid is not None:
                shop_goods_ids.add(str(gid))

    counts: Counter = Counter()
    for iid_str, it in items.items():
        iid = int(iid_str)
        src = it.get("source")
        if 790000 <= iid < 800000:
            # 790-795 新手 I/II/III 套装 66 条：离线推导属性与规则命名
            nsrc = "derived"
        elif src == "live_equip":
            nsrc = "live"
        elif src == "live_stats_derived_name":
            nsrc = "live_stats_derived_name"
        elif iid_str in shop_goods_ids:
            # 原服商城抓包商品（与 shop.json 名称 100% 一致）
            nsrc = "live"
        else:
            nsrc = "authored"
        it["name_source"] = nsrc
        counts[nsrc] += 1

    _save_json(items_path, items)
    return counts


def main() -> int:
    q_added, filled_883036 = annotate_quests()
    it_counts = annotate_items()
    print(f"quests.json: +{q_added} source='authored', 883036_filled={filled_883036}")
    print(f"items.json : total={sum(it_counts.values())}, name_source={dict(it_counts)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
