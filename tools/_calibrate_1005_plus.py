#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""离线基于本地资源 + 1001-1004 原服实测规律，校准 1005+ 地图配置（严格不改动 1001-1004）：
1. server/config/npcs.json（仅改 scene_id > 1004）：
   - 按原服实测职业外观映射校准错位模型：
     * 铁匠类 -> obj_id=1012, body_id=4009, imgs=[4009]（原服 1004 王铁匠）
     * 帮派总管/帮派使者 -> obj_id=1007, body_id=4021, imgs=[4021]（原服 1004 帮派管理员）
     * 杂货商人/商人 -> obj_id=1007, body_id=4003, imgs=[4003]（原服 1003 游吟商人）
     * 药师/药铺/医女 -> obj_id=1007, body_id=4052, imgs=[4052]（原服 1002 小医仙）
     * 驿站/车夫 -> obj_id=1007, body_id=4011, imgs=[4011]（原服 1002/1004 千里脚）
     * 其余 NPC 剔除 1042(西域祭司) 等明显异族错位模型，统一为中原 Q 版外观。
2. server/config/monsters.json（严格不动 live_1001..1003 与 scene_live_spawns["1001".."1003"]）：
   - 统一校准 1005+ 怪物模板的 attack_range(50/56)、aggro_range(115~140)、leash_range(180)，
     彻底避免脱离攻击范围仍掉血与超远拉仇恨。
"""

from __future__ import annotations

import json
import os
import shutil

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
NPCS_CONF = os.path.join(BASE, "server", "config", "npcs.json")
MONS_CONF = os.path.join(BASE, "server", "config", "monsters.json")
SNAP_NPCS = os.path.join(BASE, "采集数据", "14_服务端配置快照", "npcs.json")
SNAP_MONS = os.path.join(BASE, "采集数据", "14_服务端配置快照", "monsters.json")

PROTECTED_SCENES = {"1001", "1002", "1003", "1004"}


def atomic_write_json(path: str, data: dict, indent: int = 2) -> None:
    tmp = path + ".tmp"
    with open(tmp, "w", encoding="utf-8", newline="") as fh:
        json.dump(data, fh, ensure_ascii=False, indent=indent)
    os.replace(tmp, path)


def calibrate_npc(entry: dict) -> bool:
    name = str(entry["name"])
    old = (entry.get("obj_id"), entry.get("body_id"), entry.get("imgs"))
    target: tuple[int, int] | None = None
    if "铁匠" in name:
        target = (1012, 4009)
    elif any(k in name for k in ("帮派总管", "帮派使者", "帮派管理")):
        target = (1007, 4021)
    elif any(k in name for k in ("杂货商人", "游吟商人", "行脚商")):
        target = (1007, 4003)
    elif any(k in name for k in ("药师", "药铺", "医女", "医仙", "郎中")):
        target = (1007, 4052)
    elif any(k in name for k in ("驿站", "车夫", "千里脚")):
        target = (1007, 4011)
    elif entry.get("obj_id") == 1042:
        # 1042(4083) 为截图里穿白头巾持法杖的异族外观，替换回中原掌柜/文士外观
        target = (1007, 4050)

    if target is not None:
        entry["obj_id"] = target[0]
        entry["body_id"] = target[1]
        entry["imgs"] = [target[1]]
    return (entry.get("obj_id"), entry.get("body_id"), entry.get("imgs")) != old


def calibrate_monster(tpl: dict) -> bool:
    if str(tpl.get("source") or "").startswith("live_100"):
        return False
    name = str(tpl.get("name", ""))
    is_special = bool(
        tpl.get("is_boss")
        or tpl.get("is_elite")
        or name.startswith("[精]")
        or name.startswith("[首]")
        or name.startswith("【精】")
    )
    old = (tpl.get("attack_range"), tpl.get("aggro_range"), tpl.get("leash_range"))
    tpl["attack_range"] = 56 if is_special else 50
    tpl["aggro_range"] = 140 if is_special else 115
    tpl["leash_range"] = 180
    return (tpl.get("attack_range"), tpl.get("aggro_range"), tpl.get("leash_range")) != old


def main() -> int:
    # 1. 校准 npcs.json (严格跳过 1001-1004)
    shutil.copy2(NPCS_CONF, NPCS_CONF + ".bak_pre_1005cal")
    npcs_cfg = json.load(open(NPCS_CONF, encoding="utf-8"))
    npc_changed = 0
    for sid, entries in npcs_cfg["scene_npcs"].items():
        if sid in PROTECTED_SCENES:
            continue
        for e in entries:
            if calibrate_npc(e):
                npc_changed += 1
    atomic_write_json(NPCS_CONF, npcs_cfg, indent=2)
    if os.path.isdir(os.path.dirname(SNAP_NPCS)):
        shutil.copy2(NPCS_CONF, SNAP_NPCS)

    # 2. 校准 monsters.json (严格跳过 live_1001..1003)
    shutil.copy2(MONS_CONF, MONS_CONF + ".bak_pre_1005cal")
    mons_cfg = json.load(open(MONS_CONF, encoding="utf-8"))
    mon_changed = 0
    for tpl in mons_cfg.get("templates", []):
        if calibrate_monster(tpl):
            mon_changed += 1
    for tpl in mons_cfg.get("extra_templates", []):
        if calibrate_monster(tpl):
            mon_changed += 1
    atomic_write_json(MONS_CONF, mons_cfg, indent=1)
    if os.path.isdir(os.path.dirname(SNAP_MONS)):
        shutil.copy2(MONS_CONF, SNAP_MONS)

    print(f"calibrated 1005+ configs: npc_changed={npc_changed}, mon_templates_changed={mon_changed} (1001-1004 untouched)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
