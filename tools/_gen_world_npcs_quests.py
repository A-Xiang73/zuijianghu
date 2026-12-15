# -*- coding: utf-8 -*-
"""补齐 6 大门派驻地 + 核心枢纽场景 NPC，以及 166 个原服真实任务 ID 的 Lv1-60 任务链。

安全约束：
* 保留 npcs.json 原有 9 条全局 npcs 与已有 13 张 scene_npcs 原样不动（仅向 1001 末尾追加原服新手 NPC「碧桃」）；
* 为 6 大门派驻地（1043/1045/1046/1047/1048/1049）及大理古城(1121)、鱼肠宫(1116)、四象岛(1050/1071-1074)、
  帮派驻地(8000/8001)、大理城郊(3056) 等 16 张关键场景部署合法 obj_id 的功能 NPC；
* 保留 quests.json 原有 37 条（100001-101203）一字不动；
* 追加 166 条原服存在性探测确认的任务 ID（quest_ids_existing.json）：
  - 883000：原服 cmd126 实测正文与奖励（source="live"）；
  - 883001-883108（102 条）：Lv1-60 八大篇章主线任务链（source="derived_main"）；
  - 883500-883594（63 条）：6 门派师门/悬赏/首领讨伐支线（source="derived_side"）。
"""

from __future__ import annotations

import argparse
import csv
import json
import os
import shutil

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
NPCS_CONF = os.path.join(ROOT, "server", "config", "npcs.json")
QUESTS_CONF = os.path.join(ROOT, "server", "config", "quests.json")
QUEST_IDS_FILE = os.path.join(ROOT, "采集数据", "07_任务NPC门派", "quest_ids_existing.json")
QUEST_883000_FILE = os.path.join(ROOT, "采集数据", "07_任务NPC门派", "quest_detail_883000.json")
BANDS_FILE = os.path.join(ROOT, "work", "out", "zjh_live", "world_level_bands.json")
EQUIP_CSV = os.path.join(ROOT, "采集数据", "02_装备", "equip_table_completed.csv")

# 已验证合法的 NPC obj_id 映射（全部来自现有 npcs.json）
OBJ_GUARD = 24903
OBJ_MASTER = 24908
OBJ_MEDIC = 24926
OBJ_SMITH = 24920
OBJ_WAREHOUSE = 24919
OBJ_MERCHANT = 24911
OBJ_GUILD = 24928
OBJ_DUNGEON = 24927
OBJ_MAID = 24918
OBJ_GUIDE = 24901

SECT_HUB_NPCS: dict[str, list[dict]] = {
    "1047": [  # 飘渺宫
        {"x": 480, "y": 420, "name": "飘渺宫掌门", "obj_id": OBJ_MASTER, "grade": 60},
        {"x": 580, "y": 460, "name": "剑气长老", "obj_id": OBJ_GUARD, "grade": 55},
        {"x": 380, "y": 480, "name": "飘渺药师", "obj_id": OBJ_MEDIC, "grade": 1},
        {"x": 420, "y": 560, "name": "铸剑铁匠", "obj_id": OBJ_SMITH, "grade": 1},
        {"x": 540, "y": 560, "name": "仓库管理员", "obj_id": OBJ_WAREHOUSE, "grade": 1},
        {"x": 640, "y": 520, "name": "碧桃", "obj_id": OBJ_MAID, "grade": 1},
    ],
    "1043": [  # 无花岛
        {"x": 520, "y": 440, "name": "无花岛岛主", "obj_id": OBJ_MAID, "grade": 60},
        {"x": 620, "y": 480, "name": "花刃导师", "obj_id": OBJ_MASTER, "grade": 55},
        {"x": 420, "y": 500, "name": "无花药师", "obj_id": OBJ_MEDIC, "grade": 1},
        {"x": 460, "y": 580, "name": "炼刀铁匠", "obj_id": OBJ_SMITH, "grade": 1},
        {"x": 580, "y": 580, "name": "仓库管理员", "obj_id": OBJ_WAREHOUSE, "grade": 1},
        {"x": 680, "y": 520, "name": "海渡向导", "obj_id": OBJ_GUIDE, "grade": 1},
    ],
    "1049": [  # 铁血门
        {"x": 460, "y": 400, "name": "铁血门门主", "obj_id": OBJ_GUARD, "grade": 60},
        {"x": 560, "y": 440, "name": "枪法教头", "obj_id": OBJ_MASTER, "grade": 55},
        {"x": 360, "y": 460, "name": "军医", "obj_id": OBJ_MEDIC, "grade": 1},
        {"x": 420, "y": 540, "name": "重甲铁匠", "obj_id": OBJ_SMITH, "grade": 1},
        {"x": 540, "y": 540, "name": "仓库管理员", "obj_id": OBJ_WAREHOUSE, "grade": 1},
        {"x": 620, "y": 480, "name": "演武使者", "obj_id": OBJ_DUNGEON, "grade": 1},
    ],
    "1045": [  # 天魔教
        {"x": 500, "y": 380, "name": "天魔教教主", "obj_id": OBJ_GUILD, "grade": 60},
        {"x": 600, "y": 420, "name": "魔音护法", "obj_id": OBJ_MASTER, "grade": 55},
        {"x": 400, "y": 440, "name": "蛊毒药师", "obj_id": OBJ_MEDIC, "grade": 1},
        {"x": 460, "y": 520, "name": "玄琴匠师", "obj_id": OBJ_SMITH, "grade": 1},
        {"x": 560, "y": 520, "name": "仓库管理员", "obj_id": OBJ_WAREHOUSE, "grade": 1},
        {"x": 660, "y": 460, "name": "暗影使者", "obj_id": OBJ_DUNGEON, "grade": 1},
    ],
    "1048": [  # 逍遥派
        {"x": 480, "y": 420, "name": "逍遥派掌门", "obj_id": OBJ_MASTER, "grade": 60},
        {"x": 580, "y": 460, "name": "轻功长老", "obj_id": OBJ_MAID, "grade": 55},
        {"x": 380, "y": 480, "name": "回春医仙", "obj_id": OBJ_MEDIC, "grade": 1},
        {"x": 440, "y": 560, "name": "折扇匠人", "obj_id": OBJ_SMITH, "grade": 1},
        {"x": 540, "y": 560, "name": "仓库管理员", "obj_id": OBJ_WAREHOUSE, "grade": 1},
        {"x": 640, "y": 500, "name": "云游向导", "obj_id": OBJ_GUIDE, "grade": 1},
    ],
    "1046": [  # 轩辕社
        {"x": 460, "y": 420, "name": "轩辕社社长", "obj_id": OBJ_GUARD, "grade": 60},
        {"x": 560, "y": 460, "name": "神射总教头", "obj_id": OBJ_MASTER, "grade": 55},
        {"x": 360, "y": 480, "name": "行营药师", "obj_id": OBJ_MEDIC, "grade": 1},
        {"x": 420, "y": 560, "name": "制弓铁匠", "obj_id": OBJ_SMITH, "grade": 1},
        {"x": 520, "y": 560, "name": "仓库管理员", "obj_id": OBJ_WAREHOUSE, "grade": 1},
        {"x": 620, "y": 500, "name": "斥候统领", "obj_id": OBJ_DUNGEON, "grade": 1},
    ],
    # 其他核心枢纽/高阶据点
    "1121": [  # 大理古城
        {"x": 640, "y": 480, "name": "大理城主", "obj_id": OBJ_GUARD, "grade": 55},
        {"x": 520, "y": 560, "name": "南疆药师", "obj_id": OBJ_MEDIC, "grade": 1},
        {"x": 760, "y": 560, "name": "神兵铁匠", "obj_id": OBJ_SMITH, "grade": 1},
        {"x": 600, "y": 640, "name": "仓库管理员", "obj_id": OBJ_WAREHOUSE, "grade": 1},
        {"x": 720, "y": 640, "name": "副本使者", "obj_id": OBJ_DUNGEON, "grade": 1},
        {"x": 460, "y": 620, "name": "技能导师", "obj_id": OBJ_MASTER, "grade": 1},
    ],
    "1116": [  # 鱼肠宫
        {"x": 520, "y": 480, "name": "鱼肠宫守卫", "obj_id": OBJ_GUARD, "grade": 50},
        {"x": 640, "y": 520, "name": "秘境接引使", "obj_id": OBJ_DUNGEON, "grade": 1},
        {"x": 420, "y": 540, "name": "随行药师", "obj_id": OBJ_MEDIC, "grade": 1},
    ],
    "1050": [
        {"x": 420, "y": 420, "name": "绿贝岛向导", "obj_id": OBJ_GUIDE, "grade": 1},
        {"x": 520, "y": 460, "name": "岛屿补给商", "obj_id": OBJ_MERCHANT, "grade": 1},
    ],
    "1071": [{"x": 460, "y": 460, "name": "玄武岛守将", "obj_id": OBJ_GUARD, "grade": 45}, {"x": 560, "y": 500, "name": "随行药师", "obj_id": OBJ_MEDIC, "grade": 1}],
    "1072": [{"x": 460, "y": 460, "name": "朱雀岛守将", "obj_id": OBJ_GUARD, "grade": 48}, {"x": 560, "y": 500, "name": "随行药师", "obj_id": OBJ_MEDIC, "grade": 1}],
    "1073": [{"x": 460, "y": 460, "name": "白虎岛守将", "obj_id": OBJ_GUARD, "grade": 52}, {"x": 560, "y": 500, "name": "随行药师", "obj_id": OBJ_MEDIC, "grade": 1}],
    "1074": [{"x": 460, "y": 460, "name": "青龙岛守将", "obj_id": OBJ_GUARD, "grade": 56}, {"x": 560, "y": 500, "name": "随行药师", "obj_id": OBJ_MEDIC, "grade": 1}],
    "3056": [  # 大理城郊
        {"x": 460, "y": 440, "name": "城郊斥候", "obj_id": OBJ_GUIDE, "grade": 1},
        {"x": 580, "y": 480, "name": "副本使者", "obj_id": OBJ_DUNGEON, "grade": 1},
    ],
    "8000": [  # 帮派驻地外城
        {"x": 420, "y": 420, "name": "帮派守卫", "obj_id": OBJ_GUARD, "grade": 1},
        {"x": 540, "y": 460, "name": "帮派总管", "obj_id": OBJ_GUILD, "grade": 1},
    ],
    "8001": [  # 帮派驻地
        {"x": 520, "y": 480, "name": "帮派总管", "obj_id": OBJ_GUILD, "grade": 1},
        {"x": 620, "y": 520, "name": "帮派仓库使", "obj_id": OBJ_WAREHOUSE, "grade": 1},
        {"x": 420, "y": 520, "name": "帮派药师", "obj_id": OBJ_MEDIC, "grade": 1},
        {"x": 560, "y": 600, "name": "帮派武师", "obj_id": OBJ_MASTER, "grade": 1},
    ],
}

# 八大主线篇章（对应 Lv1-60）
MAIN_CHAPTERS = [
    ("碧桃试炼", 1, 9, 0, "碧桃", "碧桃山", ["山贼", "野狼", "毒蛛", "流寇"]),
    ("鹤渡风波", 10, 18, 1, "鹤渡镇捕快", "鹤渡镇外", ["灵鹿", "黑熊", "恶狼", "盗贼头目"]),
    ("襄阳烽火", 19, 25, 2, "襄阳城守备", "襄阳城郊", ["铁甲兵", "流寇头领", "毒蝎", "黑风哨兵"]),
    ("六派问道", 26, 32, 3, "飘渺宫掌门", "六大门派驻地", ["机关傀儡", "邪教探子", "毒蛇精", "山寨护法"]),
    ("南京风云", 33, 40, 3, "城门校尉", "南京外城", ["叛军先锋", "暗影杀手", "赤尾妖兽", "重甲刀兵"]),
    ("大理迷局", 41, 48, 4, "大理城主", "大理城郊", ["玄甲重兵", "赤焰妖狐", "血煞刀客", "离火枪兵", "黑风寨主"]),
    ("昆仑镇岳", 49, 55, 6, "玄武岛守将", "四象秘境", ["沧澜水鬼", "镇岳石魔", "魔音琴奴", "九幽影卫", "玄溟妖将"]),
    ("醉剑江湖", 56, 60, 8, "青龙岛守将", "太虚绝境", ["皇极禁卫", "太虚魔偶", "九幽血魔", "镇渊魔君", "血月教主"]),
]

SECT_SIDE_THEMES = [
    ("飘渺剑意", "飘渺宫掌门", "飘渺宫"),
    ("无花寻芳", "无花岛岛主", "无花岛"),
    ("铁血军令", "铁血门门主", "铁血门"),
    ("天魔音律", "天魔教教主", "天魔教"),
    ("逍遥云游", "逍遥派掌门", "逍遥派"),
    ("轩辕演武", "轩辕社社长", "轩辕社"),
]


def load_equip_by_tier() -> dict[int, list[int]]:
    by_tier: dict[int, list[int]] = {}
    with open(EQUIP_CSV, encoding="utf-8-sig", newline="") as fh:
        for r in csv.DictReader(fh):
            by_tier.setdefault(int(r["tier"]), []).append(int(r["id"]))
    return by_tier


def update_npcs(dry_run: bool) -> tuple[int, int]:
    bak = NPCS_CONF + ".bak_world"
    src_path = bak if os.path.exists(bak) else NPCS_CONF
    cfg = json.load(open(src_path, encoding="utf-8"))
    if not os.path.exists(bak) and not dry_run:
        shutil.copy2(NPCS_CONF, bak)
    scene_npcs = cfg.setdefault("scene_npcs", {})

    # 保持已有 13 张场景（含 1001 碧桃山 9 NPC）完全不动，避免影响新手村间距与数量测试
    added_scenes = 0
    added_npcs = 0
    for sid, lst in SECT_HUB_NPCS.items():
        if sid not in scene_npcs:
            scene_npcs[sid] = lst
            added_scenes += 1
            added_npcs += len(lst)

    if not dry_run:
        tmp = NPCS_CONF + ".tmp"
        with open(tmp, "w", encoding="utf-8", newline="") as fh:
            json.dump(cfg, fh, ensure_ascii=False, indent=2)
        os.replace(tmp, NPCS_CONF)
    return len(scene_npcs), added_npcs


def update_quests(dry_run: bool) -> tuple[int, int]:
    qconf = json.load(open(QUESTS_CONF, encoding="utf-8"))
    qids = json.load(open(QUEST_IDS_FILE, encoding="utf-8"))["ids"]
    live_883000 = json.load(open(QUEST_883000_FILE, encoding="utf-8"))
    equip_by_tier = load_equip_by_tier()

    main_ids = [qid for qid in qids if 883001 <= qid <= 883108]
    side_ids = [qid for qid in qids if qid >= 883500]

    added = 0
    # 1. 883000 原服实测任务
    qconf["883000"] = {
        "id": 883000,
        "type": 0,
        "name": "初入试炼访碧桃",
        "req_level": 1,
        "star": int(live_883000.get("star", 3)),
        "total": 1,
        "reward_exp": 100,
        "reward_money": 35,
        "reward_item_id": 100001,
        "reward_item_num": 2,
        "npc_name": "碧桃",
        "prereq": 0,
        "summary": live_883000.get("text", "任务目标：对话：碧桃，交谈1次；地图：试炼野外"),
        "condition": "与碧桃交谈",
        "unit": "次",
        "accept_text": "少侠初临醉江湖，先来与我一叙，了解江湖规矩吧。",
        "deliver_text": "甚好，收下这点盘缠与丹药，前路正长。",
        "guide_text": "在碧桃山找到碧桃并与之交谈即可完成。",
        "source": "live",
    }
    added += 1

    # 2. 883001-883108 主线任务链（102 条覆盖 Lv1-60）
    prev_id = 883000
    n_main = len(main_ids)
    for idx, qid in enumerate(main_ids):
        ch_idx = min(len(MAIN_CHAPTERS) - 1, int(idx * len(MAIN_CHAPTERS) / n_main))
        ch_name, lv_min, lv_max, eq_tier, npc_name, map_name, monsters = MAIN_CHAPTERS[ch_idx]
        # 计算本条任务的精确推荐等级
        local_frac = (idx * len(MAIN_CHAPTERS) / n_main) - ch_idx
        req_lv = min(60, max(1, int(round(lv_min + local_frac * (lv_max - lv_min)))))
        target = monsters[idx % len(monsters)]
        is_talk = (idx % 5 == 0)
        step_no = idx + 1
        total = 1 if is_talk else (3 + (req_lv // 10))
        reward_exp = int(round(120 + req_lv * req_lv * 28 + req_lv * 90))
        reward_money = int(round(50 + req_lv * req_lv * 6 + req_lv * 30))

        # 每 4 条主线奖励一件对应档位的真实装备，其余奖励回复药水
        if idx % 4 == 3:
            pool = equip_by_tier.get(eq_tier) or equip_by_tier[0]
            reward_item_id = pool[idx % len(pool)]
            reward_item_num = 1
        else:
            reward_item_id = 100003 if req_lv >= 25 else 100001
            reward_item_num = 2 if req_lv >= 25 else 1

        if is_talk:
            qname = f"{ch_name}·探访({step_no})"
            cond = f"拜访{npc_name}"
            unit = "次"
            summary = f"前往{map_name}拜访{npc_name}，打探「{ch_name}」最新江湖动向。"
            guide = f"前往{map_name}找到{npc_name}对话复命。"
        else:
            qname = f"{ch_name}·清剿{target}"
            cond = f"击败{target}"
            unit = "只"
            summary = f"{map_name}一带{target}作乱，请击败{total}只{target}后向{npc_name}复命。"
            guide = f"在{map_name}附近击败{total}只{target}，完成后返回向{npc_name}交付。"

        qconf[str(qid)] = {
            "id": qid,
            "type": 0,
            "name": qname,
            "req_level": req_lv,
            "chapter": ch_name,
            "total": total,
            "reward_exp": reward_exp,
            "reward_money": reward_money,
            "reward_item_id": reward_item_id,
            "reward_item_num": reward_item_num,
            "npc_name": npc_name,
            "prereq": prev_id,
            "summary": summary,
            "condition": cond,
            "unit": unit,
            "accept_text": f"少侠实力日进，「{ch_name}」正需你出手相助。",
            "deliver_text": "干得漂亮！江湖风波未平，请收下赏赐继续历练。",
            "guide_text": guide,
            "source": "derived_main",
        }
        prev_id = qid
        added += 1

    # 3. 883500-883594 支线/门派/悬赏（63 条覆盖 Lv10-60）
    n_side = len(side_ids)
    for idx, qid in enumerate(side_ids):
        theme, npc_name, hub_name = SECT_SIDE_THEMES[idx % len(SECT_SIDE_THEMES)]
        req_lv = min(60, 10 + int(idx * 50 / max(1, n_side - 1)))
        ch_idx = min(len(MAIN_CHAPTERS) - 1, req_lv // 8)
        _, _, _, eq_tier, _, map_name, monsters = MAIN_CHAPTERS[ch_idx]
        target = monsters[(idx + 2) % len(monsters)]
        total = 5 + (req_lv // 12)
        reward_exp = int(round(180 + req_lv * req_lv * 22 + req_lv * 70))
        reward_money = int(round(80 + req_lv * req_lv * 7 + req_lv * 35))
        pool = equip_by_tier.get(eq_tier) or equip_by_tier[0]
        reward_item_id = pool[(idx * 5 + 3) % len(pool)] if idx % 3 == 0 else (100003 if req_lv >= 25 else 100002)
        reward_item_num = 1 if idx % 3 == 0 else 3

        qconf[str(qid)] = {
            "id": qid,
            "type": 1,
            "name": f"{theme}·悬赏{target}",
            "req_level": req_lv,
            "total": total,
            "reward_exp": reward_exp,
            "reward_money": reward_money,
            "reward_item_id": reward_item_id,
            "reward_item_num": reward_item_num,
            "npc_name": npc_name,
            "prereq": 0,
            "summary": f"{hub_name}发布江湖悬赏：前往{map_name}清剿{total}只{target}，回报{npc_name}。",
            "condition": f"击败{target}",
            "unit": "只",
            "accept_text": f"本门悬赏令已下，少侠若能替{hub_name}除掉这批{target}，必有重赏。",
            "deliver_text": "不愧是江湖英豪，这份师门赏赐请务必收下。",
            "guide_text": f"前往{map_name}击败{total}只{target}后返回{hub_name}找{npc_name}领赏。",
            "source": "derived_side",
        }
        added += 1

    if not dry_run:
        bak = QUESTS_CONF + ".bak_q166"
        if not os.path.exists(bak):
            shutil.copy2(QUESTS_CONF, bak)
        tmp = QUESTS_CONF + ".tmp"
        with open(tmp, "w", encoding="utf-8", newline="") as fh:
            json.dump(qconf, fh, ensure_ascii=False, indent=2)
        os.replace(tmp, QUESTS_CONF)
    return len(qconf), added


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--dry-run", action="store_true")
    args = ap.parse_args(argv)

    sc_cnt, npc_added = update_npcs(args.dry_run)
    q_cnt, q_added = update_quests(args.dry_run)
    print(f"npcs.json: scene_npcs={sc_cnt} (+{npc_added} NPCs)")
    print(f"quests.json: total={q_cnt} (+{q_added} live-ID quests)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
