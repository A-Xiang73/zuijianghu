"""§5.1 资源白名单不变量：服务端下发的 objs/img/icon 必须真实存在."""

from __future__ import annotations

import json
import os
import sys
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
BASE = os.path.dirname(HERE)
sys.path.insert(0, BASE)

from zjh import npc_conf  # noqa: E402
from zjh import asset_check  # noqa: E402
from zjh.constants import (  # noqa: E402
    BODY_OBJ, FACE_FEMALE, FACE_MALE, HAIR_FEMALE, HAIR_MALE,
)
from game.world.models import MONSTER_OBJ_IDS  # noqa: E402


class TestAssetIntegrity(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        with open(os.path.join(BASE, "config", "asset_index.json"), encoding="utf-8") as fh:
            cls.index = json.load(fh)
        cls.img = cls.index["img"]
        cls.obj = cls.index["obj"]
        cls.pgg = cls.index["pgg"]

    def test_body_objects(self):
        missing = [i for i in BODY_OBJ if str(i) not in self.obj]
        self.assertEqual(missing, [], f"职业身体模型缺失: {missing}")

    def test_monster_objects(self):
        missing = [i for i in MONSTER_OBJ_IDS if str(i) not in self.obj]
        self.assertEqual(missing, [], f"怪物模型缺失: {missing}")

    def test_hair_face_images(self):
        ids = [i for group in (HAIR_MALE, HAIR_FEMALE, FACE_MALE, FACE_FEMALE)
               for _, i, _ in group]
        missing = [i for i in ids if str(i) not in self.img]
        self.assertEqual(missing, [], f"发型/脸型图集缺失: {missing}")

    def test_npc_objects(self):
        with open(npc_conf.CONFIG_PATH, encoding="utf-8") as fh:
            npcs = json.load(fh)["npcs"]
        missing = [n["obj_id"] for n in npcs if str(n["obj_id"]) not in self.obj]
        self.assertEqual(missing, [], f"NPC 模型缺失: {missing}")

    def test_item_icons(self):
        # 当前物品表用到的图标：1001 金创药 / 2001 兽皮 / 3001 布衣
        for icon in (1001, 2001, 3001):
            file_id, idx = divmod(icon, 1000)
            meta = self.pgg.get(str(file_id))
            self.assertIsNotNone(meta, f"icon {icon} 所属 pgg 不存在")
            self.assertLess(idx, int(meta[1]), f"icon {icon} 超出 pgg 索引范围")

    def test_startup_validator_passes(self):
        """run.py 启动前跑的同一个校验必须为空，否则服务端拒绝启动."""
        self.assertEqual(asset_check.verify({}), [])

    def test_icon_ok_bounds(self):
        self.assertTrue(asset_check.icon_ok(self.pgg, 1001))
        self.assertFalse(asset_check.icon_ok(self.pgg, 999999))

    def test_validator_flags_missing_index(self):
        """索引缺失必须报问题，run.py 才会拒绝启动（fail-closed）."""
        issues = asset_check.verify({"asset_index": "config/__missing__.json"})
        self.assertTrue(any("asset_index" in m for m in issues), issues)


if __name__ == "__main__":
    unittest.main()
