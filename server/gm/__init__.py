"""《醉江湖》GM 管理后台：零第三方依赖的 HTTP 服务与业务层。"""

from __future__ import annotations

__all__ = ["GMAuth", "GMService", "GMServer", "resolve_bind"]


def __getattr__(name: str):
    if name == "GMAuth":
        from .auth import GMAuth

        return GMAuth
    if name == "GMService":
        from .service import GMService

        return GMService
    if name in ("GMServer", "resolve_bind"):
        from . import server as http_server

        return getattr(http_server, name)
    raise AttributeError(name)
