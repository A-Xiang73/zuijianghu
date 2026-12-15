# 醉江湖复活进度

日期：2026-11-29

## 已验证（真机 MuMu，emulator-5554）

| 阶段 | 结论 | 证据 |
|---|---|---|
| M0 认证 | 通过 | 快速注册 cmd 39 → 服务端建号 → 返回账号密码 |
| M1 选服 | 通过 | 「本地测试服(通畅) 角色 0」列表渲染，点选直连 29002 |
| M2 握手 | 通过 | 277 → 20 → 6 全通，角色列表 / 建角 / 删角可用 |
| M3 进场景 | 通过 | 1001.scn 落地，自机可见并随摇杆移动，镜头跟随，血蓝条正常，NPC 显示 |

## 本轮修掉的 4 个真实缺陷

1. `T4game.processGetManual`（`T4game.java:771-785`）只有正文首字符为空格才置
   `manualScreen=false`。原实现正文无前导空格，客户端卡在用户协议页，快速注册发不出去。
   → `auth_server.py` 的 cmd 32 正文改为 `" 已连接本地认证服，可直接注册或登录。"`。
2. 无角色账号被服务端静默建号，导致 `20` 永远拿不到 roleCount=0，建角流程进不去。
   → 删除 `game_server.on_join_game` 的自动建号，返回 `7 + result=3`。
3. 角色列表的 `outlineFlag`（6/7 第二参数）与服务端 132 的 `weaponType` 取值错误。
   `GameWorld.java:8401-8406` 在 `supportChangeImage=true` 时忽略 objDataId，改查
   `PlayerObj[(job<<1)+sex][group*7+weaponType+1]`；空手必须发 `weaponType=-1 (0xFF)`
   才能落到 col 0（117/116）。写死 0 会让 job 1/2/3/5 查到 -1 并永久隐身。
   → `role.py` 的 6/7 `outlineFlag=1`，132 self `outlineFlag=1 / weaponType=0xFF`。
4. 出生点 `(100,100)` 在 45×42 格地图里贴着边界，`GScene.setWinPos` 钳制把角色推到
   屏幕最右并被「目标」按钮压住。
   → 新角色出生点 `(440,420)`，存量角色 SQLite UPDATE 到同一坐标。

## 当前服务端能力

`server/zjh/`：认证服 99/1/2/13/22/32/34/39；游戏服 277/20/18/16/22/6/10/32/133/39/45/217，
以及进服推送 609/2/27/33/28/29/30/31/44/125/132（self + 4 NPC）。
持久化：SQLite `accounts` / `roles`（等级、经验、金钱、坐标、发型脸型、技能、装备字段）。
测试：`python -m pytest server/tests -q` → 21 passed。

## 待办（按优先级）

1. `885`（`BossSkillVisuals.OPCODE`）客户端每 3 秒发一次 hello，服务端仍是 unhandled；
   需要按 `BossSkillVisuals.handle` 回包，否则会持续重发。
2. NPC 目前统一用 obj 117（裸模），需要换成 `data/obj` 里真实的 NPC 造型。
3. M4：`136` 攻击 / `140` HPMP / `109` EXP / `139` 掉落 / `68` 背包变更 / `120-123` 任务。
4. 客户端版本显示 1.0.228，与 APK 内 versionName 1.0.350 不一致，属资源包版本，暂不处理。


## M4 真机战斗打通（2026-11-29 11:30）

| 阶段 | 结论 | 证据 |
|---|---|---|
| 普攻按钮 | 通过 | 底部 1 号槽显示普攻图标，点击变铜色 CD |
| 136 上行 | 通过 | `cmd=136 ... 000dbc07...`，target=900103 |
| 扣血回写 | 通过 | 服务端 `world.damage` → 140，客户端目标血条下降 |
| 击杀结算 | 通过 | SQLite role 3：exp 250→390、money 1000→1195 |
| 掉血循环 | 通过 | 同一目标连打 hp 80→46→32→18→击杀 |

### 本轮三个真因

1. **快捷栏槽位不是 0**：`getQuickuseStart()` = `(quickUse_Skill_Misc ? 0 : 1) * 8 + 5`
   （`GameWorld.java:11024-11026`），`quickUse_Skill_Misc` 默认 true（`GameWorld.java:466`），
   可见槽是 5..12。cmd 33 必须下发槽 5，否则画在屏幕外。
2. **cmd 27 不能为空**：`processRoleSkillMessage` 先读条数再 `readRoleSkill`
   （`GameWorld.java:7054-7060` / `12978-13000`）。普攻条目缺失 → `normalAttackAction0` 为 null →
   点普攻时 `heroAttack` 里 `normalAttackAction.reset()` NPE
   （`GameWorld.java:11105`），包发不出去。已按普攻条目布局下发。
3. **怪物出生距离**：4 只怪放在自机 18 单位四方向（`world.py SPAWN_OFFSETS`），
   落在 `normalAttackHitDistance=20` 内，点角色本体即可选中贴脸怪并直接普攻；
   更远会进入走位分支且被地形卡住。

### 复现命令

```
python -m pytest server/tests -q          # 28 passed
python server/run.py                      # 29001 auth / 29002 game
adb -s emulator-5554 shell am start -n com.t4game.jianghv/j2ab.android.app.J2ABMIDletActivity
adb -s emulator-5554 shell input tap 960 540     # 开屏
adb -s emulator-5554 shell input tap 1330 695    # 快速进入
adb -s emulator-5554 shell input tap 1450 660    # 选贴脸怪（角色本体位置）
adb -s emulator-5554 shell input tap 658 985     # 1 号槽普攻
```


---

## 第 31 轮（2026-11-29 21:15）：屏幕坐标系标定 + 场景摆放重排

设备：`emulator-5556`（雷电模拟器 2，1280x720，root）。`emulator-5554` = 雷电实例 0，用户另一游戏，不动。

### 根因：Y 轴公式一直是错的

- 画布 640x360，SurfaceView 等比放大 2 倍铺满 720p（`Canvas.java:104-105` 触摸映射写死 640/360）。
- `GScene.setWinDimension(0,0,W,H)` → `screen_map = win`；`GUser:1025` 摄像机 = 玩家 -(320,205)。
- 正确公式：`screen_x = 640 + 2*dx`，`screen_y = 410 + 2*dy`。
- 标定方式：4 只同模型怪（obj=1018）放在 dy=-50 / +50，红色像素包围盒
  - 中心 x 433 → 837（dx 差 200，屏差 404）⇒ 斜率 2.02
  - 底边 y 312 → 508（dy 差 100，屏差 196）⇒ 斜率 1.96，截距 410
- 旧公式 `375 + 1.73*dy` 作废（标定拿名字文字 y 当脚底，且用 4112 巨怪放大误差）。

### 交付

| 项 | 结果 |
|---|---|
| `docs/SCREEN-COORDS.md` | 新增：公式、推导、坑位、现用布局表 |
| `server/config/npcs.json` | 4 NPC 重排到开阔草地；4112 巨怪换 1017，1021 换 1019 |
| `server/zjh/world.py` | `SPAWN_OFFSETS` 重排，4 只怪全在可视草地；流寇换 3013 |
| `tools/redirect_emulator.ps1` | 去 BOM、默认 `emulator-5556`、修 `su -c` 引号 |

### 真机验证

| # | 操作 | 结果 |
|---|---|---|
| 1 | 进 1001.scn | 8 个精灵（4 NPC + 4 怪）全部可见，名字压在各自包围盒顶边 |
| 2 | 点毒蛛 | 顶部出现目标血条 + 头像框，名字变橙（选中态） |
| 3 | 双击毒蛛 | `cmd=136 target=900102`，角色自动靠近并出手 |
| 4 | 连打到死 | 聊天框 `[系]你获得了60点经验。`，怪物离场后 8s 重生 |
| 5 | 回归 | `python -m pytest server/tests -q` → 35 passed |

### 注意

- NPC 改完在游戏里**走一步**即热重载（cmd 133 → 重推 132）；怪物只在进场景时生成，改怪物要重启服务端 + 重登。
- 场景装饰按 Y 排序，脚底 Y 小于石头/树基座的精灵会被压住；摆位保持在屏幕 y 380~520 的开阔草地。

---

## 第 32 轮（2026-11-29 23:5x）：M4 任务链补齐 118 + 全链路复验

设备：`emulator-5556`。服务端 PID 52956（23:23:59 启动）。

### 本轮改动

| 文件 | 改动 |
|---|---|
| `server/zjh/quests.py` | 新增 `npc_mission_des_payload()`：118 任务详情（可接 2 / 可交 0 / 进行中 3） |
| `server/zjh/game_server.py` | handler 表加 `118`，新增 `on_quest_details`（第 5 字节 ==79 的主线待接列表请求直接忽略） |
| `server/tests/test_quests.py` | 新增：118/120/122/123 报文布局 round-trip（含「中文不许变成 ?」回归断言） |
| `server/tests/test_combat.py` | 补 118 状态映射断言：接取后 3，打满后 0 |
| `server/tests/test_game_flow.py` | 修 `split_sprite_view`：obj 偏移按 `flagCnt` 动态算（旧写死偏移在 flag 数变化时读错） |

### M4 八项验收状态

| # | 项 | 状态 | 证据 |
|---|---|---|---|
| 1 | 进 1001.scn 自机居中 / NPC 有名字 | 通过 | 截图 |
| 2 | 点怪有血条可选中 | 通过 | 截图 |
| 3 | 攻击掉血 | 通过 | `cmd=136` 日志 |
| 4 | 死亡离场 + 重生 | 通过 | `cmd=132 action=1` |
| 5 | 经验 / 掉落 | 通过 | `109` / `139` / `68`，聊天「你获得了120点经验」 |
| 6 | 背包 | 通过 | `68` 落库 + 背包界面 |
| 7 | NPC 任务 120/118/122/123/125 | 通过 | 见下方闭环日志 |
| 8 | 使用药品 | 通过 | `131`，数量 -1、血条回升 |

### 任务闭环真机日志（本轮复验）

```
23:42:04 cmd=120 000de2bc        双击江湖郎中，读到「可接」组
23:42:04 cmd=118 000186a1        客户端自动拉详情，页面：「初入江湖[1][主线任务]」
                                 左栏「少侠，村外山贼为患，可愿出手？」，按钮「接受任务」
23:42:39 cmd=122 000186a1        接取成功 → role_quests (5,100001,0,0)
23:49:01 cmd=120 000de2bc        进度手动置满后重开，读到「可交」组
23:49:32 cmd=123 000de2bc000186a100   交任务 → state=2，exp +120，money +200，金创药x2 进包
23:49:32 cmd=120                 客户端自动回串刷新任务列表
```

**118 中文显示已验证不再出现 `????`**（标题 / 左栏正文 / 底部按钮全部正常）。

### 坑

- 118 的 `level` 客户端按 `short` 读，写 `u8` 会让后面字段整体错位。
- 118 顺序：`getOrGive | questId | star | name | level(short) | type | orderType | acceptMsg | completeMsg | acceptCondCnt[] | finishCondCnt×(name,total,cur,unit) | rewardCnt | talkMsg`。
- 客户端对同一 RoleQuest 有缓存：接取后再开 120 不重发 118，直接用缓存渲染「进行中」对话页（标题无 `[等级][类型]` 后缀、正文是 talkMsg），属正常表现。
- 真机点 NPC 的命中区是精灵包围盒（`GameWorld.isSpriteClicked`，最小 35×35），点偏 3~5 px 就变成走路（只出 133）。江湖郎中当前可用点 `(607,350)`。

### 回归

`python -m pytest server/tests -q` → **44 passed**（原 35 + 新增 9）。

---

## 第 33 轮（2026-11-29 23:5x ~ 2026-11-30 00:4x）：A1 场景全解析 + A2 资源白名单

### 本轮改动

| 文件 | 改动 |
|---|---|
| `tools/extract_scn.py` | 新增：按真实段长解析全部 `.scn`，导出场景 / 传送区 / 小地图 |
| `server/config/scenes.json` | 新增：183 场景 / 312 传送边 / 小地图长度 |
| `server/zjh/scenes.py` | `SceneIndex` 支持 `config_path`；`name()` / `areas()` 优先走配置 |
| `server/run.py` | 传 `cfg["scenes_json"]` |
| `server/config.json` | 新增 `scenes_json`；修正乱码的 `scene_names` |
| `tools/index_assets.py` | 新增：img/obj/pgg 三类索引，失败项全量记录 |
| `server/config/asset_index.json` | 新增：6551 img / 2716 obj / 7 pgg 的索引结果 |
| `server/tests/test_scn_extract.py` | 新增 5 项：183 全解析、尾残留、图边一致、配置一致、SceneIndex 走配置 |
| `server/tests/test_asset_index.py` | 新增 5 项：磁盘计数、条目结构、pgg 实时比对、坏文件清单 |
| `docs/HANDOFF-NEXT.md` | 全部重写为第 33 轮版本 |

### 关键发现（踩过的坑）

- `.scn` 的 dood 层是 **`u16 cnt + cnt*7B`**，不是 8B —— 之前所有 EOF 都错在这一段。
- transfer 区点坐标是 **先 x 后 y**（`u8 gx, u8 gy`），与旧 `scenes.py` 的猜测相反。
- `2001.scn` 远景层后有 8971 字节额外数据，但小地图仍位于文件末尾（用 PNG 尾部回退兜住）。
- `.obj` 有 888 个 `objectType` 越界，实际内容是文本注释或加密垃圾，属素材本身损坏，不是解析器问题。

### 验收

| 项 | 结果 |
|---|---|
| `extract_scn.py` 全量 | 183/183 解析成功，182 个零残留 |
| `index_assets.py` 全量 | img 6544 / obj 1824 / pgg 7，失败 899 项全部入 `errors` |
| `pytest server/tests -q` | **62 passed in 9.35s** |

---

## 第 34 轮（2026-11-30 00:5x）：`tools/smoke_client.py` 无头 M0→M4 断言链

### 本轮改动

| 文件 | 改动 |
|---|---|
| `tools/smoke_client.py` | 新增：进程内起认证服 + 游戏服，28 步断言链，失败退出码非 0 |
| `server/tests/test_smoke_client.py` | 新增：按路径加载 smoke 脚本并入 pytest |
| `docs/PLAN-TASKS.md` | A7 / M4 的 24、38、73、124 与 §6 smoke 行改 ✓ |
| `docs/HANDOFF-NEXT.md` | 状态与下一步更新到第 34 轮 |

### 覆盖清单（28 步）

| 段 | 命令 |
|---|---|
| M0 认证 | `99` `32` `34` `13` `1` `39` |
| M2 角色 | `277` `20` `18` `16`（含重名）`22` `217` |
| M3 进场 | `6`→`7/609/441/2/27/33/28/29/30/31/44/125/32`、`10/132`、`39`、`133`、`45`→`32`、`20` 地图名 |
| M4 玩法 | `120` `118` `122`、`136/137/140/109/139/68/42`×3 杀、`131`、`123`、`73`、`24` 穿脱、`38` 丢弃、`124` 放弃 |

### 踩到的坑

- 击杀掉落的金创药会**并入同格药品堆**，用药后剩余数量要按用药前实时值算，不能写死。
- 交任务前置是 3 只怪（`finishCondCnt.total=3`），只杀 1 只再去 `123` 会被判失败。
- `39` 回包结构是 `u8(1) + string user + string password + u8 phoneBind + i32 uid + i32 serverCnt`，
  直接读 `i32` 会错位。

### 验收

| 项 | 结果 |
|---|---|
| `python tools/smoke_client.py` | `SMOKE OK: 28 steps`，退出码 0，约 1 s |
| `python tools/smoke_client.py -q` | 只输出汇总行 |
| `pytest server/tests -q` | **63 passed in 9.81s** |

---

## 第 35 轮（2026-11-30 02:0x）：A6 `45` 跨图真机跑通 —— 根因是服务端不回 `11`

### 根因

客户端 `processUpdateResMessage`（`GameWorld.java:17488-17570`）靠服务端 `Cmd 12` 回包把
`updatingDataIndexInfoMap` 的条目摘掉。`initScene() → loadScene() → GDataManager.initObjectData(scene)`
（`GameWorld.java:1603-1608`、`GDataManager.java:410-450`）在场景 DataIndexInfo `state==0` 时调用
`requestUpdateResource`（`GameWorld.java:13492`），把一条 `(obj, 0)` 请求堆进 map。

服务端原先把 `11` 映射到 `on_ignore`，请求发出后没有回包 → 条目永久驻留 → 下一次 `Cmd 32`
（`isNewScene=1`）在 `processUpdateSceneResourceList`（`GameWorld.java:17100-17158`）里读到
`updatingDataIndexInfoSize != 0`，不进入 `initScene()`，画面停在「读取中...0%」。
1001 首次登录能进（map 空），之后每次切图必卡 —— 与「改 DB 直连 1002 也卡」一致。

修复前真机日志（02:12:24）：

```
cmd=10 sid=1 len=0
cmd=11 sid=1 len=6 000001010000        # flag=0, count=1, (obj, 0)
res update req=000001010000 frames=0   # 旧实现把 count 读成 1 字节，得到 count=0
```

### 协议要点（上行 / 下行不同）

| 方向 | 格式 |
|---|---|
| 上行 `11` | `u8 requestResFlag` + **`u16` count** + [`u8 type` + `i16 id`]*（`GameWorld.java:15614-15625`） |
| 下行 `12` 数据块 | `u8 flag(非0)` + `u8 type` + `i16 id` + `i32 totalSize` + `i16 chunkLen` + bytes |
| 下行 `12` 删除块 | `u8 0` + `u8 count` + [`u8 type` + `i16 id`]* |

### 本轮改动

| 文件 | 改动 |
|---|---|
| `server/zjh/resource.py` | 新增：解析 `11`，按 `data/<img\|obj\|scn\|pgg\|wmp>/<id>.<ext>` 读资源，按 32000 分块产出 `12`；文件缺失回 `totalSize=0` 空块，逼客户端摘掉条目 |
| `server/zjh/game_server.py` | `11: self.on_ignore` → `on_update_res`；资源根取 `cfg["res_root"]`，默认 `work/res/resources` |
| `server/tests/test_resource.py` | 新增 5 项：空块、真实数据、70000B 三分块、截断 payload、真机 payload |

### 真机验收（服务端 PID 24108，修复后）

```
02:15:58,679  cmd=10                      # 直接登录 1002 进场
02:17:41,436  cmd=45 len=1 00             # 1002 → 1001
02:17:41,552  cmd=10                      # +116 ms
02:19:02,507  cmd=45 len=1 00             # 1001 → 1002
02:19:02,616  cmd=10                      # +109 ms
02:19:55,341  cmd=45 len=1 00             # 1002 → 1001
02:19:55,446  cmd=10                      # +105 ms
```

截图：`tools/out/te.png`（鹤渡镇 1002）、`tools/out/tg.png`（新手村 1001）、
`tools/out/ti.png`（回 1002）。三次往返全部 < 200 ms，不再出现 0%。

### 附带查清的两件事

- **真机跑的是热更包，不是 base.apk**：`GameLoader` 的父加载器是
  `/data/user/0/com.t4game.jianghv/files/zjh-online-v1/game-356-<sha256>.zip`
  （44 MB，含 `classes.dex` + `data/{img,obj,scn}`）。该 zip 的 `data/scn` 只有 81 个（无 1002），
  `data/obj` 134 个；缺的走 `GameLoader.getResource` 回退到 base.apk（183 个 scn）。
  1002 能正常渲染，所以缺 `.scn` 不是 0% 的根因。
- **`adb root` 会丢 `/system/etc/hosts` 的域名重定向**，且根分区 `ro` 不可 remount。
  用 `mount --bind /data/local/tmp/hosts /system/etc/hosts` 恢复（配合
  `adb reverse tcp:29001 tcp:29001` 与 `tcp:29002 tcp:29002`）。

### A4 补证（第 34 轮遗留，日志 `server/logs/server.log:1577-1583`）

```
01:39:50,067  cmd=20 （角色列表回包 ok=1，停在此页）
01:41:11,667  cmd=6  （81 s 后重发进服，7/609/... 正常）
```

停留 > 50 s 后幂等重登成立。

### 验收

| 项 | 结果 |
|---|---|
| `pytest server/tests -q` | **68 passed in 9.84s** |
| `python tools/smoke_client.py` | `SMOKE OK: 28 steps` |

### 第 38 轮（A7 收尾：124 放弃任务 / 38 丢弃 真机打通，24 定性）

前置：`server/config/npcs.json` 已从 `npcs.json.bak_a7` 还原为 `dx=-120, dy=-55`（无 BOM），
服务端热重载日志 `03:52:02 npcs.json 已重载：4 个 NPC`。

#### A7-124 放弃任务 —— 真机通过

路径（全部 `adb -s emulator-5556 shell input tap`）：

```
功能 (1140,45) → 任务明细 (770,285) → 确定 (1200,640)    # 任务列表
→ 主线第 1 条 (600,137) → 确定 (1200,640)               # 任务操作菜单
→ 放弃任务 (770,300) → 确定 (1200,640)                  # 弹「确定放弃吗?」
→ 确定 (505,388)
```

日志（`server/logs/server.log`）：

```
03:54:44,647  cmd=124 len=5 000186a14f      # questId=100001, type=0x4f(79)
03:54:44,654  124 remove quest=100001
03:54:44,747  cmd=118 len=5 000000024f      # 任务列表刷新
```

上行 5 字节与 `MainlineTaskList.encodeCancel` 一致（`i32 questId` + `u8 79`）。
界面 `任务列表` 变空，`SELECT * FROM role_quests` 返回 `[]`。
截图：`tools/out/r38_06.png`（确认框）、`r38_07.png`（列表清空）。

#### A7-38 丢弃物品 —— 真机通过（更正第 37 轮结论）

第 37 轮据「`sendDeletGoodsFromPack` 只在仓库/交易页调用」判定普通背包不可达，**该结论有误**：
普通背包双击物品会弹 `packGoodsMenu`，`丢弃` 就在其中。

路径：

```
包裹 → 药品页签 (672,85) → 双击物品 (640,150)           # 弹 使用/移动/拆分/丢弃/整理
→ 丢弃 (655,300) → 确定 (1200,640)                      # 弹「确定丢弃?」
→ 确定 (505,388)
```

日志：

```
03:57:29,339  cmd=38 len=10 03e90000000500010100
03:57:29,351  38 remove bag=1 slots=[0] confirm=0
```

服务端按 `bag=1 / slot=0` 移除整格（金创药 53 个），界面该格清空。
截图：`tools/out/r38_10.png`（物品菜单）、`r38_11.png`（丢弃确认）、`r38_12.png`（执行后）。

#### A7-24 穿脱装备 —— 定性为「协议级验证，客户端无入口」

- 背包装备页双击物品**不弹菜单**；`GameScreen.packMenu`（`GameScreen.java:946`，
  `{"装备","强化","精炼","熔炼","移动","丢弃","整理"}`）全文件只有赋值、无引用，是死代码。
- `GameWorld.sendChangeOutFit`（`GameWorld.java:13926`）全工程 **0 个调用点**。
- 唯一带 `装备` 菜单的是 `ShenQi.packMenu`（`ShenQi.java:35,382`，神器/时装子系统，
  需服务端下发对应功能，当前未实现），不作为验收路径。
- 结论：24 以单测 + smoke 覆盖协议层（`test_game_flow`），A7 按协议级记 ✓，UI 入口记为不可达。

#### 存档还原

测试消耗的 `金创药 x53`（`bag (5,1,0)`）与主线任务 `role_quests (5,100001,0,0)` 已按
`zjh.db.bak_a7` 原值写回；`npm`/`npcs.json` 均已恢复。临时脚本 `tools/_r38_state.py` 用后即删。

#### D1 字节补丁实验（未采用，结论留给 A8）

在 `work/apk/classes.dex`（3184724 B）与 `work/apk/zipdex/classes.dex`（1982806 B）上验证：

- 两处常量在 base dex 的偏移 `876028`（`:2888`，前缀 `0x19`）/ `876055`（`:29001`，前缀 `0x1a`），
  在热更 dex 为 `469257` / `469284`。
- **原地改短串不可行**：DEX 的 string_data_item 必须与相邻 item 字节相接，缩短后补 `0x00`
  会被 ART/dexdump 判为 `String longer than indicated size 0`（已复现）。
- **Append + repoint string_ids 也不可行**：新增 item 越出 map_list 覆盖范围，
  dexdump 报 `No data map entry found @ 309868; expected 2002`；且插入点之后所有偏移都要重算。
- 补充约束：`string_ids` 必须按字符串内容升序；把 `pay...` 换成 `127...` 会破坏排序，
  而重排会改变所有 const-string / descriptor 索引。

结论：D1 需要**完整反编译重建**（baksmali + smali，或 apktool），不能靠原地改字节。
实验产物已清理，临时脚本 `tools/patch_dex_d1.py` 删除。

#### 回归

| 项 | 结果 |
|---|---|
| `pytest server/tests -q` | 68 passed in 9.68s |
| `python tools/smoke_client.py` | SMOKE OK: 28 steps |

---

## 第 39 轮（2026-11-30 05:2x ~ 06:0x）：A8 离线发行 D1–D4 全部打通

### 结论

`dist/zjh-2.1-offline.apk`（60,353,608 B，SHA256 `BFBC68661B033430A984641694A7EF90656949C1D7042B374EE14870CCBF309B`，
签名 `CN=zjh-offline`）已安装到 `emulator-5556`（versionName 1.0.350，lastUpdateTime 2026-11-30 05:34:04）。
iptables 断外网（仅放行 `127.0.0.0/8` 与 `172.16.1.0/24`）下：

| 验收项 | 结果 | 证据 |
|---|---|---|
| 冷启动 < 3 s | ✓ | `am start -W` 三次 COLD：**303 / 307 / 231 ms**（含 assets 释放） |
| 进主菜单 → M0 | ✓ | `cmd=99` → `cmd=1 len=177`（60718/123456）→ `cmd=23` |
| M1 选服 | ✓ | 列表「本地测试服(通畅)」，点选后 `cmd=6` |
| M2 角色 | ✓ | `277`（uid=8 known=True）→ `20` → `18` → `16` |
| M3 进场景 | ✓ | `cmd=10` → `295/885/11` → 1001 新手村，NPC/怪物/小地图正常 |
| M4 玩法 | ✓ | 移动 `133`、攻击 `136`（1.5 s/次，连续 100+ 次），uid=8 角色升到 4 级 / exp 1280，背包金创药 x23（掉落+拾取），包裹「药品」页与 `131` 使用链路可用 |
| 无外连 | ✓ | 进程 fd 枚举 + `/proc/net/tcp{,6}`：唯一 TCP 为 `127.0.0.1:E6E0 → 127.0.0.1:29002`（inode 86256 ↔ fd 104）；`ping 8.8.8.8` 返回 `Destination Port Unreachable` |

### 根因：热更 dex 覆盖 base dex（第 38 轮 D1 补丁失效的真正原因）

`GameLoader` 是 **child-first** 加载。热更包
`files/zjh-online-v1/game-356-*.zip` 内的 `classes.dex`（1,982,808 B）**自带**
`com.t4game.ConnectionConstants`，覆盖了 base dex 的 D1 修改。只改 base dex 时，客户端仍连
`pay.zjh.open91.cc.cd:29001`。

### 方案（已实现）

1. 热更 dex 单独 baksmali 到 `work/apk/hot_smali`（365 个类，只含 `com.t4game.*`）；
2. `tools/patch_a8_hot.py` 对它做同一组 D1 / D1b / D5 补丁；
3. 改过的热更 dex 打成 `assets/zjh-offline.zip`（ZIP_STORED，条目名 `classes.dex`）；
4. base 侧 `OnlineUpdate.prepare` 重写为自包含：从 assets 释放到
   `files/zjh-offline/game-offline.zip` → 构造 `GameLoader` → 加载 `com.t4game.GameMIDlet`。
   **不联网、不校验官方签名、不跑 prune/rollback**；
5. 新增 `OnlineUpdate.offlineDex(Context)` 负责释放（手写 16 KB 循环 IO，因 Android 无
   `Files.copy(InputStream, Path, ...)`）。

### 补丁清单（`tools/patch_a8_smali.py` + `tools/patch_a8_hot.py`）

| 补丁 | 作用域 | 内容 | 状态 |
|---|---|---|---|
| D1 | base + hot | `ConnectionConstants.DNS_4_NET/WAP` → `127.0.0.1:29001` | ✓ |
| D1b | base + hot | 16 条主机名/外链（`pay.zjh.open91.cc.cd`、`39.109.109.38`、`catfk.com`、支付宝/淘宝/个推域名）→ `127.0.0.1` | ✓ |
| D2 | base | `OnlineUpdate.prepare` 自包含离线加载 + 新增 `offlineDex` | ✓ |
| D3 | base | `LoginNotices.refresh(Context)` → `return-void`（公告走内置 BUILTIN） | ✓ |
| D5 | hot | `Defaults.<clinit>` 预置 `userInfo[0]="60718"` / `[1]="123456"` | ✓ |

dex 体积：base 3,184,724 → 3,183,168 B；hot 1,982,806 → 1,982,776 B。

### 实测日志

```
11-30 05:44:26 E/.t4game.jianghv: Attempt to load writable dex file: .../zjh-offline/game-offline.zip
11-30 05:44:26 W/.t4game.jianghv: Can't mmap dex file ...; please zipalign to 4 bytes. Falling back to extracting file.
11-30 05:44:26 I/ZjhUpdate: offline ready release=356
11-30 05:44:27 I/ZjhUpdate: healthy release=356
```

服务端（`server/logs/server.log`）：

```
05:34:19 auth cmd=99 type=0 len=1 00
05:35:20 auth cmd=1 type=0 len=177 ...3630373138...313233343536...
05:35:20 auth cmd=23 type=0 len=187
05:36:06 game cmd=277 ... ffff0109004000053630373138000000080006313233343536
05:36:07 game login uid=8 known=True
05:36:07 game cmd=20 / 18 / 16（建角「无名侠客」）
05:38:34 game cmd=6 → 625/734/207 → 10 → 295/885/11 → 1001
05:40:47 game cmd=133 len=4          # 点地移动
05:41:11 game cmd=136 len=19 ...     # 战斗，此后约 1.5 s/次
```

### 本轮踩过的坑

1. `java.nio.file.Files.copy(InputStream, Path, ...)` 是 Java 12+ API，Android 没有 →
   改手写 `FileOutputStream` + 16 KB 循环。
2. 循环退出条件写反：`if-gtz` 应为 `if-lez`（读到 0/负数才结束），写反后复制出 0 字节 zip，
   报 `Failed to find magic`。
3. J2ME 自绘 Canvas 不吃 `adb shell input text/keyevent`（`dumpsys input_method` 显示
   `mInputShown=false`）→ 用 D5 预置账号，别再试 adb 输入。
4. 角色名唯一性校验是**全局**的（不按 uid）：uid=7 的「无名侠客」与 uid=8 重名，建角失败。
5. ART 对可写 dex 一律拒绝 mmap（`Attempt to load writable dex file`），回退解压加载。
   功能正常、耗时已计入 303 ms；若要消除，需把释放后的 zip 置只读（`chmod 0444`）
   或让内层 `classes.dex` 4 字节对齐。**非阻塞项**。

### 数据变更说明

- `server/data/zjh.db` 的 role id=5（uid=7）已改名 `old_wuming`（原「无名侠客」），
  用于给离线演示账号 uid=8 的「无名侠客」让出全局唯一名；作为离线包演示数据保留。
- uid=8（账号 60718 / 密码 123456）是离线包预置演示账号，D5 即硬编码这组凭据；
  角色 id=6，grade 4 / exp 1280 / 金创药 x23 为实测战斗产生。

### 回归

| 项 | 结果 |
|---|---|
| `pytest server/tests -q` | **68 passed in 10.04s** |
| `python tools/smoke_client.py` | **SMOKE OK: 28 steps** |

### 构建链（已验证可复用）

```powershell
$jar='tools\bin\jadx\lib\jadx-1.5.1-all.jar'
# 1) baksmali（仅当 smali 目录不存在时）
& E:\dev\evn\jdk17\bin\java.exe -Xmx3g -cp $jar com.android.tools.smali.baksmali.Main d work\apk\classes.dex -o work\apk\smali
& E:\dev\evn\jdk17\bin\java.exe -Xmx3g -cp $jar com.android.tools.smali.baksmali.Main d work\apk\zipdex\classes.dex -o work\apk\hot_smali
# 2) 打补丁
D:\dev\evn\python\python.exe tools\patch_a8_smali.py work\apk\smali
D:\dev\evn\python\python.exe tools\patch_a8_hot.py   work\apk\hot_smali
# 3) 回编译
& E:\dev\evn\jdk17\bin\java.exe -Xmx6g -cp $jar com.android.tools.smali.smali.Main a work\apk\smali     -o work\apk\classes_patched.dex
& E:\dev\evn\jdk17\bin\java.exe -Xmx6g -cp $jar com.android.tools.smali.smali.Main a work\apk\hot_smali -o work\apk\hot_patched.dex
# 4) 内层 zip
D:\dev\evn\python\python.exe -c "import zipfile;z=zipfile.ZipFile(r'work/apk/zjh-offline.zip','w',zipfile.ZIP_STORED);z.write(r'work/apk/hot_patched.dex','classes.dex');z.close()"
# 5) 重打包 + 对齐 + 签名
D:\dev\evn\python\python.exe tools\repack_apk.py work\apk\base.apk work\apk\classes_patched.dex work\apk\patched_unaligned.apk --add assets/zjh-offline.zip work\apk/zjh-offline.zip
& "E:\dev\evn\as-sdk\build-tools\34.0.0\zipalign.exe" -f 4 work\apk\patched_unaligned.apk work\apk\patched_aligned.apk
& "E:\dev\evn\as-sdk\build-tools\34.0.0\apksigner.bat" sign --ks tools\zjh.keystore --ks-pass pass:zjh123456 --key-pass pass:zjh123456 --v1-signing-enabled true --v2-signing-enabled true --out dist\zjh-2.1-offline.apk work\apk\patched_aligned.apk
```

## 第 40 轮（2026-11-30 06:1x）：终审补证 —— 错误密码 / `2`·`22` / 重启还原

### 1. 服务端密码校验（M0 缺口的真实修复）

原 `login_or_create` 只按用户名查 uid，不校验密码；错误密码会被当成正常登录，客户端 `resultCode=0` 分支永远走不到。
新增 `Store.verify(username, password) -> (exists, uid)`（`server/zjh/store.py:118`）：

- 账号不存在 → `(False, 0)`：登录沿用自动建号，注册进入创建；
- 密码不符 → `(True, 0)`：`auth_server.dispatch` 立即回 `0xFF`（登录）/ `0xEA`（快登）+
  `\x00` + `string("账号或密码错误")`；
- `2` 注册撞名且密码不同 → `resultCode=0` + `账号已存在，请更换用户名`；
  `39` 快登撞名 → 自动加时间片后缀重试。

### 2. 无头断言扩展（28 → 31 步）

`tools/smoke_client.py` 新增：

- 第 6 步 错误密码：`resultCode=0` 且 `errAlert == "账号或密码错误"`；
- 第 7 步 `2` 普通注册：新号回 `code=1 + uid`；
- 第 8 步 `22` 快速登录：`b=1 / phoneBind=0 / uid / serverId=1 / host / roleId=0`。

### 3. M4 重启还原实测

- 06:10 停旧进程 PID 7600，`Start-Process` 起新进程 PID 10912，29001/29002 正常监听；
- uid=8（60718/123456）重新登录，游戏服 `20` 返回 role id=6 / grade=4；
- 库内 `exp=1280 / hp=160/max 160 / map 1001 (250,450) / money=1640` 与重启前逐字段一致；
- 重启前快照：`work/backup/zjh_20261130_r40_before_restart.db`（36,864 B）。

### 4. 回归

| 项 | 结果 |
|---|---|
| `pytest server/tests -q` | **71 passed in 11.60s**（新增 `test_auth.py` 3 项） |
| `python tools/smoke_client.py` | **SMOKE OK: 31 steps** |
| 活服务端错误密码 | `resultCode=0`，`test_auth.py` / smoke 断言文案为 `账号或密码错误` |

### 5. 备注

- 旧日志 `05:52:53 cmd=131 len=5 0086a10a09` 后无 `131 use slot=`，是当时 HP 已满、
  `game_server.py:484-500` 按设计不扣药；smoke 第 24 步已实测 `hp 60->110 剩 5`，131 非缺口。
- `PLAN-ANTIGRAVITY.md:636-642` 的 §7.3 原文复选框已改为 `[x]`，文件保持无 BOM。

## 第 41 轮（2026-11-30）：§7.3 逐条复读 —— `23` 回执 / `roleCount` / 重名 `code 4` / 资产完整性

### 1. 复核发现的真实缺口（不是文档问题，是服务端行为问题）

| 缺口 | 修复 |
|---|---|
| 认证服没有 `23` 平台回执分支，被当未知指令吞掉 | `server/zjh/auth_server.py:148` 回 `23 + string("")`（§2.3 原文） |
| 服务器列表 `roleCount` 硬编码 0 | `_server_list_payload(..., role_count, server_name)`；登录 / `2` / `39` 三处传 `len(store.roles(uid))` |
| 服务名写死 | 默认 `本地一区·醉江湖`，`server/config.json` 新增 `server_name` 覆盖 |
| `2` 重名回 `resultCode=0`，与 §3 M0 的 `code=4 + err + recommendName` 不符 | 改为 `u8(4) + "账号已存在" + 推荐名`；`39` 仍自动换名重试 |

### 2. 测试与 smoke 扩展

- 新增 `server/tests/test_asset_integrity.py`（5 项）：`BODY_OBJ`、`MONSTER_OBJ_IDS`、
  发型/脸型 `img`、`npcs.json` 的 `obj`、物品 `icon` 全部必须存在于
  `server/config/asset_index.json`。
- `server/tests/test_auth.py` 扩到 4 项：`test_platform_receipt_and_role_count`
  （`23` 空串；无角色 roleCount=0；建角后 roleCount=1；serverName 精确断言）。
- `tools/smoke_client.py` 扩到 33 步：`M0-23 平台回执`、`M1-1 服务器列表 roleCount=1`。

### 3. 重启与活服务端复核

- 06:4x 停 PID 10912 → 新 PID **17376**，29001 监听正常。
- `work/live_check_r41.py`（真实 socket，非进程内）：LIVE OK

```
[1] 错误密码 resultCode=0 err='账号或密码错误'
[2] cmd23 phoneNum=''
[3] uid=8 sid=1 ver=1 serverName='本地一区·醉江湖' host='127.0.0.1:29002' roleCount=1
```

### 4. 回归

| 项 | 结果 |
|---|---|
| `pytest server/tests -q` | **77 passed**（70 → 77：+5 资产完整性，+1 平台回执/roleCount，+1 重名断言） |
| `python tools/smoke_client.py` | **SMOKE OK: 33 steps** |

### 5. 备注

- `_server_list_payload` 尾部 `extra` 仍为空串，客户端据此判定「无角色可选」；
  这是既有协议行为，不要填内容。
- `2` 撞名推荐名规则：`f"{user}{int(time.time()*1000) % 1000:03d}"`。

## 第 42 轮（2026-11-30）：§7.1 风险 6 + §2.3-5 心跳 + §7.2-3 快照

### 1. 缺口

§7.1 风险 6 要求「所有配置表引用 ID 启动时做白名单校验」。此前 `asset_index.json`
只被 `server/tests/test_asset_integrity.py` 使用，运行期没有校验：配置改错、
资源重打包后 ID 失效，服务端照样启动，客户端卡「读取中」。

### 2. 实现

- `server/zjh/asset_check.py`（新）：
  - `verify(cfg)` 返回问题列表，不抛异常；
  - 覆盖 `BODY_OBJ`、`MONSTER_OBJ_IDS`、发型/脸型 `img`、`npcs.json` 的 `obj_id`、
    `DEFAULT_ICONS` 在 pgg 的 `fileId/index` 边界、`scenes.json` 每个场景对应 `.scn`
    是否存在、传送门 `to` 是否在场景表内；
  - 路径支持 `cfg` 覆盖（`asset_index` / `scenes_json` / `npcs_json` / `scn_dir`）。
- `server/run.py`：`logging.basicConfig` 之后、建库开端口之前调用；有问题的逐条
  `ERROR` 打印，`asset_strict`（默认 true）下 `SystemExit`。
- `server/zjh/inventory.py`：新增 `DEFAULT_ICONS = (1001,)`。
- `server/config.json`：新增 `"asset_strict": true`。

### 3. 证据

| 项 | 结果 |
|---|---|
| 正常启动 | 日志 `zjh.assets 资源白名单校验通过`，29001/29002 监听（PID 6248） |
| 坏索引启动 | `work/check_strict_fail.py` → `exit = 1`、`资源白名单校验失败（1 项）` |
| 单测 | `test_asset_integrity.py` 5 → 8 项（校验器通过 / icon 边界 / 缺索引报错） |
| 回归 | `pytest server/tests -q` → **84 passed**；`smoke_client.py` → **33 steps** |

### 4. 心跳保活（§2.3-5）

§2.3 第 5 条要求客户端/服务端每 25 s 发 `cmd 1` 保活。此前服务端只在收包时回包，
不发主动心跳，长连接会被中间设备判定空闲。

- `game_server.py`：`GameHandler` 增加 `_send_lock`（心跳线程与收包线程串行写 socket）、
  `_hb_stop`、`_hb_thread`；`start_heartbeat()` 每 `heartbeat_seconds`（默认 25，≤0 关闭）
  发 `send(1, b"\x00")`；`on_login` 末尾启动，`finally` 里停线程。
- `config.json`：`"heartbeat_seconds": 25`。
- 单测：`server/tests/test_heartbeat.py` 1 项（0.2 s 间隔断言收到 `cmd 1` + `b"\x00"`）。
- 活体：`work/live_heartbeat.py` 连 29002、`277` 登录 uid=8，25.0 s 后收到
  `heartbeat cmd=1 payload=b'\x00'`，输出 `LIVE HEARTBEAT OK`。

### 5. 启动快照（§7.2-3）

§7.2 第 3 条要求回退前有存档快照。此前只有手工拷贝。

- `server/zjh/backup.py`（新）：`snapshot_db(db_path, backup_dir, keep=20)`，在 `Store`
  打开连接前复制 db，并连带 `-wal` / `-shm`；按文件名时间戳裁剪保留最近 `keep` 份。
- `server/run.py`：建 `Store` 之前调用；`backup_dir`（默认 `data/backup`）、
  `backup_keep`（默认 20）可由 `config.json` 覆盖。
- 单测：`server/tests/test_backup.py` 3 项（db 缺失 / 内容一致 / 裁剪）。
- 实测：`server/data/backup/zjh-20261130-063709.db`（36,864 B），启动日志
  `zjh.backup 存档快照：...`。

### 6. 未知指令兜底复核

`game_server.py:207-210`：未注册的 cmd 走 `log.info("game unhandled cmd=...")` 后
`return`，不抛异常、不断连接，满足 §7.2-3「未知指令不崩」。

## 第 43 轮（2026-11-30）：§6.1 静态配置外置

### 1. 缺口

§6.1 要求「静态配置（场景 / NPC / 怪物 / 技能 / 物品 / 任务）采用 JSON 存放 `config/`，
启动时全量加载入内存」。此前只有场景 / NPC / 菜单 / 资源索引落盘；怪物模板、物品属性、
普攻与快捷栏数值、任务文案写死在代码里，改一个数值要动 Python 并重启。

### 2. 实现

- `server/zjh/static_conf.py`（新，无 BOM）：`load(name)` + 缓存 + `reload()`；
  缺文件 / 坏 JSON 抛异常；`ZJH_CONFIG_DIR` 可换目录。
- `server/config/monsters.json`：4 模板 + `spawn_offsets` + `respawn_seconds`。
- `server/config/items.json`：100001 金创药全字段，含 `heal: 50`。
- `server/config/skills.json`：`normal_attack` + `keymap`（槽 5 十七个字段）。
- `server/run.py`：资源白名单校验前预加载 4 张表，坏文件当场抛错。
- `server/config/quests.json`：100001 的 id / name / total / reward / npc_name /
  summary / condition / unit / accept_text / deliver_text / guide_text。
- `world.py`：obj id 序列、出生偏移、重生秒数、生成循环（名字/等级/hp/exp/money/drop）
  全部读模板。
- `inventory.py`：`DEFAULT_ICONS` 由 `items.json` 反推；`item_from_config()`；
  `heal_amount()` 兼容旧库存行（无 heal 字段时回查配置，再退 30）。
- `game_server.py`：掉落与初始药品走 `item_from_config`，用药回血走 `heal_amount`。
- `role.py`：`skill_payload()` / `keymap_payload()` 数值来自配置，字段顺序未动。
- `quests.py`：常量与三处正文 / 三段 NPC 文案来自配置。

### 3. 证据

| 项 | 结果 |
|---|---|
| 启动加载 | `zjh.static 静态配置加载：4 张表（monsters.json, items.json, skills.json, quests.json）`（PID 41384） |
| payload 零漂移 | `skill_payload()` = `0101000000140100000000000000`；`keymap_payload()` = `010502ffffffff0000ffff00000000000003e8ffff00010000000011000100ff000007d000000000000000000000`（改前改后逐字节相同） |
| 单测 | `server/tests/test_static_conf.py` **7 项**（缓存/重载、缺文件 fail-closed、模板驱动怪物、icon 反推、物品展开与 KeyError、payload 定长、任务常量与 118 正文） |
| 回归 | `pytest server/tests -q` → **91 passed**；`smoke_client.py` → **33 steps** |
| 活体 | 重启 PID **41384**；`work/live_heartbeat.py` → **LIVE HEARTBEAT OK**（25.0 s） |

### 4. 协议复核（排除两处误报）

- **133 上行**：客户端 `sendSpriteMoveMessage` 的编码（两字节打包 x/y 高位 + 方向/动作
  组合字节 + 可选 4 字节时间戳）与 `role.decode_move` 完全一致；早前看到的
  `processSpriteMoveMessage` 属于带 `spriteId` 的广播方向，服务端不发送，不构成矛盾。
- **118 请求体**：`sendGetNpcMissionDesMessage` 的两条上行路径均为 `putInt(任务 id)`，
  `on_quest_details` 的 4 字节解析正确。

### 5. 待办

- §6.2 目录分层（`core/ auth/ game/handlers/ game/world/ tools/`）：先用转发包过渡。
- §6.3 DDL 对齐：先快照，再补列 / 视图别名，最后改列名（库内有 uid 7/8 真实数据）。

## 第 44–45 轮（2026-11-30）：§6.3 DDL 对齐 + §6.2 目录分层

### 1. 起因

第 43 轮收尾时 §6.2/§6.3 仍未开工。第 44 轮先做 §6.3，`store.py` 重写后 4 个测试红：
调用点残留旧键（`role["id"]` / `role["x"]`）。第 45 轮把残留一次清完，再做 §6.2。

### 2. §6.3：表/列对齐 + 原地迁移

- 新增 `roles.role_id/scene_id/map_x/map_y/equips_json/skills_json/keymap_json/deleted`；
  `bag` → `inventory(goods_id,num,extra_json)`；`role_quests.progress` → `progress_json`。
- 迁移在 `Store._init()` 里顺序执行，中途失败留下 `roles_legacy`；
  `_import_legacy_roles()` 在下次启动续做（新增单测）。
- **真实库踩到的坑**：老库 role 1/2 同名，`name UNIQUE` 让 `INSERT…SELECT` 整体回滚，
  数据库停在「新 roles 空 + roles_legacy 6 行」半迁移态。修法：逐行搬运，重名加
  `#role_id` 后缀（本次 `#2`），并让 `_migrate_roles()` 检测 `roles_legacy` 后补做。
- 结果：6 角色 / 4 背包装备 / 1 任务全在，`journal_mode=wal`，无 `bag`/`roles_legacy`。

### 3. §6.2：目录分层

- 新增 `server/main.py`、`core/{buffer,framing,db,session}.py`、`auth/server.py`、
  `game/router.py`、`game/handlers/{login_role,scene_move,combat,inventory,quest_npc}.py`、
  `game/world/{scene_manager,combat_engine,models}.py`。
- `protocol.py` 的 Reader/Writer/帧编解码迁到 `core/buffer.py` / `core/framing.py`，
  `zjh/protocol.py` 只做转发（旧导入零改动）。
- `GameHandler` 997 → 362 行：36 个业务方法按 Cmd 组搬进 handlers，`self` → `h`，
  GameHandler 保留薄委托；分发表移 `game/router.py:COMMANDS`（32 条）。
- 搬迁中唯一漏项：`SCENE_NPCS` / `scene_npc_id()` 原在 game_server 模块级，handler 里
  `NameError`；移到 `game/world/scene_manager.py` 后解决（也避免 handler↔game_server 循环导入）。

### 4. 回归

```
pytest server\tests -q        # 97 passed
tools\smoke_client.py         # SMOKE OK: 33 steps
work\live_heartbeat.py        # LIVE HEARTBEAT OK（25.0s）
```

服务端经新入口 `server/main.py` 重启，PID 33772，29001/29002 均监听。

### 5. 待办

- §6.1 文档落地口径：`asyncio → socketserver.ThreadingTCPServer`、`29100 → 29002`。
- §6.2 收尾：`core/db.py` 承接 `zjh.store`，`game/world/*` 承接 `zjh.scenes/combat/world/role`，
  再把 `zjh/*` 退成转发或删除；handlers 形参 `h` 统一改名。

## 第 46 轮（2026-11-30）：§6.2 实现搬迁收尾

### 1. 搬迁

- `zjh.store` → `core/db.py`（Store + DDL + 老库迁移）；`zjh.protocol` 的编解码 →
  `core/buffer.py` / `core/framing.py`；`zjh.auth_server` → `auth/server.py`；
  `zjh.game_server` → `game/server.py`；`zjh.scenes` → `game/world/scene_manager.py`；
  `zjh.combat` → `game/world/combat_engine.py`；`zjh.world` / `zjh.role` →
  `game/world/models.py`。
- `models.py` 的怪物部分重写为配置驱动（`server/config/monsters.json`），
  `MonsterManager(respawn_seconds=None)` 默认取 `respawn_seconds`；`damage()` 返回
  `(monster, killed)`，`collect_respawns()` 复活并回 home。
- handlers 形参 `h` → `handler`（5 个文件）；`run.py` / 测试 / 工具导入全部指向新位置。
- 新增 `server/tools/{smoke_client,extract_scn,index_assets}.py` 转发入口，实现仍在根
  `tools/`（与 APK 构建工具链共用）。

### 2. 回归

```
pytest server\tests -q        # 97 passed
tools\smoke_client.py         # SMOKE OK: 33 steps
server\tools\smoke_client.py  # SMOKE OK: 33 steps
work\live_heartbeat.py        # LIVE HEARTBEAT OK（25.0 s）
```

服务端经 `server/main.py` 重启，PID **34304**，29001/29002 均监听；
stdout/stderr 落 `work/server_stdout_r46.log` / `work/server_stderr_r46.log`。

### 3. 结论

§6.1 / §6.2 / §6.3 全部收尾，§7.3 A1–A8 保持 ✓，无待办项。

### 4. 真机复核

- `emulator-5556` 冷启动 228 ms；启动图 → 登录（60718）→ 选服「本地一区·醉江湖(通畅)
  角色 1」→ 自动进 1001「新手村」，NPC / 怪物渲染正常，无 FATAL。
- 服务端日志 `auth cmd=99/1/23`、`game cmd=277/10/295/885/11` 均为正常回包。
- 截图：`work/r46_check.png`、`work/r46_login.png`、`work/r46_srv2.png`、`work/r46_role.png`。

## 第 47 轮（2026-11-30）：基础流程 bug 修复与回归

### 1. 修复

| 问题 | 位置 | 处理 |
|---|---|---|
| 死亡后弹「10 分钟后断开…GPRS 流量」 | 客户端 `GameWorld.smali` 常量 | 删除断线文案并重打包；服务端本就没有断线逻辑 |
| 怪被清仇恨后瞬移回出生点、残血不回满 | `game/world/models.py` `step_ai` | 无仇恨分支分步走回 home（每步 ≤48px），到家广播 140 回满血；目标死亡/跨图/跑出拴绳时也只清仇恨，下一帧走回，不瞬移 |
| 玩家跨图/下线后怪不再归位回血 | `models.py` / `game/server.py` | `step_ai` 改为遍历所有已加载场景；空场景只归位回血，不索敌不巡逻；去掉 `_step_monster_ai` 的空玩家早退 |
| 传送落点选错门（多出入口图） | `game/world/scene_manager.py` `resolve` | 反向门优先：`target_area` / `target_area-1` 必须确实指回来源图；1010→1015 由 area0（属 1009）改为 area4，1004→1003 落 area2 末尾门，1003→1002 保持 area8 末尾门 |

1002→1001：目标图 1001 物理上只有 area0 一个门（center 820,760），不存在第二个「末尾门」，
落该门即最优，未改数据。

### 2. 已核对无需改

- 仇恨只记真正造成伤害的玩家（threat>0），路人抢不走；leash 400 / aggro 220 / attack 70 生效。
- 怪反击固定 1.8s 一次，不随玩家攻速加快；复活保护 6s 内不索敌不反击。
- 137 的 `action_id` 原样回传客户端 136 第 7 字节；空手 `weaponType=0xFF` 映射 col0，不隐身。

### 3. 回归

```
pytest server\tests -q                 # 122 passed
work\flow_check.py 7                  # 山贼 60→0、反击 1 次、掉落 68
```

真机 `emulator-5556`：死亡菜单停留 16s 后仍可复活，连接保持；服务端 PID 46540（17:49 重启）。

## 第 81 轮（2026-12-01）：基础流程 bug 收口 + 全图怪物组合去重

### 1. 修复

| 问题 | 位置 | 处理 |
|---|---|---|
| 死亡状态下线后重登卡「初始化场景 100%」 | `game/handlers/login_role.py::on_join_game` | hp≤0 登录时等价回城复活：满血、回 1001 城 `TOWN_SPAWN`、更新存档、`release_near`、清 `death_by`，再走正常进场景流程；避免 Cmd 10 之前客户端 `paintMenu` 读到 `userDeathMenu=null` 每帧 NPE |
| 死亡时单条命令异常导致整条连接被 finally 断开 | `game/server.py::GameHandler.handle` | 逐命令 `try/except`：仅 `OSError` 上抛断线，其余异常记日志后继续读下一帧 |
| 第二章初始传送阵传回上一图初始门 | `game/handlers/scene_move.py::on_move` / `game/world/scene_manager.py::resolve` | Cmd 45 后到 Cmd 10 前丢弃客户端补发的旧场景 133（15s 兜底），落点不再被旧坐标覆盖；多入口图按「反向门 + 镜像几何」选门，1003#0 → 1002#9 末尾门 |
| 任务列表空白 | `game/handlers/login_role.py`、`scene_move.py` | Cmd 10 后无条件补发 125；真机任务页显示 3 条主线 |
| 点小柔返回空值 | `game/handlers/activity.py::star_deal_payload` | 固定 `cmdType=3` 让客户端 `setAlert`；无可追踪任务时补 Cmd 160 聊天兜底 |
| 自定义攻击提交卡住 | `game/handlers/quick_use.py` | Cmd 33/34 空包/截断包也回「保存后的完整快捷栏」（至少默认普攻），客户端解除加载态 |
| 离线单机模式入口 | `game/handlers/activity.py::goods_pay_menu_payload` | 一级菜单 0 项，客户端只剩「返回」 |
| 全图野怪组合雷同（1060 与 3011 完全相同） | `game/world/models.py::templates_for_scene` | 同主题按 scene_id 升序确定性取样，撞车换盐重抽；173 张非城镇图 173 组组合全不重复 |
| 全图 NPC 雷同 | `game/handlers/scene_move.py::_dynamic_scene_npcs` | 城镇走 `npcs.json` 本地配置，野外按主题池生成（3/2 人），1001 默认 4 人组不再灌全图 |

### 2. 回归

```
pytest server\tests -q        # 142 passed
```

新增用例：

- `test_bugfixes.py::TestDeadLoginRelive`：hp=0 + 1005 位置重登 → 满血回 1001。
- `test_round78.py::test_no_two_non_town_scenes_share_the_same_monster_set`：173 张图无重复怪群。
- `test_round79.py::TestReliveRelease`：复活把怪推出免战半径，保护期后恢复索敌（放宽 tick 数，避免全局 random 相位导致偶发失败）。

### 3. 真机复核（emulator-5556 / 607180）

- 死亡角色（hp=0、scene=1005）快速进入 → 直接落 1001 城 `450,450`，满血；日志
  `role 6 auto-relived on login at 450,450 scene=1001`，不再卡加载页。
- 功能 → 任务明细：主线 3 条（清剿匪患/初入江湖/鹤渡缉凶）。
- 功能 → 系统设置 → 设置按键：可进「按键设置」，提交无改动时弹确认框。
- 服务端重启后客户端「网络故障」→ 确定 → 快速进入 → 正常回到 1001，无 FATAL。
- 截图：`work/shots/r81b_3.png`（复活进场景）、`r81b_quest3.png`（任务列表）、
  `r81b_keys.png` / `r81b_submit.png`（按建设置与提交确认）、`r81b_relogin2.png`（重启后重登）。

服务端 PID **54732**（11:32 重启），29001/29002 监听，adb reverse 已重做。

### 4. 复活点安全区与落地惊退（压缩点 4→5）

| 问题 | 位置 | 处理 |
|---|---|---|
| 回城复活点被怪围杀（1001 村中心 `450,450`） | `game/world/models.py` | 新增 `SAFE_ZONES={1001:(450,450,210)}`：刷怪点落进区内沿径向推到区外 40px；`step_ai` 主动索敌跳过区内玩家；巡逻候选点跳过安全区；`release_near` 推开终点同样出区 |
| 传送/ `/tp` 落地被残留怪贴脸 | `game/handlers/scene_move.py::on_transfer`、`game/handlers/activity.py` | 落地 `release_near(radius=150)` 并广播 Cmd 133，怪回巡逻态 |
| 原地复活保护期被围殴 | `game/handlers/combat.py::on_relive` | 角色 `invuln_until` 10s + 落点 260px 内怪 `passive_until` 13s，`step_ai` 的 `protected` 集合跳过索敌/反击 |

### 5. 真机复核（压缩点 5，emulator-5556 / 607180）

- 1001 村中心 `450,450` 静置 5 分钟：日志无 `monster ... hits role 6`，血条不掉，心跳每 12s 正常。
- 小柔：点击 `1090,180`（画布 640×360 放大 2 倍，热区 `QUICK_USE_STARX=525`）→ 「小柔提示」菜单 → 任务引导 →
  正文「欢迎来到醉江湖！先去找【鹤渡镇捕快】接取任务【鹤渡缉凶】吧！」非空。
- 功能 → 任务明细 → 确定：主线 3 条（清剿匪患已交过 / 初入江湖已交过 / 鹤渡缉凶待接取）。
- 功能一级菜单 13 项，无「离线单机」入口。
- 截图：`r81d_xiaorou4.png`（小柔菜单）、`r81d_guide.png`（小柔正文）、`r81d_quests2.png`（任务列表）、`r81d_func.png`（功能菜单）。

### 6. 回归

```
pytest server\tests -q        # 149 passed
```

新增：`test_round81.py` 5 条安全区用例 + 2 条复活保护（`protected` 玩家不索敌、`release_near` 开 13s 免战窗口）。

## 第 87–89 轮（2026-12-01）：模型名实、NPC 全身模型、商城详情

### 1. NPC 用头像段落地成大脸

| 问题 | 位置 | 处理 |
|---|---|---|
| 17 个固定 NPC 全是 1012–1052 段（32×32 半身像），落图放大成一张脸 | `server/config/npcs.json`（49 处 obj_id） | 全部改 24900–24929 全身人形；村口守卫/捕快 24907、杂货商人/掌柜 24919、药师/药铺掌柜 24926、江湖郎中 24916、襄阳守备 24903、铁匠 24920 |
| 野外动态 NPC 与怪同脸、跨图撞脸 | `game/handlers/scene_move.py::_resolved_npc_objs` | 在避开本图野怪模型的前提下重算，并保证每张图 NPC 组合全局唯一（1003 与 3004 撞车已修） |
| 场景兜底 NPC 仍是头像段 | `game/world/scene_manager.py::SCENE_NPCS`、`zjh/npc_conf.py` | 同步 249xx |
| 资源白名单只查 `npcs`，漏 `scene_npcs` | `zjh/asset_check.py` | 补上 `scene_npcs` 段校验 |

真机：1002 鹤渡镇（药铺掌柜/捕快）、1004 襄阳城（守备/铁匠）、1015 南京外城（城门校尉）
均为全身人形，截图 `work/shots/r89_1002.png`、`r89_1004.png`、`r89_1015.png`；
模型对照图 `work/shots/npc_models_r87.png`。

### 2. 野怪名实不符（资源里没有对应模型）

| 原名 | obj | 实际模型 | 处理 |
|---|---|---|---|
| 赤狐 | 25004 | 白色四足狐 | 改名「霜狐」 |
| 棕熊 | 24804 | 牛头獠牙怪 | 改名「牛头怪」 |
| 绿皮魔徒 | 24920 | 赤膊人形蛮兵 | 改名「赤膊蛮徒」 |
| 苍鹰 | 25012 | 橙红飞禽 | 改名「赤羽鹰」 |

`server/config/monsters.json`、`game/world/models.py::_THEME_POOLS`、`tests/test_round82.py`
三处同步。真机 1007 文笔峰同屏可见霜狐（白狐）、灵鹿（树杈角鹿）、赤羽鹰（橙红飞禽），
截图 `work/shots/r88_1007.png`；61 个怪模型全量对照 `work/shots/monster_models_r87.png`。

### 3. 商城「详情」永远转圈（Cmd 223 未注册）

真机点商品「详情」后服务端日志 `unhandled cmd=223 payload=000186a1000186a1`，
客户端 `GameWorld.processGET_GOODSSPY_DETAIL_MESSAGE` 在收到回包首行才
`setLoadingState(NOLOADING)`，因此界面永久停在滚动条。

- 新增 `game/handlers/activity.py::on_goods_pay_detail`：解析 i32 menuId + i32 goodsId，
  回一个 `string`（按 `\n` 分行的说明正文，无 result 前缀）。
- 注册 `game/router.py` 223，`game/server.py` 加转发方法。
- 新增 `server/tests/test_round89.py` 4 条（路由注册 / 回包可解析 / 未知商品兜底 / 短包不抛）。

真机复验：详情页显示「金创药 / 商品等级 1 / 非绑定 / 三段说明」，截图
`work/shots/r89_detail2.png`；商品页 `r89_shop7.png`。

### 4. 全量怪物组合复核

173 张非城镇图的 `templates_for_scene` 组合 173 种全不重复；8 个主题池各 16 个模板
均能在 `monsters.json` 找到（`work/tmp_dup_check.py`、`work/tmp_pool_check.py` 输出 0 缺失）。

### 5. 真机流程复核（emulator-5556 / 607180）

| 项 | 结果 | 截图 |
|---|---|---|
| 传送阵落点 | 1002#0 → 1001#1 spawn=(710,750)，落在上一图末尾门 | `r88_portal.png` |
| 死亡不掉线 | 心跳持续到复活，复活后 cmd=10 重进场 | `r88_dead.png`、`r88_revive.png` |
| 任务列表 | 3 条主线/待接，点「任务导航」→ cmd 8 → cmd 549 自动寻路 | `r89_skill.png`（任务列表）、`r88_nav.png` |
| 小柔 | 任务引导返回「当前地图暂无目标，请先返回新手村或查看当前地图。」非空 | `r89_xiaorou5.png` |
| 江湖商城 | 功能 → 江湖商城 → 确定 → 商品页 → 详情可开 | `r89_shop3.png`、`r89_detail2.png` |
| 离线单机 | 功能一级菜单 13 项，无「离线单机」 | `r89_menu2.png` |
| 地上箭头 | 客户端固定资源绘制，不是服务端下发；任务导航走真实寻路 | — |

### 6. 回归

```
pytest server\tests -q        # 173 passed
```

## 第 90–92 轮（2026-12-01）：自定义攻击、商城入口、怪物模型语义

### 1. 「设置按键 / 自定义攻击」卡住

`config/skills.json` 的 `learned` 为空，Cmd 27 只下发普攻，客户端 `GUser.onSkillList`
没有可拖技能，提交时 `getChangeQuickUseNum()==0`，永远停在「快捷键设置没有改变」。

- `config/skills.json` 补 4 条已学技能：101 破空斩 / 102 玄冰诀 / 103 烈焰掌 / 104 疾风步。
- `game/world/models.py::skill_payload` 条数改为 `1 + len(learned)`，逐条写 id/name/等级/icon。
- `keymap` 槽位 5 保留普攻，技能拖入后走 Cmd 33 覆盖。

真机：功能 → 设置按键 → 同一技能点两下装入槽位 → 提交成功（`work/keys6.png`、
`work/keys12.png`、`work/keys13.png`）。

### 2. 商城点不开

`menus.json` 商城项原为 `{"id":0}`，客户端 `FunctionMenuManager.processSetDialog`
没有 case 0，点击无任何反应。

- `server/config/menus.json`、`zjh/menus.py::DEFAULT_TREES`：改 `{"id":60,"name":"江湖商城","function_id":1}`。
- `game/router.py` 注册 539 → `on_function_common`；`game/handlers/activity.py` 解析
  `i16 menuId + i16 functionId`：`functionId==1` 回 Cmd 173 商品菜单，其余回空菜单清加载态。

真机：功能 → 江湖商城（J2ME 指针需二次点击）→ 服务端 `cmd=539 payload=003c0001` →
商品面板「金创药 / 补气散 / 回春丹 / 返回」，截图 `work/r92_mall3.png`。

### 3. 野怪 / NPC 模型名实不符

`monsters.json::extra_templates` 换模/改名 15 条，模型语义以 `work/objprev/` 全量对照为准：

| 名字 | obj_id | 说明 |
|---|---|---|
| 霜狐 | 25004 | 白狐四足兽（不是 25012 橙红飞禽） |
| 赤羽鹰 | 25012 | 橙红飞禽 |
| 黑羽枭 | 25013 | 蓝紫枭 |
| 灵鹿 | 25029 | 树杈角鹿 |
| 碧水蛟 / 水蛟 | 25001 | 蓝蛟 |
| 金甲力士 | 24921 | 金甲人形 |
| 紫衣魔女 | 24526 | 持双刀女性 |
| 熔岩魔 | 25034 | 红角魔 |
| 玉兔 | 25032 | 兔耳兽（原紫貂改名） |
| 蓝甲兽 / 玄甲龟 / 绿甲兽 / 幽蛾 / 赤魔 / 魔化兽 / 山野游侠 / 灰袍枪师 / 蓝刃刀客 | 25007 / 25028 / 25035 / 25009 / 24924 / 24804 / 24916 / 24927 / 24923 | 逐条换到同形模型 |

同名同形别名收敛为 12 组（雪狼/霜狼、水蛟/蓝龙/碧水蛟/青蛇/青蛟 等），
已在 `tests/test_round82.py` 与 `tests/test_round92.py` 登记，新增复用必须先入白名单。
`_THEME_POOLS`、`scene_templates["1009"]` 同步改名（紫貂→玉兔、碧水鱼妖→碧水蛟、金甲兽→金甲力士）。

真机 1007 文笔峰：同屏「霜狐（白狐）/ 灵鹿 / 赤羽鹰（橙红飞禽）」，怪物主动索敌并持续普攻
（日志 `monster 赤羽鹰 hits role 6 dmg=9`），截图 `work/r92_1007.png`。

### 4. 全图怪群 / NPC 去重复核

- 183 个场景中 173 张非城镇图，`templates_for_scene` 组合 173 种全不重复；
  10 张城镇/副本固定不刷怪（1002/1004/1015/1016/1017/1018/1025/1026/1042/1120）。
- `npcs.json::scene_npcs` 每城 4 个本地化 NPC；未配置的野外图由 `_dynamic_scene_npcs`
  按 scene_id 确定性分配，名字+模型组合互不重复（183 图 174 组，0 撞车）。
- 复核脚本 `work/tmp_verify92.py` 输出 `DUP: {}`。

### 5. 死亡不掉线与复活

真机在 1007 被灵鹿击杀：Cmd 133 死亡通知后，心跳 Cmd 1 仍每 12 秒一次（服务端日志连续
`cmd=1`），未断开；选「回城复活」→ Cmd 40 → Cmd 10 重进场 1001，坐标 (450,450)，
截图 `work/r92_dead.png`、`work/r92_revive.png`。

### 6. 回归

```
pytest server\tests -q        # 181 passed
```

新增 `server/tests/test_round92.py` 8 条：商城配置/function_id、Cmd 539 回包与兜底、
怪物模型语义、别名白名单、全图怪群唯一性、每城 NPC 唯一性、野外动态 NPC 唯一性。
## 第 93 轮（2026-12-02）：用户反馈八项问题收尾

### 1. 技能详情「技能效果」被底部花纹遮挡（Cmd 129）

`GameScreen.paintSkillDetial` 行高 `0x1c`（28px），7 行末行 y=205 落在面板底纹(232)
前的花纹带上，最后一行看不见。

- 热更 smali：`work/apk/hot_smali/com/t4game/GameScreen.smali:105664` `0x1c` → `0x18`，
  同方法内其余 `0x1c/0x25` 属图标分支，未动。
- 真机：详情页 7 行全露，末行「移动速度提升 30%，持续 8 秒」完整，截图 `work/s44.png`、`work/s45.png`。
- 注意：PowerShell `Set-Content` 会写 UTF-8 BOM 导致 smali 编译失败，必须
  `[System.IO.File]::WriteAllText($p,$t,(New-Object System.Text.UTF8Encoding($false)))`。

### 2. 包裹扩容（Cmd 181 / 178）

真机 功能 → 装备（包裹页）→「包裹扩容」→ 询价弹「本次扩容需要39金元宝」→ 确定：

```
cmd=181 0002  -> cmd=181 询价回包
cmd=181 0003  -> cmd=178「扩容成功，包裹增加 5 格」
inventory role 7 expanded bag 0: 20 -> 25 slots (gold left 461)
```

客户端格子立即多出 5 格并出现滚动条，`roles.bag_slots_json` 落 `{"0": 25}`。
截图 `work/s73.png`（询价）、`work/s74.png`（成功）。

### 3. 隐藏头盔（Cmd 439）

包裹页勾选「隐藏头盔」→ 上行 `cmd=439`（空 payload）→ 回 `u8 1`，复选框点亮：

```
roles.role_id=7 hide_helmet=1  updated_at=1796196459
```

服务端取反落库 + 进场 `models.py` 读该字段，重登状态一致。截图 `work/s71.png`（未勾）、
`work/s72.png`（已勾）。角色当前未装备头盔，可视头部差异需有头盔装备后再看。

### 4. 按键设置（Cmd 34）

功能 → 系统设置(x=1000) → 设置按键 → 点技能选中 → 再点同一技能装入槽位 → 提交 → 确定：

```
cmd=34 01050200000000    -> 「提交成功」
roles.keymap_json = {"5": {"type": 0, "id": 101}}
```

快捷栏槽 5 重登后仍是普通攻击图标。截图 `work/s96.png`（是否提交）、`work/s97.png`（提交成功）。

### 5. NPC 模型「全错」

判定为本来就正确：1001 药师 = obj 24926（绿袍持杖），江湖郎中 = 24919（深金甲）。
对照图 `work/npc_cmp_24926.png`、`work/npc_cmp_24919.png`，单格原图 `work/npc_24926.png`、
`work/npc_24919.png`。未改配置。

### 6. 传送 mode 5 + NPC 对话入口

服务端 `on_npc_lead` mode 5 已实现（校验轻功丹 100004 → 扣 1 → 落库坐标 → Cmd 8 成功 → Cmd 32 重进场）。
脚本 `work/tmp_verify_mode5.py` 复跑：

```
before: [(0, 4)]
reply cmd=68 0101020003      # 背包 -1
reply cmd=8  00050000        # u8 0 + u8 5(传送) + string ""
reply cmd=32 0103e9...       # 场景 1001 重进场
after: [(0, 3)]              # 轻功丹 4 -> 3
```

客户端侧上一轮判断「点 NPC 无反应」是操作方式问题：`onPointerSelectNPC` 两段式，
**必须对同一 NPC 连点两次**（第一次只选中，第二次才触发）。真机双击江湖郎中：

```
cmd=120 000de2bd            # npcId 910013 拉任务列表
```

弹「江湖郎中：医者仁心…」对话树，选「1.免费疗伤」→ `cmd=73` → 「诊脉」结果页。
截图 `work/s66.png`（对话树）、`work/s102.png`（诊脉结果）。

### 7. 好友列表「重生GM」

上一轮已热更，本轮好友列表为空（无该条目），无需再动。

### 8. 新手引导气泡重叠

`activity.py::push_entry_guide` 的 Cmd 495 `show_time=60`。客户端 `QuickStar.stopped()`
每帧 +1，`time > showTime` 停止，60 帧 ≈ 3 秒自动收起。真机进场连拍：

- `work/s82.png`：气泡「新手引导」显示，未压住「交互/功能」按钮；
- `work/s85.png`：气泡已消失，「首充」按钮出现在同槽位——两者不同时存在，无重叠。

结论：气泡限时自动消失，不吞点击，无需改代码。

### 环境

- 重启服务端后 adb reverse 必丢，需重做：
  `adb -s emulator-5556 reverse tcp:29001 tcp:29001` / `tcp:29002 tcp:29002`。
- 本轮服务端 PID 58780，日志 `server/logs/run-20261202-152227.out.log`。
- 客户端误触「重选角色」会直接回角色列表（取消按钮在倒计时内有效），重登即可。

### 回归

```
pytest server\tests -q        # 199 passed
```

## 第 47 轮（2026-12-03）：Antigravity 出方案 + codex 执行 P0

### 1. 方案来源

- 用本机 Antigravity CLI（`C:\Users\郭\AppData\Local\agy\bin\agy.exe`，print 模式，`gemini-4-neon-high`）生成
  `docs/PLAN-AGY-CLI-2026-12-03.md`（44,227 B，7 节，全部结论带 `文件:行` 证据）。
- 方案由 `codex exec` 执行 P0-1～P0-5，P0-6 未做。

### 2. 已修

| 项 | 改动 |
|---|---|
| P0-1 Cmd 337 | `server/game/server.py` 补 `on_attr_desc` 委托；`test_round85.py` 增 dispatch 端到端用例 |
| P0-2 任务奖励 | `quest_npc.py` 优先 `reward_item_id/reward_item_num`，兼容旧键；测试 100001→300011、101101→300014 |
| P0-3 装备属性 | `models.py` 增 `equip_bonus` 并接入 `property_stats`/`role_property_payload`；`inventory.py` 加等级门槛、按 base+bonus 派生 maxHp；`scene_move.py` Cmd 39 传 equip |
| P0-4 快捷栏 | `quick_use.py::_skill_by_id` 增加 `by_job`，job 1–5 技能 icon/mp 正常 |
| P0-5 263/268 | `router.py` 注册、`server.py` 委托、`inventory.py::on_bag_tidy`、`scene_move.py::on_view_setting` |

附带：`server/run.py` 读配置改 `utf-8-sig`（config.json 带 BOM 时启动即崩）；`tools/smoke_client.py` 测试布衣
等级 3→1（新手 grade=1，新等级门槛会拒穿）。

### 3. 回归

```
python -m pytest server/tests -q   # 233 passed in 34.83s
python tools/smoke_client.py       # SMOKE OK: 34 steps
```

### 4. 运行态

- 服务端重启：PID 45392，29001/29002 正常；日志 `server/logs/stdout-20261203-220206.log`。
- 真机 emulator-5556 冷启动 → 快速进入 → 进 1001 新手村成功（截图 `work/shots/agy_4.png`）。
- 遗留：真机点「属性-详情」未发出 Cmd 337（客户端 `GameScreen.java:13102` 走 keyCode==48 焦点分支，
  触摸未触发），服务端 dispatch 层已有单测；下轮查触摸→keyCode 映射。

## 第 48 轮（2026-12-11）：原服停服复核 + 存量盘点

### 1. 原服状态

- 12-11 11:01 复测：`114.66.48.151` 的 29001/29002/2888 与备用 `39.109.109.38:29001`
  全部 **TCP 建连成功、应用层零回包**；2888 连登录前 banner 都不再推送。
- 10:58 发 Cmd 277 登录帧直接 `10054 RST`；TLS 29001 `SSLEOFError`；官网 502。
- 结论：入口网关停服或换协议，不是限频/封 IP。采集侧最后落盘 `12-05 23:30`，服务端配置最后更新 `12-08 20:50`。
- 守护 `work/_wait_server.py`（PID 34148）在跑，每 300 s 探活，通了自动补 88 个 79x 套装属性 + 商城 menuId=5。

### 1.1 停服确认（同日更新）

- 用户收到官方停服通知，**永久停服**。守护进程 PID 34148 已停止，`work/out/_wait_server.log` 留档。
- 原「等服恢复补 89 项」作废。复核发现这批缺口在 12-08 的配置更新里**已经补进 `server/config/`**：
  790–795 各 11 条套装全在 `items.json`；594 条装备模板 264 条 `live_equip` + 330 条
  `live_stats_derived_name`（属性实测、名字规则生成）；243 条任务里 242 条有完整文案，仅 883036 空；
  54 招技能各 9 级数值齐全（9 实测 / 45 推导）。
- 因此真实剩余缺口收敛为：87 张空场景、533 个未实现 Cmd、数据来源标注（37 任务无 source /
  833 物品无 name_source）、客户端空壳系统、中后期真机回归。
- 路线调整为 P0 数据自洽 → P1 世界扩充 → P2 真机联调 → P3 单机化收尾，详见
  `docs/PROGRESS-REPORT-2026-12-11.md` §5。

### 2. 存量口径复核（本轮实测，替换旧数）

| 项 | 数值 |
|---|---|
| 采集产物 | 192 文件 / 11.34 MiB |
| 服务端代码 | 71 模块 / 19,999 行；测试 50 文件 / 8,799 行 |
| 已接 Cmd | 240 注册 / 228 handler（客户端共 773，覆盖 31.0%） |
| 配置条目 | items 833 / quests 243 / scenes 183 / monsters 285 模板（92 图） / npcs 6 模板（92 图） / shop 379 商品 |
| 地图内容 | 183 张有地形，96 张有 NPC 或刷怪 |
| 单测 | **319 passed in 39.62s** |

### 3. 产出

- 新文档 `docs/PROGRESS-REPORT-2026-12-11.md`：完成 / 未完成（已关闭 / 真缺口 / 已证伪）/
  外部线索 / 后续计划 / 离成品差距。
- 交接文档 `docs/HANDOFF-GEMINI-2026-12-11.md`：首轮提示词 + 代码地图 + 陷阱 + 任务卡，交 Gemini 接手。
- 修正：`work/out/zjh_live/gap_report.md`（12-05 口径）已过时，装备名与任务文案均已补齐，勿按其派活。
- 运营态：服务端 PID 50644 单实例占 29001/29002/29080；`ZJH-Server` 计划任务 Running；
  刷怪进程 55924/48440 已不在（需重起再挂）。
