#!/usr/bin/env python3
# -*- coding: utf-8 -*-
import json

d = json.load(open(r"e:\dev\game\醉江湖\work\out\live_maps_audit.json", encoding="utf-8"))
for sid, sc in sorted(d["scenes"].items()):
    print(f"=== {sid} {sc['liveName']} (local={sc['localName']}) NPC={sc['npcCount']} MON={sc['monsterTotal']} ===")
    for n in sc["npcs"]:
        print(f"  NPC id={n['id']} name={n['name']} pos=({n['x']},{n['y']}) obj={n['objId']} imgs={n['imgs']} flags={n['flags']}")
    for g in sc["monsterGroups"]:
        print(f"  MON name={g['name']} cnt={g['count']} obj={g['objId']} imgs={g['imgs']} lv={g['grade']} hp={g['maxHp']} spd={g['speed']}")
