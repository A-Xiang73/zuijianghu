"""静态配置加载（PLAN §6.1）。

场景 / NPC / 怪物 / 技能 / 物品 / 任务都放在 `server/config/*.json`，
进程启动时首次访问即全量读入并缓存；改配置后需重启服务端。
可用环境变量 `ZJH_CONFIG_DIR` 指向另一份配置目录（测试/多开用）。
"""

from __future__ import annotations

import json
import os
from pathlib import Path

DEFAULT_DIR = Path(__file__).resolve().parent.parent / "config"
CONFIG_DIR = Path(os.environ.get("ZJH_CONFIG_DIR") or DEFAULT_DIR)

_cache: dict[str, object] = {}


def load(name: str):
    """读取并缓存 `server/config/<name>`。文件缺失/JSON 损坏直接抛错（fail-closed）。"""
    key = str(name)
    if key not in _cache:
        path = CONFIG_DIR / key
        with open(path, encoding="utf-8") as fh:
            _cache[key] = json.load(fh)
    return _cache[key]


def reload() -> None:
    _cache.clear()
