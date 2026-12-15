"""第 82 轮回归：A* 自动寻路、野怪/NPC 模型对照表。"""

from __future__ import annotations

import json
import math
import os
import sys
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, os.path.dirname(HERE))

from game.world.scene_manager import SceneIndex  # noqa: E402

SCN_DIR = os.path.join(REPO, "work", "res", "resources", "data", "scn")
CONF = os.path.join(os.path.dirname(HERE), "config")


def _json(name: str) -> dict:
    with open(os.path.join(CONF, name), encoding="utf-8") as fh:
        return json.load(fh)


class TestModelMapping(unittest.TestCase):
    def setUp(self):
        self.raw = (
            _json("monsters.json")["templates"]
            + _json("monsters.json")["extra_templates"]
        )
        self.monsters = {
            t["name"]: int(t["obj_id"])
            for t in self.raw
        }

    def test_known_mismatches_are_fixed(self):
        # 4000 段全是头像/徽记，世界怪物必须用 248/249/250 段的全身模型。
        self.assertEqual(self.monsters["霜狐"], 25004)      # 白狐（狐形四足兽）
        self.assertEqual(self.monsters["灵鹿"], 25029)      # 鹿形，替代原「灵猴」
        self.assertEqual(self.monsters["赤膊蛮徒"], 24920)  # 赤膊蛮兵
        self.assertEqual(self.monsters["水蛟"], 25001)      # 蓝蛟
        self.assertEqual(self.monsters["冰霜兽人"], 25031)  # 蓝甲武士
        self.assertEqual(self.monsters["幽魂"], 25006)      # 白色幽灵
        self.assertEqual(self.monsters["藤妖"], 25024)      # 绿藤怪
        self.assertEqual(self.monsters["树精"], 25020)      # 绿植妖
        self.assertEqual(self.monsters["金甲武将"], 24928)  # 金甲武将
        self.assertEqual(self.monsters["毒菇妖"], 25019)    # 红蘑菇怪
        self.assertEqual(self.monsters["青月卫"], 24918)    # 蓝甲武士

    def test_no_duplicate_obj_ids_beyond_alias_groups(self):
        seen: dict[int, str] = {}
        dup: dict[int, list[str]] = {}
        for name, obj in self.monsters.items():
            if obj in seen:
                dup.setdefault(obj, [seen[obj]]).append(name)
            seen[obj] = name
        # 原服实测怪（source=live_*）的 objId 是头像位，真实外形在 imgs；
        # 同一头像位可被多种怪复用（如 4005 被 6 种怪共用），不参与模型唯一性校验。
        live = {str(r["name"]) for r in self.raw if str(r.get("source", "")).startswith("live")}
        dup = {k: v for k, v in dup.items() if not all(n in live for n in v)}
        # 客户端资源只有 71 个可用的全身怪物模型（80 个名字），以下同形/同色
        # 别名允许共用；新增复用必须先在这里登记，避免又出现「名字对不上模型」。
        allowed = {24501, 24504, 24801, 24802, 24804, 25000, 25001, 25003, 25005, 25009, 25011,
                   25012, 25014, 25016, 25024, 25026, 25028, 25032, 25035}
        self.assertTrue(set(dup).issubset(allowed), f"新增了模型复用：{dup}")

    def test_npc_scene_objects_use_humanoids(self):
        data = _json("npcs.json")
        # 原服门派接引人/弟子使用 12 槽组合人形模型（objId 100~159），属正常配置。
        for sid, arr in data["scene_npcs"].items():
            for npc in arr:
                if 100 <= int(npc["obj_id"]) < 160 and len(npc.get("imgs") or ()) >= 10:
                    continue
                self.assertIn(int(npc["obj_id"]), range(1000, 1100),
                              f"scene {sid} {npc['name']} 应使用原版 Q 版头部模型")
                body = int(npc.get("body_id", 0))
                self.assertTrue(4000 <= body < 4200 or 20000 <= body < 23000,
                                f"scene {sid} {npc['name']} 缺少原版 Q 版服装 body_id={body}")
        for npc in data["npcs"]:
            self.assertIn(int(npc["obj_id"]), range(1000, 1100),
                          f"{npc['name']} 应使用原版 Q 版头部模型")
            self.assertIn(int(npc.get("body_id", 0)), range(4000, 4200),
                          f"{npc['name']} 缺少原版 Q 版服装 body_id")

    def test_1002_npc_models_match_roles(self):
        arr = {n["name"]: (int(n["obj_id"]), int(n.get("body_id", 0)))
               for n in _json("npcs.json")["scene_npcs"]["1002"]}
        for name in ("河渡镇长", "千里脚", "王武头", "大明使者", "小医仙", "青衣道人"):
            self.assertIn(arr[name][0], range(1000, 1100), name)
            self.assertIn(arr[name][1], range(4000, 4200), name)


@unittest.skipUnless(os.path.isdir(SCN_DIR), "scn 资源不存在")
class TestFindPath(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.index = SceneIndex(SCN_DIR, {"1001": "新手村", "1002": "鹤渡镇", "1003": "五毒山"})

    def _assert_path(self, scene: int, sx: int, sy: int, tx: int, ty: int):
        path = self.index.find_path(scene, sx, sy, tx, ty)
        self.assertTrue(path, f"{scene} {sx},{sy}->{tx},{ty} 没算出路")
        for px, py in path:
            self.assertTrue(self.index.is_walkable(scene, px, py, margin=0),
                            f"路径点 {px},{py} 不可走")
        # 终点吸附到目标附近（NPC 可能站在不可走格上，允许 3 格误差）
        self.assertLessEqual(math.hypot(path[-1][0] - tx, path[-1][1] - ty), 60)

    def test_1001_cross_village(self):
        self._assert_path(1001, 450, 450, 820, 760)

    def test_1003_long_path(self):
        self._assert_path(1003, 120, 80, 1340, 1320)

    def test_unreachable_returns_empty_or_partial(self):
        # 目标落在整块障碍里时，snap 到最近可走点仍应给出路径，不能抛异常。
        path = self.index.find_path(1001, 450, 450, 5, 5)
        self.assertIsInstance(path, list)
