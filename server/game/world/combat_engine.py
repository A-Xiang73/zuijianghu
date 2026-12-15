"""战斗下行报文：137 / 140 / 109 / 139 / 132.

字段依据：
  140 GameWorld.processSpriteHpMpMessage (GameWorld.java:7669-7682)
  109 GameWorld.processAfterFight       (GameWorld.java:1916-1920)
  139 GameWorld.readRewardData          (GameWorld.java:9350-9394)
  132 GameWorld.processViewSpriteMessage(GameWorld.java:8322-8551)
  137 GameWorld.processSpriteSkillResultMessage (work/analysis/m137b.txt)
"""

from __future__ import annotations

from core.buffer import Writer
from zjh.constants import ATTACK_SPEED, COMMON_CD, SPEED

ACTION_ATTACK = 9
HIT_MISS = 0
HIT_CRIT = 4
HIT_NORMAL = 5


def skill_result_payload(
    caster_id: int,
    caster_type: int = 3,
    hp: int = 1,
    mp: int = 0,
    direction: int = 0,
    *,
    action_id: int = ACTION_ATTACK,
    targets: list[dict] | None = None,
    death_menu: list[tuple[int, str]] | None = None,
    death_title: str = "你已重伤倒地，请选择复活方式",
) -> bytes:
    """137 SPRITE_SKILLRESULT_MESSAGE（work/analysis/m137b.txt）.

    支持完整战斗交互：
      - move_flag=2（跳过 chongfengD/sanxianDesXY，不再把角色冲向 (0,0)）
      - action_id=3 + RoleSkillEffectData(1).typeAttack=[(3, -1)] 播放人物/野怪攻击动作
      - targets 命中结算：飘血(setBooldUp)/暴击(setBaoJi)、怪死亡倒地(action 4)、
        玩家受击自动选中反击目标、玩家阵亡弹出复活菜单(readRoleDeath)
    """
    targets = targets or []
    w = Writer()
    w.u8(0)                              # mask
    w.i32(int(caster_id))
    w.u8(int(caster_type) & 0xFF)
    w.i32(0)                             # skillEffectId
    w.u8(0)                              # v9
    w.i16(0)                             # skillId
    w.u8(2)                              # v10=2: 非0/1，不触发冲锋或闪现坐标
    w.i32(int(hp))
    w.i32(int(mp))
    w.u8(int(action_id) & 0xFF)          # v12: 攻击动作 ID (3 = ACTION_ATTACK)
    w.u8(int(direction) & 0xFF)          # v13: 面向方向 (0上 1右 2下 3左)

    # RoleSkillEffectData(type=1): typeAttack / typeTarget / typeBeattack
    w.u8(1)                              # typeAttack 1 条 -> 触发 setActType(5) + setAction(action_id, dir)
    w.u8(int(action_id) & 0xFF)
    w.i16(-1)                            # 无额外特效 objId
    w.u8(0)                              # typeTarget 0 条
    w.u8(0)                              # typeBeattack 0 条

    w.u8(len(targets))
    for t in targets:
        ttype = int(t.get("type", 2)) & 0xFF
        w.i32(int(t["id"]))
        w.u8(ttype)
        w.u8(int(t.get("hit_state", HIT_NORMAL)) & 0xFF)
        w.i32(int(t.get("damage", 0)))
        w.i32(int(t.get("mp_damage", 0)))
        w.i32(int(t.get("hp", 0)))
        w.i32(int(t.get("mp", 0)))
        w.u8(0)                          # has_killer_str = 0
        # readSpriteUpdateProperty(target, ttype) (GameWorld.java:9527-9556)
        w.i32(int(t.get("max_hp", max(1, int(t.get("hp", 1))))))
        w.i32(int(t.get("max_mp", int(t.get("mp", 0)))))
        w.u8(int(t.get("speed", SPEED if ttype == 3 else 65)) & 0xFF)
        if ttype == 3:
            w.u8(int(t.get("attack_speed", ATTACK_SPEED)) & 0xFF)
            w.u8(0)                      # doubleExpFlag
            w.u8(int(t.get("common_cd", COMMON_CD)) & 0xFF)
            w.i64(0)                     # xiuWei
            w.i64(0)                     # maxXiuWei
            w.i64(0)                     # danTian

    if death_menu:
        w.u8(1)                          # has_role_death = true -> readRoleDeath()
        w.string(str(death_title))
        w.u8(len(death_menu))
        for mid, label in death_menu:
            w.u8(int(mid) & 0xFF)
            w.string(str(label))
    else:
        w.u8(0)
    return w.data()


def hpmp_payload(sprite_id: int, sprite_type: int, hp: int, mp: int) -> bytes:
    w = Writer()
    w.i32(int(sprite_id))
    w.u8(int(sprite_type) & 0xFF)
    w.i32(int(hp))
    w.i32(int(mp))
    return w.data()


def after_fight_payload(total_exp: int) -> bytes:
    w = Writer()
    w.i64(int(total_exp))
    return w.data()


def reward_payload(
    *,
    money: int | None = None,
    exp: int | None = None,
    grade: int | None = None,
    next_exp: int = 0,
    max_hp: int = 0,
    max_mp: int = 0,
    free_points: int = 0,
    exp_gain: int = 0,
) -> bytes:
    """139：mask 位域。只置本次需要客户端刷新的位。"""
    mask = 0
    if money is not None:
        mask |= 1
    if exp is not None:
        mask |= 4
    if grade is not None:
        mask |= 8
    w = Writer()
    w.u8(mask)
    if money is not None:
        w.i64(int(money))
    if exp is not None:
        w.i64(int(exp))
    if grade is not None:
        w.i16(int(grade))
        w.i64(int(next_exp))
        w.i32(int(max_hp))
        w.i32(int(max_mp))
        w.u8(int(free_points) & 0xFF)
        w.i16(int(exp_gain))
    return w.data()


def despawn_payload(sprite_id: int, sprite_type: int = 2) -> bytes:
    """132 action != 0 → 客户端 removeSprite（GameWorld.java:8535-8549）。"""
    w = Writer()
    w.i32(int(sprite_id))
    w.u8(int(sprite_type) & 0xFF)
    w.u8(0)                       # appearEffect
    w.u8(1)                       # action：非 0 即离场
    return w.data()
