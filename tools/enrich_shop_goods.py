"""补齐商城装备（menu 3）与常用消耗品（menu 25）上架条目。

约束：
- 只扩充 menu 3（道具装备/装备）与 menu 25（其他道具），不改动 menu 2/26/50 等原服菜单。
- 所有新增商品均来自 server/config/items.json，且 icon 必须通过 asset_index.json pgg 白名单。
- 幂等：已存在于目标菜单的 goodsId 不重复追加。
- JSON 读取一律使用 utf-8-sig，写出使用无 BOM utf-8。
"""

from __future__ import annotations

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SERVER_DIR = ROOT / "server"
CONFIG_DIR = SERVER_DIR / "config"

sys.path.insert(0, str(SERVER_DIR))
from zjh import asset_check  # noqa: E402

CONSUMABLE_IDS = (
    100005,  # 玉露丸
    100006,  # 大还丹
    100007,  # 九转还魂丹
    100008,  # 凝神露
    100009,  # 紫阳聚气丹
    100010,  # 龙凤双补膏
    100011,  # 回城符
    100012,  # 洗髓易筋水
    100013,  # 天山雪莲
    100019,  # 原地复活丹
    100020,  # 双倍经验丹
    100023,  # 乾坤扩容石
)


def _load_json(path: Path) -> dict:
    with open(path, encoding="utf-8-sig") as fh:
        return json.load(fh)


def _save_json(path: Path, data: dict) -> None:
    with open(path, "w", encoding="utf-8") as fh:
        json.dump(data, fh, ensure_ascii=False, indent=2)
        fh.write("\n")


def _make_entry(
    it: dict,
    *,
    money_type: int,
    price: int,
    currency: str,
    direct_buy: bool = True,
    obtain_hint: str = "",
) -> dict:
    entry = {
        "id": int(it["id"]),
        "name": str(it["name"]),
        "icon": int(it["icon"]),
        "bag": int(it.get("type", 0)),
        "level": int(it.get("level", 1)),
        "money_type": int(money_type),
        "price": int(price),
        "currency": currency,
        "bind": 0,
    }
    if not direct_buy:
        entry["direct_buy"] = False
    if obtain_hint:
        entry["obtain_hint"] = obtain_hint
    return entry


def _rare_obtain_hint(it: dict) -> tuple[bool, str]:
    """按稀有度与档位区分是否可商城直购及获取途径提示。"""
    tier = it.get("tier")
    color = int(it.get("color", 0))
    if it.get("currency") == "gold" and int(it.get("attack", 0)) > 500:
        if tier == 8:
            return False, "VIP8·天命帝王充值专属领取，或56-60级终极副本BOSS掉落"
        if tier == 7:
            return False, "VIP高阶充值活动解锁，或55级以上副本/世界BOSS掉落"
        return False, "VIP充值礼包解锁，或50级以上高阶野外/副本BOSS掉落"
    if color >= 4:
        return False, "40级以上主线/支线任务奖励，或燕京及高级野外/副本BOSS掉落"
    return True, ""


def main() -> int:
    shop_path = CONFIG_DIR / "shop.json"
    shop = _load_json(shop_path)
    items = _load_json(CONFIG_DIR / "items.json")
    pgg = _load_json(CONFIG_DIR / "asset_index.json")["pgg"]

    goods = shop["goods"]

    # 1. menu 3（道具装备 / 装备）：10-30 级过渡装可直购；40 级橙装与 18 把毕业神兵仅展示、不可直购
    m3 = list(goods.get("3") or [])
    m3_by_id = {int(g["id"]): g for g in m3}

    growth_equips = sorted(
        (
            it
            for k, it in items.items()
            if 300100 <= int(k) < 400000 and int(it.get("type", -1)) == 0
        ),
        key=lambda x: int(x["id"]),
    )
    vip_weapons = sorted(
        (
            it
            for it in items.values()
            if it.get("currency") == "gold" and int(it.get("attack", 0)) > 500
        ),
        key=lambda x: int(x["id"]),
    )

    added_m3 = 0
    updated_m3 = 0
    for it in growth_equips:
        iid = int(it["id"])
        if not asset_check.icon_ok(pgg, int(it["icon"])):
            raise ValueError(f"Invalid icon for item {iid}: {it['icon']}")
        direct_buy, obtain_hint = _rare_obtain_hint(it)
        price = max(1, int(it.get("price", 1000)))
        entry = _make_entry(
            it, money_type=0, price=price, currency="银两",
            direct_buy=direct_buy, obtain_hint=obtain_hint,
        )
        if iid in m3_by_id:
            m3_by_id[iid].clear()
            m3_by_id[iid].update(entry)
            updated_m3 += 1
        else:
            m3.append(entry)
            m3_by_id[iid] = entry
            added_m3 += 1

    for it in vip_weapons:
        iid = int(it["id"])
        if not asset_check.icon_ok(pgg, int(it["icon"])):
            raise ValueError(f"Invalid icon for item {iid}: {it['icon']}")
        direct_buy, obtain_hint = _rare_obtain_hint(it)
        gprice = max(1, int(it.get("gold_price", it.get("price", 880))))
        entry = _make_entry(
            it, money_type=2, price=gprice, currency="元宝",
            direct_buy=direct_buy, obtain_hint=obtain_hint,
        )
        if iid in m3_by_id:
            m3_by_id[iid].clear()
            m3_by_id[iid].update(entry)
            updated_m3 += 1
        else:
            m3.append(entry)
            m3_by_id[iid] = entry
            added_m3 += 1

    goods["3"] = m3

    # 2. menu 25（其他道具）：常用消耗品（银两）
    m25 = list(goods.get("25") or [])
    m25_ids = {int(g["id"]) for g in m25}
    added_m25 = 0
    for iid in CONSUMABLE_IDS:
        if iid in m25_ids:
            continue
        it = items.get(str(iid))
        if it is None:
            raise KeyError(f"Missing consumable item {iid}")
        if not asset_check.icon_ok(pgg, int(it["icon"])):
            raise ValueError(f"Invalid icon for consumable {iid}: {it['icon']}")
        price = max(1, int(it.get("price", 100)))
        m25.append(_make_entry(it, money_type=0, price=price, currency="银两"))
        m25_ids.add(iid)
        added_m25 += 1

    goods["25"] = m25
    _save_json(shop_path, shop)

    total = sum(len(v) for v in goods.values())
    uniq = len({int(g["id"]) for v in goods.values() for g in v})
    print(
        f"shop.json updated: menu3 +{added_m3} updated={updated_m3} (now {len(m3)}), "
        f"menu25 +{added_m25} (now {len(m25)}) | total={total}, unique={uniq}"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
