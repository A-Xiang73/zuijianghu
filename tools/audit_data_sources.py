"""T2 验收扫描脚本：检查 quests.json 与 items.json 数据来源标注与文本完整度。

退出码 0 表示 0 缺失；非 0 表示存在缺失或非法枚举。
"""

from __future__ import annotations

import json
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CONFIG_DIR = ROOT / "server" / "config"

VALID_NAME_SOURCES = frozenset({
    "live",
    "live_stats_derived_name",
    "derived",
    "authored",
})

# quests.json 允许的细粒度 source 及其对应的四档规范桶
QUEST_SOURCE_TIER = {
    "live": "live",
    "live_quest_names": "live",
    "live_npc_menu": "live",
    "live_stats_derived_name": "live_stats_derived_name",
    "derived": "derived",
    "derived_main": "derived",
    "derived_side": "derived",
    "authored": "authored",
}


def _load_json(path: Path) -> dict:
    with open(path, encoding="utf-8-sig") as fh:
        return json.load(fh)


def audit() -> dict:
    quests = _load_json(CONFIG_DIR / "quests.json")
    items = _load_json(CONFIG_DIR / "items.json")

    q_missing_source = []
    q_invalid_source = []
    q_empty_text = []
    q_src_counts: Counter = Counter()
    q_tier_counts: Counter = Counter()

    for qid, q in quests.items():
        src = q.get("source")
        if not src:
            q_missing_source.append(qid)
        elif src not in QUEST_SOURCE_TIER:
            q_invalid_source.append((qid, src))
        else:
            q_src_counts[src] += 1
            q_tier_counts[QUEST_SOURCE_TIER[src]] += 1

        missing_fields = [
            f for f in ("summary", "accept_text", "deliver_text", "guide_text")
            if not str(q.get(f) or "").strip()
        ]
        if missing_fields:
            q_empty_text.append((qid, missing_fields))

    it_missing_nsrc = []
    it_invalid_nsrc = []
    it_empty_name = []
    it_nsrc_counts: Counter = Counter()

    for iid, it in items.items():
        nsrc = it.get("name_source")
        if not nsrc:
            it_missing_nsrc.append(iid)
        elif nsrc not in VALID_NAME_SOURCES:
            it_invalid_nsrc.append((iid, nsrc))
        else:
            it_nsrc_counts[nsrc] += 1

        if not str(it.get("name") or "").strip():
            it_empty_name.append(iid)

    return {
        "quests_total": len(quests),
        "quests_missing_source": q_missing_source,
        "quests_invalid_source": q_invalid_source,
        "quests_empty_text": q_empty_text,
        "quests_source_counts": dict(q_src_counts),
        "quests_tier_counts": dict(q_tier_counts),
        "items_total": len(items),
        "items_missing_name_source": it_missing_nsrc,
        "items_invalid_name_source": it_invalid_nsrc,
        "items_empty_name": it_empty_name,
        "items_name_source_counts": dict(it_nsrc_counts),
    }


def main() -> int:
    res = audit()
    problems = (
        len(res["quests_missing_source"])
        + len(res["quests_invalid_source"])
        + len(res["quests_empty_text"])
        + len(res["items_missing_name_source"])
        + len(res["items_invalid_name_source"])
        + len(res["items_empty_name"])
    )
    print(f"quests ({res['quests_total']}): missing_source={len(res['quests_missing_source'])}, "
          f"invalid_source={len(res['quests_invalid_source'])}, empty_text={len(res['quests_empty_text'])}")
    print(f"  detail={res['quests_source_counts']}")
    print(f"  tiers ={res['quests_tier_counts']}")
    print(f"items  ({res['items_total']}): missing_name_source={len(res['items_missing_name_source'])}, "
          f"invalid_name_source={len(res['items_invalid_name_source'])}, empty_name={len(res['items_empty_name'])}")
    print(f"  tiers ={res['items_name_source_counts']}")
    print(f"TOTAL MISSING/INVALID: {problems}")
    return 0 if problems == 0 else 1


if __name__ == "__main__":
    raise SystemExit(main())
