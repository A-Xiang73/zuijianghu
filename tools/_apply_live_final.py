#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""把 work/out/live_maps_final.json 的原服实测数据写入服务端配置。

覆盖范围：1001-1008 全部场景的 NPC 点位/模型、野怪种类/等级/血量/模型、
逐只刷怪坐标；1004 襄阳城保持无野怪。其余场景与任务配置不动。

数据来源：cmd132 SPRITE_VIEW 全图 AOI 扫描（多轮取最大数量），
字段对应关系：
    npcs[].objId/imgs/x/y/grade  -> npcs.json scene_npcs
    monsterGroups[]              -> monsters.json extra_templates + scene_templates
    spawns[]                     -> monsters.json scene_live_spawns
"""

from __future__ import annotations

import json
import os
import shutil
import time

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LIVE_PATH = os.path.join(BASE, "work", "out", "live_maps_final.json")
NPCS_CONF = os.path.join(BASE, "server", "config", "npcs.json")
MONS_CONF = os.path.join(BASE, "server", "config", "monsters.json")
SCENES_CONF = os.path.join(BASE, "server", "config", "scenes.json")
SNAP_DIR = os.path.join(BASE, "采集数据", "14_服务端配置快照")

# 默认以 live_maps_final.json 里实测到的全部场景为准；
# 兼容旧行为时仍可用环境变量 ZJH_TARGET_SCENES 限定子集（逗号分隔）。
_ENV_TARGETS = os.environ.get("ZJH_TARGET_SCENES", "").strip()
TARGET_SCENES: tuple[str, ...] = ()
STAMP = time.strftime("%Y%m%d_%H%M%S")


def atomic_write_json(path: str, data: dict, indent: int = 2) -> None:
    tmp = path + ".tmp"
    with open(tmp, "w", encoding="utf-8", newline="\n") as fh:
        json.dump(data, fh, ensure_ascii=False, indent=indent)
        fh.write("\n")
    os.replace(tmp, path)


def backup(path: str, tag: str) -> str:
    """每次运行留一份带时间戳的备份，不覆盖历史备份。"""
    dst = f"{path}.bak_{tag}_{STAMP}"
    if not os.path.exists(dst):
        shutil.copy2(path, dst)
    return dst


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
    if imgs:
        entry["imgs"] = imgs
    # 原服 NPC 功能标志（5=对话, 13=传送, 9/38/39=商店, 20=帮派, 35=武学…）。
    # 保留在配置里，后续 NPC 菜单按它下发。
    if n.get("flags"):
        entry["flags"] = [int(v) for v in n["flags"]]
    return entry


def build_monster_template(g: dict, old: dict | None, sid: str) -> dict:
    grade = int(g["grade"])
    hp = int(g["maxHp"])
    name = str(g["name"])
    is_elite = name.startswith("【精】") or name.startswith("[精]")
    is_boss = name.startswith("【首】") or name.startswith("[首]") or name.startswith("[首]")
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
            or [{"item_id": 100001 if grade <= 5 else 100002, "num": 1, "chance": 0.6}],
            "source": f"live_{sid}",
        }
    )
    if is_elite:
        tpl["is_elite"] = True
    if is_boss:
        tpl["is_boss"] = True
    return tpl


def main() -> int:
    live = json.load(open(LIVE_PATH, encoding="utf-8"))["scenes"]
    global TARGET_SCENES
    if _ENV_TARGETS:
        TARGET_SCENES = tuple(x.strip() for x in _ENV_TARGETS.split(",") if x.strip())
    else:
        TARGET_SCENES = tuple(sorted(live, key=int))
    print(f"[apply] scenes={len(TARGET_SCENES)}")

    # ---------- npcs.json ----------
    backup(NPCS_CONF, "pre_live_final")
    npcs_cfg = json.load(open(NPCS_CONF, encoding="utf-8"))
    scene_npcs = npcs_cfg.setdefault("scene_npcs", {})

    npc_stats: dict[str, int] = {}
    for sid in TARGET_SCENES:
        if sid not in live:
            continue
        entries = [build_npc_entry(n) for n in live[sid]["npcs"]]
        scene_npcs[sid] = entries
        npc_stats[sid] = len(entries)
    # 默认表（登录前/未分场景时用）取新手图 1001
    npcs_cfg["npcs"] = [
        {k: v for k, v in e.items() if k != "flags"} for e in scene_npcs["1001"]
    ]
    npcs_cfg["_note"] = (
        "1001-1015 已按原服 cmd132 全图 AOI 实测对齐：NPC 名称/坐标/objId/多图层 imgs 均取自原服；"
        "1001 原服名为「试炼野外」。1012 云雾岭/1019 燕子坞/南京内城需角色达 Lv20 后继续采集。"
    )
    atomic_write_json(NPCS_CONF, npcs_cfg)

    # ---------- monsters.json ----------
    backup(MONS_CONF, "pre_live_final")
    mons_cfg = json.load(open(MONS_CONF, encoding="utf-8"))

    extra = list(mons_cfg.get("extra_templates") or [])
    extra_idx = {str(m["name"]): i for i, m in enumerate(extra)}
    base_by_name = {str(m["name"]): m for m in mons_cfg.get("templates") or []}
    live_spawns = dict(mons_cfg.get("scene_live_spawns") or {})
    monkey_patch = dict(mons_cfg.get("scene_templates") or {})

    mon_stats: dict[str, dict] = {}
    for sid in TARGET_SCENES:
        if sid not in live:
            continue
        lsc = live[sid]
        groups = lsc.get("monsterGroups") or []
        spawns = lsc.get("spawns") or []
        if not groups:
            monkey_patch[sid] = []
            live_spawns.pop(sid, None)
            mon_stats[sid] = {"kinds": 0, "spawns": 0}
            continue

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

        # 同名怪可能跨图出现（赤莲卒 1007/1008）：以最后一张图的模板为准，
        # 但血量/等级取各自场景的实测值会冲突，这里保留先出现值，仅补 source。
        monkey_patch[sid] = kind_names
        live_spawns[sid] = [
            {
                "name": str(m["name"]),
                "x": int(m["x"]),
                "y": int(m["y"]),
                "obj_id": int(m["objId"]) if "objId" in m else int(m.get("obj_id", 0)),
                "imgs": [int(v) for v in (m.get("imgs") or [])],
                "grade": int(m["grade"]),
                "hp": int(m["maxHp"]) if "maxHp" in m else int(m.get("hp", 50)),
                "speed": int(m.get("speed", 28)),
            }
            for m in spawns
        ]
        mon_stats[sid] = {"kinds": len(kind_names), "spawns": len(live_spawns[sid])}

    mons_cfg["extra_templates"] = extra
    mons_cfg["scene_templates"] = monkey_patch
    mons_cfg["scene_live_spawns"] = live_spawns
    atomic_write_json(MONS_CONF, mons_cfg, indent=1)

    # ---------- scenes.json：1001 场景名对齐原服 ----------
    backup(SCENES_CONF, "pre_live_final")
    scenes_cfg = json.load(open(SCENES_CONF, encoding="utf-8"))
    scene_1001 = scenes_cfg.get("scenes", {}).get("1001")
    if scene_1001 and scene_1001.get("name") == "碧桃山":
        scene_1001["name"] = "试炼野外"
        # 相邻场景里指向 1001 的传送区名字同步改，避免传送提示仍显示旧名
        for sid, sc in scenes_cfg.get("scenes", {}).items():
            for area in sc.get("areas") or []:
                if int(area.get("target", -1)) == 1001 and area.get("name") == "碧桃山":
                    area["name"] = "试炼野外"
        atomic_write_json(SCENES_CONF, scenes_cfg)

    # ---------- 快照归档 ----------
    if os.path.isdir(SNAP_DIR):
        for src in (NPCS_CONF, MONS_CONF, SCENES_CONF):
            shutil.copy2(src, os.path.join(SNAP_DIR, os.path.basename(src)))

    print(
        json.dumps(
            {
                "npcs": npc_stats,
                "monsters": mon_stats,
                "extra_templates": len(extra),
            },
            ensure_ascii=False,
        )
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
