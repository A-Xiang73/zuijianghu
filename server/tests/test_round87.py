"""第 87 轮回归：NPC 全身模型、场景 NPC 资源校验、跨图 NPC 不雷同。"""

from __future__ import annotations

import json
import os
import sys
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
SERVER = os.path.dirname(HERE)
REPO = os.path.dirname(SERVER)
sys.path.insert(0, SERVER)

from game.handlers import scene_move  # noqa: E402
from game.world import models  # noqa: E402

CONF = os.path.join(SERVER, "config")


def _json(name: str) -> dict:
    with open(os.path.join(CONF, name), encoding="utf-8") as fh:
        return json.load(fh)


class TestNpcModels(unittest.TestCase):
    def test_all_configured_npcs_use_full_body(self):
        # 全部 NPC 使用原版 Q 版纸娃娃双层模型（obj_id 1007-1049 + body_id 4000-4186）
        conf = _json("npcs.json")
        entries = list(conf.get("npcs", []))
        for group in (conf.get("scene_npcs") or {}).values():
            entries.extend(group or [])
        self.assertTrue(entries)
        # 原服门派接引人/弟子使用 12 槽组合人形模型（objId 100~159），按原服数据放行。
        entries = [n for n in entries
                   if not (100 <= int(n["obj_id"]) < 160 and len(n.get("imgs") or ()) >= 10)]
        bad = [(n["name"], n["obj_id"]) for n in entries
               if not 1000 <= int(n["obj_id"]) <= 1052]
        self.assertEqual(bad, [])
        self.assertEqual([n["name"] for n in entries if not n.get("name")], [])

    def test_dynamic_pool_is_full_body_and_unique(self):
        pool = scene_move._ALL_NPC_OBJS
        self.assertEqual(len(pool), len(set(pool)))
        self.assertTrue(all(1000 <= int(o) <= 1052 for o in pool))
        for theme, objs in scene_move._THEME_NPC_OBJS.items():
            self.assertEqual(len(objs), len(set(objs)), theme)
            self.assertTrue(set(objs) <= set(pool), theme)

    def test_dynamic_npc_combos_do_not_repeat(self):
        # 避让怪模型之后仍要保证每张图的 NPC 组合互不相同。
        assign = scene_move._resolved_npc_objs()
        seen = {}
        for sid, combo in assign.items():
            seen.setdefault(tuple(sorted(combo)), []).append(sid)
        dup = {k: v for k, v in seen.items() if len(v) > 1}
        self.assertEqual(dup, {})

    def test_dynamic_npc_names_are_scene_local(self):
        # 每张非城镇图必须有 2–3 个本地 NPC，且名字不为空。
        for sid in sorted(models.SCENE_MAP_TYPE):
            if models.SCENE_MAP_TYPE[sid] == 2:
                continue
            npcs = scene_move._dynamic_scene_npcs(sid)
            self.assertIn(len(npcs), (2, 3), sid)
            self.assertTrue(all(n[2] for n in npcs), sid)

    def test_dynamic_npc_never_reuses_monster_model(self):
        # 同一张图里 NPC 和怪不能长同一张脸。
        for sid in sorted(models.SCENE_MAP_TYPE):
            if models.SCENE_MAP_TYPE[sid] == 2:
                continue
            mobs = {t["obj_id"] for t in models.templates_for_scene(sid)}
            npcs = scene_move._dynamic_scene_npcs(sid)
            clash = [(n[2], n[3]) for n in npcs if n[3] in mobs]
            self.assertEqual(clash, [], sid)


class TestAssetCheckCoversSceneNpcs(unittest.TestCase):
    def test_scene_npcs_obj_must_exist(self):
        from zjh import asset_check

        index = _json("asset_index.json")
        pool = set(index.get("obj") or {})
        conf = _json("npcs.json")
        entries = list(conf.get("npcs", []))
        for group in (conf.get("scene_npcs") or {}).values():
            entries.extend(group or [])
        self.assertTrue(entries)
        self.assertTrue({str(n["obj_id"]) for n in entries} <= pool)


if __name__ == "__main__":
    unittest.main()
