"""§6.2 game/handlers/combat：M4 战斗（Cmd 143/136/137/140/885/40）。"""

from __future__ import annotations

import logging
import math
import random
import time

from core.buffer import Reader, Writer
from game.world.combat_engine import (
    HIT_CRIT,
    HIT_NORMAL,
    after_fight_payload,
    despawn_payload,
    hpmp_payload,
    reward_payload,
    skill_result_payload,
)
from game.world.models import (
    DEFAULT_SCENE_ID,
    _skill_by_id,
    next_exp,
    scene_payload,
    skill_detail_payload,
    sprite_move_payload,
)
from zjh.inventory import item_from_config, update_goods_payload
from zjh.constants import BIRTH_X, BIRTH_Y

log = logging.getLogger("zjh.game.combat")

# Cmd 136 客户端声明的目标必须在近战范围内，超过视为脱机/改包。
# 旧值 190 远大于怪的攻击半径（58~100），玩家可以站在原地无伤风筝；
# 收紧到 140，与 skills.json 的 normalAttackHitDistance 及怪 attack_range 同一量级。
MAX_ATTACK_DISTANCE = 140.0
# 死亡菜单：menuId 对应客户端 sendheroReliveQuestMessage(byte, byte)
DEATH_MENU = ((1, "原地复活"), (2, "回城复活"))

# 复活后的短暂保护期：期间怪物不索敌、不攻击，避免原地复活被围殴秒杀形成死循环。
RELIVE_PROTECT_SECONDS = 10.0
# 回城复活落点：与建角出生点共用 zjh.constants.BIRTH_X/BIRTH_Y。
# 旧值 (450,450) 是村中心安全区，和出生点 (121,163) 不是一个地方，
# 玩家死后会被送回村中央，看起来像「复活点不是出生点」。
TOWN_SPAWN_X, TOWN_SPAWN_Y = BIRTH_X, BIRTH_Y

# 原地复活消耗材料：items.json 100019「原地复活丹」（revive=1，描述写明倒地可用）。
# 旧实现死亡菜单 mode=1 免费满血，这颗丹等于废品；现在必须先扣 1 颗才给原地复活。
REVIVE_ITEM_ID = 100019
REVIVE_ITEM_BAGS = (0, 1, 2, 3, 4)  # 装备/药品/材料/任务/杂物，按格位顺序找
REVIVE_HP_RATE = 0.6                 # 描述：恢复 60% 气血


def _consume_revive_item(handler) -> bool:
    """扣 1 颗原地复活丹并同步客户端背包，返回是否扣到。"""
    for bag_type in REVIVE_ITEM_BAGS:
        for slot, item in handler.store.bag_entries(handler.role_id, bag_type):
            # 这里比对完整 id：& 0xFFFF 是客户端 16 位 goods id 的约定，
            # 100019 掩码后会变成 34483，永远匹配不上。
            if int(item.get("id", 0)) != REVIVE_ITEM_ID:
                continue
            num = int(item.get("num", 1) or 0)
            if num > 1:
                handler.store.bag_set(handler.role_id, bag_type, slot,
                                      {**item, "num": num - 1})
                handler.send(68, update_goods_payload(
                    [{"op": 1, "bag_type": bag_type, "slot": slot, "num": num - 1}]))
            else:
                handler.store.bag_delete(handler.role_id, bag_type, slot)
                handler.send(68, update_goods_payload(
                    [{"op": 2, "bag_type": bag_type, "slot": slot}]))
            return True
    return False


def on_boss_skills(handler, payload: bytes) -> None:
    """Cmd 885 BossSkillVisuals hello → 回空 manifest（BossSkillVisuals.java:237-266）."""
    if len(payload) < 13:
        return
    scene_id = int.from_bytes(payload[5:9], "big", signed=True)
    nonce = int.from_bytes(payload[9:13], "big", signed=True)
    w = Writer()
    w.u8(0)              # type = manifest
    w.i32(1)             # version
    w.i32(scene_id)
    w.i32(nonce)
    w.u16(0)             # bossCount
    w.u16(0)             # statusObject
    handler.send(885, w.data())


def on_skill_lead(handler, payload: bytes) -> None:
    """Cmd 143 SPRITE_SKILL_LEAD_MESSAGE（GameWorld.java:9843-9857），只记录日志."""
    if len(payload) >= 5:
        log.debug("skill lead action=%d dir=%d skill=%d",
                  payload[1], payload[2],
                  int.from_bytes(payload[3:5], "big", signed=True))


def on_role_skill_detail(handler, payload: bytes) -> None:
    """Cmd 129 ROLE_SKILL_DETAILS_MESSAGE：技能详情（GameWorld.java:12308）.

    客户端点「详情」先置 ONLOADING，只有收到 status=1 的回包才会 NOLOADING；
    未注册时整页永久转圈。请求是 i16 skillId + i16 sub，短包按 skillId=0 兜底，
    未知技能回「未知技能」的空详情，保证一定解锁加载态。
    """
    r = Reader(payload)
    skill_id = 0
    sub = 0
    try:
        if r.remaining() >= 2:
            skill_id = r.i16()
        if r.remaining() >= 2:
            sub = r.i16()
    except ValueError:
        skill_id = 0
    handler.send(129, skill_detail_payload(skill_id, sub))


def _get_buffs(server):
    from game.world.buff_manager import BuffManager

    mgr = getattr(server, "buffs", None)
    if mgr is None:
        mgr = BuffManager()
        server.buffs = mgr
    return mgr


def _apply_combat_buff(handler, buff_id: int, name: str, *, atk_bonus: int = 8, def_bonus: int = 0, duration_sec: float = 15.0) -> None:
    from game.handlers.multiplayer import buff_payload

    buff, is_new = _get_buffs(handler.server).apply(
        handler.role_id,
        buff_id,
        name,
        duration_sec=duration_sec,
        atk_bonus=atk_bonus,
        def_bonus=def_bonus,
    )
    pkt = buff_payload(0 if is_new else 3, handler.role_id, 3, buff.buff_id, stacks=buff.stacks, icon_id=buff.icon_id, name=buff.name)
    handler.send(141, pkt)
    if hasattr(handler.server, "broadcast_scene_except"):
        handler.server.broadcast_scene_except(handler.scene_id, handler, 141, pkt)


def _handle_pvp_skill(
    handler,
    role,
    target_id: int,
    direction: int,
    action_id: int,
    skill_id: int,
    base_attack: int,
    mult: float,
    crit_rate: float,
    hp: int,
    mp: int,
) -> None:
    """玩家对战（切磋决斗 / 野外 PvP）伤害结算与胜负判定。"""
    from game.handlers import multiplayer

    if int(target_id) == int(handler.role_id):
        return
    finder = getattr(handler.server, "find_handlers_by_role", None)
    peers = finder(int(target_id)) if finder else []
    if not peers:
        return
    target_handler = peers[0]
    if int(target_handler.scene_id) != int(handler.scene_id):
        return
    dist = math.hypot(int(target_handler.x) - int(handler.x), int(target_handler.y) - int(handler.y))
    if dist > MAX_ATTACK_DISTANCE:
        return
    target_role = handler.store.role(int(target_id))
    if target_role is None or int(target_role["hp"]) <= 0:
        return

    # 守方装备防御 + Buff 防御减伤
    t_equip = handler.store.equip(int(target_id))
    t_def = sum(int(it.get("defense", 0) or 0) for it in t_equip.values())
    _t_atk_b, t_def_b = _get_buffs(handler.server).bonus_for(int(target_id))
    is_crit = random.random() < crit_rate
    raw_dmg = int(round(base_attack * mult * (1.5 if is_crit else 1.0)))
    dmg = max(1, raw_dmg - (t_def + t_def_b) // 2)

    t_hp = int(target_role["hp"])
    t_mp = int(target_role["mp"])
    t_max_hp = int(target_role["max_hp"])
    t_max_mp = int(target_role["max_mp"])
    new_t_hp = max(0, t_hp - dmg)

    duels = multiplayer._get_duels(handler.server)
    in_duel = duels.opponent_of(handler.role_id) == int(target_id)
    duel_won = in_duel and new_t_hp <= 1
    pvp_dead = (not in_duel) and new_t_hp <= 0

    if duel_won:
        new_t_hp = 1

    if hp != int(role["hp"]) or mp != int(role["mp"]):
        handler.store.update_vitals(handler.role_id, hp=hp, mp=mp)
    handler.store.update_vitals(int(target_id), hp=new_t_hp)

    target_entry = {
        "id": int(target_id),
        "type": 3,
        "hit_state": HIT_CRIT if is_crit else HIT_NORMAL,
        "damage": dmg,
        "mp_damage": 0,
        "hp": new_t_hp,
        "mp": t_mp,
        "max_hp": t_max_hp,
        "max_mp": t_max_mp,
    }
    pkt_137_attacker = skill_result_payload(
        handler.role_id, 3, hp, mp, direction, action_id=action_id, targets=[target_entry]
    )
    pkt_137_victim = skill_result_payload(
        handler.role_id, 3, hp, mp, direction, action_id=action_id, targets=[target_entry],
        death_menu=list(DEATH_MENU) if pvp_dead else None,
        death_title="",
    )
    handler.send(137, pkt_137_attacker)
    target_handler.send(137, pkt_137_victim)
    pkt_140 = hpmp_payload(int(target_id), 3, new_t_hp, t_mp)
    handler.send(140, pkt_140)
    target_handler.send(140, pkt_140)

    if duel_won:
        duels.end(handler.role_id)
        # 切磋结束：双方回满血蓝并广播 Cmd 117 胜负结果
        max_hp, max_mp = int(role["max_hp"]), int(role["max_mp"])
        handler.store.update_vitals(handler.role_id, hp=max_hp, mp=max_mp)
        handler.store.update_vitals(int(target_id), hp=t_max_hp, mp=t_max_mp)
        handler.send(140, hpmp_payload(handler.role_id, 3, max_hp, max_mp))
        target_handler.send(140, hpmp_payload(int(target_id), 3, t_max_hp, t_max_mp))
        res_pkt = multiplayer.duel_result_payload(
            str(role["name"]), str(target_role["name"]), int(handler.role_id), int(target_id), surrender=False
        )
        if hasattr(handler.server, "broadcast_scene"):
            handler.server.broadcast_scene(handler.scene_id, 117, res_pkt)
        else:
            handler.send(117, res_pkt)
            target_handler.send(117, res_pkt)
    elif pvp_dead:
        _get_buffs(handler.server).clear_role(int(target_id))


def on_sprite_skill(handler, payload: bytes) -> None:
    """Cmd 136 → 137（带 targets 飘血/受击）+ 140；击杀走 132/109/139/68；支持 PvP/切磋."""
    r = Reader(payload)
    direction = 2
    action_id = 9
    skill_id = 0
    try:
        target_id = r.i32()
        target_type = r.u8()
        # int targetId, byte targetType, short targetX, short targetY,
        # byte 1, byte actionId, byte dir, short skillId,
        # short selfX, short selfY, byte speed
        if r.remaining() >= 14:
            r.i16(); r.i16()          # targetX/targetY
            r.u8()                    # const 1
            action_id = r.u8() or 9   # client actionId -> 137, keeps swing anim in sync
            direction = r.u8() & 0xFF
            skill_id = r.i16()        # skillId（0=普攻，>0=门派武功）
            r.i16(); r.i16()          # selfX/selfY
            r.u8()                    # speed
        elif len(payload) > 11:
            direction = payload[11]
    except ValueError:
        log.warning("bad 136 payload")
        return
    if target_type not in (2, 3, 9):
        return
    role = handler.store.role(handler.role_id) if handler.role_id else None
    if role is None or int(role["hp"]) <= 0:
        return

    equipped = handler.store.equip(handler.role_id) if handler.role_id else {}
    equip_atk = sum(int(it.get("attack", 0) or 0) for it in equipped.values())
    buff_atk, _buff_def = _get_buffs(handler.server).bonus_for(handler.role_id)
    base_attack = 10 + int(role["grade"]) * 2 + equip_atk + buff_atk

    # 门派武功技能结算：校验冷却(CD)与内力(MP)，生效倍率/暴击/群攻/吸血/回血/Buff
    skill = _skill_by_id(skill_id) if skill_id > 0 else None
    hp = int(role["hp"])
    mp = int(role["mp"])
    max_hp = int(role["max_hp"])
    now = time.monotonic()
    mult = 1.0
    aoe = 1
    crit_rate = 0.08
    heal_self = 0
    lifesteal = 0.0
    if skill is not None:
        cds = getattr(handler, "_skill_cds", None)
        if cds is None:
            cds = {}
            handler._skill_cds = cds
        cd_sec = max(0.0, float(skill.get("cd", 20)) / 10.0)
        mp_cost = max(0, int(skill.get("mp", 0)))
        if now >= cds.get(int(skill_id), 0.0) and mp >= mp_cost:
            cds[int(skill_id)] = now + cd_sec
            mp = max(0, mp - mp_cost)
            sk_lvl = 1
            if handler.role_id:
                sk_lvl = max(1, int(handler.store.skill_levels(handler.role_id).get(int(skill_id), skill.get("level", 1))))
            mult = float(skill.get("mult", 1.25)) + (sk_lvl - 1) * 0.05
            aoe = max(1, int(skill.get("aoe", 1)))
            crit_rate = float(skill.get("crit_rate", 0.15))
            heal_self = max(0, int(skill.get("heal_self", 0)))
            lifesteal = max(0.0, float(skill.get("lifesteal", 0.0)))
            action_id = int(skill.get("action_id", action_id)) or 9
            buff_id = int(skill.get("buff_id", 2001))
            buff_name = str(skill.get("buff_name", "武魂战意"))
            buff_atk = int(skill.get("buff_atk", 8))
            buff_def = int(skill.get("buff_def", 4))
            buff_dur = float(skill.get("buff_dur", 15.0))
            _apply_combat_buff(
                handler, buff_id, buff_name,
                atk_bonus=buff_atk, def_bonus=buff_def, duration_sec=buff_dur,
            )

    if target_type == 3:
        _handle_pvp_skill(
            handler, role, target_id, direction, action_id, skill_id,
            base_attack, mult, crit_rate, hp, mp,
        )
        return

    manager = handler.server.monsters  # type: ignore[attr-defined]
    monster = manager.get(target_id)
    if monster is None or not monster.alive or monster.scene_id != handler.scene_id:
        log.debug(
            "136 miss target=%s alive=%s mscene=%s selfscene=%s",
            target_id,
            None if monster is None else monster.alive,
            None if monster is None else monster.scene_id,
            handler.scene_id,
        )
        return
    # 服务端权威坐标做距离校验：杜绝远程打怪
    dist = math.hypot(monster.x - int(handler.x), monster.y - int(handler.y))
    if dist > MAX_ATTACK_DISTANCE:
        log.info("136 out of range role=%s monster=%s dist=%.1f",
                 handler.role_id, target_id, dist)
        return

    victims = [monster]
    if aoe > 1:
        others = [
            m for m in manager.alive(handler.scene_id)
            if m.sprite_id != monster.sprite_id
            and math.hypot(m.x - monster.x, m.y - monster.y) <= 130.0
        ]
        others.sort(key=lambda m: math.hypot(m.x - monster.x, m.y - monster.y))
        victims.extend(others[:aoe - 1])

    hit_targets: list[dict] = []
    killed_list = []
    total_dmg = 0
    for vic in victims:
        is_crit = random.random() < crit_rate
        dmg = max(1, int(round(base_attack * mult * (1.5 if is_crit else 1.0))))
        total_dmg += dmg
        manager.add_threat(vic.sprite_id, handler.role_id, dmg)
        vic_after, killed = manager.damage(vic.sprite_id, dmg)
        if vic_after is None:
            continue
        hit_targets.append({
            "id": vic_after.sprite_id, "type": 2,
            "hit_state": HIT_CRIT if is_crit else HIT_NORMAL,
            "damage": dmg, "mp_damage": 0,
            "hp": vic_after.hp, "mp": 0,
            "max_hp": vic_after.max_hp, "max_mp": 0,
            "speed": vic_after.speed,
        })
        if killed:
            killed_list.append(vic_after)
        else:
            manager.set_aggro(vic_after.sprite_id, handler.role_id)

    if not hit_targets:
        return

    gain_hp = heal_self + int(round(total_dmg * lifesteal))
    if gain_hp > 0:
        hp = min(max_hp, hp + gain_hp)
    if hp != int(role["hp"]) or mp != int(role["mp"]):
        handler.store.update_vitals(handler.role_id, hp=hp, mp=mp)

    handler.send(137, skill_result_payload(
        handler.role_id, 3, hp, mp, direction,
        action_id=action_id,
        targets=hit_targets,
    ))
    # 受击目标逐个推 140 血条；自身血量已由 137 携带，不再重复发自身 140
    # （击杀时 on_monster_killed 内部会补一帧自身 140，重复会导致下一帧错位）。
    for t in hit_targets:
        handler.send(140, hpmp_payload(t["id"], 2, t["hp"], 0))
    for dead_m in killed_list:
        latest_role = handler.store.role(handler.role_id) or role
        handler.on_monster_killed(dead_m, latest_role)


def apply_monster_counterattack(handler, monster, direction: int = 2) -> None:
    """野怪反击：137 带 targets（玩家飘血/受击），HP 归零时下发死亡菜单."""
    if not handler.role_id or not monster.alive:
        return
    # 二次校验实时距离与场景：防止玩家已跑出攻击范围或切图仍吃到延迟反击
    if int(getattr(handler, "scene_id", -1)) != int(monster.scene_id):
        return
    eff_atk = min(float(getattr(monster, "attack_range", 56.0)), 56.0)
    if math.hypot(int(handler.x) - int(monster.x), int(handler.y) - int(monster.y)) > eff_atk:
        return
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    hp, mp = int(role["hp"]), int(role["mp"])
    if hp <= 0:
        handler.server.monsters.clear_aggro_for(handler.role_id)  # type: ignore[attr-defined]
        return
    equipped = handler.store.equip(handler.role_id)
    equip_def = sum(int(it.get("defense", 0) or 0) for it in equipped.values())
    dmg = max(1, int(getattr(monster, "attack", 6)) - equip_def // 2)
    new_hp = max(0, hp - dmg)
    handler.store.update_vitals(handler.role_id, hp=new_hp, mp=mp)
    log.info("monster %s hits role %s dmg=%d hp=%d->%d",
             monster.name, handler.role_id, dmg, hp, new_hp)
    dead = new_hp == 0
    if dead:
        handler.death_by = monster.name
    handler.send(137, skill_result_payload(
        monster.sprite_id, 2, monster.hp, 0, direction,
        action_id=9,
        targets=[{
            "id": handler.role_id, "type": 3, "hit_state": 5,
            "damage": dmg, "mp_damage": 0,
            "hp": new_hp, "mp": mp,
            "max_hp": int(role["max_hp"]), "max_mp": int(role["max_mp"]),
        }],
        death_menu=list(DEATH_MENU) if dead else None,
        # 客户端 processRoleEnterSceneReadyMessage / processSpriteSkillResultMessage
        # 会自己拼「你被 + 报文串 + 名字 + 杀死了」。这里再传怪名会变成
        # 「你被野狼野狼杀死了」，所以标题固定留空，只保留死亡菜单。
        death_title="",
    ))
    handler.send(140, hpmp_payload(handler.role_id, 3, new_hp, mp))
    if dead:
        handler.server.monsters.clear_aggro_for(handler.role_id)  # type: ignore[attr-defined]


def on_monster_killed(handler, monster, role) -> None:
    grade = int(role["grade"])
    max_hp, max_mp = int(role["max_hp"]), int(role["max_mp"])
    hp, mp = int(role["hp"]), int(role["mp"])
    exp = int(role["exp"]) + monster.exp
    money = int(role["money"]) + monster.money
    levels = 0
    while exp >= next_exp(grade):
        grade += 1
        levels += 1
        max_hp += 20
        max_mp += 10
        hp, mp = max_hp, max_mp

    handler.store.update_vitals(
        handler.role_id, hp=hp, mp=mp, exp=exp, money=money, grade=grade,
        max_hp=max_hp, max_mp=max_mp,
    )
    log.info("role %s killed %s exp=%d->%d grade=%d",
             handler.role_id, monster.name, int(role["exp"]), exp, grade)

    handler.send(132, despawn_payload(monster.sprite_id))
    handler.send(140, hpmp_payload(handler.role_id, 3, hp, mp))
    handler.send(109, after_fight_payload(exp))
    if levels:
        handler.send(139, reward_payload(
            money=money, exp=exp, grade=grade, next_exp=next_exp(grade),
            max_hp=max_hp, max_mp=max_mp, exp_gain=monster.exp,
        ))
        from game.world.models import milestone_guide_for_level

        milestone = milestone_guide_for_level(int(role["grade"]), grade)
        if milestone:
            from game.handlers.activity import chat_payload

            handler.send(160, chat_payload(7, 0, "成长指引", milestone, is_gm=1))
    else:
        # 109 (AFTER_FIGHT) already refreshed exp and floated the gain;
        # sending the exp bit again here yields a bogus "0 exp" popup.
        handler.send(139, reward_payload(money=money))

    drop = dict(monster.drop)
    if drop:
        item = item_from_config(
            int(drop.get("item_id", 100001)), num=int(drop.get("num", 1))
        )
        bag_type = int(item["type"])
        slot, new_slot = handler.store.bag_add(handler.role_id, bag_type, item)
        if slot >= 0:
            stored = handler.bag_item(bag_type, slot) or item
            if new_slot:
                handler.send(68, update_goods_payload([
                    {"op": 0, "slot": slot, "item": stored}
                ]))
            else:
                handler.send(68, update_goods_payload([
                    {"op": 1, "bag_type": bag_type, "slot": slot,
                     "num": int(stored.get("num", 1))}
                ]))

    handler.advance_quest()


def on_relive(handler, payload: bytes) -> None:
    """Cmd 40 ROLE_RELIVE_REQUEST_MESSAGE（GameWorld.java:7024-7052）."""
    role = handler.store.role(handler.role_id) if handler.role_id else None
    if role is None:
        return
    # payload[0] 是菜单 id：1=原地复活，2=回城复活。旧实现一律原地，
    # 导致选「回城复活」仍躺在怪堆里被立刻打死。
    mode = int(payload[0]) if payload else 1
    # 原地复活（mode=1）消耗 1 颗 100019「原地复活丹」，扣不到就不许复活。
    # 必须拦在 update_vitals 之前，否则会「没扣丹却回满血」，复活丹等于白送。
    # 回城复活（mode=2）不消耗任何材料。
    if mode != 2 and not _consume_revive_item(handler):
        # 客户端 b == 0xFE（-2）→ addNomalAlert(string, 40) 弹框
        handler.send(40, b"\xfe" + Writer().string(
            "没有原地复活丹，无法原地复活；可选择回城复活").data())
        log.info("role %s relive rejected: no revive item", handler.role_id)
        return
    # 客户端收到 40 成功包后会把本地血量直接置满（GameWorld.java:7034-7036），
    # 服务端必须同步置满，否则客户端显示满血、服务端仍是残血。
    hp, mp = int(role["max_hp"]), int(role["max_mp"])
    handler.store.update_vitals(handler.role_id, hp=hp, mp=mp)
    handler.server.monsters.clear_aggro_for(handler.role_id)  # type: ignore[attr-defined]
    # 只清仇恨不够：原地复活后同一批怪会立刻重新索敌，把保护期耗在围殴里。
    # 把落点附近的怪踢回巡逻态（不瞬移），给玩家走出怪堆的时间。
    moved = handler.server.monsters.release_near(  # type: ignore[attr-defined]
        handler.scene_id, handler.x, handler.y, scenes=handler.scenes
    )
    _broadcast_released(handler, moved)
    handler.death_by = ""
    # 复活保护：清完仇恨后仍可能被主动索敌，给 10 秒不参与索敌的窗口。
    handler.invuln_until = time.monotonic() + RELIVE_PROTECT_SECONDS
    handler.send(40, b"\x01")
    handler.send(140, hpmp_payload(handler.role_id, 3, hp, mp))
    if mode == 2:
        scene_id = int(DEFAULT_SCENE_ID)
        x, y = int(TOWN_SPAWN_X), int(TOWN_SPAWN_Y)
        if handler.scenes is not None:
            if not handler.scenes.is_walkable(scene_id, x, y, margin=0):
                x, y = handler.scenes.nearest_walkable(scene_id, x, y, margin=1)
        handler.scene_id = scene_id
        handler.x, handler.y = int(x), int(y)
        handler.store.update_position(handler.role_id, handler.x, handler.y, scene_id)
        # 回城点同样可能有怪；目标场景也要释放一次。
        moved = handler.server.monsters.release_near(  # type: ignore[attr-defined]
            scene_id, handler.x, handler.y, scenes=handler.scenes
        )
        _broadcast_released(handler, moved)
        handler.send(32, scene_payload(scene_id, handler.map_name(scene_id), "传送中…"))
        log.info("role %s relived (town) at %s,%s scene=%s",
                 handler.role_id, handler.x, handler.y, scene_id)
    else:
        log.info("role %s relived at %s,%s", handler.role_id, handler.x, handler.y)


def _broadcast_released(handler, monsters) -> None:
    """把被复活冲击驱散的怪位置同步给场景内所有客户端。"""
    for m in monsters or ():
        dx, dy = m.x - handler.x, m.y - handler.y
        if abs(dx) >= abs(dy):
            direction = 1 if dx >= 0 else 3
        else:
            direction = 2 if dy >= 0 else 0
        handler.server.broadcast_scene(  # type: ignore[attr-defined]
            m.scene_id,
            133,
            sprite_move_payload(
                m.sprite_id, 2, m.x, m.y, move_type=0, dir_byte=direction,
            ),
        )
