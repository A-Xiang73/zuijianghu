import json
import os
import sqlite3
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))

from core.db import Store
from zjh.constants import BIRTH_X, BIRTH_Y


class TestStore(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))

    def tearDown(self):
        self.store.close()
        self.tmp.cleanup()

    def test_schema_matches_plan_6_3(self):
        cols = {
            row["name"]
            for row in self.store._conn.execute("PRAGMA table_info(roles)").fetchall()
        }
        for name in (
            "role_id", "uid", "name", "job", "sex", "hair_id", "face_id", "grade",
            "exp", "money", "hp", "max_hp", "mp", "max_mp", "scene_id", "map_x",
            "map_y", "equips_json", "skills_json", "keymap_json", "deleted",
        ):
            self.assertIn(name, cols)
        inv = {
            row["name"]
            for row in self.store._conn.execute("PRAGMA table_info(inventory)").fetchall()
        }
        self.assertEqual(
            inv, {"id", "role_id", "bag_type", "slot_idx", "goods_id", "num", "extra_json"}
        )
        quest = {
            row["name"]
            for row in self.store._conn.execute(
                "PRAGMA table_info(role_quests)"
            ).fetchall()
        }
        self.assertIn("progress_json", quest)
        self.assertNotIn("progress", quest)
        tables = {
            row["name"]
            for row in self.store._conn.execute(
                "SELECT name FROM sqlite_master WHERE type='table'"
            ).fetchall()
        }
        self.assertNotIn("bag", tables)

    def test_login_or_create_is_stable(self):
        a = self.store.login_or_create("alice", "pw")
        b = self.store.login_or_create("alice", "other")
        self.assertEqual(a, b)
        self.assertIsNotNone(self.store.account(a))

    def test_create_role_fields_and_limits(self):
        uid = self.store.login_or_create("bob", "pw")
        roles = []
        for i in range(4):
            role = self.store.create_role(uid, f"角色{i}", i % 6, i % 2, 3001, 4001)
            self.assertIsNotNone(role)
            roles.append(role)
        self.assertIsNone(self.store.create_role(uid, "第五个", 0, 0, 3001, 4001))
        self.assertIsNone(self.store.create_role(uid, "角色0", 1, 1, 3001, 4001))

        role = self.store.role(int(roles[0]["role_id"]))
        self.assertEqual(role["scene_id"], 1001)
        self.assertEqual(role["hp"], 100)
        # 新角色不再白送启动资金：银两从 0 开始，靠打怪/任务赚。
        self.assertEqual(role["money"], 0)
        # 出生点与「回城复活」共用 zjh.constants.BIRTH_X/BIRTH_Y。
        self.assertEqual((role["map_x"], role["map_y"]), (BIRTH_X, BIRTH_Y))
        self.assertEqual(role["hair_id"], 3001)

        role_id = int(role["role_id"])
        self.store.update_position(role_id, 220, 240, 1002)
        self.store.update_vitals(role_id, hp=55, exp=99, money=4321, grade=2)
        self.store.update_assets(role_id, skills=[1, 2], equips={1: {"id": 7}})
        role = self.store.role(role_id)
        self.assertEqual((role["map_x"], role["map_y"], role["scene_id"]), (220, 240, 1002))
        self.assertEqual((role["hp"], role["exp"], role["money"], role["grade"]), (55, 99, 4321, 2))
        self.assertEqual(Store.json_list(role["skills_json"]), [1, 2])
        self.assertEqual(json.loads(role["equips_json"]), {"1": {"id": 7}})
        self.assertEqual(self.store.equip(role_id), {1: {"id": 7}})

    def test_inventory_and_quest_roundtrip(self):
        uid = self.store.login_or_create("dave", "pw")
        role_id = int(self.store.create_role(uid, "药师", 0, 0)["role_id"])
        item = {"id": 100001, "name": "金创药", "icon": 1001, "num": 3, "type": 1}
        slot, new_slot = self.store.bag_add(role_id, 1, item)
        self.assertEqual((slot, new_slot), (0, True))
        stored = self.store.bag(role_id)[(1, 0)]
        self.assertEqual(stored["id"], 100001)
        self.assertEqual(stored["num"], 3)
        self.assertEqual(stored["name"], "金创药")
        merged, new_slot = self.store.bag_add(role_id, 1, dict(item, num=2))
        self.assertEqual((merged, new_slot), (0, False))
        self.assertEqual(self.store.bag(role_id)[(1, 0)]["num"], 5)
        self.store.bag_delete(role_id, 1, 0)
        self.assertEqual(self.store.bag(role_id), {})

        self.store.quest_set(role_id, 100001, 0, 2)
        quest = self.store.quests(role_id)[100001]
        self.assertEqual((quest["state"], quest["progress"]), (0, 2))
        self.assertEqual(quest["progress_json"], [2])
        self.store.quest_delete(role_id, 100001)
        self.assertEqual(self.store.quests(role_id), {})

    def test_delete_role_cascades(self):
        uid = self.store.login_or_create("carol", "pw")
        role = self.store.create_role(uid, "待删除", 0, 0, 3001, 4001)
        role_id = int(role["role_id"])
        self.store.bag_add(role_id, 1, {"id": 100001})
        self.store.quest_set(role_id, 100001, 0, 0)
        self.assertTrue(self.store.delete_role(uid, role_id))
        self.assertFalse(self.store.delete_role(uid, role_id))
        self.assertEqual(self.store.roles(uid), [])
        self.assertEqual(self.store.bag(role_id), {})
        self.assertEqual(self.store.quests(role_id), {})


class TestLegacyMigration(unittest.TestCase):
    """§6.3：老库 roles.id / bag / role_quests.progress 原地迁移。"""

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.path = os.path.join(self.tmp.name, "legacy.db")
        conn = sqlite3.connect(self.path)
        conn.executescript(
            """
            CREATE TABLE accounts(
                uid INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                created_at INTEGER NOT NULL
            );
            CREATE TABLE roles(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                uid INTEGER NOT NULL,
                name TEXT NOT NULL,
                job INTEGER NOT NULL DEFAULT 0,
                sex INTEGER NOT NULL DEFAULT 0,
                grade INTEGER NOT NULL DEFAULT 1,
                map_id INTEGER NOT NULL DEFAULT 1001,
                x INTEGER NOT NULL DEFAULT 100,
                y INTEGER NOT NULL DEFAULT 100,
                exp INTEGER NOT NULL DEFAULT 0,
                money INTEGER NOT NULL DEFAULT 1000,
                created_at INTEGER NOT NULL,
                hp INTEGER NOT NULL DEFAULT 100,
                mp INTEGER NOT NULL DEFAULT 100,
                max_hp INTEGER NOT NULL DEFAULT 100,
                max_mp INTEGER NOT NULL DEFAULT 100,
                skills TEXT NOT NULL DEFAULT '[]',
                equip TEXT NOT NULL DEFAULT '[]',
                hair_id INTEGER NOT NULL DEFAULT 0,
                face_id INTEGER NOT NULL DEFAULT 0,
                updated_at INTEGER NOT NULL DEFAULT 0
            );
            CREATE TABLE bag(
                role_id INTEGER NOT NULL,
                bag_type INTEGER NOT NULL,
                slot INTEGER NOT NULL,
                goods TEXT NOT NULL,
                updated_at INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(role_id, bag_type, slot)
            );
            CREATE TABLE role_quests(
                role_id INTEGER NOT NULL,
                quest_id INTEGER NOT NULL,
                state INTEGER NOT NULL DEFAULT 0,
                progress INTEGER NOT NULL DEFAULT 0,
                updated_at INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(role_id, quest_id)
            );
            INSERT INTO accounts(username,password,created_at) VALUES('old','pw',1);
            INSERT INTO roles(uid,name,job,sex,grade,map_id,x,y,exp,money,created_at,
                              hp,mp,max_hp,max_mp,skills,equip,hair_id,face_id,updated_at)
                VALUES(1,'无名侠客',2,0,4,1002,250,450,1280,1640,1,
                       160,130,160,130,'[1]','[{"slot":1,"item":{"id":300001}}]',3001,4001,1);
            INSERT INTO bag(role_id,bag_type,slot,goods,updated_at)
                VALUES(1,1,0,'{"id":100001,"name":"金创药","icon":1001,"num":3,"type":1}',1);
            INSERT INTO role_quests(role_id,quest_id,state,progress,updated_at)
                VALUES(1,100001,0,2,1);
            """
        )
        conn.commit()
        conn.close()

    def tearDown(self):
        self.tmp.cleanup()

    def test_rows_survive_rename(self):
        store = Store(self.path)
        try:
            role = store.role(1)
            self.assertEqual(role["name"], "无名侠客")
            self.assertEqual((role["scene_id"], role["map_x"], role["map_y"]), (1002, 250, 450))
            self.assertEqual((role["hp"], role["max_hp"], role["exp"], role["money"]), (160, 160, 1280, 1640))
            self.assertEqual((role["hair_id"], role["face_id"]), (3001, 4001))
            self.assertEqual(Store.json_list(role["skills_json"]), [1])
            self.assertEqual(store.equip(1), {1: {"id": 300001}})
            self.assertEqual(role["keymap_json"], "{}")

            goods = store.bag(1)[(1, 0)]
            self.assertEqual((goods["id"], goods["num"], goods["name"]), (100001, 3, "金创药"))

            quest = store.quests(1)[100001]
            self.assertEqual((quest["state"], quest["progress"]), (0, 2))

            tables = {
                row["name"]
                for row in store._conn.execute(
                    "SELECT name FROM sqlite_master WHERE type='table'"
                ).fetchall()
            }
            self.assertNotIn("bag", tables)
            self.assertNotIn("roles_legacy", tables)
            self.assertNotIn("role_quests_legacy", tables)
        finally:
            store.close()

    def test_second_open_is_noop(self):
        Store(self.path).close()
        store = Store(self.path)
        try:
            self.assertEqual(len(store.roles(1)), 1)
            self.assertEqual(store.bag(1)[(1, 0)]["num"], 3)
            self.assertEqual(store.quests(1)[100001]["progress"], 2)
        finally:
            store.close()


    def test_duplicate_names_get_suffix(self):
        conn = sqlite3.connect(self.path)
        conn.execute(
            "INSERT INTO roles(uid,name,job,sex,grade,map_id,x,y,exp,money,created_at)"
            " VALUES(1,'无名侠客',0,0,1,1001,400,400,0,1000,2)"
        )
        conn.commit()
        conn.close()
        store = Store(self.path)
        try:
            names = [r["name"] for r in store.roles(1)]
            self.assertEqual(len(names), 2)
            self.assertEqual(len(set(names)), 2)
            self.assertEqual(names[0], "无名侠客")
            self.assertRegex(names[1], r"^无名侠客#\d+$")
            self.assertEqual(store.role(2)["scene_id"], 1001)
        finally:
            store.close()

    def test_resumes_half_done_migration(self):
        # 模拟上次迁移 INSERT 失败：roles 已是新结构但为空，roles_legacy 残留。
        conn = sqlite3.connect(self.path)
        conn.executescript(
            """
            ALTER TABLE roles RENAME TO roles_legacy;
            CREATE TABLE roles(
                role_id INTEGER PRIMARY KEY AUTOINCREMENT,
                uid INTEGER NOT NULL,
                name TEXT UNIQUE NOT NULL,
                job INTEGER NOT NULL DEFAULT 0,
                sex INTEGER NOT NULL DEFAULT 0,
                hair_id INTEGER NOT NULL DEFAULT 0,
                face_id INTEGER NOT NULL DEFAULT 0,
                grade INTEGER NOT NULL DEFAULT 1,
                exp INTEGER NOT NULL DEFAULT 0,
                money INTEGER NOT NULL DEFAULT 1000,
                hp INTEGER NOT NULL DEFAULT 200,
                max_hp INTEGER NOT NULL DEFAULT 200,
                mp INTEGER NOT NULL DEFAULT 100,
                max_mp INTEGER NOT NULL DEFAULT 100,
                scene_id INTEGER NOT NULL DEFAULT 1001,
                map_x INTEGER NOT NULL DEFAULT 400,
                map_y INTEGER NOT NULL DEFAULT 400,
                equips_json TEXT NOT NULL DEFAULT '{}',
                skills_json TEXT NOT NULL DEFAULT '[]',
                keymap_json TEXT NOT NULL DEFAULT '{}',
                deleted INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL DEFAULT 0,
                updated_at INTEGER NOT NULL DEFAULT 0
            );
            """
        )
        conn.commit()
        conn.close()
        store = Store(self.path)
        try:
            role = store.role(1)
            self.assertEqual(role["name"], "无名侠客")
            self.assertEqual((role["scene_id"], role["map_x"]), (1002, 250))
            tables = {
                row["name"]
                for row in store._conn.execute(
                    "SELECT name FROM sqlite_master WHERE type='table'"
                ).fetchall()
            }
            self.assertNotIn("roles_legacy", tables)
        finally:
            store.close()


if __name__ == "__main__":
    unittest.main()
