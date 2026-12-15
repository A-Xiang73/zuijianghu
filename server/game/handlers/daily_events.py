"""日常活动 / 自动挂机 / 成就与阅历 / 七日目标 / 在线奖励 / 多宝阁 / 副本 / 科举答题处理器。

覆盖协议：
  - 今日指引：Cmd 694 (TODAY_GUIDE_INFO) / 695 (TODAY_GUIDE_DEAL_ACTION)
  - 自动挂机：Cmd 644 (OPEN) / 645 (ACTION) / 646 (ACTION_INFO) / 647 (NPC_AUTO_HANGUP)
  - 成就与阅历：Cmd 704 (ROLE_ACHIEVE_LIST) / 705 (ROLE_ACHIEVE_EXP) / 706 (REWARD_DETAIL)
  - 七日目标：Cmd 612 (LIST) / 613 (TAKE_REWARD)
  - 在线奖励：Cmd 610 (LIST) / 611 (GET)
  - 多宝阁开箱：Cmd 633 (OPENBOX_WISHING) / 635 (OPENBOX_WISHING_LIST)
  - 副本入口与重置：Cmd 95 (INSTANCELIST) / 14 (RESET_INSTANCES)
  - 科举答题：Cmd 418 (START) / 419 (ANSWER) / 420 (EXTRACT) / 421 (RANK_VIEW)
"""

from __future__ import annotations

import logging
import random
import time

from core.buffer import Reader, Writer
from game.world.combat_engine import reward_payload
from game.world.models import next_exp
from zjh.inventory import BAG_DRUG, item_from_config, update_goods_payload, write_goods

log = logging.getLogger("zjh.game.daily_events")

_SEVEN_DAY_TITLES = (
    "第一日：初入江湖",
    "第二日：崭露头角",
    "第三日：行侠仗义",
    "第四日：名扬一方",
    "第五日：神兵初成",
    "第六日：武林新星",
    "第七日：一代大侠",
)

_QUIZ_BANK = (
    (1, "下列哪项是行走江湖最常用的外伤止血药？", ("金创药", "鹤顶红", "断肠草", "蒙汗药"), 0),
    (2, "《醉江湖》新手出生所在的村庄叫什么名字？", ("襄阳城", "新手村", "五毒山", "鹤渡镇"), 1),
    (3, "武当派以何种武学闻名天下？", ("太极剑法", "打狗棒法", "葵花宝典", "五毒神掌"), 0),
    (4, "丐帮历代帮主的镇帮之宝是什么？", ("屠龙刀", "倚天剑", "打狗棒", "圣火令"), 2),
)

_INSTANCES = (
    (2001, "黑风寨秘境", 1, 1003, 500, 300, "单人/组队副本，击败寨主可得丰厚银两与装备"),
    (2002, "五毒祭坛", 10, 1003, 1000, 600, "高阶试炼副本，产出珍稀材料与强化石"),
    (2003, "襄阳演武场", 20, 1004, 1500, 1000, "精英挑战副本，考验门派武学配合"),
)
_INSTANCE_BY_ID = {row[0]: row for row in _INSTANCES}


# ---------- 今日指引（Cmd 694 / 695） ----------


def on_today_guide_info(handler, payload: bytes) -> None:
    """Cmd 694 TODAY_GUIDE_INFO（ActivityPointSet.java:196-228）."""
    if not handler.role_id:
        return
    w = Writer()
    w.u8(1)                           # ok = true
    w.u8(1)                           # 1 页（ActivityPage）
    w.string("每日历练")
    w.u8(2)                           # 2 条指引项（ActivityGrid）
    for gid, name, desc in (
        (1, "主线历练", "前往新手村长处推进主线剧情，获取大量经验"),
        (2, "野外除魔", "击败野外妖兽收集战利品与银两"),
    ):
        w.i32(gid)
        w.string(name)
        w.string(desc)
        w.u8(1)                       # actType = 1 (查看详情)
    handler.send(694, w.data())


def on_today_guide_deal(handler, payload: bytes) -> None:
    """Cmd 695 TODAY_GUIDE_DEAL_ACTION（ActivityPointSet.java:176-194, 233-240）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        gid = r.i32()
    except ValueError:
        gid = 1
    info = "完成每日历练可获得丰厚经验、银两与活跃度奖励。" if gid == 1 else "组队挑战野外妖兽效率更高！"
    w = Writer()
    w.u8(1)                           # ok
    w.u8(1)                           # case 1 -> 显示说明文本
    w.string(info)
    handler.send(695, w.data())


# ---------- 自动挂机（Cmd 644 / 645 / 646 / 647） ----------


def on_hangup_npc_profile(handler, payload: bytes) -> None:
    """Cmd 647 NPC_FUNCTION_ROLE_AUTO_HANGUP_MESSAGE（AutoHangUp.java:101-110）."""
    w = Writer()
    w.u8(2)
    w.string("自动挂机可按时长自动获取经验与银两。")
    w.string("挂机期间可随时中断或一键完成领取收益。")
    handler.send(647, w.data())


def on_hangup_open(handler, payload: bytes) -> None:
    """Cmd 644 ROLE_AUTO_HANGUP_OPEN（AutoHangUp.java:148-164, 179-185）."""
    if not handler.role_id:
        return
    r = Reader(payload)
    try:
        _confirmed = r.u8() == 1
        hours = max(1, min(12, r.u8()))
    except ValueError:
        hours = 1
    now = int(time.time())
    state = {"started_at": now, "duration": hours * 3600, "hours": hours, "active": True}
    handler.store.kv_set(handler.role_id, "hangup", "state", state)
    handler.send(644, Writer().u8(1).string(f"已开启 {hours} 小时自动挂机修炼！").data())


def on_hangup_action_info(handler, payload: bytes) -> None:
    """Cmd 646 ROLE_AUTO_HANGUP_ACTION_INFO（AutoHangUp.java:112-123）."""
    if not handler.role_id:
        return
    state = handler.store.kv_get(handler.role_id, "hangup", "state", {}) or {}
    now = int(time.time())
    end_ts = int(state.get("started_at", now)) + int(state.get("duration", 0))
    rem = max(0, end_ts - now) if state.get("active") else 0
    w = Writer()
    w.u8(2)
    w.string(f"挂机计划：{state.get('hours', 1)} 小时")
    w.string("预计收益：每小时 500 经验 + 200 银两")
    w.i32(rem)
    handler.send(646, w.data())


def on_hangup_action(handler, payload: bytes) -> None:
    """Cmd 645 ROLE_AUTO_HANGUP_ACTION（AutoHangUp.java:125-146, 172-177）."""
    if not handler.role_id:
        return
    state = handler.store.kv_get(handler.role_id, "hangup", "state", {}) or {}
    if not state.get("active"):
        handler.send(645, Writer().u8(4).string("当前未处于挂机状态").data())
        return
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    hours = max(1, int(state.get("hours", 1)))
    exp_gain = hours * 500
    money_gain = hours * 200
    new_exp = int(role["exp"]) + exp_gain
    new_money = int(role["money"]) + money_gain
    grade = int(role["grade"])
    max_hp, max_mp = int(role["max_hp"]), int(role["max_mp"])
    while new_exp >= next_exp(grade):
        grade += 1
        max_hp += 20
        max_mp += 10
    handler.store.update_vitals(
        handler.role_id, exp=new_exp, money=new_money, grade=grade, max_hp=max_hp, max_mp=max_mp
    )
    handler.store.kv_set(handler.role_id, "hangup", "state", {"active": False})
    handler.send(139, reward_payload(money=new_money, exp=new_exp, grade=grade, next_exp=next_exp(grade), max_hp=max_hp, max_mp=max_mp))
    handler.send(645, Writer().u8(1).string(f"挂机完成！获得 {exp_gain} 经验与 {money_gain} 银两").data())


# ---------- 成就与阅历（Cmd 704 / 705 / 706） ----------


def on_achieve_list(handler, payload: bytes) -> None:
    """Cmd 704 ROLE_ACHIEVE_LIST（RoleAchievement.java:249-273, 423-429）."""
    if not handler.role_id:
        return
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    grade = int(role["grade"])
    money = int(role["money"])
    items = [
        (1, "初出茅庐", 1, "创建角色", "10阅历", "踏入醉江湖世界的第一步"),
        (2, "小有成就", 1 if grade >= 10 else 0, "达到10级", "20阅历", "勤学苦练，境界提升至10级"),
        (3, "腰缠万贯", 1 if money >= 5000 else 0, "拥有5000两", "20阅历", "积累江湖财富达5000两"),
    ]
    w = Writer()
    w.u8(len(items))
    w.u8(0)                           # currentPage
    w.u8(1)                           # totalPage
    for aid, name, done, need, exp_s, desc in items:
        w.i32(aid)
        w.string(name)
        w.u8(done)
        w.string(need)
        w.string(exp_s)
        w.string(desc)
    handler.send(704, w.data())


def on_achieve_exp(handler, payload: bytes) -> None:
    """Cmd 705 ROLE_ACHIEVE_EXP（RoleAchievement.java:275-295）."""
    if not handler.role_id:
        return
    role = handler.store.role(handler.role_id)
    score = 10 + (20 if role and int(role["grade"]) >= 10 else 0) + (20 if role and int(role["money"]) >= 5000 else 0)
    w = Writer()
    w.u8(1)                           # ok
    w.u8(0)                           # currentPage
    w.u8(1)                           # totalPage
    w.u8(2)                           # 2 档阅历
    w.string("10")
    w.string("气血+20")
    w.string("已激活" if score >= 10 else "未激活")
    w.string("exp_10")
    w.string("50")
    w.string("攻击+5")
    w.string("已激活" if score >= 50 else "未激活")
    w.string("exp_50")
    w.string(str(score))
    handler.send(705, w.data())


def on_achieve_exp_detail(handler, payload: bytes) -> None:
    """Cmd 706 ROLE_EXPERIENCE_REWARD_DETAIL（RoleAchievement.java:297-302）."""
    w = Writer()
    w.i32(1001)
    w.string("达到指定江湖阅历后自动解锁永久属性加成。")
    w.string("江湖阅历礼赏")
    handler.send(706, w.data())


# ---------- 七日目标（Cmd 612 / 613） ----------


def on_seven_day_view(handler, payload: bytes) -> None:
    """Cmd 612 ACHIVEMENTS_SEVEN_MESSAGE（AchivementsSeven.java:60-95）."""
    if not handler.role_id:
        return
    day = payload[0] if payload else 0
    day = max(0, min(6, int(day)))
    claimed = set(handler.store.kv_get(handler.role_id, "seven_day", "claimed", []) or [])
    prize = item_from_config(100001, num=5)

    w = Writer()
    w.u8(7)
    for idx in range(7):
        w.string(f"第{idx + 1}天")
        w.i32(0x00FF00 if idx in claimed else 0xFFFFFF)
    w.u8(day)
    w.string(_SEVEN_DAY_TITLES[day])
    write_goods(w, prize)
    w.u8(1 if day in claimed else 0)  # level/state
    w.string(f"完成第 {day + 1} 日江湖历练即可领取丰厚豪礼！")
    w.string("已领取" if day in claimed else "可领取")
    w.string("登录游戏并完成日常历练")
    w.string("1/1")
    w.i32(0x00FF00)
    w.i32(0x00FF00)
    handler.send(612, w.data())


def on_seven_day_take(handler, payload: bytes) -> None:
    """Cmd 613 ACHIVEMENTS_SEVEN_TAKE_REWARD_MESSAGE（AchivementsSeven.java:97-108）."""
    if not handler.role_id:
        return
    day = max(0, min(6, int(payload[0]) if payload else 0))
    claimed = list(handler.store.kv_get(handler.role_id, "seven_day", "claimed", []) or [])
    if day in claimed:
        handler.send(613, Writer().u8(0).string("该日目标奖励已领取").data())
        return
    item = item_from_config(100001, num=5)
    slot, new_slot = handler.store.bag_add(handler.role_id, BAG_DRUG, item)
    if slot < 0:
        handler.send(613, Writer().u8(0).string("包裹空间不足").data())
        return
    claimed.append(day)
    handler.store.kv_set(handler.role_id, "seven_day", "claimed", claimed)
    role = handler.store.role(handler.role_id)
    if role is not None:
        new_money = int(role["money"]) + 300
        handler.store.update_vitals(handler.role_id, money=new_money)
        handler.send(139, reward_payload(money=new_money))
    stored = handler.bag_item(BAG_DRUG, slot) or item
    op = {"op": 0, "slot": slot, "item": stored} if new_slot else {"op": 1, "bag_type": BAG_DRUG, "slot": slot, "num": int(stored.get("num", 5))}
    handler.send(68, update_goods_payload([op]))
    handler.send(613, Writer().u8(1).string(f"成功领取第 {day + 1} 日目标奖励：金创药 x5 + 300 两！").data())


# ---------- 在线奖励（Cmd 610 / 611） ----------


def on_award_online_list(handler, payload: bytes) -> None:
    """Cmd 610 AWARD_ONLINE_LIST_MESSAGE（AwardOnline.java:171-244）."""
    if not handler.role_id:
        return
    claimed_cnt = int(handler.store.kv_get(handler.role_id, "online_award", "count", 0) or 0)
    w = Writer()
    w.i32(0 if claimed_cnt < 5 else -1)  # 倒计时 0 秒可领，满 5 次为 -1
    w.u8(1)
    write_goods(w, item_from_config(100002, num=2))
    w.u8(1 if claimed_cnt < 5 else 0)     # isSendGetMessage
    handler.send(610, w.data())


def on_award_online_get(handler, payload: bytes) -> None:
    """Cmd 611 AWARD_ONLINE_GET_MESSAGE."""
    if not handler.role_id:
        return
    claimed_cnt = int(handler.store.kv_get(handler.role_id, "online_award", "count", 0) or 0)
    if claimed_cnt >= 5:
        handler.send(611, Writer().u8(0).string("今日在线奖励已全部领完").data())
        return
    item = item_from_config(100002, num=2)
    slot, new_slot = handler.store.bag_add(handler.role_id, BAG_DRUG, item)
    if slot < 0:
        handler.send(611, Writer().u8(0).string("包裹空间不足").data())
        return
    handler.store.kv_set(handler.role_id, "online_award", "count", claimed_cnt + 1)
    stored = handler.bag_item(BAG_DRUG, slot) or item
    op = {"op": 0, "slot": slot, "item": stored} if new_slot else {"op": 1, "bag_type": BAG_DRUG, "slot": slot, "num": int(stored.get("num", 2))}
    handler.send(68, update_goods_payload([op]))
    handler.send(611, Writer().u8(1).string(f"领取第 {claimed_cnt + 1} 轮在线奖励成功！").data())


# ---------- 多宝阁开箱（Cmd 635 / 633） ----------


def on_openbox_list(handler, payload: bytes) -> None:
    """Cmd 635 OPENBOX_WISHING_LIST（OpenBoxWishing.java:614-635）."""
    w = Writer()
    w.u8(1)                           # 1 个多宝阁池子
    w.u8(1)                           # wishingListId
    w.string("侠客多宝阁")
    w.u8(1)                           # tips count
    w.string("花费 100 银两即可抽取随机江湖补给或装备！")
    handler.send(635, w.data())


def on_openbox_wishing(handler, payload: bytes) -> None:
    """Cmd 633 OPENBOX_WISHING：抽取随机宝箱奖励。"""
    if not handler.role_id:
        return
    role = handler.store.role(handler.role_id)
    if role is None:
        return
    if int(role["money"]) < 100:
        handler.send(633, Writer().u8(0).string("银两不足，夺宝需要 100 两").data())
        return
    new_money = int(role["money"]) - 100
    handler.store.update_vitals(handler.role_id, money=new_money)
    prize_id = random.choice((100001, 100002, 100003))
    item = item_from_config(prize_id, num=2)
    slot, new_slot = handler.store.bag_add(handler.role_id, BAG_DRUG, item)
    if slot >= 0:
        stored = handler.bag_item(BAG_DRUG, slot) or item
        op = {"op": 0, "slot": slot, "item": stored} if new_slot else {"op": 1, "bag_type": BAG_DRUG, "slot": slot, "num": int(stored.get("num", 2))}
        handler.send(68, update_goods_payload([op]))
    handler.send(139, reward_payload(money=new_money))
    handler.send(633, Writer().u8(1).string(f"恭喜夺宝获得【{item['name']} x2】！").data())


# ---------- 副本入口与重置（Cmd 95 / 14） ----------


def on_instance_list(handler, payload: bytes) -> None:
    """Cmd 95 NPC_FUNCTION_INSTANCELIST_MESSAGE."""
    if not handler.role_id:
        return
    cleared = set(handler.store.kv_get(handler.role_id, "instances", "cleared", []) or [])
    w = Writer()
    w.u8(len(_INSTANCES))
    for iid, name, min_lvl, _scene_id, _exp, _money, desc in _INSTANCES:
        w.i32(iid)
        w.string(name)
        w.u8(min_lvl)
        w.u8(1 if iid in cleared else 0)
        w.string(desc)
    handler.send(95, w.data())


def enter_instance(handler, instance_id: int) -> tuple[bool, str]:
    """真实进入副本场景并记录活跃副本。"""
    from game.handlers import scene_move
    from game.world.models import scene_payload

    if not handler.role_id:
        return False, "未登录角色"
    cfg = _INSTANCE_BY_ID.get(int(instance_id))
    if cfg is None:
        return False, "副本编号不存在（可用 2001 / 2002 / 2003）"
    iid, name, min_lvl, target_scene, _exp, _money, _desc = cfg
    role = handler.store.role(handler.role_id)
    if role is None or int(role["grade"]) < min_lvl:
        return False, f"进入【{name}】需要达到 {min_lvl} 级"
    scene_move.broadcast_role_leave(handler, handler.scene_id)
    tx, ty = 320, 320
    if handler.scenes is not None and handler.scenes.walk_grid(target_scene) is not None:
        tx, ty = handler.scenes.nearest_walkable(target_scene, 320, 320, margin=1)
    handler.scene_id = target_scene
    handler.x, handler.y = tx, ty
    handler.store.update_position(handler.role_id, tx, ty, target_scene)
    handler.store.kv_set(handler.role_id, "instances", "active", {"id": iid, "name": name, "entered_at": int(time.time())})
    handler.send(32, scene_payload(target_scene, f"{name}", f"已进入副本【{name}】"))
    return True, f"已进入副本【{name}】！"


def complete_instance(handler, instance_id: int) -> tuple[bool, str]:
    """副本通关结算：标记通关、发放银两/经验与通关奖励邮件。"""
    if not handler.role_id:
        return False, "未登录角色"
    cfg = _INSTANCE_BY_ID.get(int(instance_id))
    if cfg is None:
        return False, "副本不存在"
    iid, name, _min_lvl, _scene_id, exp_gain, money_gain, _desc = cfg
    role = handler.store.role(handler.role_id)
    if role is None:
        return False, "角色不存在"
    cleared = list(handler.store.kv_get(handler.role_id, "instances", "cleared", []) or [])
    if iid not in cleared:
        cleared.append(iid)
    handler.store.kv_set(handler.role_id, "instances", "cleared", cleared)
    handler.store.kv_set(handler.role_id, "instances", "active", None)
    new_exp = int(role["exp"]) + exp_gain
    new_money = int(role["money"]) + money_gain
    handler.store.update_vitals(handler.role_id, exp=new_exp, money=new_money)
    handler.send(139, reward_payload(money=new_money, exp=new_exp))
    handler.store.send_mail(
        handler.role_id,
        0,
        "副本执事",
        f"通关奖励：{name}",
        f"恭喜成功通关【{name}】，获得 {exp_gain} 经验与 {money_gain} 两银两，并附赠补给丹药。",
        attachments=[item_from_config(100003, num=2)],
        attach_money=0,
    )
    handler.send(215, b"")
    return True, f"副本【{name}】通关成功！"


def on_instance_reset(handler, payload: bytes) -> None:
    """Cmd 14 RESET_PLAYER_INSTANCES_MESSAGE."""
    if not handler.role_id:
        return
    handler.store.kv_set(handler.role_id, "instances", "cleared", [])
    handler.store.kv_set(handler.role_id, "instances", "active", None)
    handler.send(14, Writer().u8(1).string("所有副本进度已重置！").data())


# ---------- 科举答题（Cmd 418 / 419 / 420 / 421） ----------


def on_quiz_start(handler, payload: bytes) -> None:
    """Cmd 418 QUESTION_ACTIVITY_START."""
    if not handler.role_id:
        return
    q = _QUIZ_BANK[0]
    handler.store.kv_set(handler.role_id, "quiz", "state", {"idx": 0, "score": 0})
    w = Writer()
    w.u8(1)
    w.i32(q[0])
    w.string(q[1])
    w.u8(len(q[2]))
    for opt in q[2]:
        w.string(opt)
    handler.send(418, w.data())


def on_quiz_answer(handler, payload: bytes) -> None:
    """Cmd 419 QUESTION_ACTIVITY_ANSWER."""
    if not handler.role_id:
        return
    state = handler.store.kv_get(handler.role_id, "quiz", "state", {"idx": 0, "score": 0}) or {"idx": 0, "score": 0}
    idx = int(state.get("idx", 0))
    score = int(state.get("score", 0))
    ans = payload[0] if payload else 0
    if idx >= len(_QUIZ_BANK):
        handler.send(419, Writer().u8(0).string("本题已完成").data())
        return
    q = _QUIZ_BANK[idx]
    correct = int(ans) == int(q[3])
    if correct:
        score += 10
        role = handler.store.role(handler.role_id)
        if role is not None:
            handler.store.update_vitals(handler.role_id, exp=int(role["exp"]) + 100)
    handler.store.kv_set(handler.role_id, "quiz", "state", {"idx": idx + 1, "score": score})
    handler.send(419, Writer().u8(1 if correct else 0).i32(score).string("回答正确！经验 +100" if correct else "回答错误").data())


def on_quiz_extract(handler, payload: bytes) -> None:
    """Cmd 420 QUESTION_ACTIVITY_EXTRACT：答题抽奖。"""
    if not handler.role_id:
        return
    role = handler.store.role(handler.role_id)
    if role is not None:
        new_money = int(role["money"]) + 200
        handler.store.update_vitals(handler.role_id, money=new_money)
        handler.send(139, reward_payload(money=new_money))
    handler.send(420, Writer().u8(1).string("科举抽奖获得 200 银两！").data())


def on_quiz_rank(handler, payload: bytes) -> None:
    """Cmd 421 QUESTION_ACTIVITY_RANK_VIEW."""
    if not handler.role_id:
        return
    state = handler.store.kv_get(handler.role_id, "quiz", "state", {"score": 0}) or {"score": 0}
    role = handler.store.role(handler.role_id)
    w = Writer()
    w.u8(1)
    w.string(str(role["name"]) if role else "侠客")
    w.i32(int(state.get("score", 0)))
    handler.send(421, w.data())


def on_battlefield_info(handler, payload: bytes) -> None:
    """Cmd 325 BATTLEFIELD_INFO_MESSAGE（GameWorld.processBattleFieldInfoMessage）."""
    if not handler.role_id:
        return
    rows = [
        ("黑木崖秘境", "10级", "0/3"),
        ("五毒毒窟", "20级", "0/3"),
        ("夷陵古刹", "30级", "0/2"),
        ("幽冥鬼域", "40级", "0/1"),
    ]
    w = Writer()
    w.u8(1)  # ok = true
    w.u8(0)  # battleFieldInfoType = 0 (3-col table)
    w.string("副本名称").string("推荐等级").string("今日进度")
    w.u8(len(rows) & 0xFF)
    for name, lvl, prog in rows:
        w.string(name).string(lvl).string(prog)
    handler.send(325, w.data())
