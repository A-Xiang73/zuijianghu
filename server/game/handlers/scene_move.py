"""§6.2 game/handlers/scene_move：M3 场景与移动：Cmd 32/10/45/132/133/39/11/516。"""

from __future__ import annotations

import logging
import time
from typing import Any

import logging

import random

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

from game.world.scene_manager import SCENE_NPCS, scene_npc_id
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


log = logging.getLogger("zjh.game.scene_move")


def on_scene_ready(handler, payload: bytes) -> None:
    """Cmd 10 ENTERSCENE_READY_MESSAGE（GameWorld.java:6750-6799）."""
    NPC_CONF.reload_if_changed()
    # 传送后客户端会先补发旧场景的 133，再发这条 10；10 到达即恢复坐标采信。
    handler._await_scene_ready = False
    role = handler.store.role(handler.role_id) if handler.role_id else None
    dead = bool(role is not None and int(role["hp"]) <= 0)
    # 传送后客户端会先发 133（旧场景坐标）再发 10；这条日志用来核对
    # 「Cmd 10 下发的落点」是否被 Cmd 133 覆盖成上一张图的坐标。
    log.info(
        "scene_ready role=%s scene=%s pos=(%s,%s) dead=%s",
        handler.role_id, handler.scene_id, handler.x, handler.y, dead,
    )
    # 死亡进场景要带 isDead + deathTitle，否则客户端把角色当活人，
    # 复活菜单也不会弹（role 6 的 hp=0 可直接复现）。
    from game.handlers.combat import DEATH_MENU

    handler.send(10, scene_ready_payload(
        handler.x, handler.y, dead=dead,
        # 客户端自行拼「你被 + deathTitle + 杀死了」，这里再传怪名会重复成
        # 「你被野狼野狼杀死了」，因此只传空串。
        death_title="",
        death_menu=DEATH_MENU,
    ))
    # 非登录路径进场景（传送 / 断线重连）同样补齐活动任务并刷新列表。
    # 无条件推 125：客户端在进入游戏时 RoleLogin.done() 会 initNewRole()
    # 重建 roleQuestList，登录阶段先发的 125 会被清空，任务列表就变空白。
    # Cmd 10 是客户端场景初始化完成后才发的，此时补发一定落在重建之后。
    from game.handlers import quest_npc
    quest_npc.ensure_activity_quests(handler)
    handler.send(125, handler.quest_list())
    handler.push_self_sprite()
    handler.push_scene_npcs()
    broadcast_role_enter(handler)
    if getattr(handler.server, "scene_extras", False):
        from game.handlers import activity

        activity.push_entry_guide(handler)


def broadcast_role_enter(handler) -> None:
    """同场景多人视野同步：互相下发 Cmd 132（spriteType=3）。"""
    if not handler.role_id or not hasattr(handler.server, "scene_handlers"):
        return
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    self_equip = handler.store.equip(handler.role_id)
    self_pkt = sprite_view_self_payload(role, handler.x, handler.y, equip=self_equip)
    peers = handler.server.scene_handlers(handler.scene_id, exclude=handler)
    for peer in peers:
        peer_rid = getattr(peer, "role_id", None)
        if not peer_rid or int(peer_rid) == int(handler.role_id):
            continue
        # 1. 把自己推给对方
        try:
            peer.send(132, self_pkt)
        except OSError:
            handler.server.unregister_handler(peer)
            continue
        # 2. 把对方推给自己
        peer_role = handler.store.role(int(peer_rid))
        if peer_role is not None:
            peer_equip = handler.store.equip(int(peer_rid))
            handler.send(
                132,
                sprite_view_self_payload(peer_role, int(peer.x), int(peer.y), equip=peer_equip),
            )


def broadcast_role_leave(handler, scene_id: int | None = None) -> None:
    """玩家切图或离场时向原场景其他在线玩家广播 Cmd 132 离场。"""
    if not handler.role_id or not hasattr(handler.server, "broadcast_scene_except"):
        return
    sid = int(handler.scene_id if scene_id is None else scene_id)
    handler.server.broadcast_scene_except(
        sid, handler, 132, despawn_payload(int(handler.role_id), sprite_type=3)
    )

def push_self_sprite(handler) -> None:
    """自身 132 必须在 cmd 10 之前发：客户端处理 10 时先 setUser，
    之后 132 会走“已存在”分支而跳过 gUser.scene 赋值，导致不绘制。"""
    role = handler.store.role(handler.role_id) if handler.role_id else None
    if role is not None:
        equip = handler.store.equip(handler.role_id)
        handler.send(132, sprite_view_self_payload(role, handler.x, handler.y, equip=equip))

def push_scene_npcs(handler) -> None:
    """NPC(canHit=0) 与可打怪(canHit=1, hp>0) 分开下发."""
    npc_coords = handler.push_npcs() or []
    monsters = handler.server.monsters.ensure_scene(  # type: ignore[attr-defined]
        handler.scene_id,
        handler.x,
        handler.y,
        scenes=handler.scenes,
        avoid=npc_coords,
    )
    for m in monsters:
        if not m.alive:
            continue
        handler.send(
            132,
            sprite_view_npc_payload(
                m.sprite_id, m.name, m.x, m.y,
                obj_id=m.obj_id, hp=m.hp, max_hp=m.max_hp,
                speed=m.speed, grade=m.grade, can_hit=1,
                imgs=m.imgs if m.imgs else None,
            ),
        )
    if getattr(handler.server, "scene_extras", False):
        from game.handlers import quest_npc

        handler.send(9, quest_npc.npc_lead_list_payload(handler))

    # 若角色已处于骑乘状态，进图就绪后恢复坐骑模型与移速（避免切图/重登后下马）
    if handler.role_id and hasattr(handler.store, "kv_get"):
        mount = handler.store.kv_get(handler.role_id, "mount", "state", None)
        if isinstance(mount, dict) and mount.get("mounted"):
            from game.handlers import pets_mounts
            from zjh.constants import MOUNT_SPEED_BONUS, SPEED

            h_obj = int(mount.get("horse_obj", 3001))
            bonus = int(mount.get("speed_bonus", MOUNT_SPEED_BONUS))
            handler.send(238, pets_mounts.horse_change_payload(role, True, h_obj, SPEED + bonus))

# 野外/副本场景的本地化 NPC：名字按地形主题取，模型按 scene_id 确定性抽取。
# 目的：不同地图不再刷出同一组 NPC；已配置的城镇仍以 npcs.json 为准。
_WILD_NPC_NAMES = {
    "wild": ("猎户", "采药人", "巡山弟子", "货郎", "守夜人", "樵夫",
             "牧羊人", "说书人", "铸剑师", "游方郎中", "镖师", "渔翁"),
    "snow": ("守山老人", "猎户", "采药人", "雪原向导", "冰匠", "皮货商",
             "雪岭哨兵", "凿冰人", "驯鹿人", "温泉掌柜"),
    "cave": ("采药人", "守洞人", "矿工", "游侠", "盗墓客", "石匠",
             "炼丹师", "火把贩", "洞穴向导", "拾荒者"),
    "water": ("渔夫", "船家", "采珠人", "渡口艄公", "织网娘", "水贼降卒",
              "莲农", "江畔琴师", "鱼贩", "摆渡童子"),
    "desert": ("商队护卫", "驼夫", "寻宝人", "沙盗降卒", "皮革匠",
               "绿洲酒保", "占卜师", "向导", "马贩", "盐商"),
    "demon": ("守夜人", "游侠", "除魔弟子", "驱邪道人", "殓尸人",
              "符纸商", "夜巡捕快", "血战老兵", "镇魔书生", "守灯人"),
    "sect": ("门派弟子", "执事", "守卫", "传功长老", "藏书阁童子",
             "药庐弟子", "演武教头", "山门知客", "杂役", "护法"),
    "tower": ("守塔人", "试炼向导", "塔灵侍者", "机关匠", "层主随从",
              "试炼登记官", "疗伤医女", "宝物看守", "残卷商人", "扫塔人"),
}
# 通用营生：与主题名混用，避免同主题几十张图都只刷那 10 个职业。
_NPC_ROLE_EXTRA = ("铁匠", "药童", "书生", "农妇", "货郎", "更夫", "脚夫",
                   "账房", "绣娘", "酒保", "小贩", "杂役", "马夫", "木匠",
                   "石匠", "医师", "厨娘", "车夫", "琴师", "采买")
# 原版 Q 版纸娃娃 NPC 池（剔除 1013 木牌 / 1014 空 / 1025 圣诞 / 1026 舞狮 / 1029 花篮 / 1048 金鸟）
_THEME_NPC_OBJS = {
    "wild": (1012, 1015, 1016, 1031, 1032, 1033),
    "snow": (1017, 1018, 1019, 1034, 1035, 1041),
    "cave": (1020, 1021, 1022, 1036, 1042, 1043),
    "water": (1024, 1028, 1030, 1037, 1044, 1045),
    "desert": (1015, 1016, 1017, 1038, 1046, 1047),
    "demon": (1018, 1019, 1020, 1039, 1040, 1049),
    "sect": (1021, 1022, 1024, 1031, 1032, 1030),
    "tower": (1028, 1030, 1033, 1034, 1041, 1049),
}

# 全局纯正 Q 版纸娃娃人形 NPC 池（共 29 个，避开全部非人形/节日造型）
_ALL_NPC_OBJS = (
    1012, 1015, 1016, 1017, 1018, 1019, 1020, 1021, 1022, 1024,
    1028, 1030, 1031, 1032, 1033, 1034, 1035, 1036, 1037, 1038,
    1039, 1040, 1041, 1042, 1043, 1044, 1045, 1046, 1047, 1049,
)

_NPC_OBJ_ASSIGN: dict[int, tuple[int, ...]] | None = None
_NPC_OBJ_RESOLVED: dict[int, tuple[int, ...]] | None = None


def _npc_obj_assignment() -> dict[int, tuple[int, ...]]:
    """给每张非城镇图分配互不相同的 NPC 模型组合（按 scene_id 升序确定性生成）。

    只按 scene_id 抽样时，33 个人形模型里 3 个一组的组合仍会撞车
    （实测 1095 与 1109 完全相同）；这里像野怪一样维护一个 used 集合，
    撞车就换盐重抽，保证跨图不会出现一模一样的 NPC 阵容。
    """
    global _NPC_OBJ_ASSIGN
    if _NPC_OBJ_ASSIGN is not None:
        return _NPC_OBJ_ASSIGN
    from game.world.models import SCENE_MAP_TYPE, scene_theme

    used: set[tuple[int, ...]] = set()
    out: dict[int, tuple[int, ...]] = {}
    for sid in sorted(SCENE_MAP_TYPE):
        if SCENE_MAP_TYPE[sid] == 2:
            continue
        theme = scene_theme(sid)
        count = 3 if theme in ("wild", "snow", "water", "cave", "desert") else 2
        obj_pool = _THEME_NPC_OBJS.get(theme) or _THEME_NPC_OBJS["wild"]
        grot = (sid * 7) % len(_ALL_NPC_OBJS)
        rotated = _ALL_NPC_OBJS[grot:] + _ALL_NPC_OBJS[:grot]
        window = list(dict.fromkeys(list(obj_pool) + list(rotated)))[: len(obj_pool) + 8]
        pick: tuple[int, ...] | None = None
        for salt in range(64):
            rnd = random.Random(sid * 3571 + 11 + salt * 7919)
            cand = tuple(sorted(rnd.sample(window, min(count, len(window)))))
            if cand not in used:
                pick = cand
                break
        if pick is None:
            pick = tuple(sorted(rnd.sample(window, min(count, len(window)))))
        used.add(pick)
        out[int(sid)] = pick
    _NPC_OBJ_ASSIGN = out
    return out


def _resolved_npc_objs() -> dict[int, tuple[int, ...]]:
    """在「避开本图怪模型」的前提下，重新保证每张图的 NPC 组合全局唯一。

    _npc_obj_assignment 只保证原始抽样不撞车；随后为了不和野怪同脸，
    个别模型会被替换掉，替换后可能又和别的图撞组合（实测 1003 与 3004）。
    这里按 scene_id 升序逐图重算，撞车就换盐，缓存结果保持幂等。
    """
    global _NPC_OBJ_RESOLVED
    if _NPC_OBJ_RESOLVED is not None:
        return _NPC_OBJ_RESOLVED
    from game.world.models import (
        SCENE_MAP_TYPE,
        scene_theme,
        templates_for_scene,
    )

    used: set[tuple[int, ...]] = set()
    out: dict[int, tuple[int, ...]] = {}
    for sid in sorted(SCENE_MAP_TYPE):
        if SCENE_MAP_TYPE[sid] == 2:
            continue
        theme = scene_theme(sid)
        count = 3 if theme in ("wild", "snow", "water", "cave", "desert") else 2
        mobs = {int(t["obj_id"]) for t in templates_for_scene(sid)}
        base = list(_npc_obj_assignment().get(sid) or ())
        pool = list(dict.fromkeys(
            base
            + list(_THEME_NPC_OBJS.get(theme) or _THEME_NPC_OBJS["wild"])
            + list(_ALL_NPC_OBJS)
        ))
        pool = [o for o in pool if o not in mobs]
        pick: tuple[int, ...] | None = None
        for salt in range(128):
            rnd = random.Random(sid * 9137 + 5 + salt * 7919)
            cand = tuple(sorted(rnd.sample(pool, min(count, len(pool)))))
            if cand not in used:
                pick = cand
                break
        if pick is None:
            pick = tuple(sorted(rnd.sample(pool, min(count, len(pool)))))
        used.add(pick)
        out[int(sid)] = pick
    _NPC_OBJ_RESOLVED = out
    return out


def _dynamic_scene_npcs(scene_id: int) -> list[tuple[int, int, str, int, int, bool]]:
    """为没有 scene_npcs 配置的场景生成固定的本地 NPC（同图重登不变）。"""
    from game.world.models import SCENE_MAP_TYPE, SCENE_NAME, scene_theme

    scene_id = int(scene_id)
    # 城镇一律走 npcs.json，避免自动生成和手工配置混在一起。
    if SCENE_MAP_TYPE.get(scene_id) == 2:
        return []
    theme = scene_theme(scene_id)
    names = list(_WILD_NPC_NAMES.get(theme) or _WILD_NPC_NAMES["wild"])
    count = 3 if theme in ("wild", "snow", "water", "cave", "desert") else 2
    rnd = random.Random(scene_id * 3571 + 11)
    # 主题职业 + 按 scene_id 旋转的通用营生，避免同主题每张图都是同样那 10 个
    rot = (scene_id * 5) % len(_NPC_ROLE_EXTRA)
    names += list(_NPC_ROLE_EXTRA[rot:] + _NPC_ROLE_EXTRA[:rot])
    picked = rnd.sample(names, min(count, len(names)))
    objs = list(_resolved_npc_objs().get(scene_id) or ())
    if len(objs) < count:
        obj_pool = _THEME_NPC_OBJS.get(theme) or _THEME_NPC_OBJS["wild"]
        objs = rnd.sample(list(obj_pool), min(count, len(obj_pool)))
    prefix = SCENE_NAME.get(scene_id, "")
    out: list[tuple[int, int, str, int, int, bool]] = []
    for i, role in enumerate(picked):
        label = f"{prefix}{role}" if prefix else str(role)
        # dx/dy 只是占位，真正的坐标由 pick_spawn_points 给出。
        out.append((0, 0, label, int(objs[i]), 1, False))
    return out


def _resolve_scene_npcs(handler) -> list[tuple[int, int, str, int, int]]:
    """计算当前场景所有静态 NPC 的固定世界坐标，确保不进墙/水且不随玩家位置漂移。"""
    scene_id = int(handler.scene_id)
    configured = NPC_CONF.for_scene(scene_id)
    # 未配置的野外/副本不再灌默认新手村 4 人组；否则全图 NPC 长得一模一样。
    if configured is not None:
        base_list = configured
    elif scene_id == DEFAULT_SCENE_ID:
        base_list = NPC_CONF.npcs or SCENE_NPCS
    else:
        base_list = _dynamic_scene_npcs(scene_id)

    # 非默认场景若未在 scene_npcs 单独配置，按该场景 .scn 可行走网格自动生成固定坐标
    auto_pts: list[tuple[int, int]] = []
    if configured is None and scene_id != DEFAULT_SCENE_ID and handler.scenes is not None:
        # 已经刷过的怪也要避让：否则重进场景时 NPC 会落在怪身上，出现
        # 「人形怪」或两个模型重叠。怪物侧生成时同样 avoid=npc_coords。
        monster_pts: list[tuple[int, int]] = []
        monsters = getattr(getattr(handler, "server", None), "monsters", None)
        if monsters is not None:
            try:
                monster_pts = monsters.positions(scene_id)
            except AttributeError:
                monster_pts = []
        auto_pts = handler.scenes.pick_spawn_points(
            scene_id, len(base_list), min_dist=120, avoid=monster_pts,
            seed_offset=1,
        )

    out: list[tuple[int, int, str, int, int]] = []
    for i, entry in enumerate(base_list):
        if len(entry) == 6:
            cx, cy, name, obj_id, grade, is_abs = entry
        else:
            cx, cy, name, obj_id, grade = entry
            is_abs = False
        if i < len(auto_pts):
            x, y = auto_pts[i]
        elif is_abs:
            x, y = int(cx), int(cy)
        else:
            x = max(1, handler.x + int(cx))
            y = max(1, handler.y + int(cy))
        # 场景缺 .scn（尚未下载/解析失败）时 auto_pts 为空，动态 NPC 的
        # 相对坐标 (0,0) 会全部叠在玩家脚下；改成沿首次进图的锚点一字排开。
        # 锚点缓存在 handler 上，重复 push_npcs（热改 npcs.json）时不会
        # 随着玩家走动而整体漂移。
        if not is_abs and i >= len(auto_pts):
            anchor = getattr(handler, "_npc_anchor", None)
            if anchor is None:
                anchor = (int(handler.x), int(handler.y))
                handler._npc_anchor = anchor
            x = max(1, anchor[0] - 40 - i * 70)
            y = max(1, anchor[1] - 70)
        if handler.scenes is not None and not handler.scenes.is_walkable(scene_id, x, y, margin=0):
            x, y = handler.scenes.nearest_walkable(scene_id, x, y, margin=1)
        out.append((x, y, name, obj_id, grade))
    return out


def push_npcs(handler) -> list[tuple[int, int]]:
    """只重推静态 NPC（Cmd 132 同 id 会走“已存在”分支并 setObjectDataId 换模）."""
    resolved = _resolve_scene_npcs(handler)
    stored = handler.store.quests(handler.role_id) if handler.role_id else {}
    coords: list[tuple[int, int]] = []
    for i, (x, y, name, obj_id, grade) in enumerate(resolved):
        sprite_id = scene_npc_id(handler.scene_id, i)
        coords.append((x, y))
        # 任务状态是动态的，优先级高于原服静态 flags：原服实测碧桃 flag=5（纯对话），
        # 直接下发会让客户端看不到可接任务图标，新手链断掉。
        quest_flags = quests.npc_flags_for(name, stored)
        live_flags = NPC_CONF.flags_for(handler.scene_id, name)
        if quest_flags and quest_flags[0] in (0, 1, 2):
            flags = quest_flags
        else:
            # 无任务态时用原服实测标志（对话/传送/商店/帮派/武学），
            # 再回落到默认推导。
            flags = live_flags or quest_flags
        imgs = NPC_CONF.imgs_for(handler.scene_id, name)
        handler.send(
            132,
            sprite_view_npc_payload(
                sprite_id,
                name,
                x,
                y,
                obj_id=obj_id or DEFAULT_OBJ_ID,
                grade=grade,
                can_hit=0,
                flag=flags,
                imgs=imgs,
            ),
        )
    return coords

# ---------- M4 背包 / 任务快照 ----------

def on_move(handler, payload: bytes) -> None:
    """Cmd 133 上行：更新内存与 SQLite，单人不回包."""
    move = decode_move(payload)
    if not move:
        return
    now = time.monotonic()
    # 传送后到 Cmd 10 到达前，客户端补发的 133 带的是上一张图的坐标；
    # 直接采信会把 Cmd 45 算好的落点覆盖成旧位置（表现为「传回上一张图的
    # 初始传送阵」）。旧实现只挡 2 秒，客户端加载慢时旧坐标照样覆盖落点。
    # 改成一直挡到 Cmd 10（on_scene_ready 清标记），15 秒兜底防止客户端
    # 不发 10 时坐标永久冻结。
    if getattr(handler, "_await_scene_ready", False):
        waited = now - getattr(handler, "_transfer_at", 0.0)
        if waited < 15.0:
            log.info(
                "move ignored after transfer role=%s scene=%s old=(%s,%s) keep=(%s,%s) waited=%.2f",
                handler.role_id, handler.scene_id, move["x"], move["y"],
                handler.x, handler.y, waited,
            )
            return
        handler._await_scene_ready = False
    # 场景切换期间客户端仍会补发旧场景的移动包（坐标是上一张图的），
    # 若直接采信会把刚算好的落点覆盖掉；这里记录以便定位。
    if abs(int(move["x"]) - handler.x) > 400 or abs(int(move["y"]) - handler.y) > 400:
        log.info(
            "move jump role=%s scene=%s (%s,%s) -> (%s,%s)",
            handler.role_id, handler.scene_id, handler.x, handler.y,
            move["x"], move["y"],
        )
    handler.x = int(move["x"])
    handler.y = int(move["y"])
    if handler.role_id:
        handler.store.update_position(handler.role_id, handler.x, handler.y)
        if hasattr(handler.server, "broadcast_scene_except"):
            from game.world.models import sprite_move_payload

            handler.server.broadcast_scene_except(
                handler.scene_id,
                handler,
                133,
                sprite_move_payload(
                    int(handler.role_id),
                    3,
                    handler.x,
                    handler.y,
                    move_type=int(move.get("action", 0)),
                    dir_byte=int(move.get("dir", 2)),
                ),
            )
        # 调试钩子：npcs.json 存盘后走一步即重推 Cmd 132 换模，省掉重启+重登
        if NPC_CONF.reload_if_changed():
            handler.push_npcs()

def on_property(handler, payload: bytes) -> None:
    """Cmd 39 ROLE_PROPERTY_MESSAGE（GameWorld.java:6861-6909）."""
    role = handler.store.role(handler.role_id) if handler.role_id else None
    if role is None:
        return
    handler.send(39, role_property_payload(role, handler.store.equip(handler.role_id)))

def on_transfer(handler, payload: bytes) -> None:
    """Cmd 45 传送门切换：resolve 后直接下发 Cmd 32（GameWorld.java:6801-6809, 6718-6748）."""
    if not payload:
        return
    area_id = payload[0]
    if handler.scenes is None or not handler.role_id:
        handler.send(45, b"\x00" + Writer().string("场景数据未加载").data())
        return
    target = handler.scenes.resolve(handler.scene_id, area_id)
    if target is None:
        handler.send(45, b"\x00" + Writer().string("此处无法传送").data())
        return
    src_scene, src_area = handler.scene_id, area_id
    target_scene, _target_area, x, y = target
    role = handler.store.role(handler.role_id)
    if role is not None:
        from game.world.models import check_scene_level_gate

        try:
            role_grade = int(role["grade"])
        except (KeyError, IndexError, TypeError, ValueError):
            role_grade = 1
        allowed, _req_lv, deny_msg = check_scene_level_gate(int(target_scene), role_grade)
        if not allowed:
            from game.handlers.activity import chat_payload

            handler.send(45, b"\x00" + Writer().string(deny_msg).data())
            handler.send(160, chat_payload(7, 0, "系统提示", deny_msg, is_gm=1))
            return
    broadcast_role_leave(handler, src_scene)
    handler.server.monsters.clear_aggro_for(handler.role_id)  # type: ignore[attr-defined]
    handler.scene_id = int(target_scene)
    handler.x, handler.y = int(x), int(y)
    log.info(
        "transfer role=%s %s#%s -> %s#%s spawn=(%s,%s)",
        handler.role_id, src_scene, src_area, target_scene, _target_area, x, y,
    )
    handler.store.update_position(handler.role_id, handler.x, handler.y, handler.scene_id)
    # 场景已加载过时，落点附近可能残留上一轮被拉过来的怪；传送落地先
    # 把它们惊退回巡逻态，避免「刚进图就被贴脸咬」的体验。
    from game.handlers.combat import _broadcast_released

    moved = handler.server.monsters.release_near(  # type: ignore[attr-defined]
        handler.scene_id, handler.x, handler.y, radius=150.0, scenes=handler.scenes
    )
    _broadcast_released(handler, moved)
    # 标记传送窗口：Cmd 10 到达前丢弃客户端补发的旧场景坐标。
    handler._await_scene_ready = True
    handler._transfer_at = time.monotonic()
    handler.send(32, scene_payload(handler.scene_id, handler.map_name(handler.scene_id), "传送中…"))

# 属性详情文本：客户端 Cmd 337 上行 u8 tab + u8 idx，回包 u8(1) + string。
# 不实现这条时客户端点「详情」会一直停在加载态，看起来就是按钮没反应。
_ATTR_DESC_BASE = {
    0: "气血值：角色的生命上限，归零即倒地。",
    1: "内力值：释放武功招式消耗的资源，打坐或服药可恢复。",
    2: "当前经验：累计到这一级已经获得的经验。",
    3: "下级经验：升到下一级还需要的经验值。",
    4: "活动精力值：参与日常活动消耗的精力，每日重置。",
    5: "装备评分：全身装备综合强度，越高代表装备越好。",
    6: "金钱：行走江湖通用的银两，可在商店购买药品与材料。",
    7: "元宝：充值获得的珍贵货币，可购买稀有物品。",
    8: "礼金：活动赠送的绑定额度货币。",
    9: "家族：当前所属家族，可在家族界面查看成员与贡献。",
    10: "称号：佩戴在角色名前的荣誉标识，可在外观界面切换。",
    11: "帮派：当前所属帮派，参与帮派活动可获得贡献。",
    12: "配偶：在月老处结为侠侣的玩家。",
}
_ATTR_DESC_HONOR = {
    0: "家族贡献：完成家族任务、捐献物资获得的贡献值。",
    1: "帮派贡献：参与帮派建设与帮战获得的贡献值。",
    2: "姻缘值：与侠侣共同游历、完成任务积累的亲密度。",
    3: "桃李值：收徒与传功获得的师门声望。",
    4: "通天值：挑战通天塔等高层玩法获得的积分。",
    5: "秘笈收集：已收集秘笈的完成度。",
    6: "恶名：击杀和平玩家会累积恶名，过高会被通缉。",
    7: "切磋胜利：与其他玩家切磋获胜的场次。",
    8: "切磋次数：参与玩家切磋的总场次。",
    9: "被杀次数：角色被击败的总次数。",
    10: "杀敌数量：击败怪物与其他玩家的总数。",
    11: "特殊套装：已激活的特殊套装件数。",
    12: "合成套装：通过合成获得的套装件数。",
    13: "神兵利器：持有的神兵级武器数量。",
    14: "仇恨值：在特定玩法中累积的仇恨，影响怪物优先攻击目标。",
}


def on_attr_desc(handler, payload: bytes) -> None:
    """Cmd 337 ROLE_AtrrbuiteDesc_MESSAGE（GameWorld.java:6523-6531）."""
    r = Reader(payload)
    try:
        tab = r.u8()
        idx = r.u8()
    except ValueError:
        tab, idx = 0, 0
    if tab == 0:
        text = _ATTR_DESC_BASE.get(idx)
    elif tab == 3:
        text = _ATTR_DESC_HONOR.get(idx)
    else:
        text = None
    if text is None:
        text = (
            "战斗属性：由等级、装备、武功与经脉共同决定，"
            "提升对应系统即可增加该数值。"
        )
    w = Writer()
    w.u8(1)          # 1 = 有详细说明
    w.string(text)
    handler.send(337, w.data())


def on_view_setting(handler, payload: bytes) -> None:
    """Cmd 268 ROLE_VIEW_SETTING_MESSAGE：画质切换回显（GameWorld.java:2375-2381）.

    客户端 processChangeQuality 只读 1 字节 qualityIdx，必须回同值才能
    从 LOADINGBACK 退出；不回包会一直停在切画质的加载态。
    """
    idx = payload[0] if payload else 0
    handler.send(268, bytes([int(idx) & 0xFF]))


# ---------- M4 战斗 ----------

def on_sprite_action(handler, payload: bytes) -> None:
    """Cmd 516 上行：u8 action, u8 packed(GameWorld.java:16158-16163)。

    客户端进服后会以每帧级别重发同一条动作；服务端不回会让它一直刷。
    回一条自己的 516 广播（GameWorld.java:12888-12907 需要 i32 id + type + actType + packed）。
    节流到 10Hz，避免回包风暴。
    """
    if len(payload) < 2 or not handler.role_id:
        return
    now = time.monotonic()
    if now - handler._last_action_echo < 0.1:
        return
    handler._last_action_echo = now
    w = Writer()
    w.i32(int(handler.role_id))
    w.u8(3)                 # sprite type: 3 = 玩家
    w.u8(payload[0])        # actType
    w.u8(payload[1])        # packed = dir << 5 | action
    pkt = bytes(w.buf)
    handler.send(516, pkt)
    if hasattr(handler.server, "broadcast_scene_except"):
        handler.server.broadcast_scene_except(handler.scene_id, handler, 516, pkt)


def on_see_role_info(handler, payload: bytes) -> None:
    """Cmd 54 SEE_ROLE_INFO_MESSAGE：查看他人角色资料与装备（RoleInfoView.java:497-628）."""
    from game.world.models import see_role_info_error_payload, see_role_info_payload

    r = Reader(payload)
    try:
        target_id = r.i32()
    except ValueError:
        return
    request_id = 1
    if len(payload) >= 8:
        try:
            request_id = r.i32()
        except ValueError:
            request_id = 1
    target_role = handler.store.role(int(target_id))
    if target_role is None:
        handler.send(54, see_role_info_error_payload(target_id, request_id, status=0))
        return
    equip = handler.store.equip(int(target_id))
    title = ""
    if hasattr(handler.store, "active_title"):
        title = handler.store.active_title(int(target_id))
    handler.send(54, see_role_info_payload(target_role, equip, request_id, title=title))

def on_update_res(handler, payload: bytes) -> None:
    """Cmd 11 REQUEST_UPDATE_RES_MESSAGE → 逐条回 Cmd 11（GameWorld.java:4123）。

    客户端 switch 只有 case 11: processUpdateResMessage()，没有 case 12。
    不回 Cmd 11 会让客户端的 updatingDataIndexInfoMap 残留，之后每次 Cmd 32
    进场（特别是 Cmd 45 跨图传送）都卡在「读取中...0%」。
    """
    res_root = resolve_res_root(getattr(handler.server, "cfg", None))
    frames = build_update_res_frames(payload, res_root)
    for frame in frames:
        handler.send(11, frame)
    log.info(
        "game res update req=%s frames=%d root=%s",
        payload[:24].hex(), len(frames), res_root,
    )
