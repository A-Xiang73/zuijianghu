"""认证服：账号登录 / 快速登录 / 注册 / 服务器列表."""

from __future__ import annotations

import logging
import socketserver
import time

from core.buffer import Reader, Writer

from core.framing import build_auth_response, read_frame

log = logging.getLogger("zjh.auth")


def _server_list_payload(uid: int, host: str, role_count: int = 0,
                         server_name: str = "本地一区·醉江湖") -> bytes:
    w = Writer()
    w.u8(0)                 # phoneBind
    w.i32(uid)
    w.i32(1)                # 服务器数量
    w.i32(1)                # server id
    w.string(server_name)
    w.string(host)
    w.u8(0)                 # state = 流畅
    w.u8(max(0, min(255, int(role_count))))  # roleCount：选服列表第二列
    w.string("")            # extra 必须为空，否则客户端判定不可选
    return w.data()


class AuthHandler(socketserver.BaseRequestHandler):
    def handle(self) -> None:
        peer = self.client_address
        log.info("auth connect %s:%s", *peer)
        try:
            while True:
                body = read_frame(self.request)
                if body is None:
                    break
                if len(body) < 3:
                    log.warning("short auth frame: %s", body.hex())
                    continue
                ftype = body[0]
                cmd = (body[1] << 8) | body[2]
                payload = body[3:]
                log.info("auth cmd=%d type=%d len=%d %s", cmd, ftype, len(payload), payload.hex())
                self.dispatch(cmd, payload)
        except Exception:
            log.exception("auth handler error")
        finally:
            log.info("auth disconnect %s:%s", *peer)

    def send(self, cmd: int, payload: bytes = b"") -> None:
        self.request.sendall(build_auth_response(cmd, payload))

    def dispatch(self, cmd: int, payload: bytes) -> None:
        cfg = self.server.cfg  # type: ignore[attr-defined]
        store = self.server.store  # type: ignore[attr-defined]

        if cmd == 99:                      # 通道信息，无回包
            return

        if cmd in (1, 22):                 # 账号登录 / 快速登录
            r = Reader(payload)
            try:
                r.u8(); r.u8(); r.u8(); r.u8(); r.u8()
                _channel = r.string()
                user = r.string()
                password = r.string()
            except ValueError:
                user, password = "", ""
            exists, uid = store.verify(user, password)
            if exists and not uid:
                # 0xFF 登录 / 0xEA 快速登录 的失败体都是 resultCode=0 + string errAlert
                self.send(0xFF if cmd == 1 else 0xEA,
                          b"\x00" + Writer().string("账号或密码错误").data())
                log.info("auth login rejected user=%r", user)
                return
            if not exists:
                uid = store.login_or_create(user, password)
            else:
                account = store.account(uid)
                banned_until = int(account["banned_until"] or 0) if account else 0
                if banned_until == -1 or banned_until > int(time.time()):
                    reason = (account["ban_reason"] if account else "") or ""
                    if banned_until == -1:
                        tail = "（永久封禁）"
                    else:
                        tail = "（解封时间 %s）" % time.strftime(
                            "%Y-%m-%d %H:%M", time.localtime(banned_until)
                        )
                    msg = "账号已被封禁" + (("：" + reason) if reason else "") + tail
                    self.send(
                        0xFF if cmd == 1 else 0xEA,
                        b"\x00" + Writer().string(msg).data(),
                    )
                    log.info("auth login banned user=%r until=%s", user, banned_until)
                    return
            if cmd == 1:
                self.send(0xFF, b"\x01" + _server_list_payload(
                    uid, cfg["game_host"], len(store.roles(uid)),
                    cfg.get("server_name", "本地一区·醉江湖")))
            else:
                roles = store.roles(uid)
                role_id = int(roles[0]["role_id"]) if roles else 0
                w = Writer()
                w.u8(1)                # b == 1: 直接进游戏
                w.u8(0)                # phoneBind
                w.i32(uid)
                w.u8(1)                # serverId
                w.string(cfg["game_host"])
                w.i32(role_id)
                self.send(0xEA, w.data())   # -22
            return

        if cmd in (2, 39):                 # 注册 / 快速注册
            r = Reader(payload)
            user = password = ""
            try:
                # 4 个平台字节 + 5 个固定字节在两种包里位置略有差异，这里宽松扫描
                r.u8(); r.u8(); r.u8(); r.u8(); r.u8()
                r.u8()             # isABB
                again = r.u8()
                if again:
                    r.string()     # RegistName
                _channel = r.string()
                user = r.string()
                password = r.string()
            except ValueError:
                pass
            if not user:
                user = f"player{store.login_or_create('', '')}"
            password = password or "123456"
            exists, uid = store.verify(user, password)
            if cmd == 2 and exists:
                # 重名：code 4 + err + recommendName（T4game.processMessage case -2）
                w = Writer().u8(4).string("账号已存在")
                w.string(f"{user}{int(time.time() * 1000) % 1000:03d}")
                self.send(0xFE, w.data())
                log.info("auth register rejected user=%r", user)
                return
            if exists and not uid:
                if cmd == 39:
                    # 快速注册的账号名由服务端生成，撞名时追加时间片后缀重试
                    user = f"{user}{int(time.time() * 1000) % 1000:03d}"
                    exists, uid = store.verify(user, password)
                if exists and not uid:
                    w = Writer().u8(4).string("账号已存在")
                    w.string(f"{user}{int(time.time() * 1000) % 1000:03d}")
                    self.send(0xD9, w.data())
                    log.info("auth register rejected user=%r", user)
                    return
            if not exists:
                uid = store.login_or_create(user, password)
            if cmd == 39:
                w = Writer()
                w.u8(1)
                w.string(user)
                w.string(password)
                w.raw(_server_list_payload(uid, cfg["game_host"], len(store.roles(uid)),
                                          cfg.get("server_name", "本地一区·醉江湖")))
                self.send(0xD9, w.data())   # -39
            else:
                self.send(0xFE, b"\x01" + _server_list_payload(
                    uid, cfg["game_host"], len(store.roles(uid)),
                    cfg.get("server_name", "本地一区·醉江湖")))  # -2
            return

        if cmd == 23:                      # 平台/设备上报回执
            self.send(23, Writer().string("").data())
            return

        if cmd == 13:                      # 取默认账号，预填登录框
            w = Writer()
            w.u8(1)
            w.string(cfg.get("default_user", "demo"))
            w.string(cfg.get("default_password", "demo123"))
            self.send(0xF3, w.data())      # -13
            return

        if cmd == 32:                      # 取公告/手册
            w = Writer()
            w.string("本地服务端")
            # 正文首字符必须是空格：T4game.processGetManual 见 ' ' 才置 manualScreen=false，
            # 否则会停在 screen 88 用户协议页并等人工点“同意”，快速注册流程走不下去。
            w.string(" 已连接本地认证服，可直接注册或登录。")
            w.string("zjh.local")
            self.send(0xE0, w.data())      # -32
            return

        if cmd == 34:                      # 服务器控制标记
            self.send(0xDE, b"\x00")       # -34
            return

        log.info("auth unhandled cmd=%d payload=%s", cmd, payload.hex())


class AuthServer(socketserver.ThreadingTCPServer):
    allow_reuse_address = True
    daemon_threads = True

    def __init__(self, addr, handler, cfg, store):
        super().__init__(addr, handler)
        self.cfg = cfg
        self.store = store
