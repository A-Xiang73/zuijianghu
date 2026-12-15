"""§6.2 game/handlers/quest_npc：NPC 分工、多任务链、商店与场景导航。

覆盖协议：
  - 任务：Cmd 118/119/120/121/122/123/124/125/42
  - 闲聊/疗伤：Cmd 73
  - 商店买卖：Cmd 75/74/76
  - 地图与寻路：Cmd 9/8/504
"""

from __future__ import annotations

import logging

from core.buffer import Reader, Writer
from game.world.combat_engine import hpmp_payload, reward_payload
from game.world.models import next_exp, scene_payload, sprite_move_payload
from game.world.scene_manager import SCENE_NPCS, scene_npc_id
from zjh import quests
from zjh.inventory import (
    BAG_DRUG,
    BAG_MATERIAL,
    BAG_MISC,
    BAG_OUTFIT,
    BAG_QUEST,
    item_from_config,
    npc_talk_payload,
    update_goods_payload,
    write_goods,
)
from zjh.npc_conf import CONF as NPC_CONF

log = logging.getLogger("zjh.game.quest_npc")

# NPC 商店在售物品（对应 server/config/items.json）
# 100019「原地复活丹」必须上架：原地复活改成消耗它之后，商店买不到就等于该功能永久不可用。
_DRUGS_ALL = (100001, 100002, 100003, 100005, 100006, 100007, 100008, 100009, 100010,
              100011, 100012, 100013, 100019)
_EQUIP_STARTER = (300011, 300021, 300031, 300041)
_EQUIP_ALL = (
    300011, 300012, 300013, 300014,
    300021, 300022, 300023,
    300031, 300032,
    300041, 300042,
    300101, 300105, 300109, 300113, 300117, 300121,
    300201, 300211, 300221, 300231, 300241,
    300301, 300311,
    200002, 200003, 200005, 200006,
)
SHOP_GOODS_BY_NPC: dict[str, tuple[int, ...]] = {
    "药师": _DRUGS_ALL,
    "五毒药师": _DRUGS_ALL,
    "镇魔药师": _DRUGS_ALL,
    "药铺掌柜": _DRUGS_ALL,
    "药铺老板": _DRUGS_ALL,
    "药商": _DRUGS_ALL,
    "杂货商人": (100001, 100002, 100003, 100011, 200002, 200011, 200012, 200013, 200014, 200015, 200016) + _EQUIP_STARTER,
    "铁匠": _EQUIP_ALL,
    "银匠": _EQUIP_ALL,
    "街市掌柜": (100001, 100002, 100003, 100005, 100008, 100011) + _EQUIP_STARTER,
}
DEFAULT_SHOP_GOODS: tuple[int, ...] = (100001, 100002, 100003, 100019) + _EQUIP_STARTER

# 按 NPC 名称定义欢迎语、功能按钮（fid 见 GameScreen.npcFunctionActionByDialog:5990-6002）与闲聊台词
_PHARMACY_PROFILE = {
    "welcome": "本店备有各阶疗伤丹药、内力散剂、回城符与洗髓水，欢迎选购！",
    "funcs": [(0, 10, "购买药品"), (0, 7, "交谈")],
    "talk": [
        ("炼药", "行走江湖，除金创药与补气散外，高阶大还丹、凝神露与回城符亦不可少。"),
        ("指点", "打开背包选中药品或回城符即可立即使用。"),
    ],
}

NPC_PROFILES: dict[str, dict] = {
    "村口守卫": {
        "welcome": "少侠，村外山贼流寇频频滋扰，可愿助村中一臂之力？",
        "funcs": [(0, 7, "交谈")],
        "talk": [
            ("问候", "村口守卫：初入江湖切莫轻敌，可先接取主线任务历练一番。"),
            ("村情", "村外有山贼、流寇、雪狼与赤蝎出没，击败后可回我这里领赏。"),
        ],
    },
    "碧桃": {
        "welcome": "少侠初来乍到，先在试炼野外熟悉拳脚吧。有不明白的，尽管问我。",
        "funcs": [(0, 7, "交谈")],
        "talk": [
            ("试炼", "碧桃：先打开行囊换上衣袍，再把常用招式排进快捷栏，出招才不至于手忙脚乱。"),
            ("礼包", "碧桃：新手礼包放在行囊的「宝物」页，选中按确定就能打开。"),
        ],
    },
    "泉乐师兄": {
        "welcome": "少侠客气了，入了师门便是同门。新手引导走完，主线任务就交给我。",
        "funcs": [(0, 7, "交谈")],
        "talk": [
            ("主线", "泉乐师兄：先接「初入江湖」，随我熟悉村外一带，再谈后面的历练。"),
            ("修为", "泉乐师兄：勤练招式、按时服药，境界提升后气血内力都会水涨船高。"),
        ],
    },
    "杂货商人": {
        "welcome": "客官里边请！丹药补给、灵宠口粮、战骑草料与新手兵甲一应俱全，亦可办理宠物仓库与战骑马厩！",
        "funcs": [(0, 12, "杂货宠物铺"), (0, 18, "宠物仓库"), (0, 135, "战骑马厩"), (0, 7, "交谈")],
        "talk": [
            ("买卖", "杂货商人：小店常备丹药、灵宠口粮、战骑草料及新手装备，点【杂货宠物铺】即可选购。"),
            ("打听", "想要更高阶的神兵利器，可打开【江湖商城】或找【铁匠】打造强化。"),
        ],
    },
    "铁匠": {
        "welcome": "叮叮当当！各阶神兵宝甲、强化打孔、宝石镶嵌、材料提纯、打造学习与五行洗炼皆在此处！",
        "funcs": [
            (0, 12, "铁匠铺"),
            (0, 3, "装备强化"),
            (0, 1, "宝石镶嵌"),
            (0, 2, "材料提纯"),
            (0, 95, "打造学习"),
            (0, 145, "五行洗炼"),
            (0, 9, "修理装备"),
            (0, 7, "交谈"),
        ],
        "talk": [
            ("兵甲", "铁匠：本店备有 1~15 级各门派兵甲与强化石，更高阶神兵可在【江湖商城】选购。"),
            ("锻造", "铁匠：装备打孔后可镶嵌攻击/护体宝石，战力倍增！"),
        ],
    },
    "银匠": {
        "welcome": "少侠可是来挑件精良兵甲或镶嵌宝石？点下方功能即可办理。",
        "funcs": [(0, 12, "银匠铺"), (0, 3, "装备强化"), (0, 1, "宝石镶嵌"), (0, 9, "修理装备"), (0, 7, "交谈")],
        "talk": [
            ("兵甲", "银匠：好马配好鞍，江湖行走少不了趁手兵器与护身宝甲。"),
        ],
    },
    "药师": _PHARMACY_PROFILE,
    "五毒药师": _PHARMACY_PROFILE,
    "镇魔药师": _PHARMACY_PROFILE,
    "药铺掌柜": _PHARMACY_PROFILE,
    "药铺老板": _PHARMACY_PROFILE,
    "药商": _PHARMACY_PROFILE,
    "仓库管理员": {
        "welcome": "少侠可将暂时不用的兵甲、材料存入私人仓库，全城通用安全无忧。",
        "funcs": [(0, 20, "个人仓库"), (0, 7, "交谈")],
        "talk": [
            ("寄存", "仓库管理员：最多可存放 30 件贵重物品，随时存取。"),
        ],
    },
    "帮派总管": {
        "welcome": "广交豪杰，共创大业！少侠可在我处创建家族或建立帮派。",
        "funcs": [(0, 24, "新建帮派"), (0, 25, "帮派管理"), (0, 61, "创建家族"), (0, 62, "家族管理"), (0, 7, "交谈")],
        "talk": [
            ("立帮", "帮派总管：集结志同道合之士建立帮派或家族，方能立足武林。"),
        ],
    },
    "副本使者": {
        "welcome": "秘境妖气翻涌，强敌环伺，少侠可敢前往副本一试身手？",
        "funcs": [(0, 19, "进入副本"), (0, 7, "交谈")],
        "talk": [
            ("秘境", "副本使者：目前开放黑风寨秘境(1级)、五毒祭坛(10级)、襄阳演武场(20级)供诸位侠士历练。"),
        ],
    },
    "技能导师": {
        "welcome": "武学之道贵在勤勉精进，少侠可在此参悟本门绝学、研读秘籍或开启自动挂机！",
        "funcs": [(0, 67, "学习武功"), (0, 146, "研读秘籍"), (0, 131, "自动挂机"), (0, 7, "交谈")],
        "talk": [
            ("传功", "技能导师：六大门派各有 7 门梯级绝学，达到对应等级即可研习突破。"),
        ],
    },
    "江湖郎中": {
        "welcome": "医者仁心，少侠若有外伤内耗，点【免费疗伤】即可调理气血！",
        "funcs": [(0, 7, "免费疗伤")],
        "talk": [
            ("诊脉", "江湖郎中：已为少侠运功调理，气血内力皆已充盈！"),
            ("委托", "近来毒虫猛兽横行，若有余力不妨顺手替乡亲除去隐患。"),
        ],
    },
    "鹤渡镇捕快": {
        "welcome": "鹤渡镇捕快：镇外山道不太平，少侠可愿助我清剿匪患？",
        "funcs": [(0, 7, "交谈")],
        "talk": [
            ("镇情", "捕快：近来流寇常在山道设伏，行商都不敢走夜路了。"),
            ("提醒", "出镇往东便是五毒山，毒虫凶猛，记得备足金创药。"),
        ],
    },
    "五毒山猎户": {
        "welcome": "五毒山猎户：山里毒虫成群，少侠若无要事莫要深入。",
        "funcs": [(0, 7, "交谈")],
        "talk": [
            ("山情", "猎户：五毒山瘴气重，毒蛛与赤蝎最爱藏在草丛里。"),
            ("谢意", "猎户：多谢少侠出手，往后上山采药总算安心些。"),
        ],
    },
    "襄阳城守备": {
        "welcome": "襄阳城守备：城外流寇聚集，军务繁忙，少侠可否援手？",
        "funcs": [(0, 7, "交谈")],
        "talk": [
            ("军情", "守备：寂静岭方向流寇越来越多，似有头目在背后串联。"),
            ("城门", "守备：城西门外就是寂静岭，出城务必小心。"),
        ],
    },
}


def _scene_npc_entries(handler) -> list[tuple[int, str, int, int]]:
    """返回当前场景静态 NPC 列表：[(npc_id, name, x, y), ...]."""
    from game.handlers.scene_move import _resolve_scene_npcs

    resolved = _resolve_scene_npcs(handler)
    return [
        (scene_npc_id(handler.scene_id, i), name, x, y)
        for i, (x, y, name, _obj_id, _grade) in enumerate(resolved)
    ]


def _npc_name_by_id(handler, npc_id: int) -> str:
    """按 npc_id 查 NPC 名称；跨场景旧 ID（如测试脚本用 1001 的 npc_id）按尾号回退。"""
    for sid, name, _x, _y in _scene_npc_entries(handler):
        if sid == int(npc_id):
            return name
    base = NPC_CONF.for_scene(handler.scene_id) or NPC_CONF.npcs or SCENE_NPCS
    idx = (int(npc_id) - 900000) % 10
    if 0 <= idx < len(base):
        return str(base[idx][2])
    return str(base[0][2]) if base else "村口守卫"


def _npc_id_by_name(handler, npc_name: str) -> int:
    for sid, name, _x, _y in _scene_npc_entries(handler):
        if name == npc_name:
            return sid
    return scene_npc_id(handler.scene_id, 0)


def _npc_pos_by_name(handler, npc_name: str) -> tuple[int, int]:
    for _sid, name, x, y in _scene_npc_entries(handler):
        if name == npc_name:
            return x, y
    return handler.x, handler.y


def push_npc_flags(handler) -> None:
    """当 scene_extras 开启时，下发 Cmd 119 实时刷新当前场景所有 NPC 头顶图标。"""
    if not getattr(handler.server, "scene_extras", False) or not handler.role_id:
        return
    stored = handler.store.quests(handler.role_id)
    updates = [
        (sid, quests.npc_flags_for(name, stored))
        for sid, name, _x, _y in _scene_npc_entries(handler)
    ]
    if updates:
        handler.send(119, quests.npc_flag_change_payload(updates))


def npc_lead_list_payload(handler) -> bytes:
    """Cmd 9 NPC_LEAD_LIST_IN_SCENE_MESSAGE（GameWorld.java:5787-5852）.

    填充客户端「功能 -> 当前地图」中的本场景 NPC 列表与坐标。
    """
    stored = handler.store.quests(handler.role_id) if handler.role_id else {}
    entries = _scene_npc_entries(handler)
    w = Writer()
    w.u8(0)  # op = 0（新增/覆盖）
    w.u8(len(entries))
    for sid, name, x, y in entries:
        flags = quests.npc_flags_for(name, stored)
        w.i32(int(sid))
        w.string(name)
        w.i16(int(x))
        w.i16(int(y))
        w.u8(len(flags))
        for fl in flags:
            w.u8(int(fl) & 0xFF)
        w.u8(0)  # quality
    return w.data()


# ---------- 任务列表 / 推进 / 接交 ----------


def quest_list(handler) -> bytes:
    if not handler.role_id:
        return quests.quest_list_payload([])
    stored = handler.store.quests(handler.role_id)
    items: list[bytes] = []
    # 已交任务也下发（state=2 客户端显示「已交过」），按进行中/已完成/已交排序。
    # 旧实现把 state>=2 全过滤，新手三个任务交完后列表变成空白。
    ordered = sorted(
        stored.items(),
        key=lambda kv: (2 if int(kv[1]["state"]) >= 2 else int(kv[1]["state"]), int(kv[0])),
    )
    for quest_id, entry in ordered[:20]:
        q = quests.get_quest(quest_id)
        npc_name = str(q["npc_name"]) if q else quests.QUEST_NPC_NAME
        nx, ny = _npc_pos_by_name(handler, npc_name)
        items.append(
            quests.role_quest_payload(
                quest_id,
                int(entry["state"]),
                int(entry["progress"]),
                npc_name=npc_name,
                npc_x=nx,
                npc_y=ny,
            )
        )
    return quests.quest_list_payload(items)


def ensure_activity_quests(handler) -> bool:
    """自动接取 type=9 的活动任务，返回是否有新接取。

    客户端 refreshMession（GameWorld.java:13030）把 type 5/7/9/10 归到
    「活动」页签（tab2），且只显示已进入 roleQuestList 的任务。活动任务
    没有 NPC 接取入口，如果不预置，活动页签永远是空的。已交（state=2）
    的任务不再重接。
    """
    if not handler.role_id:
        return False
    stored = handler.store.quests(handler.role_id)
    changed = False
    for q in quests.all_quests():
        if int(q.get("type", 0)) != 9:
            continue
        qid = int(q["id"])
        if qid in stored:
            continue
        handler.store.quest_set(handler.role_id, qid, 0, 0)
        changed = True
    return changed


def progress_event(
    handler,
    event_type: str,
    amount: int = 1,
    quest_id: int = 0,
    only_npc: str | None = None,
) -> bool:
    """按任务声明的事件推进进行中任务（quests.json 的 event 字段）。

    老任务没有 event 字段，缺省按 kill 处理，保持「击杀一次推进一次」的
    既有行为。quest_id > 0 时只推进指定任务；only_npc 用于「与某 NPC 交谈」
    这类需要限定对话对象的步骤。
    """
    if not handler.role_id:
        return False
    read_quests = getattr(handler.store, "quests", None)
    if read_quests is None:
        # 精简 handler 桩（单测/工具脚本）没有任务表，跳过推进即可，
        # 不能让任务联动把主流程（换装、快捷键、开礼包）一起打断。
        return False
    stored = read_quests(handler.role_id)
    completed_any = False
    changed = False
    for qid in sorted(stored):
        if quest_id and qid != quest_id:
            continue
        entry = stored[qid]
        if int(entry["state"]) != 0:
            continue
        q = quests.get_quest(qid)
        if q is None:
            continue
        if str(q.get("event") or "kill") != event_type:
            continue
        npc_name = str(q["npc_name"])
        if only_npc is not None and npc_name != only_npc:
            continue
        total = max(1, int(q.get("total", 1) or 1))
        progress = min(total, int(entry["progress"]) + max(1, int(amount)))
        state = 1 if progress >= total else 0
        handler.store.quest_set(handler.role_id, qid, state, progress)
        stored[qid] = {"state": state, "progress": progress}
        changed = True
        # 活动任务（5/7/9/10）只落库，不逐条推 Cmd 42：一次击杀同时推进
        # 主线 + 两个活动任务会连刷三条「进度 x/y」提示。玩家打开任务
        # 列表时客户端发 Cmd 125，服务端回全量列表即可看到最新进度。
        if int(q.get("type", 0)) in (5, 7, 9, 10):
            continue
        npc_id = _npc_id_by_name(handler, npc_name)
        flags = quests.npc_flags_for(npc_name, stored)
        handler.send(
            42,
            quests.quest_update_payload(
                qid, state, progress, npc_id, total=total, flags=flags,
            ),
        )
        if state == 1:
            completed_any = True
    if completed_any:
        push_npc_flags(handler)
    return changed


def advance_quest(handler) -> None:
    """击杀野怪后只推进 event=kill 的进行中任务。"""
    progress_event(handler, "kill")


def on_npc_func_list(handler, payload: bytes) -> None:
    """Cmd 120（C→S: int npcId；S→C: welcome + 5 组任务 + 功能表）."""
    npc_id = 0
    if len(payload) >= 4:
        npc_id = int.from_bytes(payload[:4], "big", signed=True)
    handler.talk_npc_id = npc_id
    npc_name = _npc_name_by_id(handler, npc_id)
    role = handler.store.role(handler.role_id) if handler.role_id else None
    scene_id = int(role["scene_id"]) if role is not None else 1001
    stored = handler.store.quests(handler.role_id) if handler.role_id else {}
    groups = quests.npc_quest_groups(npc_name, stored)
    profile = NPC_PROFILES.get(npc_name)
    live_greeting = NPC_CONF.greeting_for(scene_id, npc_name)
    live_funcs = NPC_CONF.functions_for(scene_id, npc_name)
    if profile:
        welcome = profile["welcome"]
        if live_greeting and "暂时没有新的事情" not in live_greeting:
            welcome = live_greeting
        funcs = list(live_funcs) if live_funcs else list(profile["funcs"])
    else:
        welcome = live_greeting or f"{npc_name}：少侠有何贵干？"
        funcs = list(live_funcs) if live_funcs else [(0, 7, "交谈")]
    handler.send(
        120,
        quests.npc_func_list_payload(
            welcome, groups, funcs=funcs,
        ),
    )


def on_quest_details(handler, payload: bytes) -> None:
    """Cmd 118：任务详情，或 MainlineTaskList 可接任务列表请求（seq + byte 79）。"""
    if len(payload) < 4:
        return
    quest_id = int.from_bytes(payload[:4], "big", signed=True)
    if len(payload) >= 5 and payload[4] == 79:
        stored = handler.store.quests(handler.role_id) if handler.role_id else {}
        offers = quests.available_quests(stored)
        handler.send(
            118,
            quests.mainline_offers_payload(quest_id, handler.role_id or 0, offers),
        )
        return
    q = quests.get_quest(quest_id)
    if q is None:
        return
    stored = handler.store.quests(handler.role_id).get(quest_id) if handler.role_id else None
    state = int(stored["state"]) if stored else -1
    progress = int(stored["progress"]) if stored else 0
    # 2 = 可接, 0 = 可交, 3 = 进行中
    get_or_give = 0 if state == 1 else (3 if state == 0 else 2)
    handler.send(
        118,
        quests.npc_mission_des_payload(get_or_give, progress, quest_id=quest_id),
    )


def on_quest_talk(handler, payload: bytes) -> None:
    """Cmd 121：NPC 任务对话。"""
    npc_name = _npc_name_by_id(handler, handler.talk_npc_id)
    stored = handler.store.quests(handler.role_id) if handler.role_id else {}
    target_q = None
    for q in quests.all_quests():
        if q.get("npc_name") == npc_name:
            entry = stored.get(int(q["id"]))
            if entry is None and quests.is_quest_unlocked(q, stored):
                target_q = (q, -1)
                break
            if entry is not None and int(entry["state"]) < 2:
                target_q = (q, int(entry["state"]))
                break
    if target_q is not None:
        q, st = target_q
        if st == 0:
            text = str(q.get("guide_text") or "目标就在附近，完成后回来领赏。")
        elif st == 1:
            text = str(q.get("deliver_text") or "干得漂亮，回来领赏吧。")
        else:
            text = str(q.get("accept_text") or "少侠可愿接下此委托？")
    else:
        text = f"{npc_name}：少侠行侠仗义，令人钦佩。"
    flags = quests.npc_flags_for(npc_name, stored)
    handler.send(121, quests.quest_talk_payload(text, handler.talk_npc_id, flags=flags))
    # 「与某某交谈」类任务（原服 883000 / 883007）：对话本身即完成条件
    progress_event(handler, "talk", only_npc=npc_name)


def on_accept_quest(handler, payload: bytes) -> None:
    """Cmd 122（C→S: int questId；S→C: byte 0 + RoleQuest）."""
    if len(payload) < 4 or not handler.role_id:
        return
    quest_id = int.from_bytes(payload[:4], "big", signed=True)
    q = quests.get_quest(quest_id)
    if q is None:
        handler.send(122, quests.accept_payload(False, error="没有这个任务"))
        return
    stored = handler.store.quests(handler.role_id)
    entry = stored.get(quest_id)
    if entry is not None and int(entry["state"]) < 2:
        handler.send(122, quests.accept_payload(False, error="已经接取该任务"))
        return
    if not quests.is_quest_unlocked(q, stored):
        handler.send(122, quests.accept_payload(False, error="尚未完成前置任务"))
        return
    handler.store.quest_set(handler.role_id, quest_id, 0, 0)
    npc_name = str(q["npc_name"])
    nx, ny = _npc_pos_by_name(handler, npc_name)
    handler.send(
        122,
        quests.accept_payload(
            True,
            quests.role_quest_payload(
                quest_id, 0, 0, npc_name=npc_name, npc_x=nx, npc_y=ny,
            ),
        ),
    )
    push_npc_flags(handler)


def on_deliver_quest(handler, payload: bytes) -> None:
    """Cmd 123（C→S: int npcId, int questId, byte rewardIdx）."""
    if len(payload) < 8 or not handler.role_id:
        return
    quest_id = int.from_bytes(payload[4:8], "big", signed=True)
    q = quests.get_quest(quest_id)
    stored = handler.store.quests(handler.role_id).get(quest_id)
    if q is None or stored is None or int(stored["state"]) != 1:
        handler.send(123, b"\x01")
        return
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    reward_exp = int(q.get("reward_exp", quests.QUEST_REWARD_EXP))
    reward_money = int(q.get("reward_money", quests.QUEST_REWARD_MONEY))
    total = int(q.get("total", quests.QUEST_TOTAL))

    exp = int(role["exp"]) + reward_exp
    money = int(role["money"]) + reward_money
    grade = int(role["grade"])
    max_hp, max_mp = int(role["max_hp"]), int(role["max_mp"])
    hp, mp = int(role["hp"]), int(role["mp"])
    levels = 0
    while exp >= next_exp(grade):
        grade += 1
        levels += 1
        max_hp += 20
        max_mp += 10
        hp, mp = max_hp, max_mp
    handler.store.update_vitals(
        handler.role_id,
        hp=hp,
        mp=mp,
        exp=exp,
        money=money,
        grade=grade,
        max_hp=max_hp,
        max_mp=max_mp,
    )
    handler.store.quest_set(handler.role_id, quest_id, 2, total)
    handler.send(123, quests.deliver_payload())
    if levels:
        handler.send(
            139,
            reward_payload(
                money=money,
                exp=exp,
                grade=grade,
                next_exp=next_exp(grade),
                max_hp=max_hp,
                max_mp=max_mp,
            ),
        )
    else:
        handler.send(139, reward_payload(money=money, exp=exp))
    # quests.json 的键是 reward_item_id / reward_item_num；旧代码只读
    # reward_item（恒为 None），导致 18 个任务全部回落到 2 瓶金创药。
    # 保留 dict 形式兼容手工配置。
    reward_item = q.get("reward_item")
    if not isinstance(reward_item, dict):
        reward_item = {}
    raw_id = q.get("reward_item_id", reward_item.get("item_id"))
    raw_num = q.get("reward_item_num", reward_item.get("num"))
    if raw_id is None:
        raw_id, raw_num = 100001, 2
    item = item_from_config(
        int(raw_id),
        num=int(raw_num if raw_num is not None else 1),
    )
    bag_type = int(item.get("type", BAG_DRUG))
    slot, new_slot = handler.store.bag_add(handler.role_id, bag_type, item)
    if slot >= 0:
        stored_item = handler.bag_item(bag_type, slot) or item
        if new_slot:
            payload_op = {"op": 0, "slot": slot, "item": stored_item}
        else:
            payload_op = {
                "op": 1,
                "bag_type": bag_type,
                "slot": slot,
                "num": int(stored_item.get("num", 1)),
            }
        handler.send(68, update_goods_payload([payload_op]))
    push_npc_flags(handler)


def on_quest_list(handler, payload: bytes) -> None:
    """Cmd 125 全量任务列表."""
    handler.send(125, handler.quest_list())


def on_npc_talk(handler, payload: bytes) -> None:
    """Cmd 73 NPC 闲聊（江湖郎中附带免费回满血蓝）。"""
    npc_id = 0
    if len(payload) >= 4:
        npc_id = int.from_bytes(payload[:4], "big", signed=True)
    handler.talk_npc_id = npc_id
    name = _npc_name_by_id(handler, npc_id)
    if name == "江湖郎中" and handler.role_id:
        role = handler.store.role(handler.role_id)
        if role is not None:
            max_hp, max_mp = int(role["max_hp"]), int(role["max_mp"])
            if int(role["hp"]) < max_hp or int(role["mp"]) < max_mp:
                handler.store.update_vitals(handler.role_id, hp=max_hp, mp=max_mp)
                handler.send(140, hpmp_payload(handler.role_id, 3, max_hp, max_mp))
    profile = NPC_PROFILES.get(name)
    if profile and profile.get("talk"):
        pairs = list(profile["talk"])
    else:
        pairs = [
            ("问候", f"{name}：少侠远道而来，一路辛苦。" if npc_id else "少侠远道而来，一路辛苦。"),
            ("打听", "近来村外山贼出没，行路还须当心。"),
        ]
    handler.send(73, npc_talk_payload(pairs))
    # 闲聊面板同样算一次交谈，避免玩家点了「交谈」却推不动任务
    if handler.role_id:
        progress_event(handler, "talk", only_npc=name)


def on_remove_quest(handler, payload: bytes) -> None:
    """Cmd 124 放弃任务（GameWorld.processRoleQuestRemoveMessage, 6946-6957）."""
    if len(payload) < 4 or not handler.role_id:
        handler.send(124, b"\x00")
        return
    quest_id = int.from_bytes(payload[:4], "big", signed=True)
    stored = handler.store.quests(handler.role_id)
    if quest_id not in stored:
        handler.send(124, b"\x00")
        return
    handler.store.quest_delete(handler.role_id, quest_id)
    handler.send(124, b"\x01")
    push_npc_flags(handler)
    log.info("124 remove quest=%s", quest_id)


# ---------- NPC 商店（Cmd 75 / 74 / 76） ----------


def _shop_items_for(handler, npc_id: int) -> list[dict]:
    name = _npc_name_by_id(handler, npc_id)
    ids = SHOP_GOODS_BY_NPC.get(name)
    if ids is None:
        role = handler.store.role(handler.role_id) if handler.role_id else None
        scene_id = int(role["scene_id"]) if role is not None else 1001
        live_funcs = NPC_CONF.functions_for(scene_id, name) or []
        fids = {fid for _, fid, _ in live_funcs}
        if 192 in fids or 10 in fids:
            ids = _DRUGS_ALL
        elif 8 in fids or 42 in fids:
            ids = _EQUIP_ALL + (100001, 100002, 100003, 100019)
        elif 12 in fids:
            ids = SHOP_GOODS_BY_NPC["杂货商人"]
        else:
            ids = DEFAULT_SHOP_GOODS
    items: list[dict] = []
    for gid in ids:
        item = item_from_config(gid, num=1)
        items.append(item)
    return items


def on_npc_trade_list(handler, payload: bytes) -> None:
    """Cmd 75 NPC_FUNCTION_TRADE_LIST_MESSAGE（GameWorld.java:5665-5737）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    npc_id = handler.talk_npc_id
    try:
        if r.remaining() >= 4:
            npc_id = r.i32()
        if r.remaining() >= 1:
            r.u8()  # tradeFlag
    except ValueError:
        pass
    handler.talk_npc_id = npc_id
    role = handler.store.role(handler.role_id)
    money = int(role["money"]) if role is not None else 0
    goods = _shop_items_for(handler, npc_id)

    w = Writer()
    w.u8(0)  # isError = false
    w.u8(10)  # depositrate
    w.u8(1)  # moneyUserGot count
    w.i32(money)
    w.u8(0)  # loadBackType
    w.u8(len(goods))
    for item in goods:
        w.u8(1)  # available = true
        write_goods(w, item)
        w.u8(0)  # limitSize = 0
        w.u8(1)  # priceType count = 1
        w.u8(0)  # priceType 0 = 银两
        w.i32(int(item.get("price", 50)))
    handler.send(75, w.data())


def on_npc_buy(handler, payload: bytes) -> None:
    """Cmd 74 NPC_FUNCTION_BUY_MESSAGE（GameWorld.java:5627-5663, 14717-14729）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        npc_id = r.i32()
        _trade_flag = r.u8()
        choice_state = r.u8()
        _bag_type = r.u8()
        goods_id = r.i32()
        count = r.i16() if choice_state == 1 and r.remaining() >= 2 else 1
    except ValueError:
        handler.send(74, bytes([1, 0xFF]))
        return
    count = max(1, min(99, int(count)))
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    money = int(role["money"])
    shop_items = {int(it["id"]): it for it in _shop_items_for(handler, npc_id)}
    target = shop_items.get(goods_id)
    if target is None:
        w = Writer()
        w.u8(choice_state)
        w.u8(0xFE)  # -2: 自定义错误消息
        w.string("商品不存在")
        handler.send(74, w.data())
        return
    unit_price = max(1, int(target.get("price", 50)))
    total_cost = unit_price * count
    if choice_state == 0:
        w = Writer()
        w.u8(0)
        w.u8(0)
        w.i64(money)
        w.u8(1)
        w.i32(money)
        handler.send(74, w.data())
        return
    if money < total_cost:
        w = Writer()
        w.u8(choice_state)
        w.u8(0xFE)
        w.string(f"银两不足，需要 {total_cost} 两")
        handler.send(74, w.data())
        return
    bought = item_from_config(goods_id, num=count)
    bag_type = int(bought.get("type", BAG_DRUG))
    slot, new_slot = handler.store.bag_add(handler.role_id, bag_type, bought)
    if slot < 0:
        handler.send(74, bytes([choice_state, 0xFD]))  # -3: 包裹不足
        return
    new_money = money - total_cost
    handler.store.update_vitals(handler.role_id, money=new_money)

    w = Writer()
    w.u8(1)
    w.u8(0)
    w.i64(new_money)
    w.u8(1)
    w.i32(new_money)
    w.u8(0)  # fuctionReadGoodsListForAlert count = 0
    handler.send(74, w.data())

    stored_item = handler.bag_item(bag_type, slot) or bought
    if new_slot:
        op = {"op": 0, "slot": slot, "item": stored_item}
    else:
        op = {"op": 1, "bag_type": bag_type, "slot": slot, "num": int(stored_item.get("num", count))}
    handler.send(68, update_goods_payload([op]))


def on_npc_sale(handler, payload: bytes) -> None:
    """Cmd 76 NPC_FUNCTION_SALE_MESSAGE（GameWorld.java:5756-5785, 14902-14915）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        raw_choice = r.u8()
        choice_state = raw_choice - 256 if raw_choice >= 128 else raw_choice
        bag_type = r.u8()
        cnt = r.u8()
        slots = [r.u8() for _ in range(cnt)]
    except ValueError:
        w = Writer()
        w.u8(0)
        w.string("出售信息异常")
        handler.send(76, w.data())
        return
    if bag_type not in (BAG_OUTFIT, BAG_DRUG, BAG_MATERIAL, BAG_QUEST, BAG_MISC):
        w = Writer()
        w.u8(0)
        w.string("该包裹物品不可出售")
        handler.send(76, w.data())
        return
    existing = {s: it for s, it in handler.store.bag_entries(handler.role_id, bag_type)}
    targets = [s for s in slots if s in existing]
    if not targets:
        w = Writer()
        w.u8(0)
        w.string("未找到可出售的物品")
        handler.send(76, w.data())
        return
    total_gain = 0
    for s in targets:
        it = existing[s]
        unit_val = max(5, int(it.get("price", 20)) // 2)
        total_gain += unit_val * max(1, int(it.get("num", 1)))
    if choice_state == -1:
        w = Writer()
        w.u8(1)
        w.u8(0xFF)  # -1
        w.i64(total_gain)
        w.u8(0)  # isImportant = 0
        handler.send(76, w.data())
        return
    role = handler.store.role(handler.role_id)
    new_money = (int(role["money"]) if role is not None else 0) + total_gain
    for s in targets:
        handler.store.bag_delete(handler.role_id, bag_type, s)
    handler.store.update_vitals(handler.role_id, money=new_money)
    w = Writer()
    w.u8(1)
    w.u8(1)
    w.i64(new_money)
    w.u8(len(targets))
    for s in targets:
        w.u8(s & 0xFF)
    handler.send(76, w.data())


# ---------- 地图传送与任务寻路（Cmd 8 / Cmd 504） ----------


def on_npc_lead(handler, payload: bytes) -> None:
    """Cmd 8 NPC_LEAD_MESSAGE（GameWorld.java:5854-5920, 14947-14989）."""
    if not payload or not handler.role_id:
        return
    mode = payload[0]
    # mode == 5：NPC 传送。客户端 dialog 的「传送」按钮，消耗一枚轻功丹，
    # 直接把角色挪到目标 NPC 旁并重进场景；与 mode 1 导航不是一回事。
    if mode == 5:
        _teleport_to_npc(handler, payload)
        return
    # mode == 3：世界地图跨场景传送（u8 3 + i16 targetSceneId）
    if mode == 3 and len(payload) >= 3 and handler.scenes is not None:
        target_scene = int.from_bytes(payload[1:3], "big", signed=True)
        if handler.scenes.walk_grid(target_scene) is not None:
            role = handler.store.role(handler.role_id)
            if role is not None:
                from game.world.models import check_scene_level_gate

                try:
                    role_grade = int(role["grade"])
                except (KeyError, IndexError, TypeError, ValueError):
                    role_grade = 1
                allowed, _req_lv, deny_msg = check_scene_level_gate(target_scene, role_grade)
                if not allowed:
                    from game.handlers.activity import chat_payload

                    w = Writer()
                    w.u8(0xF8)  # -8 无法传送
                    handler.send(8, w.data())
                    handler.send(160, chat_payload(7, 0, "系统提示", deny_msg, is_gm=1))
                    return
            tx, ty = handler.scenes.nearest_walkable(target_scene, 320, 320, margin=1)
            handler.server.monsters.clear_aggro_for(handler.role_id)  # type: ignore[attr-defined]
            handler.scene_id = target_scene
            handler.x, handler.y = tx, ty
            handler.store.update_position(handler.role_id, tx, ty, target_scene)
            w = Writer()
            w.u8(0)
            w.u8(3)
            w.string("")
            handler.send(8, w.data())
            handler.send(32, scene_payload(target_scene, handler.map_name(target_scene), "传送中…"))
            return
        w = Writer()
        w.u8(0xF8)  # -8 传送坐标已失效
        handler.send(8, w.data())
        return

    # mode == 0 / 1 / 6 / 9：当前场景内自动寻路至目标 NPC / 怪物
    # 布局（GameWorld.sendNpcLeadMessage）：
    #   0/4: u8 mode + i32 spriteId + u8
    #   2  : u8 + i32 npcId + u8
    #   9/10: u8 mode + i32 questId + i32 npcId
    #   1/5/6/7/11: u8 mode + i16 sceneId + i32 npcId
    target_pos: tuple[int, int] | None = None
    sprite_id = 0
    if mode in (9, 10):
        if len(payload) >= 9:
            sprite_id = int.from_bytes(payload[5:9], "big", signed=True)
    elif mode in (0, 2, 4) and len(payload) >= 5:
        sprite_id = int.from_bytes(payload[1:5], "big", signed=True)
    elif len(payload) >= 7:
        sprite_id = int.from_bytes(payload[3:7], "big", signed=True)

    if sprite_id:
        for sid, _name, nx, ny in _scene_npc_entries(handler):
            if sid == sprite_id:
                target_pos = (nx, ny)
                break
        if target_pos is None:
            m = handler.server.monsters.get(sprite_id)  # type: ignore[attr-defined]
            if m is not None and m.alive and m.scene_id == handler.scene_id:
                target_pos = (m.x, m.y)

    # 成功回包：byte 0 + byte subMode + string("")（processNpcLeadMessage 无 early return）
    w = Writer()
    w.u8(0)
    w.u8(mode if mode in (0, 1, 6, 9) else 0)
    w.string("")
    handler.send(8, w.data())

    if target_pos is not None:
        tx, ty = target_pos
        path: list[tuple[int, int]] = []
        if handler.scenes is not None:
            path = handler.scenes.find_path(handler.scene_id, handler.x, handler.y, tx, ty)
        if not path:
            path = [(tx, ty)]
        w2 = Writer()
        w2.i32(handler.scene_id)
        w2.i16(len(path))
        for px, py in path:
            w2.i32(px)
            w2.i32(py)
        handler.send(549, w2.data())


def _teleport_target(handler, scene_id: int, npc_id: int) -> tuple[int, int] | None:
    """按 npcId 找目标坐标；本场景走实时 NPC 表，跨场景走静态配置。"""
    if int(scene_id) == int(handler.scene_id):
        for sid, _name, x, y in _scene_npc_entries(handler):
            if sid == int(npc_id):
                return int(x), int(y)
        return None
    entries = NPC_CONF.for_scene(int(scene_id))
    if not entries:
        return None
    # npcId = 900000 + scene*10 + index（scene_manager.scene_npc_id）
    idx = int(npc_id) - 900000 - int(scene_id) * 10
    if not (0 <= idx < len(entries)):
        return None
    return int(entries[idx][0]), int(entries[idx][1])


def _consume_item(handler, item_id: int, bag_type: int = BAG_MATERIAL) -> bool:
    """扣一枚可堆叠道具并同步客户端 Cmd 68；没有时返回 False."""
    for slot, goods in handler.store.bag_entries(handler.role_id, bag_type):
        if int(goods.get("id", 0)) != int(item_id):
            continue
        num = int(goods.get("num", 1))
        if num > 1:
            goods["num"] = num - 1
            handler.store.bag_set(handler.role_id, bag_type, slot, goods)
            handler.send(68, update_goods_payload(
                [{"op": 1, "bag_type": bag_type, "slot": slot, "num": num - 1}]
            ))
        else:
            handler.store.bag_delete(handler.role_id, bag_type, slot)
            handler.send(68, update_goods_payload(
                [{"op": 2, "bag_type": bag_type, "slot": slot}]
            ))
        return True
    return False


def _teleport_to_npc(handler, payload: bytes) -> None:
    """Cmd 8 mode 5：轻功丹传送。失败码同客户端 processNpcLeadMessage：
    0xFF=-1 不能导航 / 0xFE=-2 没有轻功丹 / 0xFD=-3 没有足够金钱。"""
    if len(payload) < 7:
        handler.send(8, bytes([0xFF]))
        return
    scene_id = int.from_bytes(payload[1:3], "big", signed=True)
    npc_id = int.from_bytes(payload[3:7], "big", signed=True)
    if scene_id <= 0:
        scene_id = handler.scene_id
    target = _teleport_target(handler, scene_id, npc_id)
    if target is None:
        handler.send(8, bytes([0xFF]))
        return
    # 先确认轻功丹再扣，避免扣了丹却传不过去。
    if not _consume_item(handler, 100004):
        handler.send(8, bytes([0xFE]))
        return

    tx, ty = target
    if handler.scenes is not None:
        tx, ty = handler.scenes.nearest_walkable(scene_id, tx, ty, margin=1)
    monsters = getattr(getattr(handler, "server", None), "monsters", None)
    if monsters is not None:
        monsters.clear_aggro_for(handler.role_id)
    handler.scene_id = int(scene_id)
    handler.x, handler.y = tx, ty
    handler.store.update_position(handler.role_id, tx, ty, int(scene_id))

    w = Writer()
    w.u8(0)
    w.u8(5)
    w.string("")
    handler.send(8, w.data())
    handler.send(32, scene_payload(int(scene_id), handler.map_name(int(scene_id)),
                                   "传送中…"))


def on_role_move_list(handler, payload: bytes) -> None:
    """Cmd 549 ROLE_MOVE_LIST：客户端寻路完成/取消的回执。

    客户端到达终点后会追加 magic+generation，服务端不解析；这里不回包，
    避免插入一条空路径打断客户端后续的自动寻路会话。
    """
    return


def on_quest_quick_lead(handler, payload: bytes) -> None:
    """Cmd 504 QUEST_QUICK_LEAD_MESSAGE（GameWorld.java:8932-8961）."""
    if len(payload) < 4 or not handler.role_id:
        return
    quest_id = int.from_bytes(payload[:4], "big", signed=True)
    q = quests.get_quest(quest_id)
    if q is None:
        w = Writer()
        w.u8(0)
        w.string("未找到对应任务目标")
        handler.send(504, w.data())
        return
    stored = handler.store.quests(handler.role_id).get(quest_id)
    state = int(stored["state"]) if stored else -1
    targets: list[tuple[int, str]] = []
    if state == 0:
        # 任务进行中：优先引导去打本场景活着的野怪
        for m in handler.server.monsters.alive(handler.scene_id):  # type: ignore[attr-defined]
            targets.append((m.sprite_id, m.name))
    else:
        # 未接或可交：引导去对应 NPC
        npc_name = str(q.get("npc_name", quests.QUEST_NPC_NAME))
        for sid, name, _x, _y in _scene_npc_entries(handler):
            if name == npc_name:
                targets.append((sid, name))
                break
    w = Writer()
    if not targets:
        w.u8(0)
        w.string("当前地图暂无目标，请先返回新手村或查看当前地图。")
    else:
        w.u8(len(targets))
        for sid, name in targets:
            w.i32(int(sid))
            w.string(name)
    handler.send(504, w.data())
