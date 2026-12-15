import json, collections
m=json.load(open("config/monsters.json",encoding="utf-8"))
allt=m["templates"]+m["extra_templates"]
by_obj=collections.defaultdict(list)
for t in allt: by_obj[t["obj_id"]].append(t["name"])
print("total templates", len(allt), "unique obj", len(by_obj))
print("dup obj:", {k:v for k,v in by_obj.items() if len(v)>1})
