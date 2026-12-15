"""§6.2 入口转发：img/obj/pgg → asset_index.json，实现位于仓库根 `tools/index_assets.py`。"""

import os
import runpy
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
TARGET = os.path.join(ROOT, "tools", "index_assets.py")

if __name__ == "__main__":
    sys.argv[0] = TARGET
    runpy.run_path(TARGET, run_name="__main__")
