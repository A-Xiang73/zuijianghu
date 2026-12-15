import os
import math
import sys
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, os.path.dirname(HERE))

from game.world.scene_manager import SceneIndex

SCN_DIR = os.path.join(REPO, "work", "res", "resources", "data", "scn")


@unittest.skipUnless(os.path.isdir(SCN_DIR), "scn 资源不存在")
class TestScenes(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.index = SceneIndex(
            SCN_DIR,
            {"1001": "新手村", "1002": "鹤渡镇", "1003": "五毒山", "1004": "襄阳城"},
        )

    def test_names(self):
        self.assertEqual(self.index.name(1001), "新手村")
        self.assertEqual(self.index.name(9999), "地图9999")

    def test_1001_transfer(self):
        areas = self.index.areas(1001)
        self.assertIn(0, areas)
        area = areas[0]
        self.assertEqual(area["target"], 1002)
        self.assertEqual(area["target_area"], 1)
        self.assertGreater(len(area["points"]), 0)
        self.assertEqual(area["center"], (820, 760))

        target = self.index.resolve(1001, 0)
        self.assertIsNotNone(target)
        scene, _area, x, y = target
        self.assertEqual(scene, 1002)
        self.assertTrue(self.index.is_walkable(1002, x, y, margin=0))
        # 1002 无 area1，退回首个传送门内侧落点；必须离所有门 ≥2 格，
        # 否则落地后玩家往门的方向走半步就会再次触发 45。
        pts = self.index._portal_points(1002)
        gx, gy = x / 20, y / 20
        self.assertGreaterEqual(
            min(math.hypot(gx - px, gy - py) for px, py in pts), 2.0
        )

    def test_1002_back_to_1001_lands_away_from_portal(self):
        target = self.index.resolve(1002, 0)
        self.assertIsNotNone(target)
        scene, _area, x, y = target
        self.assertEqual(scene, 1001)
        self.assertTrue(self.index.is_walkable(1001, x, y, margin=0))
        pts = self.index._portal_points(1001)
        gx, gy = x / 20, y / 20
        self.assertGreaterEqual(
            min(math.hypot(gx - px, gy - py) for px, py in pts), 2.0
        )

    def test_1002_transfers(self):
        areas = self.index.areas(1002)
        self.assertIn(0, areas)
        self.assertIn(8, areas)
        self.assertEqual(areas[8]["target"], 1003)
        self.assertEqual(self.index.resolve(1002, 8)[0], 1003)

    def test_1003_back_to_1002_lands_at_far_portal(self):
        # 1003 的初始门 area0 -> 1002；target_area=9，1002 只有 area0/area8，
        # 必须落到 8（地图右上、通往 1003 的末尾门），不能退回 area0 初始门。
        target = self.index.resolve(1003, 0)
        self.assertIsNotNone(target)
        scene, _area, x, y = target
        self.assertEqual(scene, 1002)
        far = self.index.areas(1002)[8]["center"]
        near = self.index.areas(1002)[0]["center"]
        self.assertLess(math.hypot(x - far[0], y - far[1]), 260)
        self.assertGreater(math.hypot(x - near[0], y - near[1]), 800)

    def test_all_two_way_links_land_near_return_portal(self):
        # 任意有反向门的场景对：从 A 门进 B 必须落在 B 里指回 A 的门附近，
        # 避免"初始门/末尾门"配对再次退回首个门。
        for src in (1001, 1002, 1003, 1004, 1005, 1008, 1010, 1015, 1111, 1114):
            for aid, area in self.index.areas(src).items():
                tgt = int(area["target"])
                if tgt < 0:
                    continue
                back = [
                    d for d in self.index.areas(tgt).values()
                    if int(d.get("target", -1)) == src
                ]
                if not back:
                    continue
                target = self.index.resolve(src, aid)
                self.assertIsNotNone(target)
                _scene, _area, x, y = target
                self.assertEqual(_scene, tgt)
                exp = back[0]["center"]
                self.assertLess(
                    math.hypot(x - exp[0], y - exp[1]), 260,
                    f"{src}[{aid}] -> {tgt} 落点 ({x},{y}) 离反向门 {exp} 太远",
                )

    def test_1010_to_1015_skips_foreign_gate(self):
        # 1010[0] -> 1015 target_area=1；1015 没有 area1，area0 属于 1009。
        # 必须靠反向门命中 area4，不能落到 1009 的门口。
        target = self.index.resolve(1010, 0)
        self.assertIsNotNone(target)
        scene, _area, x, y = target
        self.assertEqual(scene, 1015)
        back = self.index.areas(1015)[4]["center"]
        wrong = self.index.areas(1015)[0]["center"]
        d_back = math.hypot(x - back[0], y - back[1])
        d_wrong = math.hypot(x - wrong[0], y - wrong[1])
        self.assertLess(d_back, 260)
        self.assertLess(d_back, d_wrong)

    def test_invalid(self):
        self.assertIsNone(self.index.resolve(1001, 99))
        self.assertIsNone(self.index.resolve(123456, 0))
        self.assertEqual(self.index.areas(123456), {})


if __name__ == "__main__":
    unittest.main()
