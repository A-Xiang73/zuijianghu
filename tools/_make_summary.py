# -*- coding: utf-8 -*-
"""由采集 JSON 生成 summary.md。"""
import io
import json
import os

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(BASE, "work", "out", "zjh_live")


def L(name):
    return json.load(io.open(os.path.join(OUT, name), encoding="utf-8"))


def main():
    sd = L("skill_details.json")
    qd = L("quest_detail_883000.json")
    lines = [
        "# 醉江湖原服采集结果 · tongtong",
        "",
        "目标 `pay.zjh.open91.cc.cd:29001`，账号 tongtong / guo200173，roleId 1131608296。",
        "",
        "## 连通性",
        "",
        "- TCP 29001 通；认证登录 flag=1；服务器列表 id=1 江山如画。",
        "- 游戏服同端口：cmd277 登录 → cmd20 角色列表 → cmd6 进服 → cmd10 场景就绪，全部回包正常。",
        "- 会话锁约 75 秒，采集全程无掉线。",
        "",
        "## 数量总览",
        "",
        "| 项 | 数量 |",
        "|---|---|",
        "| 商城菜单 | 12 个（11 个有商品，充值中心下发服务列表） |",
        "| 商品详情 | 379 条 / 137 个唯一 goodsId |",
        "| 装备（武器类） | 2 件唯一：剑归 732681、普通玄霜葫芦 733067 |",
        "| 技能库 | 54 条（6 门派 × 9 招） |",
        "| 技能详情 | 9 条有正文（1001-1009），45 条未学返回空 |",
        "| 可接任务 | 1 条（883000 初入试炼访碧桃） |",
        "| 已接任务 | 0 条（新号） |",
        "| NPC | 5 个功能位，701001 碧桃有任务分组 |",
        "",
        "## 技能（有详情的 9 条）",
        "",
        "| id | 名称 | 冷却 | 射程 | 效果摘要 |",
        "|---|---|---|---|---|",
    ]
    for x in sd:
        if x.get("hasDetail"):
            eff = (x.get("effects") or [""])[0].replace("\n", " ")[:46]
            lines.append("| %d | %s | %.1fs | %d尺 | %s |" % (
                x["skillId"], x["name"], x["cooldownTenths"] / 10.0,
                x["rangeFeet"], eff))
    lines += [
        "",
        "## 任务",
        "",
        "- 可接：883000「初入试炼访碧桃」，主线，发布 NPC 碧桃，星级 3。",
        "- 正文：%s" % qd["text"].replace("\n", " / "),
        "- 奖励：经验 100、银两 35（接取查询后已放弃，任务列表回滚为 0）。",
        "",
        "## 菜单明细",
        "",
        "| menuId | 名称 | 商品数 |",
        "|---|---|---|",
        "| 1 | 道具装备 | 87（子项 3 装备 2 / 7 打造材料 20） |",
        "| 20 | 强化道具类 | 22 |",
        "| 22 | 打孔符 | 8 |",
        "| 23 | 宝石 | 25 |",
        "| 24 | 坐骑时装 | 21 |",
        "| 25 | 其他道具 | 24 |",
        "| 2 | 礼金商店 | 38 |",
        "| 26 | 积分商店 | 12 |",
        "| 50 | 绑定元宝商店 | 120 |",
        "| 5 | 充值中心 | 0（cmd176 服务列表） |",
        "",
        "## 文件",
        "",
        "全部在 `work/out/zjh_live/`：`shop_menu.json`、`shop_goods_detail.json`、`weapons.json`、",
        "`skills.json`、`skill_details.json`、`quests.json`、`quest_offers.json`、",
        "`quest_detail_883000.json`、`npc_quests.json`、`session_frames.json`、",
        "`protocol.md`（第 8-9 节为本次补充）。",
    ]
    io.open(os.path.join(OUT, "summary.md"), "w", encoding="utf-8").write("\n".join(lines))
    print("ok")


if __name__ == "__main__":
    main()
