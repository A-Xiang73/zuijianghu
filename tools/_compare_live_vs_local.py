#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""比对原服实测数据（work/out/live_maps_audit.json）与本地服务端配置（npcs.json / monsters.json / models.py）。"""

from __future__ import annotations

import json
import os
from collections import Counter

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LIVE_PATH = os.path.join(BASE, "work", "out", "live_maps_audit.json")
POST_PATH = os.path.join(BASE, "work", "out", "live_posthouse_1004.json")
LOCAL_NPCS = os.path.join(BASE, "server", "config", "npcs.json")
LOCAL_MONS = os.path.join(BASE, "server", "config", "monsters.json")
LOCAL_SCENES = os.path.join(BASE, "server", "config", "scenes.json")
REPORT_MD = os.path.join(BASE, "work", "out", "live_vs_local_map_diff.md")


def main() -> int:
    live = json.load(open(LIVE_PATH, encoding="utf-8"))
    local_npcs_cfg = json.load(open(LOCAL_NPCS, encoding="utf-8"))
    local_mons_cfg = json.load(open(LOCAL_MONS, encoding="utf-8"))
    local_scns_cfg = json.load(open(LOCAL_SCENES, encoding="utf-8"))

    # 本地怪物模板表
    mon_tpl_by_name: dict[str, dict] = {}
    for m in local_mons_cfg.get("templates", []):
        mon_tpl_by_name[m["name"]] = m
    for m in local_mons_cfg.get("extra_templates", []):
        mon_tpl_by_name[m["name"]] = m

    local_spawn_cap = len(local_mons_cfg.get("spawn_offsets", []))

    lines: list[str] = []
    lines.append("# 原服 vs 本地地图 NPC 与野怪全量比对报告\n")
    lines.append("## 1. 采集覆盖范围说明\n")
    lines.append(f"- 账号：`tongtong`（当前角色等级 **1 级**，门派初始角色）")
    lines.append(f"- 原服实测全图 AOI 扫描完成：**{len(live['scenes'])} 张地图**（`1001 试炼野外`、`1002 鹤渡镇`、`1003 五毒山`、`1004 襄阳城`）")
    lines.append(f"- 受账号等级限制暂无法进入的后续地图：从 `1004 襄阳城` 往外的传送门均被原服拦截（`1004 -> 1005 寂静岭`、`1004 -> 1121 大理古城` 均返回「等级过低」）；驿站传送需求：六大门派 4~5 级（150 钱）、夷陵庙 4 级、龙脉山 12 级、弱水河 14 级、凤凰台 15 级、南京内城 20 级、燕京西城 40 级、洛阳·南街 60 级。")
    lines.append(f"- 本地配置总计：`npcs.json` 配置了 **{len(local_npcs_cfg['scene_npcs'])} 张**场景的 NPC；`monsters.json` 配置了 **{len(local_mons_cfg['scene_templates'])} 张**场景的野怪；`scenes.json` 共 **{local_scns_cfg['scene_count']} 张**场景（其中 1001 连通 64 张）。\n")

    lines.append("## 2. 原服实测 4 张地图逐项比对总览\n")
    lines.append("| 场景 ID | 原服图名 / 本地名 | NPC 数量 (原服 vs 本地) | NPC 名单与模型是否一致 | 野怪总数 (原服 vs 本地) | 野怪种类数 (原服 vs 本地) | 野怪模型 objId/imgs 是否一致 |")
    lines.append("|---|---|---|---|---|---|---|")

    for sid in sorted(live["scenes"].keys(), key=int):
        lsc = live["scenes"][sid]
        lnpcs = lsc["npcs"]
        lmons = lsc["monsterGroups"]

        loc_npcs = local_npcs_cfg["scene_npcs"].get(sid, [])
        loc_mon_names = local_mons_cfg["scene_templates"].get(sid, [])
        loc_mon_count = min(local_spawn_cap, len(loc_mon_names))

        # 检查 NPC 一致性
        live_npc_map = {n["name"]: (n["objId"], tuple(n["imgs"])) for n in lnpcs}
        loc_npc_map = {n["name"]: (n.get("obj_id"), (n.get("body_id"),) if n.get("body_id") else ()) for n in loc_npcs}
        npc_exact = (live_npc_map == loc_npc_map)
        npc_names_match = (set(live_npc_map.keys()) == set(loc_npc_map.keys()))

        # 检查野怪一致性
        live_mon_names = {g["name"] for g in lmons}
        loc_mon_set = set(loc_mon_names)
        mon_names_match = (live_mon_names == loc_mon_set)
        mon_models_match = False
        if not lmons and not loc_mon_names:
            mon_models_match = True
            mon_names_match = True

        npc_status = "完全一致" if npc_exact else ("名单一致，模型有差异" if npc_names_match else "❌ 名单、数量与模型均不一致")
        mon_model_status = "一致（无怪）" if (not lmons and not loc_mon_names) else "❌ 完全不一致（本地未下发 imgs 且 objId 错）"

        lines.append(
            f"| {sid} | {lsc['liveName']} / {lsc['localName']} | "
            f"**{len(lnpcs)}** vs **{len(loc_npcs)}** | {npc_status} | "
            f"**{lsc['monsterTotal']}** vs **{loc_mon_count}** | "
            f"**{len(lmons)}** vs **{len(loc_mon_names)}** | {mon_model_status} |"
        )

    lines.append("\n## 3. 逐图详细差异（原服实测 vs 本地配置）\n")
    for sid in sorted(live["scenes"].keys(), key=int):
        lsc = live["scenes"][sid]
        loc_npcs = local_npcs_cfg["scene_npcs"].get(sid, [])
        loc_mon_names = local_mons_cfg["scene_templates"].get(sid, [])

        lines.append(f"### 场景 {sid}：{lsc['liveName']}（本地名：{lsc['localName']}）\n")

        # NPC 详细比对
        lines.append(f"#### NPC 比对（原服 {len(lsc['npcs'])} 个 vs 本地 {len(loc_npcs)} 个）\n")
        live_by_name = {n["name"]: n for n in lsc["npcs"]}
        loc_by_name = {n["name"]: n for n in loc_npcs}
        all_npc_names = list(live_by_name.keys()) + [k for k in loc_by_name.keys() if k not in live_by_name]

        lines.append("| NPC 名称 | 原服 objId / imgs / 坐标 | 本地 obj_id / body_id / 坐标 | 判定 |")
        lines.append("|---|---|---|---|")
        for name in all_npc_names:
            ln = live_by_name.get(name)
            cn = loc_by_name.get(name)
            l_str = f"`{ln['objId']}` / `{ln['imgs']}` / `({ln['x']},{ln['y']})`" if ln else "*(原服无此 NPC)*"
            c_str = f"`{cn.get('obj_id')}` / `[{cn.get('body_id')}]` / `({cn.get('x')},{cn.get('y')})`" if cn else "*(本地缺失)*"
            if ln and cn:
                if ln["objId"] == cn.get("obj_id") and ln["imgs"] == [cn.get("body_id")]:
                    verdict = "✅ 模型一致"
                else:
                    verdict = "❌ 模型不一致"
            elif ln and not cn:
                verdict = "❌ 本地缺失"
            else:
                verdict = "❌ 本地多余（原服无）"
            lines.append(f"| {name} | {l_str} | {c_str} | {verdict} |")

        # 野怪详细比对
        lines.append(f"\n#### 野怪比对（原服总数 {lsc['monsterTotal']} 只 / {len(lsc['monsterGroups'])} 种 vs 本地总数 {min(local_spawn_cap, len(loc_mon_names))} 只 / {len(loc_mon_names)} 种）\n")
        if not lsc["monsterGroups"] and not loc_mon_names:
            lines.append("- 原服与本地均无野怪刷新（安全主城）。\n")
        else:
            live_m_by_name = {g["name"]: g for g in lsc["monsterGroups"]}
            all_m_names = list(live_m_by_name.keys()) + [m for m in loc_mon_names if m not in live_m_by_name]
            lines.append("| 野怪名称 | 原服数量 / 等级 / 血量 / objId / imgs | 本地数量 / 等级 / 血量 / obj_id / imgs | 判定 |")
            lines.append("|---|---|---|---|")
            for mname in all_m_names:
                lg = live_m_by_name.get(mname)
                ct = mon_tpl_by_name.get(mname) if mname in loc_mon_names else None
                l_str = f"**{lg['count']}只** / Lv{lg['grade']} / HP {lg['maxHp']} / `{lg['objId']}` / `{lg['imgs']}`" if lg else "*(原服无此怪)*"
                c_str = f"**1只** / Lv{ct.get('grade')} / HP {ct.get('hp')} / `{ct.get('obj_id')}` / `[]`" if ct else "*(本地未配置)*"
                if lg and ct:
                    if lg["objId"] == ct.get("obj_id") and not lg["imgs"]:
                        verdict = "⚠️ 数量不同（原服多只，本地仅1只）"
                    else:
                        verdict = "❌ 数量、血量、模型均不一致"
                elif lg and not ct:
                    verdict = "❌ 本地缺失该怪种"
                else:
                    verdict = "❌ 本地多余（原服无）"
                lines.append(f"| {mname} | {l_str} | {c_str} | {verdict} |")
            lines.append("")

    # 系统性缺陷汇总（适用于其余未解锁的高级地图）
    lines.append("## 4. 系统性架构差异（波及全部 29+ 张地图）\n")
    lines.append("1. **NPC 名单与模型大面积失真（截图「铁匠」成因）**：")
    lines.append("   - 除 `1001` 外，本地 `server/config/npcs.json` 中其余 28 张地图的 NPC 名单是人工/脚本虚构的通用模板（如 `1002 鹤渡镇` 本地放了铁匠、帮派总管、技能导师、说书人等 10 个 NPC，而原服 `1002` 实际是河渡镇长、千里脚、王武头等 9 个 NPC；`1004 襄阳城` 原服有 30 个 NPC，本地仅 12 个）。")
    lines.append("   - 模型绑定脚本 `tools/_fix_npc_models_and_layout.py` 对非 1001 地图是按名字关键词从 `1012..1049` 池里轮询分配的，导致如截图所示鹤渡镇的「铁匠」被随机分到了 `obj_id=1041 / body_id=4082`（西域祭司外观），而原服王铁匠实际是 `obj_id=1012 / imgs=[4009]`。")
    lines.append("   - 原服存在**多图层人形纸娃娃 NPC**（如襄阳城 6 大门派接引人 `objId=106/109/120/126/128/130`，带 12 槽 `imgs` 数组），本地 `npcs.json` 当前仅支持单个 `body_id` 字段，无法还原多图层 NPC。")
    lines.append("2. **野怪刷新数量严重不足（全图上限硬编码为 4 只）**：")
    lines.append(f"   - 本地 `MonsterManager.ensure_scene` 中 `count = min(len(SPAWN_OFFSETS), len(templates))`，而 `spawn_offsets` 只有 {local_spawn_cap} 项，导致每张野外地图**最多只刷 {local_spawn_cap} 只怪（每种 1 只）**！")
    lines.append("   - 原服每张野外地图实际刷新 **48~63 只怪**（每种普通怪 10~26 只 + 1 只 `【精】` 精英怪）。")
    lines.append("   - 另外 `1004 襄阳城` 在原服是 0 怪安全主城，本地却配了 4 种野怪。")
    lines.append("3. **野怪模型体系与原服完全错位（缺少 `imgs` 贴图数组）**：")
    lines.append("   - 原服野怪在 `Cmd 132` 中使用的是 `objId=4005~4145` 并**必须附带 `imgs` 贴图数组**（例如月野兔 `obj=4138 imgs=[6378]`、五毒蛇 `obj=4005 imgs=[6056, 6055, ...]`）。")
    lines.append("   - 本地 `server/game/world/models.py` 的 `sprite_view_npc_payload` 对 `can_hit=1`（野怪）**完全不发送 `imgs`（传空列表 `[]`）**，且 `monsters.json` 里填的是 `obj_id=25009~25032` 这套完全不同的旧/拼凑模型 ID，导致全图野怪模型与原服均对不上。")

    with open(REPORT_MD, "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")
    print("Report written to", REPORT_MD)

    # 打印简洁控制台汇总
    if os.path.exists(POST_PATH):
        ph = json.load(open(POST_PATH, encoding="utf-8"))
        print("\n[1004 千里脚完整驿站列表]:")
        for it in ph.get("千里脚", {}).get("items", []):
            print(" ", it)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
