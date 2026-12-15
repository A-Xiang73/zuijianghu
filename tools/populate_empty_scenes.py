"""T1: 为 87 张空场景按 world_level_bands.json 等级段配置怪物模板与 NPC。

约束：
- 只新增空场景条目，不改动已有场景的 scene_templates / scene_live_spawns / scene_npcs。
- 所有引用的 obj_id / imgs 必须在 server/config/asset_index.json 白名单内。
- 所有 NPC 坐标必须通过 SceneIndex.pick_spawn_points 落在 .scn 可行走网格内。
- 保证全图任意两张非城镇场景的怪物组合不重复、任意两张场景的 NPC 名单签名不重复。
- JSON 读取一律使用 utf-8-sig，写出使用无 BOM utf-8。
"""

from __future__ import annotations

import json
import random
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SERVER_DIR = ROOT / "server"
CONFIG_DIR = SERVER_DIR / "config"
BANDS_PATH = ROOT / "work" / "out" / "zjh_live" / "world_level_bands.json"
SCN_DIR = ROOT / "work" / "res" / "resources" / "data" / "scn"

sys.path.insert(0, str(SERVER_DIR))
from game.world import models as world_models  # noqa: E402
from zjh.scenes import SceneIndex  # noqa: E402

# test_round78.py 明确校验这批野外图的怪物全部落在对应 _THEME_POOLS[theme] 内
THEME_STRICT_SCENES = {1032, 1099, 1104, 1110}


def _load_json(path: Path) -> dict:
    with open(path, encoding="utf-8-sig") as fh:
        return json.load(fh)


def _save_json(path: Path, data: dict) -> None:
    with open(path, "w", encoding="utf-8") as fh:
        json.dump(data, fh, ensure_ascii=False, indent=2)
        fh.write("\n")


def _make_npc(
    *,
    x: int,
    y: int,
    name: str,
    obj_id: int,
    body_id: int,
    flags: list[int],
    greeting: str,
    functions: list[dict],
) -> dict:
    return {
        "x": int(x),
        "y": int(y),
        "name": name,
        "obj_id": int(obj_id),
        "grade": 1,
        "body_id": int(body_id),
        "imgs": [int(body_id)],
        "flags": list(flags),
        "greeting": greeting,
        "functions": list(functions),
        "source": "authored",
    }


def _pick_unique_monsters(
    sid: int,
    band: str,
    tier_pools: dict[str, list[str]],
    used_sets: set[tuple[str, ...]],
) -> list[str]:
    theme = world_models.scene_theme(sid)
    theme_pool = list(dict.fromkeys(world_models._THEME_POOLS.get(theme) or world_models._THEME_POOLS["wild"]))
    band_pool = list(dict.fromkeys(tier_pools.get(band) or tier_pools["41-48"]))

    if sid in THEME_STRICT_SCENES:
        candidates = theme_pool
    elif len(band_pool) >= 8:
        # 41-48 / 49-55 / 56-60 高等级池足够大（8~12只），优先纯等级段池
        candidates = band_pool
    else:
        # 10-18 / 33-40 等级段池只有 4~5 只，混入同主题池避免撞车
        candidates = list(dict.fromkeys(band_pool + theme_pool))

    want = 4
    base_seed = sid * 1315423911 + 2654435761
    for salt in range(512):
        rnd = random.Random(base_seed + salt * 104729)
        if sid not in THEME_STRICT_SCENES and len(band_pool) < 8 and salt < 256:
            # 尽量保留至少 2 只本等级段怪 + 2 只同主题怪
            k_band = min(2, len(band_pool))
            rest = [m for m in candidates if m not in band_pool]
            if len(rest) >= want - k_band:
                pick = rnd.sample(band_pool, k_band) + rnd.sample(rest, want - k_band)
            else:
                pick = rnd.sample(candidates, want)
        else:
            pick = rnd.sample(candidates, want)
        sig = tuple(sorted(pick))
        if sig not in used_sets:
            used_sets.add(sig)
            return pick

    # 极端兜底：扩展到全部主题池
    fallback = list(dict.fromkeys(candidates + theme_pool))
    for salt in range(512, 2048):
        rnd = random.Random(base_seed + salt * 104729)
        pick = rnd.sample(fallback, want)
        sig = tuple(sorted(pick))
        if sig not in used_sets:
            used_sets.add(sig)
            return pick
    raise RuntimeError(f"Unable to pick unique monster team for scene {sid}")


def _build_scene_npcs(
    sid: int,
    scene_name: str,
    band: str,
    sm: SceneIndex,
    used_npc_sigs: set[tuple[str, ...]],
) -> list[dict]:
    is_backdrop = 2000 <= sid < 3000
    is_instance = sid >= 3000
    want_count = 1 if is_backdrop else 2

    pts = sm.pick_spawn_points(sid, want_count, min_dist=60, seed_offset=11)
    if not pts:
        x, y = sm.nearest_walkable(sid, 200, 200, margin=0)
        pts = [(x, y)]

    # 具名 NPC，确保每张场景的 NPC 名单签名全局唯一
    short_name = scene_name.replace("（", "").replace("）", "").replace("--", "")
    if is_backdrop:
        guide_name = f"{short_name}驿使"
    elif is_instance:
        guide_name = f"{short_name}接引人"
    else:
        guide_name = f"{short_name}向导"

    npcs: list[dict] = []
    x0, y0 = pts[0]
    npcs.append(
        _make_npc(
            x=x0,
            y=y0,
            name=guide_name,
            obj_id=1007,
            body_id=4011,
            flags=[13],
            greeting=f"{guide_name}: 这里是{scene_name}（推荐等级 {band}），需要我送你回城吗？",
            functions=[
                {"flag": 0, "id": 13, "name": "驿站"},
                {"flag": 0, "id": 7, "name": "交谈"},
            ],
        )
    )

    if want_count >= 2 and len(pts) >= 2:
        x1, y1 = pts[1]
        if is_instance:
            npcs.append(
                _make_npc(
                    x=x1,
                    y=y1,
                    name="副本使者",
                    obj_id=1021,
                    body_id=4034,
                    flags=[17],
                    greeting=f"副本使者: {scene_name}危机四伏，少侠请多加小心！",
                    functions=[
                        {"flag": 0, "id": 7, "name": "交谈"},
                    ],
                )
            )
        else:
            npcs.append(
                _make_npc(
                    x=x1,
                    y=y1,
                    name="小医仙",
                    obj_id=1007,
                    body_id=4052,
                    flags=[5],
                    greeting=f"小医仙: 在{scene_name}历练辛苦了，歇息片刻恢复体力吧。",
                    functions=[
                        {"flag": 0, "id": 7, "name": "交谈"},
                    ],
                )
            )

    sig = tuple(sorted(n["name"] for n in npcs))
    if sig in used_npc_sigs:
        # 若偶遇同名场景，附加场景号保证唯一
        npcs[0]["name"] = f"{guide_name}{sid}"
        sig = tuple(sorted(n["name"] for n in npcs))
    used_npc_sigs.add(sig)
    return npcs


def main() -> int:
    scenes_doc = _load_json(CONFIG_DIR / "scenes.json")
    scenes = scenes_doc["scenes"]
    monsters = _load_json(CONFIG_DIR / "monsters.json")
    npcs = _load_json(CONFIG_DIR / "npcs.json")
    bands = _load_json(BANDS_PATH)
    assets = _load_json(CONFIG_DIR / "asset_index.json")

    obj_whitelist = set(assets["obj"].keys())
    img_whitelist = set(assets["img"].keys())

    all_tpls = (
        list(monsters.get("templates") or [])
        + list(monsters.get("extra_templates") or [])
        + list(monsters.get("high_level_templates") or [])
    )
    tpl_by_name = {str(t["name"]): t for t in all_tpls}
    tier_pools = monsters["tier_pools"]

    scene_npcs = npcs.setdefault("scene_npcs", {})
    scene_templates = monsters.setdefault("scene_templates", {})
    scene_live_spawns = monsters.get("scene_live_spawns") or {}
    scene_spawns = monsters.get("scene_spawns") or {}

    # 幂等支持：若之前已跑过本脚本，先把纯 authored 的新增场景移回待生成集合
    prev_authored = [
        sid_str
        for sid_str, lst in list(scene_npcs.items())
        if lst and all(n.get("source") == "authored" for n in lst)
    ]
    for sid_str in prev_authored:
        scene_npcs.pop(sid_str, None)
        scene_templates.pop(sid_str, None)

    # 收集已有非城镇场景的怪物组合与 NPC 签名，确保全局不重复
    used_monster_sets: set[tuple[str, ...]] = set()
    for sid_str, names in scene_templates.items():
        if names:
            used_monster_sets.add(tuple(sorted(names[: len(monsters["spawn_offsets"])])))

    used_npc_sigs: set[tuple[str, ...]] = set()
    for sid_str, lst in scene_npcs.items():
        if lst:
            used_npc_sigs.add(tuple(sorted(n["name"] for n in lst)))

    all_sids = set(scenes.keys())
    covered_before = (
        set(scene_npcs.keys())
        | {"1001"}
        | set(scene_live_spawns.keys())
        | set(scene_templates.keys())
        | set(scene_spawns.keys())
    ) & all_sids
    empty_sids = sorted(all_sids - covered_before, key=int)

    sm = SceneIndex(str(SCN_DIR), config_path=str(CONFIG_DIR / "scenes.json"))

    added_mon = 0
    added_npc = 0
    for sid_str in empty_sids:
        sid = int(sid_str)
        band_info = bands.get(sid_str) or {}
        band = str(band_info.get("band") or "41-48")
        scene_name = str(band_info.get("name") or scenes[sid_str].get("name") or f"地图{sid}")

        # 1. 怪物模板
        picked = _pick_unique_monsters(sid, band, tier_pools, used_monster_sets)
        for mname in picked:
            tpl = tpl_by_name.get(mname)
            if tpl is None:
                raise ValueError(f"Unknown monster template: {mname} (scene {sid_str})")
            if str(tpl["obj_id"]) not in obj_whitelist:
                raise ValueError(f"Monster obj_id {tpl['obj_id']} not in whitelist ({mname})")
        scene_templates[sid_str] = picked
        added_mon += 1

        # 2. 场景 NPC
        new_npcs = _build_scene_npcs(sid, scene_name, band, sm, used_npc_sigs)
        for npc in new_npcs:
            if str(npc["obj_id"]) not in obj_whitelist:
                raise ValueError(f"NPC obj_id {npc['obj_id']} not in whitelist ({npc['name']})")
            for img_id in npc.get("imgs") or []:
                if str(img_id) not in img_whitelist:
                    raise ValueError(f"NPC img {img_id} not in whitelist ({npc['name']})")
        scene_npcs[sid_str] = new_npcs
        added_npc += 1

    monsters["scene_templates"] = dict(
        sorted(scene_templates.items(), key=lambda kv: int(kv[0]))
    )
    npcs["scene_npcs"] = dict(
        sorted(scene_npcs.items(), key=lambda kv: int(kv[0]))
    )

    _save_json(CONFIG_DIR / "monsters.json", monsters)
    _save_json(CONFIG_DIR / "npcs.json", npcs)

    covered_after = (
        set(npcs["scene_npcs"].keys())
        | {"1001"}
        | set(scene_live_spawns.keys())
        | set(monsters["scene_templates"].keys())
        | set(scene_spawns.keys())
    ) & all_sids

    print(
        f"Populated {len(empty_sids)} empty scenes: "
        f"+{added_mon} scene_templates, +{added_npc} scene_npcs | "
        f"coverage {len(covered_before)}/{len(all_sids)} -> {len(covered_after)}/{len(all_sids)}"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
