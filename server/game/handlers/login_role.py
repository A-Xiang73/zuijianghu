"""§6.2 game/handlers/login_role：M2/M3 登录与角色：Cmd 277/20/18/16/22/6/217/1。"""

from __future__ import annotations

import logging
import time
from typing import Any

import logging

import socketserver

import threading

import time

from zjh import quests

from game.world.combat_engine import (

    after_fight_payload,

    despawn_payload,

    hpmp_payload,

    reward_payload,

    skill_result_payload,

)

from zjh.constants import (

    DEFAULT_MAP_NAME,

    DEFAULT_OBJ_ID,

    DEFAULT_SCENE_ID,

    JOBS,

    MAX_ROLES,

    valid_looks,

)

from zjh.inventory import (

    BAG_DRUG,

    BAG_MATERIAL,

    BAG_MISC,

    BAG_OUTFIT,

    BAG_QUEST,

    MAX_BAG_SLOTS,

    bag_payload,

    change_outfit_error_payload,

    change_outfit_payload,

    heal_amount,

    item_from_config,

    npc_talk_payload,

    remove_goods_confirm_payload,

    remove_goods_done_payload,

    remove_goods_error_payload,

    update_goods_payload,

)

from zjh.npc_conf import CONF as NPC_CONF

from zjh.menus import function_state_payload
from zjh.inventory import bag_slots

from core.buffer import Reader, Writer

from core.framing import build_game_response, read_frame

from zjh.resource import build_update_res_frames, resolve_res_root

from game.world.models import (

    create_template_payload,

    decode_move,

    init_constant_payload,

    join_error_payload,

    join_game_payload,

    keymap_payload,

    next_exp,

    role_property_payload,

    scene_payload,

    scene_ready_payload,

    skill_payload,

    sprite_view_npc_payload,

    sprite_view_self_payload,

    system_set_payload,

    write_role_info,

)

from game.world.models import MonsterManager


log = logging.getLogger("zjh.game.login_role")


def on_login(handler, payload: bytes) -> None:
    """Cmd 277 LOGIN_GAME_MESSAGE（GameWorld.java:3373-3416）."""
    r = Reader(payload)
    uid = 0
    try:
        r.i16()                          # ResVer
        r.u8(); r.u8(); r.u8(); r.u8()   # 1, 9, 0, 64
        r.string()                       # CHANNELS
        uid = r.i32()
        r.string()                       # password
    except ValueError:
        log.warning("bad 277 payload")
    handler.uid = uid
    log.info("game login uid=%s known=%s", uid, bool(handler.store.account(uid)))
    # ok=1, needUpdateRes=固定0（跳过在线热更）, securityPwState=0
    handler.send(277, b"\x01\x00\x00")
    handler.start_heartbeat()

def on_role_list(handler, payload: bytes) -> None:
    """Cmd 20 GET_ROLELIST_MESSAGE（RoleLogin.java:1125-1160, 1286-1298）."""
    uid = handler.uid or 0
    roles = handler.store.roles(uid)[:MAX_ROLES] if uid else []
    w = Writer()
    w.u8(1)                              # status = 成功
    w.u8(len(roles))
    for role in roles:
        write_role_info(w, role, handler.map_name(int(role["scene_id"])))
    handler.send(20, w.data())

def on_delete_role(handler, payload: bytes) -> None:
    """Cmd 22 DEL_ROLE_MESSAGE（RoleLogin.java:1564-1593）."""
    r = Reader(payload)
    try:
        role_id = r.i32()
        r.string()                       # securityPw
    except ValueError:
        handler.send(22, b"\x00" + Writer().string("参数错误").data())
        return
    uid = handler.uid or 0
    if uid and handler.store.delete_role(uid, role_id):
        handler.send(22, b"\x01")
    else:
        handler.send(22, b"\x00" + Writer().string("角色不存在").data())

# ---------- M3 建角 ----------

def on_role_template(handler, payload: bytes) -> None:
    """Cmd 18 GET_ROLEORIGINAL_MESSAGE（RoleLogin.java:1233-1284）."""
    handler.send(18, create_template_payload())

def on_create_role(handler, payload: bytes) -> None:
    """Cmd 16 CREATE_ROLE_MESSAGE（RoleLogin.java:1079-1123, 1306-1315）."""
    r = Reader(payload)
    try:
        name = r.string().strip()
        job = r.u8()
        sex = r.u8()
        hair_id = r.i16()
        face_id = r.i16()
    except ValueError:
        handler.send(16, b"\x02")           # 创建失败
        return

    uid = handler.uid or 0
    if not uid:
        handler.send(16, b"\x02")
        return
    if not (2 <= len(name) <= 12) or any(ch.isspace() or ord(ch) < 32 for ch in name):
        handler.send(16, b"\x05")           # 非法名
        return
    if handler.store.role_by_name(name):
        handler.send(16, b"\x04")           # 重名
        return
    if not (0 <= job < JOBS and sex in (0, 1)) or not valid_looks(sex, hair_id, face_id):
        handler.send(16, b"\x02")
        return
    if len(handler.store.roles(uid)) >= MAX_ROLES:
        handler.send(16, b"\x02")           # 角色已满
        return

    role = handler.store.create_role(uid, name, job, sex, hair_id, face_id)
    if role is None:
        handler.send(16, b"\x04" if handler.store.role_by_name(name) else b"\x02")
        return
    # 新号初始道具：轻功丹（Cmd 8 传送消耗）。每枚可传送一次，先给 5 枚，
    # 后续可由 NPC 购买补充；不送的话「传送」永远提示没有轻功丹。
    try:
        handler.store.bag_add(
            int(role["role_id"]), BAG_MATERIAL, item_from_config(100004, num=5)
        )
    except KeyError:
        log.warning("items.json missing 100004 轻功丹, skip starter items")
    # 新手衣袍：原服引导第 1 步「装备衣袍」要求行囊里有可穿的衣袍，
    # 新号初始银两为 0，买不起杂货铺的粗布侠衣，所以随角色发放。
    try:
        handler.store.bag_add(
            int(role["role_id"]), BAG_OUTFIT, item_from_config(300021, num=1)
        )
    except KeyError:
        log.warning("items.json missing 300021 粗布侠衣, skip starter outfit")
    w = Writer()
    w.u8(1)                              # 成功，紧接 RoleInfo
    write_role_info(w, role, handler.map_name(int(role["scene_id"])))
    handler.send(16, w.data())

# ---------- M3 进服 ----------

def on_join_game(handler, payload: bytes) -> None:
    """Cmd 6 JOIN_GAME_MESSAGE → 7 + 609/2/27/33/28..31/44/125/32."""
    r = Reader(payload)
    role_id = 0
    try:
        r.u8(); r.u8(); r.u8(); r.u8()   # 1, 9, 0, 61
        r.string()                       # CHANNELS
        r.i32()                          # uid
        r.string()                       # password
        role_id = r.i32()
    except ValueError:
        log.warning("bad 6 payload")

    uid = handler.uid or 0
    role = handler.store.role(role_id) if role_id > 0 else None
    if role is not None and int(role["uid"]) != uid:
        role = None
    if role is None:
        handler.send(7, join_error_payload(3))   # 角色不存在
        return

    # 死亡状态下线后重新登录：客户端一进游戏就会按 hp=0 进入死亡状态，
    # 而死亡菜单数据要等 Cmd 10 才下发，GameScreen.draw 的 paintMenu 会读到
    # null 数组连续抛 NPE，画面卡在「初始化场景 100%」。
    # 这里等同于玩家在死亡菜单里选「回城复活」，先满血回城再走正常进场景流程。
    if int(role["hp"]) <= 0:
        from game.handlers.combat import (  # 延迟导入避免 handler 循环引用
            TOWN_SPAWN_X, TOWN_SPAWN_Y,
        )

        hp, mp = int(role["max_hp"]), int(role["max_mp"])
        handler.store.update_vitals(int(role["role_id"]), hp=hp, mp=mp)
        scene_id = int(DEFAULT_SCENE_ID)
        x, y = int(TOWN_SPAWN_X), int(TOWN_SPAWN_Y)
        if handler.scenes is not None and not handler.scenes.is_walkable(
            scene_id, x, y, margin=0
        ):
            x, y = handler.scenes.nearest_walkable(scene_id, x, y, margin=1)
        handler.store.update_position(int(role["role_id"]), x, y, scene_id)
        handler.server.monsters.release_near(  # type: ignore[attr-defined]
            scene_id, x, y, scenes=handler.scenes
        )
        handler.death_by = ""
        role = handler.store.role(int(role["role_id"]))
        log.info(
            "role %s auto-relived on login at %s,%s scene=%s",
            role["role_id"], x, y, scene_id,
        )

    handler.role_id = int(role["role_id"])
    handler.scene_id = int(role["scene_id"])
    handler.x = int(role["map_x"])
    handler.y = int(role["map_y"])
    if handler.scenes is not None and not handler.scenes.is_walkable(handler.scene_id, handler.x, handler.y, margin=0):
        handler.x, handler.y = handler.scenes.nearest_walkable(handler.scene_id, handler.x, handler.y, margin=1)
        handler.store.update_position(handler.role_id, handler.x, handler.y, handler.scene_id)

    handler.send(7, join_game_payload(
        role, handler.map_name(handler.scene_id), handler.store.equip(handler.role_id)
    ))
    handler.send(609, init_constant_payload())
    # 441 FUNCTION_STATE_MESSAGE：不下发的话点「功能 / 交互」会在
    # FunctionMenuManager.initTreeMenu 抛 NPE 崩主循环（见 menus.py）。
    handler.send(441, function_state_payload())
    handler.send(2, system_set_payload())
    handler.send(
        27,
        skill_payload(
            int(role["job"]),
            skill_levels=handler.store.skill_levels(handler.role_id),
        ),
    )
    handler.send(33, keymap_payload(handler.store.keymap(handler.role_id)))
    for cmd, bag_type in ((28, BAG_OUTFIT), (29, BAG_DRUG),
                          (30, BAG_MATERIAL), (31, BAG_QUEST)):
        handler.send(cmd, bag_payload(
            bag_type,
            handler.store.bag_entries(handler.role_id, bag_type),
            bag_slots(role, bag_type),
        ))
    # 44 必须给 maxSlots+cnt 两个字节，CampaignBoxClient.snapshot 才走原生分支。
    handler.send(44, bag_payload(
        BAG_MISC,
        handler.store.bag_entries(handler.role_id, BAG_MISC),
        bag_slots(role, BAG_MISC),
    ))
    # 活动任务（type=9）没有 NPC 接取入口，进服时预置，否则「活动」页签空白。
    from game.handlers import quest_npc
    quest_npc.ensure_activity_quests(handler)
    handler.send(125, handler.quest_list())
    if handler.store.unread_mail_count(handler.role_id) > 0:
        handler.send(215, b"")
    handler.send(32, scene_payload(handler.scene_id, handler.map_name(handler.scene_id)))

def on_quit(handler, payload: bytes) -> None:
    """Cmd 217：回 string(defaultRemind="")，触发 PageIo 优雅断开."""
    handler.send(217, b"\x00\x00")

def on_ack(handler, payload: bytes) -> None:
    return
