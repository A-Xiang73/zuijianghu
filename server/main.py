"""§6.2 统一启动入口：加载配置、初始化 SQLite、拉起 Auth(:29001) + Game(:29002)。

实现沿用 server/run.py（保持既有 --config/--game-host 参数不变）。
"""

from __future__ import annotations

import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from run import main  # noqa: E402

if __name__ == "__main__":
    main()
