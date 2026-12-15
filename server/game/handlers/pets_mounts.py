"""宠物 / 战骑坐骑 / 法宝 / 灵兽牧场 / 农场种植处理器。

覆盖协议：
  - 宠物仓库/装备/合成/定魂：Cmd 447~449 / 683~685 / 689~691 / 715~718
  - 战骑坐骑：Cmd 238 (骑乘外观) / 659 (切换) / 661 (出战) / 662 (升级) / 666 (培养) / 668 (信息) / 708 (传承)
  - 法宝与法宝仓库：Cmd 161 (切换) / 162 (删除) / 167 (法宝仓库) / 168 (存取) / 326 (扩容)
  - 农场种植：Cmd 675 (播种) / 676 (浇水) / 677 (收获)
  - 灵兽牧场：Cmd 749 (灵兽背包) / 756 (培养) / 757 (学技) / 761 (详情)
"""

from __future__ import annotations

import logging
import time

from core.buffer import Reader, Writer
from game.world.combat_engine import reward_payload
from zjh.inventory import BAG_DRUG, item_from_config

log = logging.getLogger("zjh.game.pets_mounts")


# ---------- 宠物仓库 / 装备 / 合成 / 附体定魂 ----------


def on_pet_list(handler, payload: bytes) -> None:
    """Cmd 394 ROLE_PET_LIST（GameWorld.processROLE_PET_LIST & PetManager.readPet）."""
    if not handler.role_id:
        return
    role = handler.store.role(handler.role_id)
    unbind_gold = int(role["unbind_gold"]) if role is not None else 0
    pets = list(handler.store.kv_get(handler.role_id, "pet", "pack", []) or [])
    saved_cap = int(handler.store.kv_get(handler.role_id, "pet", "pack_cap", 2) or 2)
    pack_slots = min(6, max(saved_cap, len(pets), 2))
    # 宠物外观取真实 objectId/imageId（采集数据/04_宠物/pet_details.json）；
    # 24907 是 NPC 人形模型的占位值，会让宠物栏显示成错误头像。
    pet_visuals = {
        "轮回灵貂": (4052, 6077),
        "通天灵犀": (4096, 6592),
        "监兵白虎": (4181, 6756),
    }
    w = Writer()
    w.i32(unbind_gold)
    w.u8(pack_slots & 0xFF)
    for idx in range(pack_slots):
        if idx < len(pets):
            p = pets[idx]
            pname = str(p.get("name", "雪灵狐"))
            obj_id, img_id = pet_visuals.get(pname, (4181, 6756))
            if int(p.get("obj_id", 0) or 0) not in (0, 24907):
                obj_id = int(p["obj_id"])
            if int(p.get("image_id", 0) or 0):
                img_id = int(p["image_id"])
            w.i32(int(p.get("id", 1001 + idx)))
            w.string(pname)
            w.u8(int(p.get("level", 10)) & 0xFF)
            w.i32(int(p.get("hp", 1200)))
            w.i32(int(p.get("hp_max", 1200)))
            w.i32(int(p.get("occ", 100)))
            w.i32(int(p.get("limit_lvl", 1)))
            w.i32(int(p.get("grow", 120)))
            w.u8(int(p.get("quality", 2)) & 0xFF)
            w.i16(obj_id)
            w.u8(int(p.get("happiness", 100)) & 0xFF)
            w.string(str(p.get("qianzhi", "卓越")))
            w.i32(int(p.get("grow_max", 150)))
            w.u8(int(p.get("lingwu", 5)) & 0xFF)
            w.u8(int(p.get("lingwu_max", 10)) & 0xFF)
            w.u8(int(p.get("rebirth", 0)) & 0xFF)
            w.u8(1)  # imageCount
            w.u16(img_id)  # 宠物立绘/头像资源 id
        else:
            w.i32(0)  # 空位
    w.i32(int(pets[0].get("id", 0)) if pets else 0)  # combatPetId
    handler.send(394, w.data())


def on_pet_bag_extend(handler, payload: bytes) -> None:
    """Cmd 398 ROLE_PET_BAG_EXTEND（PetManager.processROLE_PET_BAG_EXTEND）."""
    if not handler.role_id:
        return
    confirm = payload[0] if payload else 0
    cap = int(handler.store.kv_get(handler.role_id, "pet", "pack_cap", 2) or 2)
    if cap >= 6:
        handler.send(398, Writer().u8(2).string("兽栏已扩充至最大 6 格").data())
        return
    cost = 100
    if confirm == 0:
        handler.send(398, Writer().u8(0).string(f"花费 {cost} 金元宝扩充 1 格兽栏，是否确认？").data())
        return
    role = handler.store.role(handler.role_id)
    gold = int(role["unbind_gold"]) if role is not None else 0
    if gold < cost:
        handler.send(398, Writer().u8(2).string(f"元宝不足，扩充兽栏需要 {cost} 金元宝").data())
        return
    new_gold = gold - cost
    new_cap = min(6, cap + 1)
    handler.store._conn.execute("UPDATE roles SET unbind_gold=? WHERE role_id=?", (new_gold, int(handler.role_id)))
    handler.store._conn.commit()
    handler.store.kv_set(handler.role_id, "pet", "pack_cap", new_cap)
    handler.send(398, Writer().u8(1).u8(new_cap & 0xFF).i32(new_gold).data())


def on_pet_depot(handler, payload: bytes) -> None:
    """Cmd 447 PET_DEPOT_MESSAGE（PetManager.processPET_DEPOT_MESSAGE）."""
    if not handler.role_id:
        return
    role = handler.store.role(handler.role_id)
    unbind_gold = int(role["unbind_gold"]) if role is not None else 0
    cap = int(handler.store.kv_get(handler.role_id, "pet", "depot_cap", 6) or 6)
    w = Writer()
    w.i32(unbind_gold)
    w.u8(cap & 0xFF)  # maxPetDepotSize
    w.u8(0)           # sizeDepot = 0
    w.u8(6)           # maxPetPackSize
    w.u8(0)           # sizePetPack = 0
    handler.send(447, w.data())


def on_pet_depot_change(handler, payload: bytes) -> None:
    """Cmd 448 PET_DEPOT_CHANGE_MESSAGE：存取宠物。"""
    if not handler.role_id:
        return
    op = payload[0] if payload else 0
    depot = list(handler.store.kv_get(handler.role_id, "pet", "depot", []) or [])
    if op == 0:
        depot.append({"id": len(depot) + 1, "name": f"江湖灵宠{len(depot) + 1}", "level": 1})
        handler.store.kv_set(handler.role_id, "pet", "depot", depot)
        handler.send(448, Writer().u8(1).string("宠物已存入宠物仓库").data())
    else:
        if depot:
            depot.pop()
            handler.store.kv_set(handler.role_id, "pet", "depot", depot)
            handler.send(448, Writer().u8(1).string("宠物已取出").data())
        else:
            handler.send(448, Writer().u8(0).string("宠物仓库为空").data())


def on_pet_depot_extend(handler, payload: bytes) -> None:
    """Cmd 449 PET_DEPOT_EXTEND_MESSAGE：扩容宠物仓库。"""
    if not handler.role_id:
        return
    cap = int(handler.store.kv_get(handler.role_id, "pet", "depot_cap", 6) or 6) + 3
    handler.store.kv_set(handler.role_id, "pet", "depot_cap", cap)
    handler.send(449, Writer().u8(1).u8(cap & 0xFF).string(f"宠物仓库已扩容至 {cap} 格").data())


def on_pet_outfit_info(handler, payload: bytes) -> None:
    """Cmd 683 PET_OUTFIT_INFO."""
    if not handler.role_id:
        return
    lvl = int(handler.store.kv_get(handler.role_id, "pet", "outfit_lvl", 1) or 1)
    w = Writer()
    w.u8(1)
    w.string(f"灵宠护甲 +{lvl}")
    w.u8(lvl & 0xFF)
    handler.send(683, w.data())


def on_pet_outfit_upgrade(handler, payload: bytes) -> None:
    """Cmd 684 PET_OUTFIT_UPGRADE."""
    if not handler.role_id:
        return
    lvl = int(handler.store.kv_get(handler.role_id, "pet", "outfit_lvl", 1) or 1) + 1
    handler.store.kv_set(handler.role_id, "pet", "outfit_lvl", lvl)
    handler.send(684, Writer().u8(1).u8(lvl & 0xFF).string(f"宠物装备升星成功！当前 +{lvl}").data())


def on_pet_outfit_inject(handler, payload: bytes) -> None:
    """Cmd 685 PET_OUTFIT_INJECTSTONE."""
    if not handler.role_id:
        return
    soul = int(handler.store.kv_get(handler.role_id, "pet", "outfit_soul", 0) or 0) + 10
    handler.store.kv_set(handler.role_id, "pet", "outfit_soul", soul)
    handler.send(685, Writer().u8(1).i32(soul).string(f"注灵成功！灵力值 {soul}").data())


def on_pet_combine(handler, payload: bytes) -> None:
    """Cmd 691 PET_COMBINING_COMBINING."""
    if not handler.role_id:
        return
    gen = int(handler.store.kv_get(handler.role_id, "pet", "combine_gen", 1) or 1) + 1
    handler.store.kv_set(handler.role_id, "pet", "combine_gen", gen)
    handler.send(691, Writer().u8(1).string(f"宠物合成成功！获得 {gen} 代珍稀灵宠").data())


def on_pet_fixed_soul(handler, payload: bytes) -> None:
    """Cmd 715~718 PET_FIXED_SOUL：宠物附体/定魂升级。"""
    if not handler.role_id:
        return
    lvl = int(handler.store.kv_get(handler.role_id, "pet", "soul_lvl", 1) or 1) + 1
    handler.store.kv_set(handler.role_id, "pet", "soul_lvl", lvl)
    handler.send(718, Writer().u8(1).u8(lvl & 0xFF).string(f"附魂技能提升至 {lvl} 级！").data())


# ---------- 战骑 / 坐骑系统（Cmd 238 / 659 / 661 / 662 / 666 / 668 / 708） ----------


# 坐骑名关键字 -> (白名单 obj_id, 移速加成；基于步行 SPEED=40)
_MOUNT_VISUALS: tuple[tuple[str, int, int], ...] = (
    ("凤凰", 3006, 20),
    ("麒麟", 3005, 18),
    ("炽焰", 3004, 16),
    ("金甲", 3003, 16),
    ("乌雅", 3002, 14),
    ("白马", 3001, 12),
    ("棕马", 3000, 10),
)


def mount_visual_for_name(name: str) -> tuple[int, int]:
    """根据坐骑名称返回 (白名单 horse_obj_id, 移速加成)."""
    for kw, obj_id, bonus in _MOUNT_VISUALS:
        if kw in name:
            return obj_id, bonus
    from zjh.constants import MOUNT_SPEED_BONUS

    return 3001, MOUNT_SPEED_BONUS


def horse_change_payload(role, mounted: bool, horse_obj: int, speed: int) -> bytes:
    """Cmd 238 SPRITE_HORSE_CHANGED_MESSAGE（GameWorld.java:7639-7667, 9527-9561）.

    客户端逐字节解析：
      u8 spriteType(3) + i32 spriteId + i8 horseType(0 上马 / -1 下马) + i16 horseObjId
      + readSpriteUpdateProperty(spriteType=3):
        i32 maxHp + i32 maxMp + u8 speed + u8 attackSpeed + u8 commonCd + u8 grade
        + i64 exp + i64 nextExp + i64 prevExp
    """
    from game.world.models import next_exp
    from zjh.constants import ATTACK_SPEED, COMMON_CD

    rid = int(role["role_id"])
    max_hp = int(role["max_hp"])
    max_mp = int(role["max_mp"])
    grade = max(1, int(role["grade"]))
    exp = int(role["exp"])
    w = Writer()
    w.u8(3)                                       # spriteType = 3 (玩家)
    w.i32(rid)
    w.i8(0 if mounted else -1)                    # horseType: >=0 骑乘, -1 下马
    w.i16(int(horse_obj) if mounted else -1)      # horseObjId (DATATYPE_OBJECT)
    w.i32(max_hp)
    w.i32(max_mp)
    w.u8(max(1, min(255, int(speed))))            # 立即更新客户端 this.screen.userspeed
    w.u8(ATTACK_SPEED)
    w.u8(COMMON_CD)
    w.u8(grade & 0xFF)
    w.i64(exp)
    w.i64(next_exp(grade))
    w.i64(next_exp(grade - 1) if grade > 1 else 0)
    return w.data()


def toggle_mount(
    handler,
    *,
    mount_name: str | None = None,
    horse_obj: int | None = None,
    speed_bonus: int | None = None,
) -> tuple[bool, int, str]:
    """切换玩家骑乘状态并下发/广播 Cmd 238，返回 (mounted, new_speed, name)."""
    from zjh.constants import MOUNT_SPEED_BONUS, SPEED

    role = handler.store.role(handler.role_id)
    if role is None:
        return False, SPEED, ""
    mount = dict(
        handler.store.kv_get(
            handler.role_id,
            "mount",
            "state",
            {"mounted": False, "level": 1, "name": "白马", "horse_obj": 3001, "speed_bonus": MOUNT_SPEED_BONUS},
        )
        or {}
    )
    prev_mounted = bool(mount.get("mounted", False))
    prev_name = str(mount.get("name", "白马"))
    # 若指定了新坐骑名且当前骑的是另一匹马，则直接换乘而不下马；同名或未指定则切换上下马
    if mount_name and prev_mounted and mount_name != prev_name:
        mounted = True
    else:
        mounted = not prev_mounted

    name = mount_name or prev_name
    def_obj, def_bonus = mount_visual_for_name(name)
    h_obj = int(horse_obj if horse_obj is not None else mount.get("horse_obj", def_obj))
    if mount_name:
        h_obj = def_obj if horse_obj is None else int(horse_obj)
    bonus = int(speed_bonus if speed_bonus is not None else (def_bonus if mount_name else mount.get("speed_bonus", def_bonus)))
    new_speed = SPEED + bonus if mounted else SPEED

    mount.update({
        "mounted": mounted,
        "level": int(mount.get("level", 1)),
        "name": name,
        "horse_obj": h_obj,
        "speed_bonus": bonus,
    })
    handler.store.kv_set(handler.role_id, "mount", "state", mount)

    pkt = horse_change_payload(role, mounted, h_obj, new_speed)
    handler.send(238, pkt)
    if hasattr(handler.server, "broadcast_scene_except"):
        handler.server.broadcast_scene_except(handler.scene_id, handler, 238, pkt)
    return mounted, new_speed, name


def on_horse_toggle(handler, payload: bytes) -> None:
    """Cmd 238 SPRITE_HORSE_CHANGED_MESSAGE：上下坐骑并广播同场景。"""
    if not handler.role_id:
        return
    toggle_mount(handler)


HORSE_STABLE_COST = 100  # 每次扩容消耗的元宝数（live 无定价数据，默认 100）


def _gold_text(n: int) -> str:
    n = int(n)
    if n % 100 == 0:
        return f"{n // 100}金元宝"
    if n < 100:
        return f"{n}银元宝"
    return f"{n // 100}金{n % 100}银元宝"


def on_horse_stable(handler, payload: bytes) -> None:
    """Cmd 658 ROLE_HORSE_STABLE（BattleMounts.process_ROLE_HORSE_STABLE）.

    case 1 回包：u8(1) + bool isError + （true: string 提示 / false: u8 新容量 + string）。
    扩容消耗 HORSE_STABLE_COST 元宝，余额不足直接走错误分支。
    """
    if not handler.role_id:
        return
    op = payload[0] if payload else 0
    cap = int(handler.store.kv_get(handler.role_id, "mount", "stable_cap", 2) or 2)
    if op == 1:
        if cap >= 6:
            handler.send(658, Writer().u8(1).u8(1).string("随身马厩已达上限 6 格").data())
            return
        role = handler.store.role(handler.role_id)
        gold = int(role["unbind_gold"]) if role is not None else 0
        cost = HORSE_STABLE_COST
        if gold < cost:
            handler.send(
                658,
                Writer().u8(1).u8(1).string(f"元宝不足，马厩扩容需要 {_gold_text(cost)}").data(),
            )
            return
        new_gold = gold - cost
        new_cap = min(6, cap + 1)
        handler.store.update_vitals(handler.role_id, unbind_gold=new_gold)
        handler.store.kv_set(handler.role_id, "mount", "stable_cap", new_cap)
        from game.handlers.arena_ops import update_unbind_gold_payload

        handler.send(283, update_unbind_gold_payload(new_gold, -cost))
        handler.send(
            658,
            Writer().u8(1).u8(0).u8(new_cap & 0xFF)
            .string(f"马厩扩容成功！消耗 {_gold_text(cost)}，当前 {new_cap} 格").data(),
        )
        return
    w = Writer()
    w.u8(0)            # op = 0 (open stable)
    w.u8(cap & 0xFF)   # maxStableSize
    w.u8(0)            # stableSize = 0
    handler.send(658, w.data())


def on_horse_info(handler, payload: bytes) -> None:
    """Cmd 668 ROLE_HORSE_INFO."""
    if not handler.role_id:
        return
    mount = handler.store.kv_get(handler.role_id, "mount", "state", {"mounted": False, "level": 1, "name": "追风赤兔", "exp": 0}) or {}
    w = Writer()
    w.u8(1)
    w.string(str(mount.get("name", "追风赤兔")))
    w.u8(int(mount.get("level", 1)) & 0xFF)
    w.i32(int(mount.get("exp", 0)))
    w.u8(1 if mount.get("mounted") else 0)
    handler.send(668, w.data())


def on_horse_level_up(handler, payload: bytes) -> None:
    """Cmd 662 / 666 战骑升级与培养。"""
    if not handler.role_id:
        return
    role = handler.store.role(handler.role_id)
    if role is None or int(role["money"]) < 200:
        handler.send(662, Writer().u8(0).string("银两不足，培养战骑需要 200 两").data())
        return
    mount = handler.store.kv_get(handler.role_id, "mount", "state", {"mounted": False, "level": 1, "name": "追风赤兔", "exp": 0}) or {}
    mount["level"] = int(mount.get("level", 1)) + 1
    mount["exp"] = int(mount.get("exp", 0)) + 100
    handler.store.kv_set(handler.role_id, "mount", "state", mount)
    new_money = int(role["money"]) - 200
    handler.store.update_vitals(handler.role_id, money=new_money)
    handler.send(139, reward_payload(money=new_money))
    handler.send(662, Writer().u8(1).u8(mount["level"] & 0xFF).string(f"战骑培养成功！当前 {mount['level']} 阶").data())


# ---------- 法宝与法宝仓库（Cmd 161 / 162 / 167 / 168 / 326） ----------


def on_fabao_change(handler, payload: bytes) -> None:
    """Cmd 161 FABAO_CHANGE_MESSAGE."""
    if not handler.role_id:
        return
    fid = Reader(payload).i32() if len(payload) >= 4 else 1
    handler.store.kv_set(handler.role_id, "fabao", "active", fid)
    handler.send(161, Writer().u8(1).i32(fid).string("法宝佩戴成功！").data())


def on_fabao_depot(handler, payload: bytes) -> None:
    """Cmd 167 FABAO_DEPOT_MESSAGE."""
    if not handler.role_id:
        return
    items = handler.store.kv_get(handler.role_id, "fabao", "depot", []) or []
    cap = int(handler.store.kv_get(handler.role_id, "fabao", "cap", 10) or 10)
    w = Writer()
    w.u8(cap & 0xFF)
    w.u8(len(items) & 0xFF)
    for idx, fb in enumerate(items):
        w.u8(idx)
        w.i32(int(fb.get("id", idx + 1)))
        w.string(str(fb.get("name", "玄天法宝")))
    handler.send(167, w.data())


def on_fabao_depot_extend(handler, payload: bytes) -> None:
    """Cmd 326 FABAO_DEPOT_EXTEND_MESSAGE."""
    if not handler.role_id:
        return
    cap = int(handler.store.kv_get(handler.role_id, "fabao", "cap", 10) or 10) + 5
    handler.store.kv_set(handler.role_id, "fabao", "cap", cap)
    handler.send(326, Writer().u8(1).u8(cap & 0xFF).string(f"法宝仓库已扩容至 {cap} 格").data())


# ---------- 农场种植（Cmd 675 / 676 / 677） & 灵兽牧场（Cmd 749 / 756 / 757 / 761） ----------


def on_farm_sow(handler, payload: bytes) -> None:
    """Cmd 675 ROLE_FARM_PLANT_SOW：农场播种。"""
    if not handler.role_id:
        return
    plot = payload[0] if payload else 0
    plots = dict(handler.store.kv_get(handler.role_id, "farm", "plots", {}) or {})
    plots[str(plot)] = {"seed": "百年灵芝", "watered": False, "planted_at": int(time.time())}
    handler.store.kv_set(handler.role_id, "farm", "plots", plots)
    handler.send(675, Writer().u8(1).u8(plot).string("播种成功！请记得浇水").data())


def on_farm_water(handler, payload: bytes) -> None:
    """Cmd 676 ROLE_FARM_PLANT_WATER：农场浇水。"""
    if not handler.role_id:
        return
    plot = payload[0] if payload else 0
    plots = dict(handler.store.kv_get(handler.role_id, "farm", "plots", {}) or {})
    if str(plot) not in plots:
        handler.send(676, Writer().u8(0).string("该地块尚未播种").data())
        return
    plots[str(plot)]["watered"] = True
    handler.store.kv_set(handler.role_id, "farm", "plots", plots)
    handler.send(676, Writer().u8(1).u8(plot).string("浇水成功！作物茁壮成长").data())


def on_farm_harvest(handler, payload: bytes) -> None:
    """Cmd 677 ROLE_FARM_PLANT_HARVEST：农场收获。"""
    if not handler.role_id:
        return
    plot = payload[0] if payload else 0
    plots = dict(handler.store.kv_get(handler.role_id, "farm", "plots", {}) or {})
    if str(plot) not in plots:
        handler.send(677, Writer().u8(0).string("该地块没有可收获的作物").data())
        return
    plots.pop(str(plot), None)
    handler.store.kv_set(handler.role_id, "farm", "plots", plots)
    role = handler.store.role(handler.role_id)
    if role is not None:
        new_money = int(role["money"]) + 150
        handler.store.update_vitals(handler.role_id, money=new_money)
        handler.send(139, reward_payload(money=new_money))
    handler.store.bag_add(handler.role_id, BAG_DRUG, item_from_config(100001, num=1))
    handler.send(677, Writer().u8(1).u8(plot).string("收获成功！获得金创药 x1 与 150 银两").data())


def on_ranch_bag(handler, payload: bytes) -> None:
    """Cmd 749 RANCH_SPRITE_BEAST_BAG_MSG."""
    if not handler.role_id:
        return
    beasts = handler.store.kv_get(handler.role_id, "ranch", "beasts", [{"id": 1, "name": "青丘灵狐", "level": 1, "skill": "灵狐护主"}]) or []
    w = Writer()
    w.u8(len(beasts) & 0xFF)
    for b in beasts:
        w.i32(int(b["id"]))
        w.string(str(b["name"]))
        w.u8(int(b["level"]) & 0xFF)
    handler.send(749, w.data())


def on_ranch_develop(handler, payload: bytes) -> None:
    """Cmd 756 RANCH_BATTLE_DEVELEPE_MSG：牧场灵兽培养升级。"""
    if not handler.role_id:
        return
    beasts = list(handler.store.kv_get(handler.role_id, "ranch", "beasts", [{"id": 1, "name": "青丘灵狐", "level": 1, "skill": "灵狐护主"}]) or [])
    beasts[0]["level"] = int(beasts[0].get("level", 1)) + 1
    handler.store.kv_set(handler.role_id, "ranch", "beasts", beasts)
    handler.send(756, Writer().u8(1).u8(beasts[0]["level"] & 0xFF).string(f"灵兽培养成功！等级升至 {beasts[0]['level']} 级").data())
