# PLAN-ANTIGRAVITY 任务台账

目标：完成 `docs/PLAN-ANTIGRAVITY.md` 全部任务。验收口径以该文档 **§7.3 总验收清单** 为准，
§3 各里程碑的「需实现命令清单」为最低实现范围，§4.3 / §5 / §6 为交付形态要求。

状态标记：`✓` 已实现且已验证；`△` 已实现未验证；`✗` 未实现。

## A. §7.3 总验收清单

| # | 要求 | 状态 | 证据 / 缺口 |
|---|---|---|---|
| A1 | `extract_scn.py` 解析全部 183 个 `.scn` 并生成连通图 | ✓ | `tools/extract_scn.py` 183/183 成功（182 零残留，2001 特例已标记）；`server/config/scenes.json` 183 场景 / 312 边；`test_scn_extract.py` 5 项 |
| A2 | `index_assets.py` 生成 img/obj/pgg 白名单 | ✓ | img 6544 / obj 1824 / pgg 7，失败 899 项全量入 `errors`；`server/config/asset_index.json`；`test_asset_index.py` 5 项 |
| A3 | M0 认证闭环（99/32/34/2/39/1/23、错误密码） | ✓ | 真机第 1-31 轮 + `pytest` 认证用例；第 40 轮补服务端密码校验，错误密码回 `resultCode=0` + `账号或密码错误`（`test_auth.py` 3 项 + smoke 第 6 步） |
| A4 | M1 选服切服（含停留 >50s 重登） | ✓ | 01:39:50 停角色列表 → 01:41:11 重发 `6` 进服成功（81 s，`server/logs/server.log:1577-1583`） |
| A5 | M2 角色列表（277/20/22/217 无异常） | ✓ | 真机 + `test_game_flow` |
| A6 | M3 建角进场景（18/16/6→7/609/2/27/33/32/10、移动、NPC、39、45 传送） | ✓ | 1001 落地/移动/NPC/39 已验；`45` 跨图真机 3 连成功（45→10 均 <200 ms），根因与修复见 `PROGRESS.md` 第 35 轮 |
| A7 | M4 玩法闭环（136/140/109/139/68、24 穿脱、131、38 丢弃、120/121/122/42/123、存档还原） | ✓ | 攻击/掉落/背包/任务链真机已验；**73 / 38 / 124 第 37-38 轮真机打通**（日志见 `PROGRESS.md`）；24、121 协议级（单测 + smoke）——24 客户端无入口（`packMenu` 死代码、`sendChangeOutFit` 0 调用点），121 无独立 UI 断言点；131 由 smoke 实测 hp 60→110；真机满血时发 131 服务端按设计 no-op（`game_server.py:484-500`），非丢包 |
| A8 | 离线发行验证（DEX 补丁版、断外网冷启动 <3s、无外连） | ✓ | `dist/zjh-2.1-offline.apk`（60,353,608 B，SHA256 `BFBC68…309B`，`CN=zjh-offline`）；断外网冷启动 **303/307/231 ms**；M0–M4 实测（登录/选服/建角/1001/移动/战斗升级/背包）；进程唯一 TCP 为 `127.0.0.1→127.0.0.1:29002`。详见 `PROGRESS.md` 第 39 轮 |

## B. §3 里程碑命令清单逐项

### M0（认证服）
`99`✓ `1/-1`✓ `23`✓ `32/-32`✓ `34/-34`✓ `2/-2`✓ `39/-39`✓ `22/-22`✓ `13/-13`✓
错误密码 ✓（`resultCode=0` + `账号或密码错误`，`store.verify` + `test_auth.py`）（`server/zjh/auth_server.py`）

### M1（选服）
服务器列表结构 ✓（`role.py` / `auth_server.py`），`relink` 真机 ✓；>50s 幂等重登 ✓（81 s 后重发 `6` 进服成功）。

### M2（角色）
`277`✓ `20`✓ `18`✓ `16`✓ `22`✓ `1`✓ `217`✓（`server/zjh/game_server.py`）

### M3（进场景）
`6→7`✓ `609`✓ `2`✓ `27`✓ `33`✓ `28/29/30/31/44`✓ `125`✓ `32`✓ `10`✓ `133`✓ `132`✓ `39`✓ `45`✓（真机 3 连跨图，服务端 `11→12` 资源回包修复后）

### M4（玩法）
| Cmd | 名称 | 状态 |
|---|---|---|
| 143/136/137/140/109/139/40 | 战斗与掉落 | ✓ |
| 28/29/30/31/44/68/131 | 背包与药品 | ✓ |
| **24** | `CHANGE_OUTFIT_MESSAGE` 穿脱装备 | ✓ 单测 + smoke；客户端无可达入口（`GameScreen.java:946` packMenu 死代码，`GameWorld.java:13926` 0 调用点） |
| **38** | `REMOVE_GOODS_MESSAGE` 丢弃物品 | ✓ 真机（第 38 轮：背包双击→丢弃→确认，`cmd=38 len=10 03e9...0100`） |
| 120/121/122/42/123/125 | 任务主链 | ✓ |
| **73** | `NPC_FUNCTION_TALK_MESSAGE` NPC 闲聊 | ✓ 真机（第 37 轮：NPC 功能菜单 fid=7「交谈」→ `cmd=73` → 谈话面板） |
| **124** | `REMOVE_QUEST_MESSAGE` 放弃任务 | ✓ 真机（第 38 轮：功能→任务明细→放弃任务→确认，`cmd=124 000186a14f`） |
| 207/625/734/885/23/11 | 忽略类 / 已回包 | ✓（885 有 manifest，其余 on_ignore） |

## C. §6 交付形态差距

| 项 | 要求 | 现状 |
|---|---|---|
| 目录 | `server/{core,auth,game,tools}` 分层 | ✓ 已分层；`zjh/*` 仅业务配置/常量模块保留，其余为转发层（第 46 轮） |
| `config/scenes.json` | 183 场景连通图 | ✓ 已生成并接入服务端 |
| `config/monsters.json` / `items.json` / `skills.json` / `quests.json` | 静态配置 | ✓ 四表已外置并在启动时全量加载（第 43 轮） |
| `tools/smoke_client.py` | 无头 M0→M4 断言脚本 | ✓ 33 步全绿（第 40 轮补错误密码 / `2` 注册 / `22` 快登；第 41 轮补 `23` 回执 / roleCount），约 1 s，已入 pytest |
| `data/save.db` | SQLite 存档 | 现为 `server/data/zjh.db`（等价） |

## D. §4.3 离线发行（DEX 补丁）

| # | 补丁点 | 状态 |
|---|---|---|
| D1 | `ConnectionConstants`：`DNS_4_NET` / `DNS_4_WAP` → `127.0.0.1:29001` | ✓ base + 热更 dex 双改（热更 dex 自带同名类，被 child-first `GameLoader` 覆盖） |
| D2 | `OnlineUpdate.prepare` → 自包含离线加载（assets 释放 + `GameLoader`，不联网/不校验签名） | ✓ 新增 `OnlineUpdate.offlineDex` |
| D3 | `LoginNotices.refresh` → `return-void`；充值外链禁用 | ✓ 另加 16 条主机名 → `127.0.0.1`（D1b） |
| D4 | 重签 APK 输出 `dist/`，断外网冷启动 <3s、无外连 | ✓ 冷启动 303/307/231 ms；M0–M4 + 无外连实测 |

工具现状：`tools/bin/jadx/lib/jadx-1.5.1-all.jar` 内含 `com.android.tools.smali`
（baksmali / smali 主类），无需另装；`tools/repack_apk.py` 支持 `--add NAME FILE` 追加 assets 条目。
构建链见 `PROGRESS.md` 第 39 轮。

## E. 执行顺序（已完成）

1. ✓ M4 缺口：`24` 穿脱、`38` 丢弃、`73` 闲聊、`124` 放弃任务 + 单测。
2. ✓ `tools/extract_scn.py` → `server/config/scenes.json`（183 个），pytest 断言。
3. ✓ `tools/index_assets.py` → `server/config/asset_index.json`（img/obj/pgg 白名单）。
4. ✓ `tools/smoke_client.py`：无头 M0→M4 断言链（第 41 轮扩到 33 步）。
5. ✓ §4.3 DEX 补丁 + `dist/zjh-2.1-offline.apk` + 断网冷启动实测（第 39 轮）。
6. ✓ 全量回归：`pytest` 84 passed + `smoke_client` 33 steps + 真机 M4 闭环。

## F. 第 40 轮终审补证

| 项 | 结论 | 证据 |
|---|---|---|
| 错误密码 | ✓ 服务端校验落地 | `server/zjh/store.py` 新增 `verify()`；`auth_server.py` 对已存在账号密码不符回 `resultCode=0` + `账号或密码错误`（登录 `0xFF` / 快登 `0xEA`），注册重名回 `0` 或换名；`server/tests/test_auth.py` 3 项 |
| `2` 注册 / `22` 快登 | ✓ 无头断言补齐 | `tools/smoke_client.py` 第 7 步（`2` 新号 uid）、第 8 步（`22` uid/host/roleId） |
| M4 重启还原 | ✓ 真实重启实测 | 06:10 停 PID 7600 → 新 PID 10912；uid=8 重登 `20` 得 role id=6 grade=4，与库内 `exp=1280/hp=160/(250,450)/money=1640` 完全一致；重启前快照 `work/backup/zjh_20261130_r40_before_restart.db` |
| §7.3 原文 | ✓ 已勾选 | `PLAN-ANTIGRAVITY.md:636-642` 全部 `[x]`（文件无 BOM，未改编码） |

## G. 第 41 轮复核补证

| 项 | 结论 | 证据 |
|---|---|---|
| `23` 平台回执 | ✓ §2.3 要求回 `23 + string("")` | `server/zjh/auth_server.py:148`；`test_platform_receipt_and_role_count` |
| 服务器列表 `roleCount` | ✓ 传真实角色数（原先恒 0） | 登录 / `2` / `39` 三处 `len(store.roles(uid))`；无角色 0、建角后 1 |
| 服务名 | ✓ 默认 `本地一区·醉江湖`，可配置 | `server/config.json` 新增 `server_name`；`_server_list_payload` 第 4 参数 |
| `2` 重名 | ✓ `code=4 + 账号已存在 + 推荐名` | 与 §3 M0 字段布局一致；`test_auth` 断言 |
| 资产完整性 | ✓ 新增 5 项断言 | `server/tests/test_asset_integrity.py`（BODY_OBJ / MONSTER_OBJ_IDS / 发型脸型 / npcs / 物品 icon → `asset_index.json`） |
| 回归 | ✓ | `pytest` 77 passed / `smoke_client` 33 steps / `work/live_check_r41.py` LIVE OK |

## H. 第 42 轮：§7.1 风险 6 + 心跳 + 快照落地

| 项 | 结论 | 证据 |
|---|---|---|
| 校验器 | ✓ 新增 `server/zjh/asset_check.py` | 校验 BODY_OBJ / MONSTER_OBJ_IDS / 发型脸型 img / npcs.json obj / 物品 icon / scenes.json ↔ `.scn` / 传送门目标 |
| 接入启动 | ✓ `server/run.py` 开端口前调用 | 日志 `zjh.assets 资源白名单校验通过`（PID 6248） |
| fail-closed | ✓ 默认拒绝启动 | `work/check_strict_fail.py`：坏索引 → `exit = 1` + `资源白名单校验失败（1 项）`；`asset_strict=false` 可关 |
| 图标常量 | ✓ 显式化 | `server/zjh/inventory.py` `DEFAULT_ICONS = (1001,)` |
| 心跳保活（§2.3-5） | ✓ `cmd 1` 每 25 s | `game_server.py` `start_heartbeat()`；`test_heartbeat.py` 1 项；`work/live_heartbeat.py` 实测 `cmd=1 payload=b'\x00' after 25.0s` → `LIVE HEARTBEAT OK` |
| 存档快照（§7.2-3） | ✓ 启动前复制 db + `-wal` + `-shm`，保留 20 份 | `server/zjh/backup.py`；`test_backup.py` 3 项；`server/data/backup/zjh-20261130-063709.db`（36,864 B） |
| 未知指令 | ✓ 只记日志不崩 | `game_server.py:207-210`（未注册 cmd → `log.info` → return） |
| 回归 | ✓ | `pytest` 84 passed（+3 校验器 +1 心跳 +3 快照）/ `smoke_client` 33 steps |

## I. 第 43 轮：§6.1 静态配置外置

| 项 | 结论 | 证据 |
|---|---|---|
| 怪物模板 | ✓ JSON 化 | `server/config/monsters.json`（4 模板 + spawn_offsets + respawn_seconds）；`world.py` 生成循环全取模板 |
| 物品表 | ✓ JSON 化 | `server/config/items.json`；`inventory.item_from_config()`；`DEFAULT_ICONS` 反推 |
| 技能 / 快捷栏 | ✓ JSON 化 | `server/config/skills.json`；`role.skill_payload()` / `keymap_payload()` 数值取自配置且字节不变 |
| 任务 | ✓ JSON 化 | `server/config/quests.json`；`quests.py` 六常量 + RoleQuest 三处正文 + 118 三段文案 |
| 加载器 | ✓ 新增 | `server/zjh/static_conf.py`：缓存 + `reload()` + 缺文件 fail-closed；`ZJH_CONFIG_DIR` 可覆盖 |
| 旧库存兼容 | ✓ | `inventory.heal_amount()`：无 heal 字段时回查 `items.json`，再退 30 |
| 单测 | ✓ 7 项 | `server/tests/test_static_conf.py` |
| 协议零漂移 | ✓ | skill / keymap payload 改前改后逐字节相同（十六进制见 `PROGRESS.md` 第 43 轮） |
| 回归 | ✓ | `pytest` 91 passed / `smoke_client` 33 steps / `LIVE HEARTBEAT OK`（PID 41384） |
| 遗留 | ✗ | §6.2 目录分层、§6.3 DDL 对齐（见 `HANDOFF-NEXT.md` 三之补4 第 6 节） |

## J. 第 44–45 轮：§6.3 DDL 对齐 + §6.2 目录分层

| 项 | 落点 | 结论 |
|---|---|---|
| §6.3 roles | `server/zjh/store.py` `ROLES_DDL` | ✓ `role_id` / `scene_id` / `map_x` / `map_y` / `equips_json` / `skills_json` / `keymap_json` / `deleted` |
| §6.3 inventory | `INVENTORY_DDL` | ✓ `slot_idx` + `UNIQUE(role_id,bag_type,slot_idx)`；`bag` 表已撤 |
| §6.3 role_quests | `QUESTS_DDL` | ✓ `progress_json` + PK(role_id,quest_id) |
| 老库迁移 | `_migrate_roles/_migrate_bag/_migrate_quests/_import_legacy_roles` | ✓ 原地重建；重名 `#role_id`；失败留 `roles_legacy` 下次续做 |
| 真实库 | `server/data/zjh.db` | ✓ 6 角色 / 4 背包装备 / 1 任务；WAL；迁移前快照 `work/backup/zjh_r44_before_ddl.db` |
| 存储单测 | `server/tests/test_store.py` | ✓ 9 项（schema 断言 + 迁移 + 重名 + 半迁移） |
| §6.2 入口 | `server/main.py` | ✓ 委托 `run.main()`，参数不变 |
| §6.2 core | `core/{buffer,framing,db,session}.py` | ✓ buffer/framing 真实现；`zjh/protocol.py` 变转发 |
| §6.2 auth/game | `auth/server.py`、`game/router.py`、`game/handlers/*`、`game/world/*` | ✓ 36 方法委托；Cmd 表移 router；`SCENE_NPCS` 移 scene_manager |
| 回归 | pytest / smoke / heartbeat | ✓ 97 passed / 33 steps / LIVE HEARTBEAT OK（PID 33772） |
| 遗留 | §6.1 口径 + §6.2 实现搬迁 | 见 `HANDOFF-NEXT.md` 三之补5 第 4 节 |

## K. 第 46 轮：§6.2 实现搬迁收尾

| 项 | 落点 | 结论 |
|---|---|---|
| 存储 | `server/core/db.py` | ✓ `zjh.store` 全量迁入（Store/DDL/迁移），旧模块转发 |
| 协议 | `server/core/{buffer,framing}.py` | ✓ Reader/Writer/MAGIC/帧编解码，`zjh.protocol` 转发 |
| 认证服 | `server/auth/server.py` | ✓ AuthHandler/AuthServer，`zjh.auth_server` 转发 |
| 游戏服 | `server/game/server.py` | ✓ GameHandler/GameServer，`zjh.game_server` 转发 |
| 世界 | `server/game/world/{scene_manager,combat_engine,models}.py` | ✓ scenes/combat/world/role 全量迁入 |
| handlers 形参 | `server/game/handlers/*.py` | ✓ `h` → `handler`（5 文件） |
| 入口/测试导入 | `server/run.py`、`server/tests/*`、`tools/smoke_client.py` | ✓ 全部指向新位置 |
| §6.2 tools | `server/tools/{smoke_client,extract_scn,index_assets}.py` | ✓ 转发入口，实现复用根 `tools/` |
| 回归 | pytest / smoke / heartbeat | ✓ 97 passed / 33 steps / LIVE HEARTBEAT OK（PID 34304） |
| 真机复核 | `emulator-5556` | ✓ 冷启动 228 ms；登录 → 选服（角色 1）→ 1001 新手村，NPC/怪物渲染正常，无 FATAL |
| 遗留 | — | 无。`zjh/*` 仅业务配置/常量模块保留为真实现 |
