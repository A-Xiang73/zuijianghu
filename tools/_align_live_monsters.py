# -*- coding: utf-8 -*-
"""对齐原服实测野怪种类至 server/config/monsters.json：
1. 1001 试炼野外（来自原服 Cmd 9 抓包）：月野兔、黄鼬、白羽利鸟、彩翼蝶（全使用已验证同形动物模型）；
2. 1023 双影湖1 / 1024 双影湖2（来自原服公告 notices_prices.csv）：39级龙王、40级青面；
3. 保留原有 templates（4 条兜底怪）与 93 条 extra_templates 不动，确保零回归。
"""

from __future__ import annotations

import json
import os
import shutil

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
MONSTERS_CONF = os.path.join(ROOT, "server", "config", "monsters.json")
SNAPSHOT_MONSTERS = os.path.join(ROOT, "采集数据", "14_服务端配置快照", "monsters.json")

LIVE_ALIGNED_MONSTERS = [
    {
        "name": "月野兔", "obj_id": 25032, "grade": 1, "hp": 55, "attack": 5, "speed": 70,
        "aggro_range": 180, "attack_range": 65, "leash_range": 360, "exp": 38, "money": 18,
        "drop": {"item_id": 100001, "num": 1},
        "drop_table": [{"item_id": 790000, "num": 1, "chance": 0.16, "tier": 0}, {"item_id": 100001, "num": 1, "chance": 0.6}],
        "source": "live_1001",
    },
    {
        "name": "黄鼬", "obj_id": 25026, "grade": 2, "hp": 70, "attack": 7, "speed": 75,
        "aggro_range": 200, "attack_range": 65, "leash_range": 380, "exp": 48, "money": 22,
        "drop": {"item_id": 100001, "num": 1},
        "drop_table": [{"item_id": 790001, "num": 1, "chance": 0.16, "tier": 0}, {"item_id": 100001, "num": 1, "chance": 0.6}],
        "source": "live_1001",
    },
    {
        "name": "白羽利鸟", "obj_id": 25012, "grade": 3, "hp": 85, "attack": 9, "speed": 80,
        "aggro_range": 210, "attack_range": 70, "leash_range": 380, "exp": 58, "money": 26,
        "drop": {"item_id": 100001, "num": 1},
        "drop_table": [{"item_id": 790004, "num": 1, "chance": 0.16, "tier": 0}, {"item_id": 100001, "num": 1, "chance": 0.6}],
        "source": "live_1001",
    },
    {
        "name": "彩翼蝶", "obj_id": 25009, "grade": 4, "hp": 100, "attack": 10, "speed": 72,
        "aggro_range": 200, "attack_range": 70, "leash_range": 380, "exp": 68, "money": 32,
        "drop": {"item_id": 100002, "num": 1},
        "drop_table": [{"item_id": 790008, "num": 1, "chance": 0.18, "tier": 0}, {"item_id": 100002, "num": 1, "chance": 0.6}],
        "source": "live_1001",
    },
    {
        "name": "[首]双影龙王", "obj_id": 25001, "grade": 39, "hp": 6200, "attack": 135, "speed": 78,
        "aggro_range": 250, "attack_range": 85, "leash_range": 460, "exp": 2100, "money": 650,
        "is_boss": True,
        "drop": {"item_id": 743004, "num": 1},
        "drop_table": [{"item_id": 743004, "num": 1, "chance": 0.45, "tier": 3}, {"item_id": 100003, "num": 2, "chance": 0.6}],
        "source": "live_notice_1023",
    },
    {
        "name": "[首]双影青面", "obj_id": 24804, "grade": 40, "hp": 6800, "attack": 145, "speed": 80,
        "aggro_range": 260, "attack_range": 85, "leash_range": 480, "exp": 2400, "money": 720,
        "is_boss": True,
        "drop": {"item_id": 744004, "num": 1},
        "drop_table": [{"item_id": 744004, "num": 1, "chance": 0.45, "tier": 4}, {"item_id": 100003, "num": 2, "chance": 0.6}],
        "source": "live_notice_1024",
    },
]


def main() -> int:
    cfg = json.load(open(MONSTERS_CONF, encoding="utf-8"))
    by_name = {m["name"]: m for m in cfg["extra_templates"]}
    added = 0
    for m in LIVE_ALIGNED_MONSTERS:
        if m["name"] not in by_name:
            cfg["extra_templates"].append(m)
            added += 1

    # 对齐 1001 试炼野外原服 4 种野怪 + 1023/1024 双影湖原服首领
    cfg["scene_templates"]["1001"] = ["月野兔", "黄鼬", "白羽利鸟", "彩翼蝶"]
    cfg["scene_templates"]["1023"] = ["水蛟", "蓝蟹", "玄甲龟", "[首]双影龙王"]
    cfg["scene_templates"]["1024"] = ["沧甲龟", "碧水蛟", "冰甲蟹", "[首]双影青面"]

    tmp = MONSTERS_CONF + ".tmp"
    with open(tmp, "w", encoding="utf-8", newline="") as fh:
        json.dump(cfg, fh, ensure_ascii=False, indent=1)
    os.replace(tmp, MONSTERS_CONF)
    shutil.copy2(MONSTERS_CONF, SNAPSHOT_MONSTERS)
    print(f"aligned live monsters: added={added}, 1001={cfg['scene_templates']['1001']}, 1023/1024 bosses updated")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
