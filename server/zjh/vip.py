"""VIP 8 档累计充值进度与自动发奖服务（支持游戏内充值与 GM 后台管理）。

设计原则：
* 采用「充值累计 VIP 进度」模式：充值的元宝 100% 留给玩家在元宝商城自由消费，同时累计进 VIP 进度；
* 8 档累充阶梯（1 元 = 10 元宝）：60 / 300 / 980 / 3,280 / 6,480 / 12,800 / 28,800 / 64,800 元宝；
* 每档奖励与元宝直购商城双轨错开，既给足正反馈又不让首充一步毕业；
* 数据存放在独立表 role_recharge_state，不改动 roles 表结构，100% 兼容既有数据库与测试。
"""

from __future__ import annotations

import json
import time
from typing import Any

from zjh.inventory import BAG_DRUG, item_from_config

# 6 门派 8 档终极神兵 ID（VIP8 自选/按门派自动发放）
TIER8_WEAPON_BY_JOB: dict[int, int] = {
    0: 748004,  # 飘渺宫 · 坤·太虚归真剑
    1: 748104,  # 无花岛 · 坤·无相斩尘刀
    2: 748204,  # 铁血门 · 坤·皇极霸业枪
    3: 748304,  # 天魔教 · 坤·九幽玄天琴
    4: 748404,  # 逍遥派 · 坤·乾坤逍遥扇
    5: 748504,  # 轩辕社 · 坤·九州一统弓
}

# 8 档累充阶梯：(tier_level, title, required_total_gold, rewards[(item_id_or_str, num)])
# "JOB_T8_WEAPON" 表示按角色当前门派发放对应 8 档终极神兵
VIP_TIERS: tuple[dict[str, Any], ...] = (
    {
        "level": 1,
        "title": "VIP1·首充破冰",
        "required_gold": 60,
        "rmb_hint": 6,
        "desc": "开局提速，不一步毕业",
        "rewards": [(300101, 1), (901004, 1), (100020, 2), (100019, 2)],
    },
    {
        "level": 2,
        "title": "VIP2·江湖新锐",
        "required_gold": 300,
        "rmb_hint": 30,
        "desc": "战马起步，强化与扩容护航",
        "rewards": [(901002, 1), (900145, 3), (900103, 3), (100023, 1)],
    },
    {
        "level": 3,
        "title": "VIP3·名动一方",
        "required_gold": 980,
        "rmb_hint": 98,
        "desc": "逆天成长 4.4 神兽起步",
        "rewards": [(1500003182, 1), (900147, 2), (900462, 2)],
    },
    {
        "level": 4,
        "title": "VIP4·宗师降临",
        "required_gold": 3280,
        "rmb_hint": 328,
        "desc": "永久打怪经验 +25% 时装与 4 槽腰饰",
        "rewards": [(1500003186, 1), (1500003187, 1), (900149, 3)],
    },
    {
        "level": 5,
        "title": "VIP5·绝世枭雄",
        "required_gold": 6480,
        "rmb_hint": 648,
        "desc": "4 槽顶级翅膀与满阶精炼石，拉开断层",
        "rewards": [(1500003184, 1), (900150, 5), (100022, 1)],
    },
    {
        "level": 6,
        "title": "VIP6·一代霸主",
        "required_gold": 12800,
        "rmb_hint": 1280,
        "desc": "全服 +42% 极速坐骑上古凤凰",
        "rewards": [(1500003179, 1), (900150, 8), (100023, 2)],
    },
    {
        "level": 7,
        "title": "VIP7·武林至尊",
        "required_gold": 28800,
        "rmb_hint": 2880,
        "desc": "绝版称号与逆天白虎神兽",
        "rewards": [(900321, 1), (1500003188, 1), (900150, 15), (900462, 10)],
    },
    {
        "level": 8,
        "title": "VIP8·天命帝王",
        "required_gold": 64800,
        "rmb_hint": 6480,
        "desc": "本门派 8 档终极神兵与海量满级精炼资源",
        "rewards": [("JOB_T8_WEAPON", 1), (900150, 30), (100020, 20)],
    },
)

VIP_BY_LEVEL: dict[int, dict[str, Any]] = {t["level"]: t for t in VIP_TIERS}


def vip_level_for_gold(total_gold: int) -> int:
    lvl = 0
    for t in VIP_TIERS:
        if total_gold >= t["required_gold"]:
            lvl = t["level"]
    return lvl


def next_tier_info(total_gold: int) -> dict[str, Any] | None:
    for t in VIP_TIERS:
        if total_gold < t["required_gold"]:
            return {
                "level": t["level"],
                "title": t["title"],
                "required_gold": t["required_gold"],
                "remaining_gold": t["required_gold"] - total_gold,
            }
    return None


def _ensure_table(conn) -> None:
    conn.execute(
        """CREATE TABLE IF NOT EXISTS role_recharge_state(
            role_id        INTEGER PRIMARY KEY,
            total_gold     INTEGER NOT NULL DEFAULT 0,
            claimed_json   TEXT NOT NULL DEFAULT '[]',
            updated_at     INTEGER NOT NULL DEFAULT 0
        )"""
    )


def get_vip_state(store, role_id: int) -> dict[str, Any]:
    with store._lock:
        _ensure_table(store._conn)
        row = store._conn.execute(
            "SELECT total_gold, claimed_json FROM role_recharge_state WHERE role_id=?",
            (int(role_id),),
        ).fetchone()
    total_gold = int(row["total_gold"]) if row is not None else 0
    try:
        claimed = sorted({int(x) for x in json.loads(row["claimed_json"])}) if row is not None else []
    except Exception:
        claimed = []
    vip_level = vip_level_for_gold(total_gold)
    return {
        "role_id": int(role_id),
        "vip_level": vip_level,
        "vip_title": VIP_BY_LEVEL[vip_level]["title"] if vip_level in VIP_BY_LEVEL else "VIP0·江湖散人",
        "total_gold": total_gold,
        "claimed_tiers": claimed,
        "next_tier": next_tier_info(total_gold),
    }


def _resolve_reward_items(tier: dict[str, Any], job: int) -> list[tuple[int, int]]:
    out: list[tuple[int, int]] = []
    for gid, num in tier["rewards"]:
        if gid == "JOB_T8_WEAPON":
            real_id = TIER8_WEAPON_BY_JOB.get(int(job) % 6, 748004)
            out.append((real_id, int(num)))
        else:
            out.append((int(gid), int(num)))
    return out


def apply_recharge_or_vip(
    store,
    role_id: int,
    *,
    add_gold: int = 0,
    set_total_gold: int | None = None,
    set_vip_level: int | None = None,
    grant_rewards: bool = True,
) -> dict[str, Any]:
    """统一入口：
    * 游戏内充值 / GM 后台发元宝：传 add_gold > 0（同时增加 unbind_gold 与累计 total_gold）；
    * GM 后台直设 VIP 等级或累计充值额：传 set_vip_level 或 set_total_gold（不扣已有元宝）；
    * grant_rewards=True 时，自动将新解锁的 VIP 档位奖励发放进角色背包，并返回入包操作清单。
    """
    role = store.role(role_id)
    if role is None:
        raise KeyError(f"role_id {role_id} 不存在")

    state = get_vip_state(store, role_id)
    old_total = int(state["total_gold"])
    claimed = set(state["claimed_tiers"])
    cur_gold = int(role["unbind_gold"]) if "unbind_gold" in role.keys() else 0

    new_gold = cur_gold
    new_total = old_total

    if add_gold:
        new_gold = max(0, cur_gold + int(add_gold))
        if add_gold > 0:
            new_total = old_total + int(add_gold)
        store.update_vitals(role_id, unbind_gold=new_gold)

    if set_total_gold is not None:
        new_total = max(0, int(set_total_gold))
    if set_vip_level is not None:
        lvl = max(0, min(8, int(set_vip_level)))
        new_total = 0 if lvl == 0 else VIP_BY_LEVEL[lvl]["required_gold"]

    new_vip = vip_level_for_gold(new_total)
    newly_unlocked: list[int] = []
    granted_items: list[dict[str, Any]] = []
    bag_ops: list[dict[str, Any]] = []

    if grant_rewards:
        job = int(role["job"]) if "job" in role.keys() else 0
        for tier in VIP_TIERS:
            tlvl = tier["level"]
            if new_total >= tier["required_gold"] and tlvl not in claimed:
                newly_unlocked.append(tlvl)
                claimed.add(tlvl)
                for gid, num in _resolve_reward_items(tier, job):
                    try:
                        item = item_from_config(gid, num=num)
                    except KeyError:
                        continue
                    btype = int(item.get("type", BAG_DRUG))
                    slot, new_slot = store.bag_add(role_id, btype, item)
                    if slot >= 0:
                        stored = store.bag(role_id).get((btype, slot)) or item
                        granted_items.append({"tier": tlvl, "id": gid, "name": item["name"], "num": num})
                        if new_slot:
                            bag_ops.append({"op": 0, "slot": slot, "item": stored})
                        else:
                            bag_ops.append({
                                "op": 1,
                                "bag_type": btype,
                                "slot": slot,
                                "num": int(stored.get("num", num)),
                            })

    now = int(time.time())
    with store._lock:
        _ensure_table(store._conn)
        store._conn.execute(
            """INSERT INTO role_recharge_state(role_id, total_gold, claimed_json, updated_at)
               VALUES(?, ?, ?, ?)
               ON CONFLICT(role_id) DO UPDATE SET
                   total_gold=excluded.total_gold,
                   claimed_json=excluded.claimed_json,
                   updated_at=excluded.updated_at""",
            (int(role_id), new_total, json.dumps(sorted(claimed)), now),
        )
        store._conn.commit()

    return {
        "role_id": int(role_id),
        "vip_level": new_vip,
        "vip_title": VIP_BY_LEVEL[new_vip]["title"] if new_vip in VIP_BY_LEVEL else "VIP0·江湖散人",
        "total_gold": new_total,
        "unbind_gold": new_gold,
        "claimed_tiers": sorted(claimed),
        "newly_unlocked_tiers": newly_unlocked,
        "granted_items": granted_items,
        "bag_ops": bag_ops,
        "next_tier": next_tier_info(new_total),
    }
