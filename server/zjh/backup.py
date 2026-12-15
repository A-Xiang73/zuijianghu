"""§7.2-3：启动时给 SQLite 存档打时间戳快照，保证跨版本/跨里程碑可回滚.

在 Store 打开连接之前复制文件（WAL 下 -wal 可能尚未合并，这里连同
-wal / -shm 一起复制成 <name>.wal / <name>.shm，避免快照缺最近事务）。
"""

from __future__ import annotations

import logging
import os
import shutil
import time

log = logging.getLogger("zjh.backup")


def snapshot_db(db_path: str, backup_dir: str | None = None, keep: int = 20) -> str | None:
    """复制 db 到 backup_dir；返回快照路径。db 不存在或复制失败返回 None."""
    if not os.path.isfile(db_path):
        return None
    backup_dir = backup_dir or os.path.join(os.path.dirname(db_path), "backup")
    os.makedirs(backup_dir, exist_ok=True)
    stamp = time.strftime("%Y%m%d-%H%M%S")
    stem, ext = os.path.splitext(os.path.basename(db_path))
    dest = os.path.join(backup_dir, f"{stem}-{stamp}{ext}")
    try:
        shutil.copy2(db_path, dest)
        for suffix in ("-wal", "-shm"):
            src = db_path + suffix
            if os.path.isfile(src):
                shutil.copy2(src, dest + suffix)
    except OSError as exc:
        log.warning("存档快照失败：%s", exc)
        return None
    _prune(backup_dir, stem, ext, keep)
    log.info("存档快照：%s", dest)
    return dest


def _prune(backup_dir: str, stem: str, ext: str, keep: int) -> None:
    """只保留最近 keep 份快照（按文件名里的时间戳排序）."""
    try:
        names = sorted(
            n for n in os.listdir(backup_dir)
            if n.startswith(f"{stem}-") and n.endswith(ext)
        )
    except OSError:
        return
    for name in names[:-keep] if keep > 0 else names:
        try:
            os.remove(os.path.join(backup_dir, name))
            for suffix in ("-wal", "-shm"):
                extra = os.path.join(backup_dir, name + suffix)
                if os.path.isfile(extra):
                    os.remove(extra)
        except OSError:
            pass
