"""兼容转发：实现已迁到 `core/db.py`（PLAN §6.2 core/db）。"""

from __future__ import annotations

from core.db import (  # noqa: F401
    log,
    ROLES_DDL,
    INVENTORY_DDL,
    QUESTS_DDL,
    ROLE_MIGRATION,
    OPTIONAL_ROLE_COLUMNS,
    Store,
)
from core.db import (  # noqa: F401
    _json_value,
    _json_obj,
    _goods_extra,
    _progress_list,
)

__all__ = [
    "log",
    "ROLES_DDL",
    "INVENTORY_DDL",
    "QUESTS_DDL",
    "ROLE_MIGRATION",
    "OPTIONAL_ROLE_COLUMNS",
    "Store",
]
