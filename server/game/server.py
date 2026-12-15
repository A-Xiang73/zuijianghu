"""游戏服：登录 / 角色列表 / 建角 / 进服初始化 / 进场景 / NPC / 移动 / 传送."""

from __future__ import annotations

import logging
import socket
import socketserver
import threading
import time

from core.session import HEARTBEAT_CMD, HEARTBEAT_PAYLOAD, heartbeat_interval
from game.handlers import (
    activity,
    arena_ops,
    combat,
    cultivation,
    daily_events,
    forge_auction,
    inventory,
    login_role,
    multiplayer,
    org_bonds,
    pets_mounts,
    progression,
    quest_npc,
    quick_use,
    scene_move,
    social,
)
from game.world.scene_manager import SCENE_NPCS, scene_npc_id
from game.router import resolve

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
    sprite_move_payload,
    sprite_view_npc_payload,
    sprite_view_self_payload,
    system_set_payload,
    write_role_info,
    MonsterManager,
)

log = logging.getLogger("zjh.game")

class GameHandler(socketserver.BaseRequestHandler):
    def handle(self) -> None:
        peer = self.client_address
        log.info("game connect %s:%s", *peer)
        # GM 后台在线时长 / 会话快照用；后续各 handler 现场按需刷新。
        self.connected_at: float = time.time()
        self.uid: int | None = None
        self.role_id: int | None = None
        self.scene_id: int = DEFAULT_SCENE_ID
        self.x: int = 100
        self.y: int = 100
        self.talk_npc_id: int = 0
        self._last_action_echo: float = 0.0
        # 传送窗口：Cmd 45 置 True，客户端补发的旧场景 133 一律丢弃，
        # 直到 Cmd 10（on_scene_ready）到达才恢复采信。
        self._await_scene_ready: bool = False
        self._transfer_at: float = 0.0
        # 无 .scn 时动态 NPC 的固定锚点，避免重推时随玩家漂移。
        self._npc_anchor: tuple[int, int] | None = None
        # Cmd 181 确认框回 -1（0xFF）时沿用上一次询价的包裹类型。
        # 未指定页签时默认装备包；0xFF 沿用上一次的包。
        self.pack_expand_type: int = BAG_OUTFIT
        # 复活保护截止时间（time.monotonic）；期间怪物不索敌/不攻击。
        self.invuln_until: float = 0.0
        # 心跳线程与收包线程会同时写同一个 socket，必须串行化
        self._send_lock = threading.Lock()
        self._hb_stop = threading.Event()
        self._hb_thread: threading.Thread | None = None
        self.server.register_handler(self)  # type: ignore[attr-defined]
        try:
            while True:
                body = read_frame(self.request)
                if body is None:
                    break
                if len(body) < 4 or body[0] != 0xFD:
                    log.warning("unexpected game frame: %s", body.hex())
                    continue
                server_id = body[1]
                cmd = (body[2] << 8) | body[3]
                payload = body[4:]
                # 516 (SPRITE_ACTION) 在客户端进服后会以每帧级别重发，逐条 INFO 会把日志打爆
                if cmd == 516:
                    log.debug("game cmd=516 len=%d %s", len(payload), payload.hex())
                else:
                    log.info("game cmd=%d sid=%d len=%d %s", cmd, server_id, len(payload), payload.hex())
                # 单条命令异常不能打断连接：死亡/复活等路径一旦抛异常，
                # 外层 finally 会直接断开，表现为「死后自动掉线」。这里
                # 只记录坏包，继续读下一帧。
                try:
                    self.dispatch(cmd, payload)
                except OSError:
                    raise
                except Exception:
                    log.exception("game command error cmd=%d", cmd)
        except Exception:
            log.exception("game handler error")
        finally:
            self._hb_stop.set()
            if self.role_id:
                try:
                    scene_move.broadcast_role_leave(self)
                    multiplayer.on_role_disconnect(self)
                except Exception:
                    log.debug("disconnect cleanup error", exc_info=True)
                self.server.monsters.clear_aggro_for(self.role_id)  # type: ignore[attr-defined]
            self.server.unregister_handler(self)  # type: ignore[attr-defined]
            log.info("game disconnect %s:%s", *peer)

    # ---------- io ----------

    def send(self, cmd: int, payload: bytes = b"") -> None:
        with self._send_lock:
            self.request.sendall(build_game_response(cmd, payload))

    def start_heartbeat(self) -> None:
        """§2.3-5：每 25–30s 下发 Cmd 1 ACK，防止客户端 70s 空闲超时断线.

        客户端 processACKMessage 只读 1 字节；上行 ACK 由它自己回发，服务端
        的 on_ack 直接忽略。间隔可用 cfg["heartbeat_seconds"] 覆盖，<=0 关闭。
        """
        if self._hb_thread is not None:
            return
        interval = heartbeat_interval(getattr(self.server, "cfg", None))
        if interval <= 0:
            return

        def loop() -> None:
            while not self._hb_stop.wait(interval):
                try:
                    self.send(HEARTBEAT_CMD, HEARTBEAT_PAYLOAD)
                except OSError:
                    break

        self._hb_thread = threading.Thread(
            target=loop, daemon=True, name="game-heartbeat"
        )
        self._hb_thread.start()

    @property
    def store(self):
        return self.server.store  # type: ignore[attr-defined]

    @property
    def scenes(self):
        return getattr(self.server, "scenes", None)

    def map_name(self, scene_id: int) -> str:
        if self.scenes is None:
            return DEFAULT_MAP_NAME
        return self.scenes.name(scene_id)

    # ---------- dispatch ----------

    def dispatch(self, cmd: int, payload: bytes) -> None:
        # §6.2：命令表集中在 game/router.py
        handler = resolve(self, cmd)
        if handler is None:
            log.info("game unhandled cmd=%d payload=%s", cmd, payload.hex())
            return
        handler(payload)

    # ---------- M2 ----------

    def on_login(self, payload: bytes) -> None:
        return login_role.on_login(self, payload)

    def on_role_list(self, payload: bytes) -> None:
        return login_role.on_role_list(self, payload)

    def on_delete_role(self, payload: bytes) -> None:
        return login_role.on_delete_role(self, payload)

    def on_role_template(self, payload: bytes) -> None:
        return login_role.on_role_template(self, payload)

    def on_create_role(self, payload: bytes) -> None:
        return login_role.on_create_role(self, payload)

    def on_join_game(self, payload: bytes) -> None:
        return login_role.on_join_game(self, payload)

    def on_scene_ready(self, payload: bytes) -> None:
        return scene_move.on_scene_ready(self, payload)

    def on_attr_desc(self, payload: bytes) -> None:
        # router.py 注册了 337，但缺这层委托会让 resolve() 抛 AttributeError，
        # 客户端「属性-详情」永远等不到 337 回包，停在加载圈。
        return scene_move.on_attr_desc(self, payload)

    def on_boss_skills(self, payload: bytes) -> None:
        return combat.on_boss_skills(self, payload)

    def push_self_sprite(self) -> None:
        return scene_move.push_self_sprite(self)

    def push_scene_npcs(self) -> None:
        return scene_move.push_scene_npcs(self)

    def push_npcs(self) -> None:
        return scene_move.push_npcs(self)

    def bag_item(self, bag_type: int, slot: int) -> dict | None:
        return inventory.bag_item(self, bag_type, slot)

    def quest_list(self) -> bytes:
        return quest_npc.quest_list(self)

    def on_move(self, payload: bytes) -> None:
        return scene_move.on_move(self, payload)

    def on_property(self, payload: bytes) -> None:
        return scene_move.on_property(self, payload)

    def on_transfer(self, payload: bytes) -> None:
        return scene_move.on_transfer(self, payload)

    def on_skill_lead(self, payload: bytes) -> None:
        return combat.on_skill_lead(self, payload)

    def on_use_drug(self, payload: bytes) -> None:
        return inventory.on_use_drug(self, payload)

    def on_use_misc(self, payload: bytes) -> None:
        return inventory.on_use_misc(self, payload)

    def on_role_skill_detail(self, payload: bytes) -> None:
        return combat.on_role_skill_detail(self, payload)

    def on_pack_expand(self, payload: bytes) -> None:
        return inventory.on_pack_expand(self, payload)

    def on_hide_helmet(self, payload: bytes) -> None:
        return inventory.on_hide_helmet(self, payload)

    def on_sprite_skill(self, payload: bytes) -> None:
        return combat.on_sprite_skill(self, payload)

    def on_change_quick_use(self, payload: bytes) -> None:
        return quick_use.on_change_quick_use(self, payload)

    def on_auto_add_quick_use(self, payload: bytes) -> None:
        return quick_use.on_auto_add_quick_use(self, payload)

    def on_monster_killed(self, monster, role) -> None:
        return combat.on_monster_killed(self, monster, role)

    def advance_quest(self) -> None:
        return quest_npc.advance_quest(self)

    def on_relive(self, payload: bytes) -> None:
        return combat.on_relive(self, payload)

    def on_npc_func_list(self, payload: bytes) -> None:
        return quest_npc.on_npc_func_list(self, payload)

    def on_quest_details(self, payload: bytes) -> None:
        return quest_npc.on_quest_details(self, payload)

    def on_quest_talk(self, payload: bytes) -> None:
        return quest_npc.on_quest_talk(self, payload)

    def on_accept_quest(self, payload: bytes) -> None:
        return quest_npc.on_accept_quest(self, payload)

    def on_deliver_quest(self, payload: bytes) -> None:
        return quest_npc.on_deliver_quest(self, payload)

    def on_quest_list(self, payload: bytes) -> None:
        return quest_npc.on_quest_list(self, payload)

    def on_change_outfit(self, payload: bytes) -> None:
        return inventory.on_change_outfit(self, payload)

    def on_bag_tidy(self, payload: bytes) -> None:
        return inventory.on_bag_tidy(self, payload)

    def on_goods_sort(self, payload: bytes) -> None:
        return inventory.on_goods_sort(self, payload)

    def on_view_setting(self, payload: bytes) -> None:
        return scene_move.on_view_setting(self, payload)

    def on_remove_goods(self, payload: bytes) -> None:
        return inventory.on_remove_goods(self, payload)

    def on_npc_talk(self, payload: bytes) -> None:
        return quest_npc.on_npc_talk(self, payload)

    def on_remove_quest(self, payload: bytes) -> None:
        return quest_npc.on_remove_quest(self, payload)

    def on_quit(self, payload: bytes) -> None:
        return login_role.on_quit(self, payload)

    def on_ack(self, payload: bytes) -> None:
        return login_role.on_ack(self, payload)

    def on_sprite_action(self, payload: bytes) -> None:
        return scene_move.on_sprite_action(self, payload)

    def on_ignore(self, payload: bytes) -> None:
        return

    def on_update_res(self, payload: bytes) -> None:
        return scene_move.on_update_res(self, payload)

    def on_first_recharge(self, payload: bytes) -> None:
        return activity.on_first_recharge(self, payload)

    def on_recharge_favorable(self, payload: bytes) -> None:
        return activity.on_recharge_favorable(self, payload)

    def on_recharge_activity_list(self, payload: bytes) -> None:
        return activity.on_recharge_activity_list(self, payload)

    def on_first_recharge_flag(self, payload: bytes) -> None:
        return activity.on_first_recharge_flag(self, payload)

    def on_goods_pay_menu(self, payload: bytes) -> None:
        return activity.on_goods_pay_menu(self, payload)

    def on_function_common(self, payload: bytes) -> None:
        return activity.on_function_common(self, payload)

    def on_goods_list(self, payload: bytes) -> None:
        return activity.on_goods_list(self, payload)

    def on_goods_pay(self, payload: bytes) -> None:
        return activity.on_goods_pay(self, payload)

    def on_goods_detail(self, payload: bytes) -> None:
        return activity.on_goods_detail(self, payload)

    def on_goods_pay_detail(self, payload: bytes) -> None:
        return activity.on_goods_pay_detail(self, payload)

    def on_star_deal(self, payload: bytes) -> None:
        return activity.on_star_deal(self, payload)

    def on_npc_lead(self, payload: bytes) -> None:
        return quest_npc.on_npc_lead(self, payload)

    def on_quest_quick_lead(self, payload: bytes) -> None:
        return quest_npc.on_quest_quick_lead(self, payload)

    def on_role_move_list(self, payload: bytes) -> None:
        return quest_npc.on_role_move_list(self, payload)

    def on_npc_trade_list(self, payload: bytes) -> None:
        return quest_npc.on_npc_trade_list(self, payload)

    def on_npc_buy(self, payload: bytes) -> None:
        return quest_npc.on_npc_buy(self, payload)

    def on_npc_sale(self, payload: bytes) -> None:
        return quest_npc.on_npc_sale(self, payload)

    def on_chat(self, payload: bytes) -> None:
        return activity.on_chat(self, payload)

    def on_attr_title(self, payload: bytes) -> None:
        return activity.on_attr_title(self, payload)

    def on_friends_list(self, payload: bytes) -> None:
        return social.on_friends_list(self, payload)

    def on_friends_online_inform(self, payload: bytes) -> None:
        return social.on_friends_online_inform(self, payload)

    def on_friends_manage(self, payload: bytes) -> None:
        return social.on_friends_manage(self, payload)

    def on_black_list(self, payload: bytes) -> None:
        return social.on_black_list(self, payload)

    def on_black_manage(self, payload: bytes) -> None:
        return social.on_black_manage(self, payload)

    def on_enemy_list(self, payload: bytes) -> None:
        return social.on_enemy_list(self, payload)

    def on_enemy_operate(self, payload: bytes) -> None:
        return social.on_enemy_operate(self, payload)

    def on_see_role_info(self, payload: bytes) -> None:
        return scene_move.on_see_role_info(self, payload)

    def on_team_change_leader(self, payload: bytes) -> None:
        return multiplayer.on_team_change_leader(self, payload)

    def on_team_invite(self, payload: bytes) -> None:
        return multiplayer.on_team_invite(self, payload)

    def on_team_remove_member(self, payload: bytes) -> None:
        return multiplayer.on_team_remove_member(self, payload)

    def on_team_disband(self, payload: bytes) -> None:
        return multiplayer.on_team_disband(self, payload)

    def on_team_accept(self, payload: bytes) -> None:
        return multiplayer.on_team_accept(self, payload)

    def on_duel_request(self, payload: bytes) -> None:
        return multiplayer.on_duel_request(self, payload)

    def on_trade_request(self, payload: bytes) -> None:
        return multiplayer.on_trade_request(self, payload)

    def on_trade_request_result(self, payload: bytes) -> None:
        return multiplayer.on_trade_request_result(self, payload)

    def on_trade_check_goods(self, payload: bytes) -> None:
        return multiplayer.on_trade_check_goods(self, payload)

    def on_trade_confirm(self, payload: bytes) -> None:
        return multiplayer.on_trade_confirm(self, payload)

    def on_trade_commit(self, payload: bytes) -> None:
        return multiplayer.on_trade_commit(self, payload)

    def on_trade_delete_goods(self, payload: bytes) -> None:
        return multiplayer.on_trade_delete_goods(self, payload)

    def on_email_receive(self, payload: bytes) -> None:
        return social.on_email_receive(self, payload)

    def on_email_read(self, payload: bytes) -> None:
        return social.on_email_read(self, payload)

    def on_email_write(self, payload: bytes) -> None:
        return social.on_email_write(self, payload)

    def on_email_lock(self, payload: bytes) -> None:
        return social.on_email_lock(self, payload)

    def on_email_delete(self, payload: bytes) -> None:
        return social.on_email_delete(self, payload)

    def on_email_service(self, payload: bytes) -> None:
        return social.on_email_service(self, payload)

    def on_email_hadnew(self, payload: bytes) -> None:
        return social.on_email_hadnew(self, payload)

    def on_email_attach_receive(self, payload: bytes) -> None:
        return social.on_email_attach_receive(self, payload)

    def on_depot_list(self, payload: bytes) -> None:
        return progression.on_depot_list(self, payload)

    def on_depot_putin(self, payload: bytes) -> None:
        return progression.on_depot_putin(self, payload)

    def on_depot_getout(self, payload: bytes) -> None:
        return progression.on_depot_getout(self, payload)

    def on_depot_delete(self, payload: bytes) -> None:
        return progression.on_depot_delete(self, payload)

    def on_outfit_repair(self, payload: bytes) -> None:
        return progression.on_outfit_repair(self, payload)

    def on_skill_study_list(self, payload: bytes) -> None:
        return progression.on_skill_study_list(self, payload)

    def on_skill_study_upgrade(self, payload: bytes) -> None:
        return progression.on_skill_study_upgrade(self, payload)

    def on_ranking_list(self, payload: bytes) -> None:
        return progression.on_ranking_list(self, payload)

    def on_title_list(self, payload: bytes) -> None:
        return progression.on_title_list(self, payload)

    def on_title_detail(self, payload: bytes) -> None:
        return progression.on_title_detail(self, payload)

    def on_title_change(self, payload: bytes) -> None:
        return progression.on_title_change(self, payload)

    def on_outfit_upgrade_detail(self, payload: bytes) -> None:
        return forge_auction.on_outfit_upgrade_detail(self, payload)

    def on_outfit_upgrade(self, payload: bytes) -> None:
        return forge_auction.on_outfit_upgrade(self, payload)

    def on_outfit_fusion_preview(self, payload: bytes) -> None:
        return forge_auction.on_outfit_fusion_preview(self, payload)

    def on_outfit_fusion_chooselist(self, payload: bytes) -> None:
        return forge_auction.on_outfit_fusion_chooselist(self, payload)

    def on_outfit_fusion(self, payload: bytes) -> None:
        return forge_auction.on_outfit_fusion(self, payload)

    def on_outfit_mosaic_view(self, payload: bytes) -> None:
        return forge_auction.on_outfit_mosaic_view(self, payload)

    def on_outfit_mosaic(self, payload: bytes) -> None:
        return forge_auction.on_outfit_mosaic(self, payload)

    def on_material_upgrade_detail(self, payload: bytes) -> None:
        return forge_auction.on_material_upgrade_detail(self, payload)

    def on_material_upgrade(self, payload: bytes) -> None:
        return forge_auction.on_material_upgrade(self, payload)

    def on_material_purify_view(self, payload: bytes) -> None:
        return forge_auction.on_material_purify_view(self, payload)

    def on_material_purify_confirm(self, payload: bytes) -> None:
        return forge_auction.on_material_purify_confirm(self, payload)

    def on_auction_list(self, payload: bytes) -> None:
        return forge_auction.on_auction_list(self, payload)

    def on_auction_bid(self, payload: bytes) -> None:
        return forge_auction.on_auction_bid(self, payload)

    def on_auction_bid_list(self, payload: bytes) -> None:
        return forge_auction.on_auction_bid_list(self, payload)

    def on_auction_buy(self, payload: bytes) -> None:
        return forge_auction.on_auction_buy(self, payload)

    def on_auction_sale(self, payload: bytes) -> None:
        return forge_auction.on_auction_sale(self, payload)

    def on_auction_unsale(self, payload: bytes) -> None:
        return forge_auction.on_auction_unsale(self, payload)

    def on_auction_check_goods(self, payload: bytes) -> None:
        return forge_auction.on_auction_check_goods(self, payload)

    def on_clan_new(self, payload: bytes) -> None:
        return org_bonds.on_clan_new(self, payload)

    def on_clan_invite(self, payload: bytes) -> None:
        return org_bonds.on_clan_invite(self, payload)

    def on_clan_accept(self, payload: bytes) -> None:
        return org_bonds.on_clan_accept(self, payload)

    def on_clan_member_list(self, payload: bytes) -> None:
        return org_bonds.on_clan_member_list(self, payload)

    def on_clan_kickout(self, payload: bytes) -> None:
        return org_bonds.on_clan_kickout(self, payload)

    def on_clan_dismiss(self, payload: bytes) -> None:
        return org_bonds.on_clan_dismiss(self, payload)

    def on_clan_unchain(self, payload: bytes) -> None:
        return org_bonds.on_clan_unchain(self, payload)

    def on_clan_promotion(self, payload: bytes) -> None:
        return org_bonds.on_clan_promotion(self, payload)

    def on_clan_info(self, payload: bytes) -> None:
        return org_bonds.on_clan_info(self, payload)

    def on_clan_build(self, payload: bytes) -> None:
        return org_bonds.on_clan_build(self, payload)

    def on_clan_level_up(self, payload: bytes) -> None:
        return org_bonds.on_clan_level_up(self, payload)

    def on_gang_new(self, payload: bytes) -> None:
        return org_bonds.on_gang_new(self, payload)

    def on_gang_invite(self, payload: bytes) -> None:
        return org_bonds.on_gang_invite(self, payload)

    def on_gang_accept(self, payload: bytes) -> None:
        return org_bonds.on_gang_accept(self, payload)

    def on_gang_dismiss(self, payload: bytes) -> None:
        return org_bonds.on_gang_dismiss(self, payload)

    def on_gang_unchain(self, payload: bytes) -> None:
        return org_bonds.on_gang_unchain(self, payload)

    def on_gang_build(self, payload: bytes) -> None:
        return org_bonds.on_gang_build(self, payload)

    def on_gang_level_up(self, payload: bytes) -> None:
        return org_bonds.on_gang_level_up(self, payload)

    def on_gang_member_list(self, payload: bytes) -> None:
        return org_bonds.on_gang_member_list(self, payload)

    def on_marry_check(self, payload: bytes) -> None:
        return org_bonds.on_marry_check(self, payload)

    def on_marry_invite(self, payload: bytes) -> None:
        return org_bonds.on_marry_invite(self, payload)

    def on_marry_accept(self, payload: bytes) -> None:
        return org_bonds.on_marry_accept(self, payload)

    def on_marry_unchain(self, payload: bytes) -> None:
        return org_bonds.on_marry_unchain(self, payload)

    def on_teacher_invite(self, payload: bytes) -> None:
        return org_bonds.on_teacher_invite(self, payload)

    def on_teacher_accept(self, payload: bytes) -> None:
        return org_bonds.on_teacher_accept(self, payload)

    def on_teacher_unchain(self, payload: bytes) -> None:
        return org_bonds.on_teacher_unchain(self, payload)

    def on_sworn_brother(self, payload: bytes) -> None:
        return org_bonds.on_sworn_brother(self, payload)

    def on_teacher_group_list(self, payload: bytes) -> None:
        return org_bonds.on_teacher_group_list(self, payload)

    def on_marry_show(self, payload: bytes) -> None:
        return org_bonds.on_marry_show(self, payload)

    def on_see_gang_info(self, payload: bytes) -> None:
        return org_bonds.on_see_gang_info(self, payload)

    def on_today_guide_info(self, payload: bytes) -> None:
        return daily_events.on_today_guide_info(self, payload)

    def on_today_guide_deal(self, payload: bytes) -> None:
        return daily_events.on_today_guide_deal(self, payload)

    def on_hangup_npc_profile(self, payload: bytes) -> None:
        return daily_events.on_hangup_npc_profile(self, payload)

    def on_hangup_open(self, payload: bytes) -> None:
        return daily_events.on_hangup_open(self, payload)

    def on_hangup_action_info(self, payload: bytes) -> None:
        return daily_events.on_hangup_action_info(self, payload)

    def on_hangup_action(self, payload: bytes) -> None:
        return daily_events.on_hangup_action(self, payload)

    def on_achieve_list(self, payload: bytes) -> None:
        return daily_events.on_achieve_list(self, payload)

    def on_achieve_exp(self, payload: bytes) -> None:
        return daily_events.on_achieve_exp(self, payload)

    def on_achieve_exp_detail(self, payload: bytes) -> None:
        return daily_events.on_achieve_exp_detail(self, payload)

    def on_seven_day_view(self, payload: bytes) -> None:
        return daily_events.on_seven_day_view(self, payload)

    def on_seven_day_take(self, payload: bytes) -> None:
        return daily_events.on_seven_day_take(self, payload)

    def on_award_online_list(self, payload: bytes) -> None:
        return daily_events.on_award_online_list(self, payload)

    def on_award_online_get(self, payload: bytes) -> None:
        return daily_events.on_award_online_get(self, payload)

    def on_openbox_list(self, payload: bytes) -> None:
        return daily_events.on_openbox_list(self, payload)

    def on_openbox_wishing(self, payload: bytes) -> None:
        return daily_events.on_openbox_wishing(self, payload)

    def on_instance_list(self, payload: bytes) -> None:
        return daily_events.on_instance_list(self, payload)

    def on_instance_reset(self, payload: bytes) -> None:
        return daily_events.on_instance_reset(self, payload)

    def on_quiz_start(self, payload: bytes) -> None:
        return daily_events.on_quiz_start(self, payload)

    def on_quiz_answer(self, payload: bytes) -> None:
        return daily_events.on_quiz_answer(self, payload)

    def on_quiz_extract(self, payload: bytes) -> None:
        return daily_events.on_quiz_extract(self, payload)

    def on_quiz_rank(self, payload: bytes) -> None:
        return daily_events.on_quiz_rank(self, payload)

    def on_battlefield_info(self, payload: bytes) -> None:
        return daily_events.on_battlefield_info(self, payload)

    def on_pet_list(self, payload: bytes) -> None:
        return pets_mounts.on_pet_list(self, payload)

    def on_pet_bag_extend(self, payload: bytes) -> None:
        return pets_mounts.on_pet_bag_extend(self, payload)

    def on_pet_depot(self, payload: bytes) -> None:
        return pets_mounts.on_pet_depot(self, payload)

    def on_pet_depot_change(self, payload: bytes) -> None:
        return pets_mounts.on_pet_depot_change(self, payload)

    def on_pet_depot_extend(self, payload: bytes) -> None:
        return pets_mounts.on_pet_depot_extend(self, payload)

    def on_pet_outfit_info(self, payload: bytes) -> None:
        return pets_mounts.on_pet_outfit_info(self, payload)

    def on_pet_outfit_upgrade(self, payload: bytes) -> None:
        return pets_mounts.on_pet_outfit_upgrade(self, payload)

    def on_pet_outfit_inject(self, payload: bytes) -> None:
        return pets_mounts.on_pet_outfit_inject(self, payload)

    def on_pet_combine(self, payload: bytes) -> None:
        return pets_mounts.on_pet_combine(self, payload)

    def on_pet_fixed_soul(self, payload: bytes) -> None:
        return pets_mounts.on_pet_fixed_soul(self, payload)

    def on_horse_toggle(self, payload: bytes) -> None:
        return pets_mounts.on_horse_toggle(self, payload)

    def on_horse_stable(self, payload: bytes) -> None:
        return pets_mounts.on_horse_stable(self, payload)

    def on_horse_info(self, payload: bytes) -> None:
        return pets_mounts.on_horse_info(self, payload)

    def on_horse_level_up(self, payload: bytes) -> None:
        return pets_mounts.on_horse_level_up(self, payload)

    def on_fabao_change(self, payload: bytes) -> None:
        return pets_mounts.on_fabao_change(self, payload)

    def on_fabao_depot(self, payload: bytes) -> None:
        return pets_mounts.on_fabao_depot(self, payload)

    def on_fabao_depot_extend(self, payload: bytes) -> None:
        return pets_mounts.on_fabao_depot_extend(self, payload)

    def on_farm_sow(self, payload: bytes) -> None:
        return pets_mounts.on_farm_sow(self, payload)

    def on_farm_water(self, payload: bytes) -> None:
        return pets_mounts.on_farm_water(self, payload)

    def on_farm_harvest(self, payload: bytes) -> None:
        return pets_mounts.on_farm_harvest(self, payload)

    def on_ranch_bag(self, payload: bytes) -> None:
        return pets_mounts.on_ranch_bag(self, payload)

    def on_ranch_develop(self, payload: bytes) -> None:
        return pets_mounts.on_ranch_develop(self, payload)

    def on_artifact_refine(self, payload: bytes) -> None:
        return cultivation.on_artifact_refine(self, payload)

    def on_wuxing_refresh(self, payload: bytes) -> None:
        return cultivation.on_wuxing_refresh(self, payload)

    def on_fashion_cixiu_view(self, payload: bytes) -> None:
        return cultivation.on_fashion_cixiu_view(self, payload)

    def on_fashion_cixiu_op(self, payload: bytes) -> None:
        return cultivation.on_fashion_cixiu_op(self, payload)

    def on_cheats_view(self, payload: bytes) -> None:
        return cultivation.on_cheats_view(self, payload)

    def on_cheats_detail_view(self, payload: bytes) -> None:
        return cultivation.on_cheats_detail_view(self, payload)

    def on_cheats_save(self, payload: bytes) -> None:
        return cultivation.on_cheats_save(self, payload)

    def on_zhenqi_view(self, payload: bytes) -> None:
        return cultivation.on_zhenqi_view(self, payload)

    def on_zhenqi_zero_view(self, payload: bytes) -> None:
        return cultivation.on_zhenqi_zero_view(self, payload)

    def on_zhenqi_upgrade(self, payload: bytes) -> None:
        return cultivation.on_zhenqi_upgrade(self, payload)

    def on_fate_hunt(self, payload: bytes) -> None:
        return cultivation.on_fate_hunt(self, payload)

    def on_mingge_fetch(self, payload: bytes) -> None:
        return cultivation.on_mingge_fetch(self, payload)

    def on_mingge_place_upgrade(self, payload: bytes) -> None:
        return cultivation.on_mingge_place_upgrade(self, payload)

    def on_dragon_soul_view(self, payload: bytes) -> None:
        return cultivation.on_dragon_soul_view(self, payload)

    def on_dragon_soul_upgrade(self, payload: bytes) -> None:
        return cultivation.on_dragon_soul_upgrade(self, payload)

    def on_lute_get(self, payload: bytes) -> None:
        return cultivation.on_lute_get(self, payload)

    def on_lute_bag(self, payload: bytes) -> None:
        return cultivation.on_lute_bag(self, payload)

    def on_lute_devour(self, payload: bytes) -> None:
        return cultivation.on_lute_devour(self, payload)

    def on_books_view(self, payload: bytes) -> None:
        return cultivation.on_books_view(self, payload)

    def on_books_read(self, payload: bytes) -> None:
        return cultivation.on_books_read(self, payload)

    def on_life_skill_learn(self, payload: bytes) -> None:
        return cultivation.on_life_skill_learn(self, payload)

    def on_life_skill_make(self, payload: bytes) -> None:
        return cultivation.on_life_skill_make(self, payload)

    def on_life_skill_levelup(self, payload: bytes) -> None:
        return cultivation.on_life_skill_levelup(self, payload)

    def on_life_skill_type_list(self, payload: bytes) -> None:
        return cultivation.on_life_skill_type_list(self, payload)

    def on_life_skill_list(self, payload: bytes) -> None:
        return cultivation.on_life_skill_list(self, payload)

    def on_life_skill_detail(self, payload: bytes) -> None:
        return cultivation.on_life_skill_detail(self, payload)

    def on_npc_life_skill_list(self, payload: bytes) -> None:
        return cultivation.on_npc_life_skill_list(self, payload)

    def on_npc_life_skill_study(self, payload: bytes) -> None:
        return cultivation.on_npc_life_skill_study(self, payload)

    def on_gang_business_list(self, payload: bytes) -> None:
        return arena_ops.on_gang_business_list(self, payload)

    def on_gang_business_change(self, payload: bytes) -> None:
        return arena_ops.on_gang_business_change(self, payload)

    def on_gang_business_delete(self, payload: bytes) -> None:
        return arena_ops.on_gang_business_delete(self, payload)

    def on_gang_business_info(self, payload: bytes) -> None:
        return arena_ops.on_gang_business_info(self, payload)

    def on_cwar_captain(self, payload: bytes) -> None:
        return arena_ops.on_cwar_captain(self, payload)

    def on_contest_board(self, payload: bytes) -> None:
        return arena_ops.on_contest_board(self, payload)

    def on_contest_bet(self, payload: bytes) -> None:
        return arena_ops.on_contest_bet(self, payload)

    def on_skymoney_charge(self, payload: bytes) -> None:
        return arena_ops.on_skymoney_charge(self, payload)

    def on_relive_by_yuanbao(self, payload: bytes) -> None:
        return arena_ops.on_relive_by_yuanbao(self, payload)

    def on_rename_role(self, payload: bytes) -> None:
        return arena_ops.on_rename_role(self, payload)

    def on_rename_gang(self, payload: bytes) -> None:
        return arena_ops.on_rename_gang(self, payload)

    def on_rename_clan(self, payload: bytes) -> None:
        return arena_ops.on_rename_clan(self, payload)

    def on_activity_menu(self, payload: bytes) -> None:
        return activity.on_activity_menu(self, payload)

    def on_ranking_menu(self, payload: bytes) -> None:
        return activity.on_ranking_menu(self, payload)



class GameServer(socketserver.ThreadingTCPServer):
    allow_reuse_address = True
    daemon_threads = True

    def __init__(self, addr, handler, cfg, store, scenes=None, monsters=None):
        super().__init__(addr, handler)
        self.started_at = time.time()
        self.cfg = cfg
        self.store = store
        self.scenes = scenes
        self.monsters = monsters or MonsterManager(
            respawn_seconds=float((cfg or {}).get("respawn_seconds", 8.0))
        )
        self.monster_ai = bool((cfg or {}).get("monster_ai", False))
        self.scene_extras = bool((cfg or {}).get("scene_extras", False))
        self._handlers: set = set()
        self._handlers_lock = threading.Lock()
        self._stop = threading.Event()
        self._respawn_thread = threading.Thread(
            target=self._respawn_loop, daemon=True, name="respawn"
        )
        self._respawn_thread.start()

    # ---------- handler registry ----------

    def register_handler(self, handler) -> None:
        with self._handlers_lock:
            self._handlers.add(handler)

    def unregister_handler(self, handler) -> None:
        with self._handlers_lock:
            self._handlers.discard(handler)

    def scene_handlers(self, scene_id: int, exclude=None) -> list:
        with self._handlers_lock:
            return [
                h for h in self._handlers
                if h is not exclude
                and getattr(h, "role_id", None)
                and getattr(h, "scene_id", None) == scene_id
            ]

    def broadcast_scene(self, scene_id: int, cmd: int, payload: bytes) -> None:
        with self._handlers_lock:
            targets = [h for h in self._handlers if getattr(h, "scene_id", None) == scene_id]
        for handler in targets:
            try:
                handler.send(cmd, payload)
            except OSError:
                self.unregister_handler(handler)

    def broadcast_scene_except(self, scene_id: int, exclude, cmd: int, payload: bytes) -> int:
        targets = self.scene_handlers(scene_id, exclude=exclude)
        sent = 0
        for handler in targets:
            try:
                handler.send(cmd, payload)
                sent += 1
            except OSError:
                self.unregister_handler(handler)
        return sent

    def broadcast_all(self, cmd: int, payload: bytes) -> int:
        with self._handlers_lock:
            targets = [h for h in self._handlers if getattr(h, "role_id", None)]
        sent = 0
        for handler in targets:
            try:
                handler.send(cmd, payload)
                sent += 1
            except OSError:
                self.unregister_handler(handler)
        return sent

    # ---------- GM 联动 ----------

    def online_sessions(self) -> list[dict]:
        """当前已登录会话快照；Game 线程与 GM HTTP 线程共享，取锁后拷贝。"""
        with self._handlers_lock:
            handlers = [h for h in self._handlers if getattr(h, "role_id", None)]
        out: list[dict] = []
        for handler in handlers:
            role_id = int(handler.role_id)
            role = self.store.role(role_id)
            if role is None:
                continue
            scene_id = int(getattr(handler, "scene_id", 0))
            scene_name = ""
            if self.scenes is not None:
                try:
                    scene_name = self.scenes.name(scene_id)
                except Exception:
                    scene_name = ""
            peer = "%s:%s" % tuple(getattr(handler, "client_address", ("", ""))[:2])
            out.append({
                "role_id": role_id,
                "uid": int(role["uid"]),
                "role_name": str(role["name"]),
                "scene_id": scene_id,
                "scene_name": scene_name,
                "x": int(getattr(handler, "x", 0)),
                "y": int(getattr(handler, "y", 0)),
                "peer": peer,
                "connected_at": int(getattr(handler, "connected_at", 0)),
            })
        out.sort(key=lambda item: item["role_id"])
        return out

    def find_handlers_by_role(self, role_id: int) -> list[GameHandler]:
        with self._handlers_lock:
            return [
                h for h in self._handlers
                if getattr(h, "role_id", None) and int(h.role_id) == int(role_id)
            ]

    def find_handlers_by_uid(self, uid: int) -> list[GameHandler]:
        with self._handlers_lock:
            handlers = [h for h in self._handlers if getattr(h, "role_id", None)]
        out: list[GameHandler] = []
        for handler in handlers:
            role = self.store.role(int(handler.role_id))
            if role is not None and int(role["uid"]) == int(uid):
                out.append(handler)
        return out

    def _close_handler(self, handler) -> None:
        try:
            handler._hb_stop.set()
        except Exception:
            pass
        try:
            handler.request.shutdown(socket.SHUT_RDWR)
        except OSError:
            pass
        try:
            handler.request.close()
        except OSError:
            pass
        self.unregister_handler(handler)

    def kick_role(self, role_id: int, reason: str = "您已被管理员请离游戏") -> int:
        targets = self.find_handlers_by_role(role_id)
        for handler in targets:
            try:
                handler.send(
                    160,
                    activity.chat_payload(7, 0, "系统", reason, is_gm=1),
                )
            except OSError:
                pass
            self._close_handler(handler)
        return len(targets)

    def kick_uid(self, uid: int, reason: str = "该账号已被强制下线") -> int:
        targets = self.find_handlers_by_uid(uid)
        for handler in targets:
            try:
                handler.send(
                    160,
                    activity.chat_payload(7, 0, "系统", reason, is_gm=1),
                )
            except OSError:
                pass
            self._close_handler(handler)
        return len(targets)

    def broadcast_notice(
        self, text: str, sender: str = "系统公告", channel: int = 7
    ) -> int:
        return self.broadcast_all(
            160, activity.chat_payload(int(channel), 0, sender, text, is_gm=1)
        )

    def _step_monster_ai(self) -> None:
        with self._handlers_lock:
            handlers = [h for h in self._handlers if getattr(h, "role_id", None)]
        players_by_scene: dict[int, dict[int, tuple[int, int]]] = {}
        by_role: dict[int, GameHandler] = {}
        protected: set[int] = set()
        now = time.monotonic()
        for h in handlers:
            rid = int(h.role_id)
            role = self.store.role(rid)
            if role is None or int(role["hp"]) <= 0:
                continue
            # 复活保护期：仍上报坐标以保住仇恨，但不参与索敌/被反击，
            # 否则无敌 6 秒内一出手怪就判定"目标消失"而脱战回满血。
            if now < getattr(h, "invuln_until", 0.0):
                protected.add(rid)
            players_by_scene.setdefault(int(h.scene_id), {})[rid] = (int(h.x), int(h.y))
            by_role[rid] = h
        # 没有在线玩家时也要推进一次：让已加载场景的怪自己走回出生点并回满血。
        # step_ai 对空场景只做归位/回血，不索敌、不巡逻。
        events = self.monsters.step_ai(players_by_scene, self.scenes, protected)
        for ev in events:
            m = ev["monster"]
            kind = ev["kind"]
            if kind == "move":
                self.broadcast_scene(
                    m.scene_id,
                    133,
                    sprite_move_payload(
                        m.sprite_id, 2, ev["x"], ev["y"],
                        move_type=0, dir_byte=ev.get("dir", 2),
                    ),
                )
            elif kind == "heal":
                self.broadcast_scene(
                    m.scene_id, 140, hpmp_payload(m.sprite_id, 2, m.hp, 0),
                )
            elif kind == "attack":
                target = by_role.get(int(ev["role_id"]))
                if target is not None and int(target.scene_id) == int(m.scene_id):
                    try:
                        combat.apply_monster_counterattack(target, m, ev.get("dir", 2))
                    except OSError:
                        self.unregister_handler(target)

    def _respawn_loop(self) -> None:
        while not self._stop.wait(0.2):
            for monster in self.monsters.collect_respawns():
                self.broadcast_scene(
                    monster.scene_id,
                    132,
                    sprite_view_npc_payload(
                        monster.sprite_id, monster.name, monster.x, monster.y,
                        obj_id=monster.obj_id, hp=monster.hp,
                        max_hp=monster.max_hp, speed=monster.speed,
                        grade=monster.grade, can_hit=1,
                        imgs=monster.imgs if monster.imgs else None,
                    ),
                )
            if self.monster_ai:
                try:
                    self._step_monster_ai()
                except Exception:
                    log.exception("monster ai tick error")
            # 定时清理过期战斗 Buff 并下发 Cmd 141 (op=2) 移除
            buffs = getattr(self, "buffs", None)
            if buffs is not None:
                for rid, expired_buff in buffs.collect_expired():
                    pkt = multiplayer.buff_payload(2, rid, 3, expired_buff.buff_id)
                    for h in self.find_handlers_by_role(rid):
                        try:
                            h.send(141, pkt)
                            self.broadcast_scene_except(h.scene_id, h, 141, pkt)
                        except OSError:
                            self.unregister_handler(h)
            # 调试期热改 NPC 外形：npcs.json 存盘后无需走位/重登，本循环直接重推 Cmd 132
            if NPC_CONF.reload_if_changed():
                with self._handlers_lock:
                    targets = list(self._handlers)
                for handler in targets:
                    if not getattr(handler, "role_id", None):
                        continue
                    try:
                        handler.push_npcs()
                    except OSError:
                        self.unregister_handler(handler)

    def server_close(self) -> None:
        self._stop.set()
        super().server_close()
