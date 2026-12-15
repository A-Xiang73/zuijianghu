import os
import sys
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))
sys.path.insert(0, HERE)

from support import fake_role
from zjh.constants import (
    BODY_OBJ, IMG_SLOT_COUNT, JOBS, MAX_ROLES, PROPS, body_index, looks_for,
    normalized_weapon_sub_type, player_obj_id, weapon_type_for,
)
from core.buffer import Reader
from game.world import models
from game.world.models import (
    create_template_payload,
    empty_bag_payload,
    init_constant_payload,
    join_game_payload,
    keymap_payload,
    quest_list_payload,
    role_property_payload,
    scene_payload,
    scene_ready_payload,
    skill_payload,
    sprite_view_npc_payload,
    system_set_payload,
    write_role_info,
)
from core.buffer import Writer


def read_anim(r: Reader) -> tuple[int, int, list[int]]:
    obj = r.i16()
    weapon = r.u8()
    count = r.u8()
    imgs = [r.i16() for _ in range(count)]
    return obj, weapon, imgs


def read_role_info(r: Reader) -> dict:
    role = {
        "id": r.i32(),
        "map_name": r.string(),
        "name": r.string(),
        "job": r.u8(),
        "sex": r.u8(),
        "grade": r.i16(),
        "support_change_image": r.u8(),
    }
    role["obj"], role["weapon"], role["imgs"] = read_anim(r)
    role["name_illegal"] = r.u8()
    return role


class TestRolePayloads(unittest.TestCase):
    def test_role_info(self):
        role = fake_role()
        w = Writer()
        write_role_info(w, role, "新手村")
        r = Reader(w.data())
        info = read_role_info(r)
        self.assertEqual(r.remaining(), 0)
        self.assertEqual(info["id"], 1)
        self.assertEqual(info["map_name"], "新手村")
        self.assertEqual(info["name"], "测试侠客")
        self.assertEqual((info["job"], info["sex"], info["grade"]), (2, 0, 3))
        self.assertEqual(info["support_change_image"], 1)
        self.assertEqual(info["obj"], BODY_OBJ[body_index(2, 0)])
        self.assertEqual(info["imgs"][0], looks_for(2, 0, 3001, 4001)[0])
        self.assertEqual(info["imgs"][11], looks_for(2, 0, 3001, 4001)[1])
        self.assertEqual(info["name_illegal"], 0)

    def test_create_template(self):
        r = Reader(create_template_payload())
        self.assertEqual(r.u8(), 1)
        jobs = r.u8()
        self.assertEqual(jobs, 6)
        for job in range(jobs):
            self.assertEqual(r.u8(), 1)
            for sex in (0, 1):
                obj, weapon, imgs = read_anim(r)
                self.assertEqual(obj, BODY_OBJ[body_index(job, sex)])
                self.assertEqual(len(imgs), 12)
        self.assertEqual(r.u8(), 0)
        for _ in range(4):
            count = r.u8()
            self.assertGreater(count, 0)
            for _ in range(count):
                r.i16()
                img = r.i16()
                self.assertGreater(img, 0)
                r.string()
        self.assertEqual(r.string(), "无名侠客")
        self.assertEqual(r.remaining(), 0)

    def test_join_game(self):
        role = fake_role()
        r = Reader(join_game_payload(role, "新手村"))
        self.assertEqual(r.u8(), 0)
        self.assertEqual((r.u8(), r.u8()), (2, 0))
        # 空手：obj 取 PlayerObj 行 col0（117/116，无武器子层），
        # 客户端 changeObject 对空手也是这个结果；BODY_OBJ 是持械列。
        self.assertEqual(r.i16(), player_obj_id(2, 0, -1))
        self.assertEqual(r.string(), "测试侠客")
        self.assertEqual(r.string(), "")
        self.assertEqual((r.i32(), r.i32()), (0, 0))
        self.assertEqual(r.string(), "")
        self.assertEqual((r.i32(), r.i32(), r.i32()), (80, 70, -1))
        self.assertEqual((r.i32(), r.i32()), (100, 90))
        speed = r.u8()
        attack_speed, double_exp, common_cd = r.u8(), r.u8(), r.u8()
        self.assertEqual((speed, attack_speed, double_exp, common_cd), (40, 15, 0, 10))
        self.assertEqual((r.i64(), r.i64(), r.i64()), (0, 0, 0))
        self.assertEqual(r.u8(), 3)
        self.assertEqual(r.i32(), 0)                 # verifyGuide 标记
        self.assertEqual((r.string(), r.string(), r.string()), ("", "", ""))
        self.assertEqual((r.i64(), r.i64(), r.i64()), (350, 900, 1234))  # next_exp(3)=900
        for _ in range(21):
            self.assertEqual(r.u8(), 0)
        self.assertEqual(r.u8(), 1)                  # outlineFlag = 1
        slot_count = r.u8()
        self.assertEqual(slot_count, IMG_SLOT_COUNT)  # 部位图集槽位
        for _ in range(slot_count):
            r.i16()
        self.assertEqual(r.u8(), 0)                  # fateSlotCount
        # 空标题会让客户端 QuickStarManager 把提示正文顶出面板（点小柔返回空值）
        self.assertEqual((r.string(), r.string()), ("", ""))
        self.assertEqual(r.u8(), 0)
        self.assertEqual(r.remaining(), 0)

    def test_init_constant(self):
        r = Reader(init_constant_payload())
        self.assertEqual((r.u8(), r.u8()), (10, 0))
        count = r.u16()
        self.assertEqual(count, len(PROPS))
        for prop_id, fmt, size_type in PROPS:
            self.assertEqual(r.u16(), 3)
            self.assertEqual((r.u8(), r.u8(), r.u8()), (prop_id, fmt, size_type))
        self.assertEqual((r.string(), r.string()), ("江湖小柔", "小柔提示"))
        self.assertEqual(r.remaining(), 0)

    def test_small_payloads(self):
        self.assertEqual(system_set_payload(), b"\x00")
        r = Reader(skill_payload())
        learned = models._SKILLS.get("learned") or []
        self.assertEqual(r.u8(), 1 + len(learned))   # 条数：普攻 + 已学技能
        self.assertEqual(r.u8(), 1)      # 普攻段
        self.assertEqual(r.i16(), 0)     # skillId
        self.assertEqual(r.i16(), 20)    # hitDistance
        self.assertEqual(r.u8(), 1)      # 武器分组数
        self.assertEqual(r.u8(), 0)      # find
        self.assertEqual(r.u8(), 0)      # effect_type
        self.assertEqual(r.u8(), 0)      # typeCast 0 条
        self.assertEqual(r.u8(), 1)      # typeAttack 1 条
        self.assertEqual(r.u8(), int(models._SKILLS["normal_attack"]["action_id"]))
        self.assertEqual(r.i16(), -1)    # objId = -1
        self.assertEqual((r.u8(), r.u8(), r.u8()), (0, 0, 0))  # beattack/target/buff
        for skill in learned:
            self.assertEqual(r.u8(), 0)             # 非普攻
            self.assertEqual(r.i16(), skill["id"])
            self.assertEqual(r.string(), skill["name"])
            self.assertEqual(r.u8(), skill["max_level"])
            self.assertEqual(r.u8(), skill["limit_level"])
            self.assertEqual(r.u8(), skill["action_type"])
            self.assertEqual(r.u8(), skill["level"])
            self.assertEqual(r.i16(), skill["icon"])
            self.assertEqual(r.u8(), len(skill.get("weapons") or []))
        self.assertEqual(r.remaining(), 0)
        r = Reader(keymap_payload())
        self.assertEqual(r.u8(), 1)            # 只下发普攻槽
        self.assertEqual((r.u8(), r.u8()), (5, 2))   # 槽位 0, type=2 普攻
        self.assertEqual(r.i32(), -1)          # QUICK_SKILL_ID
        r.u8(); r.u8(); r.i16()                # flags / self_type / MiscSkill
        self.assertEqual(r.i32(), 0)            # LEADCD
        self.assertEqual(r.i32(), 1000)         # CDFINAL
        r.i16()                                 # ICONID
        r.i16(); r.i16(); r.i16()               # castRadius / consumeCastPoint / consumeHP
        r.u8(); r.i16(); r.u8(); r.u8()         # target limits / affectRadius / aroundRadius / grupCD
        self.assertEqual(r.i32(), 2000)         # CDTIME >= CD
        self.assertEqual(r.u8(), 0)             # effect_type
        self.assertEqual(r.u8(), 0)             # typeCast 0 条
        self.assertEqual(r.u8(), 1)             # typeAttack 1 条
        self.assertEqual(r.u8(), int(models._SKILLS["normal_attack"]["action_id"]))
        self.assertEqual(r.i16(), -1)           # objId = -1
        self.assertEqual((r.u8(), r.u8(), r.u8()), (0, 0, 0))
        self.assertEqual((r.u8(), r.u8(), r.u8(), r.u8()), (0, 0, 0, 0))
        self.assertEqual(r.remaining(), 0)
        self.assertEqual(empty_bag_payload(), b"\x14\x00")
        self.assertEqual(quest_list_payload(), b"\x00\x00\x14\x00")

    def test_scene_payloads(self):
        r = Reader(scene_payload(1002, "鹤渡镇", "传送中"))
        self.assertEqual(r.u8(), 1)
        self.assertEqual(r.i16(), 1002)
        self.assertEqual(r.string(), "鹤渡镇")
        self.assertEqual(r.u8(), 0)
        self.assertEqual(r.string(), "传送中")
        self.assertEqual(r.u8(), 1)              # resUpdateCount
        self.assertEqual((r.u8(), r.i16(), r.i16()), (2, 1002, 0))
        self.assertEqual(r.remaining(), 0)

        r = Reader(scene_ready_payload(760, 820))
        self.assertEqual((r.u8(), r.u8(), r.i16(), r.i16()), (1, 0, 760, 820))
        self.assertEqual(r.string(), "")
        self.assertEqual(r.u8(), 0)
        self.assertEqual(r.remaining(), 0)

    def test_sprite_view_npc(self):
        r = Reader(sprite_view_npc_payload(900001, "守卫", 140, 160, obj_id=117, hp=88, speed=3, grade=2))
        self.assertEqual(r.i32(), 900001)
        self.assertEqual((r.u8(), r.u8(), r.u8()), (2, 1, 0))
        self.assertEqual((r.i16(), r.i16()), (140, 160))
        self.assertEqual((r.u8(), r.u8()), (0, 0))
        self.assertEqual((r.u8(), r.u8(), r.u8()), (1, 0, 0))
        self.assertEqual((r.i32(), r.i32(), r.i32(), r.i32()), (88, 88, 0, 0))
        self.assertEqual(r.string(), "守卫")
        self.assertEqual(r.u8(), 0)
        self.assertEqual(r.u8(), 0)          # flag count
        self.assertEqual(r.u8(), 0)          # isTriggerEvent
        self.assertEqual((r.u8(), r.u8()), (3, 2))
        self.assertEqual(r.i16(), 117)
        # readSpriteView1
        self.assertEqual(r.u8(), 0)          # imgCnt
        self.assertEqual((r.u8(), r.u8(), r.u8()), (0, 0, 2))
        # horse = 0xFF(-1)：客户端 setHorse 只在 >=0 时读 horseObjId，
        # 与原服 session_frames 一致（GameWorld.java:9620）。
        self.assertEqual(r.u8(), 0xFF)       # horse flag = 无坐骑
        self.assertEqual(r.u8(), 0)          # buff count
        self.assertEqual((r.u8(), r.u8()), (0, 0))
        self.assertEqual(r.u8(), 0xFF)       # 尾部 >=0 才读 short，这里不读
        self.assertEqual(r.remaining(), 0)

    def test_role_property(self):
        role = fake_role()
        r = Reader(role_property_payload(role))
        stats = {}
        for prop_id, _fmt, _size in PROPS:
            stats[prop_id] = r.i32()
        self.assertEqual(stats[5], 100)
        self.assertEqual(stats[6], 90)
        for idx in range(3):
            self.assertEqual((r.u8(), r.string()), (idx, "0"))
        self.assertEqual((r.i32(), r.i32(), r.i32()), (0, 0, 0))
        for _ in range(4):
            self.assertEqual(r.string(), "")
        for _ in range(15):
            self.assertEqual(r.string(), "")
        self.assertEqual(r.u8(), 0)
        self.assertEqual((r.i16(), r.i16()), (0, 0))
        self.assertEqual((r.u8(), r.u8(), r.u8()), (0, 0, 0))
        self.assertEqual(r.remaining(), 0)


class TestWeaponModelMapping(unittest.TestCase):
    def test_every_sub_type_maps_to_a_visible_player_obj_column(self):
        # sub_type 高 4 位 = 客户端 setWeapon 的 weaponType；落到 PlayerObj 行外
        # 或 -1 列时人物整只隐身（青锋剑 sub_type=0x10 在 job0 女曾复现）。
        for job in range(JOBS):
            for sex in (0, 1):
                for wt in range(16):
                    sub_type = wt << 4
                    out = weapon_type_for(job, sex, sub_type)
                    self.assertTrue(out == 0xFF or player_obj_id(job, sex, out) >= 0,
                                    (job, sex, wt, out))
                    norm = normalized_weapon_sub_type(job, sex, sub_type)
                    self.assertEqual((norm >> 4) & 0xF, out & 0xF)

    def test_green_sword_falls_back_for_wrong_job(self):
        # 0x10 -> wt=1；job0 女 PlayerObj col2 = -1，必须收敛到本门派默认列 0（col1=127）。
        self.assertEqual(weapon_type_for(0, 1, 16), 0)
        self.assertEqual(player_obj_id(0, 1, 0), 127)
        # job1 女 wt=1（col2=102）合法，原样保留。
        self.assertEqual(weapon_type_for(1, 1, 16), 1)

    def test_bare_hand_is_0xff(self):
        self.assertEqual(weapon_type_for(0, 0, None), 0xFF)
        self.assertEqual(player_obj_id(0, 0, 14), -1)  # col15 越界


if __name__ == "__main__":
    unittest.main()
