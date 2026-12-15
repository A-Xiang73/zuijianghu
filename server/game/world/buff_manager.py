"""战斗 Buff 生效、属性加成与定时过期管理器。"""

from __future__ import annotations

import threading
import time
from dataclasses import dataclass


@dataclass
class ActiveBuff:
    buff_id: int
    name: str
    atk_bonus: int = 0
    def_bonus: int = 0
    expires_at: float = 0.0
    icon_id: int = 1001
    buff_type: int = 1
    stacks: int = 1


class BuffManager:
    """线程安全的角色 Buff 容器；配合 Cmd 141 实现属性加成与定时失效。"""

    def __init__(self) -> None:
        self._lock = threading.Lock()
        self._by_role: dict[int, dict[int, ActiveBuff]] = {}

    def apply(
        self,
        role_id: int,
        buff_id: int,
        name: str,
        *,
        duration_sec: float = 15.0,
        atk_bonus: int = 0,
        def_bonus: int = 0,
        icon_id: int = 1001,
        buff_type: int = 1,
        now: float | None = None,
    ) -> tuple[ActiveBuff, bool]:
        """施加或刷新 Buff；返回 (buff, is_new)。"""
        rid = int(role_id)
        bid = int(buff_id)
        t = time.monotonic() if now is None else float(now)
        with self._lock:
            bucket = self._by_role.setdefault(rid, {})
            existing = bucket.get(bid)
            is_new = existing is None
            stacks = min(5, existing.stacks + 1) if existing is not None else 1
            buff = ActiveBuff(
                buff_id=bid,
                name=str(name),
                atk_bonus=int(atk_bonus),
                def_bonus=int(def_bonus),
                expires_at=t + max(0.1, float(duration_sec)),
                icon_id=int(icon_id),
                buff_type=int(buff_type),
                stacks=stacks,
            )
            bucket[bid] = buff
            return buff, is_new

    def bonus_for(self, role_id: int, now: float | None = None) -> tuple[int, int]:
        """返回指定角色当前有效 Buff 提供的 (atk_bonus, def_bonus)。"""
        t = time.monotonic() if now is None else float(now)
        atk, dfn = 0, 0
        with self._lock:
            bucket = self._by_role.get(int(role_id))
            if not bucket:
                return 0, 0
            for b in bucket.values():
                if b.expires_at > t:
                    atk += b.atk_bonus
                    dfn += b.def_bonus
        return atk, dfn

    def active_buffs(self, role_id: int, now: float | None = None) -> list[ActiveBuff]:
        t = time.monotonic() if now is None else float(now)
        with self._lock:
            bucket = self._by_role.get(int(role_id))
            if not bucket:
                return []
            return [b for b in bucket.values() if b.expires_at > t]

    def collect_expired(self, now: float | None = None) -> list[tuple[int, ActiveBuff]]:
        """弹出并返回所有已过期的 (role_id, ActiveBuff)。"""
        t = time.monotonic() if now is None else float(now)
        expired: list[tuple[int, ActiveBuff]] = []
        with self._lock:
            empty_roles: list[int] = []
            for rid, bucket in self._by_role.items():
                dead_ids = [bid for bid, b in bucket.items() if b.expires_at <= t]
                for bid in dead_ids:
                    expired.append((rid, bucket.pop(bid)))
                if not bucket:
                    empty_roles.append(rid)
            for rid in empty_roles:
                self._by_role.pop(rid, None)
        return expired

    def clear_role(self, role_id: int) -> list[ActiveBuff]:
        with self._lock:
            bucket = self._by_role.pop(int(role_id), None)
            return list(bucket.values()) if bucket else []
