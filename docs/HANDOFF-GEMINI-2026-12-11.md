# 交接文档 · 给 Gemini（2026-12-11）

本文件两部分：

- **第一部分**：可直接粘进 Gemini 首轮对话框的提示词（复制 `---` 之间内容即可）。
- **第二部分**：完整上下文附录，Gemini 需要细节时按需查。

---

## 第一部分 · 首轮对话（直接复制）

```
你是《醉江湖》私服复活工程的主力工程师。仓库在 E:\dev\game\醉江湖，全程 Windows PowerShell。

【背景】
这是一款已停运的安卓 MMO（J2ME/Java 实现，APK 内无 .so）。原服 2026-12-11 官方确认永久停服，
线上采集全部结束。我们走的是「客户端零改包 + 自写 Python 服务端」路线：客户端通过 adb reverse
连到本地 server/，服务端复刻原服协议帧。

【先读这几份，别通读全仓】
1. docs/PROGRESS-REPORT-2026-12-11.md  ← 当前进度权威口径（先读这个）
2. docs/NEXT-STAGE-WORLD-AND-DEVICE.md ← 下一阶段任务定义（阶段 A 世界扩充 / 阶段 B 真机联调）
3. docs/APK-FEATURE-GAP-LIST.md        ← 客户端功能缺口清单
4. work/out/zjh_live/protocol.md       ← 原服协议（§1-§13）
5. server/config.json                  ← 端口、DB、资源目录

【硬约束】
- Python：D:\dev\evn\python\python.exe -X utf8，每次先 $env:PYTHONIOENCODING='utf-8'。
- PowerShell：不支持 &&，用 ; 或换行；不要用 bash 语法。
- 单测基线：319 passed。命令：
  & D:\dev\evn\python\python.exe -X utf8 -m pytest server\tests -q --basetemp=work\_pytest_tmp -p no:cacheprovider
  （必须带 --basetemp，否则 pytest 清理系统 temp 会 PermissionError WinError 5）
- 起服务端：cd server; & D:\dev\evn\python\python.exe -X utf8 run.py
  端口 29001 认证 / 29002 游戏 / 29080 GM（仅 127.0.0.1，admin / change_me_zjh_gm）
- 改任何 NPC/怪物/物品的图形资源前，必须落在 server/config/asset_index.json 白名单内，
  改完跑 pytest server/tests/test_static_conf.py server/tests/test_resource.py -q。
- 配置 JSON 一律用 encoding="utf-8-sig" 读（历史上有 BOM 导致启动崩）。

【禁止】
- 不要再连原服（114.66.48.151 / 39.109.109.38），已永久停服，探测纯浪费时间。
- 不要改协议帧格式（server/core/framing.py:50 是客户端硬约束）。
- 不要动用户正在玩的模拟器；当前 adb 设备是 127.0.0.1:16384 与 127.0.0.1:7555，
  开跑前问用户哪台可用，只在那台上做联调。
- 不要删 work/out/ 与 采集数据/ 下任何文件（原服数据不可再生）。
- 不要按 work/out/zjh_live/gap_report.md 派活——那是 12-05 的旧报告，已过时。

【当前真实缺口（就这样，别扩大也别缩小）】
1. 87 张空场景：183 张地形全在 scenes.json，其中 96 张有怪物/NPC，剩 87 张只有地形。
2. 533 个协议 Cmd 未实现：客户端 773 个，服务端已注册 240 个（server/game/router.py COMMANDS）。
3. 数据来源标注不全：37 条任务无 source、833 条物品无 name_source、任务 883036 正文为空。
4. 客户端空壳系统：社交/帮派/副本/PVP/牧场等，清单见 docs/APK-FEATURE-GAP-LIST.md。
5. 中后期界面一次真机回归都没跑过。

【你的第一批任务（按序做，每步单独可验收）】
T1. 87 张空场景配内容：按 work/out/zjh_live/world_level_bands.json 的等级段配怪物模板与 NPC，
    只引用白名单 obj_id；验收 = scenes 覆盖率从 96/183 提升，且两个资源测试 0 报错。
T2. 数据标注体系：给 37 条任务补 source、833 条物品补 name_source（live / live_stats_derived_name /
    derived / authored 四档），补 883036 正文；验收 = 扫描脚本输出 0 条缺失，319 单测不降。
T3. 协议分批实现：先做社交（Cmd 46-52、160）与邮件仓库（209-215、436、78-81），
    每批配单测；验收 = pytest -k social / -k mail 全绿 + 真机可点。

【交付要求】
- 每轮只交一个可验证的集合，说明改了哪些文件（用 文件路径:行号 引用）、跑过什么命令、结果如何。
- 不允许编造命令输出；没跑的写「未执行」并给出下一条可复现命令。
- 单测只增不减，319 是下限。
```

---

## 第二部分 · 上下文附录

### 1. 项目一句话

已停运的安卓 MMO《醉江湖》（包内 J2ME Java 实现、无 native 库），目标是用自写 Python 服务端
代替原服，让原版 APK 零改包连本地服，最终做成可单机运行的完整版本。

### 2. 停服时间线

| 时间 | 事件 |
|---|---|
| 2026-12-05 23:30 | 最后一次成功采集落盘 |
| 2026-12-08 20:50 | 服务端配置最后一次更新（任务/怪物/NPC/场景） |
| 2026-12-11 10:58 | 探活：Cmd 277 登录帧被 `10054 RST` |
| 2026-12-11 11:01 | 复测四个入口：TCP 能连、应用层零回包；2888 banner 消失 |
| 2026-12-11 | **用户收到官方停服通知，确认永久停服** |

采集侧守护 `work/_wait_server.py`（曾 PID 34148）已停止，不再等待复服。

### 3. 代码地图

| 层 | 路径 | 规模 / 说明 |
|---|---|---|
| 启动 | `server/run.py` | 认证服 + 游戏服双线程；配置 `server/config.json` |
| 帧格式 | `server/core/framing.py:50` | `0x2425 + u16(len+2) + 0xFD + serverId + u16(cmd)` |
| 分发 | `server/game/router.py` | `COMMANDS` 字典，240 个 Cmd / 228 个 handler |
| 业务 | `server/game/handlers/*.py` | 登录/移动/战斗/任务/背包/商城/聊天/宠物… |
| 静态数据 | `server/config/*.json` | 见下表 |
| 旧库 | `server/zjh/*.py` | 早期单文件实现（world/quests/shop…），部分仍被引用 |
| 工具 | `tools/*.py`（204 个） | 采集 / 解析 / 构建 / 刷怪 / 冒烟（`tools/smoke_client.py`） |
| 测试 | `server/tests/` | 50 文件 / 8,799 行 / 319 用例 |

代码总量：71 个模块 / 19,999 行（不含测试）。

### 4. 配置条目（实测）

| 文件 | 条目 |
|---|---|
| `items.json` | 833（type0 装备 658 / type2 97 / type4 59 / type1 19）；594 条带 `source`：`live_equip` 264 + `live_stats_derived_name` 330 |
| `quests.json` | 243（16 键结构；242 条有完整文案；source：live 2 / live_quest_names 7 / live_npc_menu 41 / derived_main 92 / derived_side 64 / 无标注 37） |
| `scenes.json` | 183 张地形 + 312 条传送边；96 张有内容，87 张空 |
| `monsters.json` | 285 个模板（4 基础 + 281 扩展），铺在 92 张图 |
| `npcs.json` | 6 个模板，铺在 92 张图 |
| `skills.json` | `by_job` 6×7；`by_job_live` 6×9=54 招 × 9 级；9 招 `live`、45 招 `derived` |
| `shop.json` | 11 菜单 / 379 商品 |
| `asset_index.json` | img 6,544 / obj 1,824（资源白名单，`asset_strict: true`） |

### 5. 采集存量

- 原始产物：`work/out/zjh_live/`，192 文件 / 11.34 MiB。
- 归档索引：`采集数据/`，15 个分类 / 207 条，索引 `采集数据/索引.csv`。
- 关键产物：`role_profiles.csv`(215) / `role_equipment.csv`(3286) / `equip_table.csv`(594) /
  `skill_levels.csv`(81) / `shop_goods_detail.json`(379) / `gap_report.md`（**12-05 旧口径，勿用**）。

### 6. 已证伪结论（不要重做）

| 结论 | 证据 |
|---|---|
| 4–8 档原厂装备名不可得 | 103 角色 / 1,566 件装备 / 254 个 id 该段 0 命中；DEX 字符串 0 命中 |
| 610 个角色 id 是幽灵 | 任何时段都回 10 字节 `status=0` |
| 跨门派技能查不到 | 非本门派技能 `cmd129` 一律回 1 字节 `00` |
| 商城 menuId=5 拿不到 | 原服超时；单机无价值，已放弃 |
| 技能 9 级封顶 | `lv10/lv20` 回 1 字节 `00` |
| 客户端不是 native | APK 内无 `.so`，纯 Java/J2ME，改包成本高于重写服务端 |

### 7. 已知陷阱

1. **pytest 临时目录**：默认 basetemp 在 `C:\Users\郭\AppData\Local\Temp\pytest-of-郭`，
   清理时 `PermissionError WinError 5` —— 必须 `--basetemp=work\_pytest_tmp`。
2. **PowerShell 管道取相对路径**：`Get-ChildItem | Get-Content` 会因相对路径报错，
   用 `$_.FullName` 或 `-LiteralPath`。
3. **配置 BOM**：`utf-8-sig` 读取，否则启动即崩（12-03 踩过）。
4. **未注册 Cmd**：不报错，只记 hex 后忽略 —— 排查「点了没反应」先看
   `server/logs/*.log` 里的 `unhandled cmd=`。
5. **adb reverse 会丢**：每次重启服务端都要重做
   `adb -s <serial> reverse tcp:29001 tcp:29001` 与 `tcp:29002 tcp:29002`。
6. **资源白名单**：新增 NPC/怪物 `obj_id` 不在 `asset_index.json` 内会被 `asset_check.verify()` 拦，
   测试直接红。
7. **服务端单实例**：29001/29002 被占时新进程起不来但也不明显报错，先
   `Get-NetTCPConnection -LocalPort 29001,29002,29080 -State Listen`。
8. **多开模拟器**：当前 adb 有 `127.0.0.1:16384` 与 `127.0.0.1:7555` 两台，
   先问用户哪台可用，别猜。

### 8. 当前运行态（交给 Gemini 时）

| 项 | 状态 |
|---|---|
| 服务端进程 | PID 50644（12-06 17:32 启动），占 29001/29002/29080 |
| 计划任务 | `ZJH-Server` Running |
| 刷怪脚本 | 已停（原 55924/48440 不在），需要时 `python tools/_farm_v6.py 3000 1008 22` |
| 单测 | 319 passed / 39.62s |
| 采集守护 | 已停 |

### 9. 验收标准（每个任务都按这个判）

- 代码能编译/导入：`python -c "import server.game.router"` 不报错。
- 单测不降：319 起，只增不减。
- 资源测试必绿：`test_static_conf.py` + `test_resource.py`。
- 真机路径可点：对应界面点开不卡转圈、不闪退、日志无 `unhandled cmd=`。
- 交付说明含：改了哪些文件（`路径:行号`）、跑了什么命令、真实输出、未做的部分。

### 10. 相关文档

| 文档 | 用途 |
|---|---|
| `docs/PROGRESS-REPORT-2026-12-11.md` | 当前进度权威口径 |
| `docs/PROGRESS.md` | 47 轮开发史（2026-11-29 起） |
| `docs/PLAN-2026-12-05.md` | 总方案与阶段划分 |
| `docs/NEXT-STAGE-WORLD-AND-DEVICE.md` | 阶段 A / 阶段 B 任务定义 |
| `docs/APK-FEATURE-GAP-LIST.md` | 客户端功能缺口（773 Cmd 对照） |
| `work/out/zjh_live/protocol.md` | 原服协议 §1–§13 |
| `docs/PLAN-ANTIGRAVITY.md` | stateIndex 语义、服务端状态字段 |
