"""GM HTTP 服务：ThreadingHTTPServer + REST 路由 + 静态 SPA。

统一响应：{"ok": true, "data": ...} / {"ok": false, "error": "..."}。
除登录与静态资源外，所有 /api/* 都必须携带 Bearer Token（或 zjh_gm_token Cookie）。
"""

from __future__ import annotations

import json
import logging
import mimetypes
import os
import re
import threading
import time
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from http.cookies import SimpleCookie
from urllib.parse import parse_qs, unquote, urlsplit

from .auth import GMAuth
from .service import GMService

log = logging.getLogger("zjh.gm.http")

MAX_BODY = 4 * 1024 * 1024


class APIError(Exception):
    def __init__(self, status: int, message: str):
        super().__init__(message)
        self.status = int(status)
        self.message = str(message)


class GMRequestHandler(BaseHTTPRequestHandler):
    server_version = "ZJH-GM/1.0"

    # ---------- 基础输出 ----------

    def log_message(self, fmt: str, *args) -> None:
        log.debug("%s - %s", self.address_string(), fmt % args)

    def _send_json(self, status: int, payload: dict, headers: dict | None = None) -> None:
        body = json.dumps(payload, ensure_ascii=False, default=str).encode("utf-8")
        self.send_response(int(status))
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Cache-Control", "no-store")
        self.send_header("X-Content-Type-Options", "nosniff")
        for key, value in (headers or {}).items():
            self.send_header(key, value)
        self.end_headers()
        self.wfile.write(body)

    def _ok(self, data, headers: dict | None = None) -> None:
        self._send_json(200, {"ok": True, "data": data}, headers)

    def _error(self, status: int, message: str) -> None:
        self._send_json(status, {"ok": False, "error": message})

    # ---------- 入口 ----------

    def do_GET(self) -> None:
        self._dispatch("GET")

    def do_POST(self) -> None:
        self._dispatch("POST")

    def do_PUT(self) -> None:
        self._dispatch("PUT")

    def do_DELETE(self) -> None:
        self._dispatch("DELETE")

    @property
    def service(self) -> GMService:
        return self.server.service  # type: ignore[attr-defined]

    @property
    def auth(self) -> GMAuth:
        return self.server.service.auth  # type: ignore[attr-defined]

    # ---------- 解析 ----------

    def _read_body(self) -> dict:
        try:
            length = int(self.headers.get("Content-Length") or 0)
        except ValueError:
            length = 0
        if length <= 0:
            return {}
        if length > MAX_BODY:
            raise APIError(413, "请求体过大")
        raw = self.rfile.read(length)
        try:
            parsed = json.loads(raw.decode("utf-8"))
        except (UnicodeDecodeError, ValueError) as exc:
            raise APIError(400, "请求体不是合法 JSON") from exc
        if parsed is None:
            return {}
        if not isinstance(parsed, dict):
            raise APIError(400, "请求体必须是 JSON 对象")
        return parsed

    def _token(self) -> str | None:
        header = self.headers.get("Authorization") or ""
        if header.lower().startswith("bearer "):
            return header[7:].strip()
        cookie = SimpleCookie()
        try:
            cookie.load(self.headers.get("Cookie") or "")
        except Exception:
            return None
        morsel = cookie.get("zjh_gm_token")
        return morsel.value if morsel else None

    # ---------- 分发 ----------

    def _dispatch(self, method: str) -> None:
        parsed = urlsplit(self.path)
        path = unquote(parsed.path or "/")
        query = {
            key: values[-1]
            for key, values in parse_qs(parsed.query, keep_blank_values=True).items()
        }
        try:
            if method == "GET" and path in ("/", "/index.html"):
                return self._serve_static("index.html")
            if method == "GET" and path.startswith("/static/"):
                return self._serve_static(path[len("/static/"):])
            if method == "GET" and path == "/favicon.ico":
                return self._serve_static("favicon.ico", missing_ok=True)
            if method == "GET" and path == "/api/health":
                return self._ok({"status": "ok", "online_available": self.service.online_available})
            if path == "/api/auth/login":
                if method != "POST":
                    raise APIError(405, "方法不允许")
                return self._login()

            token = self._token()
            user = self.auth.verify(token)
            if user is None:
                raise APIError(401, "未登录或登录已过期")

            if path == "/api/auth/logout" and method == "POST":
                self.auth.logout(token)
                return self._ok({"logout": True}, {"Set-Cookie": self._cookie("", 0)})
            if path == "/api/auth/me" and method == "GET":
                return self._ok(self.service.me(user))
            if path == "/api/dashboard" and method == "GET":
                return self._ok(self.service.dashboard())

            if path == "/api/online" and method == "GET":
                return self._ok({
                    "sessions": self.service.online_sessions(),
                    "online_available": self.service.online_available,
                })

            match = re.fullmatch(r"/api/online/(\d+)/kick", path)
            if match and method == "POST":
                body = self._read_body()
                return self._ok(self.service.kick_role(
                    int(match.group(1)), body.get("reason", ""), user, self._ip()
                ))
            match = re.fullmatch(r"/api/online/(\d+)/whisper", path)
            if match and method == "POST":
                body = self._read_body()
                return self._ok(self.service.whisper(
                    int(match.group(1)), body.get("text", ""), user, self._ip()
                ))

            if path == "/api/accounts" and method == "GET":
                return self._ok(self.service.list_accounts(
                    query.get("q", ""), self._qint(query, "page", 1),
                    self._qint(query, "page_size", 20),
                ))
            match = re.fullmatch(r"/api/accounts/(\d+)/(ban|mute|password)", path)
            if match and method == "POST":
                uid, action = int(match.group(1)), match.group(2)
                body = self._read_body()
                if action == "ban":
                    return self._ok(self.service.ban_account(
                        uid, body.get("duration_minutes", 60),
                        body.get("reason", ""), user, self._ip(),
                    ))
                if action == "mute":
                    return self._ok(self.service.mute_account(
                        uid, body.get("duration_minutes", 30), user, self._ip(),
                    ))
                return self._ok(self.service.reset_password(
                    uid, body.get("password", ""), user, self._ip()
                ))

            if path == "/api/roles" and method == "GET":
                uid = query.get("uid")
                return self._ok(self.service.list_roles(
                    query.get("q", ""),
                    int(uid) if uid not in (None, "", "0") else None,
                    self._qbool(query, "include_deleted", False),
                    self._qint(query, "page", 1),
                    self._qint(query, "page_size", 20),
                ))
            match = re.fullmatch(r"/api/roles/(\d+)", path)
            if match and method == "GET":
                return self._ok(self.service.role_detail(int(match.group(1))))
            if match and method == "PUT":
                body = self._read_body()
                fields = body.get("fields") if isinstance(body.get("fields"), dict) else body
                return self._ok(self.service.update_role(
                    int(match.group(1)), fields, user, self._ip()
                ))
            if match and method == "DELETE":
                return self._ok(self.service.delete_role(
                    int(match.group(1)), user, self._ip()
                ))

            match = re.fullmatch(r"/api/roles/(\d+)/heal", path)
            if match and method == "POST":
                return self._ok(self.service.heal_role(
                    int(match.group(1)), user, self._ip()
                ))
            match = re.fullmatch(r"/api/roles/(\d+)/vip", path)
            if match and method == "POST":
                body = self._read_body()
                return self._ok(self.service.manage_vip(
                    int(match.group(1)),
                    add_gold=int(body.get("add_gold") or 0),
                    set_vip_level=body.get("set_vip_level"),
                    set_total_gold=body.get("set_total_gold"),
                    grant_rewards=bool(body.get("grant_rewards", True)),
                    operator=user,
                    ip=self._ip(),
                ))
            if path == "/api/vip/tiers" and method == "GET":
                from zjh.vip import VIP_TIERS
                return self._ok({"tiers": list(VIP_TIERS)})
            match = re.fullmatch(r"/api/roles/(\d+)/restore", path)
            if match and method == "POST":
                return self._ok(self.service.restore_role(
                    int(match.group(1)), user, self._ip()
                ))
            match = re.fullmatch(r"/api/roles/(\d+)/teleport", path)
            if match and method == "POST":
                body = self._read_body()
                if body.get("scene_id") is None:
                    raise APIError(400, "缺少 scene_id")
                return self._ok(self.service.teleport(
                    int(match.group(1)), int(body["scene_id"]),
                    body.get("x"), body.get("y"), user, self._ip(),
                ))

            match = re.fullmatch(r"/api/roles/(\d+)/items/grant", path)
            if match and method == "POST":
                body = self._read_body()
                if body.get("goods_id") is None:
                    raise APIError(400, "缺少 goods_id")
                return self._ok(self.service.grant_item(
                    int(match.group(1)), int(body["goods_id"]),
                    body.get("num", 1), user, self._ip(),
                ))
            match = re.fullmatch(r"/api/roles/(\d+)/items/clear", path)
            if match and method == "POST":
                body = self._read_body()
                bag_type = body.get("bag_type")
                if body.get("all"):
                    bag_type = None
                return self._ok(self.service.clear_items(
                    int(match.group(1)),
                    None if bag_type is None else int(bag_type),
                    user, self._ip(),
                ))
            match = re.fullmatch(r"/api/roles/(\d+)/items/(\d+)/(\d+)", path)
            if match and method == "DELETE":
                return self._ok(self.service.delete_item(
                    int(match.group(1)), int(match.group(2)), int(match.group(3)),
                    user, self._ip(),
                ))

            match = re.fullmatch(r"/api/roles/(\d+)/quests/(\d+)", path)
            if match and method == "PUT":
                body = self._read_body()
                return self._ok(self.service.set_quest(
                    int(match.group(1)), int(match.group(2)),
                    body.get("state", 1), body.get("progress", [0]), user, self._ip(),
                ))
            if match and method == "DELETE":
                return self._ok(self.service.delete_quest(
                    int(match.group(1)), int(match.group(2)), user, self._ip()
                ))

            if path == "/api/broadcast/notice" and method == "POST":
                body = self._read_body()
                return self._ok(self.service.broadcast_notice(
                    body.get("text", ""), body.get("sender", "系统公告"),
                    body.get("channel", 7), user, self._ip(),
                ))
            if path == "/api/broadcast/grant-online" and method == "POST":
                body = self._read_body()
                if body.get("goods_id") is None:
                    raise APIError(400, "缺少 goods_id")
                return self._ok(self.service.grant_online(
                    int(body["goods_id"]), body.get("num", 1),
                    body.get("notice", ""), user, self._ip(),
                ))

            if path == "/api/world/scenes" and method == "GET":
                return self._ok(self.service.list_scenes())
            match = re.fullmatch(r"/api/world/scenes/(\d+)/respawn", path)
            if match and method == "POST":
                return self._ok(self.service.respawn_scene(
                    int(match.group(1)), user, self._ip()
                ))
            if path == "/api/world/toggle" and method == "POST":
                body = self._read_body()
                return self._ok(self.service.toggle(
                    body.get("name", ""),
                    body.get("value", body.get("enabled", False)),
                    user, self._ip(),
                ))

            if path == "/api/configs" and method == "GET":
                return self._ok(self.service.list_configs())
            match = re.fullmatch(r"/api/configs/([A-Za-z0-9_.-]+)", path)
            if match and method == "GET":
                return self._ok(self.service.read_config(match.group(1)))
            if match and method == "PUT":
                body = self._read_body()
                return self._ok(self.service.write_config(
                    match.group(1), str(body.get("text", "")), user, self._ip()
                ))

            if path == "/api/backups" and method == "GET":
                return self._ok(self.service.list_backups())
            if path == "/api/backups/snapshot" and method == "POST":
                return self._ok(self.service.snapshot(user, self._ip()))

            if path == "/api/logs/server" and method == "GET":
                return self._ok(self.service.read_server_log(
                    self._qint(query, "lines", 200), query.get("keyword", "")
                ))
            if path == "/api/logs/audit" and method == "GET":
                return self._ok(self.service.audit_logs(
                    query.get("action", ""), query.get("target_id", ""),
                    self._qint(query, "page", 1), self._qint(query, "page_size", 50),
                ))

            raise APIError(404, "接口不存在")
        except APIError as exc:
            return self._error(exc.status, exc.message)
        except KeyError as exc:
            return self._error(404, str(exc.args[0]) if exc.args else "资源不存在")
        except ValueError as exc:
            return self._error(400, str(exc))
        except Exception:
            log.exception("GM API 处理失败：%s %s", method, path)
            return self._error(500, "服务器内部错误")

    # ---------- 辅助 ----------

    def _ip(self) -> str:
        return str(getattr(self, "client_address", ("", ""))[0])

    def _login(self) -> None:
        body = self._read_body()
        result = self.auth.login(
            body.get("username", ""), body.get("password", ""), self._ip()
        )
        if not result.get("ok"):
            status = 429 if result.get("locked") else 401
            raise APIError(status, result.get("error", "登录失败"))
        headers = {
            "Set-Cookie": self._cookie(
                result["token"], int(result["expires_at"] - int(time.time()))
            )
        }
        return self._ok(
            {
                "token": result["token"],
                "expires_at": result["expires_at"],
                "username": result["username"],
                "online_available": self.service.online_available,
            },
            headers,
        )

    @staticmethod
    def _cookie(token: str, max_age: int) -> str:
        return (
            "zjh_gm_token=%s; Path=/; HttpOnly; SameSite=Lax; Max-Age=%d"
            % (token, max(0, int(max_age)))
        )

    @staticmethod
    def _qint(query: dict, name: str, default: int) -> int:
        raw = query.get(name)
        if raw in (None, ""):
            return int(default)
        try:
            return int(raw)
        except (TypeError, ValueError) as exc:
            raise APIError(400, "%s 必须是整数" % name) from exc

    @staticmethod
    def _qbool(query: dict, name: str, default: bool) -> bool:
        raw = query.get(name)
        if raw is None:
            return bool(default)
        return str(raw).lower() in ("1", "true", "yes", "on")

    def _serve_static(self, relative: str, missing_ok: bool = False) -> None:
        root = os.path.realpath(self.service.static_dir)
        target = os.path.realpath(os.path.join(root, relative))
        if not (target == root or target.startswith(root + os.sep)):
            raise APIError(404, "文件不存在")
        if not os.path.isfile(target):
            if missing_ok:
                self.send_response(204)
                self.end_headers()
                return
            raise APIError(404, "文件不存在")
        ctype = mimetypes.guess_type(target)[0] or "application/octet-stream"
        if target.endswith(".js"):
            ctype = "application/javascript; charset=utf-8"
        elif target.endswith(".css"):
            ctype = "text/css; charset=utf-8"
        elif target.endswith(".html"):
            ctype = "text/html; charset=utf-8"
        with open(target, "rb") as fh:
            body = fh.read()
        self.send_response(200)
        self.send_header("Content-Type", ctype)
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Cache-Control", "no-cache")
        self.send_header("X-Content-Type-Options", "nosniff")
        self.end_headers()
        self.wfile.write(body)


class GMServer(ThreadingHTTPServer):
    allow_reuse_address = True
    daemon_threads = True

    def __init__(self, addr, service: GMService, handler=GMRequestHandler):
        super().__init__(addr, handler)
        self.service = service

    def start_background(self) -> threading.Thread:
        thread = threading.Thread(
            target=self.serve_forever, daemon=True, name="gm-http"
        )
        thread.start()
        return thread


def resolve_bind(cfg: dict | None) -> tuple[str, int]:
    gm = (cfg or {}).get("gm") or {}
    bind = os.environ.get("ZJH_GM_BIND") or gm.get("bind", "127.0.0.1")
    port = int(os.environ.get("ZJH_GM_PORT") or gm.get("port", 29080))
    return str(bind), port


def build_server(
    cfg: dict,
    store,
    *,
    game=None,
    scenes=None,
    base_dir: str | None = None,
    config_dir: str | None = None,
    address: tuple[str, int] | None = None,
) -> GMServer:
    auth = GMAuth(cfg)
    service = GMService(
        cfg, store, auth=auth, game=game, scenes=scenes,
        base_dir=base_dir, config_dir=config_dir,
    )
    return GMServer(address or resolve_bind(cfg), service)


__all__ = [
    "APIError",
    "GMRequestHandler",
    "GMServer",
    "build_server",
    "resolve_bind",
]
