# -*- coding: utf-8 -*-
"""514 宠物全量解析结果 -> pet_details.csv / pet_outfits.csv。"""
from __future__ import annotations

import csv
import json
import os

BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "work", "out", "zjh_live")


def main() -> int:
    pets = json.load(open(os.path.join(BASE, "pet_details.json"), encoding="utf-8"))
    attr_names = list(pets[0]["attrs"].keys()) if pets else []
    with open(os.path.join(BASE, "pet_details.csv"), "w", newline="",
              encoding="utf-8-sig") as f:
        w = csv.writer(f)
        w.writerow(["roleId", "宠物名", "原型", "性别", "等级", "品类值", "潜质",
                    "成长率", "领悟力", "快乐度", "经验", "经验上限", "气血", "气血上限",
                    "objectId", "petId"] + attr_names)
        for p in pets:
            w.writerow([p["roleId"], p["nick"], p["proto"], p["sex"], p["level"],
                        p["kindRaw"], p["quality"], "%.2f" % (p["growthRaw"] / 100.0),
                        p["understanding"], p["happiness"], p["exp"], p["expMax"],
                        p["hp"], p["hpMax"], p["objectId"], p["detailPetId"]]
                       + [p["attrs"][k]["value"] for k in attr_names])

    with open(os.path.join(BASE, "pet_outfits.csv"), "w", newline="",
              encoding="utf-8-sig") as f:
        w = csv.writer(f)
        w.writerow(["roleId", "宠物名", "宠物等级", "槽位", "装备id", "装备名",
                    "iconId", "使用等级", "颜色", "最大孔数", "已开孔", "强化等级",
                    "星级数", "装备评分", "耐久损耗", "imageId"])
        n = 0
        for p in pets:
            for o in p.get("outfits", []):
                w.writerow([p["roleId"], p["nick"], p["level"], o["slot"], o["id"],
                            o["name"], o["iconId"], o["limitUseLevel"], o["color"],
                            o["maxHoleNum"], o["holeNum"], o["upGrade"],
                            len(o.get("starType", [])), o["gearScore"], o["breakage"],
                            o["imageId"]])
                n += 1
    print("pet_details.csv", len(pets), "rows; pet_outfits.csv", n, "rows")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
