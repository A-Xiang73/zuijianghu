"""阶段 5（宠物/战骑坐骑/法宝/牧场农场/神器/五行洗炼/刺绣/秘笈/真气/命格/龙图/琴剑/读书/生活技能）单元测试。"""

from __future__ import annotations

import os
import sys
import tempfile
import unittest

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from core.buffer import Reader, Writer
from core.db import Store
from game.handlers import cultivation, pets_mounts
from tests.test_p0_features import FakeHandler, FakeServer


class TestP2Cultivation(unittest.TestCase):
    def setUp(self) -> None:
        self.tmpdir = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmpdir.name, "test.db"))
        self.server = FakeServer(self.store)
        u1 = self.store.login_or_create("c1", "pw")
        self.r1 = int(self.store.create_role(u1, "武痴", job=0, sex=0)["role_id"])
        self.store.update_vitals(self.r1, grade=30, money=20000)
        self.h1 = FakeHandler(self.server, self.r1)

    def tearDown(self) -> None:
        self.store.close()
        self.tmpdir.cleanup()

    def test_pets_mounts_fabao_farm_ranch(self) -> None:
        # 宠物仓库/装备/合成/定魂
        pets_mounts.on_pet_depot_change(self.h1, b"\x00")
        self.assertEqual(Reader(self.h1.pop_sent(448)[0][1]).u8(), 1)
        pets_mounts.on_pet_depot(self.h1, b"")
        r = Reader(self.h1.pop_sent(447)[0][1])
        _gold = r.i32()
        self.assertEqual((r.u8(), r.u8()), (6, 0))
        pets_mounts.on_pet_depot_extend(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(449)[0][1]).u8(), 1)

        pets_mounts.on_pet_outfit_upgrade(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(684)[0][1]).u8(), 1)
        pets_mounts.on_pet_outfit_inject(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(685)[0][1]).u8(), 1)
        pets_mounts.on_pet_combine(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(691)[0][1]).u8(), 1)
        pets_mounts.on_pet_fixed_soul(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(718)[0][1]).u8(), 1)

        # 坐骑上下马 + 培养升级（Cmd 238 对齐 GameWorld.java:7639）
        pets_mounts.on_horse_toggle(self.h1, b"")
        hr = Reader(self.h1.pop_sent(238)[0][1])
        self.assertEqual(hr.u8(), 3)             # spriteType = 玩家
        self.assertEqual(hr.i32(), self.r1)      # spriteId
        self.assertEqual(hr.i8(), 0)             # horseType = 0 上马
        self.assertEqual(hr.i16(), 3001)         # horseObjId
        _max_hp, _max_mp = hr.i32(), hr.i32()
        self.assertGreater(hr.u8(), 40)          # 骑乘移速 > 步行速度 40
        pets_mounts.on_horse_level_up(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(662)[0][1]).u8(), 1)
        pets_mounts.on_horse_info(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(668)[0][1]).u8(), 1)

        # 法宝
        pets_mounts.on_fabao_change(self.h1, Writer().i32(501).data())
        self.assertEqual(Reader(self.h1.pop_sent(161)[0][1]).u8(), 1)
        pets_mounts.on_fabao_depot_extend(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(326)[0][1]).u8(), 1)

        # 农场播种 -> 浇水 -> 收获
        pets_mounts.on_farm_sow(self.h1, b"\x00")
        self.assertEqual(Reader(self.h1.pop_sent(675)[0][1]).u8(), 1)
        pets_mounts.on_farm_water(self.h1, b"\x00")
        self.assertEqual(Reader(self.h1.pop_sent(676)[0][1]).u8(), 1)
        pets_mounts.on_farm_harvest(self.h1, b"\x00")
        self.assertEqual(Reader(self.h1.pop_sent(677)[0][1]).u8(), 1)

        # 灵兽牧场
        pets_mounts.on_ranch_bag(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(749)[0][1]).u8(), 1)
        pets_mounts.on_ranch_develop(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(756)[0][1]).u8(), 1)

    def test_cultivation_and_life_skills(self) -> None:
        cultivation.on_artifact_refine(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(713)[0][1]).u8(), 1)
        cultivation.on_wuxing_refresh(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(693)[0][1]).u8(), 1)
        cultivation.on_fashion_cixiu_op(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(724)[0][1]).u8(), 1)
        cultivation.on_cheats_view(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(655)[0][1]).u8(), 1)
        cultivation.on_cheats_save(self.h1, Writer().u8(1).i16(2).data())
        self.assertIn("保存", Reader(self.h1.pop_sent(656)[0][1]).string())
        cultivation.on_zhenqi_upgrade(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(703)[0][1]).u8(), 1)
        cultivation.on_fate_hunt(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(636)[0][1]).u8(), 1)
        cultivation.on_mingge_fetch(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(739)[0][1]).u8(), 1)
        cultivation.on_mingge_place_upgrade(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(741)[0][1]).u8(), 1)
        cultivation.on_dragon_soul_upgrade(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(681)[0][1]).u8(), 1)
        cultivation.on_lute_get(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(765)[0][1]).u8(), 1)
        cultivation.on_lute_devour(self.h1, b"")
        self.assertEqual(Reader(self.h1.pop_sent(769)[0][1]).u8(), 1)
        cultivation.on_books_read(self.h1, Writer().i32(1).data())
        br = Reader(self.h1.pop_sent(700)[0][1])
        self.assertEqual((br.u8(), br.u8()), (0, 1))
        cultivation.on_life_skill_learn(self.h1, b"\x01")
        self.assertEqual(Reader(self.h1.pop_sent(455)[0][1]).u8(), 1)
        cultivation.on_life_skill_make(self.h1, b"\x01")
        self.assertEqual(Reader(self.h1.pop_sent(457)[0][1]).u8(), 1)
        cultivation.on_life_skill_levelup(self.h1, b"\x01")
        self.assertEqual(Reader(self.h1.pop_sent(458)[0][1]).u8(), 1)


if __name__ == "__main__":
    unittest.main()
