"""A1：tools/extract_scn.py 解析全部 .scn 并生成连通图。"""

from __future__ import annotations

import importlib.util
import json
import os

from game.world.scene_manager import SceneIndex

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
SCN_DIR = os.path.join(ROOT, "work", "res", "resources", "data", "scn")
SCENES_JSON = os.path.join(ROOT, "server", "config", "scenes.json")


def _load_extractor():
    path = os.path.join(ROOT, "tools", "extract_scn.py")
    spec = importlib.util.spec_from_file_location("extract_scn", path)
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


def _extract():
    return _load_extractor().extract(SCN_DIR)


def test_all_scenes_parsed():
    result = _extract()
    files = [f for f in os.listdir(SCN_DIR) if f.endswith(".scn")]
    assert result["scene_count"] == len(files) == 183
    assert result["warnings"] == []
    for sid, scene in result["scenes"].items():
        assert scene["name"], sid
        assert 1 <= scene["gw"] <= 512 and 1 <= scene["gh"] <= 512
        for area in scene["areas"]:
            assert 0 <= area["id"] <= 255
            assert area["points"], (sid, area["id"])
            if area["type"] == 0:
                assert area["target"] is not None


def test_tail_exact_except_known_2001():
    result = _extract()
    bad = [sid for sid, s in result["scenes"].items() if not s.get("tail_ok")]
    assert bad == ["2001"]
    tail = result["scenes"]["2001"]
    assert tail["name"] == "天魔教远景层"
    assert tail["tail_bytes"] > 0


def test_graph_edges_consistent():
    result = _extract()
    scenes = result["scenes"]
    edges = result["edges"]
    assert len(edges) >= 300
    seen = set()
    for e in edges:
        assert str(e["to"]) in scenes
        seen.add((e["from"], e["to"]))
        assert len(e["spawn"]) == 2
    assert (1001, 1002) in seen and (1002, 1003) in seen


def test_scenes_json_matches_extract():
    assert os.path.isfile(SCENES_JSON)
    with open(SCENES_JSON, encoding="utf-8") as f:
        saved = json.load(f)
    live = _extract()
    assert saved["scene_count"] == live["scene_count"]
    assert len(saved["edges"]) == len(live["edges"])
    assert set(saved["scenes"]) == set(live["scenes"])


def test_scene_index_uses_config():
    index = SceneIndex(None, {"1001": "新手村"}, SCENES_JSON)
    assert index.name(1001) == "新手村"       # 显式覆盖优先
    assert index.name(1002) == "鹤渡镇"       # 来自 scenes.json
    # 未提供 .scn 目录时无法做落点搜索，直接取目标传送门中心
    assert index.resolve(1001, 0) == (1002, 1, 120, 100)
    areas = index.areas(1002)
    assert areas[8]["target"] == 1003
