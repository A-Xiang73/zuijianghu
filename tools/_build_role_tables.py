# -*- coding: utf-8 -*-
"""把 role_info_probe*.json / role_pets.json / role_subsystems.json 汇总成表。

输出：
  role_profiles.csv    角色档案（等级/门派/称号/家族/帮派/功力/元气/伤害/评分）
  role_equipment.csv   角色 x 槽位 装备实例
  equip_names.json     id -> {name, iconId, sources, seenLevels}
  fate_table.json      命格 id -> 名字/等级范围
  pets.csv             角色出战宠物
"""
from __future__ import annotations

import csv
import glob
import json
import os

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(BASE, "work", "out", "zjh_live")

SLOT_NAMES = ["头部", "胸部", "腿部", "脚部", "武器", "肩部", "腕部", "腰部",
              "戒指1", "戒指2", "饰品1", "饰品2", "背部", "魂1", "魂2", "翅膀"]


def load_roles() -> dict:
    roles = {}
    # role_probe_sweep*.json 是 T6 滚动扫批次的输出，结构同 role_info_probe*
    for path in (glob.glob(os.path.join(OUT, "role_info_probe*.json"))
                 + glob.glob(os.path.join(OUT, "role_probe_sweep*.json"))):
        for it in json.load(open(path, encoding="utf-8")).get("results", []):
            p = it.get("parsed") or {}
            if p.get("status") == 1:
                roles[it["roleId"]] = p
    return roles


def load_names() -> dict:
    """从排行榜数据建立 roleId -> 角色名。"""
    out = {}
    for path in glob.glob(os.path.join(OUT, "ranking*.json")):
        d = json.load(open(path, encoding="utf-8"))
        ranks = d.get("ranks") or {}
        pages = d.get("pages") or {}
        blocks = list(ranks.values()) + list(pages.values())
        for blk in blocks:
            for row in (blk or {}).get("rows", []) or []:
                cells = row.get("cells") or []
                if cells:
                    out.setdefault(row["roleId"], cells[0])
    return out


def main() -> int:
    roles = load_roles()
    name_by_id = load_names()
    names: dict[int, dict] = {}
    with open(os.path.join(OUT, "role_profiles.csv"), "w", newline="",
              encoding="utf-8-sig") as f:
        w = csv.writer(f)
        w.writerow(["roleId", "角色名", "等级", "门派", "性别", "称号", "家族",
                    "家族职务", "帮派", "帮派职务", "伴侣", "红名值", "内功伤害",
                    "外功攻强min", "外功攻强max", "功力值", "元气值", "秘笈收集",
                    "装备评分", "装备件数"])
        for rid, p in sorted(roles.items(), key=lambda kv: -kv[1]["grade"]):
            w.writerow([rid, name_by_id.get(rid, ""), p["grade"], p["job"], p["sex"],
                        p["title"], p["family"], p["familyJob"], p["gang"],
                        p["gangJob"], p["spouse"], p["redName"],
                        p["innerDamage"], p["outerAtkMin"], p["outerAtkMax"],
                        p["powerValue"], p["yuanqi"], p["secretBook"],
                        p["gearScoreSum"], len(p["outfits"])])

    with open(os.path.join(OUT, "role_equipment.csv"), "w", newline="",
              encoding="utf-8-sig") as f:
        w = csv.writer(f)
        w.writerow(["roleId", "角色名", "等级", "门派", "槽位", "槽位名",
                    "装备id", "装备名", "使用等级", "iconId", "颜色",
                    "星级", "装备评分", "imageId", "绑定", "限时"])
        for rid, p in sorted(roles.items(), key=lambda kv: -kv[1]["grade"]):
            for g in p["outfits"]:
                names.setdefault(g["id"], {"name": g["name"], "iconId": g["iconId"],
                                           "colors": set(), "levels": set()})
                names[g["id"]]["colors"].add(g["color"])
                names[g["id"]]["levels"].add(p["grade"])
                w.writerow([rid, name_by_id.get(rid, ""), p["grade"], p["job"],
                            g["slot"], SLOT_NAMES[g["slot"]], g["id"], g["name"],
                            g["limitUseLevel"], g["iconId"], g["color"],
                            "|".join(map(str, g.get("starType") or [])),
                            g.get("gearScore", 0), g.get("imageId", 0),
                            int(g["binded"]), int(g["limitTime"])])

    equip_out = {str(k): {"name": v["name"], "iconId": v["iconId"],
                          "colors": sorted(v["colors"]),
                          "seenRoleLevels": sorted(v["levels"])}
                 for k, v in sorted(names.items())}
    json.dump(equip_out, open(os.path.join(OUT, "equip_names.json"), "w",
                              encoding="utf-8"), ensure_ascii=False, indent=1)

    # 命格
    fate: dict[int, dict] = {}
    fate_path = os.path.join(OUT, "role_subsystems.json")
    if os.path.exists(fate_path):
        for it in json.load(open(fate_path, encoding="utf-8"))["results"]:
            if it["cmd"] != 643:
                continue
            for g in (it.get("parsed") or {}).get("slots", []):
                e = fate.setdefault(g["id"], {"name": g["name"], "iconId": g["iconId"],
                                              "limitUseLevel": set(), "levels": set()})
                e["limitUseLevel"].add(g["limitUseLevel"])
    fate_out = {str(k): {"name": v["name"], "iconId": v["iconId"],
                         "limitUseLevel": sorted(v["limitUseLevel"])}
                for k, v in sorted(fate.items())}
    json.dump(fate_out, open(os.path.join(OUT, "fate_table.json"), "w",
                             encoding="utf-8"), ensure_ascii=False, indent=1)

    # 宠物
    pets_path = os.path.join(OUT, "role_pets.json")
    if os.path.exists(pets_path):
        with open(os.path.join(OUT, "pets.csv"), "w", newline="",
                  encoding="utf-8-sig") as f:
            w = csv.writer(f)
            w.writerow(["roleId", "宠物原型", "昵称", "等级", "品质", "成长率",
                        "领悟力", "快乐度", "气血", "气血上限", "经验", "经验上限"])
            for it in json.load(open(pets_path, encoding="utf-8"))["results"]:
                p = it.get("parsed") or {}
                if p.get("ok") != 1:
                    continue
                w.writerow([it["roleId"], p["proto"], p["nick"], p["level"],
                            p["quality"].split("｜")[0], p["growth"],
                            p["understanding"], p["happiness"], p["hp"],
                            p["hpMax"], p["exp"], p["expMax"]])

    print("roles", len(roles), "equip ids", len(names), "fate ids", len(fate))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
