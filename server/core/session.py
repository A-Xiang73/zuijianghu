"""§6.2 core/session：连接上下文常量与心跳参数。

心跳：§2.3-5 每 25–30s 下发 Cmd 1，payload 单字节 0；间隔可用
config.json 的 heartbeat_seconds 覆盖，<=0 关闭。
"""

from __future__ import annotations

DEFAULT_HEARTBEAT_SECONDS = 25.0
HEARTBEAT_CMD = 1
HEARTBEAT_PAYLOAD = b"\x00"


def heartbeat_interval(cfg) -> float:
    try:
        return float((cfg or {}).get("heartbeat_seconds", DEFAULT_HEARTBEAT_SECONDS))
    except (AttributeError, TypeError, ValueError):
        return DEFAULT_HEARTBEAT_SECONDS


__all__ = [
    "DEFAULT_HEARTBEAT_SECONDS",
    "HEARTBEAT_CMD",
    "HEARTBEAT_PAYLOAD",
    "heartbeat_interval",
]
