# -*- coding: utf-8 -*-
"""从原服采集的 shop_full.json 回填 137 件商城商品的真实 icon 到 items.json 与 zjh.db。

修复现象：
* 之前并表脚本未读取 shop_full.json[*].parsed.goods[*].icon，导致 137 件原服商城商品
  统一使用 3001/3002/3003（pgg[3] 箭头/NPC 图标），出现坐骑变狗头/箭头、时装变钱袋的问题。
* 回填原服真实 icon（坐骑 6009、时装 6058、宠物蛋 6000、精炼石 6031、打孔符 6087、合成符 6046 等），
  并同步更新 zjh.db 中已有角色背包里的物品 icon。
"""

from __future__ import annotations

import json
import os
import shutil
import sqlite3

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SHOP_FULL = os.path.join(ROOT, "采集数据", "05_商城拍卖", "shop_full.json")
ITEMS_CONF = os.path.join(ROOT, "server", "config", "items.json")
SNAPSHOT_ITEMS = os.path.join(ROOT, "采集数据", "14_服务端配置快照", "items.json")
ASSET_INDEX = os.path.join(ROOT, "server", "config", "asset_index.json")
DB_PATH = os.path.join(ROOT, "server", "data", "zjh.db")


def main() -> int:
    shop = json.load(open(SHOP_FULL, encoding="utf-8"))
    items = json.load(open(ITEMS_CONF, encoding="utf-8"))
    assets = json.load(open(ASSET_INDEX, encoding="utf-8"))
    pgg = assets.get("pgg") or {}

    def is_valid_icon(ic: int) -> bool:
        atlas = str(ic // 1000)
        idx = ic % 1000
        info = pgg.get(atlas)
        if not info or len(info) < 2:
            return False
        return 0 <= idx < int(info[1])

    real_icons: dict[int, int] = {}
    for g in shop.get("goods") or []:
        parsed = g.get("parsed") or {}
        for it in parsed.get("goods") or []:
            gid = int(it["id"])
            ic = int(it.get("icon", 0))
            if ic > 0 and is_valid_icon(ic):
                real_icons[gid] = ic

    updated_cfg = 0
    for gid, ic in real_icons.items():
        key = str(gid)
        if key in items and int(items[key].get("icon", -1)) != ic:
            items[key]["icon"] = ic
            if isinstance(items[key].get("_map"), dict):
                items[key]["_map"]["icon"] = f"{ic}（原服 shop_full.json 实测 iconId）"
            updated_cfg += 1

    tmp = ITEMS_CONF + ".tmp"
    with open(tmp, "w", encoding="utf-8", newline="") as fh:
        json.dump(items, fh, ensure_ascii=False, indent=1)
    os.replace(tmp, ITEMS_CONF)
    shutil.copy2(ITEMS_CONF, SNAPSHOT_ITEMS)
    print(f"real_icons valid={len(real_icons)}, updated items.json={updated_cfg}")

    updated_db = 0
    if os.path.exists(DB_PATH):
        conn = sqlite3.connect(DB_PATH)
        conn.row_factory = sqlite3.Row
        rows = conn.execute("SELECT id, goods_id, extra_json FROM inventory").fetchall()
        for r in rows:
            cfg_it = items.get(str(r["goods_id"]))
            if not cfg_it:
                continue
            try:
                extra = json.loads(r["extra_json"] or "{}")
            except Exception:
                extra = {}
            if int(extra.get("icon", -1)) != int(cfg_it["icon"]):
                extra["icon"] = int(cfg_it["icon"])
                conn.execute(
                    "UPDATE inventory SET extra_json=? WHERE id=?",
                    (json.dumps(extra, ensure_ascii=False), r["id"]),
                )
                updated_db += 1
        conn.commit()
        conn.close()
        print(f"updated zjh.db inventory icons={updated_db}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
