"""启动期资源 ID 白名单校验（§7.1 风险 6）。

服务端下发的 sceneId / objDataId / imgId / iconId 只要有一个不在 APK 资源集里，
客户端 GDataManager 就会发起 Cmd 11 下载并卡在「读取中」，或直接白模/崩溃。
因此启动时按 server/config/asset_index.json（由 tools/index_assets.py 生成）
把所有引用 ID 过一遍，缺一个就报错。

默认致命（cfg["asset_strict"] 缺省为 True）：宁可起不来，也不要起一个会
把客户端卡死的服务端。调试期可在 config.json 里写 "asset_strict": false。
"""

from __future__ import annotations

import json
import os

from .constants import (
    BODY_OBJ,
    BODY_OUTFITS,
    FACE_FEMALE,
    FACE_MALE,
    HAIR_FEMALE,
    HAIR_MALE,
)
from .inventory import DEFAULT_ICONS
from .world import MONSTER_OBJ_IDS

SERVER_BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

DEFAULT_INDEX = os.path.join(SERVER_BASE, "config", "asset_index.json")
DEFAULT_SCENES = os.path.join(SERVER_BASE, "config", "scenes.json")
DEFAULT_NPCS = os.path.join(SERVER_BASE, "config", "npcs.json")
DEFAULT_SCN_DIR = os.path.join(SERVER_BASE, "..", "work", "res", "resources", "data", "scn")


def _resolve(base: str, raw: str | None, fallback: str) -> str:
    if not raw:
        return fallback
    return raw if os.path.isabs(raw) else os.path.normpath(os.path.join(base, raw))


def _load_json(path: str, issues: list[str], tag: str):
    try:
        with open(path, encoding="utf-8-sig") as fh:
            return json.load(fh)
    except OSError as exc:
        issues.append(f"{tag} 读不到：{path}（{exc}）")
    except ValueError as exc:
        issues.append(f"{tag} 不是合法 JSON：{path}（{exc}）")
    return None


def icon_ok(pgg: dict, icon: int) -> bool:
    """iconId = fileId * 1000 + index，index 必须落在该 pgg 的 dataNum 内."""
    file_id, idx = divmod(int(icon), 1000)
    meta = pgg.get(str(file_id))
    return bool(meta) and 0 <= idx < int(meta[1])


def verify(cfg: dict | None = None, base: str = SERVER_BASE) -> list[str]:
    """返回全部问题；空列表 = 通过。不抛异常，调用方决定是否致命。"""
    cfg = cfg or {}
    issues: list[str] = []

    index = _load_json(_resolve(base, cfg.get("asset_index"), DEFAULT_INDEX),
                       issues, "asset_index.json")
    if not isinstance(index, dict):
        return issues or ["asset_index.json 为空或格式错误"]

    img = index.get("img") or {}
    obj = index.get("obj") or {}
    pgg = index.get("pgg") or {}
    if not img or not obj or not pgg:
        issues.append("asset_index.json 缺少 img/obj/pgg 段")

    missing = [i for i in BODY_OBJ if str(i) not in obj]
    if missing:
        issues.append(f"职业身体模型缺失：{missing}")

    missing = [i for i in MONSTER_OBJ_IDS if str(i) not in obj]
    if missing:
        issues.append(f"怪物模型缺失：{missing}")

    monsters_path = _resolve(base, cfg.get("monsters_json"),
                             os.path.join(SERVER_BASE, "config", "monsters.json"))
    monsters_cfg = _load_json(monsters_path, issues, "monsters.json")
    if isinstance(monsters_cfg, dict):
        all_mon_tpls = (
            list(monsters_cfg.get("templates") or [])
            + list(monsters_cfg.get("extra_templates") or [])
            + list(monsters_cfg.get("high_level_templates") or [])
        )
        missing_mon = sorted({
            int(t["obj_id"]) for t in all_mon_tpls
            if "obj_id" in t and str(t["obj_id"]) not in obj
        })
        if missing_mon:
            issues.append(f"扩展怪物模型缺失：{missing_mon}")

    looks = [i for group in (HAIR_MALE, HAIR_FEMALE, FACE_MALE, FACE_FEMALE)
             for _did, i, _name in group]
    missing = [i for i in looks if str(i) not in img]
    if missing:
        issues.append(f"发型/脸型图集缺失：{missing}")

    outfit_imgs = sorted({i for row in BODY_OUTFITS for i in row if i >= 0})
    missing = [i for i in outfit_imgs if str(i) not in img]
    if missing:
        issues.append(f"职业默认套装图集缺失：{missing}")

    npcs = _load_json(_resolve(base, cfg.get("npcs_json"), DEFAULT_NPCS),
                      issues, "npcs.json")
    if isinstance(npcs, dict):
        # 场景 NPC 同样会走 Cmd 132 下发 objDataId：漏校验 scene_npcs 时，
        # 城镇配置里出现一个不存在的模型，客户端就会卡在「读取中」。
        entries = list(npcs.get("npcs", []))
        for group in (npcs.get("scene_npcs") or {}).values():
            entries.extend(group or [])
        missing = [n.get("obj_id") for n in entries
                   if str(n.get("obj_id")) not in obj]
        if missing:
            issues.append(f"NPC 模型缺失：{missing}")

    bad_icons = [i for i in DEFAULT_ICONS if not icon_ok(pgg, i)]
    if bad_icons:
        issues.append(f"物品图标超出 pgg 索引：{bad_icons}")

    scenes = _load_json(_resolve(base, cfg.get("scenes_json"), DEFAULT_SCENES),
                        issues, "scenes.json")
    scn_dir = _resolve(base, cfg.get("scn_dir"), DEFAULT_SCN_DIR)
    if isinstance(scenes, dict):
        table = scenes.get("scenes") or {}
        if not table:
            issues.append("scenes.json 里没有 scenes 段")
        if not os.path.isdir(scn_dir):
            issues.append(f"场景目录不存在：{scn_dir}")
        else:
            missing = [sid for sid in table
                       if not os.path.isfile(os.path.join(scn_dir, f"{sid}.scn"))]
            if missing:
                issues.append(f"scenes.json 有、.scn 文件缺失：{sorted(missing)[:10]}")
        bad_edges = [e for e in scenes.get("edges", [])
                     if str(e.get("to")) not in table]
        if bad_edges:
            issues.append(f"传送门目标场景不在 scenes.json：{bad_edges[:5]}")

    return issues


def strict_mode(cfg: dict | None) -> bool:
    return bool((cfg or {}).get("asset_strict", True))
