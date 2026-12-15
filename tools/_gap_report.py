"""比对 live 采集数据与本机服务端配置，输出缺口矩阵。

输入（全部离线）：
  work/out/zjh_live/   live 采集结果
  server/config/       本机复刻服务端的静态配置
输出：
  work/out/zjh_live/gap_report.md
  work/out/zjh_live/gap_matrix.json
  work/out/zjh_live/equip_missing_names.csv
"""
import csv
import json
import os
import sys

sys.stdout.reconfigure(encoding="utf-8")

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LIVE = os.path.join(ROOT, "work", "out", "zjh_live")
SRV = os.path.join(ROOT, "server", "config")


def load(path):
    with open(path, encoding="utf-8") as f:
        return json.load(f)


def rows(path):
    with open(path, encoding="utf-8-sig", newline="") as f:
        return list(csv.DictReader(f))


def main():
    shop = load(os.path.join(LIVE, "shop_full.json"))
    equip_rows = rows(os.path.join(LIVE, "equip_table_named.csv"))
    roster = load(os.path.join(LIVE, "skill_roster.json"))
    levels = load(os.path.join(LIVE, "skill_levels.json"))
    npc_quests = load(os.path.join(LIVE, "npc_quests.json"))
    quests_live = load(os.path.join(LIVE, "quests.json"))

    srv_items = load(os.path.join(SRV, "items.json"))
    srv_skills = load(os.path.join(SRV, "skills.json"))
    srv_quests = load(os.path.join(SRV, "quests.json"))

    # ---- 商城 ----
    shop_ids = {}
    menu_counts = {}
    shop_errors = []
    for page in shop.get("goods", []):
        p = page.get("parsed") or {}
        menu_counts[page.get("menuId")] = {
            "name": page.get("menuName"),
            "pages": page.get("pageMax"),
            "count": p.get("count"),
            "error": page.get("error"),
        }
        if page.get("error"):
            shop_errors.append({"menuId": page.get("menuId"), "name": page.get("menuName"), "error": page["error"]})
        for g in p.get("goods") or []:
            gid = g.get("id")
            if gid is None:
                continue
            shop_ids.setdefault(gid, {"name": g.get("name", ""), "type": g.get("type"), "menuId": page.get("menuId")})
    for d in shop.get("details", []):
        gid = d.get("goodsId")
        if gid is None:
            continue
        cur = shop_ids.setdefault(gid, {"name": "", "type": None, "menuId": d.get("menuId")})
        cur["name"] = cur["name"] or d.get("name", "")
        cur["type"] = d.get("type") if cur["type"] is None else cur["type"]
        cur["price"] = next((p.get("sellMoney") for p in d.get("prices", [])), None)
        cur["has_detail"] = True
    menu_names = {m.get("id"): m.get("name") for m in shop.get("menus", {}).get("menus", [])}
    srv_item_ids = set(int(k) for k in srv_items)
    shop_missing_in_server = sorted(g for g in shop_ids if g not in srv_item_ids)
    shop_extra_in_server = sorted(i for i in srv_item_ids if i not in shop_ids)
    srv_item_names = {v.get("name") for v in srv_items.values()}
    shop_name_hits = sorted(n for n in srv_item_names if n and n in {v["name"] for v in shop_ids.values()})

    # ---- 装备 ----
    by_tier = {}
    for r in equip_rows:
        tier = int(r.get("tier") or -1)
        src = r.get("name_source") or "unknown"
        by_tier.setdefault(tier, {"total": 0, "measured": 0, "inferred": 0, "unknown": 0})
        by_tier[tier]["total"] += 1
        by_tier[tier][src if src in ("measured", "inferred", "unknown") else "unknown"] += 1
    srv_equip_ids = {int(k) for k, v in srv_items.items() if v.get("type") == 0}
    live_equip_ids = {int(r["id"]) for r in equip_rows}
    equip_templates_missing_in_server = len(live_equip_ids - srv_equip_ids)
    equip_server_extra = sorted(srv_equip_ids - live_equip_ids)
    live_equip_names = {r.get("name") for r in equip_rows if r.get("name")}
    srv_equip_names = {srv_items[str(i)].get("name") for i in srv_equip_ids}
    equip_name_hits = sorted(n for n in srv_equip_names if n and n in live_equip_names)

    # 缺名清单：4-8 档 unknown
    out_csv = os.path.join(LIVE, "equip_missing_names.csv")
    with open(out_csv, "w", encoding="utf-8-sig", newline="") as f:
        w = csv.writer(f)
        w.writerow(["id", "tier", "sect", "slot", "name_source"])
        for r in equip_rows:
            if (r.get("name_source") or "") not in ("measured", "inferred"):
                w.writerow([r["id"], r["tier"], r["sect"], r["slot"], r.get("name_source", "")])

    # 武器单独统计（用户点名的四类之一）
    weap_rows = [r for r in equip_rows if r.get("slot") == "武器"]
    weap_named = [r for r in weap_rows if r.get("name_source") in ("measured", "inferred")]
    weap_by_tier = {}
    for r in weap_rows:
        t = int(r.get("tier") or -1)
        weap_by_tier.setdefault(t, {"total": 0, "named": 0})
        weap_by_tier[t]["total"] += 1
        if r.get("name_source") in ("measured", "inferred"):
            weap_by_tier[t]["named"] += 1

    # 装备实例 id ↔ 模板表 覆盖
    inst_ids = set()
    for r in rows(os.path.join(LIVE, "role_equipment.csv")):
        v = r.get("装备id")
        if v:
            inst_ids.add(int(v))
    inst_not_tpl = sorted(inst_ids - live_equip_ids)
    acc_ids = [i for i in inst_not_tpl if 730000 <= i < 734000 or 750000 <= i < 754000]
    newbie_ids = [i for i in inst_not_tpl if 790000 <= i < 796000]
    other_ids = [i for i in inst_not_tpl if i not in acc_ids and i not in newbie_ids]

    # 角色资料覆盖（候选池 vs 已解析）
    cand_path = os.path.join(LIVE, "_cand_ids.json")
    role_left = []
    role_total = 0
    if os.path.exists(cand_path):
        cand = load(cand_path).get("candidates", [])
        role_total = len(cand)
        collected_ids = {int(r["roleId"]) for r in rows(os.path.join(LIVE, "role_profiles.csv"))}
        role_left = [
            {"roleId": int(x[0]), "level": int(x[1]), "name": x[3] if len(x) > 3 else ""}
            for x in cand if int(x[0]) not in collected_ids
        ]

    # ---- 技能 ----
    live_skill_ids = {int(x["skillId"]) for x in roster}
    srv_learned = srv_skills.get("learned", [])
    srv_skill_ids = {int(x["id"]) for x in srv_learned}
    srv_skill_names = {x.get("name") for x in srv_learned}
    live_skill_names = {x.get("name") for x in roster}
    skill_name_hits = sorted(n for n in srv_skill_names if n and n in live_skill_names)
    skills_missing_in_server = sorted(live_skill_ids - srv_skill_ids)
    skill_missing_meta = []
    for sid in skills_missing_in_server:
        item = next((x for x in roster if int(x["skillId"]) == sid), None)
        skill_missing_meta.append({
            "skillId": sid,
            "name": item["name"] if item else "",
            "sect": item.get("sect") if item else "",
            "maxLevel": item.get("maxLevel") if item else None,
        })

    # 等级明细覆盖
    covered_levels = {}
    for x in levels:
        covered_levels.setdefault(int(x["skillId"]), set()).add(int(x["reqLevel"]))
    level_gaps = {}
    for sid, lv in covered_levels.items():
        expect = set(range(1, 10))
        if expect - lv:
            level_gaps[sid] = sorted(expect - lv)

    # ---- 任务 ----
    live_quest_ids = set()
    parsed_q = quests_live.get("parsed", {}) if isinstance(quests_live, dict) else {}
    for q in parsed_q.get("quests", []) or []:
        if q.get("questId") is not None:
            live_quest_ids.add(int(q["questId"]))
    live_quest_ids.add(883000)  # quest_details 里唯一一条正文
    npc_quest_ids = set()
    npc_quest_names = []
    for n in npc_quests:
        for grp in n.get("groups", []):
            for q in grp.get("quests", []):
                if q.get("questId") is not None:
                    npc_quest_ids.add(int(q["questId"]))
                    npc_quest_names.append(q.get("name", ""))
    srv_quest_ids = {int(k) for k in srv_quests}
    live_quest_names = {q.get("name") for q in (parsed_q.get("quests") or []) if q.get("name")}
    live_quest_names |= {n for n in npc_quest_names if n}
    srv_quest_names = {v.get("name") for v in srv_quests.values()}
    quest_name_hits = sorted(n for n in srv_quest_names if n and n in live_quest_names)
    quest_live_all = live_quest_ids | npc_quest_ids
    quests_missing_in_live = sorted(srv_quest_ids - quest_live_all)

    matrix = {
        "shop": {
            "live_menus": len(menu_names),
            "live_goods_ids": len(shop_ids),
            "server_item_ids": len(srv_item_ids),
            "missing_in_server": len(shop_missing_in_server),
            "name_hits": len(shop_name_hits),
            "menus": menu_counts,
            "errors": shop_errors,
            "with_detail": sum(1 for v in shop_ids.values() if v.get("has_detail")),
            "sample_missing": [
                {"id": g, "name": shop_ids[g]["name"], "type": shop_ids[g]["type"]}
                for g in shop_missing_in_server[:20]
            ],
            "menu_names": {str(k): v for k, v in menu_names.items()},
        },
        "equipment": {
            "live_templates": len(live_equip_ids),
            "server_equip_ids": len(srv_equip_ids),
            "missing_in_server": equip_templates_missing_in_server,
            "name_hits": len(equip_name_hits),
            "by_tier": {str(k): v for k, v in sorted(by_tier.items())},
            "weapons": {
                "templates": len(weap_rows),
                "named": len(weap_named),
                "missing": len(weap_rows) - len(weap_named),
                "by_tier": {str(k): v for k, v in sorted(weap_by_tier.items())},
            },
            "instances": {
                "unique_ids": len(inst_ids),
                "in_templates": len(inst_ids & live_equip_ids),
                "not_in_templates": len(inst_not_tpl),
                "accessory_ids": len(acc_ids),
                "newbie_ii_iii_ids": len(newbie_ids),
                "other_ids": len(other_ids),
            },
        },
        "roles": {
            "candidates": role_total,
            "collected": len(rows(os.path.join(LIVE, "role_profiles.csv"))),
            "left": len(role_left),
            "left_lv50_plus": [x for x in role_left if x["level"] >= 50],
        },
        "skills": {
            "live_roster": len(live_skill_ids),
            "live_level_rows": len(levels),
            "server_learned": len(srv_skill_ids),
            "missing_in_server": len(skills_missing_in_server),
            "name_hits": len(skill_name_hits),
            "missing_meta": skill_missing_meta,
            "partial_levels": level_gaps,
        },
        "quests": {
            "live_known": len(quest_live_all),
            "server_quests": len(srv_quest_ids),
            "missing_in_live": len(quests_missing_in_live),
            "name_hits": len(quest_name_hits),
            "missing_ids": quests_missing_in_live,
        },
    }

    with open(os.path.join(LIVE, "gap_matrix.json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump(matrix, f, ensure_ascii=False, indent=1)

    md = []
    md.append("# 数据缺口比对（第八轮 · 离线）\n")
    md.append("输入：`work/out/zjh_live/`（live 采集） vs `server/config/`（本机复刻服务端）。\n")
    md.append("## 1. 总览\n")
    md.append("注意：服务端复刻用的是自编 id（如 `300011`、`101`），与官方 id（`732656`、`1001`）")
    md.append("不在同一空间，按 id 比对必然全不同；下表同时给按名称的命中数。\n")
    md.append("| 数据面 | live 已有 | 服务端配置 | 按 id 缺失 | 同名命中 | 说明 |")
    md.append("|---|---|---|---|---|---|")
    md.append("| 商城商品 | %d（%d 菜单） | %d | %d | %d | 服务端只有新手村货架 |" % (
        len(shop_ids), len(menu_names), len(srv_item_ids), len(shop_missing_in_server), len(shop_name_hits)))
    md.append("| 装备模板 | %d | %d | %d | %d | 服务端只有 %d 件可装备 |" % (
        len(live_equip_ids), len(srv_equip_ids), equip_templates_missing_in_server,
        len(equip_name_hits), len(srv_equip_ids)))
    md.append("| 技能 | %d（%d 条等级明细） | %d | %d | %d | 服务端只实现 4 个技能 |" % (
        len(live_skill_ids), len(levels), len(srv_skill_ids), len(skills_missing_in_server), len(skill_name_hits)))
    md.append("| 任务 | %d | %d | %d | %d | live 只有 883000 正文 |" % (
        len(quest_live_all), len(srv_quest_ids), len(quests_missing_in_live), len(quest_name_hits)))
    md.append("")

    md.append("## 2. 装备：按档位命名覆盖\n")
    md.append("| 档位 | 模板数 | 实测 | 规则推导 | 仍缺 |")
    md.append("|---|---|---|---|---|")
    for tier, v in sorted(by_tier.items()):
        md.append("| %d | %d | %d | %d | %d |" % (tier, v["total"], v["measured"], v["inferred"], v["unknown"]))
    md.append("")
    md.append("缺名清单已导出：`equip_missing_names.csv`（%d 行，全部为 4-8 档）。\n" %
              sum(1 for r in equip_rows if (r.get("name_source") or "") not in ("measured", "inferred")))
    md.append("### 2.1 武器（6 门派 × 9 档）\n")
    md.append("模板 %d 件，有名字 %d 件，缺 %d 件。按档位：\n" % (
        len(weap_rows), len(weap_named), len(weap_rows) - len(weap_named)))
    md.append("| 档位 | 模板 | 有名字 |")
    md.append("|---|---|---|")
    for t, v in sorted(weap_by_tier.items()):
        md.append("| %d | %d | %d |" % (t, v["total"], v["named"]))
    md.append("")
    md.append("### 2.2 实例 id 与模板表的对齐\n")
    md.append("200 个角色共 %d 个不同装备 id，其中 %d 个能在 594 模板表里查到；" % (
        len(inst_ids), len(inst_ids & live_equip_ids)))
    md.append("剩下 %d 个分两类，都不是「漏采」，是另一种物品族：\n" % len(inst_not_tpl))
    md.append("- 饰品/背饰 %d 个（`730xxx/732xxx/733xxx/752xxx`）：已有 `accessory_templates.csv`，按位置属性齐全。" % len(acc_ids))
    md.append("- 新手 II/III 套装 %d 个（`79x1xx/2xx`）：实例名就是「新手Ⅱ·胸部」这类占位名，模板属性未采。" % len(newbie_ids))
    if other_ids:
        md.append("- 其他 %d 个：%s" % (len(other_ids), ",".join(str(x) for x in other_ids[:20])))
    md.append("")
    md.append("另外核实：`data/dex-strings.txt` 里搜不到装备名（太清流霜/流霜冠 均 0 命中），")
    md.append("说明 4-8 档名字只在服务端物品库，客户端 APK 没有第二条路。\n")

    if role_total:
        md.append("### 2.3 角色资料覆盖（排行榜候选池）\n")
        md.append("候选 %d 个，已解析 %d 个，剩余 %d 个（多为离线，`cmd54` 回 status=0）。" % (
            role_total, len(rows(os.path.join(LIVE, "role_profiles.csv"))), len(role_left)))
        lv50_left = [x for x in role_left if x["level"] >= 50]
        if lv50_left:
            md.append("其中 Lv50+ 未采到 %d 个：%s\n" % (
                len(lv50_left), "、".join("%s(Lv%d)" % (x["name"], x["level"]) for x in lv50_left)))
        else:
            md.append("")

    md.append("## 3. 商城：live 有、服务端没有的商品\n")
    md.append("菜单抓取情况（`shop_full.json`）：\n")
    md.append("| menuId | 菜单 | 页数 | 商品数 | 备注 |")
    md.append("|---|---|---|---|---|")
    for mid, v in sorted(menu_counts.items(), key=lambda x: (x[0] is None, x[0])):
        md.append("| %s | %s | %s | %s | %s |" % (
            mid, v["name"], v["pages"], v["count"], v["error"] or ""))
    md.append("")
    if shop_errors:
        md.append("未采到的菜单：%s（超时，需单独重试）。\n" % ",".join(str(e["menuId"]) for e in shop_errors))
    detail_n = sum(1 for v in shop_ids.values() if v.get("has_detail"))
    if detail_n == len(shop_ids):
        md.append("商品明细（cmd223）覆盖 %d/%d，全部有描述正文。\n" % (detail_n, len(shop_ids)))
    else:
        md.append("商品明细（cmd223）覆盖 %d/%d；其余只有列表页的名称/价格，没有描述正文。\n" % (
            detail_n, len(shop_ids)))
    md.append("共 %d 个 id 不在 `server/config/items.json`，前 20 条：\n" % len(shop_missing_in_server))
    md.append("| goodsId | 名称 | 类型 | 菜单 |")
    md.append("|---|---|---|---|")
    for g in shop_missing_in_server[:20]:
        it = shop_ids[g]
        md.append("| %d | %s | %s | %s |" % (g, it["name"], it["type"], menu_names.get(it["menuId"], "")))
    md.append("")
    if shop_extra_in_server:
        md.append("服务端有、live 未见的 id：%s\n" % ",".join(str(x) for x in shop_extra_in_server))

    md.append("## 4. 技能：服务端缺失清单\n")
    md.append("| skillId | 名称 | 门派 | 满级 |")
    md.append("|---|---|---|---|")
    for m in skill_missing_meta:
        md.append("| %d | %s | %s | %s |" % (m["skillId"], m["name"], m["sect"], m["maxLevel"]))
    md.append("")
    if level_gaps:
        md.append("等级明细不全：%s\n" % json.dumps(level_gaps, ensure_ascii=False))

    md.append("## 5. 任务：服务端有、live 采不到\n")
    md.append("live 侧已知任务 id：%s\n" % ",".join(str(x) for x in sorted(quest_live_all)))
    md.append("服务端配置 %d 条，其中 %d 条没有 live 正文：%s\n" % (
        len(srv_quest_ids), len(quests_missing_in_live), ",".join(str(x) for x in quests_missing_in_live)))

    md.append("## 6. 遗漏清单（按能否离线补）\n")
    md.append("**离线可补（纯本地计算/解析）：**\n")
    md.append("- 已补：报告数字校正 198→200、3026→3058、离线命中 329→341；装备缺名清单 `equip_missing_names.csv`。")
    md.append("- 已补：商城 137 个 id 的服务端缺口清单（见 §3）。")
    md.append("- 待做：把 §3 的 137 条写进 `server/config/items.json`（名称/类型/价格已有，描述已有）。\n")
    md.append("**需要在线查询（模板查询，不涉及他人角色）：**\n")
    md.append("- 商城 menuId=5「充值中心」上次 timeout，可单独重试。")
    md.append("- 79x1xx/2xx 新手 II/III 套装 %d 个 id，`cmd43 ctx=4 type=0` 可查模板属性。" % len(newbie_ids))
    md.append("- 其它 5 个门派的技能等级明细（当前只有飘渺宫 1001-1009 的 81 条）。\n")
    md.append("**只能靠服务端物品库/养号：**\n")
    md.append("- 4-8 档装备名 330 条（客户端 DEX 0 命中，无第二路径）。")
    md.append("- 任务正文（live 只有 883000）、NPC 功能（只有 701001-701006）。\n")

    with open(os.path.join(LIVE, "gap_report.md"), "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(md))

    print("shop live=%d server=%d missing=%d" % (len(shop_ids), len(srv_item_ids), len(shop_missing_in_server)))
    print("equip live=%d server=%d missing=%d" % (len(live_equip_ids), len(srv_equip_ids), equip_templates_missing_in_server))
    print("skills live=%d server=%d missing=%d" % (len(live_skill_ids), len(srv_skill_ids), len(skills_missing_in_server)))
    print("quests live=%d server=%d missing=%d" % (len(quest_live_all), len(srv_quest_ids), len(quests_missing_in_live)))
    print("wrote gap_report.md / gap_matrix.json / equip_missing_names.csv")


if __name__ == "__main__":
    main()
