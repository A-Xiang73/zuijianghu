"""无头 M0→M4 断言链：进程内起认证服 + 游戏服，不需要真机、不依赖外部进程。

用法：
    python tools/smoke_client.py            # 跑完整链路，失败退出码 1
    python tools/smoke_client.py -q         # 只打印最后一行汇总

覆盖：M0 认证（99/32/34/13/1/39）、M2 角色（277/20/18/16/22/217）、
M3 进场（6→7/609/441/2/27/33/28/29/30/31/44/125/32、10/132、39、133、45、32）、
M4 玩法（120/118/122/136/137/140/109/139/68/42/123、131、24 穿脱、38 丢弃、
73 闲聊、124 放弃任务）。
"""

from __future__ import annotations

import argparse
import os
import socket
import struct
import sys
import tempfile
import threading
import time

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(HERE)
SERVER_DIR = os.path.join(REPO, "server")
sys.path.insert(0, SERVER_DIR)
sys.path.insert(0, os.path.join(SERVER_DIR, "tests"))

from zjh import quests                                     # noqa: E402
from zjh.npc_conf import CONF as NPC_CONF                 # noqa: E402
from auth.server import AuthHandler, AuthServer         # noqa: E402
from game.server import GameHandler, GameServer         # noqa: E402
from zjh.inventory import (                                 # noqa: E402
    BAG_DRUG, BAG_MATERIAL, BAG_OUTFIT, make_item,
)
from core.buffer import Reader  # noqa: E402
from game.world.scene_manager import SceneIndex                           # noqa: E402
from game.world.models import SCENE_LIVE_SPAWNS                            # noqa: E402
from core.db import Store                                 # noqa: E402
from support import expect, game_frame, recv_frame, sstr     # noqa: E402

SCN_DIR = os.path.join(REPO, "work", "res", "resources", "data", "scn")
SCENES_JSON = os.path.join(SERVER_DIR, "config", "scenes.json")
JOIN_PUSHES = [7, 609, 441, 2, 27, 33, 28, 29, 30, 31, 44, 125, 32]
SCENE_NPCS = len(NPC_CONF.for_scene(1001) or NPC_CONF.npcs)
SCENE_NPCS_1002 = len(NPC_CONF.for_scene(1002) or ())
SCENE_MONSTERS = len(SCENE_LIVE_SPAWNS.get(1001, ())) or 4
SCENE_MONSTERS_1002 = len(SCENE_LIVE_SPAWNS.get(1002, ()))
QUEST_ID = quests.QUEST_ID


class Fail(AssertionError):
    pass


def check(cond, msg):
    if not cond:
        raise Fail(msg)


def auth_frame(cmd: int, payload: bytes = b"", ftype: int = 0) -> bytes:
    body = bytes([ftype]) + struct.pack(">H", cmd) + payload
    return b"\x24\x25" + struct.pack(">H", len(body)) + body


def expect_auth(s: socket.socket, cmd: int) -> bytes:
    body = recv_frame(s)
    check(body and body[0] == cmd, f"auth expected {cmd:#x}, got {body[:6].hex()}")
    return body[1:]


def split_sprite_view(payload: bytes) -> dict:
    """132 下行：(spriteId, canHit, hp, objId, name)。"""
    name_len = struct.unpack_from(">H", payload, 32)[0]
    name = payload[34:34 + name_len].decode("utf-8", "replace")
    base = 34 + name_len
    flag_cnt = payload[base + 1]
    obj_off = base + 2 + flag_cnt + 3
    return {
        "id": struct.unpack_from(">i", payload, 0)[0],
        "can_hit": payload[14],
        "hp": struct.unpack_from(">i", payload, 16)[0],
        "x": struct.unpack_from(">h", payload, 7)[0],
        "y": struct.unpack_from(">h", payload, 9)[0],
        "obj": struct.unpack_from(">h", payload, obj_off)[0],
        "name": name,
    }


def remove_frame(role_id: int, confirm: int, bag_type: int, slots: list[int]) -> bytes:
    return (struct.pack(">h", 1001) + struct.pack(">i", role_id)
            + bytes([confirm, bag_type, len(slots)]) + bytes(slots))


def login_payload(uid: int, password: str) -> bytes:
    return (struct.pack(">h", 0) + bytes([1, 9, 0, 64])
            + sstr("0001") + struct.pack(">i", uid) + sstr(password))


class Harness:
    """进程内起两套服务，持有连接与临时库。"""

    def __init__(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(os.path.join(self.tmp.name, "smoke.db"))
        self.scenes = SceneIndex(
            SCN_DIR, {"1001": "新手村", "1002": "鹤渡镇"}, SCENES_JSON
        )
        self.game = GameServer(("127.0.0.1", 0), GameHandler, {}, self.store, self.scenes)
        threading.Thread(target=self.game.serve_forever, daemon=True).start()
        game_port = self.game.server_address[1]
        cfg = {"game_host": f"127.0.0.1:{game_port}", "default_user": "smoke",
               "default_password": "smoke123"}
        self.auth = AuthServer(("127.0.0.1", 0), AuthHandler, cfg, self.store)
        threading.Thread(target=self.auth.serve_forever, daemon=True).start()
        self.auth_port = self.auth.server_address[1]
        self.game_port = game_port

    def connect_auth(self) -> socket.socket:
        s = socket.create_connection(("127.0.0.1", self.auth_port), timeout=8)
        s.settimeout(8)
        return s

    def connect_game(self) -> socket.socket:
        s = socket.create_connection(("127.0.0.1", self.game_port), timeout=8)
        s.settimeout(8)
        return s

    def teleport(self, role_id: int, x: int, y: int) -> None:
        """把角色挪到指定坐标（模拟客户端走近目标）。"""
        self.store.update_position(role_id, int(x), int(y))
        with self.game._handlers_lock:
            for hd in self.game._handlers:
                if getattr(hd, "role_id", None) == role_id:
                    hd.x, hd.y = int(x), int(y)

    def close(self):
        self.auth.shutdown()
        self.auth.server_close()
        self.game.shutdown()
        self.game.server_close()
        self.store.close()
        self.tmp.cleanup()


class Runner:
    def __init__(self, quiet: bool = False):
        self.quiet = quiet
        self.n = 0

    def step(self, name: str):
        self.n += 1
        if not self.quiet:
            print(f"[{self.n:02d}] {name} ... ok", flush=True)


def run(quiet: bool = False) -> int:
    for stream in (sys.stdout, sys.stderr):
        try:
            stream.reconfigure(encoding="utf-8", errors="replace")
        except (AttributeError, ValueError):
            pass
    h = Harness()
    r = Runner(quiet)
    if os.environ.get("ZJH_SMOKE_DEBUG"):
        import logging
        logging.basicConfig(level=logging.INFO,
                            format="%(levelname)s %(name)s %(message)s")
    stamp = int(time.time() * 1000) % 1000000
    user = f"smoke{stamp}"
    password = "smoke123"
    try:
        # ---------------- M0 认证 ----------------
        a = h.connect_auth()
        a.sendall(auth_frame(99, b"\x00"))

        a.sendall(auth_frame(32, b"\x00"))
        p = expect_auth(a, 0xE0)
        w = Reader(p)
        title, body, host = w.string(), w.string(), w.string()
        check(body.startswith(" "), "32 正文首字符必须是空格，否则客户端停在用户协议页")
        r.step(f"M0-32 公告 title={title!r} host={host}")

        a.sendall(auth_frame(34, b"\x00"))
        check(expect_auth(a, 0xDE) == b"\x00", "34 应回 0")
        r.step("M0-34 服务器控制标记")

        a.sendall(auth_frame(13, b""))
        p = expect_auth(a, 0xF3)
        w = Reader(p)
        check(w.u8() == 1, "13 应回成功位 1")
        check(bool(w.string()) and bool(w.string()), "13 应回默认账号/密码")
        r.step("M0-13 默认账号预填")

        a.sendall(auth_frame(
            1, bytes([2, 1, 9, 0, 61]) + sstr("0001") + sstr(user)
            + sstr(password) + sstr("") + b"\x00" + sstr("")))
        p = expect_auth(a, 0xFF)
        w = Reader(p)
        check(w.u8() == 1, "1 登录应回成功位 1")
        check(w.u8() == 0, "phoneBind 应为 0")
        uid = w.i32()
        check(uid > 0, "uid 应大于 0")
        check(w.i32() == 1, "服务器数量应为 1")
        check(w.i32() == 1, "serverId 应为 1")
        server_name = w.string()
        game_host = w.string()
        check(game_host == f"127.0.0.1:{h.game_port}", f"game_host 应为本进程游戏服，实为 {game_host!r}")
        check(w.u8() == 0 and w.u8() == 0, "state/flag 应为 0")
        check(w.string() == "", "extra 必须为空，否则客户端判定服务器不可选")

        a.sendall(auth_frame(23, b"\x00" * 8))
        p = expect_auth(a, 23)
        check(Reader(p).string() == "", "23 平台回执应回空串")
        a.close()
        r.step(f"M0-1 登录 uid={uid} server={server_name!r} host={game_host}")
        r.step("M0-23 平台回执")

        a2 = h.connect_auth()
        a2.sendall(auth_frame(
            39, bytes([2, 1, 9, 0, 61, 0, 0]) + sstr("0001") + sstr(user)
            + sstr(password)))
        p = expect_auth(a2, 0xD9)
        w = Reader(p)
        check(w.u8() == 1, "39 快速注册应回成功位 1")
        u2, pw2 = w.string(), w.string()
        check(u2 == user and pw2 == password, f"39 回显账号不一致: {u2!r}/{pw2!r}")
        check(w.u8() == 0, "39 服务器列表 phoneBind 应为 0")
        check(w.i32() > 0, "39 之后应带 uid")
        check(w.i32() == 1, "39 之后服务器数量应为 1")
        a2.close()
        r.step("M0-39 快速注册回显 + 服务器列表")

        # 错误密码：resultCode=0 + 中文 errAlert，客户端据此弹窗
        aw = h.connect_auth()
        aw.sendall(auth_frame(
            1, bytes([2, 1, 9, 0, 61]) + sstr("0001") + sstr(user)
            + sstr("wrong-pass") + sstr("") + b"\x00" + sstr("")))
        p = expect_auth(aw, 0xFF)
        w = Reader(p)
        code = w.u8()
        msg = w.string() if code == 0 else ""
        check(code == 0, f"错误密码 resultCode 应为 0，实为 {code}")
        check(msg == "账号或密码错误", f"错误密码文案不符: {msg!r}")
        aw.close()
        r.step(f"M0-1 错误密码 resultCode=0 msg={msg}")

        # cmd 2 普通注册（独立新账号）
        reg_user = f"reg{stamp}"
        a3 = h.connect_auth()
        a3.sendall(auth_frame(
            2, bytes([2, 1, 9, 0, 61, 0, 0]) + sstr("0001") + sstr(reg_user)
            + sstr(password) + sstr("") + sstr("") + b"\x00" + sstr("")))
        p = expect_auth(a3, 0xFE)
        w = Reader(p)
        check(w.u8() == 1, "2 注册应回成功位 1")
        check(w.u8() == 0, "2 注册 phoneBind 应为 0")
        reg_uid = w.i32()
        check(reg_uid > 0, "2 注册应回 uid")
        check(w.i32() == 1, "2 注册服务器数量应为 1")
        a3.close()
        r.step(f"M0-2 普通注册 uid={reg_uid}")

        # cmd 22 快速登录：b=1 后带 phoneBind/uid/serverId/host/roleId
        a4 = h.connect_auth()
        a4.sendall(auth_frame(
            22, bytes([2, 1, 9, 0, 61]) + sstr("0001") + sstr(reg_user)
            + sstr(password)))
        p = expect_auth(a4, 0xEA)
        w = Reader(p)
        check(w.u8() == 1, "22 快速登录应回 b=1")
        check(w.u8() == 0, "22 phoneBind 应为 0")
        check(w.i32() == reg_uid, "22 返回 uid 不一致")
        check(w.u8() == 1, "22 serverId 应为 1")
        check(w.string() == f"127.0.0.1:{h.game_port}", "22 游戏服地址不符")
        check(w.i32() == 0, "22 新账号 role_id 应为 0")
        a4.close()
        r.step("M0-22 快速登录")

        # ---------------- M2 角色 ----------------
        g = h.connect_game()
        g.sendall(game_frame(277, login_payload(uid, password)))
        check(expect(g, 277) == b"\x01\x00\x00", "277 应回 01 00 00")
        r.step("M2-277 登录校验")

        g.sendall(game_frame(20, b"\x01"))
        p = expect(g, 20)
        check((p[0], p[1]) == (1, 0), f"20(1) 应回 1/0，实为 {p[:2].hex()}")
        r.step("M2-20 空角色列表")

        g.sendall(game_frame(18, b""))
        p = expect(g, 18)
        check((p[0], p[1]) == (1, 6), f"18 应回 1/6，实为 {p[:2].hex()}")
        r.step("M2-18 建角模板 6 项")

        role_name = f"烟测{stamp % 10000}"
        g.sendall(game_frame(16, sstr(role_name) + bytes([0, 0])
                             + struct.pack(">h", 3001) + struct.pack(">h", 4001)))
        p = expect(g, 16)
        check(p[0] == 1, f"16 建角失败 code={p[0]}")
        role_id = struct.unpack_from(">i", p, 1)[0]
        r.step(f"M2-16 建角 roleId={role_id} name={role_name}")

        # 选服列表第二列角色数：建角后用同一账号重新登录应为 1
        a5 = h.connect_auth()
        a5.sendall(auth_frame(99, b"\x00"))
        a5.sendall(auth_frame(
            1, bytes([2, 1, 9, 0, 61]) + sstr("0001") + sstr(user)
            + sstr(password) + sstr("") + b"\x00" + sstr("")))
        w = Reader(expect_auth(a5, 0xFF))
        check(w.u8() == 1, "重新登录应成功")
        check(w.u8() == 0, "phoneBind 应为 0")
        check(w.i32() == uid, "重新登录 uid 不一致")
        check(w.i32() == 1, "服务器数量应为 1")
        check(w.i32() == 1, "serverId 应为 1")
        w.string()
        check(w.string() == f"127.0.0.1:{h.game_port}", "重新登录游戏服地址不符")
        check(w.u8() == 0, "state 应为 0")
        check(w.u8() == 1, f"roleCount 应为 1，实为 {w.data[w.pos-1]}")
        check(w.string() == "", "blockMsg 必须为空")
        a5.close()
        r.step("M1-1 服务器列表 roleCount=1")

        g.sendall(game_frame(16, sstr(role_name) + bytes([0, 0])
                             + struct.pack(">h", 3001) + struct.pack(">h", 4001)))
        check(expect(g, 16) == b"\x04", "16 重名应回 04")
        r.step("M2-16 重名拦截")

        g.sendall(game_frame(20, b"\x00"))
        p = expect(g, 20)
        check((p[0], p[1]) == (1, 1), f"20(0) 应回 1/1，实为 {p[:2].hex()}")
        check(struct.unpack_from(">i", p, 2)[0] == role_id, "20 角色列表 id 不一致")
        r.step("M2-20 角色列表 1 条")

        # 24 / 38 / 131 需要预置背包
        # 新手角色 grade=1，装备等级门槛（inventory.on_change_outfit）要求 item.level<=grade；
        # 这里按 items.json 新手布衣（300021，level=1）取同级，避免 1 级角色穿 3 级装备被拒。
        armor = make_item(BAG_OUTFIT, 300001, "布衣", 3001, level=1, max_hole=0,
                          holes=0, up_grade=0, stars=[], gear_score=12,
                          breakage=1, image=101)
        armor["equip_slot"] = 0
        h.store.bag_set(role_id, BAG_OUTFIT, 2, armor)
        h.store.bag_set(role_id, BAG_DRUG, 4,
                        make_item(BAG_DRUG, 100001, "金创药", 1001, num=3))
        # 建角会赠送轻功丹占 BAG_MATERIAL 的空槽；38 删除用例要求该包
        # 只剩夹具预置的兽皮，先清空赠送道具。
        for slot, _goods in h.store.bag_entries(role_id, BAG_MATERIAL):
            h.store.bag_delete(role_id, BAG_MATERIAL, slot)
        h.store.bag_set(role_id, BAG_MATERIAL, 1,
                        make_item(BAG_MATERIAL, 200001, "兽皮", 2001, num=2, flags=1))

        # ---------------- M3 进场 ----------------
        g.sendall(game_frame(6, bytes([1, 9, 0, 61]) + sstr("0001")
                             + struct.pack(">i", uid) + sstr(password)
                             + struct.pack(">i", role_id)))
        for want in JOIN_PUSHES:
            payload = expect(g, want)
            if want == 7:
                check(payload[0] == 0, f"6 进场失败 code={payload[0]}")
        r.step("M3-6 进场推送 " + "/".join(str(c) for c in JOIN_PUSHES))

        g.sendall(game_frame(10, b""))
        expect(g, 10)
        expect(g, 132)                                   # 自机
        views = [split_sprite_view(expect(g, 132))
                 for _ in range(SCENE_NPCS + SCENE_MONSTERS)]
        npcs = views[:SCENE_NPCS]
        monsters = views[SCENE_NPCS:]
        check(all(v["can_hit"] == 0 for v in npcs), "132 前段应为不可攻击 NPC")
        check(all(v["name"] for v in npcs), "132 NPC 名字不能为空")
        check(all(v["can_hit"] == 1 and v["hp"] > 0 for v in monsters),
              "132 后段应为可攻击怪物")
        check(all(v["name"] for v in monsters), "132 怪物名字不能为空")
        r.step(f"M3-10 场景 {SCENE_NPCS} NPC + {SCENE_MONSTERS} 怪")

        g.sendall(game_frame(39, b""))
        check(len(expect(g, 39)) > 20, "39 属性包过短")
        r.step("M3-39 角色属性")

        g.sendall(game_frame(133, bytes([0, 120, 140, 2 << 5])))
        for _ in range(100):
            role = h.store.role(role_id)
            if (role["map_x"], role["map_y"]) == (120, 140):
                break
            time.sleep(0.02)
        role = h.store.role(role_id)
        check((role["map_x"], role["map_y"]) == (120, 140), "133 坐标未落库")
        r.step("M3-133 移动落库 (120,140)")

        g.sendall(game_frame(45, b"\x00"))
        p = expect(g, 32)
        check(struct.unpack_from(">h", p, 1)[0] == 1002, "45 应从 1001 传到 1002")
        check(h.store.role(role_id)["scene_id"] == 1002, "45 地图未落库")
        g.sendall(game_frame(10, b""))
        expect(g, 10)
        expect(g, 132)
        # 1002 鹤渡镇外围有野怪（原服实测 63 只），先 NPC 后怪两段推送
        views2 = [split_sprite_view(expect(g, 132))
                  for _ in range(SCENE_NPCS_1002 + SCENE_MONSTERS_1002)]
        npcs2 = views2[:SCENE_NPCS_1002]
        mons2 = views2[SCENE_NPCS_1002:]
        check(all(v["can_hit"] == 0 for v in npcs2), "1002 前段应为不可攻击 NPC")
        check(all(v["can_hit"] == 1 and v["hp"] > 0 for v in mons2), "1002 后段应为野怪")
        check(len({v["obj"] for v in npcs2}) > 1, "1002 NPC 模型不应全部相同")
        r.step(f"M3-45 跨图 1001→1002 + 场景重推"
               f"（{SCENE_NPCS_1002} NPC + {SCENE_MONSTERS_1002} 怪）")

        g.sendall(game_frame(20, b"\x01"))
        p = expect(g, 20)
        name_len = struct.unpack_from(">H", p, 6)[0]
        map_name = p[8:8 + name_len].decode("utf-8")
        check(map_name == "鹤渡镇", f"20 地图名应为鹤渡镇，实为 {map_name!r}")
        r.step("M3-20 地图名 鹤渡镇")

        # ---------------- M4 玩法 ----------------
        npc_id = 900000 + 1001 * 10
        g.sendall(game_frame(120, struct.pack(">i", npc_id)))
        check(len(expect(g, 120)) > 4, "120 任务列表过短")
        g.sendall(game_frame(118, struct.pack(">i", QUEST_ID)))
        p = expect(g, 118)
        check(p[0] == 2, f"118 未接任务时应为可接(2)，实为 {p[0]}")
        r.step("M4-120/118 任务列表 + 可接详情")

        g.sendall(game_frame(122, struct.pack(">i", QUEST_ID)))
        check(expect(g, 122)[0] == 0, "122 接取失败")
        check(QUEST_ID in h.store.quests(role_id), "122 未落库")
        r.step("M4-122 接取任务落库")

        # 1002 鹤渡镇是城镇不刷怪，回 1001 碧桃山完成击杀任务
        g.sendall(game_frame(45, b"\x00"))
        p = expect(g, 32)
        check(struct.unpack_from(">h", p, 1)[0] == 1001, "45 应从 1002 传回 1001")
        g.sendall(game_frame(10, b""))
        expect(g, 10)
        expect(g, 132)
        views3 = [split_sprite_view(expect(g, 132))
                  for _ in range(SCENE_NPCS + SCENE_MONSTERS)]
        monsters = [v for v in views3 if v["can_hit"] == 1 and v["hp"] > 0]
        check(len(monsters) == SCENE_MONSTERS, f"1001 怪物数异常: {len(monsters)}")
        r.step("M3-45 回 1001 碧桃山（4 NPC + 4 怪）")

        total_exp = 0
        kills = 0
        attacks = 0
        for target in monsters[:3]:          # 任务要求 3 只，逐只打到死
            while target["hp"] > 0 and attacks < 120:
                attacks += 1
                # 服务端按权威坐标校验近战距离，先走到怪身边
                h.teleport(role_id, target["x"], target["y"] - 20)
                payload = (struct.pack(">i", target["id"]) + bytes([2])
                           + struct.pack(">hh", 0, 0) + bytes([1, 1, 2])
                           + struct.pack(">h", 1) + struct.pack(">hh", 0, 0) + b"\x00")
                g.sendall(game_frame(136, payload))
                check(len(expect(g, 137)) > 0, "137 空包")
                hpmp = expect(g, 140)
                target["hp"] = struct.unpack_from(">i", hpmp, 5)[0]
            check(target["hp"] <= 0, f"136 打了 {attacks} 次仍没打死")
            despawn = expect(g, 132)
            check(despawn[6] == 1, "死亡后应推 132 action=1 离场")
            expect(g, 140)                               # 自机血蓝
            total_exp = struct.unpack(">q", expect(g, 109))[0]
            expect(g, 139)
            expect(g, 68)
            expect(g, 42)
            kills += 1
        check(total_exp > 0, "击杀后经验应大于 0")
        r.step(f"M4-136 击杀 {kills} 只（共 {attacks} 刀）exp={total_exp}")

        role = h.store.role(role_id)
        if int(role["hp"]) >= int(role["max_hp"]):
            h.store.update_vitals(role_id, hp=max(1, int(role["max_hp"]) - 60))
        hp_before = int(h.store.role(role_id)["hp"])
        # 击杀掉落会并入同一格的药品堆，数量按用药前的实时值算
        num_before = int(h.store.bag(role_id)[(BAG_DRUG, 4)]["num"])
        if os.environ.get("ZJH_SMOKE_DEBUG"):
            print(f"    dbg before 131: hp={hp_before} "
                  f"max={h.store.role(role_id)['max_hp']} "
                  f"num={num_before}",
                  file=sys.stderr, flush=True)
        g.sendall(game_frame(131, bytes([4]) + struct.pack(">H", 100001 & 0xFFFF)
                             + struct.pack(">h", 0)))
        p = expect(g, 131)
        check(p[0] == 0 and p[1] == 4, f"131 回包异常: {p.hex()}")
        left = struct.unpack_from(">h", p, 2)[0]
        check(left == num_before - 1,
              f"131 剩余数量应为 {num_before - 1}，实为 {left}")
        expect(g, 140)
        check(int(h.store.role(role_id)["hp"]) > hp_before, "131 未回血")
        r.step(f"M4-131 用药 hp {hp_before}->{h.store.role(role_id)['hp']} 剩 {left}")

        g.sendall(game_frame(123, struct.pack(">i", npc_id)
                             + struct.pack(">i", QUEST_ID) + b"\x00"))
        check(expect(g, 123)[0] == 0, "123 交任务失败")
        expect(g, 139)
        expect(g, 68)
        r.step("M4-123 交任务 + 139/68 奖励")

        g.sendall(game_frame(73, struct.pack(">i", npc_id)))
        p = expect(g, 73)
        w = Reader(p)
        check(w.u8() == 0, "73 应回成功位 0")
        pairs = w.u8()
        check(pairs >= 1, "73 应至少一对闲聊文本")
        for _ in range(pairs):
            check(bool(w.string()) and bool(w.string()), "73 闲聊键/值不能为空")
        check(w.remaining() == 0, "73 尾部有多余字节")
        r.step(f"M4-73 NPC 闲聊 {pairs} 对")

        # 建角/首次进场景会按配置赠送新手装备，先清空装备包，
        # 保证下面「24 穿戴后背包清空」可判定。
        for slot, _goods in h.store.bag_entries(role_id, BAG_OUTFIT):
            h.store.bag_delete(role_id, BAG_OUTFIT, slot)
        h.store.bag_set(role_id, BAG_OUTFIT, 2, armor)
        g.sendall(game_frame(24, bytes([0, 2])))
        p = expect(g, 24)
        check(p[:5] == bytes([1, 0, 0, 0xFF, 0]), f"24 穿戴回包异常: {p[:5].hex()}")
        check(len(p) == 41, f"24 穿戴回包长度应为 41，实为 {len(p)}")
        equipped = h.store.equip(role_id)
        check(equipped and equipped[0]["id"] == 300001, "24 穿戴未落库")
        if os.environ.get("ZJH_SMOKE_DEBUG"):
            print(f"    dbg bag_outfit={h.store.bag_entries(role_id, BAG_OUTFIT)!r}",
                  file=sys.stderr, flush=True)
        check(h.store.bag_entries(role_id, BAG_OUTFIT) == [], "24 穿戴后背包应清空")

        g.sendall(game_frame(24, bytes([1, 0])))
        p = expect(g, 24)
        check(p[:5] == bytes([1, 1, 0, 0, 0]), f"24 脱下回包异常: {p[:5].hex()}")
        check(h.store.equip(role_id) == {}, "24 脱下未落库")
        r.step("M4-24 穿脱装备 + 落库")

        g.sendall(game_frame(38, remove_frame(role_id, 0, BAG_DRUG, [4])))
        check(expect(g, 38) == bytes([1, 0, 1, 4]), "38 未绑定物品应直接删除")
        check(h.store.bag_entries(role_id, BAG_DRUG) == [], "38 删除未落库")

        g.sendall(game_frame(38, remove_frame(role_id, 0, BAG_MATERIAL, [1])))
        check(expect(g, 38) == bytes([1, 1]), "38 绑定物品首次应要求确认")
        check(bool(h.store.bag_entries(role_id, BAG_MATERIAL)), "38 确认前不应删除")
        g.sendall(game_frame(38, remove_frame(role_id, 1, BAG_MATERIAL, [1])))
        check(expect(g, 38) == bytes([1, 0, 1, 1]), "38 确认后应删除")
        check(h.store.bag_entries(role_id, BAG_MATERIAL) == [], "38 确认删除未落库")
        r.step("M4-38 丢弃（未绑定直删 / 绑定二次确认）")

        h.store.quest_set(role_id, QUEST_ID, 0, 0)
        g.sendall(game_frame(124, struct.pack(">i", QUEST_ID)))
        check(expect(g, 124) == b"\x01", "124 放弃任务应回 1")
        check(QUEST_ID not in h.store.quests(role_id), "124 放弃后仍存在")
        g.sendall(game_frame(124, struct.pack(">i", QUEST_ID)))
        check(expect(g, 124) == b"\x00", "124 重复放弃应回 0")
        r.step("M4-124 放弃任务 + 重复放弃")

        g.sendall(game_frame(22, struct.pack(">i", role_id) + sstr("")))
        check(expect(g, 22) == b"\x01", "22 删角失败")
        check(h.store.role(role_id) is None, "22 删角未落库")
        g.sendall(game_frame(20, b"\x01"))
        p = expect(g, 20)
        check((p[0], p[1]) == (1, 0), "22 删角后角色列表应清零")
        r.step("M2-22 删角 + 列表清零")

        g.sendall(game_frame(217, b"\x00" + struct.pack(">i", 0)))
        check(expect(g, 217) == b"\x00\x00", "217 退出发包异常")
        g.close()
        r.step("M2-217 退出")

        print(f"SMOKE OK: {r.n} steps", flush=True)
        return 0
    except (Fail, AssertionError) as exc:
        print(f"SMOKE FAILED: {exc}", file=sys.stderr, flush=True)
        return 1
    except (EOFError, OSError, ValueError) as exc:
        print(f"SMOKE ERROR: {type(exc).__name__}: {exc}", file=sys.stderr, flush=True)
        return 2
    finally:
        h.close()


def main() -> None:
    parser = argparse.ArgumentParser(description="醉江湖无头 M0→M4 断言链")
    parser.add_argument("-q", "--quiet", action="store_true", help="只打印最终结果")
    args = parser.parse_args()
    sys.exit(run(quiet=args.quiet))


if __name__ == "__main__":
    main()
