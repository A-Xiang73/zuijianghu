#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""端到端协议编解码校验：验证本地 1001~1004 的 Cmd 132 输出与原服实测 JSON 100% 一致。"""
import json
import os
import sys

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE, "server"))
sys.path.insert(0, os.path.join(BASE, "tools"))

from zjh.npc_conf import CONF as NPC_CONF
from game.world.models import MonsterManager, sprite_view_npc_payload
from _crawl_live_maps import parse_cmd132


def main() -> int:
    live = json.load(open(os.path.join(BASE, "work", "out", "live_maps_audit.json"), encoding="utf-8"))
    mm = MonsterManager()

    for sid in (1001, 1002, 1003, 1004):
        lsc = live["scenes"][str(sid)]
        loc_npcs = NPC_CONF.for_scene(sid)
        assert loc_npcs is not None and len(loc_npcs) == len(lsc["npcs"]), (
            f"{sid} npc count {len(loc_npcs or [])} != {len(lsc['npcs'])}"
        )
        for idx, ((x, y, name, obj_id, grade, _), ln) in enumerate(zip(loc_npcs, lsc["npcs"])):
            imgs = NPC_CONF.imgs_for(sid, name)
            pkt = sprite_view_npc_payload(
                900000 + idx, name, x, y, obj_id=obj_id, grade=grade, can_hit=0, flag=[5], imgs=imgs
            )
            dec = parse_cmd132(pkt)
            assert dec["name"] == ln["name"], f"{sid} npc name {dec['name']} != {ln['name']}"
            assert dec["objId"] == ln["objId"], f"{sid} npc objId {dec['objId']} != {ln['objId']}"
            assert dec["imgs"] == ln["imgs"], f"{sid} npc {name} imgs {dec['imgs']} != {ln['imgs']}"

        mons = mm.ensure_scene(sid, 450, 450)
        assert len(mons) == len(lsc["monsters"]), f"{sid} mon count {len(mons)} != {len(lsc['monsters'])}"
        for m, lm in zip(mons, lsc["monsters"]):
            pkt = sprite_view_npc_payload(
                m.sprite_id, m.name, m.x, m.y,
                obj_id=m.obj_id, hp=m.hp, max_hp=m.max_hp,
                speed=m.speed, grade=m.grade, can_hit=1,
                imgs=m.imgs if m.imgs else None,
            )
            dec = parse_cmd132(pkt)
            assert dec["name"] == lm["name"], f"{sid} mon name"
            assert dec["objId"] == lm["objId"], f"{sid} mon objId"
            assert dec["imgs"] == lm["imgs"], f"{sid} mon {m.name} imgs {dec['imgs']} != {lm['imgs']}"
            assert dec["grade"] == lm["grade"] and dec["maxHp"] == lm["maxHp"]

        print(
            f"[PASS] scene {sid} ({lsc['liveName']}): "
            f"NPC={len(loc_npcs)} (exact name/objId/imgs), "
            f"MON={len(mons)} ({len(lsc['monsterGroups'])} kinds, exact count/objId/imgs/lv/hp)"
        )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
