import sys, json, os
sys.path.insert(0, ".")
from game.world.scene_manager import SceneIndex
cfg = json.load(open("config.json", encoding="utf-8"))
si = SceneIndex(os.path.join(os.getcwd(), cfg["scn_dir"]), cfg.get("scene_names"), os.path.join(os.getcwd(), cfg["scenes_json"]))
for sid in (1001, 1002):
    print("==", sid, si.name(sid))
    for aid, a in sorted(si.areas(sid).items()):
        print("  area", aid, "target", a["target"], "ta", a["target_area"], "center", a["center"], "name", a.get("name"))
