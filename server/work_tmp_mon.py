import json
m=json.load(open("config/monsters.json",encoding="utf-8"))
print("keys", list(m))
for k in ("spawn_offsets","scene_spawns","scene_templates","extra_templates","templates"):
    v=m.get(k)
    print("--",k, type(v), len(v) if v is not None else None)
print(json.dumps(m["templates"], ensure_ascii=False)[:800])
print("extra sample", json.dumps(m["extra_templates"][:2], ensure_ascii=False)[:500])
print("st sample", list(m["scene_templates"].items())[:3])
