"""回归测试：覆盖 NPC/野怪坐标、首充转圈、角色建模、跨图传送卡 0% 四个 bug。"""

from __future__ import annotations

import os
import struct
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, os.path.dirname(HERE))
sys.path.insert(0, HERE)

from core.buffer import Reader, Writer  # noqa: E402
from core.db import Store  # noqa: E402
from game.world.models import SCENE_LIVE_SPAWNS, create_template_payload, join_game_payload, sprite_view_self_payload  # noqa: E402
from game.world.scene_manager import SceneIndex  # noqa: E402
from game.handlers import activity  # noqa: E402
from support import RunningGame, expect, fake_role, game_frame, sstr  # noqa: E402
from zjh import asset_check  # noqa: E402
from zjh.constants import BODY_OUTFITS, FACE_FEMALE, FACE_MALE, HAIR_FEMALE, HAIR_MALE  # noqa: E402
from zjh.npc_conf import CONF as NPC_CONF  # noqa: E402

SCN_DIR = os.path.join(REPO, "work", "res", "resources", "data", "scn")
JOIN_PUSHES = [7, 609, 441, 2, 27, 33, 28, 29, 30, 31, 44, 125, 32]
NPC_1001_CNT = len(NPC_CONF.for_scene(1001) or NPC_CONF.npcs)
NPC_1002_CNT = len(NPC_CONF.for_scene(1002) or ())
NPC_1004_CNT = len(NPC_CONF.for_scene(1004) or ())
MON_1001_CNT = len(SCENE_LIVE_SPAWNS.get(1001, ())) or 4
SCENE_1001_TOTAL = NPC_1001_CNT + MON_1001_CNT


def _npc_pos(payload: bytes) -> tuple[int, int, int, int]:
    sid = struct.unpack_from(">i", payload, 0)[0]
    x = struct.unpack_from(">h", payload, 7)[0]
    y = struct.unpack_from(">h", payload, 9)[0]
    can_hit = payload[14]
    return sid, x, y, can_hit


class TestFourBugFixes(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh.db"))
        self.uid = self.store.login_or_create("bugfix", "pw")
        self.scenes = SceneIndex(SCN_DIR, {"1001": "新手村", "1002": "鹤渡镇"})
        self.game = RunningGame(self.store, self.scenes, {"respawn_seconds": 600})
        self.sock = self.game.connect()
        self._login()
        self.role_id = self._create_role()
        self._join()

    def tearDown(self):
        try:
            self.sock.close()
        finally:
            self.game.close()
            self.store.close()
            self.tmp.cleanup()

    def _send(self, cmd: int, payload: bytes = b"") -> None:
        self.sock.sendall(game_frame(cmd, payload))

    def _login(self) -> None:
        self._send(
            277,
            struct.pack(">h", 0)
            + bytes([1, 9, 0, 64])
            + sstr("0001")
            + struct.pack(">i", self.uid)
            + sstr("pw"),
        )
        self.assertEqual(expect(self.sock, 277), b"\x01\x00\x00")

    def _create_role(self) -> int:
        self._send(
            16,
            sstr("修复测试")
            + bytes([0, 1])
            + struct.pack(">h", 3003)
            + struct.pack(">h", 4003),
        )
        payload = expect(self.sock, 16)
        self.assertEqual(payload[0], 1)
        return struct.unpack_from(">i", payload, 1)[0]

    def _join(self) -> None:
        self._send(
            6,
            bytes([1, 9, 0, 61])
            + sstr("0001")
            + struct.pack(">i", self.uid)
            + sstr("pw")
            + struct.pack(">i", self.role_id),
        )
        for want in JOIN_PUSHES:
            expect(self.sock, want)

    # Bug 1: NPC 和野怪全部落在可行走平地、固定不随玩家坐标漂移且互不重叠
    def test_bug1_npc_and_monster_walkable_and_fixed(self):
        self._send(10, b"")
        expect(self.sock, 10)
        expect(self.sock, 132)  # self
        sprites = [_npc_pos(expect(self.sock, 132)) for _ in range(SCENE_1001_TOTAL)]
        npcs = [s for s in sprites if s[3] == 0]
        mons = [s for s in sprites if s[3] == 1]
        self.assertEqual(len(npcs), NPC_1001_CNT)
        self.assertEqual(len(mons), MON_1001_CNT)

        coords = [(x, y) for _, x, y, _ in sprites]
        for x, y in coords:
            self.assertTrue(
                self.scenes.is_walkable(1001, x, y, margin=0),
                f"坐标 ({x}, {y}) 不在 1001.scn 可行走区域内",
            )
        # 原服采集的怪坐标是巡逻中的实时位置，允许贴着 NPC（1001 实测最近 9px），
        # 怪与怪也会成群（实测最近 21px）；这里只校验 NPC 站位不互相重叠。
        npc_pts = [(x, y) for _, x, y, kind in sprites if kind == 0]
        for pts, min_d in ((npc_pts, 80),):
            for i in range(len(pts)):
                for j in range(i + 1, len(pts)):
                    d2 = (pts[i][0] - pts[j][0]) ** 2 + (pts[i][1] - pts[j][1]) ** 2
                    self.assertGreaterEqual(d2, min_d * min_d, f"实体重叠: {pts[i]} vs {pts[j]}")

        # 玩家移动到另一处后再次触发场景就绪，NPC/怪物世界坐标保持固定不漂移
        self.store.update_position(self.role_id, 720, 220)
        self._send(10, b"")
        expect(self.sock, 10)
        expect(self.sock, 132)
        sprites2 = [_npc_pos(expect(self.sock, 132)) for _ in range(SCENE_1001_TOTAL)]
        self.assertEqual(
            [(x, y) for _, x, y, _ in sprites2],
            coords,
        )

    # Bug 2: 首充 726、充值菜单 173、活动 727/728/734、物品详情 43、小柔 498 均正常回包不转圈
    def test_bug2_first_recharge_and_related_replies(self):
        self._send(734, b"")
        self.assertEqual(expect(self.sock, 734), b"\x00")

        self._send(726, b"")
        r = Reader(expect(self.sock, 726))
        cnt = r.i32()
        self.assertGreater(cnt, 0)
        for _ in range(cnt):
            icon, gid, gtype = r.i32(), r.i32(), r.i32()
            name = r.string()
            num = r.u8()
            self.assertGreater(icon, 0)
            self.assertGreater(gid, 0)
            self.assertTrue(name)
            self.assertGreater(num, 0)
        self.assertEqual(r.remaining(), 0)

        self._send(728, b"")
        r728 = Reader(expect(self.sock, 728))
        self.assertGreater(r728.i32(), 0)

        self._send(727, struct.pack(">i", 1))
        r727 = Reader(expect(self.sock, 727))
        self.assertGreater(r727.u8(), 0)

        self._send(173, b"")
        r173 = Reader(expect(self.sock, 173))
        # 商城一级菜单按原服 8 项：装备材料道具(二级)/坐骑时装/其他道具/
        # 道具装备(二级)/礼金商店/积分商店/充值中心/绑定元宝商店。
        lv1 = r173.u8()
        self.assertEqual(lv1, len(activity.SHOP_MENU))
        leaves = set()
        children = set()
        for _ in range(lv1):
            name = r173.string()
            self.assertTrue(name)
            next_flag = r173.u8()
            menu_id = r173.i32()
            n2 = r173.u8()
            if next_flag == 0xFF:
                leaves.add(menu_id)
            else:
                self.assertEqual(next_flag, 0)
            for _ in range(n2):
                r173.string()
                children.add(r173.i32())
        self.assertEqual(leaves, {24, 25, 2, 26, 5, 50})
        self.assertEqual(children, {20, 22, 23, 3, 7})
        self.assertEqual(int(r173.string()), 0)
        self.assertEqual(r173.remaining(), 0)

        self._send(43, Writer().u8(15).u8(1).i32(100001).data())
        r43 = Reader(expect(self.sock, 43))
        self.assertEqual(r43.u8(), 0)

        self._send(498, struct.pack(">i", 0))
        r498 = Reader(expect(self.sock, 498))
        r498.string()
        # cmdType=3 + functionType=3 才会显示 alert 文本（小柔不再返回空）
        self.assertEqual(r498.i32(), 3)
        self.assertEqual(r498.i32(), 3)
        r498.i32()  # questId：无可接任务时为 0，否则为下一条引导任务
        self.assertEqual(r498.remaining(), 0)

    # 商城：菜单非空 → 拉商品列表 → 购买扣银两并入包
    def test_bug2b_shop_menu_list_and_buy(self):
        self._send(173, b"")
        r = Reader(expect(self.sock, 173))
        lv1 = r.u8()
        self.assertGreater(lv1, 0)
        menu_id = 2          # 礼金商店
        for _ in range(lv1):
            name = r.string()
            next_flag = r.u8()
            gid = r.i32()
            n2 = r.u8()
            if name == "礼金商店":
                menu_id = gid
                self.assertEqual(next_flag, 0xFF)
            for _ in range(n2):
                r.string()
                r.i32()
        r.string()  # Channel_ID
        self.assertEqual(r.remaining(), 0)
        # 客户端 MenuLv1Id 是 byte[]：礼金商店在原服就是 2 号菜单，174 原样回传。
        self.assertEqual(menu_id, 2)

        # 新角色初始礼金 300（DEFAULT_ROLE_LIJIN），够买一件 100 礼金的商品。
        self._send(174, struct.pack(">i", menu_id) + b"\x00")
        r = Reader(expect(self.sock, 174))
        self.assertEqual(r.u8(), 0)          # SPECIAL_SHOP
        self.assertEqual(r.i32(), 2)         # PayGoodsMenuId（菜单 id，不是商品 id）
        r.u8()                               # bagType
        self.assertGreaterEqual(r.u8(), 1)   # shopPageMax 必须 >=1
        count = r.u8()
        self.assertEqual(count, len(activity.SHOP_MENU_ITEMS[2]))
        self.assertEqual(count, 38)
        first = None
        for idx in range(count):
            gid = r.i32()
            icon = r.i16()
            self.assertGreater(icon, 0)
            r.u8()                           # goods type
            name = r.string()
            r.u8()                           # limit level
            self.assertEqual(r.u8(), 1)      # numDisc
            self.assertEqual(r.i8(), 1)      # 礼金
            price = r.i32()
            self.assertEqual(r.string(), "礼金")
            r.i16()
            money = r.i64()
            r.u8()
            self.assertEqual(r.i16(), 1)
            if idx == 0:
                first = (gid, name, price, money)
        self.assertEqual(first[0], 900451)
        self.assertEqual(first[1], "黑玉断续膏（1级）")
        self.assertEqual(first[2], 100)
        money_before = first[3]
        self.assertEqual(money_before, 300)
        self.assertEqual(r.remaining(), 0)

        # 客户端 sendPayForGoodsPayMessage(count, goodsId, menuId)
        self._send(175, struct.pack(">iii", 1, 900451, menu_id))
        # 礼金扣款先推 Cmd 282（i32 新余额 + i16 变化量）刷新 HUD
        r282 = Reader(expect(self.sock, 282))
        self.assertEqual(r282.i32(), money_before - 100)
        self.assertEqual(r282.u16(), (-100) & 0xFFFF)
        r = Reader(expect(self.sock, 175))
        msg = r.string()
        self.assertIn("黑玉断续膏", msg)
        self.assertEqual(r.u8(), 1)
        self.assertEqual(r.u8(), 1)
        self.assertEqual(r.i8(), 1)          # 礼金
        self.assertEqual(r.i64(), money_before - 100)
        self.assertEqual(r.string(), "礼金")
        r.i16()
        self.assertEqual(r.u8(), 0)
        magic = r.i32()
        self.assertEqual(magic, 0x42594231)
        self.assertEqual(r.u8(), 1)
        r.i64()
        r.i64()
        self.assertEqual(r.u8(), 0)
        self.assertEqual(r.remaining(), 0)

        # 购买后必须下发 Cmd 68，客户端才知道新物品落在哪个格子
        r68 = Reader(expect(self.sock, 68))
        self.assertGreaterEqual(r68.u8(), 1)
        role = self.store.role(self.role_id)
        self.assertEqual(int(role["lijin"]), money_before - 100)
        self.assertEqual(int(role["money"]), 0)   # 礼金消费不动银两

    # Bug 3: 建角模板、进服、自机 132 均携带完整衣裤鞋与真正的发型/人脸图集
    def test_bug3_character_model_slots_valid(self):
        # 校验全部发型/脸型/默认套装都在白名单且不是旧的错误宠物图集 (3067/3179)
        bad_ids = {3067, 3103, 3179, 3181, 3182, 3183, 3184, 3194}
        all_looks = [
            img for grp in (HAIR_MALE, HAIR_FEMALE, FACE_MALE, FACE_FEMALE)
            for _did, img, _name in grp
        ]
        self.assertFalse(bad_ids.intersection(all_looks))
        self.assertEqual(asset_check.verify({}), [])

        r = Reader(create_template_payload())
        self.assertEqual(r.u8(), 1)
        jobs = r.u8()
        for job in range(jobs):
            self.assertEqual(r.u8(), 1)
            for sex in (0, 1):
                r.i16()
                r.u8()
                n = r.u8()
                self.assertEqual(n, 12)
                imgs = [r.i16() for _ in range(n)]
                # 头(0)、胸(1)、腿(2)、脚(3)、武器(4)、脸(11) 全为有效图集 ID
                for slot in (0, 1, 2, 3, 4, 11):
                    self.assertGreater(imgs[slot], 0, f"job={job} sex={sex} slot={slot} 为空")
                self.assertEqual((imgs[1], imgs[2], imgs[3]), BODY_OUTFITS[job * 2 + sex][:3])

        # 进服和自机 132 也带衣裤鞋
        role = fake_role(job=5, sex=1, hair_id=3003, face_id=4003)
        self.assertGreater(len(join_game_payload(role)), 50)
        self.assertGreater(len(sprite_view_self_payload(role, 440, 420)), 50)

    # Bug 4: Cmd 11 资源更新必须回 Cmd 11（非 12），跨图传送 Cmd 45 -> 32 -> 10 正常完成
    def test_bug4_update_res_replies_cmd_11_and_transfer_succeeds(self):
        # 模拟真机进场发 Cmd 11 请求缺失资源 (obj, 0)
        self._send(11, bytes.fromhex("000001010000"))
        res_payload = expect(self.sock, 11)
        r = Reader(res_payload)
        self.assertEqual(r.u8(), 1)
        self.assertEqual(r.u8(), 1)
        self.assertEqual(r.i16(), 0)
        self.assertEqual(r.i32(), 0)
        self.assertEqual(r.i16(), 0)

        # 模拟踩 1001 area 0 传送到 1002 鹤渡镇
        self._send(45, b"\x00")
        p32 = expect(self.sock, 32)
        r32 = Reader(p32)
        self.assertEqual(r32.u8(), 1)
        self.assertEqual(r32.i16(), 1002)
        self.assertEqual(r32.string(), "鹤渡镇")

        # 目标场景 1002 是城镇（map_type=2），只刷 4 个 NPC，不刷怪；
        # 全部落点必须仍在 1002.scn 可行走区域内。
        self._send(10, b"")
        expect(self.sock, 10)
        expect(self.sock, 132)
        sprites_1002 = [_npc_pos(expect(self.sock, 132)) for _ in range(NPC_1002_CNT)]
        for sid, x, y, _ in sprites_1002:
            self.assertTrue(
                self.scenes.is_walkable(1002, x, y, margin=0),
                f"1002 实体 {sid} 坐标 ({x}, {y}) 不可行走",
            )


class TestRound2Interactions(unittest.TestCase):
    """第二轮修复回归：NPC/野怪建模、野怪AI移动反击、多任务链、商店、地图导航、聊天与新手引导。"""

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh_r2.db"))
        self.uid = self.store.login_or_create("r2user", "pw")
        self.scenes = SceneIndex(
            SCN_DIR,
            {"1001": "新手村", "1002": "鹤渡镇", "1003": "五毒山", "1004": "襄阳城"},
            os.path.join(REPO, "server", "config", "scenes.json"),
        )
        self.game = RunningGame(
            self.store,
            self.scenes,
            {"respawn_seconds": 600, "monster_ai": False, "scene_extras": True},
        )
        self.sock = self.game.connect()
        self._login_and_enter()

    def tearDown(self):
        try:
            self.sock.close()
        finally:
            self.game.close()
            self.store.close()
            self.tmp.cleanup()

    def _send(self, cmd: int, payload: bytes = b"") -> None:
        self.sock.sendall(game_frame(cmd, payload))

    def _login_and_enter(self) -> None:
        self._send(
            277,
            struct.pack(">h", 0)
            + bytes([1, 9, 0, 64])
            + sstr("0001")
            + struct.pack(">i", self.uid)
            + sstr("pw"),
        )
        expect(self.sock, 277)
        self._send(
            16,
            sstr("江湖新秀")
            + bytes([0, 0])
            + struct.pack(">h", 3001)
            + struct.pack(">h", 4001),
        )
        p16 = expect(self.sock, 16)
        self.role_id = struct.unpack_from(">i", p16, 1)[0]
        self.store.update_vitals(self.role_id, money=500, hp=60, mp=30)
        self._send(
            6,
            bytes([1, 9, 0, 61])
            + sstr("0001")
            + struct.pack(">i", self.uid)
            + sstr("pw")
            + struct.pack(">i", self.role_id),
        )
        for cmd in JOIN_PUSHES:
            expect(self.sock, cmd)
        self._send(10, b"")
        expect(self.sock, 10)
        expect(self.sock, 132)  # self
        self.sprites = [expect(self.sock, 132) for _ in range(SCENE_1001_TOTAL)]
        # scene_extras=True 额外推送：Cmd 9 (本场景NPC导航表) + 2×Cmd 160 (欢迎与操作提示) + Cmd 495 (小柔新手引导)
        self.lead_list = expect(self.sock, 9)
        self.welcome_sys = expect(self.sock, 160)
        self.welcome_area = expect(self.sock, 160)
        self.star_add = expect(self.sock, 495)

    def test_models_flags_guide_and_npc_lead_list(self):
        # 1. 资源白名单零问题
        self.assertEqual(asset_check.verify({}), [])
        # 2. NPC 与野怪 objId 与速度正确
        from zjh.npc_conf import CONF as NPC_CONF
        from game.world.models import MONSTER_OBJ_IDS
        # 原服 1001 试炼野外 6 个 Q 版纸娃娃 NPC（碧桃 1031 + 师姐/师妹/师兄/申婆婆 1007），
        # 顺序按原服下发：世隐/冰/宓/泉乐/申婆婆/碧桃。
        self.assertEqual([e[3] for e in NPC_CONF.npcs[:4]], [1007, 1007, 1007, 1007])
        by_name = {e[2]: e[3] for e in NPC_CONF.npcs}
        self.assertEqual(by_name["碧桃"], 1031)
        self.assertEqual(list(MONSTER_OBJ_IDS), [24917, 25026, 25000, 24915])
        # 3. Cmd 9 本场景 NPC 列表含本场景全部配置 NPC
        r9 = Reader(self.lead_list)
        self.assertEqual(r9.u8(), 0)
        self.assertEqual(r9.u8(), NPC_1001_CNT)
        names = []
        for _ in range(NPC_1001_CNT):
            r9.i32()
            names.append(r9.string())
            r9.i16(); r9.i16()
            fc = r9.u8()
            for _ in range(fc):
                r9.u8()
            r9.u8()
        self.assertEqual(names[:4], ["世隐师兄", "冰师妹", "宓师姐", "泉乐师兄"])
        self.assertEqual(r9.remaining(), 0)
        # 4. Cmd 495 小柔引导包含 functionType=3 与 questId=100001
        r495 = Reader(self.star_add)
        self.assertEqual(r495.i32(), 900001)
        self.assertEqual(r495.i32(), 1001)
        self.assertEqual(r495.i32(), 3)
        r495.u8()
        self.assertEqual(r495.string(), "新手引导")
        self.assertIn("泉乐师兄", r495.string())
        # 第 8 项：引导气泡改为有限时长，避免长驻遮挡右上功能键
        self.assertEqual(r495.i16(), 60)
        self.assertEqual(r495.i32(), 3)
        self.assertEqual(r495.i32(), 100001)
        self.assertEqual(r495.remaining(), 0)
        # 5. Cmd 498 点击小柔返回当前引导与 questId=100001
        self._send(498, struct.pack(">i", 900001))
        r498 = Reader(expect(self.sock, 498))
        self.assertIn("初入江湖", r498.string())
        self.assertEqual(r498.i32(), 3)
        self.assertEqual(r498.i32(), 3)
        self.assertEqual(r498.i32(), 100001)
        self.assertEqual(r498.remaining(), 0)

    def test_npc_roles_mainline_offers_and_doctor_heal(self):
        # 1. MainlineTaskList (Cmd 118 byte 79) 返回主线 100001 + 支线 100101
        self._send(118, struct.pack(">i", 7) + bytes([79]))
        r118 = Reader(expect(self.sock, 118))
        self.assertEqual(r118.u8(), 0x83)
        self.assertEqual(r118.i32(), 7)
        self.assertEqual(r118.i32(), self.role_id)
        cnt = r118.u16()
        offers = []
        for _ in range(cnt):
            qtype = r118.u8()
            qid = r118.i32()
            r118.u16()
            qname = r118.string()
            npc = r118.string()
            offers.append((qtype, qid, qname, npc))
        self.assertEqual(r118.remaining(), 0)
        self.assertIn((0, 100001, "初入江湖", "泉乐师兄"), offers)
        self.assertIn((1, 100101, "悬壶除害", "小医仙"), offers)

        # 2. 冰师妹（index 1）Cmd 120 不给主线任务，提供 fid=7 交谈
        shop_npc_id = 900000 + 1001 * 10 + 1
        self._send(120, struct.pack(">i", shop_npc_id))
        r120 = Reader(expect(self.sock, 120))
        r120.string()
        for idx in range(5):
            n = r120.u8()
            self.assertEqual(n, 0, f"冰师妹不应有任务槽 {idx}")
        fcnt = r120.u16()
        funcs = [(r120.u8(), r120.i16(), r120.string()) for _ in range(fcnt)]
        self.assertEqual(funcs[0][1], 7)

        # 3. 接取 100001 后触发 Cmd 119 实时刷新 NPC 头顶标志
        self._send(122, struct.pack(">i", 100001))
        self.assertEqual(expect(self.sock, 122)[0], 0)
        r119 = Reader(expect(self.sock, 119))
        self.assertEqual(r119.u8(), NPC_1001_CNT)

    def test_npc_shop_buy_use_and_sell(self):
        # 原服 1001 只有对话/武学 NPC，没有商店；襄阳城 1004 王铁匠（index 22，
        # flags 9/38/39）才是商店，商店流程改在 1004 验证。
        self._send(8, bytes([3]) + struct.pack(">h", 1004))
        r8 = Reader(expect(self.sock, 8))
        self.assertEqual((r8.u8(), r8.u8()), (0, 3))
        expect(self.sock, 32)
        self._send(10, b"")
        expect(self.sock, 10)
        expect(self.sock, 132)  # self
        for _ in range(NPC_1004_CNT):
            expect(self.sock, 132, skip=(9, 160, 495, 125))
        yao_npc_id = 900000 + 1004 * 10 + 22
        # Cmd 75 拉取商品列表
        self._send(75, struct.pack(">i", yao_npc_id) + b"\x00")
        r75 = Reader(expect(self.sock, 75, skip=(9, 160, 495)))
        self.assertEqual(r75.u8(), 0)
        r75.u8()
        self.assertEqual(r75.u8(), 1)
        self.assertEqual(r75.i32(), 500)
        r75.u8()
        from game.handlers import quest_npc
        goods = quest_npc._EQUIP_ALL + (100001, 100002, 100003, 100019)
        self.assertEqual(r75.u8(), len(goods))

        # Cmd 74 购买 2 个 100002 补气散（单价 50，共 100）
        self._send(
            74,
            struct.pack(">i", yao_npc_id)
            + bytes([0, 1, 1])
            + struct.pack(">ih", 100002, 2),
        )
        r74 = Reader(expect(self.sock, 74))
        self.assertEqual((r74.u8(), r74.u8()), (1, 0))
        self.assertEqual(r74.i64(), 400)
        expect(self.sock, 68)
        self.assertEqual(int(self.store.role(self.role_id)["money"]), 400)

        # Cmd 131 使用补气散恢复 HP 和 MP
        self.store.update_vitals(self.role_id, hp=50, mp=20)
        slot = self.store.bag_entries(self.role_id, 1)[0][0]
        self._send(131, bytes([slot]) + struct.pack(">Hh", 100002 & 0xFFFF, 0))
        expect(self.sock, 131)
        expect(self.sock, 140)
        role = self.store.role(self.role_id)
        self.assertGreater(int(role["hp"]), 50)
        self.assertGreater(int(role["mp"]), 20)

        # Cmd 76 询价(-1) + 出售(1)
        self._send(76, bytes([0xFF, 1, 1, slot]))
        r76q = Reader(expect(self.sock, 76))
        self.assertEqual((r76q.u8(), r76q.u8()), (1, 0xFF))
        self.assertGreater(r76q.i64(), 0)
        self._send(76, bytes([1, 1, 1, slot]))
        r76s = Reader(expect(self.sock, 76))
        self.assertEqual((r76s.u8(), r76s.u8()), (1, 1))
        self.assertGreater(r76s.i64(), 400)
        self.assertEqual(self.store.bag_entries(self.role_id, 1), [])

    def test_map_lead_chat_and_menus(self):
        # Cmd 504 任务快捷寻路 -> 返回泉乐师兄（原服 100001 的任务 NPC）
        self._send(504, struct.pack(">i", 100001))
        r504 = Reader(expect(self.sock, 504))
        self.assertEqual(r504.u8(), 1)
        sid = r504.i32()
        self.assertEqual(r504.string(), "泉乐师兄")

        # Cmd 8 场景内 NPC 寻路 -> 回 8 确认 + Cmd 549 A* 路径
        self._send(8, bytes([0]) + struct.pack(">i", sid) + b"\x00")
        r8 = Reader(expect(self.sock, 8))
        self.assertEqual((r8.u8(), r8.u8(), r8.string()), (0, 0, ""))
        self.assertEqual(r8.remaining(), 0)
        r549 = Reader(expect(self.sock, 549))
        self.assertEqual(r549.i32(), 1001)
        n_pts = r549.i16()
        self.assertGreater(n_pts, 0)
        for _ in range(n_pts):
            self.assertGreaterEqual(r549.i32(), 0)
            self.assertGreaterEqual(r549.i32(), 0)
        self.assertEqual(r549.remaining(), 0)

        # Cmd 8 mode=9（任务列表点「前往」）：u8 9 + i32 questId + i32 npcId
        self._send(8, bytes([9]) + struct.pack(">i", 100001) + struct.pack(">i", sid))
        r8q = Reader(expect(self.sock, 8))
        self.assertEqual((r8q.u8(), r8q.u8(), r8q.string()), (0, 9, ""))
        r549b = Reader(expect(self.sock, 549))
        self.assertEqual(r549b.i32(), 1001)
        self.assertGreater(r549b.i16(), 0)

        # Cmd 8 mode=3 世界地图传送至 1002
        self._send(8, bytes([3]) + struct.pack(">h", 1002))
        r8w = Reader(expect(self.sock, 8))
        self.assertEqual((r8w.u8(), r8w.u8(), r8w.string()), (0, 3, ""))
        r32 = Reader(expect(self.sock, 32))
        self.assertEqual(r32.u8(), 1)
        self.assertEqual(r32.i16(), 1002)

        # Cmd 160 聊天广播 + /heal 指令
        self._send(160, bytes([5]) + struct.pack(">i", self.role_id) + sstr("大侠好"))
        r160 = Reader(expect(self.sock, 160))
        self.assertEqual(r160.u8(), 5)
        r160.u8()
        self.assertEqual(r160.i32(), self.role_id)
        r160.u8()
        self.assertEqual(r160.string(), "江湖新秀")
        self.assertEqual(r160.string(), "大侠好")

        self.store.update_vitals(self.role_id, hp=10, mp=5)
        self._send(160, bytes([5]) + struct.pack(">i", self.role_id) + sstr("/heal"))
        expect(self.sock, 140)
        expect(self.sock, 160)
        self.assertEqual(
            int(self.store.role(self.role_id)["hp"]),
            int(self.store.role(self.role_id)["max_hp"]),
        )

        # 菜单防转圈：Cmd 362 / 46 / 297 / 274
        self._send(362, b"")
        self.assertEqual(expect(self.sock, 362), b"\x00")
        self._send(46, b"\x00")
        self.assertEqual(expect(self.sock, 46), b"\x00\x01")
        self._send(297, b"")
        self.assertEqual(expect(self.sock, 297)[0], 2)
        self._send(274, b"")
        self.assertGreaterEqual(expect(self.sock, 274)[0], 2)

    def test_monster_ai_patrol_chase_counterattack_and_leash(self):
        from game.world.models import MonsterManager
        now = [100.0]
        mgr = MonsterManager(respawn_seconds=5.0, clock=lambda: now[0])
        mons = mgr.ensure_scene(1001, 400, 400, scenes=self.scenes)
        m = mons[0]
        self.assertGreater(m.speed, 0)
        self.assertGreater(m.attack, 0)

        # 1. 巡逻移动
        now[0] += 10.0
        evs = mgr.step_ai({1001: {1: (400, 400)}}, self.scenes)
        move_evs = [e for e in evs if e["kind"] == "move"]
        self.assertTrue(len(move_evs) >= 1, "野怪应触发巡逻移动")

        # 2. 受到攻击后进入仇恨，近距离触发反击
        mgr.damage(m.sprite_id, 10)
        mgr.set_aggro(m.sprite_id, 1)
        now[0] += 1.5
        evs2 = mgr.step_ai({1001: {1: (m.x + 30, m.y)}}, self.scenes)
        atk_evs = [e for e in evs2 if e["kind"] == "attack" and e["monster"].sprite_id == m.sprite_id]
        self.assertEqual(len(atk_evs), 1, "仇恨野怪在攻击范围内应反击")

        # 3. 玩家远离后脱战回满血
        now[0] += 2.0
        mgr.step_ai({1001: {1: (m.x + 500, m.y + 500)}}, self.scenes)
        self.assertIsNone(m.aggro_role_id)
        healed = False
        for _ in range(40):
            now[0] += 1.0
            evs3 = mgr.step_ai({1001: {1: (m.x + 500, m.y + 500)}}, self.scenes)
            if any(e["kind"] == "heal" for e in evs3):
                healed = True
                break
        self.assertTrue(healed)
        self.assertEqual(m.hp, m.max_hp)


class TestRound47ThreatAndAnim(unittest.TestCase):
    def test_dir_between_horizontal(self):
        from game.world.models import MonsterManager
        d = MonsterManager._dir_between
        self.assertEqual(d(100, 100, 200, 100), 1)   # right
        self.assertEqual(d(200, 100, 100, 100), 3)   # left
        self.assertEqual(d(100, 100, 100, 200), 2)   # down
        self.assertEqual(d(100, 200, 100, 100), 0)   # up

    def test_highest_threat_wins_target(self):
        from game.world.models import MonsterManager
        now = [100.0]
        mgr = MonsterManager(respawn_seconds=5.0, clock=lambda: now[0])
        mgr.ensure_scene(1001, 400, 400)
        m = mgr.scene(1001)[0]
        m.aggro_range = 0
        mgr.set_aggro(m.sprite_id, 1)
        mgr.add_threat(m.sprite_id, 1, 30)
        mgr.add_threat(m.sprite_id, 2, 120)
        now[0] += 1.0
        # 站位放在停止距离（36px）以内，保证本 tick 不先走位、直接出刀。
        evs = mgr.step_ai({1001: {1: (m.x + 30, m.y), 2: (m.x - 30, m.y)}}, None)
        atk = [e for e in evs if e["kind"] == "attack"]
        self.assertTrue(atk, "aggroed monster should attack")
        self.assertEqual(atk[0]["role_id"], 2, "highest threat must win")

    def test_reward_without_exp_bit(self):
        from game.world.combat_engine import reward_payload
        p = reward_payload(money=1234)
        self.assertEqual(p[0] & 4, 0, "exp bit must stay off (no 0-exp popup)")
        self.assertEqual(p[0] & 1, 1)



class TestRound48AggroIsolation(unittest.TestCase):
    """仇恨只属于真正造成过伤害的玩家；复活保护期只免伤不脱战。"""

    def _mgr(self, now):
        from game.world.models import MonsterManager
        mgr = MonsterManager(respawn_seconds=5.0, clock=lambda: now[0])
        mgr.ensure_scene(1001, 400, 400)
        m = mgr.scene(1001)[0]
        m.aggro_range = 0
        return mgr, m

    def test_bystander_without_threat_cannot_steal_aggro(self):
        now = [100.0]
        mgr, m = self._mgr(now)
        mgr.set_aggro(m.sprite_id, 1)
        mgr.add_threat(m.sprite_id, 1, 30.0)
        now[0] += 1.0
        # 玩家 2 站得更近但没打过怪，不能接管仇恨
        evs = mgr.step_ai(
            {1001: {1: (m.x + 30, m.y), 2: (m.x + 20, m.y)}}, None
        )
        self.assertEqual(m.aggro_role_id, 1)
        atk = [e for e in evs if e["kind"] == "attack"]
        self.assertTrue(atk)
        self.assertEqual(atk[0]["role_id"], 1)

    def test_protected_player_keeps_aggro_without_being_hit(self):
        now = [100.0]
        mgr, m = self._mgr(now)
        mgr.set_aggro(m.sprite_id, 1)
        mgr.add_threat(m.sprite_id, 1, 30.0)
        now[0] += 1.0
        evs = mgr.step_ai({1001: {1: (m.x + 30, m.y)}}, None, {1})
        self.assertEqual(m.aggro_role_id, 1, "保护期内不应脱战回血")
        self.assertFalse([e for e in evs if e["kind"] == "attack"])
        self.assertEqual(m.hp, m.max_hp)

    def test_repeated_player_hits_do_not_shorten_monster_cooldown(self):
        now = [100.0]
        mgr, m = self._mgr(now)
        mgr.set_aggro(m.sprite_id, 1)
        now[0] += 2.0
        evs = mgr.step_ai({1001: {1: (m.x + 30, m.y)}}, None)
        self.assertTrue([e for e in evs if e["kind"] == "attack"])
        cd = m.next_attack_at
        # 玩家在冷却内继续出手：冷却必须保持不变
        mgr.set_aggro(m.sprite_id, 1)
        self.assertEqual(m.next_attack_at, cd)
        self.assertGreaterEqual(m.next_attack_at - now[0], 1.7)


class TestRound49AggroResetReturnHome(unittest.TestCase):
    """仇恨被清掉后怪要走回出生点回血，不能瞬移，也不能长期残血。"""

    def test_cleared_aggro_walks_home_and_heals(self):
        from game.world.models import MonsterManager

        now = [100.0]
        mgr = MonsterManager(respawn_seconds=5.0, clock=lambda: now[0])
        mgr.ensure_scene(1001, 400, 400)
        m = mgr.scene(1001)[0]
        m.aggro_range = 0
        # 把怪拉到离出生点 200px 的位置并打掉一半血
        m.x, m.y = m.home_x + 200, m.home_y
        m.hp = m.max_hp // 2
        mgr.set_aggro(m.sprite_id, 1)
        mgr.clear_aggro_for(1)

        # 远处有一个活人，保证场景会进入 step_ai；他不在仇恨范围内
        players = {1001: {2: (m.home_x + 900, m.home_y + 900)}}
        max_step = 0.0
        healed = False
        for _ in range(40):
            now[0] += 1.0
            prev_x, prev_y = m.x, m.y
            evs = mgr.step_ai(players, None)
            max_step = max(max_step, abs(m.x - prev_x) + abs(m.y - prev_y))
            if any(ev["kind"] == "heal" for ev in evs):
                healed = True
            if healed:
                break

        self.assertLessEqual(max_step, 60.0, "回程必须分步走，不能一步瞬移")
        self.assertTrue(healed, "回到出生点后必须回满血")
        self.assertEqual(m.hp, m.max_hp)
        self.assertLessEqual(abs(m.x - m.home_x) + abs(m.y - m.home_y), 2)


class TestRound50OfflineSceneReturnHome(unittest.TestCase):
    """玩家全部离开场景后，怪也要走回出生点并回满血。"""

    def test_empty_scene_walks_home_and_heals(self):
        from game.world.models import MonsterManager

        now = [100.0]
        mgr = MonsterManager(respawn_seconds=5.0, clock=lambda: now[0])
        mgr.ensure_scene(1001, 400, 400)
        m = mgr.scene(1001)[0]
        m.aggro_range = 0
        m.x, m.y = m.home_x + 200, m.home_y
        m.hp = m.max_hp // 2
        mgr.set_aggro(m.sprite_id, 1)
        mgr.clear_aggro_for(1)

        healed = False
        for _ in range(40):
            now[0] += 1.0
            evs = mgr.step_ai({}, None)  # 场景里一个玩家都没有
            if any(ev["kind"] == "heal" for ev in evs):
                healed = True
                break

        self.assertTrue(healed, "无人场景也要回位并回满血")
        self.assertEqual(m.hp, m.max_hp)
        self.assertLessEqual(abs(m.x - m.home_x) + abs(m.y - m.home_y), 2)

    def test_aggro_target_left_scene_does_not_teleport(self):
        from game.world.models import MonsterManager

        now = [100.0]
        mgr = MonsterManager(respawn_seconds=5.0, clock=lambda: now[0])
        mgr.ensure_scene(1001, 400, 400)
        m = mgr.scene(1001)[0]
        m.aggro_range = 0
        m.x, m.y = m.home_x + 200, m.home_y
        m.hp = m.max_hp // 2
        mgr.set_aggro(m.sprite_id, 1)  # 目标玩家还带着仇恨
        before = (m.x, m.y)

        mgr.step_ai({}, None)  # 玩家已跨图/下线，场景里没有他
        self.assertEqual((m.x, m.y), before, "清仇恨当帧不能把怪瞬移回出生点")
        self.assertIsNone(m.aggro_role_id)

        healed = False
        for _ in range(40):
            now[0] += 1.0
            evs = mgr.step_ai({}, None)
            if any(ev["kind"] == "heal" for ev in evs):
                healed = True
                break

        self.assertTrue(healed)
        self.assertLessEqual(abs(m.x - m.home_x) + abs(m.y - m.home_y), 2)


class TestDeadLoginRelive(unittest.TestCase):
    """死亡状态下线后重新登录：必须自动回城满血，否则客户端卡「初始化场景 100%」."""

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "zjh_dead.db"))
        self.uid = self.store.login_or_create("deadlogin", "pw")
        self.scenes = SceneIndex(SCN_DIR, {"1001": "新手村", "1002": "鹤渡镇"})
        self.game = RunningGame(self.store, self.scenes, {"respawn_seconds": 600})
        self.sock = self.game.connect()
        self._login()
        self.role_id = self._create_role()
        self._join()

    def tearDown(self):
        try:
            self.sock.close()
        finally:
            self.game.close()
            self.store.close()
            self.tmp.cleanup()

    def _send(self, cmd: int, payload: bytes = b"") -> None:
        self.sock.sendall(game_frame(cmd, payload))

    def _login(self) -> None:
        self._send(
            277,
            struct.pack(">h", 0)
            + bytes([1, 9, 0, 64])
            + sstr("0001")
            + struct.pack(">i", self.uid)
            + sstr("pw"),
        )
        self.assertEqual(expect(self.sock, 277), b"\x01\x00\x00")

    def _create_role(self) -> int:
        self._send(
            16,
            sstr("死亡登录") + bytes([0, 1])
            + struct.pack(">h", 3003) + struct.pack(">h", 4003),
        )
        payload = expect(self.sock, 16)
        self.assertEqual(payload[0], 1)
        return struct.unpack_from(">i", payload, 1)[0]

    def _join(self) -> None:
        self._send(
            6,
            bytes([1, 9, 0, 61])
            + sstr("0001")
            + struct.pack(">i", self.uid)
            + sstr("pw")
            + struct.pack(">i", self.role_id),
        )
        for want in JOIN_PUSHES:
            expect(self.sock, want)

    def test_dead_role_relives_at_town_on_next_login(self):
        # 模拟死亡：hp=0、位置留在死亡地图（1005）
        self.store.update_vitals(self.role_id, hp=0)
        self.store.update_position(self.role_id, 330, 330, 1005)
        self.sock.close()

        self.sock = self.game.connect()
        self._login()
        self._join()

        role = self.store.role(self.role_id)
        self.assertEqual(role["hp"], role["max_hp"], "登录后没有满血复活")
        self.assertEqual(int(role["scene_id"]), 1001, "登录后没有回到新手村")


if __name__ == "__main__":
    unittest.main()
