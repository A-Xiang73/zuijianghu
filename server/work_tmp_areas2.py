import sys, json, os
sys.path.insert(0, ".")
from game.world.scene_manager import SceneIndex
cfg = json.load(open("config.json", encoding="utf-8"))
si = SceneIndex(os.path.join(os.getcwd(), cfg["scn_dir"]), cfg.get("scene_names"), os.path.join(os.getcwd(), cfg["scenes_json"]))
import glob
ids = sorted(int(os.path.basename(p)[:-4]) for p in glob.glob(os.path.join(cfg["scn_dir"], "*.scn")))
for sid in ids:
    a = si.areas(sid)
    if not a: continue
    print(sid, si.name(sid), [(k, v["target"], v["target_area"], v["center"], v.get("name")) for k,v in sorted(a.items())])
