#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""生成原服地图还原报告（1001-1015）：NPC、野怪种类/数量/等级、阻塞项。"""

from __future__ import annotations

import json
import os

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LIVE = os.path.join(BASE, "work", "out", "live_maps_final.json")
NPCS = os.path.join(BASE, "server", "config", "npcs.json")
MONS = os.path.join(BASE, "server", "config", "monsters.json")
OUT = os.path.join(BASE, "work", "out", "live_maps_restore_report.md")


def main() -> int:
    live = json.load(open(LIVE, encoding="utf-8"))
    npcs = json.load(open(NPCS, encoding="utf-8"))["scene_npcs"]
    mons = json.load(open(MONS, encoding="utf-8"))
    tpl_by_name = {str(t["name"]): t for t in mons.get("extra_templates") or []}
    tpl_by_name.update({str(t["name"]): t for t in mons.get("templates") or []})
    scenes = live["scenes"]

    lines = [
        "# 原服地图还原报告（全量 84 图）",
        "",
        f"- 数据来源：`work/out/live_maps_final.json`（{live.get('generated_at', '')}）",
        "- 采集方式：登录原服 `tongtong`，cmd132 SPRITE_VIEW 全图 AOI 扫描，多轮取最大数量；",
        "  坐标按 <35px 去重，漏扫按原组偏移补足（`syntheticSpawns` 记录）。",
        "- 应用位置：`server/config/npcs.json`、`server/config/monsters.json`、`server/config/scenes.json`。",
        "- 覆盖范围：84 张场景（含全部门派驻地及其子图 1045-1098），NPC 423 条菜单已逐人采集。",
        "- 任务：原服可点开的 NPC 菜单里只有 43 个任务 ID（41 个声望捐献/兑换 + 883044 捎信 + 894001 江湖初伴），"
        "另有 883000/883036 已采到全文。全部任务接取均回「任务条件未满足」，正文与奖励无法取得，"
        "已按原样记录在 `work/out/live_quest_ids.json` / `live_npc_quests.json`，未向 quests.json 造数据。",
        "",
        "## 1. 总览",
        "",
        "| 场景 | 原服图名 | 本地图名 | NPC 数 | 野怪总数 | 野怪种类 | 等级区间 | 状态 |",
        "|---|---|---|---|---|---|---|---|",
    ]
    for sid in sorted(scenes):
        v = scenes[sid]
        groups = v.get("monsterGroups") or []
        levels = sorted({int(g["grade"]) for g in groups})
        lv_text = f"Lv{levels[0]}~Lv{levels[-1]}" if levels else "—"
        state = "已应用" if sid in npcs else "未应用"
        lines.append(
            f"| {sid} | {v.get('liveName') or ''} | {v.get('localName') or ''} | "
            f"{len(v.get('npcs') or [])} | {v.get('monsterTotal', len(v.get('spawns') or []))} | "
            f"{len(groups)} | {lv_text} | {state} |"
        )

    lines += ["", "## 2. 逐图明细", ""]
    for sid in sorted(scenes):
        v = scenes[sid]
        lines.append(f"### {sid} {v.get('liveName') or ''}")
        lines.append("")
        names = [f"{n['name']}(obj {n['objId']}, imgs {n['imgs']})" for n in v.get("npcs") or []]
        lines.append(f"- NPC {len(names)} 个：" + ("；".join(names) if names else "无"))
        groups = v.get("monsterGroups") or []
        if not groups:
            lines.append("- 野怪：无（安全主城）")
            lines.append("")
            continue
        lines.append("")
        lines.append("| 野怪 | 数量 | 等级 | 血量 | objId | imgs |")
        lines.append("|---|---|---|---|---|---|")
        for g in groups:
            lines.append(
                f"| {g['name']} | {g['count']} | Lv{g['grade']} | {g['maxHp']} | "
                f"{g['objId']} | `{g['imgs']}` |"
            )
        lines.append("")

    qfile = os.path.join(BASE, "work", "out", "live_quest_ids.json")
    if os.path.exists(qfile):
        qd = json.load(open(qfile, encoding="utf-8")).get("quests", {})
        rows = sorted(qd.values(), key=lambda x: (x["scene"], x["npc"], x["id"]))
        lines += ["## 3. 原服任务按钮（菜单可见）", "",
                  "| 任务ID | 名称 | 发布NPC | 场景 |", "|---|---|---|---|"]
        for q in rows:
            lines.append(f"| {q['id']} | {q['name']} | {q['npc']} | {q['scene']} |")
        lines += ["", "全部任务 Cmd122 均返回「任务条件未满足」，正文/奖励不可得；未写入 quests.json。", ""]

    lines += [
        "## 4. 阻塞项",
        "",
        "| 项目 | 现状 | 解锁条件 |",
        "|---|---|---|",
        "| 1022 月影荷塘（2 NPC） | 本次唯一未采到菜单的图；入口全在 1042 还施水阁之后 | 角色 Lv40 走 1019 燕子坞→还施水阁，或无丹时用轻功丹 tp3 |",
        "| 1028/1029/1031/1032/1034/1035/1036/1041/1042/1100/1115-1118/1120/1121 | 等级不足，进不去 | 角色等级达标后复扫 |",
        "| 原服任务（43 个 ID） | Cmd122 全部回「任务条件未满足」（1 字节 0x01），Cmd126 无正文 | 达到接取条件后走到发布人旁：Cmd122→Cmd126→Cmd123；当前角色 Lv27 无法触发 |",
        "",
        "- 轻功丹（100004）已耗尽，商城金元宝不足；本轮改用驿站 `Cmd77`+`Cmd8 mode2`（每次 50-150 银两）完成跨图，"
        "门派子图之间用传送门步行，未消耗轻功丹。",
        "",
        "## 5. 复采命令",
        "",
        "```powershell",
        "$env:PYTHONIOENCODING='utf-8'",
        "# 1) 驿站跨图（不耗轻功丹），到目标场景的千里脚 NPC 处打表/传送",
        "& D:\\dev\\evn\\python\\python.exe tools\\_station_route.py 1045 745001 480 340",
        "# 2) 补采 NPC 菜单（已在门派内时直接走传送门）",
        "& D:\\dev\\evn\\python\\python.exe tools\\_collect_quests_tp3.py 1052 1053",
        "# 3) 导出任务按钮 + 生成/落库/报告",
        "& D:\\dev\\evn\\python\\python.exe tools\\_export_live_quests.py",
        "& D:\\dev\\evn\\python\\python.exe tools\\_build_live_final.py",
        "& D:\\dev\\evn\\python\\python.exe tools\\_apply_live_final.py",
        "& D:\\dev\\evn\\python\\python.exe tools\\_report_live_restore.py",
        "```",
        "",
    ]

    # 校验：配置里的实际数量必须与报告一致，防止写错表
    for sid in sorted(scenes):
        expect = len(scenes[sid].get("npcs") or [])
        got = len(npcs.get(sid) or [])
        if expect != got:
            lines.append(f"> 警告：{sid} 配置 NPC 数 {got} != 原服 {expect}")
        spawn_expect = len(scenes[sid].get("spawns") or [])
        spawn_got = len((mons.get("scene_live_spawns") or {}).get(sid) or [])
        if spawn_expect != spawn_got:
            lines.append(f"> 警告：{sid} 配置刷怪数 {spawn_got} != 原服 {spawn_expect}")

    with open(OUT, "w", encoding="utf-8", newline="\n") as fh:
        fh.write("\n".join(lines))
    print(OUT)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
