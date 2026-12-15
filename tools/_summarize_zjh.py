# -*- coding: utf-8 -*-
import json, os, sys

O = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "work", "out", "zjh_live")

def load(n):
    return json.load(open(os.path.join(O, n), encoding="utf-8"))

d = load("shop_menu.json")
print("== shop menu ==")
for g in d["goods"]:
    p = g.get("parsed") or {}
    print(g["menuId"], g["menuName"], "resp", g.get("respCmd"), "->", p.get("menuId"),
          "goods", p.get("count"), "bag", p.get("bagType"), "left", p.get("left"),
          g.get("error") or g.get("parse_error") or "")

print("\n== detail text stats ==")
det = load("shop_goods_detail.json")
ok = [x for x in det if x.get("text")]
bad = [x for x in det if not x.get("text")]
print("details", len(det), "with text", len(ok), "no text", len(bad))
for x in ok[:8]:
    print(" -", x["menuId"], x["goodsId"], x["name"], "|", x["text"][:90].replace("\n", " / "))

print("\n== weapons ==")
w = load("weapons.json")
print("count", w["count"])
for x in w["items"][:15]:
    print(" -", x["menuId"], x["goodsId"], x["name"], "|", (x.get("text") or "")[:70])

print("\n== skills ==")
sk = load("skills.json")
print("cmd27 count", (sk.get("parsed") or {}).get("count"))
for s in sk.get("skill_add_cmd340") or []:
    print(" +", s.get("id"), s.get("name"), "lv", s.get("level"), "max", s.get("maxLevel"),
          "limit", s.get("limitLevel"), "icon", s.get("icon"), "wl", s.get("weaponLimit"))

print("\n== quests ==")
q = load("quests.json")
print(q.get("parsed"))
print("details", load("quest_details.json"))

print("\n== skill details ==")
sd = load("skill_details.json")
for x in sd[:5]:
    print(" -", x.get("skillId"), x.get("name"), "|", (x.get("text") or x.get("error") or "")[:80])
