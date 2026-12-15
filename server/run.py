"""启动认证服与游戏服.

用法：
    python server/run.py
    python server/run.py --game-host 192.168.1.3:29002
"""

from __future__ import annotations

import argparse
import json
import logging
import os
import sys
import threading

from zjh import asset_check, backup, static_conf
from auth.server import AuthHandler, AuthServer
from game.server import GameHandler, GameServer
from game.world.scene_manager import SceneIndex
from core.db import Store

BASE = os.path.dirname(os.path.abspath(__file__))


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--config", default=os.path.join(BASE, "config.json"))
    parser.add_argument("--game-host", default=None, help="回给客户端的游戏服地址 host:port")
    args = parser.parse_args()

    # 配置可能被 Windows 编辑器存成带 BOM 的 UTF-8，utf-8-sig 对无 BOM 文件同样兼容。
    with open(args.config, encoding="utf-8-sig") as f:
        cfg = json.load(f)
    if args.game_host:
        cfg["game_host"] = args.game_host

    os.makedirs(os.path.join(BASE, "logs"), exist_ok=True)
    os.makedirs(os.path.join(BASE, "data"), exist_ok=True)
    logging.basicConfig(
        level=logging.INFO,
        format="%(asctime)s %(levelname)s %(name)s %(message)s",
        handlers=[
            logging.StreamHandler(sys.stdout),
            logging.FileHandler(os.path.join(BASE, "logs", "server.log"), encoding="utf-8"),
        ],
    )

    # §6.1：静态配置启动时全量入内存；坏文件在这里就抛异常，不带病开端口。
    static_tables = ("monsters.json", "items.json", "skills.json", "quests.json")
    for name in static_tables:
        static_conf.load(name)
    logging.getLogger("zjh.static").info(
        "静态配置加载：%d 张表（%s）", len(static_tables), ", ".join(static_tables))

    # §7.1 风险 6：先验资源白名单，再开端口。下发不存在的 ID 会让客户端卡在「读取中」。
    problems = asset_check.verify(cfg)
    if problems:
        for msg in problems:
            logging.getLogger("zjh.assets").error("%s", msg)
        if asset_check.strict_mode(cfg):
            raise SystemExit(
                f"资源白名单校验失败（{len(problems)} 项）；确需跳过请设 asset_strict=false"
            )
    else:
        logging.getLogger("zjh.assets").info("资源白名单校验通过")

    db_path = os.path.join(BASE, cfg.get("db", "data/zjh.db"))
    # §7.2-3：开库前先打快照，坏档/改坏配置都能一键退回
    backup.snapshot_db(
        db_path,
        os.path.join(BASE, cfg.get("backup_dir", "data/backup")),
        int(cfg.get("backup_keep", 20)),
    )
    store = Store(db_path)
    scn_dir = cfg.get("scn_dir")
    scenes_json = cfg.get("scenes_json")
    scenes = SceneIndex(
        os.path.join(BASE, scn_dir) if scn_dir else None,
        cfg.get("scene_names"),
        os.path.join(BASE, scenes_json) if scenes_json else None,
    )

    auth = AuthServer((cfg.get("bind", "0.0.0.0"), int(cfg["auth_port"])), AuthHandler, cfg, store)
    game = GameServer(
        (cfg.get("bind", "0.0.0.0"), int(cfg["game_port"])),
        GameHandler,
        cfg,
        store,
        scenes,
    )

    threading.Thread(target=auth.serve_forever, daemon=True, name="auth").start()
    threading.Thread(target=game.serve_forever, daemon=True, name="game").start()
    logging.getLogger("zjh").info(
        "auth :%s  game :%s  advertise=%s", cfg["auth_port"], cfg["game_port"], cfg["game_host"]
    )

    # §1.1：gm.enabled=true 时同进程挂载 GM 后台；无该配置块时行为与旧版一致。
    gm = None
    gm_cfg = cfg.get("gm") or {}
    gm_bind = None
    if gm_cfg.get("enabled"):
        from gm.auth import GMAuth
        from gm.server import GMServer, resolve_bind
        from gm.service import GMService

        gm_service = GMService(cfg, store, auth=GMAuth(cfg), game=game, scenes=scenes)
        gm = GMServer(resolve_bind(cfg), gm_service)
        gm_bind = gm.server_address
        gm.start_background()
        logging.getLogger("zjh.gm").info(
            "GM 后台：http://%s:%s/（在线联动已启用）", gm_bind[0], gm_bind[1]
        )

    try:
        threading.Event().wait()
    except KeyboardInterrupt:
        if gm is not None:
            gm.shutdown()
            gm.server_close()
        auth.shutdown()
        game.shutdown()
        store.close()


if __name__ == "__main__":
    main()
