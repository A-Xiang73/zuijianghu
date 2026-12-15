"""独立启动 GM 后台（离线模式，不监听游戏端口）。

用法：
    python server/gm/run_gm.py
    python server/gm/run_gm.py --config server/config.json --port 29080

离线模式只挂 SQLite 与 config/，在线操作类接口自动降级为
`online_available: false`；写库、配置热更、备份、审计照常可用。
"""

from __future__ import annotations

import argparse
import json
import logging
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
SERVER = os.path.dirname(HERE)
if SERVER not in sys.path:
    sys.path.insert(0, SERVER)

from core.db import Store  # noqa: E402
from game.world.scene_manager import SceneIndex  # noqa: E402
from gm.auth import GMAuth  # noqa: E402
from gm.server import GMServer, resolve_bind  # noqa: E402
from gm.service import GMService  # noqa: E402
from zjh import static_conf  # noqa: E402


def main() -> None:
    parser = argparse.ArgumentParser(description="醉江湖 GM 后台（离线模式）")
    parser.add_argument(
        "--config", default=os.path.join(SERVER, "config.json")
    )
    parser.add_argument("--bind", default=None)
    parser.add_argument("--port", type=int, default=None)
    args = parser.parse_args()

    with open(args.config, encoding="utf-8-sig") as fh:
        cfg = json.load(fh)

    os.makedirs(os.path.join(SERVER, "logs"), exist_ok=True)
    os.makedirs(os.path.join(SERVER, "data"), exist_ok=True)
    logging.basicConfig(
        level=logging.INFO,
        format="%(asctime)s %(levelname)s %(name)s %(message)s",
        handlers=[
            logging.StreamHandler(sys.stdout),
            logging.FileHandler(
                os.path.join(SERVER, "logs", "server.log"), encoding="utf-8"
            ),
        ],
    )

    # 离线模式不因单张配置损坏而拒绝启动：读不到只记警告，GM 仍可修文件。
    for name in ("monsters.json", "items.json", "skills.json", "quests.json", "npcs.json"):
        try:
            static_conf.load(name)
        except (OSError, ValueError) as exc:
            logging.getLogger("zjh.gm").warning("静态配置未加载 %s：%s", name, exc)

    db_path = os.path.join(SERVER, cfg.get("db", "data/zjh.db"))
    os.makedirs(os.path.dirname(db_path), exist_ok=True)
    store = Store(db_path)

    scn_dir = cfg.get("scn_dir")
    scenes_json = cfg.get("scenes_json")
    scenes = SceneIndex(
        os.path.join(SERVER, scn_dir) if scn_dir else None,
        cfg.get("scene_names"),
        os.path.join(SERVER, scenes_json) if scenes_json else None,
    )

    address = resolve_bind(cfg)
    if args.bind:
        address = (args.bind, address[1])
    if args.port:
        address = (address[0], int(args.port))

    service = GMService(cfg, store, auth=GMAuth(cfg), game=None, scenes=scenes)
    server = GMServer(address, service)
    logging.getLogger("zjh.gm").info(
        "GM 后台（离线）：http://%s:%s/", address[0], address[1]
    )
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()
        store.close()


if __name__ == "__main__":
    main()
