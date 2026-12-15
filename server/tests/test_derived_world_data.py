"""验证离线推演补齐的 4 大核心配置完整性与交叉引用一致性。"""

from __future__ import annotations

import os
import struct
import sys
import tempfile
import unittest

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from core.buffer import Reader
from core.db import Store
from game.handlers import activity
from zjh import static_conf


class DerivedWorldDataTest(unittest.TestCase):
    def setUp(self) -> None:
        self.skills = static_conf.load("skills.json")
        self.items = static_conf.load("items.json")
        self.monsters = static_conf.load("monsters.json")
        self.npcs = static_conf.load("npcs.json")
        self.quests = static_conf.load("quests.json")

    def test_five_sects_skills_are_differentiated(self) -> None:
        by_job = self.skills["by_job_live"]
        self.assertEqual(len(by_job), 6)
        # 飘渺宫保持原服实测
        for s in by_job["0"]:
            self.assertEqual(s["source"], "live")
        # 另 5 门派 45 招均为差异化 derived，不再照搬“踏月剑气/山幕剑气”
        derived_descs = set()
        for job in ("1", "2", "3", "4", "5"):
            for s in by_job[job]:
                self.assertEqual(s["source"], "derived")
                self.assertEqual(len(s["levels"]), 9)
                self.assertNotIn("剑气", s["desc"])
                self.assertNotIn("飘渺宫", s["desc"])
                derived_descs.add(s["desc"])
        self.assertEqual(len(derived_descs), 45)

    def test_all_594_equip_templates_merged_and_named(self) -> None:
        eq_items = [
            it for it in self.items.values()
            if it.get("source") in ("live_equip", "live_stats_derived_name")
        ]
        self.assertEqual(len(eq_items), 594)
        bagua_prefixes = {4: "离·", 5: "巽·", 6: "坎·", 7: "艮·", 8: "坤·"}
        for it in eq_items:
            self.assertTrue(it["name"], it["id"])
            self.assertGreater(it["gear_score"], 0, it["id"])
            self.assertIn(it["icon"], range(1, 66))
            tier = int(it["tier"])
            if tier in bagua_prefixes:
                self.assertTrue(it["name"].startswith(bagua_prefixes[tier]), it["name"])

    def test_monsters_cover_lv60_and_valid_drops(self) -> None:
        pools = self.monsters["tier_pools"]
        for band in ("1-9", "10-18", "19-25", "26-32", "33-40", "41-48", "49-55", "56-60"):
            self.assertIn(band, pools)
            self.assertGreaterEqual(len(pools[band]), 4)
        self.assertEqual(len(self.monsters["scene_level_bands"]), 183)
        high = self.monsters["high_level_templates"]
        self.assertEqual(len(high), 32)
        self.assertEqual(max(int(m["grade"]) for m in high), 60)
        for m in self.monsters["extra_templates"] + high:
            self.assertIn(str(m["drop"]["item_id"]), self.items)
            for dt in m.get("drop_table") or []:
                self.assertIn(str(dt["item_id"]), self.items)

    def test_npcs_and_166_live_id_quests(self) -> None:
        scene_npcs = self.npcs["scene_npcs"]
        # 6 大门派驻地全部有原服实测 NPC（4~15 人）
        for sid in ("1043", "1045", "1046", "1047", "1048", "1049"):
            self.assertIn(sid, scene_npcs)
            self.assertGreaterEqual(len(scene_npcs[sid]), 4)
        self.assertTrue(any(n["name"] == "碧桃" for n in scene_npcs["1001"]))

        # 原 37 条 + 166 条官方 ID + 40 条原服菜单实测任务 = 243 条
        self.assertGreaterEqual(len(self.quests), 243)
        self.assertEqual(self.quests["883000"]["source"], "live")
        self.assertEqual(self.quests["883000"]["npc_name"], "碧桃")
        live_range_quests = [q for q in self.quests.values() if int(q["id"]) >= 883000]
        self.assertGreaterEqual(len(live_range_quests), 166)
        for q in live_range_quests:
            self.assertIn(str(q["reward_item_id"]), self.items)

    def test_shop_pricing_calibrated_and_no_zero_price(self) -> None:
        # 1. 全库无 0 元商品
        for k, it in self.items.items():
            self.assertGreater(int(it.get("price", 0)), 0, f"0元商品: {k} {it.get('name')}")
        # 2. 积分限定商品已按汇率换算且标记限购
        phoenix = self.items["1500003179"]
        self.assertGreaterEqual(int(phoenix["price"]), 50000)
        self.assertTrue(phoenix.get("limited"))
        self.assertEqual(int(phoenix.get("purchase_limit", 0)), 1)
        # 3. 原服 8 个一级菜单对应的商品页全部合法（11 个 PayGoodsMenuId）
        for mid in (1, 2, 3, 7, 20, 22, 23, 24, 25, 26, 50):
            self.assertIn(mid, activity.SHOP_MENU_ITEMS)
            for gid in activity.SHOP_MENU_ITEMS[mid]:
                self.assertIn(str(gid), self.items)
        # 4. 三种特殊货币商店的货币编码与原服一致
        from zjh import shop as shop_conf
        self.assertEqual(len(shop_conf.GOODS[2]), 38)
        self.assertTrue(all(int(g["money_type"]) == 1 for g in shop_conf.GOODS[2]))
        self.assertEqual(len(shop_conf.GOODS[26]), 12)
        self.assertTrue(all(int(g["money_type"]) == 5 for g in shop_conf.GOODS[26]))
        self.assertEqual(len(shop_conf.GOODS[50]), 120)
        self.assertTrue(all(int(g["money_type"]) == 29 for g in shop_conf.GOODS[50]))

    def test_shop_charges_by_menu_currency(self) -> None:
        tmp = tempfile.TemporaryDirectory()
        store = Store(os.path.join(tmp.name, "zjh.db"))
        try:
            uid = store.login_or_create("shop_tester", "pw")
            role = store.create_role(uid, "限购测试侠", 0, 0, 3001, 4001)
            rid = int(role["role_id"])
            store.update_vitals(rid, money=200000, unbind_gold=10000)

            class FakeH:
                def __init__(self):
                    self.role_id = rid
                    self.store = store
                    self.sent = []
                def send(self, cmd, data):
                    self.sent.append((cmd, data))
                def bag_item(self, bt, slot):
                    return store.bag(rid).get((bt, slot))

            h = FakeH()
            # 礼金商店 900451 黑玉断续膏（1级）100 礼金，只扣礼金
            activity.on_goods_pay(h, struct.pack(">iii", 1, 900451, 2))
            pay_msg = [d for c, d in h.sent if c == 175][0]
            r1 = Reader(pay_msg)
            msg1 = r1.string()
            ok1 = r1.u8()
            self.assertEqual(ok1, 1, msg1)
            self.assertIn("购得", msg1)
            self.assertEqual(int(store.role(rid)["lijin"]), 300 - 100)
            self.assertEqual(int(store.role(rid)["unbind_gold"]), 10000)
            self.assertEqual(int(store.role(rid)["money"]), 200000)
            # 积分商店 1500003177 骑宠 58 积分：余额 0 时必须拦截
            h.sent.clear()
            activity.on_goods_pay(h, struct.pack(">iii", 1, 1500003177, 26))
            pay_msg2 = [d for c, d in h.sent if c == 175][0]
            r2 = Reader(pay_msg2)
            msg2 = r2.string()
            ok2 = r2.u8()
            self.assertEqual(ok2, 0, msg2)
            self.assertIn("积分不足", msg2)
            # 补足积分后扣积分，礼金/元宝/银两不变
            store.update_vitals(rid, jifen=100)
            h.sent.clear()
            activity.on_goods_pay(h, struct.pack(">iii", 1, 1500003177, 26))
            r3 = Reader([d for c, d in h.sent if c == 175][0])
            msg3 = r3.string()
            self.assertEqual(r3.u8(), 1, msg3)
            role_now = store.role(rid)
            self.assertEqual(int(role_now["jifen"]), 100 - 58)
            self.assertEqual(int(role_now["lijin"]), 300 - 100)
            self.assertEqual(int(role_now["unbind_gold"]), 10000)
        finally:
            store.close()
            tmp.cleanup()

    def test_vip_recharge_tiers_and_gm_manage(self) -> None:
        from gm.service import GMService
        from zjh.vip import VIP_TIERS, get_vip_state

        self.assertEqual(len(VIP_TIERS), 8)
        # 校验元宝毕业武器（18 把）均有正数攻击与元宝定价
        weapons = [
            it for it in self.items.values()
            if it.get("currency") == "gold" and int(it.get("attack", 0)) > 500
            and int(it.get("gold_price", 0)) in (880, 1980, 4880)
        ]
        self.assertEqual(len(weapons), 18)
        for it in weapons:
            self.assertEqual(it.get("currency"), "gold")
            self.assertGreater(int(it.get("attack", 0)), 500)
            self.assertIn(int(it.get("gold_price", 0)), (880, 1980, 4880))

        tmp = tempfile.TemporaryDirectory()
        store = Store(os.path.join(tmp.name, "zjh.db"))
        try:
            uid = store.login_or_create("vip_whale", "pw")
            role = store.create_role(uid, "氪金大佬", 0, 0, 3001, 4001)
            rid = int(role["role_id"])
            init_gold = int(role["unbind_gold"])
            svc = GMService(store=store, cfg={})
            # 1. GM 补单发 300 元宝 -> 解锁 VIP1 + VIP2，同时保留原有+新增元宝可自由消费
            r1 = svc.manage_vip(rid, add_gold=300, grant_rewards=True, operator="admin", ip="127.0.0.1")
            self.assertEqual(r1["vip_level"], 2)
            self.assertEqual(r1["unbind_gold"], init_gold + 300)
            self.assertEqual(r1["newly_unlocked_tiers"], [1, 2])
            self.assertTrue(r1["granted_items"])
            # 2. GM 直设 VIP5 -> 补发 VIP3/4/5，不重复发 VIP1/2
            r2 = svc.manage_vip(rid, set_vip_level=5, grant_rewards=True, operator="admin", ip="127.0.0.1")
            self.assertEqual(r2["vip_level"], 5)
            self.assertEqual(r2["newly_unlocked_tiers"], [3, 4, 5])
            st = get_vip_state(store, rid)
            self.assertEqual(st["claimed_tiers"], [1, 2, 3, 4, 5])
        finally:
            store.close()
            tmp.cleanup()

    def test_misc_items_can_use_and_cmd207(self) -> None:
        from game.handlers import inventory as inv_h

        # 所有 type=4 宝物必须带 bit1 (miscCanUse)，否则客户端直接弹「不能使用！」
        misc_items = [it for it in self.items.values() if int(it.get("type", -1)) == 4]
        self.assertGreater(len(misc_items), 20)
        for it in misc_items:
            self.assertTrue((int(it.get("can_use", 0)) >> 1) & 1, f"宝物缺 miscCanUse: {it['id']} {it['name']}")

        tmp = tempfile.TemporaryDirectory()
        store = Store(os.path.join(tmp.name, "zjh.db"))
        try:
            uid = store.login_or_create("misc_tester", "pw")
            role = store.create_role(uid, "宝物侠", 0, 0, 3001, 4001)
            rid = int(role["role_id"])
            item = dict(self.items["900556"], num=1)  # 七夕时装
            slot, _ = store.bag_add(rid, 4, item)

            class FakeH:
                def __init__(self):
                    self.role_id = rid
                    self.store = store
                    self.sent = []
                def send(self, cmd, data):
                    self.sent.append((cmd, data))
                def bag_item(self, bt, sl):
                    return store.bag(rid).get((bt, sl))

            h = FakeH()
            payload = struct.pack(">biBBi", 0, 0, slot, 1, 900556)
            inv_h.on_use_misc(h, payload)
            self.assertEqual(h.sent[0][0], 207)
            r = Reader(h.sent[0][1])
            self.assertEqual(r.u8(), 1)
            self.assertEqual(r.u8(), 0)  # 时装不消耗
            self.assertEqual(r.u8(), 4)
            self.assertEqual(r.i32(), 900556)
            self.assertIn("七夕", r.string())
        finally:
            store.close()
            tmp.cleanup()

    def test_data_source_annotations_complete(self) -> None:
        valid_tiers = {"live", "live_stats_derived_name", "derived", "authored"}
        valid_quest_sources = valid_tiers | {
            "live_quest_names",
            "live_npc_menu",
            "derived_main",
            "derived_side",
        }
        # 全部 833 条物品均具备合法四档 name_source
        self.assertEqual(len(self.items), 833)
        for iid, it in self.items.items():
            self.assertIn(it.get("name_source"), valid_tiers, f"item {iid} invalid name_source")
            self.assertTrue(str(it.get("name") or "").strip(), f"item {iid} empty name")

        # 全部 243 条任务均具备合法 source 且 883036 等所有任务文本完整
        self.assertGreaterEqual(len(self.quests), 243)
        for qid, q in self.quests.items():
            self.assertIn(q.get("source"), valid_quest_sources, f"quest {qid} invalid source")
            for field in ("summary", "accept_text", "deliver_text", "guide_text"):
                self.assertTrue(str(q.get(field) or "").strip(), f"quest {qid} missing {field}")

    def test_shop_equipment_and_consumables_enriched(self) -> None:
        from zjh import shop as shop_conf

        # menu 3（装备）含原服 2 件 + 51 件成长装备 + 18 把毕业武器 = 71 件
        m3_ids = {int(g["id"]) for g in shop_conf.GOODS[3]}
        self.assertGreaterEqual(len(m3_ids), 71)
        for gid in (732681, 300101, 300104, 300301, 746004):
            self.assertIn(gid, m3_ids)

        # menu 25（其他道具）含回城符/洗髓水/大还丹等常用消耗品
        m25_ids = {int(g["id"]) for g in shop_conf.GOODS[25]}
        for gid in (100006, 100011, 100012, 100019):
            self.assertIn(gid, m25_ids)

    def test_rare_shop_gear_blocks_direct_buy_and_shows_obtain_hint(self) -> None:
        tmp = tempfile.TemporaryDirectory()
        store = Store(os.path.join(tmp.name, "zjh.db"))
        try:
            uid = store.login_or_create("rare_shop_tester", "pw")
            role = store.create_role(uid, "鉴宝少侠", 0, 0, 3001, 4001)
            rid = int(role["role_id"])
            store.update_vitals(rid, money=999999, unbind_gold=999999)

            class FakeH:
                def __init__(self):
                    self.role_id = rid
                    self.store = store
                    self.sent = []

                def send(self, cmd, data):
                    self.sent.append((cmd, data))

                def bag_item(self, bt, slot):
                    return store.bag(rid).get((bt, slot))

            h = FakeH()
            # 1. 尝试直购 40 级橙装 300104（太虚太阿剑）：必须拦截且不扣银两
            activity.on_goods_pay(h, struct.pack(">iii", 1, 300104, 3))
            r1 = Reader([d for c, d in h.sent if c == 175][0])
            msg1 = r1.string()
            self.assertEqual(r1.u8(), 0)
            self.assertIn("不可直接购买", msg1)
            self.assertIn("获取途径", msg1)
            self.assertEqual(int(store.role(rid)["money"]), 999999)

            # 2. 尝试直购 60 级毕业神兵 748004：必须拦截且不扣元宝
            h.sent.clear()
            activity.on_goods_pay(h, struct.pack(">iii", 1, 748004, 3))
            r2 = Reader([d for c, d in h.sent if c == 175][0])
            msg2 = r2.string()
            self.assertEqual(r2.u8(), 0)
            self.assertIn("不可直接购买", msg2)
            self.assertIn("VIP8", msg2)
            self.assertEqual(int(store.role(rid)["unbind_gold"]), 999999)

            # 3. 点击详情（Cmd 223）：明确展示获取途径
            h.sent.clear()
            activity.on_goods_pay_detail(h, struct.pack(">ii", 3, 748004))
            detail = Reader([d for c, d in h.sent if c == 223][0]).string()
            self.assertIn("不可直接购买", detail)
            self.assertIn("VIP8", detail)

            # 4. 普通 10 级过渡装备 300101（寒梅剑）仍可正常银两直购
            h.sent.clear()
            activity.on_goods_pay(h, struct.pack(">iii", 1, 300101, 3))
            r3 = Reader([d for c, d in h.sent if c == 175][0])
            msg3 = r3.string()
            self.assertEqual(r3.u8(), 1, msg3)
            self.assertLess(int(store.role(rid)["money"]), 999999)
        finally:
            store.close()
            tmp.cleanup()


if __name__ == "__main__":
    unittest.main()
