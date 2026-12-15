"""T1：把 live 商城 137 条商品并入 server/config/items.json。

约束（docs/ROUND8-HANDOFF.md §2 T1）：
  * 键用字符串 id，已有 15 条不动；
  * type 沿用官方 shop_type（0 装备 / 2 材料 / 4 杂物），与本机语义不一致处只写
    `_map` 备注，不硬改已有条目；
  * 原子写（temp -> os.replace）。

图标：live 商城报文不带 iconId，而 zjh.inventory 启动时会遍历 items.json 取
`icon` 并交给 asset_check 验证 fileId/index 落在 pgg 内。因此每条新条目按
shop_type 映射一个「合法但通用」的图标（pgg 1.pgg / 3.pgg 前段），并在
`_map.icon` 里注明这是占位语义，后续拿到真实 iconId 再覆盖。

用法：
    python tools/_merge_live_shop.py            # 写入（自动备份 first run）
    python tools/_merge_live_shop.py --dry-run  # 只打印统计
"""

from __future__ import annotations

import argparse
import json
import os
import shutil
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
CONF = os.path.join(ROOT, "server", "config")
ITEMS = os.path.join(CONF, "items.json")
LIVE = os.path.join(CONF, "items_live_shop.json")
BACKUP = os.path.join(CONF, "items.json.bak_r8")

# shop_type -> 占位图标。1001/1004 来自 1.pgg，3001/3002 来自 3.pgg，均通过 asset_check。
ICON_BY_TYPE = {0: 3001, 1: 1001, 2: 3002, 4: 3003}
DEFAULT_ICON = 1001


def load(path: str):
    with open(path, encoding="utf-8") as fh:
        return json.load(fh)


def first_price(row: dict) -> tuple[int, int]:
    """返回 (sellMoney, moneyType)；空价格表按 0 元宝处理。"""
    prices = row.get("prices") or []
    if not prices:
        return 0, 2
    p = prices[0]
    return int(p.get("sellMoney", 0) or 0), int(p.get("moneyType", 2) or 2)


def convert(row: dict) -> dict:
    shop_type = int(row.get("shop_type", 4) or 0)
    price, money_type = first_price(row)
    icon = ICON_BY_TYPE.get(shop_type, DEFAULT_ICON)
    return {
        "type": shop_type,
        "id": int(row["id"]),
        "name": str(row.get("name", "")),
        "icon": icon,
        "level": int(row.get("limitLevel", 1) or 1),
        "can_use": 1 if shop_type == 1 else 0,
        "flags": 0,
        "num": 1,
        "sub_type": 0,
        "price": price,
        "desc": str(row.get("desc", "") or ""),
        "menu_id": int(row.get("menuId", 0) or 0),
        "menu_name": str(row.get("menuName", "") or ""),
        "prices": row.get("prices") or [],
        "_map": {
            "type": f"official shop_type={shop_type}（0 装备 / 1 药品 / 2 材料 / 4 杂物）",
            "price": f"live 商城 sellMoney={price}，moneyType={money_type}"
                     "（2=元宝）；本机 items.json.price 语义为银两，不做换算",
            "icon": f"{icon} 为 shop_type 占位图标，live 报文未带 iconId",
        },
    }


def atomic_write(path: str, data: dict) -> None:
    fd, tmp = tempfile.mkstemp(dir=os.path.dirname(path), suffix=".tmp")
    try:
        with os.fdopen(fd, "w", encoding="utf-8", newline="\n") as fh:
            json.dump(data, fh, ensure_ascii=False, indent=2)
            fh.write("\n")
        os.replace(tmp, path)
    except BaseException:
        if os.path.exists(tmp):
            os.unlink(tmp)
        raise


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--dry-run", action="store_true")
    args = ap.parse_args()

    items = load(ITEMS)
    live = load(LIVE)
    added, skipped, changed = [], [], []

    for key, row in live.items():
        sid = str(int(row["id"]))
        if sid in items:
            if items[sid].get("name") != row.get("name"):
                changed.append((sid, items[sid].get("name"), row.get("name")))
            skipped.append(sid)
            continue
        items[sid] = convert(row)
        added.append(sid)

    print(f"existing={len(live) - len(added)} added={len(added)} total={len(items)}")
    if changed:
        print("同名 id 不同名（保留本机）：")
        for sid, old, new in changed:
            print(f"  {sid}: {old!r} -> {new!r}")
    if args.dry_run:
        return 0

    if not os.path.exists(BACKUP):
        shutil.copy2(ITEMS, BACKUP)
        print("backup ->", os.path.basename(BACKUP))
    atomic_write(ITEMS, items)
    print("written:", os.path.relpath(ITEMS, ROOT))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
