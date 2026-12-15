"""GM 鉴权：配置账号密码 + Bearer/Cookie Token + 按 IP 登录失败限流。

Token 只存内存：GM 服务重启即失效，避免把长期凭证落到磁盘。
账号密码支持环境变量覆盖（ZJH_GM_USER / ZJH_GM_PASSWORD），部署时无需改配置文件。
"""

from __future__ import annotations

import hmac
import os
import secrets
import threading
import time


class GMAuth:
    def __init__(self, cfg: dict | None = None):
        gm = (cfg or {}).get("gm") or {}
        self.username = os.environ.get("ZJH_GM_USER") or gm.get("username", "admin")
        self.password = (
            os.environ.get("ZJH_GM_PASSWORD") or gm.get("password", "change_me_zjh_gm")
        )
        self.token_ttl = int(gm.get("token_ttl_seconds", 43200))
        self.max_failures = int(gm.get("max_login_failures", 10))
        self.failure_window = int(gm.get("failure_window_seconds", 300))
        self.lockout_seconds = int(gm.get("lockout_seconds", 60))
        self._tokens: dict[str, dict] = {}
        self._failures: dict[str, dict] = {}
        self._lock = threading.Lock()

    # ---------- 登录 ----------

    def _prune_failures(self, ip: str, now: int) -> dict:
        entry = self._failures.get(ip)
        if entry is None:
            entry = {"stamps": [], "blocked_until": 0}
            self._failures[ip] = entry
        entry["stamps"] = [
            stamp for stamp in entry["stamps"] if now - int(stamp) <= self.failure_window
        ]
        return entry

    def login(self, username: str, password: str, ip: str = "") -> dict:
        now = int(time.time())
        ip = ip or "unknown"
        with self._lock:
            entry = self._prune_failures(ip, now)
            if int(entry["blocked_until"]) > now:
                return {
                    "ok": False,
                    "locked": True,
                    "retry_after": int(entry["blocked_until"]) - now,
                    "error": "登录失败次数过多，请稍后再试",
                }
            user_ok = hmac.compare_digest(str(username or ""), str(self.username))
            pass_ok = hmac.compare_digest(str(password or ""), str(self.password))
            if not (user_ok and pass_ok):
                entry["stamps"].append(now)
                if len(entry["stamps"]) >= self.max_failures:
                    entry["blocked_until"] = now + self.lockout_seconds
                    entry["stamps"] = []
                return {"ok": False, "locked": False, "error": "账号或密码错误"}
            entry["stamps"] = []
            entry["blocked_until"] = 0
            token = secrets.token_urlsafe(32)
            expires_at = now + self.token_ttl
            self._tokens[token] = {
                "username": self.username,
                "created_at": now,
                "expires_at": expires_at,
            }
            return {
                "ok": True,
                "token": token,
                "expires_at": expires_at,
                "username": self.username,
            }

    # ---------- Token ----------

    def verify(self, token: str | None) -> str | None:
        if not token:
            return None
        now = int(time.time())
        with self._lock:
            entry = self._tokens.get(str(token))
            if entry is None:
                return None
            if int(entry["expires_at"]) <= now:
                self._tokens.pop(str(token), None)
                return None
            return str(entry["username"])

    def logout(self, token: str | None) -> None:
        if not token:
            return
        with self._lock:
            self._tokens.pop(str(token), None)

    def info(self, token: str | None) -> dict | None:
        if not token:
            return None
        with self._lock:
            entry = self._tokens.get(str(token))
            return dict(entry) if entry is not None else None
