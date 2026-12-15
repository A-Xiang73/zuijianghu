import json
m=json.load(open("config/monsters.json",encoding="utf-8"))
for k,v in m["scene_templates"].items():
    print(k, v)
