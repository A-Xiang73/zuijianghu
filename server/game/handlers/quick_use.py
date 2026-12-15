"""快捷栏自定义（Cmd 34 CHANGE_QUICK_USE_MESSAGE）.

客户端上行：byte cnt + cnt * (byte slot, byte type, int skillId)
服务端下行：byte result(0=成功) + byte cnt + cnt * (byte slot, RoleQuickAction)
字段顺序见 GameWorld.java:2383-2398 / 9423-9524。
"""

from __future__ import annotations

from core.buffer import Reader, Writer
from zjh.static_conf import load as _load_static

_SKILLS_CFG = _load_static("skills.json")
_KEYMAP_CFG = _SKILLS_CFG["keymap"]
_ITEMS_CFG = _load_static("items.json")

# 客户端 normalAttackAction 里普攻动作 id（obj/117.obj 的 actionAnimList 含 3）。
ATTACK_ACTION_ID = 3

def _skill_by_id(skill_id: int) -> dict | None:
    sid = int(skill_id)
    for skill in _SKILLS_CFG.get("learned") or []:
        if int(skill.get("id", -1)) == sid:
            return skill
    # job 1–5 的技能只存在于 by_job（201–604）。漏掉这一段时，非 0 号
    # 门派通过 Cmd 34 设快捷栏会落到 icon=-1 / mp=0 的兜底分支。
    for group in (_SKILLS_CFG.get("by_job") or {}).values():
        for skill in group or []:
            if int(skill.get("id", -1)) == sid:
                return skill
    return None


def _item_icon(item_id: int) -> int:
    item = _ITEMS_CFG.get(str(int(item_id)))
    if not isinstance(item, dict):
        return -1
    try:
        return int(item.get("icon", -1))
    except (TypeError, ValueError):
        return -1


def _write_attack_effect(w: Writer, action_id: int = ATTACK_ACTION_ID) -> None:
    """RoleSkillEffectData(type=0)：typeCast/Attack/Beattack/Target/Buff 五段。

    客户端 RoleSkillEffectData.init 先读 1 字节丢弃，再依次读 5 个列表。
    普攻/技能都必须给 typeAttack 一条 (actionId, objId=-1)，否则
    normalAttackAction.typeAttack == null，角色完全不出手。
    """
    w.u8(0)                                # typeCast 0 条
    w.u8(1)                                # typeAttack 1 条
    w.u8(int(action_id) & 0xFF)
    w.i16(-1)                              # skillActionObjectDataId = -1
    w.u8(0)                                # typeBeattack 0 条
    w.u8(0)                                # typeTarget 0 条
    w.u8(0)                                # typeBuff 0 条


def _write_full_quick(
    w: Writer,
    action_type: int,
    skill_id: int,
    *,
    icon: int,
    cast_radius: int,
    consume_cast_point: int,
    consume_hp: int,
    cd_final: int | None = None,
    cd_time: int | None = None,
    action_id: int = ATTACK_ACTION_ID,
) -> None:
    """完整 RoleQuickUse 结构（type 0/1/2/5），字段顺序见 GameWorld.java:9439."""
    km = _KEYMAP_CFG
    if cd_final is None:
        cd_final = int(km.get("cd_final", 1000))
    if cd_time is None:
        cd_time = int(km.get("cd_time", 2000))
    w.u8(int(action_type) & 0xFF)
    w.i32(int(skill_id))
    w.u8(int(km.get("flags", 0)) & 0xFF)
    w.u8(int(km.get("self_type", 0)) & 0xFF)
    w.i16(int(km.get("misc_id", -1)))
    w.i32(int(km.get("lead_cd", 0)))
    w.i32(int(cd_final))
    w.i16(int(icon))
    if int(action_type) == 5:
        w.i16(-1)                          # QUICK_OTHOR_ICONID
    w.i16(int(cast_radius))
    w.i16(int(consume_cast_point))
    w.i16(int(consume_hp))
    # 客户端：低 4 位 targetLimit，高 4 位 affectLimit
    w.u8((int(km.get("target_limit", 1)) & 0x0F)
         | ((int(km.get("affect_limit", 1)) & 0x0F) << 4))
    w.i16(int(km.get("affect_radius", 1)))
    w.u8(int(km.get("around_radius", 0)))
    w.u8(int(km.get("group_cd_id", -1)) & 0xFF)
    w.i32(int(cd_time))
    w.u8(int(km.get("effect_type", 0)))
    _write_attack_effect(w, action_id)
    w.u8(0)                                # 武器限制数
    w.u8(0)                                # 职业限制数
    w.u8(0)                                # QUICK_SKILL_Move
    w.u8(0)                                # QUICK_SKILL_RestCD


def _current_entries(handler) -> list[tuple[int, int, int]]:
    """读角色已保存的快捷栏；没有配置时回默认普攻（slot 5）。

    客户端「设定自定义攻击」提交空包（Cmd 34, cnt=0）时，如果服务端只回
    result=0 + cnt=0，界面会停在列表页不关闭；回全量条目才能让
    GameWorld.processChangeQuickUseMessage 刷新 QuickAction[] 并收起界面。
    """
    stored: dict = {}
    if handler.role_id:
        try:
            stored = handler.store.keymap(handler.role_id) or {}
        except Exception:  # 存档异常时仍要回包，不能把客户端卡死
            stored = {}
    entries: list[tuple[int, int, int]] = []
    for raw_slot, raw in stored.items():
        try:
            slot = int(raw_slot)
            action_type = int(raw.get("type", -1))
            skill_id = int(raw.get("id", -1))
        except (TypeError, ValueError, AttributeError):
            continue
        if 0 <= slot <= 22:
            entries.append((slot, action_type, skill_id))
    if not entries:
        entries.append((
            int(_KEYMAP_CFG["slot"]),
            int(_KEYMAP_CFG["type"]),
            int(_KEYMAP_CFG["id"]),
        ))
    entries.sort(key=lambda item: item[0])
    return entries


def _change_reply(entries: list[tuple[int, int, int]]) -> bytes:
    w = Writer()
    w.u8(0)                                # result = 0 提交成功
    w.u8(len(entries) & 0xFF)
    for slot, action_type, skill_id in entries:
        w.raw(_action_payload(slot, action_type, skill_id))
    return w.data()


def _action_payload(slot: int, action_type: int, skill_id: int) -> bytes:
    w = Writer()
    w.u8(int(slot) & 0xFF)
    at = int(action_type) & 0xFF
    if at == 0xFF:
        w.u8(0xFF)                         # type=-1 -> 清空该格
        return w.data()
    if at in (3, 4):
        # 物品/表情类快捷项短结构：type + int id + short icon（GameWorld.java:9432）
        w.u8(at)
        w.i32(int(skill_id))
        w.i16(_item_icon(skill_id))
        return w.data()

    km = _KEYMAP_CFG
    atk_action = int(_SKILLS_CFG.get("normal_attack", {}).get("action_id", ATTACK_ACTION_ID))

    if at == 0:
        # 技能：图标/耗蓝/射程/冷却取 skills.json 的 learned 条目，
        # 旧实现写死普攻 keymap 的 icon=-1，快捷栏 2/3/4 号槽全空白。
        skill = _skill_by_id(skill_id)
        if skill is not None:
            cd_ms = int(skill.get("cd", 10)) * 100
            _write_full_quick(
                w, at, skill_id,
                icon=int(skill.get("icon", -1)),
                cast_radius=max(1, int(skill.get("range", 1) or 1)),
                consume_cast_point=int(skill.get("mp", 0) or 0),
                consume_hp=int(skill.get("hp", 0) or 0),
                cd_final=cd_ms,
                cd_time=cd_ms,
                action_id=atk_action,
            )
        else:
            _write_full_quick(
                w, at, skill_id,
                icon=-1,
                cast_radius=int(km.get("cast_radius", 1)),
                consume_cast_point=int(km.get("consume_cast_point", 0)),
                consume_hp=int(km.get("consume_hp", 0)),
                action_id=atk_action,
            )
        return w.data()

    if at == 1:
        # 药品：完整结构；图标按 item id 查 items.json。
        _write_full_quick(
            w, at, skill_id,
            icon=_item_icon(skill_id),
            cast_radius=int(km.get("cast_radius", 1)),
            consume_cast_point=int(km.get("consume_cast_point", 0)),
            consume_hp=int(km.get("consume_hp", 0)),
            action_id=atk_action,
        )
        return w.data()

    # 普攻(2) / 功能(5)：沿用 keymap 配置，但 typeAttack 必须有动作。
    _write_full_quick(
        w, at, skill_id,
        icon=int(km.get("icon", -1)),
        cast_radius=int(km.get("cast_radius", 1)),
        consume_cast_point=int(km.get("consume_cast_point", 0)),
        consume_hp=int(km.get("consume_hp", 0)),
        action_id=atk_action,
    )
    return w.data()


def on_change_quick_use(handler, payload: bytes) -> None:
    r = Reader(payload)
    entries: list[tuple[int, int, int]] = []
    try:
        count = r.u8()
        # 客户端快捷栏 QuickAction[23]（GameWorld.java:467），最多 23 格。
        for _ in range(min(count, 23)):
            slot = r.u8()
            action_type = r.u8()
            skill_id = r.i32()
            entries.append((slot, action_type, skill_id))
    except ValueError:
        # 包体截断也不要把客户端卡在加载态；按当前存档回全量。
        entries = []

    if handler.role_id and entries:
        stored = handler.store.keymap(handler.role_id)
        for slot, action_type, skill_id in entries:
            stored[str(int(slot))] = {
                "type": int(action_type),
                "id": int(skill_id),
            }
        handler.store.keymap_set(handler.role_id, stored)

    # 始终回「保存后的完整快捷栏」，不是仅本次提交的条目：
    # 空提交（cnt=0）时也要有 cnt>0，客户端才会关闭自定义攻击列表。
    handler.send(34, _change_reply(_current_entries(handler)))
    if handler.role_id and entries:
        # 「设置快捷键」任务步骤（原服新手引导第 2 步）：只在玩家真正
        # 提交过条目时推进，空包自动刷新不算。
        from game.handlers.quest_npc import progress_event
        progress_event(handler, "quick_use")


def on_auto_add_quick_use(handler, payload: bytes) -> None:
    """Cmd 314 自动添加技能到快捷栏。

    客户端 GameScreen.java:11646 case 4 只发一个空包并 setState(10, true)
    进入加载态，随后等 Cmd 34 的 processChangeQuickUseMessage 解锁。
    不回包会永久卡在「设定自定义攻击」界面。

    服务端不代排快捷栏：回当前完整快捷栏（至少一条默认普攻），客户端
    收起加载态、提示「提交成功」，现有配置保持不动。
    """
    handler.send(34, _change_reply(_current_entries(handler)))
