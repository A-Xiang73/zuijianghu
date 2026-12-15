"""SQLite 账号 / 角色存档，表结构对齐 PLAN §6.3.

目标列名：
  roles(role_id, uid, name, job, sex, hair_id, face_id, grade, exp, money,
        hp, max_hp, mp, max_mp, scene_id, map_x, map_y,
        equips_json, skills_json, keymap_json, deleted)
  inventory(id, role_id, bag_type, slot_idx, goods_id, num, extra_json)
  role_quests(role_id, quest_id, state, progress_json)

老库（roles.id / bag / role_quests.progress）在 `_init` 里原地迁移，数据不丢：
roles 重建并改名映射；bag 行展开进 inventory 后删旧表；
role_quests.progress 转成 `[n]` 写入 progress_json。
created_at / updated_at 是计划外的时间戳，保留用于排障与排序。
"""

from __future__ import annotations

import json
import logging
import os
import sqlite3
import threading
import time
from typing import Any

from zjh.constants import BIRTH_X, BIRTH_Y


log = logging.getLogger("zjh.db")


ROLES_DDL = """CREATE TABLE IF NOT EXISTS roles(
    role_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    uid          INTEGER NOT NULL,
    name         TEXT UNIQUE NOT NULL,
    job          INTEGER NOT NULL DEFAULT 0,
    sex          INTEGER NOT NULL DEFAULT 0,
    hair_id      INTEGER NOT NULL DEFAULT 0,
    face_id      INTEGER NOT NULL DEFAULT 0,
    grade        INTEGER NOT NULL DEFAULT 1,
    exp          INTEGER NOT NULL DEFAULT 0,
    money        INTEGER NOT NULL DEFAULT 0,
    hp           INTEGER NOT NULL DEFAULT 200,
    max_hp       INTEGER NOT NULL DEFAULT 200,
    mp           INTEGER NOT NULL DEFAULT 100,
    max_mp       INTEGER NOT NULL DEFAULT 100,
    scene_id     INTEGER NOT NULL DEFAULT 1001,
    map_x        INTEGER NOT NULL DEFAULT 400,
    map_y        INTEGER NOT NULL DEFAULT 400,
    equips_json  TEXT NOT NULL DEFAULT '{}',
    skills_json  TEXT NOT NULL DEFAULT '[]',
    keymap_json  TEXT NOT NULL DEFAULT '{}',
    unbind_gold  INTEGER NOT NULL DEFAULT 0,
    lijin        INTEGER NOT NULL DEFAULT 0,
    jifen        INTEGER NOT NULL DEFAULT 0,
    bind_gold    INTEGER NOT NULL DEFAULT 0,
    hide_helmet  INTEGER NOT NULL DEFAULT 0,
    bag_slots_json TEXT NOT NULL DEFAULT '{}',
    deleted      INTEGER NOT NULL DEFAULT 0,
    created_at   INTEGER NOT NULL DEFAULT 0,
    updated_at   INTEGER NOT NULL DEFAULT 0
)"""

INVENTORY_DDL = """CREATE TABLE IF NOT EXISTS inventory(
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    role_id     INTEGER NOT NULL,
    bag_type    INTEGER NOT NULL,
    slot_idx    INTEGER NOT NULL,
    goods_id    INTEGER NOT NULL,
    num         INTEGER NOT NULL DEFAULT 1,
    extra_json  TEXT NOT NULL DEFAULT '{}',
    UNIQUE(role_id, bag_type, slot_idx)
)"""

QUESTS_DDL = """CREATE TABLE IF NOT EXISTS role_quests(
    role_id       INTEGER NOT NULL,
    quest_id      INTEGER NOT NULL,
    state         INTEGER NOT NULL DEFAULT 0,
    progress_json TEXT NOT NULL DEFAULT '[]',
    updated_at    INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY(role_id, quest_id)
)"""

# GM 后台：账号封禁 / 禁言列。老库原地 ALTER，不重建表、不动已有数据。
ACCOUNT_OPTIONAL_COLUMNS = {
    "banned_until": "INTEGER NOT NULL DEFAULT 0",
    "ban_reason": "TEXT NOT NULL DEFAULT ''",
    "muted_until": "INTEGER NOT NULL DEFAULT 0",
}

AUDIT_DDL = """CREATE TABLE IF NOT EXISTS gm_audit_logs(
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    operator    TEXT NOT NULL,
    action      TEXT NOT NULL,
    target_type TEXT NOT NULL DEFAULT '',
    target_id   TEXT NOT NULL DEFAULT '',
    detail_json TEXT NOT NULL DEFAULT '{}',
    remote_ip   TEXT NOT NULL DEFAULT '',
    ok          INTEGER NOT NULL DEFAULT 1,
    created_at  INTEGER NOT NULL
)"""

AUDIT_INDEX = (
    "CREATE INDEX IF NOT EXISTS idx_gm_audit_created "
    "ON gm_audit_logs(created_at DESC)"
)

RELATIONS_DDL = """CREATE TABLE IF NOT EXISTS role_relations(
    role_id    INTEGER NOT NULL,
    target_id  INTEGER NOT NULL,
    rel_type   INTEGER NOT NULL DEFAULT 0,
    created_at INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY(role_id, target_id, rel_type)
)"""

MAILS_DDL = """CREATE TABLE IF NOT EXISTS role_mails(
    mail_id           INTEGER PRIMARY KEY AUTOINCREMENT,
    to_role_id        INTEGER NOT NULL,
    from_role_id      INTEGER NOT NULL DEFAULT 0,
    from_name         TEXT NOT NULL DEFAULT '系统',
    title             TEXT NOT NULL DEFAULT '',
    content           TEXT NOT NULL DEFAULT '',
    attach_goods_json TEXT NOT NULL DEFAULT '[]',
    attach_money      INTEGER NOT NULL DEFAULT 0,
    is_locked         INTEGER NOT NULL DEFAULT 0,
    is_read           INTEGER NOT NULL DEFAULT 0,
    created_at        INTEGER NOT NULL DEFAULT 0
)"""

DEPOT_DDL = """CREATE TABLE IF NOT EXISTS role_depot(
    role_id    INTEGER NOT NULL,
    slot_idx   INTEGER NOT NULL,
    bag_type   INTEGER NOT NULL DEFAULT 0,
    goods_id   INTEGER NOT NULL,
    num        INTEGER NOT NULL DEFAULT 1,
    extra_json TEXT NOT NULL DEFAULT '{}',
    PRIMARY KEY(role_id, slot_idx)
)"""

TITLES_DDL = """CREATE TABLE IF NOT EXISTS role_titles(
    role_id    INTEGER NOT NULL,
    title_id   INTEGER NOT NULL,
    name       TEXT NOT NULL,
    quality    INTEGER NOT NULL DEFAULT 0,
    active     INTEGER NOT NULL DEFAULT 0,
    created_at INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY(role_id, title_id)
)"""

AUCTIONS_DDL = """CREATE TABLE IF NOT EXISTS auctions(
    auction_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    seller_id    INTEGER NOT NULL,
    seller_name  TEXT NOT NULL,
    buyer_id     INTEGER NOT NULL DEFAULT 0,
    buyer_name   TEXT NOT NULL DEFAULT '',
    bag_type     INTEGER NOT NULL DEFAULT 0,
    goods_id     INTEGER NOT NULL,
    num          INTEGER NOT NULL DEFAULT 1,
    item_json    TEXT NOT NULL DEFAULT '{}',
    bid_price    INTEGER NOT NULL DEFAULT 100,
    buyout_price INTEGER NOT NULL DEFAULT 200,
    expires_at   INTEGER NOT NULL DEFAULT 0,
    status       INTEGER NOT NULL DEFAULT 0,
    created_at   INTEGER NOT NULL DEFAULT 0
)"""

CLANS_DDL = """CREATE TABLE IF NOT EXISTS clans(
    clan_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    name       TEXT UNIQUE NOT NULL,
    leader_id  INTEGER NOT NULL,
    level      INTEGER NOT NULL DEFAULT 1,
    bank_roll  INTEGER NOT NULL DEFAULT 1000,
    liveness   INTEGER NOT NULL DEFAULT 100,
    bulletin   TEXT NOT NULL DEFAULT '',
    created_at INTEGER NOT NULL DEFAULT 0
)"""

CLAN_MEMBERS_DDL = """CREATE TABLE IF NOT EXISTS clan_members(
    clan_id   INTEGER NOT NULL,
    role_id   INTEGER UNIQUE NOT NULL,
    duty      INTEGER NOT NULL DEFAULT 0,
    honor     INTEGER NOT NULL DEFAULT 0,
    joined_at INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY(clan_id, role_id)
)"""

GANGS_DDL = """CREATE TABLE IF NOT EXISTS gangs(
    gang_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    name       TEXT UNIQUE NOT NULL,
    nick_name  TEXT NOT NULL DEFAULT '',
    leader_id  INTEGER NOT NULL,
    level      INTEGER NOT NULL DEFAULT 1,
    bank_roll  INTEGER NOT NULL DEFAULT 2000,
    created_at INTEGER NOT NULL DEFAULT 0
)"""

GANG_MEMBERS_DDL = """CREATE TABLE IF NOT EXISTS gang_members(
    gang_id   INTEGER NOT NULL,
    role_id   INTEGER UNIQUE NOT NULL,
    duty      INTEGER NOT NULL DEFAULT 0,
    honor     INTEGER NOT NULL DEFAULT 0,
    joined_at INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY(gang_id, role_id)
)"""

BONDS_DDL = """CREATE TABLE IF NOT EXISTS role_bonds(
    bond_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    bond_type  INTEGER NOT NULL,
    role_a     INTEGER NOT NULL,
    role_b     INTEGER NOT NULL,
    title      TEXT NOT NULL DEFAULT '',
    created_at INTEGER NOT NULL DEFAULT 0
)"""

ROLE_KV_DDL = """CREATE TABLE IF NOT EXISTS role_kv(
    role_id    INTEGER NOT NULL,
    ns         TEXT NOT NULL,
    k          TEXT NOT NULL,
    val_json   TEXT NOT NULL DEFAULT '{}',
    updated_at INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY(role_id, ns, k)
)"""

# (目标列, 老库列, 老库缺列时的字面量)
ROLE_MIGRATION = (
    ("role_id", "id", "NULL"),
    ("uid", "uid", "0"),
    ("name", "name", "''"),
    ("job", "job", "0"),
    ("sex", "sex", "0"),
    ("hair_id", "hair_id", "0"),
    ("face_id", "face_id", "0"),
    ("grade", "grade", "1"),
    ("exp", "exp", "0"),
    ("money", "money", "0"),
    ("hp", "hp", "200"),
    ("max_hp", "max_hp", "200"),
    ("mp", "mp", "100"),
    ("max_mp", "max_mp", "100"),
    ("scene_id", "map_id", "1001"),
    ("map_x", "x", "400"),
    ("map_y", "y", "400"),
    ("equips_json", "equip", "'{}'"),
    ("skills_json", "skills", "'[]'"),
    ("keymap_json", None, "'{}'"),
    ("unbind_gold", None, "0"),
    ("hide_helmet", None, "0"),
    ("bag_slots_json", None, "'{}'"),
    ("deleted", None, "0"),
    ("created_at", "created_at", "0"),
    ("updated_at", "updated_at", "0"),
)

OPTIONAL_ROLE_COLUMNS = {
    "hair_id": "INTEGER NOT NULL DEFAULT 0",
    "face_id": "INTEGER NOT NULL DEFAULT 0",
    "equips_json": "TEXT NOT NULL DEFAULT '{}'",
    "skills_json": "TEXT NOT NULL DEFAULT '[]'",
    "keymap_json": "TEXT NOT NULL DEFAULT '{}'",
    "unbind_gold": "INTEGER NOT NULL DEFAULT 0",
    "lijin": "INTEGER NOT NULL DEFAULT 0",
    "jifen": "INTEGER NOT NULL DEFAULT 0",
    "bind_gold": "INTEGER NOT NULL DEFAULT 0",
    "hide_helmet": "INTEGER NOT NULL DEFAULT 0",
    "bag_slots_json": "TEXT NOT NULL DEFAULT '{}'",
    "deleted": "INTEGER NOT NULL DEFAULT 0",
    "created_at": "INTEGER NOT NULL DEFAULT 0",
    "updated_at": "INTEGER NOT NULL DEFAULT 0",
}

# 新号初始金元宝：包裹扩容（39 金元宝 / 5 格）必须有可玩的起点，
# 否则玩家永远买不起、功能等于不存在。同时用于老库补列时一次性发放。
DEFAULT_UNBIND_GOLD = 500

# 新号初始礼金：原服礼金商店（礼金道具 50~500）是前期强化材料的主要来源，
# 0 礼金等于商店开了也买不动。300 够买一轮升级符，后续靠每周领取补。
DEFAULT_ROLE_LIJIN = 300

# 新角色起始银两：经济从零开始，银两靠打怪/任务赚。旧值 1000 是白送的启动资金。
DEFAULT_ROLE_MONEY = 0


class Store:
    def __init__(self, path: str):
        os.makedirs(os.path.dirname(os.path.abspath(path)), exist_ok=True)
        self.path = path
        self._lock = threading.Lock()
        self._conn = sqlite3.connect(path, check_same_thread=False)
        self._conn.row_factory = sqlite3.Row
        self._conn.execute("PRAGMA journal_mode=WAL")
        self._init()

    # ---------- schema ----------

    def _init(self) -> None:
        with self._lock, self._conn:
            self._conn.execute(
                """CREATE TABLE IF NOT EXISTS accounts(
                    uid INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT UNIQUE NOT NULL,
                    password TEXT NOT NULL,
                    created_at INTEGER NOT NULL
                )"""
            )
            self._migrate_accounts()
            self._conn.execute(AUDIT_DDL)
            self._conn.execute(AUDIT_INDEX)
            self._conn.execute(RELATIONS_DDL)
            self._conn.execute(MAILS_DDL)
            self._conn.execute(DEPOT_DDL)
            self._conn.execute(TITLES_DDL)
            self._conn.execute(AUCTIONS_DDL)
            self._conn.execute(CLANS_DDL)
            self._conn.execute(CLAN_MEMBERS_DDL)
            self._conn.execute(GANGS_DDL)
            self._conn.execute(GANG_MEMBERS_DDL)
            self._conn.execute(BONDS_DDL)
            self._conn.execute(ROLE_KV_DDL)
            self._migrate_roles()
            self._migrate_bag()
            self._migrate_quests()
            try:
                self._conn.execute(
                    "CREATE UNIQUE INDEX IF NOT EXISTS idx_roles_name ON roles(name)"
                )
            except sqlite3.IntegrityError:
                # 旧库里已有重名数据时不阻塞启动，创建时再按查询判重。
                pass

    def _table_exists(self, name: str) -> bool:
        return (
            self._conn.execute(
                "SELECT 1 FROM sqlite_master WHERE type='table' AND name=?", (name,)
            ).fetchone()
            is not None
        )

    def _columns(self, table: str) -> set[str]:
        return {
            row["name"]
            for row in self._conn.execute("PRAGMA table_info(%s)" % table).fetchall()
        }

    def _migrate_accounts(self) -> None:
        """accounts 补封禁 / 禁言列；老库直接 ALTER，已有数据零丢失。"""
        have = self._columns("accounts")
        for name, decl in ACCOUNT_OPTIONAL_COLUMNS.items():
            if name not in have:
                self._conn.execute(
                    "ALTER TABLE accounts ADD COLUMN %s %s" % (name, decl)
                )

    def _migrate_roles(self) -> None:
        if not self._table_exists("roles"):
            self._conn.execute(ROLES_DDL)
        have = self._columns("roles")
        if "role_id" not in have:
            # 老库：roles.id / map_id / x / y / equip / skills
            self._conn.execute("ALTER TABLE roles RENAME TO roles_legacy")
            self._conn.execute(ROLES_DDL)
        else:
            added: list[str] = []
            for name, decl in OPTIONAL_ROLE_COLUMNS.items():
                if name not in have:
                    self._conn.execute("ALTER TABLE roles ADD COLUMN %s %s" % (name, decl))
                    added.append(name)
            # 老角色补列后金元宝是 0，扩容功能会永远提示钱不够；补列时一次性发
            # 初始额度，保证老号与新号体验一致（只在本列首次加入时执行）。
            if "unbind_gold" in added:
                self._conn.execute(
                    "UPDATE roles SET unbind_gold=? WHERE unbind_gold=0",
                    (DEFAULT_UNBIND_GOLD,),
                )
            if "lijin" in added:
                self._conn.execute(
                    "UPDATE roles SET lijin=? WHERE lijin=0",
                    (DEFAULT_ROLE_LIJIN,),
                )
        # 上次迁移中途失败会留下 roles_legacy：这里续做，保证老数据不丢。
        if self._table_exists("roles_legacy"):
            self._import_legacy_roles()
            self._conn.execute("DROP TABLE roles_legacy")
            self._conn.execute(
                "UPDATE roles SET unbind_gold=? WHERE unbind_gold=0",
                (DEFAULT_UNBIND_GOLD,),
            )

    def _import_legacy_roles(self) -> None:
        """逐行搬运老 roles；重名自动加 `#role_id` 后缀以满足 name UNIQUE。"""
        have = self._columns("roles_legacy")
        targets = ", ".join(col for col, _src, _lit in ROLE_MIGRATION)
        exprs = ", ".join(
            "?" if col == "name" else (src if src in have else lit)
            for col, src, lit in ROLE_MIGRATION
        )
        order = "id" if "id" in have else "rowid"
        rows = self._conn.execute(
            "SELECT rowid AS _rid, * FROM roles_legacy ORDER BY %s" % order
        ).fetchall()
        used = {
            row["name"]
            for row in self._conn.execute("SELECT name FROM roles").fetchall()
        }
        for row in rows:
            raw = row["name"] if "name" in have else None
            base = (str(raw).strip() if raw else "") or "role"
            name = base
            if name in used:
                rid = row["id"] if "id" in have else row["_rid"]
                name = "%s#%d" % (base, int(rid))
                k = 2
                while name in used:
                    name = "%s#%d_%d" % (base, int(rid), k)
                    k += 1
                log.info("roles 迁移：重名 %r -> %r", base, name)
            self._conn.execute(
                "INSERT INTO roles(%s) SELECT %s FROM roles_legacy WHERE rowid=?" % (targets, exprs),
                (name, row["_rid"]),
            )
            used.add(name)

    def _migrate_bag(self) -> None:
        if self._table_exists("inventory"):
            if self._table_exists("bag"):
                self._conn.execute("DROP TABLE bag")
            return
        self._conn.execute(INVENTORY_DDL)
        if not self._table_exists("bag"):
            return
        cols = self._columns("bag")
        slot_col = "slot" if "slot" in cols else "slot_idx"
        rows = self._conn.execute(
            "SELECT role_id, bag_type, %s AS slot, goods FROM bag" % slot_col
        ).fetchall()
        for row in rows:
            goods = _json_obj(row["goods"])
            self._conn.execute(
                "INSERT INTO inventory(role_id,bag_type,slot_idx,goods_id,num,extra_json)"
                " VALUES(?,?,?,?,?,?)",
                (
                    int(row["role_id"]),
                    int(row["bag_type"]),
                    int(row["slot"]),
                    int(goods.get("id", 0)),
                    int(goods.get("num", 1)),
                    json.dumps(_goods_extra(goods), ensure_ascii=False),
                ),
            )
        self._conn.execute("DROP TABLE bag")

    def _migrate_quests(self) -> None:
        if not self._table_exists("role_quests"):
            self._conn.execute(QUESTS_DDL)
            return
        have = self._columns("role_quests")
        if "progress_json" not in have:
            self._conn.execute(
                "ALTER TABLE role_quests ADD COLUMN progress_json TEXT NOT NULL DEFAULT '[]'"
            )
            if "progress" in have:
                self._conn.execute(
                    "UPDATE role_quests SET progress_json = '[' || progress || ']'"
                )
        if "progress" in have:
            self._conn.execute("ALTER TABLE role_quests RENAME TO role_quests_legacy")
            self._conn.execute(QUESTS_DDL)
            self._conn.execute(
                "INSERT INTO role_quests(role_id,quest_id,state,progress_json,updated_at)"
                " SELECT role_id,quest_id,state,progress_json,updated_at FROM role_quests_legacy"
            )
            self._conn.execute("DROP TABLE role_quests_legacy")

    # ---------- accounts ----------

    def login_or_create(self, username: str, password: str) -> int:
        username = (username or "").strip() or f"guest_{int(time.time() * 1000)}"
        with self._lock, self._conn:
            row = self._conn.execute(
                "SELECT uid FROM accounts WHERE username=?", (username,)
            ).fetchone()
            if row:
                return int(row["uid"])
            cur = self._conn.execute(
                "INSERT INTO accounts(username, password, created_at) VALUES(?,?,?)",
                (username, password or "", int(time.time())),
            )
            return int(cur.lastrowid)

    def verify(self, username: str, password: str) -> tuple[bool, int]:
        """校验账号密码，返回 (账号是否存在, uid)。

        密码不匹配时 uid 返回 0，调用方据此下发 resultCode=0 + 错误文案；
        账号不存在返回 (False, 0)，由调用方决定是否自动建号（登录）或报错（注册）。
        """
        username = (username or "").strip()
        if not username:
            return False, 0
        with self._lock:
            row = self._conn.execute(
                "SELECT uid, password FROM accounts WHERE username=?", (username,)
            ).fetchone()
        if row is None:
            return False, 0
        if (row["password"] or "") != (password or ""):
            return True, 0
        return True, int(row["uid"])

    def account(self, uid: int) -> sqlite3.Row | None:
        with self._lock:
            return self._conn.execute(
                "SELECT * FROM accounts WHERE uid=?", (uid,)
            ).fetchone()

    # ---------- GM：账号 ----------

    @staticmethod
    def _ban_active(until: int, now: int) -> bool:
        return int(until) == -1 or int(until) > now

    def list_accounts(
        self, q: str = "", page: int = 1, page_size: int = 20
    ) -> dict:
        page = max(1, int(page))
        page_size = max(1, min(200, int(page_size)))
        q = (q or "").strip()
        where = ""
        params: list[Any] = []
        if q:
            where = "WHERE a.username LIKE ?"
            params.append(f"%{q}%")
        with self._lock:
            total = int(
                self._conn.execute(
                    "SELECT COUNT(*) AS n FROM accounts a " + where, params
                ).fetchone()["n"]
            )
            rows = self._conn.execute(
                "SELECT a.*, (SELECT COUNT(*) FROM roles r"
                " WHERE r.uid=a.uid AND r.deleted=0) AS role_count"
                " FROM accounts a " + where + " ORDER BY a.uid LIMIT ? OFFSET ?",
                params + [page_size, (page - 1) * page_size],
            ).fetchall()
        now = int(time.time())
        items: list[dict] = []
        for row in rows:
            item = dict(row)
            # GM 后台只展示账号资料，密码永不出库到 API / 前端。
            item.pop("password", None)
            banned = int(item.get("banned_until") or 0)
            muted = int(item.get("muted_until") or 0)
            item["ban_active"] = self._ban_active(banned, now)
            item["mute_active"] = self._ban_active(muted, now)
            items.append(item)
        return {"total": total, "page": page, "page_size": page_size, "items": items}

    def set_account_ban(self, uid: int, banned_until: int, reason: str = "") -> bool:
        with self._lock, self._conn:
            cur = self._conn.execute(
                "UPDATE accounts SET banned_until=?, ban_reason=? WHERE uid=?",
                (int(banned_until), (reason or "")[:200], int(uid)),
            )
            return cur.rowcount > 0

    def set_account_mute(self, uid: int, muted_until: int) -> bool:
        with self._lock, self._conn:
            cur = self._conn.execute(
                "UPDATE accounts SET muted_until=? WHERE uid=?",
                (int(muted_until), int(uid)),
            )
            return cur.rowcount > 0

    def reset_account_password(self, uid: int, new_password: str) -> bool:
        with self._lock, self._conn:
            cur = self._conn.execute(
                "UPDATE accounts SET password=? WHERE uid=?",
                (str(new_password or ""), int(uid)),
            )
            return cur.rowcount > 0

    # ---------- GM：角色 ----------

    GM_ROLE_FIELDS = (
        "grade", "exp", "money", "unbind_gold", "hp", "max_hp",
        "mp", "max_mp", "scene_id", "map_x", "map_y", "job", "sex", "name",
    )

    def list_roles(
        self,
        q: str = "",
        uid: int | None = None,
        include_deleted: bool = False,
        page: int = 1,
        page_size: int = 20,
    ) -> dict:
        page = max(1, int(page))
        page_size = max(1, min(200, int(page_size)))
        q = (q or "").strip()
        clauses: list[str] = []
        params: list[Any] = []
        if not include_deleted:
            clauses.append("r.deleted=0")
        if uid is not None:
            clauses.append("r.uid=?")
            params.append(int(uid))
        if q:
            clauses.append(
                "(r.name LIKE ? OR a.username LIKE ? OR CAST(r.role_id AS TEXT) LIKE ?)"
            )
            params.extend([f"%{q}%", f"%{q}%", f"%{q}%"])
        where = ("WHERE " + " AND ".join(clauses)) if clauses else ""
        with self._lock:
            total = int(
                self._conn.execute(
                    "SELECT COUNT(*) AS n FROM roles r"
                    " LEFT JOIN accounts a ON a.uid=r.uid " + where,
                    params,
                ).fetchone()["n"]
            )
            rows = self._conn.execute(
                "SELECT r.*, a.username FROM roles r"
                " LEFT JOIN accounts a ON a.uid=r.uid " + where
                + " ORDER BY r.role_id LIMIT ? OFFSET ?",
                params + [page_size, (page - 1) * page_size],
            ).fetchall()
        return {
            "total": total,
            "page": page,
            "page_size": page_size,
            "items": [dict(row) for row in rows],
        }

    def role_any(self, role_id: int) -> sqlite3.Row | None:
        """按 role_id 取角色（含软删），GM 详情 / 恢复用。"""
        with self._lock:
            return self._conn.execute(
                "SELECT r.*, a.username FROM roles r"
                " LEFT JOIN accounts a ON a.uid=r.uid WHERE r.role_id=?",
                (int(role_id),),
            ).fetchone()

    def update_role_gm(self, role_id: int, fields: dict) -> dict | None:
        """白名单更新角色字段；返回更新后的角色 dict（含用户名）。"""
        sets: list[str] = []
        vals: list[Any] = []
        for key in self.GM_ROLE_FIELDS:
            if key not in fields:
                continue
            value = fields[key]
            if key == "name":
                name = str(value or "").strip()
                if not name or len(name) > 32:
                    raise ValueError("角色名不合法（1-32 字）")
                value = name
            elif key in ("job", "sex"):
                value = int(value)
                if key == "job" and not 0 <= value < 6:
                    raise ValueError("职业编号必须为 0-5")
                if key == "sex" and value not in (0, 1):
                    raise ValueError("性别必须为 0 或 1")
            elif key in ("map_x", "map_y"):
                value = int(value)
                if not 0 <= value <= 4000:
                    raise ValueError("坐标超出范围")
            elif key == "grade":
                value = int(value)
                if not 1 <= value <= 999:
                    raise ValueError("等级必须为 1-999")
            else:
                value = int(value)
                if value < 0:
                    raise ValueError(f"{key} 不能为负数")
            sets.append(f"{key}=?")
            vals.append(value)
        if not sets:
            return None
        sets.append("updated_at=?")
        vals.append(int(time.time()))
        vals.append(int(role_id))
        try:
            with self._lock, self._conn:
                cur = self._conn.execute(
                    "UPDATE roles SET %s WHERE role_id=?" % ", ".join(sets), vals
                )
                if cur.rowcount <= 0:
                    return None
        except sqlite3.IntegrityError as exc:
            raise ValueError("角色名已存在") from exc
        row = self.role_any(role_id)
        return dict(row) if row is not None else None

    def soft_delete_role(self, role_id: int) -> bool:
        with self._lock, self._conn:
            cur = self._conn.execute(
                "UPDATE roles SET deleted=1, updated_at=? WHERE role_id=? AND deleted=0",
                (int(time.time()), int(role_id)),
            )
            return cur.rowcount > 0

    def restore_role(self, role_id: int) -> bool:
        row = self.role_any(role_id)
        if row is None:
            return False
        if int(row["deleted"]) == 0:
            return True
        with self._lock, self._conn:
            try:
                self._conn.execute(
                    "UPDATE roles SET deleted=0, updated_at=? WHERE role_id=?",
                    (int(time.time()), int(role_id)),
                )
            except sqlite3.IntegrityError as exc:
                raise ValueError("角色名已被占用，无法恢复") from exc
        return True

    def clear_bag(self, role_id: int, bag_type: int | None = None) -> int:
        with self._lock, self._conn:
            if bag_type is None:
                cur = self._conn.execute(
                    "DELETE FROM inventory WHERE role_id=?", (int(role_id),)
                )
            else:
                cur = self._conn.execute(
                    "DELETE FROM inventory WHERE role_id=? AND bag_type=?",
                    (int(role_id), int(bag_type)),
                )
            return int(cur.rowcount)

    # ---------- GM：审计 ----------

    def add_audit_log(
        self,
        operator: str,
        action: str,
        target_type: str = "",
        target_id: str = "",
        detail: Any = None,
        remote_ip: str = "",
        ok: bool = True,
    ) -> int:
        if detail is None:
            detail_json = "{}"
        elif isinstance(detail, str):
            detail_json = detail
        else:
            detail_json = json.dumps(detail, ensure_ascii=False, default=str)
        with self._lock, self._conn:
            cur = self._conn.execute(
                "INSERT INTO gm_audit_logs"
                "(operator,action,target_type,target_id,detail_json,remote_ip,ok,created_at)"
                " VALUES(?,?,?,?,?,?,?,?)",
                (
                    str(operator or ""), str(action or ""), str(target_type or ""),
                    str(target_id or ""), detail_json, str(remote_ip or ""),
                    1 if ok else 0, int(time.time()),
                ),
            )
            return int(cur.lastrowid)

    def list_audit_logs(
        self,
        action: str = "",
        target_id: str = "",
        page: int = 1,
        page_size: int = 50,
    ) -> dict:
        page = max(1, int(page))
        page_size = max(1, min(200, int(page_size)))
        clauses: list[str] = []
        params: list[Any] = []
        if action:
            clauses.append("action=?")
            params.append(str(action))
        if target_id:
            clauses.append("target_id=?")
            params.append(str(target_id))
        where = ("WHERE " + " AND ".join(clauses)) if clauses else ""
        with self._lock:
            total = int(
                self._conn.execute(
                    "SELECT COUNT(*) AS n FROM gm_audit_logs " + where, params
                ).fetchone()["n"]
            )
            rows = self._conn.execute(
                "SELECT * FROM gm_audit_logs " + where
                + " ORDER BY id DESC LIMIT ? OFFSET ?",
                params + [page_size, (page - 1) * page_size],
            ).fetchall()
        items: list[dict] = []
        for row in rows:
            item = dict(row)
            item["detail"] = _json_value(item.get("detail_json"), {})
            items.append(item)
        return {"total": total, "page": page, "page_size": page_size, "items": items}

    # ---------- GM：总览 ----------

    def stats_overview(self) -> dict:
        now = int(time.time())
        with self._lock:
            total_accounts = int(
                self._conn.execute("SELECT COUNT(*) AS n FROM accounts").fetchone()["n"]
            )
            total_roles = int(
                self._conn.execute(
                    "SELECT COUNT(*) AS n FROM roles WHERE deleted=0"
                ).fetchone()["n"]
            )
            deleted_roles = int(
                self._conn.execute(
                    "SELECT COUNT(*) AS n FROM roles WHERE deleted=1"
                ).fetchone()["n"]
            )
            banned_accounts = int(
                self._conn.execute(
                    "SELECT COUNT(*) AS n FROM accounts"
                    " WHERE banned_until=-1 OR banned_until>?",
                    (now,),
                ).fetchone()["n"]
            )
            scenes = {
                int(row["scene_id"]): int(row["n"])
                for row in self._conn.execute(
                    "SELECT scene_id, COUNT(*) AS n FROM roles"
                    " WHERE deleted=0 GROUP BY scene_id"
                ).fetchall()
            }
            totals = self._conn.execute(
                "SELECT COALESCE(SUM(money),0) AS money,"
                " COALESCE(SUM(unbind_gold),0) AS unbind_gold,"
                " COALESCE(SUM(hp),0) AS hp FROM roles WHERE deleted=0"
            ).fetchone()
        return {
            "total_accounts": total_accounts,
            "total_roles": total_roles,
            "deleted_roles": deleted_roles,
            "banned_accounts": banned_accounts,
            "scene_roles": scenes,
            "total_money": int(totals["money"]),
            "total_unbind_gold": int(totals["unbind_gold"]),
        }

    # ---------- roles ----------

    def roles(self, uid: int) -> list[sqlite3.Row]:
        with self._lock:
            return list(
                self._conn.execute(
                    "SELECT * FROM roles WHERE uid=? AND deleted=0 ORDER BY role_id",
                    (uid,),
                ).fetchall()
            )

    def role(self, role_id: int) -> sqlite3.Row | None:
        with self._lock:
            return self._conn.execute(
                "SELECT * FROM roles WHERE role_id=? AND deleted=0", (role_id,)
            ).fetchone()

    def role_by_name(self, name: str) -> sqlite3.Row | None:
        with self._lock:
            return self._conn.execute(
                "SELECT * FROM roles WHERE name=? AND deleted=0", (name,)
            ).fetchone()

    def create_role(
        self,
        uid: int,
        name: str,
        job: int,
        sex: int,
        hair_id: int = 0,
        face_id: int = 0,
    ) -> sqlite3.Row | None:
        now = int(time.time())
        with self._lock, self._conn:
            count = self._conn.execute(
                "SELECT COUNT(*) AS n FROM roles WHERE uid=? AND deleted=0", (uid,)
            ).fetchone()["n"]
            if int(count) >= 4:
                return None
            try:
                cur = self._conn.execute(
                    "INSERT INTO roles(uid,name,job,sex,grade,scene_id,map_x,map_y,"
                    "hp,mp,max_hp,max_mp,exp,money,skills_json,equips_json,keymap_json,"
                    "hair_id,face_id,unbind_gold,lijin,jifen,bind_gold,created_at,updated_at) "
                    "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                    (
                        # 1001 原服出生点 (71,133) 紧邻的 3x3 安全可行走格 (121,163)，前方即为碧桃
                        # 出生点与回城复活共用 BIRTH_X/BIRTH_Y，避免两处坐标漂移。
                        uid, name, job, sex, 1, 1001, BIRTH_X, BIRTH_Y, 100, 100,
                        100, 100, 0, DEFAULT_ROLE_MONEY, "[]", "{}", "{}", hair_id, face_id,
                        DEFAULT_UNBIND_GOLD, DEFAULT_ROLE_LIJIN, 0, 0, now, now,
                    ),
                )
            except sqlite3.IntegrityError:
                return None
            return self._conn.execute(
                "SELECT * FROM roles WHERE role_id=?", (cur.lastrowid,)
            ).fetchone()

    def delete_role(self, uid: int, role_id: int) -> bool:
        with self._lock, self._conn:
            cur = self._conn.execute(
                "DELETE FROM roles WHERE role_id=? AND uid=?", (role_id, uid)
            )
            if cur.rowcount > 0:
                self._conn.execute(
                    "DELETE FROM inventory WHERE role_id=?", (int(role_id),)
                )
                self._conn.execute(
                    "DELETE FROM role_quests WHERE role_id=?", (int(role_id),)
                )
            return cur.rowcount > 0

    def update_position(
        self, role_id: int, x: int, y: int, map_id: int | None = None
    ) -> None:
        with self._lock, self._conn:
            if map_id is None:
                self._conn.execute(
                    "UPDATE roles SET map_x=?, map_y=?, updated_at=? WHERE role_id=?",
                    (int(x), int(y), int(time.time()), role_id),
                )
            else:
                self._conn.execute(
                    "UPDATE roles SET map_x=?, map_y=?, scene_id=?, updated_at=?"
                    " WHERE role_id=?",
                    (int(x), int(y), int(map_id), int(time.time()), role_id),
                )

    def update_vitals(
        self,
        role_id: int,
        hp: int | None = None,
        mp: int | None = None,
        exp: int | None = None,
        money: int | None = None,
        grade: int | None = None,
        max_hp: int | None = None,
        max_mp: int | None = None,
        unbind_gold: int | None = None,
        lijin: int | None = None,
        jifen: int | None = None,
        bind_gold: int | None = None,
    ) -> None:
        sets: list[str] = []
        vals: list[Any] = []
        for key, value in (
            ("hp", hp), ("mp", mp), ("exp", exp), ("money", money),
            ("grade", grade), ("max_hp", max_hp), ("max_mp", max_mp),
            ("unbind_gold", unbind_gold),
            ("lijin", lijin), ("jifen", jifen), ("bind_gold", bind_gold),
        ):
            if value is not None:
                sets.append(f"{key}=?")
                vals.append(int(value))
        if not sets:
            return
        sets.append("updated_at=?")
        vals.append(int(time.time()))
        vals.append(role_id)
        with self._lock, self._conn:
            self._conn.execute(
                f"UPDATE roles SET {', '.join(sets)} WHERE role_id=?", vals
            )

    # ---------- inventory ----------

    def bag(self, role_id: int) -> dict[tuple[int, int], dict]:
        """返回 {(bag_type, slot): goods_dict}（表名 inventory，接口沿用 bag）。"""
        with self._lock:
            rows = self._conn.execute(
                "SELECT bag_type, slot_idx, goods_id, num, extra_json"
                " FROM inventory WHERE role_id=?",
                (int(role_id),),
            ).fetchall()
        out: dict[tuple[int, int], dict] = {}
        for row in rows:
            goods = {"id": int(row["goods_id"]), "num": int(row["num"])}
            goods.update(_json_obj(row["extra_json"]))
            out[(int(row["bag_type"]), int(row["slot_idx"]))] = goods
        return out

    def bag_entries(self, role_id: int, bag_type: int) -> list[tuple[int, dict]]:
        items = [
            (slot, goods)
            for (btype, slot), goods in self.bag(role_id).items()
            if btype == int(bag_type)
        ]
        return sorted(items, key=lambda pair: pair[0])

    def bag_set(self, role_id: int, bag_type: int, slot: int, goods: dict) -> None:
        with self._lock, self._conn:
            self._conn.execute(
                "INSERT OR REPLACE INTO inventory"
                "(role_id,bag_type,slot_idx,goods_id,num,extra_json) VALUES(?,?,?,?,?,?)",
                (
                    int(role_id), int(bag_type), int(slot),
                    int(goods.get("id", 0)), int(goods.get("num", 1)),
                    json.dumps(_goods_extra(goods), ensure_ascii=False),
                ),
            )

    def bag_delete(self, role_id: int, bag_type: int, slot: int) -> None:
        with self._lock, self._conn:
            self._conn.execute(
                "DELETE FROM inventory WHERE role_id=? AND bag_type=? AND slot_idx=?",
                (int(role_id), int(bag_type), int(slot)),
            )

    def bag_add(
        self,
        role_id: int,
        bag_type: int,
        goods: dict,
        capacity: int | None = None,
    ) -> tuple[int, bool]:
        """加入一件物品，返回 (slot, 是否新槽)。可堆叠物品自动合并数量。

        capacity 由角色该包的当前容量决定（扩容后 20 → 25 → …），写死在
        20 会导致扩容成功但新格子永远放不进东西。
        """
        bag_type = int(bag_type)
        if capacity is None:
            capacity = self.bag_capacity(role_id, bag_type)
        capacity = max(1, min(int(capacity), 255))
        current = self.bag(role_id)
        stackable = bag_type in (1, 2, 3)
        if stackable:
            for (btype, slot), old in sorted(current.items()):
                if (
                    btype == bag_type
                    and int(old.get("id", 0)) == int(goods.get("id", 0))
                    and int(old.get("num", 0)) < 255
                ):
                    merged = dict(old)
                    merged["num"] = min(255, int(old.get("num", 0)) + int(goods.get("num", 1)))
                    self.bag_set(role_id, bag_type, slot, merged)
                    return slot, False
        used = {slot for (btype, slot) in current if btype == bag_type}
        slot = next((i for i in range(capacity) if i not in used), None)
        if slot is None:
            return -1, False
        self.bag_set(role_id, bag_type, slot, goods)
        return slot, True

    def bag_capacity(self, role_id: int, bag_type: int, default: int = 20) -> int:
        """该角色某个包的当前格数；缺列/坏 JSON 回 default。"""
        with self._lock:
            row = self._conn.execute(
                "SELECT bag_slots_json FROM roles WHERE role_id=?", (int(role_id),)
            ).fetchone()
        raw = row["bag_slots_json"] if row is not None else None
        try:
            caps = json.loads(raw) if raw else {}
        except (TypeError, ValueError):
            caps = {}
        if not isinstance(caps, dict):
            caps = {}
        try:
            value = int(caps.get(str(int(bag_type)), default))
        except (TypeError, ValueError):
            value = int(default)
        return max(1, min(value, 255))

    def set_hide_helmet(self, role_id: int, hidden: bool) -> None:
        with self._lock, self._conn:
            self._conn.execute(
                "UPDATE roles SET hide_helmet=?, updated_at=? WHERE role_id=?",
                (1 if hidden else 0, int(time.time()), int(role_id)),
            )

    def set_bag_slots(self, role_id: int, bag_slots: dict[int, int]) -> None:
        """整表写回每包容量（{bag_type: 总格数}）。"""
        payload = {str(int(k)): int(v) for k, v in bag_slots.items()}
        with self._lock, self._conn:
            self._conn.execute(
                "UPDATE roles SET bag_slots_json=?, updated_at=? WHERE role_id=?",
                (json.dumps(payload, ensure_ascii=False), int(time.time()), int(role_id)),
            )

    # ---------- quests ----------

    def quests(self, role_id: int) -> dict[int, dict]:
        with self._lock:
            rows = self._conn.execute(
                "SELECT quest_id, state, progress_json FROM role_quests WHERE role_id=?",
                (int(role_id),),
            ).fetchall()
        out: dict[int, dict] = {}
        for row in rows:
            progress = _progress_list(row["progress_json"])
            out[int(row["quest_id"])] = {
                "state": int(row["state"]),
                "progress": progress[0] if progress else 0,
                "progress_json": progress,
            }
        return out

    def quest_set(self, role_id: int, quest_id: int, state: int, progress: int) -> None:
        with self._lock, self._conn:
            self._conn.execute(
                "INSERT OR REPLACE INTO role_quests"
                "(role_id,quest_id,state,progress_json,updated_at) VALUES(?,?,?,?,?)",
                (
                    int(role_id), int(quest_id), int(state),
                    json.dumps([int(progress)]), int(time.time()),
                ),
            )

    def quest_delete(self, role_id: int, quest_id: int) -> None:
        with self._lock, self._conn:
            self._conn.execute(
                "DELETE FROM role_quests WHERE role_id=? AND quest_id=?",
                (int(role_id), int(quest_id)),
            )

    # ---------- equip / skills / keymap ----------

    def equip(self, role_id: int) -> dict[int, dict]:
        """已穿装备：{equip_slot: goods_dict}，存在 roles.equips_json。"""
        role = self.role(role_id)
        if role is None:
            return {}
        raw = _json_value(role["equips_json"], {})
        out: dict[int, dict] = {}
        if isinstance(raw, dict):
            for key, item in raw.items():
                try:
                    slot = int(key)
                except (TypeError, ValueError):
                    continue
                if isinstance(item, dict):
                    out[slot] = item
        elif isinstance(raw, list):  # 兼容老库 [{slot,item}]
            for entry in raw:
                if isinstance(entry, dict) and isinstance(entry.get("item"), dict):
                    out[int(entry.get("slot", -1))] = entry["item"]
        return out

    def equip_set(self, role_id: int, slot: int, item: dict) -> None:
        equipped = self.equip(role_id)
        equipped[int(slot)] = item
        self.update_assets(role_id, equips=equipped)

    def equip_delete(self, role_id: int, slot: int) -> None:
        equipped = self.equip(role_id)
        equipped.pop(int(slot), None)
        self.update_assets(role_id, equips=equipped)

    def keymap(self, role_id: int) -> dict:
        role = self.role(role_id)
        if role is None:
            return {}
        raw = _json_value(role["keymap_json"], {})
        return raw if isinstance(raw, dict) else {}

    def keymap_set(self, role_id: int, data: dict) -> None:
        self.update_assets(role_id, keymap=data)

    def update_assets(
        self,
        role_id: int,
        skills: list[Any] | None = None,
        equips: dict | None = None,
        keymap: dict | None = None,
    ) -> None:
        sets: list[str] = []
        vals: list[Any] = []
        if skills is not None:
            sets.append("skills_json=?")
            vals.append(json.dumps(skills, ensure_ascii=False))
        if equips is not None:
            sets.append("equips_json=?")
            vals.append(json.dumps(
                {str(int(slot)): item for slot, item in equips.items()},
                ensure_ascii=False,
            ))
        if keymap is not None:
            sets.append("keymap_json=?")
            vals.append(json.dumps(keymap, ensure_ascii=False))
        if not sets:
            return
        sets.append("updated_at=?")
        vals.append(int(time.time()))
        vals.append(role_id)
        with self._lock, self._conn:
            self._conn.execute(
                f"UPDATE roles SET {', '.join(sets)} WHERE role_id=?", vals
            )

    # ---------- 社交关系（好友=0 / 黑名单=1 / 仇人=2） ----------

    def role_by_name(self, name: str):
        with self._lock:
            return self._conn.execute(
                "SELECT * FROM roles WHERE name=? AND deleted=0",
                (str(name).strip(),),
            ).fetchone()

    def relations(self, role_id: int, rel_type: int) -> list[dict]:
        with self._lock:
            rows = self._conn.execute(
                """SELECT r.role_id, r.name, r.grade, r.job, rel.rel_type, rel.created_at
                   FROM role_relations rel
                   JOIN roles r ON r.role_id = rel.target_id AND r.deleted = 0
                   WHERE rel.role_id=? AND rel.rel_type=?
                   ORDER BY rel.created_at ASC""",
                (int(role_id), int(rel_type)),
            ).fetchall()
            return [dict(row) for row in rows]

    def relation_exists(self, role_id: int, target_id: int, rel_type: int) -> bool:
        with self._lock:
            row = self._conn.execute(
                "SELECT 1 FROM role_relations WHERE role_id=? AND target_id=? AND rel_type=?",
                (int(role_id), int(target_id), int(rel_type)),
            ).fetchone()
            return row is not None

    def add_relation(self, role_id: int, target_id: int, rel_type: int) -> None:
        with self._lock, self._conn:
            self._conn.execute(
                """INSERT OR IGNORE INTO role_relations(role_id, target_id, rel_type, created_at)
                   VALUES (?, ?, ?, ?)""",
                (int(role_id), int(target_id), int(rel_type), int(time.time())),
            )

    def remove_relation(self, role_id: int, target_id: int, rel_type: int) -> bool:
        with self._lock, self._conn:
            cur = self._conn.execute(
                "DELETE FROM role_relations WHERE role_id=? AND target_id=? AND rel_type=?",
                (int(role_id), int(target_id), int(rel_type)),
            )
            return cur.rowcount > 0

    # ---------- 邮件系统 ----------

    def mails(self, role_id: int, limit: int = 50) -> list[dict]:
        with self._lock:
            rows = self._conn.execute(
                """SELECT * FROM role_mails WHERE to_role_id=?
                   ORDER BY mail_id DESC LIMIT ?""",
                (int(role_id), int(limit)),
            ).fetchall()
            out = []
            for row in rows:
                d = dict(row)
                d["attachments"] = _json_value(d.get("attach_goods_json"), [])
                out.append(d)
            return out

    def mail(self, role_id: int, mail_id: int) -> dict | None:
        with self._lock:
            row = self._conn.execute(
                "SELECT * FROM role_mails WHERE to_role_id=? AND mail_id=?",
                (int(role_id), int(mail_id)),
            ).fetchone()
            if row is None:
                return None
            d = dict(row)
            d["attachments"] = _json_value(d.get("attach_goods_json"), [])
            return d

    def unread_mail_count(self, role_id: int) -> int:
        with self._lock:
            row = self._conn.execute(
                "SELECT COUNT(*) AS cnt FROM role_mails WHERE to_role_id=? AND is_read=0",
                (int(role_id),),
            ).fetchone()
            return int(row["cnt"]) if row else 0

    def send_mail(
        self,
        to_role_id: int,
        from_role_id: int,
        from_name: str,
        title: str,
        content: str,
        attachments: list[dict] | None = None,
        attach_money: int = 0,
    ) -> int:
        with self._lock, self._conn:
            cur = self._conn.execute(
                """INSERT INTO role_mails(
                       to_role_id, from_role_id, from_name, title, content,
                       attach_goods_json, attach_money, is_locked, is_read, created_at
                   ) VALUES (?, ?, ?, ?, ?, ?, ?, 0, 0, ?)""",
                (
                    int(to_role_id),
                    int(from_role_id),
                    str(from_name),
                    str(title),
                    str(content),
                    json.dumps(attachments or [], ensure_ascii=False),
                    max(0, int(attach_money)),
                    int(time.time()),
                ),
            )
            return int(cur.lastrowid)

    def mark_mail_read(self, role_id: int, mail_id: int) -> None:
        with self._lock, self._conn:
            self._conn.execute(
                "UPDATE role_mails SET is_read=1 WHERE to_role_id=? AND mail_id=?",
                (int(role_id), int(mail_id)),
            )

    def toggle_mail_lock(self, role_id: int, mail_id: int) -> int | None:
        with self._lock, self._conn:
            row = self._conn.execute(
                "SELECT is_locked FROM role_mails WHERE to_role_id=? AND mail_id=?",
                (int(role_id), int(mail_id)),
            ).fetchone()
            if row is None:
                return None
            new_val = 0 if int(row["is_locked"]) else 1
            self._conn.execute(
                "UPDATE role_mails SET is_locked=? WHERE to_role_id=? AND mail_id=?",
                (new_val, int(role_id), int(mail_id)),
            )
            return new_val

    def update_mail_attachments(
        self, role_id: int, mail_id: int, attachments: list[dict], attach_money: int
    ) -> None:
        with self._lock, self._conn:
            self._conn.execute(
                """UPDATE role_mails SET attach_goods_json=?, attach_money=?
                   WHERE to_role_id=? AND mail_id=?""",
                (
                    json.dumps(attachments, ensure_ascii=False),
                    max(0, int(attach_money)),
                    int(role_id),
                    int(mail_id),
                ),
            )

    def delete_mails(self, role_id: int, mail_ids: list[int]) -> tuple[int, str]:
        if not mail_ids:
            return 0, "未选择邮件"
        deleted = 0
        with self._lock, self._conn:
            for mid in mail_ids:
                row = self._conn.execute(
                    "SELECT is_locked, attach_goods_json, attach_money FROM role_mails WHERE to_role_id=? AND mail_id=?",
                    (int(role_id), int(mid)),
                ).fetchone()
                if row is None:
                    continue
                if int(row["is_locked"]):
                    return deleted, "已锁定的邮件无法删除"
                att = _json_value(row["attach_goods_json"], [])
                if att or int(row["attach_money"]) > 0:
                    return deleted, "请先领取邮件附件后再删除"
                self._conn.execute(
                    "DELETE FROM role_mails WHERE to_role_id=? AND mail_id=?",
                    (int(role_id), int(mid)),
                )
                deleted += 1
        return deleted, ""

    # ---------- 个人仓库 ----------

    def depot_items(self, role_id: int) -> dict[int, dict]:
        with self._lock:
            rows = self._conn.execute(
                "SELECT slot_idx, bag_type, goods_id, num, extra_json FROM role_depot WHERE role_id=? ORDER BY slot_idx",
                (int(role_id),),
            ).fetchall()
            out: dict[int, dict] = {}
            for row in rows:
                extra = _json_obj(row["extra_json"])
                item = dict(extra)
                item["id"] = int(row["goods_id"])
                item["num"] = int(row["num"])
                item.setdefault("type", int(row["bag_type"]))
                out[int(row["slot_idx"])] = item
            return out

    def depot_put(self, role_id: int, item: dict, max_slots: int = 30) -> int:
        existing = self.depot_items(role_id)
        slot = -1
        for i in range(max_slots):
            if i not in existing:
                slot = i
                break
        if slot < 0:
            return -1
        with self._lock, self._conn:
            self._conn.execute(
                """INSERT INTO role_depot(role_id, slot_idx, bag_type, goods_id, num, extra_json)
                   VALUES (?, ?, ?, ?, ?, ?)""",
                (
                    int(role_id),
                    slot,
                    int(item.get("type", 0)),
                    int(item["id"]),
                    max(1, int(item.get("num", 1))),
                    json.dumps(_goods_extra(item), ensure_ascii=False),
                ),
            )
        return slot

    def depot_take(self, role_id: int, slot_idx: int) -> dict | None:
        items = self.depot_items(role_id)
        item = items.get(int(slot_idx))
        if item is None:
            return None
        with self._lock, self._conn:
            self._conn.execute(
                "DELETE FROM role_depot WHERE role_id=? AND slot_idx=?",
                (int(role_id), int(slot_idx)),
            )
        return item

    def depot_delete(self, role_id: int, slot_idx: int) -> bool:
        with self._lock, self._conn:
            cur = self._conn.execute(
                "DELETE FROM role_depot WHERE role_id=? AND slot_idx=?",
                (int(role_id), int(slot_idx)),
            )
            return cur.rowcount > 0

    # ---------- 称号系统 ----------

    def ensure_default_titles(self, role_id: int, grade: int = 1) -> list[dict]:
        defaults = [(1001, "初出茅庐", 0)]
        if grade >= 10:
            defaults.append((1002, "江湖新秀", 1))
        if grade >= 20:
            defaults.append((1003, "一代游侠", 2))
        now = int(time.time())
        with self._lock, self._conn:
            for tid, name, qual in defaults:
                self._conn.execute(
                    """INSERT OR IGNORE INTO role_titles(role_id, title_id, name, quality, active, created_at)
                       VALUES (?, ?, ?, ?, 0, ?)""",
                    (int(role_id), tid, name, qual, now),
                )
        return self.titles(role_id)

    def titles(self, role_id: int) -> list[dict]:
        with self._lock:
            rows = self._conn.execute(
                "SELECT title_id, name, quality, active FROM role_titles WHERE role_id=? ORDER BY title_id ASC",
                (int(role_id),),
            ).fetchall()
            return [dict(r) for r in rows]

    def active_title(self, role_id: int) -> str:
        with self._lock:
            row = self._conn.execute(
                "SELECT name FROM role_titles WHERE role_id=? AND active=1 LIMIT 1",
                (int(role_id),),
            ).fetchone()
            return str(row["name"]) if row else ""

    def set_active_title(self, role_id: int, title_id: int) -> str | None:
        with self._lock, self._conn:
            row = self._conn.execute(
                "SELECT name, active FROM role_titles WHERE role_id=? AND title_id=?",
                (int(role_id), int(title_id)),
            ).fetchone()
            if row is None:
                return None
            was_active = int(row["active"])
            self._conn.execute(
                "UPDATE role_titles SET active=0 WHERE role_id=?",
                (int(role_id),),
            )
            if not was_active:
                self._conn.execute(
                    "UPDATE role_titles SET active=1 WHERE role_id=? AND title_id=?",
                    (int(role_id), int(title_id)),
                )
                return f"已装载称号：{row['name']}"
            return f"已卸下称号：{row['name']}"

    # ---------- 排行榜与技能等级 ----------

    def top_roles(self, order_by: str = "grade", limit: int = 10, offset: int = 0) -> list[dict]:
        col = "money" if order_by == "money" else "grade"
        with self._lock:
            rows = self._conn.execute(
                f"""SELECT role_id, name, job, grade, exp, money, max_hp
                    FROM roles WHERE deleted=0
                    ORDER BY {col} DESC, exp DESC, role_id ASC
                    LIMIT ? OFFSET ?""",
                (int(limit), int(offset)),
            ).fetchall()
            return [dict(r) for r in rows]

    def active_role_count(self) -> int:
        with self._lock:
            row = self._conn.execute("SELECT COUNT(*) AS cnt FROM roles WHERE deleted=0").fetchone()
            return int(row["cnt"]) if row else 0

    def skill_levels(self, role_id: int) -> dict[int, int]:
        role = self.role(role_id)
        if role is None:
            return {}
        raw = _json_value(role["skills_json"], [])
        out: dict[int, int] = {}
        if isinstance(raw, dict):
            for k, v in raw.items():
                try:
                    out[int(k)] = max(1, int(v))
                except (TypeError, ValueError):
                    continue
        elif isinstance(raw, list):
            for item in raw:
                if isinstance(item, dict) and "id" in item:
                    out[int(item["id"])] = max(1, int(item.get("level", 1)))
                elif isinstance(item, int):
                    out[int(item)] = 1
        return out

    def set_skill_level(self, role_id: int, skill_id: int, level: int) -> dict[int, int]:
        levels = self.skill_levels(role_id)
        levels[int(skill_id)] = max(1, int(level))
        encoded = [{"id": sid, "level": lvl} for sid, lvl in sorted(levels.items())]
        self.update_assets(role_id, skills=encoded)
        return levels

    # ---------- 拍卖行 ----------

    def create_auction(
        self,
        seller_id: int,
        seller_name: str,
        bag_type: int,
        item: dict,
        bid_price: int,
        buyout_price: int,
        duration_sec: int = 86400,
    ) -> int:
        now = int(time.time())
        with self._lock, self._conn:
            cur = self._conn.execute(
                """INSERT INTO auctions(
                       seller_id, seller_name, bag_type, goods_id, num,
                       item_json, bid_price, buyout_price, expires_at, status, created_at
                   ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?)""",
                (
                    int(seller_id),
                    str(seller_name),
                    int(bag_type),
                    int(item["id"]),
                    max(1, int(item.get("num", 1))),
                    json.dumps(item, ensure_ascii=False),
                    max(1, int(bid_price)),
                    max(1, int(buyout_price)),
                    now + max(60, int(duration_sec)),
                    now,
                ),
            )
            return int(cur.lastrowid)

    def list_auctions(self, seller_id: int | None = None, limit: int = 20, offset: int = 0) -> list[dict]:
        with self._lock:
            if seller_id is not None:
                rows = self._conn.execute(
                    "SELECT * FROM auctions WHERE status=0 AND seller_id=? ORDER BY auction_id DESC LIMIT ? OFFSET ?",
                    (int(seller_id), int(limit), int(offset)),
                ).fetchall()
            else:
                rows = self._conn.execute(
                    "SELECT * FROM auctions WHERE status=0 ORDER BY auction_id DESC LIMIT ? OFFSET ?",
                    (int(limit), int(offset)),
                ).fetchall()
            out = []
            for row in rows:
                d = dict(row)
                d["item"] = _json_obj(d.get("item_json"))
                out.append(d)
            return out

    def auction_count(self, seller_id: int | None = None) -> int:
        with self._lock:
            if seller_id is not None:
                row = self._conn.execute(
                    "SELECT COUNT(*) AS cnt FROM auctions WHERE status=0 AND seller_id=?",
                    (int(seller_id),),
                ).fetchone()
            else:
                row = self._conn.execute("SELECT COUNT(*) AS cnt FROM auctions WHERE status=0").fetchone()
            return int(row["cnt"]) if row else 0

    def get_auction(self, auction_id: int) -> dict | None:
        with self._lock:
            row = self._conn.execute(
                "SELECT * FROM auctions WHERE auction_id=? AND status=0",
                (int(auction_id),),
            ).fetchone()
            if row is None:
                return None
            d = dict(row)
            d["item"] = _json_obj(d.get("item_json"))
            return d

    def close_auction(self, auction_id: int, status: int, buyer_id: int = 0, buyer_name: str = "") -> bool:
        with self._lock, self._conn:
            cur = self._conn.execute(
                "UPDATE auctions SET status=?, buyer_id=?, buyer_name=? WHERE auction_id=? AND status=0",
                (int(status), int(buyer_id), str(buyer_name), int(auction_id)),
            )
            return cur.rowcount > 0

    # ---------- 家族 / 帮派 / 社会关系（结婚/师徒/结义） ----------

    def create_clan(self, name: str, leader_id: int) -> int | None:
        now = int(time.time())
        try:
            with self._lock, self._conn:
                cur = self._conn.execute(
                    "INSERT INTO clans(name, leader_id, level, bank_roll, liveness, bulletin, created_at) VALUES (?, ?, 1, 1000, 100, '', ?)",
                    (str(name).strip(), int(leader_id), now),
                )
                cid = int(cur.lastrowid)
                self._conn.execute(
                    "INSERT INTO clan_members(clan_id, role_id, duty, honor, joined_at) VALUES (?, ?, 1, 0, ?)",
                    (cid, int(leader_id), now),
                )
                return cid
        except sqlite3.IntegrityError:
            return None

    def role_clan(self, role_id: int) -> dict | None:
        with self._lock:
            row = self._conn.execute(
                """SELECT c.*, m.duty, m.honor
                   FROM clan_members m JOIN clans c ON c.clan_id = m.clan_id
                   WHERE m.role_id=?""",
                (int(role_id),),
            ).fetchone()
            return dict(row) if row else None

    def clan_members(self, clan_id: int) -> list[dict]:
        with self._lock:
            rows = self._conn.execute(
                """SELECT r.role_id, r.name, r.grade, r.job, m.duty, m.honor
                   FROM clan_members m JOIN roles r ON r.role_id = m.role_id
                   WHERE m.clan_id=? ORDER BY m.duty DESC, m.joined_at ASC""",
                (int(clan_id),),
            ).fetchall()
            return [dict(r) for r in rows]

    def add_clan_member(self, clan_id: int, role_id: int, duty: int = 0) -> bool:
        try:
            with self._lock, self._conn:
                self._conn.execute(
                    "INSERT INTO clan_members(clan_id, role_id, duty, honor, joined_at) VALUES (?, ?, ?, 0, ?)",
                    (int(clan_id), int(role_id), int(duty), int(time.time())),
                )
                return True
        except sqlite3.IntegrityError:
            return False

    def remove_clan_member(self, clan_id: int, role_id: int) -> bool:
        with self._lock, self._conn:
            cur = self._conn.execute(
                "DELETE FROM clan_members WHERE clan_id=? AND role_id=?",
                (int(clan_id), int(role_id)),
            )
            return cur.rowcount > 0

    def set_clan_duty(self, clan_id: int, role_id: int, duty: int) -> bool:
        with self._lock, self._conn:
            cur = self._conn.execute(
                "UPDATE clan_members SET duty=? WHERE clan_id=? AND role_id=?",
                (int(duty), int(clan_id), int(role_id)),
            )
            return cur.rowcount > 0

    def level_up_clan(self, clan_id: int) -> int | None:
        with self._lock, self._conn:
            row = self._conn.execute("SELECT level, bank_roll FROM clans WHERE clan_id=?", (int(clan_id),)).fetchone()
            if row is None or int(row["bank_roll"]) < 500:
                return None
            new_lvl = int(row["level"]) + 1
            self._conn.execute(
                "UPDATE clans SET level=?, bank_roll=bank_roll-500 WHERE clan_id=?",
                (new_lvl, int(clan_id)),
            )
            return new_lvl

    def dismiss_clan(self, clan_id: int) -> None:
        with self._lock, self._conn:
            self._conn.execute("DELETE FROM clan_members WHERE clan_id=?", (int(clan_id),))
            self._conn.execute("DELETE FROM clans WHERE clan_id=?", (int(clan_id),))

    def create_gang(self, name: str, nick_name: str, leader_id: int) -> int | None:
        now = int(time.time())
        try:
            with self._lock, self._conn:
                cur = self._conn.execute(
                    "INSERT INTO gangs(name, nick_name, leader_id, level, bank_roll, created_at) VALUES (?, ?, ?, 1, 2000, ?)",
                    (str(name).strip(), str(nick_name).strip(), int(leader_id), now),
                )
                gid = int(cur.lastrowid)
                self._conn.execute(
                    "INSERT INTO gang_members(gang_id, role_id, duty, honor, joined_at) VALUES (?, ?, 1, 0, ?)",
                    (gid, int(leader_id), now),
                )
                return gid
        except sqlite3.IntegrityError:
            return None

    def role_gang(self, role_id: int) -> dict | None:
        with self._lock:
            row = self._conn.execute(
                """SELECT g.*, m.duty, m.honor
                   FROM gang_members m JOIN gangs g ON g.gang_id = m.gang_id
                   WHERE m.role_id=?""",
                (int(role_id),),
            ).fetchone()
            return dict(row) if row else None

    def gang_members(self, gang_id: int) -> list[dict]:
        with self._lock:
            rows = self._conn.execute(
                """SELECT r.role_id, r.name, r.grade, r.job, m.duty, m.honor
                   FROM gang_members m JOIN roles r ON r.role_id = m.role_id
                   WHERE m.gang_id=? ORDER BY m.duty DESC, m.joined_at ASC""",
                (int(gang_id),),
            ).fetchall()
            return [dict(r) for r in rows]

    def add_gang_member(self, gang_id: int, role_id: int, duty: int = 0) -> bool:
        try:
            with self._lock, self._conn:
                self._conn.execute(
                    "INSERT INTO gang_members(gang_id, role_id, duty, honor, joined_at) VALUES (?, ?, ?, 0, ?)",
                    (int(gang_id), int(role_id), int(duty), int(time.time())),
                )
                return True
        except sqlite3.IntegrityError:
            return False

    def remove_gang_member(self, gang_id: int, role_id: int) -> bool:
        with self._lock, self._conn:
            cur = self._conn.execute(
                "DELETE FROM gang_members WHERE gang_id=? AND role_id=?",
                (int(gang_id), int(role_id)),
            )
            return cur.rowcount > 0

    def level_up_gang(self, gang_id: int) -> int | None:
        with self._lock, self._conn:
            row = self._conn.execute("SELECT level, bank_roll FROM gangs WHERE gang_id=?", (int(gang_id),)).fetchone()
            if row is None or int(row["bank_roll"]) < 1000:
                return None
            new_lvl = int(row["level"]) + 1
            self._conn.execute(
                "UPDATE gangs SET level=?, bank_roll=bank_roll-1000 WHERE gang_id=?",
                (new_lvl, int(gang_id)),
            )
            return new_lvl

    def dismiss_gang(self, gang_id: int) -> None:
        with self._lock, self._conn:
            self._conn.execute("DELETE FROM gang_members WHERE gang_id=?", (int(gang_id),))
            self._conn.execute("DELETE FROM gangs WHERE gang_id=?", (int(gang_id),))

    def add_bond(self, bond_type: int, role_a: int, role_b: int, title: str = "") -> int:
        with self._lock, self._conn:
            cur = self._conn.execute(
                "INSERT INTO role_bonds(bond_type, role_a, role_b, title, created_at) VALUES (?, ?, ?, ?, ?)",
                (int(bond_type), int(role_a), int(role_b), str(title), int(time.time())),
            )
            return int(cur.lastrowid)

    def bonds_for(self, role_id: int, bond_type: int) -> list[dict]:
        with self._lock:
            rows = self._conn.execute(
                "SELECT * FROM role_bonds WHERE bond_type=? AND (role_a=? OR role_b=?)",
                (int(bond_type), int(role_id), int(role_id)),
            ).fetchall()
            return [dict(r) for r in rows]

    def remove_bond(self, role_id: int, bond_type: int, peer_id: int | None = None) -> int:
        with self._lock, self._conn:
            if peer_id is None:
                cur = self._conn.execute(
                    "DELETE FROM role_bonds WHERE bond_type=? AND (role_a=? OR role_b=?)",
                    (int(bond_type), int(role_id), int(role_id)),
                )
            else:
                cur = self._conn.execute(
                    """DELETE FROM role_bonds WHERE bond_type=?
                       AND ((role_a=? AND role_b=?) OR (role_a=? AND role_b=?))""",
                    (int(bond_type), int(role_id), int(peer_id), int(peer_id), int(role_id)),
                )
            return cur.rowcount

    # ---------- 通用角色扩展状态 KV（成就/挂机/宠物/坐骑/武学/生活技能等持久化） ----------

    def kv_get(self, role_id: int, ns: str, key: str, default: Any = None) -> Any:
        with self._lock:
            row = self._conn.execute(
                "SELECT val_json FROM role_kv WHERE role_id=? AND ns=? AND k=?",
                (int(role_id), str(ns), str(key)),
            ).fetchone()
            if row is None:
                return default
            return _json_value(row["val_json"], default)

    def kv_set(self, role_id: int, ns: str, key: str, value: Any) -> None:
        with self._lock, self._conn:
            self._conn.execute(
                """INSERT INTO role_kv(role_id, ns, k, val_json, updated_at)
                   VALUES (?, ?, ?, ?, ?)
                   ON CONFLICT(role_id, ns, k) DO UPDATE SET val_json=excluded.val_json, updated_at=excluded.updated_at""",
                (int(role_id), str(ns), str(key), json.dumps(value, ensure_ascii=False), int(time.time())),
            )

    def kv_all(self, role_id: int, ns: str) -> dict[str, Any]:
        with self._lock:
            rows = self._conn.execute(
                "SELECT k, val_json FROM role_kv WHERE role_id=? AND ns=?",
                (int(role_id), str(ns)),
            ).fetchall()
            return {str(r["k"]): _json_value(r["val_json"], None) for r in rows}

    def rename_role(self, role_id: int, new_name: str) -> bool:
        new_name = str(new_name).strip()
        if not new_name:
            return False
        try:
            with self._lock, self._conn:
                cur = self._conn.execute(
                    "UPDATE roles SET name=?, updated_at=? WHERE role_id=? AND deleted=0",
                    (new_name, int(time.time()), int(role_id)),
                )
                return cur.rowcount > 0
        except sqlite3.IntegrityError:
            return False

    def rename_clan(self, clan_id: int, new_name: str) -> bool:
        new_name = str(new_name).strip()
        if not new_name:
            return False
        try:
            with self._lock, self._conn:
                cur = self._conn.execute(
                    "UPDATE clans SET name=? WHERE clan_id=?",
                    (new_name, int(clan_id)),
                )
                return cur.rowcount > 0
        except sqlite3.IntegrityError:
            return False

    def rename_gang(self, gang_id: int, new_name: str) -> bool:
        new_name = str(new_name).strip()
        if not new_name:
            return False
        try:
            with self._lock, self._conn:
                cur = self._conn.execute(
                    "UPDATE gangs SET name=? WHERE gang_id=?",
                    (new_name, int(gang_id)),
                )
                return cur.rowcount > 0
        except sqlite3.IntegrityError:
            return False

    # ---------- helpers ----------

    @staticmethod
    def json_list(value: Any) -> list[Any]:
        parsed = _json_value(value, [])
        return parsed if isinstance(parsed, list) else []

    def close(self) -> None:
        with self._lock:
            self._conn.close()


def _json_value(value: Any, default: Any) -> Any:
    if value is None:
        return default
    if isinstance(value, (dict, list)):
        return value
    try:
        return json.loads(value)
    except (TypeError, ValueError):
        return default


def _json_obj(value: Any) -> dict:
    parsed = _json_value(value, {})
    return parsed if isinstance(parsed, dict) else {}


def _goods_extra(goods: dict) -> dict:
    return {
        key: value
        for key, value in goods.items()
        if key not in ("id", "num")
    }


def _progress_list(value: Any) -> list[int]:
    parsed = _json_value(value, [])
    if isinstance(parsed, list):
        out: list[int] = []
        for item in parsed:
            try:
                out.append(int(item))
            except (TypeError, ValueError):
                continue
        return out
    try:
        return [int(parsed)]
    except (TypeError, ValueError):
        return []
