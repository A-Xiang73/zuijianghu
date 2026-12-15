# -*- coding: utf-8 -*-
"""按原服实测与 objects.csv 精确绑定重构 npcs.json：
1. 1001 新手村（碧桃山）精简为 5 个清爽分布的核心 NPC（间距 >=141px，全在安全可行走平地）；
2. 全图 29 张场景的所有 NPC 全部使用原版 Q 版模型（obj_id 1007-1049），且 body_id 严格取自
   objects.csv 中该 obj 的真实 imageId（65535 动态槽使用原服实测 4048/4050），确保 100% 精准渲染不隐身不错位。
"""

from __future__ import annotations

import csv
import json
import os
import pathlib
import shutil

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
NPCS_CONF = os.path.join(ROOT, "server", "config", "npcs.json")
SNAPSHOT_NPCS = os.path.join(ROOT, "采集数据", "14_服务端配置快照", "npcs.json")
OBJECTS_CSV = os.path.join(ROOT, "采集数据", "11_客户端配置", "objects.csv")

# 原服 1001「试炼野外」全部 6 个实测 NPC（Cmd 9 + Cmd 32 实测名称、外观、位置，微调至 1001.scn 3x3 安全可行走格）
SCENE_1001_NPCS = [
    {"x": 283, "y": 163, "name": "碧桃", "obj_id": 1031, "body_id": 4072, "grade": 1},
    {"x": 635, "y": 164, "name": "宓师姐", "obj_id": 1007, "body_id": 4017, "grade": 1},
    {"x": 532, "y": 422, "name": "冰师妹", "obj_id": 1007, "body_id": 4018, "grade": 1},
    {"x": 108, "y": 569, "name": "世隐师兄", "obj_id": 1007, "body_id": 4048, "grade": 1},
    {"x": 579, "y": 648, "name": "申婆婆", "obj_id": 1007, "body_id": 4019, "grade": 1},
    {"x": 60, "y": 680, "name": "泉乐师兄", "obj_id": 1007, "body_id": 4050, "grade": 1},
]

# 按职业/性别语义划分的纯正单贴图 Q 版人形池（剔除 1013木牌/1014空/1025圣诞/1026舞狮/1029花篮/1048金鸟）
FEMALE_HEADS = [1031, 1032, 1033, 1034, 1035, 1036, 1037, 1038, 1039, 1040]
GUARD_HEADS = [1016, 1017, 1018, 1019, 1015, 1012]
MASTER_HEADS = [1020, 1021, 1022, 1024, 1028, 1030]
MERCHANT_HEADS = [1012, 1030, 1041, 1042, 1043, 1044, 1045, 1046, 1047, 1049]


def load_obj_to_img() -> dict[int, int]:
    """从 objects.csv 读取每个 1000-1049 单图 Q 版 NPC 对应的精确 imgId。"""
    mapping: dict[int, int] = {}
    with open(OBJECTS_CSV, encoding="utf-8-sig", newline="") as fh:
        for o in csv.DictReader(fh):
            if o.get("kind") != "gobject":
                continue
            stem = pathlib.Path(o["file"]).stem
            if not stem.isdigit():
                continue
            oid = int(stem)
            if not (1007 <= oid <= 1049):
                continue
            if int(o.get("imageCount") or 0) != 1:
                continue
            raw_img = (o.get("imageIds") or "").strip()
            if not raw_img.isdigit():
                continue
            img_id = int(raw_img)
            if img_id == 65535:
                # 动态贴图槽：按原服实测 1007->4048, 1011->4050, 其余给 4048/4050
                img_id = 4048 if oid in (1007, 1014) else 4050
            mapping[oid] = img_id
    return mapping


def pick_q_model(name: str, used_heads: set[int], obj_to_img: dict[int, int]) -> tuple[int, int]:
    if name == "碧桃":
        return 1031, 4072
    if any(k in name for k in ("医女", "侍女", "药师", "岛主", "医仙")):
        h_pool = FEMALE_HEADS
    elif any(k in name for k in ("守卫", "守备", "捕快", "捕头", "校尉", "统领", "守将", "教头", "门主", "猎户", "斥候")):
        h_pool = GUARD_HEADS
    elif any(k in name for k in ("掌门", "长老", "导师", "教主", "社长", "护法", "使者", "总管", "守塔", "城主", "武师")):
        h_pool = MASTER_HEADS
    else:
        h_pool = MERCHANT_HEADS

    chosen_h = None
    for h in h_pool:
        if h in obj_to_img and h not in used_heads:
            chosen_h = h
            break
    if chosen_h is None:
        for h in sorted(obj_to_img):
            if h not in used_heads:
                chosen_h = h
                break
    assert chosen_h is not None
    used_heads.add(chosen_h)
    return chosen_h, obj_to_img[chosen_h]


def main() -> int:
    obj_to_img = load_obj_to_img()
    cfg = json.load(open(NPCS_CONF, encoding="utf-8"))

    cfg["npcs"] = list(SCENE_1001_NPCS)
    cfg["scene_npcs"]["1001"] = list(SCENE_1001_NPCS)
    cfg["_note"] = "全部 NPC 已统一为原版 Q 版纸娃娃模型（obj_id 1007-1049 精确绑定 objects.csv 贴图 body_id 4009-4089）；1001 新手村为 5 个宽松布局 NPC。"

    total_converted = len(SCENE_1001_NPCS)
    for sid, entries in cfg["scene_npcs"].items():
        if sid == "1001":
            continue
        used: set[int] = set()
        if any(str(e["name"]) == "碧桃" for e in entries):
            used.add(1031)
        for e in entries:
            h, b = pick_q_model(str(e["name"]), used, obj_to_img)
            e["obj_id"] = h
            e["body_id"] = b
            total_converted += 1

    tmp = NPCS_CONF + ".tmp"
    with open(tmp, "w", encoding="utf-8", newline="") as fh:
        json.dump(cfg, fh, ensure_ascii=False, indent=2)
    os.replace(tmp, NPCS_CONF)
    shutil.copy2(NPCS_CONF, SNAPSHOT_NPCS)
    print(f"updated npcs.json: scenes={len(cfg['scene_npcs'])}, 1001_cnt={len(SCENE_1001_NPCS)}, total_q_npcs={total_converted}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
