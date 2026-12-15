"""GM 业务服务层：写库 + 在线推送 + 审计落库。

所有写操作只走 Store 的公开方法；在线推送统一复用游戏服已有 payload 函数，
不另造协议。GM 服务与游戏服同进程时 game 不为 None，独立离线模式为 None。
"""

from __future__ import annotations

import json
import logging
import os
import shutil
import tempfile
import time
from collections import deque

from zjh import asset_check, backup, static_conf
from zjh.inventory import (
    BAG_DRUG,
    BAG_MATERIAL,
    BAG_MISC,
    BAG_OUTFIT,
    BAG_QUEST,
    bag_payload,
    bag_slots,
    item_from_config,
    update_goods_payload,
)
from game.world.combat_engine import hpmp_payload
from game.world.models import (
    role_property_payload,
    scene_payload,
    sprite_view_npc_payload,
)

log = logging.getLogger("zjh.gm")

BAG_NAMES = {
    BAG_OUTFIT: "装备",
    BAG_DRUG: "药品",
    BAG_MATERIAL: "材料",
    BAG_QUEST: "任务",
    BAG_MISC: "宝物",
}
BAG_SNAPSHOT_CMD = {
    BAG_OUTFIT: 28,
    BAG_DRUG: 29,
    BAG_MATERIAL: 30,
    BAG_QUEST: 31,
    BAG_MISC: 44,
}

MANAGED_CONFIGS = (
    "items.json",
    "monsters.json",
    "npcs.json",
    "quests.json",
    "skills.json",
    "menus.json",
)


class GMService:
    def __init__(
        self,
        cfg: dict,
        store,
        *,
        auth=None,
        game=None,
        scenes=None,
        base_dir: str | None = None,
        config_dir: str | None = None,
    ):
        self.cfg = cfg or {}
        self.store = store
        self.auth = auth
        self.game = game
        self.scenes = scenes
        self.base_dir = base_dir or os.path.dirname(
            os.path.dirname(os.path.abspath(__file__))
        )
        self.config_dir = str(config_dir or static_conf.CONFIG_DIR)
        self.static_dir = os.path.join(os.path.dirname(os.path.abspath(__file__)), "static")
        self.db_path = os.path.join(
            self.base_dir, self.cfg.get("db", "data/zjh.db")
        )
        self.backup_dir = os.path.join(
            self.base_dir, self.cfg.get("backup_dir", "data/backup")
        )
        self.log_path = os.path.join(self.base_dir, "logs", "server.log")
        self.started_at = time.time()

    # ---------- 通用 ----------

    @property
    def online_available(self) -> bool:
        return self.game is not None

    def _audit(
        self,
        operator: str,
        action: str,
        target_type: str = "",
        target_id: str | int = "",
        detail=None,
        remote_ip: str = "",
        ok: bool = True,
    ) -> int:
        return self.store.add_audit_log(
            operator, action, target_type, str(target_id), detail, remote_ip, ok
        )

    def _require_role(self, role_id: int) -> dict:
        row = self.store.role_any(int(role_id))
        if row is None:
            raise KeyError("角色不存在")
        return dict(row)

    def _online_handlers(self, role_id: int) -> list:
        if self.game is None:
            return []
        return self.game.find_handlers_by_role(int(role_id))

    def _send(self, handler, cmd: int, payload: bytes) -> None:
        try:
            handler.send(cmd, payload)
        except OSError:
            pass

    def _push_bag(self, handler, role: dict, bag_type: int) -> None:
        self._send(
            handler,
            BAG_SNAPSHOT_CMD[int(bag_type)],
            bag_payload(
                int(bag_type),
                self.store.bag_entries(int(role["role_id"]), int(bag_type)),
                bag_slots(role, int(bag_type)),
            ),
        )

    # ---------- 鉴权信息 / 总览 ----------

    def me(self, username: str) -> dict:
        gm = self.cfg.get("gm") or {}
        return {
            "username": username,
            "online_available": self.online_available,
            "mode": "online" if self.online_available else "offline",
            "server_name": self.cfg.get("server_name", ""),
            "auth_port": self.cfg.get("auth_port"),
            "game_port": self.cfg.get("game_port"),
            "gm_port": gm.get("port", 29080),
        }

    def dashboard(self) -> dict:
        stats = self.store.stats_overview()
        sessions = self.online_sessions()
        scene_online: dict[int, dict] = {}
        for item in sessions:
            scene_id = int(item["scene_id"])
            entry = scene_online.setdefault(
                scene_id,
                {
                    "scene_id": scene_id,
                    "scene_name": item.get("scene_name") or self.scene_name(scene_id),
                    "online": 0,
                },
            )
            entry["online"] += 1
        switches = {
            "monster_ai": bool(getattr(self.game, "monster_ai", False))
            if self.game is not None
            else bool(self.cfg.get("monster_ai", False)),
            "scene_extras": bool(getattr(self.game, "scene_extras", False))
            if self.game is not None
            else bool(self.cfg.get("scene_extras", False)),
        }
        return {
            "online": len(sessions),
            "total_accounts": stats["total_accounts"],
            "total_roles": stats["total_roles"],
            "deleted_roles": stats["deleted_roles"],
            "banned_accounts": stats["banned_accounts"],
            "total_money": stats["total_money"],
            "total_unbind_gold": stats["total_unbind_gold"],
            "uptime_seconds": int(time.time() - self.started_at),
            "started_at": int(self.started_at),
            "scene_online": sorted(scene_online.values(), key=lambda item: item["scene_id"]),
            "recent_audit": self.store.list_audit_logs(page_size=10)["items"],
            "switches": switches,
            "online_available": self.online_available,
            "ports": {
                "auth": self.cfg.get("auth_port"),
                "game": self.cfg.get("game_port"),
                "gm": (self.cfg.get("gm") or {}).get("port", 29080),
            },
        }

    def scene_name(self, scene_id: int) -> str:
        if self.scenes is not None:
            try:
                return self.scenes.name(int(scene_id))
            except Exception:
                pass
        names = self.cfg.get("scene_names") or {}
        return str(names.get(str(int(scene_id)), "地图%d" % int(scene_id)))

    # ---------- 在线 ----------

    def online_sessions(self) -> list[dict]:
        if self.game is None:
            return []
        return self.game.online_sessions()

    def kick_role(self, role_id: int, reason: str, operator: str, ip: str) -> dict:
        reason = (reason or "您已被管理员请离游戏").strip()[:120]
        count = self.game.kick_role(int(role_id), reason) if self.game else 0
        self._audit(
            operator, "kick_role", "role", role_id, {"reason": reason}, ip
        )
        return {"role_id": int(role_id), "kicked": count}

    def whisper(self, role_id: int, text: str, operator: str, ip: str) -> dict:
        text = (text or "").strip()
        if not text:
            raise ValueError("私信内容不能为空")
        handlers = self._online_handlers(role_id)
        if not handlers:
            raise ValueError("该角色当前不在线")
        from game.handlers.activity import chat_payload

        payload = chat_payload(1, 0, "系统", text[:300], is_gm=1)
        for handler in handlers:
            self._send(handler, 160, payload)
        self._audit(operator, "whisper", "role", role_id, {"text": text}, ip)
        return {"role_id": int(role_id), "delivered": len(handlers)}

    # ---------- 账号 ----------

    def list_accounts(self, q: str, page: int, page_size: int) -> dict:
        return self.store.list_accounts(q, page, page_size)

    def ban_account(
        self,
        uid: int,
        duration_minutes: int,
        reason: str,
        operator: str,
        ip: str,
    ) -> dict:
        minutes = int(duration_minutes)
        if minutes < 0:
            until = -1
        elif minutes == 0:
            until = 0
        else:
            until = int(time.time()) + minutes * 60
        reason = (reason or "").strip()[:200]
        if not self.store.set_account_ban(uid, until, reason if until else ""):
            self._audit(operator, "ban_account", "account", uid, {"error": "not found"}, ip, False)
            raise KeyError("账号不存在")
        kicked = 0
        if until and self.game is not None:
            kicked = self.game.kick_uid(
                int(uid), "账号已被封禁：" + (reason or "违反游戏规则")
            )
        self._audit(
            operator,
            "ban_account",
            "account",
            uid,
            {"duration_minutes": minutes, "banned_until": until, "reason": reason, "kicked": kicked},
            ip,
        )
        return {"uid": int(uid), "banned_until": until, "kicked": kicked}

    def mute_account(
        self,
        uid: int,
        duration_minutes: int,
        operator: str,
        ip: str,
    ) -> dict:
        minutes = int(duration_minutes)
        if minutes < 0:
            until = -1
        elif minutes == 0:
            until = 0
        else:
            until = int(time.time()) + minutes * 60
        if not self.store.set_account_mute(uid, until):
            self._audit(operator, "mute_account", "account", uid, {"error": "not found"}, ip, False)
            raise KeyError("账号不存在")
        if until and self.game is not None:
            from game.handlers.activity import chat_payload

            tip = "您已被管理员禁言" + (
                "（永久）" if until == -1 else "（%d 分钟）" % minutes
            )
            for handler in self.game.find_handlers_by_uid(int(uid)):
                self._send(handler, 160, chat_payload(7, 0, "系统", tip, is_gm=1))
        self._audit(
            operator,
            "mute_account",
            "account",
            uid,
            {"duration_minutes": minutes, "muted_until": until},
            ip,
        )
        return {"uid": int(uid), "muted_until": until}

    def reset_password(
        self, uid: int, password: str, operator: str, ip: str
    ) -> dict:
        password = str(password or "")
        if not 1 <= len(password) <= 64:
            raise ValueError("密码长度必须为 1-64 位")
        if not self.store.reset_account_password(uid, password):
            self._audit(operator, "reset_password", "account", uid, {"error": "not found"}, ip, False)
            raise KeyError("账号不存在")
        self._audit(operator, "reset_password", "account", uid, {}, ip)
        return {"uid": int(uid)}

    # ---------- 角色 ----------

    def list_roles(
        self,
        q: str,
        uid: int | None,
        include_deleted: bool,
        page: int,
        page_size: int,
    ) -> dict:
        result = self.store.list_roles(q, uid, include_deleted, page, page_size)
        online = {item["role_id"] for item in self.online_sessions()}
        for item in result["items"]:
            item["online"] = int(item["role_id"]) in online
        return result

    def role_detail(self, role_id: int) -> dict:
        role = self._require_role(role_id)
        equips = {str(slot): item for slot, item in self.store.equip(int(role_id)).items()}
        bags: dict[str, list[dict]] = {}
        for bag_type in (BAG_OUTFIT, BAG_DRUG, BAG_MATERIAL, BAG_QUEST, BAG_MISC):
            bags[str(bag_type)] = [
                {"slot": int(slot), "item": item}
                for slot, item in self.store.bag_entries(int(role_id), bag_type)
            ]
        quests = [
            {"quest_id": int(qid), "state": int(entry["state"]),
             "progress": int(entry["progress"]),
             "progress_json": entry.get("progress_json") or [int(entry["progress"])]}
            for qid, entry in sorted(self.store.quests(int(role_id)).items())
        ]
        sessions = [
            item for item in self.online_sessions() if int(item["role_id"]) == int(role_id)
        ]
        from zjh.vip import get_vip_state, VIP_TIERS
        return {
            "role": role,
            "equips": equips,
            "bags": bags,
            "quests": quests,
            "online": bool(sessions),
            "sessions": sessions,
            "vip": get_vip_state(self.store, int(role_id)),
            "vip_tiers": list(VIP_TIERS),
        }

    def manage_vip(
        self,
        role_id: int,
        *,
        add_gold: int = 0,
        set_vip_level: int | None = None,
        set_total_gold: int | None = None,
        grant_rewards: bool = True,
        operator: str = "",
        ip: str = "",
    ) -> dict:
        self._require_role(role_id)
        from zjh.inventory import update_goods_payload
        from zjh.vip import apply_recharge_or_vip
        from game.handlers.arena_ops import update_unbind_gold_payload

        res = apply_recharge_or_vip(
            self.store,
            int(role_id),
            add_gold=int(add_gold or 0),
            set_vip_level=int(set_vip_level) if set_vip_level is not None else None,
            set_total_gold=int(set_total_gold) if set_total_gold is not None else None,
            grant_rewards=bool(grant_rewards),
        )
        online_pushed = 0
        for h in self._online_handlers(int(role_id)):
            self._send(h, 283, update_unbind_gold_payload(res["unbind_gold"], int(add_gold or 0)))
            if res["bag_ops"]:
                self._send(h, 68, update_goods_payload(res["bag_ops"]))
            online_pushed += 1
        self._audit(
            operator,
            "vip_manage",
            f"role:{role_id}",
            {
                "add_gold": add_gold,
                "set_vip_level": set_vip_level,
                "set_total_gold": set_total_gold,
                "vip_level": res["vip_level"],
                "total_gold": res["total_gold"],
                "unbind_gold": res["unbind_gold"],
                "newly_unlocked_tiers": res["newly_unlocked_tiers"],
            },
            ip,
        )
        res["online"] = online_pushed
        res.pop("bag_ops", None)
        return res

    def update_role(
        self,
        role_id: int,
        fields: dict,
        operator: str,
        ip: str,
    ) -> dict:
        old = self._require_role(role_id)
        updated = self.store.update_role_gm(int(role_id), fields or {})
        if updated is None:
            raise ValueError("没有可更新的字段")
        handlers = self._online_handlers(role_id)
        moved = any(key in (fields or {}) for key in ("scene_id", "map_x", "map_y"))
        for handler in handlers:
            if moved:
                self.game.monsters.clear_aggro_for(int(role_id))
                handler.scene_id = int(updated["scene_id"])
                handler.x = int(updated["map_x"])
                handler.y = int(updated["map_y"])
                self._send(
                    handler,
                    32,
                    scene_payload(
                        handler.scene_id, self.scene_name(handler.scene_id), "传送中…"
                    ),
                )
            self._send(
                handler,
                140,
                hpmp_payload(int(role_id), 3, int(updated["hp"]), int(updated["mp"])),
            )
            self._send(
                handler, 39,
                role_property_payload(
                    updated, self.game.store.equip(int(role_id))
                ),
            )
            from game.handlers.activity import chat_payload

            self._send(
                handler, 160, chat_payload(7, 0, "系统", "管理员已调整您的角色属性", is_gm=1)
            )
        self._audit(
            operator,
            "update_role",
            "role",
            role_id,
            {"before": {k: old.get(k) for k in (fields or {})}, "fields": fields},
            ip,
        )
        return {"role": updated, "online": bool(handlers)}

    def heal_role(self, role_id: int, operator: str, ip: str) -> dict:
        role = self._require_role(role_id)
        hp, mp = int(role["max_hp"]), int(role["max_mp"])
        self.store.update_vitals(int(role_id), hp=hp, mp=mp)
        handlers = self._online_handlers(role_id)
        for handler in handlers:
            self._send(handler, 140, hpmp_payload(int(role_id), 3, hp, mp))
        self._audit(operator, "heal_role", "role", role_id, {"hp": hp, "mp": mp}, ip)
        return {"role_id": int(role_id), "hp": hp, "mp": mp, "online": len(handlers)}

    def valid_scene(self, scene_id: int) -> bool:
        if self.scenes is not None:
            try:
                return self.scenes.walk_grid(int(scene_id)) is not None
            except Exception:
                return False
        return str(int(scene_id)) in (self.cfg.get("scene_names") or {})

    def teleport(
        self, role_id: int, scene_id: int, x: int | None, y: int | None,
        operator: str, ip: str,
    ) -> dict:
        self._require_role(role_id)
        if not self.valid_scene(scene_id):
            raise ValueError("场景不存在")
        tx = 320 if x is None else int(x)
        ty = 320 if y is None else int(y)
        if self.scenes is not None:
            tx, ty = self.scenes.nearest_walkable(int(scene_id), tx, ty, margin=1)
        self.store.update_position(int(role_id), tx, ty, int(scene_id))
        handlers = self._online_handlers(role_id)
        for handler in handlers:
            if self.game is not None:
                self.game.monsters.clear_aggro_for(int(role_id))
            handler.scene_id = int(scene_id)
            handler.x, handler.y = int(tx), int(ty)
            if self.game is not None:
                moved = self.game.monsters.release_near(
                    int(scene_id), int(tx), int(ty), radius=150.0, scenes=self.scenes
                )
                from game.handlers.combat import _broadcast_released

                _broadcast_released(handler, moved)
            handler._await_scene_ready = True
            self._send(
                handler,
                32,
                scene_payload(int(scene_id), self.scene_name(int(scene_id)), "传送中…"),
            )
        self._audit(
            operator,
            "teleport",
            "role",
            role_id,
            {"scene_id": int(scene_id), "x": tx, "y": ty, "online": len(handlers)},
            ip,
        )
        return {"role_id": int(role_id), "scene_id": int(scene_id), "x": tx, "y": ty,
                "online": len(handlers)}

    def restore_role(self, role_id: int, operator: str, ip: str) -> dict:
        if not self.store.restore_role(int(role_id)):
            self._audit(operator, "restore_role", "role", role_id, {"error": "not found"}, ip, False)
            raise KeyError("角色不存在")
        self._audit(operator, "restore_role", "role", role_id, {}, ip)
        return {"role_id": int(role_id), "restored": True}

    def delete_role(self, role_id: int, operator: str, ip: str) -> dict:
        self._require_role(role_id)
        kicked = self.game.kick_role(int(role_id), "该角色已被管理员删除") if self.game else 0
        if not self.store.soft_delete_role(int(role_id)):
            raise KeyError("角色不存在或已删除")
        self._audit(operator, "delete_role", "role", role_id, {"kicked": kicked}, ip)
        return {"role_id": int(role_id), "deleted": True, "kicked": kicked}

    # ---------- 背包 / 道具 ----------

    def grant_item(
        self, role_id: int, goods_id: int, num: int, operator: str, ip: str
    ) -> dict:
        role = self._require_role(role_id)
        count = max(1, min(999, int(num)))
        try:
            item = item_from_config(int(goods_id), num=count)
        except KeyError as exc:
            raise ValueError("物品不存在：%s" % goods_id) from exc
        bag_type = int(item.get("type", BAG_DRUG))
        if bag_type not in BAG_SNAPSHOT_CMD:
            raise ValueError("物品类型不合法")
        slot, new_slot = self.store.bag_add(int(role_id), bag_type, item)
        if slot < 0:
            raise ValueError("角色包裹已满")
        stored = self.store.bag(int(role_id)).get((bag_type, slot), item)
        if new_slot:
            op = {"op": 0, "slot": slot, "item": stored}
        else:
            op = {"op": 1, "bag_type": bag_type, "slot": slot,
                  "num": int(stored.get("num", count))}
        from game.handlers.activity import chat_payload

        for handler in self._online_handlers(role_id):
            self._send(handler, 68, update_goods_payload([op]))
            self._send(
                handler,
                160,
                chat_payload(
                    7, 0, "系统",
                    "收到管理员发放的 %s x%d" % (stored.get("name", "物品"), count),
                    is_gm=1,
                ),
            )
        self._audit(
            operator,
            "grant_item",
            "role",
            role_id,
            {"goods_id": int(goods_id), "num": count, "slot": slot, "bag_type": bag_type},
            ip,
        )
        return {
            "role_id": int(role_id),
            "goods_id": int(goods_id),
            "num": count,
            "slot": int(slot),
            "bag_type": bag_type,
            "item": stored,
        }

    def delete_item(
        self, role_id: int, bag_type: int, slot: int, operator: str, ip: str
    ) -> dict:
        role = self._require_role(role_id)
        bag_type, slot = int(bag_type), int(slot)
        if bag_type not in BAG_SNAPSHOT_CMD:
            raise ValueError("包裹页签不合法")
        entry = self.store.bag(int(role_id)).get((bag_type, slot))
        if entry is None:
            raise KeyError("该格没有物品")
        self.store.bag_delete(int(role_id), bag_type, slot)
        for handler in self._online_handlers(role_id):
            self._push_bag(handler, role, bag_type)
        self._audit(
            operator, "delete_item", "role", role_id,
            {"bag_type": bag_type, "slot": slot, "item": entry}, ip,
        )
        return {"role_id": int(role_id), "bag_type": bag_type, "slot": slot,
                "deleted": True}

    def clear_items(
        self, role_id: int, bag_type: int | None, operator: str, ip: str
    ) -> dict:
        role = self._require_role(role_id)
        if bag_type is not None and int(bag_type) not in BAG_SNAPSHOT_CMD:
            raise ValueError("包裹页签不合法")
        count = self.store.clear_bag(
            int(role_id), None if bag_type is None else int(bag_type)
        )
        targets = (
            list(BAG_SNAPSHOT_CMD) if bag_type is None else [int(bag_type)]
        )
        for handler in self._online_handlers(role_id):
            for target in targets:
                self._push_bag(handler, role, target)
        self._audit(
            operator, "clear_items", "role", role_id,
            {"bag_type": bag_type, "removed": count}, ip,
        )
        return {"role_id": int(role_id), "removed": count, "bag_type": bag_type}

    # ---------- 任务 ----------

    def set_quest(
        self, role_id: int, quest_id: int, state: int, progress,
        operator: str, ip: str,
    ) -> dict:
        self._require_role(role_id)
        state = int(state)
        if state not in (0, 1, 2, 3):
            raise ValueError("任务状态必须为 0-3")
        if isinstance(progress, (list, tuple)):
            value = int(progress[0]) if progress else 0
        else:
            value = int(progress or 0)
        value = max(0, value)
        self.store.quest_set(int(role_id), int(quest_id), state, value)
        for handler in self._online_handlers(role_id):
            self._send(handler, 125, handler.quest_list())
        self._audit(
            operator, "set_quest", "role", role_id,
            {"quest_id": int(quest_id), "state": state, "progress": value}, ip,
        )
        return {"role_id": int(role_id), "quest_id": int(quest_id),
                "state": state, "progress": value}

    def delete_quest(self, role_id: int, quest_id: int, operator: str, ip: str) -> dict:
        self._require_role(role_id)
        self.store.quest_delete(int(role_id), int(quest_id))
        for handler in self._online_handlers(role_id):
            self._send(handler, 125, handler.quest_list())
        self._audit(
            operator, "delete_quest", "role", role_id, {"quest_id": int(quest_id)}, ip
        )
        return {"role_id": int(role_id), "quest_id": int(quest_id), "deleted": True}

    # ---------- 全服运营 ----------

    def broadcast_notice(
        self, text: str, sender: str, channel: int, operator: str, ip: str
    ) -> dict:
        text = (text or "").strip()
        if not text:
            raise ValueError("公告内容不能为空")
        sender = (sender or "系统公告").strip()[:32]
        channel = int(channel if channel is not None else 7)
        if channel not in (0, 1, 2, 3, 4, 5, 6, 7):
            channel = 7
        delivered = (
            self.game.broadcast_notice(text[:500], sender, channel)
            if self.game is not None
            else 0
        )
        self._audit(
            operator, "broadcast_notice", "world", "",
            {"text": text, "sender": sender, "channel": channel, "delivered": delivered}, ip,
        )
        return {
            "delivered": delivered,
            "online_available": self.online_available,
        }

    def grant_online(
        self, goods_id: int, num: int, notice: str, operator: str, ip: str
    ) -> dict:
        try:
            item = item_from_config(int(goods_id), num=max(1, min(999, int(num))))
        except KeyError as exc:
            raise ValueError("物品不存在：%s" % goods_id) from exc
        count = max(1, min(999, int(num)))
        notice = (notice or "").strip()
        sessions = self.online_sessions()
        delivered = 0
        for session in sessions:
            role_id = int(session["role_id"])
            bag_type = int(item.get("type", BAG_DRUG))
            # 配置里的 type 可能是脏值；越界包位会让 bag_add 写进不存在的背包页
            if bag_type not in (BAG_OUTFIT, BAG_DRUG, BAG_MATERIAL, BAG_QUEST, BAG_MISC):
                raise ValueError("物品 %s 的背包类型非法：%s" % (goods_id, bag_type))
            slot, new_slot = self.store.bag_add(role_id, bag_type, item)
            if slot < 0:
                continue
            stored = self.store.bag(role_id).get((bag_type, slot), item)
            if new_slot:
                op = {"op": 0, "slot": slot, "item": stored}
            else:
                op = {"op": 1, "bag_type": bag_type, "slot": slot,
                      "num": int(stored.get("num", count))}
            from game.handlers.activity import chat_payload

            text = notice or ("全服福利：%s x%d" % (item.get("name", "物品"), count))
            for handler in self._online_handlers(role_id):
                self._send(handler, 68, update_goods_payload([op]))
                self._send(handler, 160, chat_payload(7, 0, "系统公告", text, is_gm=1))
            delivered += 1
        self._audit(
            operator, "grant_online", "world", "",
            {"goods_id": int(goods_id), "num": count, "delivered": delivered,
             "notice": notice}, ip,
        )
        return {
            "goods_id": int(goods_id),
            "num": count,
            "delivered": delivered,
            "online_available": self.online_available,
        }

    # ---------- 世界 ----------

    def list_scenes(self) -> list[dict]:
        ids: set[int] = set()
        for key in (self.cfg.get("scene_names") or {}):
            try:
                ids.add(int(key))
            except (TypeError, ValueError):
                continue
        for session in self.online_sessions():
            ids.add(int(session["scene_id"]))
        if self.game is not None:
            ids.update(int(sid) for sid in getattr(self.game.monsters, "_scenes", {}).keys())
        if self.scenes is not None and getattr(self.scenes, "_scenes", None):
            ids.update(int(sid) for sid in self.scenes._scenes.keys())
        online: dict[int, int] = {}
        for session in self.online_sessions():
            online[int(session["scene_id"])] = online.get(int(session["scene_id"]), 0) + 1
        out: list[dict] = []
        for scene_id in sorted(ids):
            total = alive = 0
            if self.game is not None:
                monsters = self.game.monsters.scene(scene_id)
                total = len(monsters)
                alive = sum(1 for monster in monsters if monster.alive)
            out.append({
                "scene_id": scene_id,
                "name": self.scene_name(scene_id),
                "online": online.get(scene_id, 0),
                "monsters_alive": alive,
                "monsters_total": total,
            })
        return out

    def respawn_scene(
        self, scene_id: int, operator: str, ip: str
    ) -> dict:
        if not self.valid_scene(scene_id):
            raise ValueError("场景不存在")
        revived: list = []
        if self.game is not None:
            revived = self.game.monsters.respawn_scene(int(scene_id))
            for monster in revived:
                self.game.broadcast_scene(
                    int(scene_id),
                    132,
                    sprite_view_npc_payload(
                        monster.sprite_id, monster.name, monster.x, monster.y,
                        obj_id=monster.obj_id, hp=monster.hp, max_hp=monster.max_hp,
                        speed=monster.speed, grade=monster.grade, can_hit=1,
                    ),
                )
        self._audit(
            operator, "respawn_scene", "scene", scene_id,
            {"revived": len(revived)}, ip,
        )
        return {"scene_id": int(scene_id), "revived": len(revived),
                "online_available": self.online_available}

    def toggle(self, name: str, value, operator: str, ip: str) -> dict:
        name = str(name or "")
        if name not in ("monster_ai", "scene_extras"):
            raise ValueError("开关名称必须是 monster_ai 或 scene_extras")
        enabled = bool(value)
        if self.game is not None:
            setattr(self.game, name, enabled)
        self.cfg[name] = enabled
        self._audit(operator, "toggle", "world", name, {"value": enabled}, ip)
        return {
            "monster_ai": bool(getattr(self.game, "monster_ai", self.cfg.get("monster_ai", False)))
            if self.game is not None else bool(self.cfg.get("monster_ai", False)),
            "scene_extras": bool(getattr(self.game, "scene_extras", self.cfg.get("scene_extras", False)))
            if self.game is not None else bool(self.cfg.get("scene_extras", False)),
        }

    # ---------- 静态配置 ----------

    def _config_path(self, name: str) -> str:
        if name not in MANAGED_CONFIGS:
            raise ValueError("不支持的配置文件")
        return os.path.join(self.config_dir, name)

    def list_configs(self) -> list[dict]:
        items: list[dict] = []
        for name in MANAGED_CONFIGS:
            path = self._config_path(name)
            try:
                stat = os.stat(path)
                items.append({
                    "name": name,
                    "size": int(stat.st_size),
                    "mtime": int(stat.st_mtime),
                })
            except OSError:
                items.append({"name": name, "size": 0, "mtime": 0})
        return items

    def read_config(self, name: str) -> dict:
        path = self._config_path(name)
        try:
            with open(path, encoding="utf-8-sig") as fh:
                text = fh.read()
        except OSError as exc:
            raise KeyError("配置文件不存在：%s" % name) from exc
        try:
            parsed = json.loads(text)
        except ValueError:
            parsed = None
        return {"name": name, "text": text, "json": parsed}

    def _validate_candidate(self, name: str, parsed) -> list[str]:
        """在临时目录中放候选配置，跑 asset_check；items.json 额外校验图标。"""
        issues: list[str] = []
        with tempfile.TemporaryDirectory(prefix="zjh_gm_") as tmp:
            for source in set(MANAGED_CONFIGS) | {"scenes.json"}:
                src = os.path.join(self.config_dir, source)
                if os.path.isfile(src) and source != name:
                    shutil.copy2(src, os.path.join(tmp, source))
            target = os.path.join(tmp, name)
            with open(target, "w", encoding="utf-8") as fh:
                json.dump(parsed, fh, ensure_ascii=False, indent=2)
            check_cfg = dict(self.cfg)
            check_cfg["asset_index"] = os.path.join(self.config_dir, "asset_index.json")
            check_cfg["npcs_json"] = os.path.join(tmp, "npcs.json")
            check_cfg["scenes_json"] = os.path.join(tmp, "scenes.json")
            scn_dir = self.cfg.get("scn_dir")
            if scn_dir and not os.path.isabs(scn_dir):
                check_cfg["scn_dir"] = os.path.normpath(
                    os.path.join(self.base_dir, scn_dir)
                )
            try:
                issues.extend(asset_check.verify(check_cfg))
            except Exception as exc:  # 校验器自身异常也不能放过坏配置
                issues.append("资源校验异常：%s" % exc)
        if name == "items.json":
            try:
                with open(
                    os.path.join(self.config_dir, "asset_index.json"), encoding="utf-8"
                ) as fh:
                    pgg = (json.load(fh) or {}).get("pgg") or {}
            except (OSError, ValueError):
                pgg = {}
            if isinstance(parsed, dict):
                for key, item in parsed.items():
                    if not isinstance(item, dict):
                        issues.append("物品 %s 不是对象" % key)
                        continue
                    try:
                        icon = int(item.get("icon", -1))
                    except (TypeError, ValueError):
                        icon = -1
                    if not asset_check.icon_ok(pgg, icon):
                        issues.append("物品 %s 的 icon_id %s 不在资源索引内" % (key, icon))
                    for field in ("id", "type", "name"):
                        if field not in item:
                            issues.append("物品 %s 缺少字段 %s" % (key, field))
        return issues

    def write_config(
        self, name: str, text: str, operator: str, ip: str
    ) -> dict:
        path = self._config_path(name)
        if len(text or "") > 4 * 1024 * 1024:
            raise ValueError("配置文件过大（上限 4MB）")
        try:
            parsed = json.loads(text)
        except ValueError as exc:
            self._audit(operator, "write_config", "config", name,
                        {"error": "invalid json"}, ip, False)
            raise ValueError("JSON 语法错误：%s" % exc) from exc
        issues = self._validate_candidate(name, parsed)
        if issues:
            self._audit(operator, "write_config", "config", name,
                        {"error": issues}, ip, False)
            raise ValueError("配置校验失败：" + "；".join(issues[:5]))
        backup_path = ""
        if os.path.isfile(path):
            stamp = time.strftime("%Y%m%d_%H%M%S")
            backup_path = "%s.bak_%s" % (path, stamp)
            suffix = 1
            while os.path.exists(backup_path):
                backup_path = "%s.bak_%s_%d" % (path, stamp, suffix)
                suffix += 1
            shutil.copy2(path, backup_path)
        tmp_path = path + ".tmp"
        with open(tmp_path, "w", encoding="utf-8") as fh:
            fh.write(text)
        os.replace(tmp_path, path)
        static_conf.reload()
        self._refresh_caches(name)
        self._audit(
            operator, "write_config", "config", name,
            {"backup": os.path.basename(backup_path) if backup_path else "",
             "size": len(text)}, ip,
        )
        return {
            "name": name,
            "backup": os.path.basename(backup_path) if backup_path else "",
            "size": len(text),
        }

    def _refresh_caches(self, name: str) -> None:
        try:
            global_dir = os.path.abspath(str(static_conf.DEFAULT_DIR))
            if os.path.abspath(self.config_dir) != global_dir:
                return
            if name == "items.json":
                from zjh import inventory

                inventory._ITEMS = static_conf.load("items.json")
                inventory.DEFAULT_ICONS = tuple(
                    sorted({int(item["icon"]) for item in inventory._ITEMS.values()})
                )
            elif name == "npcs.json":
                from zjh.npc_conf import CONF

                CONF.reload_if_changed()
        except Exception:
            log.exception("GM 热重载缓存失败：%s", name)

    # ---------- 备份 / 日志 / 审计 ----------

    def list_backups(self) -> list[dict]:
        items: list[dict] = []
        try:
            names = os.listdir(self.backup_dir)
        except OSError:
            return items
        for name in names:
            if not name.endswith(".db"):
                continue
            path = os.path.join(self.backup_dir, name)
            try:
                stat = os.stat(path)
            except OSError:
                continue
            items.append({
                "name": name,
                "size": int(stat.st_size),
                "mtime": int(stat.st_mtime),
            })
        items.sort(key=lambda item: (item["mtime"], item["name"]), reverse=True)
        return items

    def snapshot(self, operator: str, ip: str) -> dict:
        path = backup.snapshot_db(
            self.db_path,
            self.backup_dir,
            int(self.cfg.get("backup_keep", 20)),
        )
        if not path:
            self._audit(operator, "snapshot", "db", "", {"error": "snapshot failed"}, ip, False)
            raise ValueError("数据库快照失败（数据库文件不存在或不可读）")
        self._audit(operator, "snapshot", "db", os.path.basename(path), {}, ip)
        return {"name": os.path.basename(path)}

    def read_server_log(self, lines: int = 200, keyword: str = "") -> dict:
        count = max(1, min(2000, int(lines)))
        if not os.path.isfile(self.log_path):
            return {"lines": [], "path": "logs/server.log", "keyword": keyword}
        try:
            with open(self.log_path, encoding="utf-8", errors="replace") as fh:
                tail = list(deque(fh, maxlen=count))
        except OSError as exc:
            raise KeyError("日志文件不可读：%s" % exc) from exc
        if keyword:
            tail = [line for line in tail if keyword in line]
        return {
            "lines": [line.rstrip("\n") for line in tail],
            "path": "logs/server.log",
            "keyword": keyword,
        }

    def audit_logs(
        self, action: str, target_id: str, page: int, page_size: int
    ) -> dict:
        return self.store.list_audit_logs(action, target_id, page, page_size)
