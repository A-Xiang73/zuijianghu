# server/tools

§6.2 推荐目录下的工具入口。实现只有一份，仍在仓库根 `tools/`
（该目录同时放置 APK 反编译/打包等构建工具，避免搬动打断既有构建链）。

| 入口 | 等价命令 | 作用 |
|---|---|---|
| `smoke_client.py` | `python tools/smoke_client.py` | 无头 M0→M4 断言链 |
| `extract_scn.py` | `python tools/extract_scn.py` | 183 个 `.scn` → `server/config/scenes.json` |
| `index_assets.py` | `python tools/index_assets.py` | img/obj/pgg 白名单 → `server/config/asset_index.json` |
