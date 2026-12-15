# 2026-12-03 《醉江湖》GM 管理后台设计与 Codex 执行方案

> **目标**：为《醉江湖》Python 服务端（`server/`）构建一套**零外部依赖、同进程热联动、带审计与安全鉴权**的 Web GM 管理后台，支持实时在线管控、账号/角色/背包/任务管理、全服公告、配置热更与数据库快照备份。
> **技术栈约束**：严格沿用服务端现有 **Python 3.13 标准库**（`http.server.ThreadingHTTPServer` + `sqlite3` + `threading` + `json` + `hmac`/`secrets`），**不引入 Flask/FastAPI/Node 构建链**；前端采用原生 HTML5 + CSS3 + ES6 模块化单页应用（静态资源放在 `server/gm/static/`），确保 `python server/run.py` 一键拉起即可使用。
> **工程约束**：严禁操作 `emulator-5554`；严禁重启或杀掉外部已运行的 `29001/29002` 进程；测试统一使用临时 SQLite 文件与随机端口（参考 `server/tests/support.py`）；不主动 `git commit`。

---

## 一、总体架构与模块划分

### 1.1 运行模式（同进程挂载 + 独立离线模式）
1. **默认同进程挂载（`server/run.py`）**：
   - 在 `run.py` 启动 `AuthServer(29001)` 与 `GameServer(29002)` 后，若配置 `gm.enabled=true`，以守护线程启动 `GMServer`（默认 `127.0.0.1:29080`）。
   - `GMServer` 直接持有 `cfg`、`store`、`auth`、`game`、`scenes` 实例引用，所有 GM 操作（改属性、发道具、强传、踢人、全服公告、刷怪/清怪、热重载配置）**写库的同时立即通过 `GameServer` 推送给在线客户端**。
2. **独立启动入口（`server/gm/run_gm.py`）**：
   - 支持在不开游戏端口时仅挂载 SQLite 与 `config/` 启动后台（在线操作类接口自动返回 `online_available: false` 并降级为离线写库）。

### 1.2 目录结构（新增与改动清单）

```text
server/
├── config.json                  # [改] 新增 gm 配置块（默认 127.0.0.1:29080）
├── run.py                       # [改] 挂载 GMServer 守护线程与优雅关闭
├── core/
│   └── db.py                    # [改] accounts 补封禁/禁言列 + 新增 gm_audit_logs 表 + GM 查询/修改方法
├── auth/
│   └── server.py                # [改] 登录/快速登录拦截被封禁账号，返回封禁原因与截止时间
├── game/
│   ├── server.py                # [改] 新增在线会话查询、按 role_id/uid 查找 handler、踢人下线、安全推送辅助方法
│   └── handlers/
│       └── activity.py          # [改] on_chat 拦截被禁言账号，下发系统提示
├── gm/                          # [新增] GM 后台核心包
│   ├── __init__.py
│   ├── auth.py                  # 登录认证、Bearer Token / Cookie 会话管理、防暴力破解限流
│   ├── service.py               # GM 业务服务层（写库 + 在线推送 + 审计落库）
│   ├── server.py                # ThreadingHTTPServer + REST API 路由分发 + 静态文件服务
│   ├── run_gm.py                # 独立启动脚本
│   └── static/                  # 前端 SPA（青玉墨金暗色管理后台风格，零第三方 CDN 依赖）
│       ├── index.html
│       ├── style.css
│       └── app.js
└── tests/
    └── test_gm_admin.py         # [新增] GM 鉴权、账号封禁/禁言、角色改数/发物/强传/踢人、公告、配置校验、审计日志全链路测试
```

---

## 二、数据库无损迁移设计（`server/core/db.py`）

严格遵循现有 `Store._migrate_roles()` 的原地无损迁移风格，老库直接升级、数据零丢失：

### 2.1 `accounts` 表补列
在 `_init()` 中检查 `accounts` 列，缺失时 `ALTER TABLE accounts ADD COLUMN ...`：
- `banned_until INTEGER NOT NULL DEFAULT 0`（Unix 秒时间戳；`0` 未封，`-1` 永久封禁，`> now` 限时封禁）
- `ban_reason TEXT NOT NULL DEFAULT ''`
- `muted_until INTEGER NOT NULL DEFAULT 0`（Unix 秒时间戳；`0` 未禁言，`-1` 永久禁言，`> now` 限时禁言）

### 2.2 新增 `gm_audit_logs` 审计表
```sql
CREATE TABLE IF NOT EXISTS gm_audit_logs(
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    operator    TEXT NOT NULL,
    action      TEXT NOT NULL,
    target_type TEXT NOT NULL DEFAULT '',
    target_id   TEXT NOT NULL DEFAULT '',
    detail_json TEXT NOT NULL DEFAULT '{}',
    remote_ip   TEXT NOT NULL DEFAULT '',
    ok          INTEGER NOT NULL DEFAULT 1,
    created_at  INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_gm_audit_created ON gm_audit_logs(created_at DESC);
```

### 2.3 `Store` 新增方法清单
- `list_accounts(q="", page=1, page_size=20) -> dict`（返回总数 + 列表，附带每账号角色数、封禁/禁言状态）
- `set_account_ban(uid, banned_until, reason="") -> bool`
- `set_account_mute(uid, muted_until) -> bool`
- `reset_account_password(uid, new_password) -> bool`
- `list_roles(q="", uid=None, include_deleted=False, page=1, page_size=20) -> dict`
- `restore_role(role_id) -> bool`（将 `deleted=0`，若重名返回明确错误）
- `update_role_gm(role_id, fields: dict) -> dict | None`（白名单字段：`grade, exp, money, unbind_gold, hp, max_hp, mp, max_mp, scene_id, map_x, map_y, job, sex, name`）
- `clear_bag(role_id, bag_type=None) -> int`
- `add_audit_log(operator, action, target_type, target_id, detail, remote_ip="", ok=True) -> int`
- `list_audit_logs(action="", target_id="", page=1, page_size=50) -> dict`
- `stats_overview() -> dict`（总账号数、总角色数、活跃/已删角色数、被封账号数、各场景角色分布、全服银两/元宝总量）

---

## 三、服务端实时联动与拦截（`auth/server.py`、`game/server.py`、`activity.py`）

### 3.1 `GameServer` 新增线程安全接口（`server/game/server.py`）
- `online_sessions() -> list[dict]`：加 `_handlers_lock` 快照所有已登录会话，返回 `role_id, uid, role_name, scene_id, scene_name, x, y, peer, connected_at`。
- `find_handlers_by_role(role_id: int) -> list[GameHandler]` / `find_handlers_by_uid(uid: int) -> list[GameHandler]`。
- `kick_role(role_id: int, reason: str = "您已被管理员请离游戏") -> int`：
  1. 先发送 Cmd `160`（`chat_payload(7, 0, "系统", reason, is_gm=1)`）；
  2. 设置 `handler._hb_stop.set()`，调用 `handler.request.shutdown(socket.SHUT_RDWR)` 与 `close()`，并 `unregister_handler(handler)`；返回踢出的连接数。
- `kick_uid(uid: int, reason: str) -> int`：踢出该账号下所有在线连接。
- `broadcast_notice(text: str, sender: str = "系统公告", channel: int = 7) -> int`：调用 `broadcast_all(160, chat_payload(channel, 0, sender, text, is_gm=1))` 并返回推送人数。

### 3.2 `GMService` 在线推送联动规则（`server/gm/service.py`）
对在线角色执行操作时，写库后同步推送客户端协议（复用现有 payload 函数，不造新包）：
1. **修改角色属性/等级/银两/元宝/气血内力**：
   - 更新 `roles` 表；
   - 若在线：推 Cmd `140`（`hpmp_payload(role_id, 3, hp, mp)`）+ Cmd `39`（`role_property_payload(role, equip)`）+ 系统聊天提示 Cmd `160`。
2. **发放物品（单人或全服在线）**：
   - 校验 `goods_id` 存在于 `items.json`，通过 `item_from_config(goods_id, num)` 构造并调用 `store.bag_add()`；
   - 若在线：推 Cmd `68`（`update_goods_payload([op])`）+ 系统提示 Cmd `160`（`收到管理员发放的 {name} x{num}`）。
3. **删除/清空背包物品**：
   - 调用 `store.bag_delete()` / `clear_bag()`；
   - 若在线：重推对应页签全量包裹报文（`bag_payload(...)` 对应 Cmd `28/29/30/31/44`）。
4. **强制传送（TP）**：
   - 校验 `scene_id` 在 `scenes` 中有效，自动 `nearest_walkable(scene_id, x, y)` 纠偏防卡墙；
   - 更新 DB 坐标；若在线：复用 `activity.py` `/tp` 逻辑（`clear_aggro_for` -> 更新 `handler.scene_id/x/y` -> `release_near` -> 推 Cmd `32` `scene_payload`）。
5. **任务状态干预（接取/设为可交付/完成/删除）**：
   - 更新 `role_quests` 表；若在线：重推 Cmd `125`（`handler.quest_list()`）。
6. **封禁账号**：
   - 写入 `accounts.banned_until` + `ban_reason`，并立即 `game.kick_uid(uid, f"账号已被封禁：{reason}")`。

### 3.3 封禁与禁言拦截点
- **`server/auth/server.py`**：在 `cmd in (1, 22)` 校验密码通过后，检查 `account["banned_until"]`（`-1` 或 `> time.time()`）。命中则拒绝登录，返回 `0xFF`/`0xEA` 错误包，文案含封禁原因与解封时间（或“永久封禁”）。
- **`server/game/handlers/activity.py`**：在 `on_chat` 处理非 `/` 系统指令前，检查该角色所属账号 `muted_until`；若在禁言期内，拦截广播并仅向本人回复 Cmd `160` 系统提示（含剩余时间）。

---

## 四、配置与安全鉴权设计

### 4.1 `server/config.json` 新增配置块
```json
  "gm": {
    "enabled": true,
    "bind": "127.0.0.1",
    "port": 29080,
    "username": "admin",
    "password": "change_me_zjh_gm",
    "token_ttl_seconds": 43200
  }
```
- 支持环境变量覆盖：`ZJH_GM_USER`、`ZJH_GM_PASSWORD`、`ZJH_GM_PORT`、`ZJH_GM_BIND`（便于部署时避免明文改配置文件）。
- 仅 `POST /api/auth/login` 与静态页面 `/`, `/static/*` 免鉴权；其余全部 `/api/*` 强制校验 `Authorization: Bearer <token>`（或 `zjh_gm_token` Cookie），无效返回 `401`。
- 登录失败按 IP 做轻量限流（如 5 分钟内连续失败 10 次锁定 60 秒）。
- 所有写操作（`POST`/`PUT`/`DELETE`）强制写入 `gm_audit_logs`。

---

## 五、REST API 契约清单（`server/gm/server.py`）

统一响应格式：`{"ok": true, "data": ...}` 或 `{"ok": false, "error": "原因"}`。

| 模块 | Method & Path | 说明 |
| :--- | :--- | :--- |
| **认证** | `POST /api/auth/login` | 校验账号密码，签发 Token + 过期时间 |
| | `POST /api/auth/logout` | 注销当前 Token |
| | `GET /api/auth/me` | 返回当前登录 GM 信息与服务运行模式（同进程/离线） |
| **总览** | `GET /api/dashboard` | 在线人数、总账号/角色、服务器运行时长、场景在线分布、近期审计摘要、端口与开关状态 |
| **在线玩家** | `GET /api/online` | 当前在线会话列表（角色名/UID/场景/坐标/IP/在线时长） |
| | `POST /api/online/{role_id}/kick` | 踢下线（body: `{"reason": "..."}`） |
| | `POST /api/online/{role_id}/whisper` | 向指定在线玩家发系统私信（body: `{"text": "..."}`） |
| **账号管理** | `GET /api/accounts?q=&page=&page_size=` | 分页搜索账号 |
| | `POST /api/accounts/{uid}/ban` | 封禁/解封（body: `{"duration_minutes": 60\|-1\|0, "reason": "..."}`） |
| | `POST /api/accounts/{uid}/mute` | 禁言/解禁（body: `{"duration_minutes": 30\|-1\|0}`） |
| | `POST /api/accounts/{uid}/password` | 重置密码（body: `{"password": "..."}`） |
| **角色管理** | `GET /api/roles?q=&uid=&include_deleted=&page=&page_size=` | 分页搜索角色 |
| | `GET /api/roles/{role_id}` | 角色全量详情（基础属性、装备、背包、任务、在线状态） |
| | `PUT /api/roles/{role_id}` | 修改角色属性（等级/经验/银两/元宝/HP/MP/坐标等），在线实时推送 |
| | `POST /api/roles/{role_id}/heal` | 一键满血满蓝（在线实时推 Cmd 140） |
| | `POST /api/roles/{role_id}/teleport` | 强制传送（body: `{"scene_id": 1001, "x": 320, "y": 320}`） |
| | `POST /api/roles/{role_id}/restore` | 恢复软删角色（`deleted=0`） |
| | `DELETE /api/roles/{role_id}` | 软删角色（若在线先踢下线） |
| **背包/道具** | `POST /api/roles/{role_id}/items/grant` | 发放道具（body: `{"goods_id": 100001, "num": 5}`） |
| | `DELETE /api/roles/{role_id}/items/{bag_type}/{slot_idx}` | 删除指定格子道具 |
| | `POST /api/roles/{role_id}/items/clear` | 清空指定页签或全部背包 |
| **任务干预** | `PUT /api/roles/{role_id}/quests/{quest_id}` | 设置任务状态与进度（body: `{"state": 1\|2\|3, "progress": [0]}`） |
| | `DELETE /api/roles/{role_id}/quests/{quest_id}` | 删除任务记录 |
| **全服运营** | `POST /api/broadcast/notice` | 发送全服系统公告（body: `{"text": "...", "sender": "系统公告", "channel": 7}`） |
| | `POST /api/broadcast/grant-online` | 给当前全部在线玩家批量发道具（body: `{"goods_id": 100001, "num": 5, "notice": "..."}`） |
| **世界/怪物** | `GET /api/world/scenes` | 所有场景列表（scene_id、名称、在线人数、当前存活/总怪物数） |
| | `POST /api/world/scenes/{scene_id}/respawn` | 立即复活该场景全部死亡怪物并广播 Cmd 132 |
| | `POST /api/world/toggle` | 动态切换运行时开关（`monster_ai`、`scene_extras`） |
| **静态配置** | `GET /api/configs` | 可管理配置列表（`items.json`, `monsters.json`, `npcs.json`, `quests.json`, `skills.json`, `menus.json`）与大小/修改时间 |
| | `GET /api/configs/{name}` | 读取指定配置 JSON 原文 |
| | `PUT /api/configs/{name}` | 校验 JSON 语法 + 跑 `asset_check.verify()` -> 自动备份 `.bak_<ts>` -> 原子写盘 -> `static_conf.reload()` 热重载（若校验失败拒绝写入并返回具体错误列表） |
| **备份与日志** | `GET /api/backups` | 列出 `data/backup/` 下全部快照文件（文件名、大小、时间） |
| | `POST /api/backups/snapshot` | 立即执行 `backup.snapshot_db()` 生成新快照 |
| | `GET /api/logs/server?lines=200` | 读取 `logs/server.log` 尾部 N 行（只读，防路径穿越） |
| | `GET /api/logs/audit?action=&target_id=&page=&page_size=` | 分页查询 GM 审计日志 |

---

## 六、Web 前端界面设计（`server/gm/static/`）

- **视觉风格**：契合《醉江湖》武侠气质的**现代深色青玉墨金后台**（深靛底 `#0f1720` + 卡片 `#162230` + 青玉主色 `#2dd4bf` + 鎏金点缀 `#eab308` + 危操作朱砂红 `#ef4444`），高对比度、清晰排版、响应式支持桌面与窄屏。
- **导航结构（左侧边栏 + 顶栏状态条）**：
  1. **仪表盘**：4 张核心 KPI 卡（在线人数、总账号/角色、总银两/元宝、运行时长）+ 场景在线分布表 + 快捷全服公告输入框 + 最近 10 条审计日志。
  2. **在线玩家**：实时列表（带 5 秒自动刷新开关）、快捷操作按钮（满血、传送、私信、发道具、踢下线）。
  3. **账号管理**：搜索/分页、一键封禁（支持预设时长 10分/1小时/24小时/永久 + 原因）、解封、禁言、重置密码。
  4. **角色管理**：搜索/含已删筛选，点击角色打开右侧**角色详情抽屉**，内分 4 个 Tab：
     - *基础属性*：表单编辑等级、经验、银两、金元宝、HP/MaxHP、MP/MaxMP、坐标与一键传送/满血；
     - *背包物品*：按页签（装备/药品/材料/杂物/任务）展示格子、删除单格、下拉搜索 `items.json` 发道具；
     - *当前装备*：展示各部位装备；
     - *任务进度*：展示任务表、下拉选择 `quests.json` 干预状态或删除。
  5. **全服运营**：全服系统公告发布、给全服在线玩家群发福利道具（带二次确认弹窗）。
  6. **世界与配置**：场景列表与一键刷怪、运行时开关（怪物 AI / 场景扩展）、6 张 JSON 静态配置在线编辑器（带格式化、校验保存、错误提示）。
  7. **备份与审计**：一键打库快照、快照列表、服务端日志实时尾看（支持关键字过滤）、GM 操作审计日志查询。
- **防误操作**：踢人、封禁、清空背包、删除角色、全服群发道具、保存配置均需前端确认弹窗，且所有错误用 Toast 明确提示。

---

## 七、分阶段实施步骤（给 Codex 的执行清单）

请按以下顺序实施，每阶段完成后运行对应测试确保无回归：

1. **阶段 1：数据层与拦截逻辑**
   - 修改 `server/core/db.py`：完成 `accounts` 封禁/禁言列无损迁移、`gm_audit_logs` 建表及 §2.3 全部 `Store` 方法。
   - 修改 `server/auth/server.py` 与 `server/game/handlers/activity.py`：接入封禁登录拦截与禁言聊天拦截。
   - 跑 `python server/tests` 确保老测试 100% 通过。
2. **阶段 2：GameServer 联动接口与 GM 后端**
   - 修改 `server/game/server.py`：实现 §3.1 在线会话快照、按角色/账号查 handler、踢人、全服公告广播，以及 `GameHandler` 记录 `connected_at`。
   - 新建 `server/gm/auth.py`、`server/gm/service.py`、`server/gm/server.py`、`server/gm/run_gm.py`、`server/gm/__init__.py`。
   - 修改 `server/config.json` 与 `server/run.py`：接入 `gm` 配置项与同进程守护线程挂载。
3. **阶段 3：Web 管理后台前端**
   - 新建 `server/gm/static/index.html`、`style.css`、`app.js`，覆盖 §6 全部 7 个模块与登录页，零外部 CDN 依赖。
4. **阶段 4：自动化测试与验收**
   - 新建 `server/tests/test_gm_admin.py`，覆盖以下核心用例：
     1. 未登录访问 `/api/dashboard` 返回 `401`；错误密码返回 `401`；正确登录拿到 Token 访问成功；注销后 Token 失效；
     2. 账号封禁后，模拟客户端走 `AuthServer` 登录被拒且返回封禁原因；解封后恢复正常；
     3. 账号禁言后，模拟客户端发 Cmd `160` 聊天被拦截且不会广播给其他玩家；
     4. 在线玩家场景下：GM 修改角色银两/等级/血量、发放道具、强制传送、发全服公告、踢下线，模拟客户端实际收到对应下行包（`140`/`39`/`68`/`32`/`160`）且连接被断开；
     5. 配置热更：提交非法 JSON 或不存在的 `icon_id`/`obj_id` 时被 `asset_check` 拦截拒写；提交合法配置时自动备份并热重载生效；
     6. 备份快照接口成功在临时备份目录产出快照文件；
     7. 所有写操作均在 `gm_audit_logs` 生成对应审计记录。
   - 运行全量测试：`python server/tests`（或 `pytest server/tests`），确保**全部既有测试 + 新增 GM 测试 100% 通过**。
   - 产出简明交付报告（改动文件清单、启动方式、测试命令与结果）。
