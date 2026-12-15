#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""按原服全图 AOI 实测数据（work/out/live_maps_audit.json）精确修复 1001~1004 四张图：
1. server/config/npcs.json：
   - 1001 试炼野外：6 个原服 NPC（精确坐标/obj_id/imgs）
   - 1002 鹤渡镇：9 个原服 NPC
   - 1003 五毒山：3 个原服 NPC
   - 1004 襄阳城：30 个原服 NPC（含六大门派接引人 12 槽多图层 imgs）
2. server/config/monsters.json：
   - 补齐/更新 1001~1003 全部 13 种原服野怪模板（原服 obj_id / imgs / grade / hp / speed）
   - 写入 scene_live_spawns["1001"](48只)、["1002"](63只)、["1003"](62只)
   - 1004 襄阳城保持 0 只野怪（安全主城）
"""

from __future__ import annotations

import json
import os
import shutil

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LIVE_PATH = os.path.join(BASE, "work", "out", "live_maps_audit.json")
NPCS_CONF = os.path.join(BASE, "server", "config", "npcs.json")
MONS_CONF = os.path.join(BASE, "server", "config", "monsters.json")
SNAP_NPCS = os.path.join(BASE, "采集数据", "14_服务端配置快照", "npcs.json")
SNAP_MONS = os.path.join(BASE, "采集数据", "14_服务端配置快照", "monsters.json")

TARGET_SCENES = ("1001", "1002", "1003", "1004")


def build_npc_entry(n: dict) -> dict:
    imgs = [int(v) for v in (n.get("imgs") or [])]
    entry = {
        "x": int(n["x"]),
        "y": int(n["y"]),
        "name": str(n["name"]),
        "obj_id": int(n["objId"]),
        "grade": int(n.get("grade", 1)),
    }
    if len(imgs) == 1 and imgs[0] > 0:
        entry["body_id"] = imgs[0]
        entry["imgs"] = imgs
    elif imgs:
        entry["imgs"] = imgs
    return entry


def build_monster_template(g: dict, old: dict | None, sid: str) -> dict:
    grade = int(g["grade"])
    hp = int(g["maxHp"])
    name = str(g["name"])
    is_elite = name.startswith("【精】") or name.startswith("[精]")
    base_attack = max(4, int(round(grade * (4.5 if is_elite else 2.8))))
    base_exp = max(25, int(round(grade * (55 if is_elite else 22))))
    base_money = max(12, int(round(grade * (28 if is_elite else 11))))

    tpl = dict(old) if old else {}
    tpl.update(
        {
            "name": name,
            "obj_id": int(g["objId"]),
            "imgs": [int(v) for v in (g.get("imgs") or [])],
            "grade": grade,
            "hp": hp,
            "speed": int(g.get("speed", 28)),
            "attack": int(tpl.get("attack") or base_attack),
            "aggro_range": int(tpl.get("aggro_range") or (200 if is_elite else 160)),
            "attack_range": int(tpl.get("attack_range") or 70),
            "leash_range": int(tpl.get("leash_range") or 360),
            "exp": int(tpl.get("exp") or base_exp),
            "money": int(tpl.get("money") or base_money),
            "drop": tpl.get("drop") or {"item_id": 100001 if grade <= 5 else 100002, "num": 1},
            "drop_table": tpl.get("drop_table")
            or [
                {"item_id": 100001 if grade <= 5 else 100002, "num": 1, "chance": 0.6},
            ],
            "source": f"live_{sid}",
        }
    )
    if is_elite:
        tpl["is_elite"] = True
    return tpl


def atomic_write_json(path: str, data: dict, indent: int = 2) -> None:
    tmp = path + ".tmp"
    with open(tmp, "w", encoding="utf-8", newline="") as fh:
        json.dump(data, fh, ensure_ascii=False, indent=indent)
    os.replace(tmp, path)


def main() -> int:
    live = json.load(open(LIVE_PATH, encoding="utf-8"))

    # 1. 备份并更新 npcs.json
    shutil.copy2(NPCS_CONF, NPCS_CONF + ".bak_pre_live1004")
    npcs_cfg = json.load(open(NPCS_CONF, encoding="utf-8"))

    for sid in TARGET_SCENES:
        lsc = live["scenes"][sid]
        entries = [build_npc_entry(n) for n in lsc["npcs"]]
        npcs_cfg["scene_npcs"][sid] = entries
        if sid == "1001":
            npcs_cfg["npcs"] = list(entries)

    npcs_cfg["_note"] = (
        "1001-1004 已按原服实测 Cmd 132 全量对齐（含 1004 六大门派接引人 12 槽多图层 imgs）；"
        "其余场景保持原版 Q 版纸娃娃配置。"
    )
    atomic_write_json(NPCS_CONF, npcs_cfg, indent=2)
    if os.path.isdir(os.path.dirname(SNAP_NPCS)):
        shutil.copy2(NPCS_CONF, SNAP_NPCS)

    # 2. 备份并更新 monsters.json
    shutil.copy2(MONS_CONF, MONS_CONF + ".bak_pre_live1004")
    mons_cfg = json.load(open(MONS_CONF, encoding="utf-8"))

    extra = list(mons_cfg.get("extra_templates") or [])
    extra_idx = {str(m["name"]): i for i, m in enumerate(extra)}
    base_by_name = {str(m["name"]): m for m in mons_cfg.get("templates") or []}

    live_spawns = dict(mons_cfg.get("scene_live_spawns") or {})

    for sid in TARGET_SCENES:
        lsc = live["scenes"][sid]
        groups = lsc.get("monsterGroups") or []
        monsters = lsc.get("monsters") or []
        if not monsters:
            mons_cfg["scene_templates"][sid] = []
            live_spawns.pop(sid, None)
            continue

        # 更新模板
        kind_names: list[str] = []
        for g in groups:
            name = str(g["name"])
            kind_names.append(name)
            old = extra[extra_idx[name]] if name in extra_idx else base_by_name.get(name)
            new_tpl = build_monster_template(g, old, sid)
            if name in extra_idx:
                extra[extra_idx[name]] = new_tpl
            else:
                extra_idx[name] = len(extra)
                extra.append(new_tpl)

        mons_cfg["scene_templates"][sid] = kind_names
        # 写入全图精确刷怪实例列表
        live_spawns[sid] = [
            {
                "name": str(m["name"]),
                "x": int(m["x"]),
                "y": int(m["y"]),
                "obj_id": int(m["objId"]),
                "imgs": [int(v) for v in (m.get("imgs") or [])],
                "grade": int(m["grade"]),
                "hp": int(m["maxHp"]),
                "speed": int(m.get("speed", 28)),
            }
            for m in monsters
        ]

    mons_cfg["extra_templates"] = extra
    mons_cfg["scene_live_spawns"] = live_spawns
    atomic_write_json(MONS_CONF, mons_cfg, indent=1)
    if os.path.isdir(os.path.dirname(SNAP_MONS)):
        shutil.copy2(MONS_CONF, SNAP_MONS)

    print(
        "Applied live 1001-1004:",
        {
            sid: {
                "npcs": len(npcs_cfg["scene_npcs"][sid]),
                "monster_kinds": len(mons_cfg["scene_templates"][sid]),
                "monster_spawns": len(live_spawns.get(sid, [])),
            }
            for sid in TARGET_SCENES
        },
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
