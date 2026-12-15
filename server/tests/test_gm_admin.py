"""GM 后台全链路测试：鉴权、封禁/禁言、在线联动、配置热更、快照、审计。"""

from __future__ import annotations

import json
import os
import shutil
import socket
import struct
import sys
import tempfile
import threading
import time
import unittest
import urllib.error
import urllib.parse
import urllib.request

HERE = os.path.dirname(os.path.abspath(__file__))
SERVER = os.path.dirname(HERE)
REPO = os.path.dirname(SERVER)
if SERVER not in sys.path:
    sys.path.insert(0, SERVER)
if HERE not in sys.path:
    sys.path.insert(0, HERE)

from support import (  # noqa: E402
    RunningGame,
    expect,
    game_frame,
    parse_game,
    recv_frame,
    sstr,
)
from auth.server import AuthHandler, AuthServer  # noqa: E402
from core.buffer import Reader  # noqa: E402
from core.db import Store  # noqa: E402
from core.framing import MAGIC  # noqa: E402
from game.world.scene_manager import SceneIndex  # noqa: E402
from gm.auth import GMAuth  # noqa: E402
from gm.server import GMServer  # noqa: E402
from gm.service import GMService  # noqa: E402

SCN_DIR = os.path.join(REPO, "work", "res", "resources", "data", "scn")
SRC_CONFIG = os.path.join(SERVER, "config")
JOIN_PUSHES = [7, 609, 441, 2, 27, 33, 28, 29, 30, 31, 44, 125, 32]
GM_USER = "gmadmin"
GM_PASS = "gm-secret-123"


# ---------- 帧辅助 ----------

def auth_frame(cmd: int, payload: bytes = b"", ftype: int = 0) -> bytes:
    body = bytes([ftype]) + struct.pack(">H", cmd) + payload
    return MAGIC + struct.pack(">H", len(body)) + body


def recv_exact(sock: socket.socket, size: int) -> bytes:
    buf = b""
    while len(buf) < size:
        chunk = sock.recv(size - len(buf))
        if not chunk:
            raise EOFError
        buf += chunk
    return buf


def auth_expect(sock: socket.socket, cmd: int) -> bytes:
    head = recv_exact(sock, 2)
    assert head == MAGIC, head
    (length,) = struct.unpack(">H", recv_exact(sock, 2))
    body = recv_exact(sock, length - 2)
    assert body[0] == (cmd & 0xFF), "expected %#x got %#x" % (cmd, body[0])
    return body[1:]


def drain(sock: socket.socket, seconds: float = 0.35) -> list[tuple[int, bytes]]:
    """把当前已到达的下行帧读空；超时即视为没有更多推送。"""
    old = sock.gettimeout()
    sock.settimeout(seconds)
    frames: list[tuple[int, bytes]] = []
    try:
        while True:
            body = recv_frame(sock)
            frames.append(parse_game(body))
    except (socket.timeout, EOFError, OSError):
        pass
    finally:
        sock.settimeout(old)
    return frames


def expect_any(sock: socket.socket, wanted: int, allow=(125, 132, 133, 140, 160, 2, 7)) -> bytes:
    """读取直到 wanted；其它已知广播跳过（传送路径可能先推脱战帧）。"""
    while True:
        body = recv_frame(sock)
        cmd, payload = parse_game(body)
        if cmd == wanted:
            return payload
        assert cmd in allow, "expected %d got %d: %s" % (wanted, cmd, body.hex())


class GMAdminTestBase(unittest.TestCase):
    def setUp(self) -> None:
        self.tmp = tempfile.TemporaryDirectory()
        self.base = self.tmp.name
        self.data_dir = os.path.join(self.base, "data")
        os.makedirs(self.data_dir, exist_ok=True)
        self.db_path = os.path.join(self.data_dir, "zjh.db")
        self.store = Store(self.db_path)

        # 配置目录整体复制到临时区，任何写配置都不会碰仓库真实 config/。
        self.config_dir = os.path.join(self.base, "config")
        os.makedirs(self.config_dir, exist_ok=True)
        for name in os.listdir(SRC_CONFIG):
            src = os.path.join(SRC_CONFIG, name)
            if os.path.isfile(src):
                shutil.copy2(src, os.path.join(self.config_dir, name))

        self.cfg = {
            "db": "data/zjh.db",
            "backup_dir": "data/backup",
            "scn_dir": SCN_DIR,
            "scenes_json": os.path.join(self.config_dir, "scenes.json"),
            "scene_names": {"1001": "新手村", "1002": "鹤渡镇", "1003": "五毒山", "1004": "襄阳城"},
            "game_host": "127.0.0.1:29002",
            "server_name": "测试一区",
            "monster_ai": False,
            "scene_extras": False,
            "backup_keep": 5,
            "gm": {
                "enabled": True,
                "bind": "127.0.0.1",
                "port": 0,
                "username": GM_USER,
                "password": GM_PASS,
                "token_ttl_seconds": 3600,
            },
        }

        self.scenes = SceneIndex(SCN_DIR, self.cfg["scene_names"])
        self.game = RunningGame(self.store, self.scenes, dict(self.cfg))
        self.auth = AuthServer(
            ("127.0.0.1", 0), AuthHandler, self.cfg, self.store
        )
        self.auth_thread = threading.Thread(target=self.auth.serve_forever, daemon=True)
        self.auth_thread.start()

        self.service = GMService(
            self.cfg,
            self.store,
            auth=GMAuth(self.cfg),
            game=self.game.server,
            scenes=self.scenes,
            base_dir=self.base,
            config_dir=self.config_dir,
        )
        self.gm = GMServer(("127.0.0.1", 0), self.service)
        self.gm_thread = threading.Thread(target=self.gm.serve_forever, daemon=True)
        self.gm_thread.start()
        self.gm_port = self.gm.server_address[1]

        self.socks: list[socket.socket] = []
        self.token = ""

    def tearDown(self) -> None:
        for sock in self.socks:
            try:
                sock.close()
            except OSError:
                pass
        self.gm.shutdown()
        self.gm.server_close()
        self.gm_thread.join(timeout=3)
        self.auth.shutdown()
        self.auth.server_close()
        self.auth_thread.join(timeout=3)
        self.game.close()
        self.store.close()
        self.tmp.cleanup()

    # ---------- HTTP ----------

    def http(self, method: str, path: str, body=None, token: str | None = None):
        data = None
        if body is not None:
            data = json.dumps(body, ensure_ascii=False).encode("utf-8")
        req = urllib.request.Request(
            "http://127.0.0.1:%d%s" % (self.gm_port, path), data=data, method=method
        )
        if data is not None:
            req.add_header("Content-Type", "application/json")
        if token:
            req.add_header("Authorization", "Bearer " + token)
        try:
            with urllib.request.urlopen(req, timeout=8) as resp:
                return resp.status, json.loads(resp.read().decode("utf-8"))
        except urllib.error.HTTPError as exc:
            return exc.code, json.loads(exc.read().decode("utf-8"))

    def login_gm(self) -> str:
        status, payload = self.http(
            "POST", "/api/auth/login", {"username": GM_USER, "password": GM_PASS}
        )
        self.assertEqual(status, 200, payload)
        self.assertTrue(payload["ok"], payload)
        self.token = payload["data"]["token"]
        return self.token

    # ---------- Auth ----------

    def connect_auth(self) -> socket.socket:
        sock = socket.create_connection(self.auth.server_address, timeout=8)
        sock.settimeout(8)
        self.socks.append(sock)
        return sock

    def auth_login(self, username: str, password: str):
        sock = self.connect_auth()
        payload = (
            bytes([2, 1, 9, 0, 61]) + sstr("0001") + sstr(username)
            + sstr(password) + sstr("") + b"\x00" + sstr("")
        )
        sock.sendall(auth_frame(1, payload))
        reader = Reader(auth_expect(sock, 0xFF))
        code = reader.u8()
        if code == 1:
            reader.u8()
            uid = reader.i32()
            return code, uid, sock
        return code, reader.string(), sock

    # ---------- Game ----------

    def join_game(self, uid: int, role_id: int) -> socket.socket:
        sock = self.game.connect()
        self.socks.append(sock)
        sock.sendall(game_frame(
            277,
            struct.pack(">h", 0) + bytes([1, 9, 0, 64])
            + sstr("0001") + struct.pack(">i", uid) + sstr("pw"),
        ))
        self.assertEqual(expect(sock, 277), b"\x01\x00\x00")
        sock.sendall(game_frame(
            6,
            bytes([1, 9, 0, 61]) + sstr("0001") + struct.pack(">i", uid)
            + sstr("pw") + struct.pack(">i", role_id),
        ))
        for want in JOIN_PUSHES:
            expect(sock, want)
        return sock


class TestGMAuthAndAccounts(GMAdminTestBase):
    def test_auth_guard_and_no_password_leak(self):
        status, payload = self.http("GET", "/api/dashboard")
        self.assertEqual(status, 401, payload)
        self.assertFalse(payload["ok"])

        status, payload = self.http(
            "POST", "/api/auth/login", {"username": GM_USER, "password": "wrong"}
        )
        self.assertEqual(status, 401, payload)

        token = self.login_gm()
        status, payload = self.http("GET", "/api/auth/me", token=token)
        self.assertEqual(status, 200, payload)
        self.assertEqual(payload["data"]["username"], GM_USER)

        # 账号列表不得下发密码
        self.store.login_or_create("alice", "alice-pw")
        status, payload = self.http("GET", "/api/accounts?q=alice", token=token)
        self.assertEqual(status, 200, payload)
        items = payload["data"]["items"]
        self.assertEqual(len(items), 1)
        self.assertNotIn("password", items[0])
        self.assertEqual(items[0]["username"], "alice")

        status, payload = self.http("POST", "/api/auth/logout", token=token)
        self.assertEqual(status, 200, payload)
        status, payload = self.http("GET", "/api/dashboard", token=token)
        self.assertEqual(status, 401)


class TestGMAccountModeration(GMAdminTestBase):
    def test_ban_blocks_auth_login_and_unban_restores(self):
        uid = self.store.login_or_create("blocked", "pw")
        self.store.create_role(uid, "被封侠客", 0, 0, 3001, 4001)
        self.login_gm()

        status, payload = self.http(
            "POST", "/api/accounts/%d/ban" % uid,
            {"duration_minutes": 60, "reason": "测试封禁"}, token=self.token,
        )
        self.assertEqual(status, 200, payload)
        self.assertGreater(payload["data"]["banned_until"], int(time.time()))

        code, message, sock = self.auth_login("blocked", "pw")
        self.assertEqual(code, 0, "被封禁账号登录必须失败")
        self.assertIn("封禁", message)
        self.assertIn("测试封禁", message)
        sock.close()

        # 管理后台能看到封禁状态与原因
        status, payload = self.http("GET", "/api/accounts?q=blocked", token=self.token)
        item = payload["data"]["items"][0]
        self.assertTrue(item["ban_active"])
        self.assertEqual(item["ban_reason"], "测试封禁")
        self.assertNotIn("password", item)

        status, payload = self.http(
            "POST", "/api/accounts/%d/ban" % uid,
            {"duration_minutes": 0}, token=self.token,
        )
        self.assertEqual(status, 200, payload)
        self.assertEqual(payload["data"]["banned_until"], 0)

        code, logged_uid, sock = self.auth_login("blocked", "pw")
        self.assertEqual(code, 1, "解封后应恢复登录")
        self.assertEqual(logged_uid, uid)
        sock.close()

        actions = [row["action"] for row in self.store.list_audit_logs(page_size=50)["items"]]
        self.assertIn("ban_account", actions)

    def test_mute_blocks_chat_only_for_sender(self):
        uid1 = self.store.login_or_create("muted", "pw")
        role1 = int(self.store.create_role(uid1, "禁言甲", 0, 0, 3001, 4001)["role_id"])
        uid2 = self.store.login_or_create("listener", "pw")
        role2 = int(self.store.create_role(uid2, "旁观乙", 0, 0, 3001, 4001)["role_id"])

        sock1 = self.join_game(uid1, role1)
        sock2 = self.join_game(uid2, role2)
        drain(sock1, 0.2)
        drain(sock2, 0.2)

        self.login_gm()
        status, payload = self.http(
            "POST", "/api/accounts/%d/mute" % uid1,
            {"duration_minutes": 30}, token=self.token,
        )
        self.assertEqual(status, 200, payload)

        # GM 禁言提示先到本人；读掉后再发聊天
        tip = expect(sock1, 160)
        self.assertEqual(tip[0], 7)
        self.assertIn("禁言", tip.decode("utf-8", "replace"))

        chat = bytes([5]) + struct.pack(">i", role1) + sstr("大家好")
        sock1.sendall(game_frame(160, chat))

        blocked = expect(sock1, 160)
        self.assertIn("无法发送聊天消息", blocked.decode("utf-8", "replace"))

        # 旁观者不应收到任何聊天广播
        sock2.settimeout(0.8)
        with self.assertRaises(socket.timeout):
            sock2.recv(1)
        sock2.settimeout(8)

        actions = [row["action"] for row in self.store.list_audit_logs(page_size=20)["items"]]
        self.assertIn("mute_account", actions)


class TestGMOnlineActions(GMAdminTestBase):
    def test_role_actions_push_and_kick(self):
        uid = self.store.login_or_create("player", "pw")
        role_id = int(self.store.create_role(uid, "在线侠客", 0, 0, 3001, 4001)["role_id"])
        sock = self.join_game(uid, role_id)
        drain(sock, 0.2)
        self.login_gm()

        # 在线列表
        status, payload = self.http("GET", "/api/online", token=self.token)
        self.assertEqual(status, 200, payload)
        sessions = payload["data"]["sessions"]
        self.assertEqual([s["role_id"] for s in sessions], [role_id])
        self.assertEqual(sessions[0]["uid"], uid)

        # 改属性 -> 140 + 39 + 160
        status, payload = self.http(
            "PUT", "/api/roles/%d" % role_id,
            {"fields": {"grade": 5, "money": 99999, "hp": 120, "max_hp": 500}},
            token=self.token,
        )
        self.assertEqual(status, 200, payload)
        hpmp = expect(sock, 140)
        self.assertEqual(struct.unpack_from(">i", hpmp, 0)[0], role_id)
        self.assertEqual(hpmp[4], 3)
        self.assertEqual(struct.unpack_from(">i", hpmp, 5)[0], 120)
        prop = expect(sock, 39)
        self.assertGreater(len(prop), 20)
        expect(sock, 160)

        role = self.store.role(role_id)
        self.assertEqual((role["grade"], role["money"], role["hp"], role["max_hp"]), (5, 99999, 120, 500))

        # 一键回满
        status, payload = self.http("POST", "/api/roles/%d/heal" % role_id, token=self.token)
        self.assertEqual(status, 200, payload)
        healed = expect(sock, 140)
        self.assertEqual(struct.unpack_from(">i", healed, 5)[0], 500)

        # 发道具 -> 68 + 160
        status, payload = self.http(
            "POST", "/api/roles/%d/items/grant" % role_id,
            {"goods_id": 100001, "num": 3}, token=self.token,
        )
        self.assertEqual(status, 200, payload)
        goods = expect(sock, 68)
        self.assertEqual(goods[0], 1)
        self.assertEqual(goods[1], 0)  # op0 新增
        expect(sock, 160)
        bag = self.store.bag(role_id)
        self.assertTrue(any(item.get("id") == 100001 and item.get("num") == 3 for item in bag.values()))

        # 强制传送 -> 32
        status, payload = self.http(
            "POST", "/api/roles/%d/teleport" % role_id,
            {"scene_id": 1002, "x": 320, "y": 320}, token=self.token,
        )
        self.assertEqual(status, 200, payload)
        scene = expect_any(sock, 32)
        self.assertEqual(struct.unpack_from(">h", scene, 1)[0], 1002)
        role = self.store.role(role_id)
        self.assertEqual(role["scene_id"], 1002)
        self.assertEqual((role["map_x"], role["map_y"]), (payload["data"]["x"], payload["data"]["y"]))

        # 全服公告 -> 160
        status, payload = self.http(
            "POST", "/api/broadcast/notice",
            {"text": "GM 公告测试", "sender": "系统公告", "channel": 7}, token=self.token,
        )
        self.assertEqual(status, 200, payload)
        self.assertEqual(payload["data"]["delivered"], 1)
        notice = expect(sock, 160)
        self.assertEqual(notice[0], 7)
        self.assertIn("GM 公告测试", notice.decode("utf-8", "replace"))

        # 全服在线发福利 -> 68 + 160
        status, payload = self.http(
            "POST", "/api/broadcast/grant-online",
            {"goods_id": 100001, "num": 2}, token=self.token,
        )
        self.assertEqual(status, 200, payload)
        self.assertEqual(payload["data"]["delivered"], 1)
        expect(sock, 68)
        expect(sock, 160)

        # 踢下线 -> 160 后连接断开
        status, payload = self.http(
            "POST", "/api/online/%d/kick" % role_id,
            {"reason": "测试踢下线"}, token=self.token,
        )
        self.assertEqual(status, 200, payload)
        self.assertEqual(payload["data"]["kicked"], 1)
        kicked = expect(sock, 160)
        self.assertIn("测试踢下线", kicked.decode("utf-8", "replace"))
        sock.settimeout(3)
        try:
            tail = sock.recv(1)
        except (ConnectionResetError, OSError):
            tail = b""
        self.assertEqual(tail, b"", "踢下线后连接必须断开")

        time.sleep(0.1)
        status, payload = self.http("GET", "/api/online", token=self.token)
        self.assertEqual(payload["data"]["sessions"], [])

        actions = [row["action"] for row in self.store.list_audit_logs(page_size=50)["items"]]
        for action in ("update_role", "heal_role", "grant_item", "teleport",
                       "broadcast_notice", "grant_online", "kick_role"):
            self.assertIn(action, actions)

    def test_role_admin_and_audit_records(self):
        uid = self.store.login_or_create("ops", "pw")
        role_id = int(self.store.create_role(uid, "待管角色", 0, 0, 3001, 4001)["role_id"])
        self.login_gm()

        status, payload = self.http(
            "GET", "/api/roles?q=" + urllib.parse.quote("待管"), token=self.token
        )
        self.assertEqual(status, 200, payload)
        self.assertEqual(payload["data"]["items"][0]["role_id"], role_id)

        status, payload = self.http("PUT", "/api/roles/%d/quests/%d" % (role_id, 100001),
                                    {"state": 2, "progress": [3]}, token=self.token)
        # PUT /api/roles/{id}/quests/{qid}
        self.assertEqual(status, 200, payload)
        self.assertEqual(self.store.quests(role_id)[100001]["state"], 2)

        status, payload = self.http("POST", "/api/accounts/%d/password" % uid,
                                    {"password": "new-pw"}, token=self.token)
        self.assertEqual(status, 200, payload)
        self.assertEqual(self.store.verify("ops", "new-pw"), (True, uid))

        status, payload = self.http("DELETE", "/api/roles/%d" % role_id, token=self.token)
        self.assertEqual(status, 200, payload)
        self.assertEqual(int(self.store.role_any(role_id)["deleted"]), 1)
        status, payload = self.http("POST", "/api/roles/%d/restore" % role_id, token=self.token)
        self.assertEqual(status, 200, payload)
        self.assertEqual(int(self.store.role_any(role_id)["deleted"]), 0)

        status, payload = self.http("GET", "/api/logs/audit?target_id=%d" % role_id, token=self.token)
        self.assertEqual(status, 200, payload)
        actions = {row["action"] for row in payload["data"]["items"]}
        self.assertTrue({"set_quest", "delete_role", "restore_role"} <= actions)


class TestGMConfigAndBackup(GMAdminTestBase):
    def test_config_validation_and_hot_reload_flow(self):
        self.login_gm()
        items_path = os.path.join(self.config_dir, "items.json")
        original = json.load(open(items_path, encoding="utf-8-sig"))

        # 1) 语法错误直接拒绝
        status, payload = self.http(
            "PUT", "/api/configs/items.json", {"text": "{"}, token=self.token
        )
        self.assertEqual(status, 400, payload)
        self.assertIn("JSON", payload["error"])

        # 2) 不存在的 icon_id 被资源校验拒绝，且不写盘
        bad = json.loads(json.dumps(original))
        first_key = next(iter(bad))
        bad[first_key]["icon"] = 999999
        status, payload = self.http(
            "PUT", "/api/configs/items.json",
            {"text": json.dumps(bad, ensure_ascii=False)}, token=self.token,
        )
        self.assertEqual(status, 400, payload)
        self.assertIn("icon", payload["error"])
        self.assertEqual(
            json.load(open(items_path, encoding="utf-8-sig"))[first_key]["icon"],
            original[first_key]["icon"],
            "校验失败不得落盘",
        )

        # 3) 不存在的 obj_id 被 npcs 校验拒绝
        npcs_path = os.path.join(self.config_dir, "npcs.json")
        npcs = json.load(open(npcs_path, encoding="utf-8-sig"))
        npcs["npcs"][0]["obj_id"] = 999999
        status, payload = self.http(
            "PUT", "/api/configs/npcs.json",
            {"text": json.dumps(npcs, ensure_ascii=False)}, token=self.token,
        )
        self.assertEqual(status, 400, payload)
        self.assertIn("NPC 模型缺失", payload["error"])

        # 4) 合法写入 -> 自动备份 + 原子写盘
        good = json.loads(json.dumps(original))
        good[first_key]["name"] = original[first_key]["name"] + "·改"
        status, payload = self.http(
            "PUT", "/api/configs/items.json",
            {"text": json.dumps(good, ensure_ascii=False, indent=2)}, token=self.token,
        )
        self.assertEqual(status, 200, payload)
        backup = payload["data"]["backup"]
        self.assertTrue(backup.startswith("items.json.bak_"), backup)
        self.assertTrue(os.path.isfile(os.path.join(self.config_dir, backup)))
        self.assertEqual(
            json.load(open(items_path, encoding="utf-8-sig"))[first_key]["name"],
            good[first_key]["name"],
        )

        actions = [row["action"] for row in self.store.list_audit_logs(page_size=30)["items"]]
        self.assertIn("write_config", actions)
        failed = [row for row in self.store.list_audit_logs(page_size=30)["items"]
                  if row["action"] == "write_config" and not row["ok"]]
        self.assertGreaterEqual(len(failed), 2, "校验失败也要留审计")

    def test_backup_snapshot_and_log_tail(self):
        self.login_gm()
        os.makedirs(os.path.join(self.base, "logs"), exist_ok=True)
        with open(os.path.join(self.base, "logs", "server.log"), "w", encoding="utf-8") as fh:
            for i in range(30):
                fh.write("line-%02d 测试日志\n" % i)

        status, payload = self.http("POST", "/api/backups/snapshot", token=self.token)
        self.assertEqual(status, 200, payload)
        name = payload["data"]["name"]
        self.assertTrue(name.endswith(".db"))
        self.assertTrue(os.path.isfile(os.path.join(self.base, "data", "backup", name)))

        status, payload = self.http("GET", "/api/backups", token=self.token)
        self.assertEqual(status, 200, payload)
        self.assertIn(name, [item["name"] for item in payload["data"]])

        status, payload = self.http(
            "GET", "/api/logs/server?lines=5&keyword=line-2", token=self.token
        )
        self.assertEqual(status, 200, payload)
        self.assertEqual(len(payload["data"]["lines"]), 5)
        self.assertTrue(all("line-2" in line for line in payload["data"]["lines"]))

        actions = [row["action"] for row in self.store.list_audit_logs(page_size=20)["items"]]
        self.assertIn("snapshot", actions)

    def test_world_scene_and_switch(self):
        self.login_gm()
        status, payload = self.http("GET", "/api/world/scenes", token=self.token)
        self.assertEqual(status, 200, payload)
        self.assertTrue(payload["data"])

        status, payload = self.http(
            "POST", "/api/world/toggle",
            {"name": "monster_ai", "value": True}, token=self.token,
        )
        self.assertEqual(status, 200, payload)
        self.assertTrue(payload["data"]["monster_ai"])
        self.assertTrue(self.game.server.monster_ai)

        status, payload = self.http(
            "POST", "/api/world/scenes/1001/respawn", token=self.token
        )
        self.assertEqual(status, 200, payload)
        self.assertEqual(payload["data"]["scene_id"], 1001)


class TestGMOfflineMode(unittest.TestCase):
    def setUp(self) -> None:
        self.tmp = tempfile.TemporaryDirectory()
        self.base = self.tmp.name
        os.makedirs(os.path.join(self.base, "data"), exist_ok=True)
        self.store = Store(os.path.join(self.base, "data", "zjh.db"))
        self.cfg = {
            "db": "data/zjh.db",
            "backup_dir": "data/backup",
            "gm": {"enabled": True, "port": 29080},
        }
        self.service = GMService(
            self.cfg, self.store, auth=GMAuth(self.cfg),
            game=None, scenes=None, base_dir=self.base,
            config_dir=SRC_CONFIG,
        )

    def tearDown(self) -> None:
        self.store.close()
        self.tmp.cleanup()

    def test_offline_degrades_online_only(self):
        self.assertFalse(self.service.online_available)
        self.assertEqual(self.service.online_sessions(), [])
        result = self.service.broadcast_notice("离线公告", "系统", 7, "tester", "127.0.0.1")
        self.assertEqual(result["delivered"], 0)
        self.assertFalse(result["online_available"])
        dash = self.service.dashboard()
        self.assertEqual(dash["online"], 0)
        self.assertFalse(dash["online_available"])


if __name__ == "__main__":
    unittest.main()
