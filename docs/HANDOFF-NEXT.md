﻿# 交接文档 —— 醉江湖（第 46 轮后 · §6.1–§6.3 全部收尾 · 无待办）

## 〇、新窗口接手（30 秒）

1. 完整任务清单 = `docs/PLAN-ANTIGRAVITY.md`；逐项台账 = `docs/PLAN-TASKS.md`（§A–K）；
   逐轮流水 = `docs/PROGRESS.md`。本文 = 当前状态与复现入口。
2. 确认服务端在跑（两行都应是 `34304`）：

```powershell
Get-NetTCPConnection -LocalPort 29001,29002 -State Listen | Select-Object LocalPort,OwningProcess
```

3. 回归（应为 `97 passed` / `33 steps`）：

```powershell
cd E:\dev\game\醉江湖
D:\dev\evn\python\python.exe -m pytest server\tests -q
D:\dev\evn\python\python.exe tools\smoke_client.py
```

4. 活体证据（心跳要等约 25 s）：

```powershell
D:\dev\evn\python\python.exe work\live_heartbeat.py    # LIVE HEARTBEAT OK
D:\dev\evn\python\python.exe work\check_strict_fail.py # exit = 1（fail-closed）
```

当前进度：§7.3 A1–A8、§7.1 七项风险、§7.2 三项回退、§6.1 静态配置外置、
§6.3 DDL 对齐、§6.2 目录分层与实现搬迁全部落地；回归 97 passed / 33 steps /
LIVE HEARTBEAT OK（PID 34304）。无待办项，后续可选方向见第八节。

## 一、状态总览

目标：完成 `E:/dev/game/醉江湖/docs/PLAN-ANTIGRAVITY.md` 全部任务。
验收口径 = §7.3 **A1–A8** + §3 里程碑命令清单 + §4.3 离线发行。

**完整任务清单位置**（新窗口从这里接手，不必翻历史对话）：

| 文件 | 内容 |
|---|---|
| `docs/PLAN-ANTIGRAVITY.md` | 原始任务书；§3 里程碑命令清单、§4.3 离线发行 D1–D4、§7.3 总验收（7 条，已全部 `[x]`） |
| `docs/PLAN-TASKS.md` | 逐项台账 A–K（差距表 + 每轮补证，最新 §K 第 46 轮） |
| `docs/PROGRESS.md` | 逐轮流水（第 39 轮 A8 构建链、第 40 轮终审、第 41 轮复核、第 42 轮风险 6/心跳/快照、第 43 轮 §6.1、第 44–45 轮 §6.3/§6.2、第 46 轮 §6.2 实现搬迁） |
| `docs/HANDOFF-NEXT.md`（本文） | 交接入口：状态、产物、复现命令、环境约束、已知项 |

| 项 | 状态 | 证据 |
|---|---|---|
| A1 `extract_scn.py` | ✓ | 183/183；`server/config/scenes.json` 183 场景 / 312 边 |
| A2 `index_assets.py` | ✓ | img 6544 / obj 1824 / pgg 7；失败 899 项入 `errors` |
| A3 M0 认证 | ✓ | 真机 + pytest；第 40 轮补密码校验与 `2`/`22` 断言，第 41 轮补 `23` 回执与 roleCount |
| A4 M1 选服 | ✓ | 含 81 s 停留重登 |
| A5 M2 角色 | ✓ | 真机 + `test_game_flow` |
| A6 M3 进场景 | ✓ | 含 `45` 跨图 3 连 <200 ms |
| A7 M4 玩法 | ✓ | 73/38/124 真机；24/121 协议级；131 smoke 实测；重启还原实测 |
| **A8 离线发行** | **✓** | `dist/zjh-2.1-offline.apk`；断外网冷启动 303/307/231 ms；M0–M4 实测；无外连 |

台账：`docs/PLAN-TASKS.md`（逐项 ✓，§F 第 40 轮、§G 第 41 轮、§H 第 42 轮、§I 第 43 轮、§J 第 44–45 轮、§K 第 46 轮补证）；流水：`docs/PROGRESS.md`（第 39 轮 A8、第 40 轮终审、第 41 轮复核、第 42 轮 §7.1/§7.2、第 43 轮 §6.1、第 46 轮 §6.2 搬迁）。
`PLAN-ANTIGRAVITY.md:636-642` 的 §7.3 原文复选框已全部改为 `[x]`。

回归基线（第 46 轮实测）：

```powershell
D:\dev\evn\python\python.exe -m pytest server\tests -q   # 97 passed
D:\dev\evn\python\python.exe tools\smoke_client.py       # SMOKE OK: 33 steps
```

## 二、产物

| 文件 | 大小 / 哈希 | 说明 |
|---|---|---|
| `dist/zjh-2.1-offline.apk` | 60,353,608 B / SHA256 `BFBC68661B033430A984641694A7EF90656949C1D7042B374EE14870CCBF309B` | 签名 `CN=zjh-offline`（`tools/zjh.keystore`，alias `zjh`，口令 `zjh123456`） |
| `dist/zjh-2.1-offline.apk.idsig` | 480,707 B | v4 签名附属文件 |

安装：`adb -s emulator-5556 install -r dist/zjh-2.1-offline.apk`（换签名，旧包需先卸载）。

## 三、第 40 轮补证

1. **错误密码**：`Store.verify()` 区分「不存在」与「密码不符」。已存在账号密码错误时，
   登录 `0xFF` / 快登 `0xEA` 回 `resultCode=0` + `账号或密码错误`；注册撞名回
   `账号已存在，请更换用户名`（`39` 撞名自动换名）。测试：`server/tests/test_auth.py` 3 项。
2. **`2` 注册 / `22` 快登**：`smoke_client.py` 第 7、8 步补齐断言（28 → 31 步）。
3. **M4 重启还原**：停 PID 7600 → 新 PID 10912；uid=8 重登 `20` 得 role id=6 / grade=4，
   与库内 `exp=1280 / hp=160 / (250,450) / money=1640` 逐字段一致。
   快照 `work/backup/zjh_20261130_r40_before_restart.db`。
4. **131 记录口径**：旧日志满血发 `131` 无扣药是设计（`game_server.py:484-500`）；
   smoke 第 24 步 `hp 60->110 剩 5` 已实测，验收不写「真机已用药成功」。

## 三之补 · 第 41 轮复核补证（§7.3 逐条复读发现的两处真实缺口）

1. **`23` 平台回执缺失**：`server/zjh/auth_server.py:148` 新增
   `if cmd == 23: self.send(23, Writer().string("").data())` —— §2.3 要求回 `23 + string("")`，
   此前被当未知指令吞掉。
2. **服务器列表 `roleCount` 恒 0**：`_server_list_payload(uid, host, role_count=0, server_name=...)`
   现由登录 / `2` / `39` 三处传 `len(store.roles(uid))`；服务名默认 `本地一区·醉江湖`，
   `server/config.json` 新增 `server_name` 可覆盖。
3. **`2` 重名响应改为 code 4**：`Writer().u8(4).string("账号已存在").string(推荐名)`，
   与 §3 M0 字段布局一致（`39` 撞名仍自动换名重试）。
4. **新增 `server/tests/test_asset_integrity.py`（5 项）**：`BODY_OBJ` / `MONSTER_OBJ_IDS` /
   发型脸型 img / `npcs.json` obj / 物品 icon 必须出现在 `server/config/asset_index.json`。
5. **`test_auth.py` 4 项**：新增 `test_platform_receipt_and_role_count`（`23` 回空串、
   无角色 roleCount=0、建角后=1、serverName 精确等于 `本地一区·醉江湖`）。
6. **`smoke_client.py` 33 步**：新增 `M0-23 平台回执`、`M1-1 服务器列表 roleCount=1`。

活服务端复核（`work/live_check_r41.py`，LIVE OK）：

```
[1] 错误密码 resultCode=0 err='账号或密码错误'
[2] cmd23 phoneNum=''
[3] uid=8 sid=1 ver=1 serverName='本地一区·醉江湖' host='127.0.0.1:29002' roleCount=1
```

## 三之补2 · 第 42 轮：§7.1 风险 6 的落地（启动期白名单校验）

原文要求「所有配置表引用 ID 启动时做白名单校验」。此前只有 pytest 断言，运行期不校验。

- 新增 `server/zjh/asset_check.py`：按 `server/config/asset_index.json` 校验
  职业身体模型（`BODY_OBJ`）、怪物模型（`MONSTER_OBJ_IDS`）、发型/脸型 `img`、
  `npcs.json` 的 `obj_id`、物品 `icon`（pgg 的 `fileId`/`index` 边界）、
  `scenes.json` 的每个场景是否真有 `.scn`、传送门目标是否在场景表内。
- `server/run.py` 在开端口前调用；有问题打印每条并 `SystemExit`（fail-closed），
  `config.json` 的 `asset_strict`（默认 true）可关。
- `server/zjh/inventory.py` 增加 `DEFAULT_ICONS = (1001,)`，把「服务端会下发的图标」
  变成显式常量，避免新增物品时漏校验。
- 证据：启动日志 `zjh.assets 资源白名单校验通过`；`work/check_strict_fail.py`
  用坏索引跑 `run.py` 得 `exit = 1` + `资源白名单校验失败（1 项）`（FAIL-CLOSED OK）。

## 三之补3 · 第 42 轮：§2.3-5 心跳保活 + §7.2-3 存档快照

### 1. 心跳（`cmd 1` 保活）

- `server/zjh/game_server.py`：`GameHandler` 新增 `_send_lock`（心跳线程与收包线程
  串行写 socket，避免写坏帧）、`_hb_stop`、`_hb_thread`；`start_heartbeat()` 每
  `cfg["heartbeat_seconds"]`（默认 25，≤0 关闭）发 `send(1, b"\x00")`；`on_login`
  末尾启动，连接 `finally` 里 `_hb_stop.set()` 退出。
- `server/config.json`：新增 `"heartbeat_seconds": 25`。
- 单测：`server/tests/test_heartbeat.py` 1 项（0.2 s 间隔，断言收到 `cmd 1` + `b"\x00"`）。
- 活体：`work/live_heartbeat.py` → `277 ok` → `heartbeat cmd=1 payload=b'\x00' after 25.0s`
  → `LIVE HEARTBEAT OK`。

### 2. 启动快照（§7.2-3）

- `server/zjh/backup.py`（新）：`snapshot_db(db_path, backup_dir, keep=20)`，在 `Store`
  打开连接前复制 db，并连带 `-wal` / `-shm`（WAL 未合并时不丢最近事务）；按文件名
  时间戳裁剪，只留最近 `keep` 份。
- `server/run.py`：建 `Store` 之前调用；`config.json` 的 `backup_dir`（默认
  `data/backup`）与 `backup_keep`（默认 20）可覆盖。
- 单测：`server/tests/test_backup.py` 3 项（db 缺失返回 None / 内容一致 / 裁剪）。
- 证据：`server/data/backup/zjh-20261130-063709.db`（36,864 B）、日志
  `zjh.backup 存档快照：...`。

### 3. §7.1 / §7.2 逐条核对结果

| 条款 | 状态 | 证据 |
|---|---|---|
| §7.1-1 三个 jadx 跳过方法 | ✓ | baksmali 提取 `work/analysis/m137b.txt`；`combat.py:skill_result_payload` 按字段序实现 |
| §7.1-2 下行 `+2` 长度 / `0xFD` 前缀 | ✓ | `test_protocol.py` 断言 `body_len == len(pkt)-4+2` |
| §7.1-3 `OnlineUpdate` 热更 | ✓ | D2 自包含离线加载（不联网/不校验签名） |
| §7.1-4 背包槽位字段序 | ✓ | `inventory.py` 28/29/30/31 分函数 + `test_bag.py` |
| §7.1-5 `44` 尾随字节 / `207` 忽略 | ✓ | `test_bag.py` |
| §7.1-6 资源 ID 白名单 | ✓ | `server/zjh/asset_check.py` + 启动 fail-closed（见三之补2） |
| §7.1-7 `HEAD_SERVERID` + 50 s 重登 | ✓ | M1 含 81 s 停留重登（真机） |
| §7.2-1 原始制品零污染 / `dist/` 独立 | ✓ | `server_backup_20261129_083516/` 保留；原包 `work/apk/base.apk` 59,464,708 B 未改；成品只在 `dist/` |
| §7.2-2 `adb reverse --remove-all` 回退 | ✓ | 命令在本文与 `PLAN-ANTIGRAVITY` §7.2；离线包已不依赖 reverse |
| §7.2-3 存档快照 + 未知指令不崩 | ✓ | `backup.py`（本轮）；`game_server.py:207-210` 未注册 cmd 只 `log.info` 后 return |

未对齐但功能等价（不阻塞验收）：§6.2 目录为扁平 `server/zjh/*`；§6.3 表名/列名与
计划不同（`roles.id` / `bag` / TEXT JSON 技能装备等），以验收用例为准，见
`PLAN-TASKS.md §C`。

## 四、离线包是怎么做出来的（关键）

**根因**：`GameLoader` 是 child-first。热更包
`files/zjh-online-v1/game-356-*.zip` 内的 `classes.dex` 自带
`com.t4game.ConnectionConstants`，会覆盖 base dex 的 D1 补丁。只改 base dex 时客户端仍连
`pay.zjh.open91.cc.cd:29001`。

**做法**：

1. base dex 与热更 dex **都** baksmali → 打补丁 → smali 回编译；
2. 热更 dex 打成 `assets/zjh-offline.zip`（ZIP_STORED，条目 `classes.dex`）；
3. base 的 `OnlineUpdate.prepare` 重写为自包含：释放 assets 到
   `files/zjh-offline/game-offline.zip` → `GameLoader` 加载，不联网/不校验官方签名；
4. `repack_apk.py` 换 `classes.dex` 并 `--add assets/zjh-offline.zip`；
5. `zipalign -f 4` + `apksigner`（v1+v2）。

补丁：

| 补丁 | 内容 |
|---|---|
| D1 | `DNS_4_NET` / `DNS_4_WAP` → `127.0.0.1:29001` |
| D1b | 16 条主机名（官方认证/热更/发卡网/支付宝/淘宝/个推）→ `127.0.0.1` |
| D2 | `OnlineUpdate.prepare` 自包含离线加载 + 新增 `offlineDex` |
| D3 | `LoginNotices.refresh` → `return-void` |
| D5 | `Defaults.<clinit>` 预置演示账号 `60718` / `123456` |

完整构建命令见 `docs/PROGRESS.md` 第 39 轮末尾「构建链」。

**改服务端地址**（例如局域网真机）：改 `tools/patch_a8_smali.py` 与
`tools/patch_a8_hot.py` 里的 `127.0.0.1:29001` / HOST_MAP，按构建链重跑。
若只换 IP 不改端口，客户端与本地服务的 `29001` 端口映射也需对应。

## 三之补4 · 第 43 轮：§6.1 静态配置外置（monsters / items / skills / quests）

§6.1 原文要求「静态配置（场景 / NPC / 怪物 / 技能 / 物品 / 任务）采用 JSON 存放 config/，
启动时全量加载入内存」。第 42 轮前只有 `scenes.json` / `npcs.json` / `menus.json` /
`asset_index.json`；怪物模板、物品属性、普攻与快捷栏数值、任务全部文案仍硬编码在
`world.py` / `inventory.py` / `role.py` / `quests.py`。本轮补齐后半截。

### 1. 新增配置

| 文件 | 内容 |
|---|---|
| `server/config/monsters.json` | 4 个模板（obj_id / name / grade / hp / exp / money / drop）+ `spawn_offsets` + `respawn_seconds` |
| `server/config/items.json` | 物品 id → RoleGoods 全字段；100001 金创药含 `heal: 50` |
| `server/config/skills.json` | `normal_attack`（id / hit_distance / find / effect_type）+ `keymap`（槽 5 全字段） |
| `server/config/quests.json` | 100001 初入江湖：name / total / reward / npc_name / summary / condition / unit / accept_text / deliver_text / guide_text |

### 2. 加载器

`server/zjh/static_conf.py`（无 BOM）：`load(name)` 首次读取后缓存，`reload()` 清缓存；
目录默认 `server/config`，可用环境变量 `ZJH_CONFIG_DIR` 覆盖（测试 / 多开）；
文件缺失或 JSON 损坏直接抛异常（fail-closed，启动即暴露）。
`server/run.py` 在建库开端口之前预加载这 4 张表并写一行日志。

### 3. 代码改动

- `world.py`：`MONSTER_OBJ_IDS` / `SPAWN_OFFSETS` / 重生秒数 / 生成循环全部取自模板；
  `drop` 只保留 `item_id` + `num`，完整物品字段由 `items.json` 展开。
- `inventory.py`：`DEFAULT_ICONS` 由 `items.json` 反推；新增 `item_from_config(id, num)`；
  新增 `heal_amount(item)`（显式 heal → 配置 heal → 30 兜底，兼容旧库存行）。
- `game_server.py`：掉落走 `item_from_config`；用药回血改 `heal_amount(item)`；
  初始药品同样走配置。
- `role.py`：`skill_payload()` / `keymap_payload()` 数值全部取自 `skills.json`，字段顺序不变。
- `quests.py`：六个常量、`write_role_quest` 三处正文、`npc_mission_des_payload` 三段文案
  全部取自 `quests.json`。

### 4. 证据

| 项 | 结果 |
|---|---|
| 启动加载 | 日志 `zjh.static 静态配置加载：4 张表（monsters.json, items.json, skills.json, quests.json）`，随后 `zjh.assets 资源白名单校验通过`（PID 41384） |
| 协议零漂移 | 改前/改后 `skill_payload()` = `0101000000140100000000000000`；`keymap_payload()` = `010502ffffffff0000ffff00000000000003e8ffff00010000000011000100ff000007d000000000000000000000`（逐字节相同） |
| 单测 | 新增 `server/tests/test_static_conf.py` 7 项：缓存/重载、缺文件 fail-closed、模板驱动怪物（名字/hp/exp/money/drop）、icon 反推、物品展开与缺 id 抛 `KeyError`、两个 payload 定长十六进制、任务常量与 118 正文 |
| 回归 | `pytest server/tests -q` → **91 passed**（84 + 7） |
| 活体 | 重启 PID **41384** → `smoke_client.py` **33 steps**；`live_heartbeat.py` **LIVE HEARTBEAT OK** |

### 5. 协议复核：两处「疑似解码错误」已排除

1. **Cmd 133 上行**：`sendSpriteMoveMessage`（`work/apk/smali/com/t4game/GameWorld.smali`）
   写序为 `b0=((x&0xF00)>>8)|((y&0xF00)>>4)`、`b1=x&0xFF`、`b2=y&0xFF`、
   `b3=(dir<<5)|(actionId|0x10)`，`MoveStartTime` 非 0 时再写 4 字节
   `Util.getTime()&0x7fffffff` —— 与 `server/zjh/role.py:decode_move` 逐字段一致，
   **当前实现正确，不要改**。`processSpriteMoveMessage` 读的是
   `int spriteId + short + short + byte`，那是另一方向（带 spriteId 广播）的布局；
   服务端不下发 133，两者不冲突。
2. **Cmd 118 请求体**：`sendGetNpcMissionDesMessage(IIB)Z` 的两条上行路径都只
   `putInt(p2)` 再 `SendData(0x76)`；p2 同时用于 `roleQuestListBack.isHaveRoleQuest(p2)`
   和 `questList.get(String.valueOf(p2))`，即**任务 id**。`on_quest_details` 按 4 字节
   questId 解析正确；附加的 `payload[4] == 79` 分支是主线待办列表请求。

### 6. 下一步（§6.2 / §6.3 已在第 44–45 轮落地，见「三之补5」）

- **§6.2 目录分层**：当前扁平 `server/zjh/*.py`，原文要求
  `core/ auth/ game/handlers/ game/world/ tools/`。改动面：模块间全是 `from .xxx import`，
  建议先建包目录并让 `__init__.py` 转发旧名（如 `zjh.game.handlers.game_server`
  再导出旧符号），回归通过后再删旧文件，避免一次性大爆炸。
- **§6.3 DDL 对齐**：现状 vs 计划 —— `roles.id`（计划 `role_id`）、`bag`（计划 `inventory`）、
  `skills` / `equip` 存 TEXT（计划 JSON 列）、缺 `keymap_json`、`role_quests.progress`
  是 INTEGER（计划 `progress_json`）。**库里有 uid 7/8 两个真实账号**：迁移前先
  `server/zjh/backup.py` 留快照，先做「补列 + 视图别名」的兼容迁移，最后才改列名。

## 三之补5 · 第 44–45 轮：§6.3 DDL 对齐 + §6.2 目录分层

### 1. §6.3 SQLite（表/列严格按 PLAN）

- `server/zjh/store.py` 重写：`roles(role_id, uid, name, job, sex, hair_id, face_id, grade, exp,
  money, hp, max_hp, mp, max_mp, scene_id, map_x, map_y, equips_json, skills_json, keymap_json,
  deleted)` / `inventory(id, role_id, bag_type, slot_idx, goods_id, num, extra_json,
  UNIQUE(role_id,bag_type,slot_idx))` / `role_quests(role_id, quest_id, state, progress_json,
  PK(role_id,quest_id))`；`PRAGMA journal_mode=WAL`。
- Python 方法名不变（`bag/bag_add/bag_set/bag_delete/quests/quest_set/equip/equip_set`），只换
  表列；新增 `keymap()/keymap_set()`；`roles()/role()/role_by_name()` 一律 `deleted=0`；
  `delete_role()` 级联删 `inventory` + `role_quests`。
- 老库原地迁移：`roles.id → roles_legacy → 新 roles`；`bag.goods` JSON 展开进 `inventory`；
  `role_quests.progress` 转 `progress_json='[n]'`。迁移中途失败会留下 `roles_legacy`，
  下次启动由 `_import_legacy_roles()` 续做（有单测覆盖）。
- **重名**：老库 role 1/2 同名，`name UNIQUE` 下第二个自动改名 `原名#role_id`（本库落成 `#2`）。
- 真实库结果（迁移前快照 `work/backup/zjh_r44_before_ddl.db`，半迁移现场
  `work/backup/zjh_r44_half.db`）：6 角色 / 4 背包装备 / 1 任务全在，`journal_mode=wal`，
  无 `bag`、无 `roles_legacy` 残留。
- 测试：`server/tests/test_store.py` 9 项（schema 精确断言、老库迁移、重名、半迁移续做）。

### 2. §6.2 目录分层（骨架 + handlers 真拆）

```
server/main.py                        # 新入口，委托 run.main()（--config/--game-host 不变）
server/core/{buffer,framing,db,session}.py
server/auth/server.py                 # 转发 zjh.auth_server
server/game/router.py                 # Cmd→方法名注册表 + resolve()
server/game/handlers/{login_role,scene_move,combat,inventory,quest_npc}.py
server/game/world/{scene_manager,combat_engine,models}.py
```

- `core/buffer.py` / `core/framing.py` 是**真实实现**（从 `zjh/protocol.py` 切出）；
  `zjh/protocol.py` 变成转发，旧导入零改动。
- `GameHandler` 997 → 362 行：36 个业务方法搬到 handlers（`def on_x(h, payload)`），
  GameHandler 只留 `handle/send/start_heartbeat/store/scenes/map_name/dispatch/on_ignore`
  与薄委托（`return login_role.on_login(self, payload)`）。
- 分发表移到 `game/router.py:COMMANDS`（32 条），未知 Cmd 仍记完整 hex 后忽略。
- `SCENE_NPCS` / `scene_npc_id()` 移到 `game/world/scene_manager.py`，game_server 与
  handlers 共用，消除循环导入。
- `core/session.py` 提供 `HEARTBEAT_CMD=1` / `HEARTBEAT_PAYLOAD=b"\x00"` /
  `heartbeat_interval(cfg)`，`start_heartbeat` 已改用。
- 旧 `server/zjh/*.py` 仍保留：`core/db.py`、`auth/server.py`、`game/world/*` 目前是转发层。

### 3. 回归与活体

```powershell
D:\dev\evn\python\python.exe -m pytest server\tests -q   # 97 passed
D:\dev\evn\python\python.exe tools\smoke_client.py       # SMOKE OK: 33 steps
D:\dev\evn\python\python.exe work\live_heartbeat.py      # LIVE HEARTBEAT OK
```

服务端经 `server/main.py` 重启，PID **33772**，29001/29002 均监听。

### 4. 剩余（第 46 轮已全部收尾）

1. ✓ **§6.1 落地口径**：`PLAN-ANTIGRAVITY.md` §6.1 已追写落地说明（Python 3.13.5 +
   `socketserver.ThreadingTCPServer` / Game `:29002`）。
2. ✓ **§6.2 收尾**：`core/db.py` 承接 `zjh.store`、`game/world/*` 承接
   `zjh.scenes/combat/world/role`、`game/server.py` 承接 `zjh.game_server`、
   `auth/server.py` 承接 `zjh.auth_server`；旧模块全部退化为转发层。
3. ✓ handlers 形参 `h` → `handler`（5 个文件，回归 97 passed）。
4. ✓ 入口 / 测试 / 工具导入全部指向新位置（`server/run.py`、`server/tests/*`、
   `tools/smoke_client.py`）；新增 `server/tools/` 三个转发入口。

## 三之补6 · 第 46 轮：§6.2 实现搬迁收尾

### 1. 搬迁完成（旧模块全部退化为转发）

| 实现 | 新位置 | 旧位置（现为转发） |
|---|---|---|
| `Store` + 三张表 DDL + 老库迁移 | `server/core/db.py` | `server/zjh/store.py` |
| `Reader` / `Writer` | `server/core/buffer.py` | `server/zjh/protocol.py` |
| 帧编解码 + `MAGIC` | `server/core/framing.py` | 同上 |
| 心跳常量 | `server/core/session.py` | — |
| `AuthHandler` / `AuthServer` | `server/auth/server.py` | `server/zjh/auth_server.py` |
| `SceneIndex` / `GRID` / `SCENE_NPCS` / `scene_npc_id` | `server/game/world/scene_manager.py` | `server/zjh/scenes.py` |
| 战斗报文 5 函数 | `server/game/world/combat_engine.py` | `server/zjh/combat.py` |
| `Monster` / `MonsterManager` / `SPAWN_OFFSETS` | `server/game/world/models.py` | `server/zjh/world.py` |
| Role / 场景报文 22 函数 | `server/game/world/models.py` | `server/zjh/role.py` |
| `GameHandler` / `GameServer` | `server/game/server.py` | `server/zjh/game_server.py` |

- handlers 36 个业务方法在 `game/handlers/*`，形参由 `h` 统一改为 `handler`。
- `server/run.py`、`server/tests/*`、`tools/smoke_client.py` 的导入已指向新位置；
  `server/{core,auth,game}` 内部也直接导入 `core.buffer` / `core.framing`，不再经过转发。
- 新增 `server/tools/{smoke_client,extract_scn,index_assets}.py` 转发入口（实现仍在仓库根
  `tools/`，与 APK 反编译/打包工具链共用，避免两份实现漂移）。
- `zjh/*` 中仍为真实现的只剩业务配置/常量模块：`asset_check` / `backup` / `constants` /
  `inventory` / `menus` / `npc_conf` / `quests` / `resource` / `static_conf`。

### 2. 回归与活体

```powershell
D:\dev\evn\python\python.exe -m pytest server\tests -q     # 97 passed
D:\dev\evn\python\python.exe tools\smoke_client.py         # SMOKE OK: 33 steps
D:\dev\evn\python\python.exe server\tools\smoke_client.py  # SMOKE OK: 33 steps（转发入口）
D:\dev\evn\python\python.exe work\live_heartbeat.py        # LIVE HEARTBEAT OK（25.0 s）
```

服务端经 `server/main.py` 重启，PID **34304**，29001/29002 均监听。

真机复核（本轮末，`emulator-5556`）：

- 冷启动 `TotalTime: 228 ms`；启动图 → 登录（账号 60718）→ 选服
  「本地一区·醉江湖(通畅) 角色 1」→ 自动进 1001「新手村」，NPC（杂货商人 / 药师 /
  江湖郎中 / 村口守卫）与怪物（毒蛛 / 野狼）渲染正常，logcat 无 FATAL。
- 服务端日志：`auth cmd=99/1/23`、`game cmd=277/10/295/885/11`，回包正常。
- 截图：`work/r46_check.png`、`work/r46_login.png`、`work/r46_srv2.png`、`work/r46_role.png`。

### 3. 结论

§6.1 落地口径、§6.2 目录分层与实现搬迁、§6.3 DDL 对齐全部收尾；§7.3 A1–A8 保持 ✓，
无待办项。

## 五、复现验收（断外网 + 冷启动 + 无外连）

```powershell
$a="E:\dev\evn\as-sdk\platform-tools\adb.exe"
& $a -s emulator-5556 install -r dist\zjh-2.1-offline.apk
& $a -s emulator-5556 reverse tcp:29001 tcp:29001
& $a -s emulator-5556 reverse tcp:29002 tcp:29002
# 断外网（root；放行回环与 adb 网段）
& $a -s emulator-5556 shell "su -c 'iptables -I OUTPUT 1 -d 172.16.1.0/24 -j ACCEPT; iptables -I OUTPUT 2 -d 127.0.0.0/8 -j ACCEPT; iptables -A OUTPUT -j REJECT'"
& $a -s emulator-5556 shell "su -c 'iptables -L OUTPUT -n --line-numbers'"
# 冷启动
& $a -s emulator-5556 shell am force-stop com.t4game.jianghv
& $a -s emulator-5556 shell am start -W -n com.t4game.jianghv/j2ab.android.app.J2ABMIDletActivity
```

登录坐标（1280×720）：启动图点 (640,640) → 登录 (528,465，连点两次) → 选服 (600,140)
→ 确定 (70,668 两次) → 自动进角色。

无外连检查（进程 fd ↔ `/proc/net` 对 inode）：

```powershell
$p=((& $a -s emulator-5556 shell "pidof com.t4game.jianghv") -join "").Trim()
& $a -s emulator-5556 shell "su -c 'ls -l /proc/$p/fd | grep socket'"
& $a -s emulator-5556 shell "su -c 'cat /proc/net/tcp /proc/net/tcp6'"
```

预期：只有 `127.0.0.1 → 127.0.0.1:29002` 一条 established；`ping 8.8.8.8` 报
`Destination Port Unreachable`。

## 六、环境硬约束

- 仓库 `E:\dev\game\醉江湖`；Python `D:\dev\evn\python\python.exe`；
  JDK17 `E:\dev\evn\jdk17\bin\`；adb `E:\dev\evn\as-sdk\platform-tools\adb.exe`；
  build-tools `E:\dev\evn\as-sdk\build-tools\34.0.0\`（`apksigner.bat` / `zipalign.exe`，无 d8/dx）。
- **只动 `emulator-5556`**（雷电 index 1）；5554 / 5557 是用户其他设备，禁止操作。
- BOM：`docs/PROGRESS.md`、`docs/HANDOFF-NEXT.md` 带 BOM；`docs/PLAN-TASKS.md`、
  `docs/PLAN-ANTIGRAVITY.md` 无 BOM。改文件按 bytes + `utf-8-sig` 对应读写。
- PowerShell 管道传中文会变 `?` → 含中文脚本先落文件再执行。
- 截图用 `screencap -p /sdcard/x.png` + `pull`；`exec-out` 在雷电上会写出损坏 PNG。
- 服务端 29001 认证 / 29002 游戏，当前 PID **46540**（第 47 轮经 `server/main.py` 重启）；日志 `server/logs/server.log`
  （被进程独占，读取用 `FileShare.ReadWrite`）。改服务端代码必须重启。

## 七、已知非阻塞项

1. ART 日志 `Attempt to load writable dex file` + `please zipalign to 4 bytes`：
   释放后的 zip 在 app 私有目录可写，ART 拒绝 mmap，回退解压加载。功能正常，耗时已含在
   303 ms 内。要消除需 `chmod 0444` 或让内层 `classes.dex` 4 字节对齐。
2. 内层 `assets/zjh-offline.zip` 用 ZIP_STORED，但外 APK 条目是 DEFLATED（`repack_apk.py`
   的 `--add` 固定 DEFLATED），两者都不影响运行。
3. `24` 穿脱装备客户端无入口（`GameScreen.packMenu` 死代码、`sendChangeOutFit` 0 调用点），
   按协议级验收（单测 + smoke）。
4. 角色名全局唯一：role id=5（uid=7）已改名 `old_wuming`，给 uid=8「无名侠客」让位；
   属离线演示数据，保留。
5. 离线包仍需 PC 侧 Python 服务端 + `adb reverse`（或局域网 IP）。客户端本身是 C/S 架构，
   「离线」指不连官方服务器，不是服务端内置到 APK。

## 八、后续可选方向

1. **真单机**：把 `server/` 移植进 Android（Chaquopy / 内嵌 CPython 或 Java 重写），
   客户端直连 `127.0.0.1`，彻底不需要 adb reverse。
2. **局域网联机**：改 D1 为宿主机 LAN IP，同网段多台设备共用一个服务端。
3. **资源瘦身**：`assets/zjh-offline.zip` 只保留 `com.t4game.*` 的 365 个类，已 1.98 MB；
   可进一步裁剪热更包内 `data/`。
4. **清理中间产物**：`work/apk/{smali,smali_orig,hot_smali,patched_*.apk}` 可删，
   保留 `base.apk` / `game356.zip` / `zipdex`（含 `dump.txt`）即可按构建链重建。

## 九、第 47 轮交接要点

- **APK 重装后必须删 `files/zjh-offline/game-offline.zip`**，否则客户端继续用旧热更包，
  新改的 smali 不会生效（`adb shell run-as com.t4game.jianghv rm -f files/zjh-offline/game-offline.zip`）。
- 死亡菜单只由 137 的 `death_menu` 或 Cmd10 的 `isDead` 触发；服务端没有断线逻辑，
  死亡后连接与 1Hz 心跳保持，客户端断线文案已从 smali 删除。
- 传送选门在 `game/world/scene_manager.py:resolve`：反向门优先，`target_area` 必须能指回来源图；
  1002→1001 因目标图只有 area0 一个门，落点固定。
- 怪物 AI 现在遍历所有已加载场景：玩家跨图/下线后怪会自己分步走回 home 并回满血；目标丢失当帧只清仇恨，不瞬移；
  空场景不索敌、不巡逻。
