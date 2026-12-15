import json
m=json.load(open("config/monsters.json",encoding="utf-8"))
for i,t in enumerate(m["templates"]):
    print("T%-2d %-6s %s" % (i, t["obj_id"], t["name"]))
for i,t in enumerate(m["extra_templates"]):
    print("E%-2d %-6s %s" % (i, t["obj_id"], t["name"]))
