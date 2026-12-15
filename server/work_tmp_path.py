import time, sys, json, os
sys.path.insert(0, ".")
from game.world.scene_manager import SceneIndex
cfg = json.load(open("config.json", encoding="utf-8"))
si = SceneIndex(os.path.join(os.getcwd(), cfg["scn_dir"]), cfg.get("scene_names"), os.path.join(os.getcwd(), cfg["scenes_json"]))
for sid in (1001, 1002, 1003):
    t=time.time()
    p = si.find_path(sid, 450, 450, 320, 320)
    print(sid, "pts", len(p), "%.3fs"%(time.time()-t), p[:2], p[-2:])
