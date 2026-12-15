# -*- coding: utf-8 -*-
"""修正 server/config/items.json 与 server/data/zjh.db 中全部装备的 icon 为原服真实 pgg[0] 装备图标（1-65）。

根因：
* 客户端装备包裹调用 getOneGoodIcon(type=0, iconId) 从 pgg[0]（共 66 帧，索引 0..65）取图；
* 旧配置给装备填了 3001-3014（位于 pgg[3] UI/杂项图集），导致：
  1) 商城里画出 NPC 标志、方向箭头、卷轴、宝箱；
  2) 装备包裹里查 pgg[0] 越界返回 null，已购装备在包裹里「隐身」。

原服 role_equipment.csv 实测图标映射（pgg[0] 1..65）：
* 武器（equip_slot=4）：飘渺剑=60, 无花刀=61, 轩辕弓=62, 逍遥扇=63, 铁血枪=64, 天魔琴=65
* 防具/饰品（按门派 0..5 偏移 +10）：
  - 脚部(3): 1+10*j   胸部(1): 2+10*j   腿部(2): 3+10*j   腰部(7): 4+10*j
  - 肩部(5): 5+10*j   头部(0): 6+10*j   戒指(9): 7+10*j   饰品(10): 8+10*j
  - 背部(11): 9+10*j  腕部(6/8): 10+10*(j%5)
"""

from __future__ import annotations

import json
import os
import shutil
import sqlite3

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ITEMS_CONF = os.path.join(ROOT, "server", "config", "items.json")
SNAPSHOT_ITEMS = os.path.join(ROOT, "采集数据", "14_服务端配置快照", "items.json")
DB_PATH = os.path.join(ROOT, "server", "data", "zjh.db")

# 门派 job(0..5) -> 原服武器图标（role_equipment.csv 实测）
JOB_WEAPON_ICON = {
    0: 60,  # 飘渺宫 剑
    1: 61,  # 无花岛 刀
    2: 64,  # 铁血门 枪
    3: 65,  # 天魔教 琴
    4: 63,  # 逍遥派 扇
    5: 62,  # 轩辕社 弓
}

# equip_slot -> pgg[0] 基础部位编号（1..10）
SLOT_BASE_ICON = {
    3: 1,   # 脚部
    1: 2,   # 胸部
    2: 3,   # 腿部
    7: 4,   # 腰部
    5: 5,   # 肩部
    0: 6,   # 头部
    9: 7,   # 戒指
    10: 8,  # 饰品
    11: 9,  # 背部
    6: 10,  # 腕部
    8: 10,  # 护腕（旧装备使用 equip_slot=8）
}


def infer_equip_icon(it: dict) -> int:
    name = str(it.get("name", ""))
    slot = it.get("equip_slot")
    # 1. 武器类：按名称或门派精准匹配 60-65
    if slot == 4 or any(w in name for w in ("剑", "刀", "枪", "琴", "扇", "弓", "主手")):
        if "刀" in name:
            return 61
        if "弓" in name:
            return 62
        if "扇" in name:
            return 63
        if "枪" in name or "戟" in name:
            return 64
        if "琴" in name:
            return 65
        if "剑" in name:
            return 60
        job = int(it.get("job", it.get("sub_type", 0))) % 6
        return JOB_WEAPON_ICON.get(job, 60)

    # 2. 防具/饰品类：按 equip_slot 或名称关键词匹配 1-59
    base = SLOT_BASE_ICON.get(slot)
    if base is None:
        if any(w in name for w in ("鞋", "靴", "履")):
            base = 1
        elif any(w in name for w in ("衣", "甲", "袍", "胸")):
            base = 2
        elif any(w in name for w in ("裤", "腿", "裳")):
            base = 3
        elif any(w in name for w in ("带", "腰", "葫芦")):
            base = 4
        elif "肩" in name:
            base = 5
        elif any(w in name for w in ("盔", "冠", "帽", "头")):
            base = 6
        elif any(w in name for w in ("戒", "扳指")):
            base = 7
        elif any(w in name for w in ("佩", "玉", "饰", "符")):
            base = 8
        elif any(w in name for w in ("氅", "背", "翼", "剑归", "披风")):
            base = 9
        elif "腕" in name:
            base = 10
        else:
            base = 2  # 默认衣服

    job = int(it.get("job", int(it.get("level", 1)) // 10)) % 6
    if base == 10:
        # 腕部实测上限 50（10, 20, 30, 40, 50）
        return 10 + 10 * (job % 5)
    return base + 10 * job


def main() -> int:
    items = json.load(open(ITEMS_CONF, encoding="utf-8"))
    bak = ITEMS_CONF + ".bak_icons"
    if not os.path.exists(bak):
        shutil.copy2(ITEMS_CONF, bak)

    fixed_cfg = 0
    for k, it in items.items():
        if int(it.get("type", -1)) == 0:
            new_icon = infer_equip_icon(it)
            if int(it.get("icon", -1)) != new_icon:
                it["icon"] = new_icon
                fixed_cfg += 1
            # 若 flags 未设置品质色且有 color，同步写入高 4 位品质色，让包裹里品质边框更清晰
            color = int(it.get("color", 0))
            if color == 0:
                lv = int(it.get("level", 1))
                color = 1 if lv >= 10 else 0
                if lv >= 20:
                    color = 2
                if lv >= 30:
                    color = 3
                if lv >= 40:
                    color = 4
                it["color"] = color
            flags = int(it.get("flags", 0))
            if (flags >> 4) == 0 and color > 0:
                it["flags"] = (flags & 0x0F) | ((color & 0x0F) << 4)

    tmp = ITEMS_CONF + ".tmp"
    with open(tmp, "w", encoding="utf-8", newline="") as fh:
        json.dump(items, fh, ensure_ascii=False, indent=1)
    os.replace(tmp, ITEMS_CONF)
    shutil.copy2(ITEMS_CONF, SNAPSHOT_ITEMS)
    print(f"updated items.json: fixed_equip_icons={fixed_cfg}")

    # 同步修正 zjh.db 中已有角色背包里的装备 icon 与 flags
    fixed_db = 0
    if os.path.exists(DB_PATH):
        conn = sqlite3.connect(DB_PATH)
        conn.row_factory = sqlite3.Row
        rows = conn.execute("SELECT id, goods_id, bag_type, extra_json FROM inventory WHERE bag_type=0").fetchall()
        for r in rows:
            gid = str(r["goods_id"])
            cfg_item = items.get(gid)
            if not cfg_item:
                continue
            try:
                extra = json.loads(r["extra_json"] or "{}")
            except Exception:
                extra = {}
            extra["icon"] = cfg_item["icon"]
            extra["flags"] = cfg_item.get("flags", extra.get("flags", 0))
            extra["color"] = cfg_item.get("color", extra.get("color", 0))
            conn.execute(
                "UPDATE inventory SET extra_json=? WHERE id=?",
                (json.dumps(extra, ensure_ascii=False), r["id"]),
            )
            fixed_db += 1
        conn.commit()
        conn.close()
        print(f"updated zjh.db inventory: fixed_rows={fixed_db}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
