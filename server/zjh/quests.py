"""任务闭环与多任务链：118/119/120/121/122/123/125/42.

RoleQuest 字段顺序依据 GameWorld.getFunctioRoleQuest (GameWorld.java:1282-1327)；
各报文解析点：
  118 processNpcMissionDesMessage  (GameWorld.java:5923-6015) / MainlineTaskList.receive (270-328)
  119 processChangeNpcFlag         (GameWorld.java:2360-2364)
  120 processNpcFunctionListMessage(GameWorld.java:5444-5521)
  121 processNpcQuestTalkMessage   (GameWorld.java:6123-6154)
  122 processAcceptMissionMessage  (GameWorld.java:1855-1880)
  123 processDeliverMissionMessage (GameWorld.java:2608-2665)
  125 processRoleQuestListMessage  (GameWorld.java:6930-6944)
  42  processRoleQuestUpDateMessage(GameWorld.java:6959-7011)
"""

from __future__ import annotations

from .protocol import Writer
from .static_conf import load as _load_static

_QUESTS = _load_static("quests.json")
_QUEST = _QUESTS["100001"]

QUEST_ID = int(_QUEST["id"])
QUEST_NAME = _QUEST["name"]
QUEST_TOTAL = int(_QUEST["total"])
QUEST_REWARD_EXP = int(_QUEST["reward_exp"])
QUEST_REWARD_MONEY = int(_QUEST["reward_money"])
QUEST_NPC_NAME = _QUEST["npc_name"]

QUEST_TABLE: dict[int, dict] = {int(v["id"]): dict(v) for v in _QUESTS.values()}


def get_quest(quest_id: int) -> dict | None:
    return QUEST_TABLE.get(int(quest_id))


def all_quests() -> list[dict]:
    return [QUEST_TABLE[k] for k in sorted(QUEST_TABLE)]


def is_quest_unlocked(quest: dict, stored: dict[int, dict]) -> bool:
    prereq = int(quest.get("prereq", 0))
    if prereq <= 0:
        return True
    pre = stored.get(prereq)
    return pre is not None and int(pre.get("state", 0)) >= 2


def available_quests(stored: dict[int, dict], npc_name: str | None = None) -> list[dict]:
    """返回玩家当前可接（尚未接取且前置已完成）的任务列表。"""
    out: list[dict] = []
    for q in all_quests():
        qid = int(q["id"])
        if qid in stored:
            continue
        if npc_name is not None and q.get("npc_name") != npc_name:
            continue
        if is_quest_unlocked(q, stored):
            out.append(q)
    return out


def npc_quest_groups(npc_name: str, stored: dict[int, dict]) -> list[list[tuple[int, str]]]:
    """按 NPC 名称生成 Cmd 120 的 5 组任务槽：0=可交, 3=可接, 4=进行中。"""
    groups: list[list[tuple[int, str]]] = [[] for _ in range(5)]
    for q in all_quests():
        if q.get("npc_name") != npc_name:
            continue
        qid = int(q["id"])
        name = str(q["name"])
        entry = stored.get(qid)
        if entry is None:
            if is_quest_unlocked(q, stored):
                groups[3].append((qid, name))
        else:
            st = int(entry.get("state", 0))
            if st == 0:
                groups[4].append((qid, name))
            elif st == 1:
                groups[0].append((qid, name))
    return groups


def npc_flags_for(npc_name: str, stored: dict[int, dict]) -> list[int]:
    """计算单个 NPC 头顶图标与功能后缀（GNPC.java:160-196）：
      0 = 黄色问号(可交任务), 1 = 灰色问号(进行中), 2 = 黄色感叹号(可接任务),
      >5 = 名字后功能标识（10=药, 12=宝, 14=复/医, 6=武），不显示头顶问号。
    """
    groups = npc_quest_groups(npc_name, stored)
    if groups[0]:
        return [0]
    if groups[3]:
        return [2]
    if groups[4]:
        return [1]
    if npc_name in ("药师", "五毒药师", "镇魔药师", "药铺掌柜", "药铺老板", "药商"):
        return [10]
    if npc_name in ("杂货商人", "街市掌柜"):
        return [12]
    if npc_name == "江湖郎中":
        return [14]
    if npc_name in ("铁匠", "银匠"):
        return [7]
    if npc_name == "仓库管理员":
        return [18]
    if npc_name == "帮派总管":
        return [20]
    if npc_name == "副本使者":
        return [17]
    if npc_name == "技能导师":
        return [35]
    return [6]


def write_role_quest(
    w: Writer,
    quest_id: int,
    state: int,
    progress: int,
    *,
    npc_name: str | None = None,
    npc_x: int = 0,
    npc_y: int = 0,
    total: int | None = None,
) -> None:
    q = get_quest(quest_id) or _QUEST
    q_total = int(q["total"]) if total is None else int(total)
    q_npc = str(q["npc_name"]) if npc_name is None else str(npc_name)
    w.u8(int(q.get("type", 0)) & 0xFF)  # type：0=主线, 1=支线
    w.i32(int(quest_id))
    w.u8(1)                             # starLevel
    w.string(str(q["name"]))
    w.string(str(q["summary"]))
    w.u8(1)                             # level
    w.u8(int(state) & 0x0F)             # bit7 typeTime / bit6 normalType / bit5 shareFlag 全 0
    w.u8(1)                             # finishCondition count
    w.string(str(q["condition"]))
    w.i32(q_total)
    w.i32(min(int(progress), q_total))
    w.string(str(q["unit"]))
    w.u8(1)                             # npc count
    w.string(q_npc)
    w.i16(int(npc_x))
    w.i16(int(npc_y))
    w.i16(0)


def role_quest_payload(quest_id=QUEST_ID, state=0, progress=0,
                       npc_name=None, npc_x=0, npc_y=0) -> bytes:
    w = Writer()
    write_role_quest(w, quest_id, state, progress, npc_name=npc_name,
                     npc_x=npc_x, npc_y=npc_y)
    return w.data()


def npc_mission_des_payload(
    get_or_give: int,
    progress: int = 0,
    *,
    quest_id: int = QUEST_ID,
    level: int = 1,
    total: int | None = None,
) -> bytes:
    """118 quest detail (GameWorld.processNpcMissionDesMessage, GameWorld.java:5923-6015).

    get_or_giveMission: 2 = acceptable, 0 = deliverable, 3/-100 = in progress.
    """
    q = get_quest(quest_id) or _QUEST
    q_total = int(q["total"]) if total is None else int(total)
    w = Writer()
    w.u8(int(get_or_give) & 0xFF)
    w.i32(int(q["id"]))
    w.u8(1)                             # starLevel
    w.string(str(q["name"]))
    w.i16(int(level))                   # client reads short
    w.u8(int(q.get("type", 0)) & 0xFF)  # type: 0=主线, 1=支线
    w.u8(0)                             # orderType
    w.string(str(q["accept_text"]))
    w.string(str(q["deliver_text"]))
    w.u8(0)                             # accept condition count
    w.u8(1)                             # finish condition count
    w.string(str(q["condition"]))
    w.i32(q_total)
    w.i32(min(int(progress), q_total))
    w.string(str(q["unit"]))
    w.u8(0)                             # reward count
    w.string(str(q["guide_text"]))
    return w.data()


def mainline_offers_payload(seq: int, role_id: int, offers: list[dict]) -> bytes:
    """Cmd 118 MainlineTaskList.receive (MainlineTaskList.java:270-328).

    格式：i8(-125) | i32 seq | i32 roleId | u16 count |
          count * (u8 type(0主/1支) | i32 questId | u16 0 | str name | str npcName)
    """
    w = Writer()
    w.u8(0x83)                          # (byte) -125
    w.i32(int(seq))
    w.i32(int(role_id))
    w.u16(len(offers))
    for q in offers:
        w.u8(int(q.get("type", 0)) & 1)
        w.i32(int(q["id"]))
        w.u16(0)
        w.string(str(q["name"]))
        w.string(str(q.get("npc_name", "")))
    return w.data()


def npc_flag_change_payload(updates: list[tuple[int, list[int]]]) -> bytes:
    """Cmd 119 NPC_QUEST_STATE_MESSAGE（GameWorld.processChangeNpcFlag:2360-2364）."""
    w = Writer()
    w.u8(len(updates))
    for npc_id, flags in updates:
        w.i32(int(npc_id))
        w.u8(len(flags))
        for fl in flags:
            w.u8(int(fl) & 0xFF)
    return w.data()


def npc_func_list_payload(
    welcome: str,
    groups: list[list[tuple[int, str]]],
    funcs: list[tuple[int, int, str]] | None = None,
) -> bytes:
    """120：welcome + 5 组任务槽 + short funcCnt。"""
    w = Writer()
    w.string(welcome)
    for idx in range(5):
        items = groups[idx] if idx < len(groups) else []
        w.u8(len(items))
        for quest_id, name in items:
            w.i32(int(quest_id))
            w.string(name)
            if idx in (0, 3, 4):
                w.u8(1)                 # ZhuXian：1=主线，不追加 [任务]
    funcs = funcs or []
    w.u16(len(funcs))
    for flag, fid, name in funcs:
        w.u8(int(flag))
        w.i16(int(fid))
        w.string(name)
    return w.data()


def quest_talk_payload(text: str, npc_id: int, flags: list[int] | None = None) -> bytes:
    """121：byte 0 + 对话文本 + int npcId + ReadNpcFlagFuction。"""
    w = Writer()
    w.u8(0)
    w.string(text)
    w.i32(int(npc_id))
    flags = flags or []
    w.u8(len(flags))
    for fl in flags:
        w.u8(int(fl) & 0xFF)
    return w.data()


def accept_payload(ok: bool, quest: bytes = b"", error: str = "") -> bytes:
    """122：成功 byte 0 + RoleQuest；失败 byte 1 + string。"""
    if ok:
        return b"\x00" + quest
    w = Writer()
    w.u8(1)
    w.string(error or "无法接取该任务")
    return w.data()


def deliver_payload(next_quest_id: int = 0) -> bytes:
    """123：byte 0 + int nextQuestId(0=无后续)。"""
    w = Writer()
    w.u8(0)
    w.i32(int(next_quest_id))
    return w.data()


def quest_list_payload(items: list[bytes]) -> bytes:
    """125：byte daily0, daily1, maxNum(20), cnt + RoleQuest[]。"""
    w = Writer()
    w.u8(0)
    w.u8(0)
    w.u8(20)
    w.u8(len(items))
    for item in items:
        w.raw(item)
    return w.data()


def quest_update_payload(
    quest_id: int,
    state: int,
    progress: int,
    npc_id: int,
    total: int | None = None,
    flags: list[int] | None = None,
) -> bytes:
    """42：int questId, byte state, byte condCnt, int[] cur, int npcId, flags。"""
    q = get_quest(quest_id) or _QUEST
    q_total = int(q["total"]) if total is None else int(total)
    w = Writer()
    w.i32(int(quest_id))
    w.u8(int(state) & 0xFF)
    w.u8(1)
    w.i32(min(int(progress), q_total))
    w.i32(int(npc_id))
    flags = flags or []
    w.u8(len(flags))
    for fl in flags:
        w.u8(int(fl) & 0xFF)
    return w.data()
