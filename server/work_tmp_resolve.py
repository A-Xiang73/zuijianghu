import sys, json, os
sys.path.insert(0, ".")
from game.world.scene_manager import SceneIndex
cfg = json.load(open("config.json", encoding="utf-8"))
si = SceneIndex(os.path.join(os.getcwd(), cfg["scn_dir"]), cfg.get("scene_names"), os.path.join(os.getcwd(), cfg["scenes_json"]))
for sid, aid in ((1002,0),(1002,8),(1003,0),(1004,0),(1004,2),(1005,0),(1001,0)):
    print(sid, aid, "->", si.resolve(sid, aid))
