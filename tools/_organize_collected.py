# -*- coding: utf-8 -*-
"""把 work/out/zjh_live 下已采集的产物按类别归集到仓库根 采集数据/。

原文件保持不动（脚本可重复运行，采用覆盖复制）。分类规则按文件名前缀，
无法归类的落到 99_其他。同时生成 README.md 与 索引.csv。
"""

from __future__ import annotations

import csv
import os
import shutil
from datetime import datetime

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "work", "out", "zjh_live")
APKCFG = os.path.join(SRC, "apk_config")
DST = os.path.join(ROOT, "采集数据")

# 顺序即优先级，先命中先归
RULES = [
    ("01_角色", ("role_",)),
    ("02_装备", ("equip_", "gear_", "accessory_", "weapons", "fate_table")),
    ("03_技能", ("skill_", "skills.json", "genius_tree", "_skill_scan")),
    ("04_宠物", ("pet_", "pets.csv", "round8_pet")),
    ("05_商城拍卖", ("shop_", "shop5", "round8_shop5", "goods_detail", "auction_")),
    ("06_排行榜", ("ranking_", "_rank_ids")),
    ("07_任务NPC门派", ("quest_", "quests.json", "npc_", "sect_")),
    ("08_协议与日志", ("protocol.md", "run_", "session_frames", "join_scene_frames",
                       "cmd_raw", "high_level_frames")),
    ("09_报告", ("round5_", "round6_", "round7_", "round8_tpl", "round8_report",
                 "gap_", "summary.md", "README.md", "coverage_matrix")),
    ("10_账号与连通", ("accounts_", "alt_account", "monthly_", "tongtong_login",
                       "connectivity", "probe_log", "cmd_matrix")),
    ("11_客户端配置", ()),  # apk_config 专用
    ("12_探索性探测", ("panels", "misc_tables", "ctx_sweep", "edge_probe",
                       "last_probe2", "high_level_report", "_t6_meta")),
]


def classify(name: str) -> str:
    for cat, prefixes in RULES:
        if not prefixes:
            continue
        if any(name.startswith(p) for p in prefixes):
            return cat
    if name.startswith("_"):
        return "13_批处理中间件"
    return "99_其他"


def main() -> int:
    if not os.path.isdir(SRC):
        raise SystemExit("源目录不存在: " + SRC)
    os.makedirs(DST, exist_ok=True)
    rows = []
    counts: dict[str, list[int]] = {}

    for name in sorted(os.listdir(SRC)):
        path = os.path.join(SRC, name)
        if not os.path.isfile(path):
            continue
        cat = classify(name)
        out_dir = os.path.join(DST, cat)
        os.makedirs(out_dir, exist_ok=True)
        shutil.copy2(path, os.path.join(out_dir, name))
        size = os.path.getsize(path)
        rows.append([cat, name, size, datetime.fromtimestamp(os.path.getmtime(path))
                     .strftime("%Y-%m-%d %H:%M")])
        c = counts.setdefault(cat, [0, 0])
        c[0] += 1
        c[1] += size

    # 客户端配置（apk_config）
    if os.path.isdir(APKCFG):
        out_dir = os.path.join(DST, "11_客户端配置")
        os.makedirs(out_dir, exist_ok=True)
        for name in sorted(os.listdir(APKCFG)):
            path = os.path.join(APKCFG, name)
            if not os.path.isfile(path):
                continue
            shutil.copy2(path, os.path.join(out_dir, name))
            size = os.path.getsize(path)
            rows.append(["11_客户端配置", name, size, datetime.fromtimestamp(os.path.getmtime(path))
                         .strftime("%Y-%m-%d %H:%M")])
            c = counts.setdefault("11_客户端配置", [0, 0])
            c[0] += 1
            c[1] += size

    # 服务端合并产物快照（非原始采集，便于一个目录看全）
    snap_dir = os.path.join(DST, "14_服务端配置快照")
    os.makedirs(snap_dir, exist_ok=True)
    for name in ("items.json", "quests.json", "skills.json", "npcs.json"):
        path = os.path.join(ROOT, "server", "config", name)
        if not os.path.isfile(path):
            continue
        shutil.copy2(path, os.path.join(snap_dir, name))
        size = os.path.getsize(path)
        rows.append(["14_服务端配置快照", name, size, datetime.fromtimestamp(os.path.getmtime(path))
                     .strftime("%Y-%m-%d %H:%M")])
        c = counts.setdefault("14_服务端配置快照", [0, 0])
        c[0] += 1
        c[1] += size

    with open(os.path.join(DST, "索引.csv"), "w", encoding="utf-8-sig", newline="") as fh:
        w = csv.writer(fh)
        w.writerow(["类别", "文件", "字节", "修改时间"])
        w.writerows(rows)

    total_n = len(rows)
    total_b = sum(r[2] for r in rows)
    lines = [
        "# 采集数据总目录",
        "",
        "来源：`work/out/zjh_live/`（原文件保留不删）+ `work/out/zjh_live/apk_config/`",
        "整理时间：%s　文件数：%d　合计：%.1f MB" % (
            datetime.now().strftime("%Y-%m-%d %H:%M"), total_n, total_b / 1024 / 1024),
        "",
        "重跑整理：`python tools/_organize_collected.py`（覆盖复制，原目录不动）",
        "",
        "## 目录",
        "",
        "| 目录 | 文件数 | 大小 | 内容 |",
        "|---|---|---|---|",
    ]
    desc = {
        "01_角色": "角色档案 208 份（role_profiles.csv / role_equipment.csv 及各批原始回包）",
        "02_装备": "594 条装备模板（属性全）、缺名清单 330 条、饰品/武器",
        "03_技能": "54 技能总表、飘渺宫 81 条逐级数值、天赋树",
        "04_宠物": "12 只宠物结构、技能效果、外观",
        "05_商城拍卖": "商城 152→222 条、充值中心 probe、拍卖行",
        "06_排行榜": "type1/2/8-15 分页原始数据",
        "07_任务NPC门派": "任务 id 清单 166 个、NPC 对话、门派轮换",
        "08_协议与日志": "protocol.md 全文、原始帧、运行日志",
        "09_报告": "第 5-8 轮报告、缺口矩阵与缺口报告",
        "10_账号与连通": "8 个备用账号状态、月卡校验、连通性",
        "11_客户端配置": "APK 内 dex/场景/对象/命令表",
        "12_探索性探测": "各面板/经脉/杂项试探回包",
        "13_批处理中间件": "id 池、批次文本",
        "14_服务端配置快照": "采集后并入 server/config 的成品配置（items/quests/skills/npcs）",
        "99_其他": "未归类文件",
    }
    for cat in sorted(counts):
        c = counts[cat]
        lines.append("| %s | %d | %.1f KB | %s |" % (
            cat, c[0], c[1] / 1024, desc.get(cat, "")))

    lines += [
        "",
        "## 未完成缺口（详见 docs/ROUND8-HANDOFF.md）",
        "",
        "- T6 角色档案 208 / 825（其余离线，需峰值时段重扫）",
        "- T8 4-8 档装备名 330 条（服务端下发，客户端无路径）",
        "- T9 任务正文 165 / 166 条未取（等级前置）",
        "- T4 另 5 门派 45 个技能逐级数值（需对应门派角色 + 月卡）",
        "",
        "## 已并入服务端的产物",
        "",
        "- `server/config/items.json`（222 条，含 live 商城 137 条）",
        "- `server/config/quests.json`、`skills.json`、`npcs.json`、`monsters.json` 等",
        "",
    ]
    with open(os.path.join(DST, "README.md"), "w", encoding="utf-8", newline="") as fh:
        fh.write("\n".join(lines))

    print("files", total_n, "size %.1f MB" % (total_b / 1024 / 1024))
    for cat in sorted(counts):
        print(" ", cat, counts[cat][0])
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
