"""功能菜单（Cmd 441 FUNCTION_STATE_MESSAGE）编码。

客户端 ``GameWorld.process_FUNCTION_STATE_MESSAGE``（GameWorld.java:8733）
读一个 byte 作为 FunctionMenuTree 数量，每个树 ``FunctionMenuTree.read``：

    u8  treeId            # 0 功能 / 1 交互 / 2 其他玩家 / 3 聊天物品 / 4 玩家社交
    u8  rootCount
    rootCount × FunctionMenu.read

``FunctionMenu.read``（FunctionMenu.java:105）逐节点：

    u8  present(1)        # 0 表示该槽位不存在，直接跳过
    u8  on                # 是否可用（0 → UI_Menu 置灰）
    u8  standard          # 1 走内置名表 STR_MENU[id]，0 走显式字符串
    [standard=0] u16 id / string name / i16 functionId(-1=非公共菜单)
    [standard=1] u16 id
    u8  hasChildren
    [hasChildren] u8 count / count × FunctionMenu.read

服务端不下发 441 时 menuFunction==null，点「功能」/「交互」会在
``FunctionMenuManager.initTreeMenu``（FunctionMenuManager.java:191）
抛 NPE，客户端直接崩掉主循环。这里负责把菜单树补上。

树表外置在 server/config/menus.json，登录时按 mtime 热重载。
"""

from __future__ import annotations

import json
import logging
import os

from .protocol import Writer

log = logging.getLogger("zjh.menu")

CONFIG_PATH = os.path.join(
    os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "config", "menus.json"
)

# 客户端会按下标取树：0/1 见 GameScreen.java:5559-5561，2 见 :20473，4 见 RoleInfoView.java:398。
# 缺任何一个都会变成 AIOOBE，所以兜底表把 0..4 全给上。
DEFAULT_TREES: list[dict] = [
    {
        "id": 0,
        "name": "功能",
        "items": [
            {
                "id": 201,
                "name": "角色",
                "items": [
                    {"id": 21, "name": "人物属性"},
                    {"id": 32, "name": "武功技能"},
                    {"id": 22, "name": "江湖称号"},
                    {"id": 120, "name": "江湖成就"},
                ],
            },
            {
                "id": 202,
                "name": "包裹",
                "items": [
                    {"id": 26, "name": "装备"},
                    {"id": 27, "name": "药品"},
                    {"id": 28, "name": "材料"},
                    {"id": 25, "name": "宝物"},
                ],
            },
            {
                "id": 203,
                "name": "历练",
                "items": [
                    {"id": 4, "name": "任务明细"},
                    {"id": 5, "name": "当前地图"},
                    {"id": 6, "name": "世界地图"},
                    {"id": 42, "name": "副本进度"},
                ],
            },
            {
                "id": 204,
                "name": "商活",
                "items": [
                    {"id": 60, "name": "江湖商城", "function_id": 1},
                    {"id": 9, "name": "精彩活动"},
                    {"id": 83, "name": "拍卖购买"},
                    {"id": 84, "name": "拍卖寄售"},
                ],
            },
            {
                "id": 205,
                "name": "社交",
                "items": [
                    {"id": 18, "name": "聊天查看"},
                    {"id": 13, "name": "江湖好友"},
                    {"id": 15, "name": "飞鸽传书"},
                    {"id": 11, "name": "队伍成员"},
                    {"id": 10, "name": "附近大侠"},
                    {"id": 17, "name": "江湖排行"},
                    {"id": 51, "name": "黑名单"},
                    {"id": 86, "name": "仇人录"},
                ],
            },
            {
                "id": 206,
                "name": "帮族",
                "items": [
                    {"id": 49, "name": "江湖家族"},
                    {"id": 50, "name": "江湖帮派"},
                    {"id": 48, "name": "师徒关系"},
                    {"id": 68, "name": "结义婚姻"},
                ],
            },
            {
                "id": 207,
                "name": "养成",
                "items": [
                    {"id": 104, "name": "武功秘笈"},
                    {"id": 117, "name": "真气修炼"},
                    {"id": 77, "name": "装备强化"},
                    {"id": 78, "name": "装备精炼"},
                    {"id": 2, "name": "我的灵宠"},
                    {"id": 101, "name": "江湖战骑"},
                    {"id": 67, "name": "生活打造"},
                ],
            },
            {
                "id": 8,
                "name": "设置",
                "items": [
                    {"id": 35, "name": "常规设定"},
                    {"id": 36, "name": "设置按键"},
                    {"id": 40, "name": "重选角色"},
                    {"id": 41, "name": "退出游戏"},
                ],
            },
        ],
    },
    {
        "id": 1,
        "name": "交互",
        "items": [
            {"id": 18, "name": "聊天查看"},
            {"id": 13, "name": "江湖好友"},
            {"id": 15, "name": "飞鸽传书"},
            {"id": 17, "name": "江湖排行"},
            {"id": 11, "name": "队伍成员"},
            {"id": 10, "name": "附近大侠"},
        ],
    },
    {
        "id": 2,
        "name": "其他玩家",
        "items": [
            {"id": 89, "name": "角色信息"},
            {"id": 55, "name": "加为好友"},
            {"id": 57, "name": "切    磋"},
            {"id": 59, "name": "跟    随"},
        ],
    },
    {
        "id": 3,
        "name": "聊天物品",
        "items": [
            {"id": 66, "name": "查看物品"},
            {"id": 65, "name": "屏蔽此频道"},
        ],
    },
    {
        "id": 4,
        "name": "玩家社交",
        "items": [
            {"id": 55, "name": "加为好友"},
            {"id": 64, "name": "加入黑名单"},
            {"id": 52, "name": "传音入密"},
        ],
    },
]


def _write_item(w: Writer, node: dict) -> None:
    """按 FunctionMenu.read 的字段序写一个节点（含递归子菜单）。"""
    children = node.get("items") or []
    w.u8(1)                                    # present
    w.u8(1 if node.get("on", True) else 0)     # on
    w.u8(0)                                    # 0 = 显式名字，不走 STR_MENU
    w.i16(int(node["id"]))
    w.string(str(node.get("name", "")))
    w.i16(int(node.get("function_id", -1)))    # -1 → isCommon()==false，走本地 dialog
    if children:
        w.u8(1)
        w.u8(len(children) & 0xFF)
        for child in children:
            _write_item(w, child)
    else:
        w.u8(0)


def build_payload(trees: list[dict]) -> bytes:
    w = Writer()
    w.u8(len(trees) & 0xFF)
    for tree in trees:
        w.u8(int(tree["id"]) & 0xFF)
        items = tree.get("items") or []
        w.u8(len(items) & 0xFF)
        for item in items:
            _write_item(w, item)
    return w.data()


class MenuConfig:
    """读 server/config/menus.json；写坏 / 缺失时保留上一次可用的表。"""

    def __init__(self, path: str = CONFIG_PATH):
        self.path = path
        self.trees: list[dict] = [dict(t) for t in DEFAULT_TREES]
        self._mtime: float | None = None

    def reload_if_changed(self) -> bool:
        try:
            mtime = os.path.getmtime(self.path)
        except OSError:
            return False
        if mtime == self._mtime:
            return False
        self._mtime = mtime
        try:
            with open(self.path, encoding="utf-8") as fh:
                data = json.load(fh)
            trees = list(data["trees"])
        except (OSError, ValueError, KeyError, TypeError) as exc:
            log.warning("menus.json 解析失败，继续用旧表：%s", exc)
            return False
        ids = {int(t["id"]) for t in trees}
        missing = {0, 1, 2, 3, 4} - ids
        if missing:
            # 客户端按下标直接取 menuTree[0..4]，缺树就是 AIOOBE，宁可整份丢弃。
            log.warning("menus.json 缺少树 %s，继续用旧表", sorted(missing))
            return False
        self.trees = trees
        log.info("menus.json 已重载：%s", [(int(t["id"]), len(t.get("items") or [])) for t in trees])
        return True

    def payload(self) -> bytes:
        return build_payload(self.trees)


CONF = MenuConfig()


def function_state_payload() -> bytes:
    """登录链里下发 Cmd 441 用。"""
    CONF.reload_if_changed()
    return CONF.payload()
