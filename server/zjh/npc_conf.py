"""场景 NPC 外形表：外置 JSON + mtime 热重载。

放在进程外是为了调试 NPC 外形时不必重启服务端 / 重登客户端：
改 server/config/npcs.json 后，角色走一步（Cmd 133）就会重推 Cmd 132。
"""

from __future__ import annotations

import json
import logging
import os

from . import quests

log = logging.getLogger("zjh.npc")

CONFIG_PATH = os.path.join(
    os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "config", "npcs.json"
)

# (x, y, name, objId, grade, is_absolute)：默认新手村固定世界坐标（均在 1001.scn 3x3 可行走平地）
DEFAULT_NPCS = [
    (340, 450, quests.QUEST_NPC_NAME, 1018, 1, True),
    (220, 480, "杂货商人", 1038, 1, True),
    (460, 480, "药师", 1016, 1, True),
    (700, 440, "江湖郎中", 1034, 1, True),
]


def _parse_entry(item: dict) -> tuple[int, int, str, int, int, bool]:
    if "x" in item and "y" in item:
        return (
            int(item["x"]),
            int(item["y"]),
            str(item["name"]),
            int(item["obj_id"]),
            int(item.get("grade", 1)),
            True,
        )
    return (
        int(item["dx"]),
        int(item["dy"]),
        str(item["name"]),
        int(item["obj_id"]),
        int(item.get("grade", 1)),
        False,
    )


class NpcConfig:
    """读 server/config/npcs.json；文件缺失或写坏时保留上一次可用的表。"""

    def __init__(self, path: str = CONFIG_PATH):
        self.path = path
        self.npcs: list[tuple[int, int, str, int, int, bool]] = list(DEFAULT_NPCS)
        self.scene_npcs: dict[int, list[tuple[int, int, str, int, int, bool]]] = {}
        self.body_map: dict[tuple[int, str], int] = {}
        self.default_body_map: dict[str, int] = {}
        self.imgs_map: dict[tuple[int, str], tuple[int, ...]] = {}
        self.default_imgs_map: dict[str, tuple[int, ...]] = {}
        # 原服 NPC 头顶功能标志（cmd132 flag 列表）：5=对话、13=传送、
        # 9/38/39=商店、20=帮派、35=武学、17=副本…
        self.flags_map: dict[tuple[int, str], tuple[int, ...]] = {}
        self.default_flags_map: dict[str, tuple[int, ...]] = {}
        # 原服 NPC 实测对话问候语与功能菜单（来自 live_npc_quests.json）
        self.greeting_map: dict[tuple[int, str], str] = {}
        self.default_greeting_map: dict[str, str] = {}
        self.functions_map: dict[tuple[int, str], tuple[tuple[int, int, str], ...]] = {}
        self.default_functions_map: dict[str, tuple[tuple[int, int, str], ...]] = {}
        self._mtime: float | None = None
        # 启动即读一次：旧实现要等玩家第一次走位才 reload，登录后的首个
        # Cmd 132 用的是内置兜底表，配置里的换模不会立刻生效。
        self.reload_if_changed()

    def for_scene(self, scene_id: int) -> list[tuple[int, int, str, int, int, bool]] | None:
        return self.scene_npcs.get(int(scene_id))

    def body_for(self, scene_id: int, name: str) -> int | None:
        return self.body_map.get((int(scene_id), str(name))) or self.default_body_map.get(str(name))

    def imgs_for(self, scene_id: int, name: str) -> tuple[int, ...] | None:
        imgs = self.imgs_map.get((int(scene_id), str(name))) or self.default_imgs_map.get(str(name))
        if imgs:
            return imgs
        body_id = self.body_for(scene_id, name)
        return (body_id,) if body_id else None

    def flags_for(self, scene_id: int, name: str) -> tuple[int, ...] | None:
        return self.flags_map.get((int(scene_id), str(name))) or self.default_flags_map.get(str(name))

    def greeting_for(self, scene_id: int, name: str) -> str | None:
        return self.greeting_map.get((int(scene_id), str(name))) or self.default_greeting_map.get(str(name))

    def functions_for(self, scene_id: int, name: str) -> list[tuple[int, int, str]] | None:
        funcs = self.functions_map.get((int(scene_id), str(name))) or self.default_functions_map.get(str(name))
        return list(funcs) if funcs else None

    def reload_if_changed(self) -> bool:
        """返回 True 表示配置被改过且已生效。"""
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
            npcs = [_parse_entry(item) for item in data["npcs"]]
            default_body_map = {
                str(item["name"]): int(item["body_id"])
                for item in data["npcs"]
                if item.get("body_id")
            }
            default_imgs_map = {
                str(item["name"]): tuple(int(v) for v in item["imgs"])
                for item in data["npcs"]
                if isinstance(item.get("imgs"), list) and item["imgs"]
            }
            default_flags_map = {
                str(item["name"]): tuple(int(v) for v in item["flags"])
                for item in data["npcs"]
                if isinstance(item.get("flags"), list) and item["flags"]
            }
            default_greeting_map = {
                str(item["name"]): str(item["greeting"])
                for item in data["npcs"]
                if item.get("greeting")
            }
            default_functions_map = {
                str(item["name"]): tuple(
                    (int(f.get("flag", 0)), int(f["id"]), str(f["name"]))
                    for f in item["functions"]
                    if isinstance(f, dict) and "id" in f and "name" in f
                )
                for item in data["npcs"]
                if isinstance(item.get("functions"), list) and item["functions"]
            }
            scene_npcs: dict[int, list[tuple[int, int, str, int, int, bool]]] = {}
            body_map: dict[tuple[int, str], int] = {}
            imgs_map: dict[tuple[int, str], tuple[int, ...]] = {}
            flags_map: dict[tuple[int, str], tuple[int, ...]] = {}
            greeting_map: dict[tuple[int, str], str] = {}
            functions_map: dict[tuple[int, str], tuple[tuple[int, int, str], ...]] = {}
            for sid, items in (data.get("scene_npcs") or {}).items():
                parsed = [_parse_entry(item) for item in items]
                if parsed:
                    scene_npcs[int(sid)] = parsed
                    for item in items:
                        key = (int(sid), str(item["name"]))
                        if item.get("body_id"):
                            body_map[key] = int(item["body_id"])
                        if isinstance(item.get("imgs"), list) and item["imgs"]:
                            imgs_map[key] = tuple(int(v) for v in item["imgs"])
                        if isinstance(item.get("flags"), list) and item["flags"]:
                            flags_map[key] = tuple(int(v) for v in item["flags"])
                        if item.get("greeting"):
                            greeting_map[key] = str(item["greeting"])
                            default_greeting_map.setdefault(str(item["name"]), str(item["greeting"]))
                        if isinstance(item.get("functions"), list) and item["functions"]:
                            ft = tuple(
                                (int(f.get("flag", 0)), int(f["id"]), str(f["name"]))
                                for f in item["functions"]
                                if isinstance(f, dict) and "id" in f and "name" in f
                            )
                            if ft:
                                functions_map[key] = ft
                                default_functions_map.setdefault(str(item["name"]), ft)
        except (OSError, ValueError, KeyError, TypeError) as exc:
            log.warning("npcs.json 解析失败，继续用旧表：%s", exc)
            return False
        if not npcs:
            log.warning("npcs.json 里没有 NPC，继续用旧表")
            return False
        self.npcs = npcs
        self.scene_npcs = scene_npcs
        self.body_map = body_map
        self.default_body_map = default_body_map
        self.imgs_map = imgs_map
        self.default_imgs_map = default_imgs_map
        self.flags_map = flags_map
        self.default_flags_map = default_flags_map
        self.greeting_map = greeting_map
        self.default_greeting_map = default_greeting_map
        self.functions_map = functions_map
        self.default_functions_map = default_functions_map
        log.info("npcs.json 已重载：%s", [(n[2], n[3]) for n in npcs])
        return True


CONF = NpcConfig()
