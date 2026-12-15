# 醉江湖（重生 online）离线复活复核与推进方案（2026-12-03）

> 编制依据：实读 `server/` 源码与测试、`work/decompiled/sources/`、`work/apk/smali*`、`work/res/resources/AndroidManifest.xml`、`tools/patch_a8_*.py`，并对照 `offline-game-revival` 终验红线、`rea-video` 逐帧截图复核法及 `craft-anything` 取证分层原则（Observed / Derived / Inferred）。本方案仅作规划，未改动任何源码，未启停服务端，未执行全量 `pytest`。
>
> **可用逆向工具核查（`E:\dev\tool\Windows逆向工具合集包`）**：静态分析（IDA Pro 9.4/9.5、ida-pro-mcp）、动态/内核调试（x64dbg、WinDbg、Cheat Engine 7.5、TitanHide、ProcessExplorer、Spy++）、抓包分析（Wireshark 4.4.7 Portable、Wireshark-MCP）、虚拟化与运行环境（VMware 17、QEMU、Python 3.14、.NET SDK 10）、方法论资料（reverse-skill、VMP/Themida 资料）。目标 APK 为纯 Java/DEX 无 `.so`，仅需仓库既有 `jadx`/`baksmali`/`smali`/`zipalign`/`apksigner` 及合集包中的 **Wireshark 4.4.7 Portable**（用于断外网零泄露抓包验证），无需安装原生驱动/脱壳工具。
>
> **测试资产核查**：`server/tests/test_*.py` 共 33 个文件、AST 实测含 **221** 个 `def test_*` 用例函数（高于 `docs/PROGRESS.md` 2026-12-02 流水所记 199 passed，因部分用例为类/辅助或后续新增，须以定向回归实测为准）。

---

## 1. 现状复核表

| 能力 | 证据（文件:行 或 测试名） | 结论 |
|---|---|---|
| **登录鉴权** | `server/auth/server.py:60-194`（Cmd 99/1/22/2/39/23/13/32/34，含密码校验、封禁拦截、重名推荐）；`server/core/db.py:328-365`；`test_auth.py`（4 项：`test_login_then_wrong_password`、`test_register_and_duplicate`、`test_quick_login`、`test_platform_receipt_and_role_count`）；客户端 `T4game.java:1048-1080, 1428-1510` | **已闭环** |
| **选服** | `server/auth/server.py:16-28, 99-114`（下发 `server_name`、`game_host`、实时 `role_count`）；`server/config.json:3-5, 17`；`test_auth.py::test_platform_receipt_and_role_count`；`docs/PROGRESS.md` 第 41/46 轮记录 `emulator-5556` 实测切服与 81s 超时重登 | **已闭环** |
| **建角 / 选角** | `server/game/handlers/login_role.py:136-232`（Cmd 277/20/18/16/22，含 6 职业、外观白名单、4 角色上限、赠送 5 枚轻功丹）；`server/game/world/models.py:798-850`；`server/zjh/constants.py:11-96`；`test_game_flow.py::test_full_m2_m3_flow`、`test_role.py`（11 项） | **已闭环** |
| **进场景** | `server/game/handlers/login_role.py:235-320`（Cmd 6→7/609/441/2/27/33/28..31/44/125/32，含死亡重登自动回城）；`server/game/handlers/scene_move.py:137-182, 489-530, 614-628`（Cmd 10/39/45/11/516）；`server/game/router.py:63` 注册 Cmd 337 但 **`server/game/server.py` 缺失 `on_attr_desc` 委托**；`test_scenes.py`（8 项）、`test_resource.py`（5 项）、`test_menus.py`（9 项） | **半闭环**（进图/传送/属性面板已通，但属性「详情」Cmd 337 触发 `AttributeError` 必转圈） |
| **移动同步** | `server/game/handlers/scene_move.py:452-488`（Cmd 133 解码并落库，含传送防旧坐标覆盖窗口 `_await_scene_ready`）；`server/game/server.py:550-594`（怪物 AI 巡逻/追击/归位广播 Cmd 133）；`test_round79.py::test_move_ignored_until_scene_ready_even_after_two_seconds`；**单人不广播玩家自身移动给同场景其他在线玩家**（`scene_move.py:453`） | **半闭环**（单人移动与怪位移已闭环；多人同屏互相不可见位移） |
| **NPC 对话** | `server/game/handlers/quest_npc.py:49-121, 289-307, 337-363, 479-502, 533-698`（Cmd 120/121/73/75/74/76，含药师/杂货/铁匠商店、江湖郎中免费疗伤）；`server/config/npcs.json:1-376`；`server/game/handlers/scene_move.py:211-449`（183 场景 NPC 去重生成）；`test_bugfixes.py::test_npc_roles_mainline_offers_and_doctor_heal`、`test_round87.py`（6 项）；真机双击 NPC 实测见 `docs/PROGRESS.md` 末尾第 6 项 | **已闭环**（单人交互与买卖/疗伤全通；野外动态 NPC 仅默认“交谈”台词） |
| **任务接交** | `server/game/handlers/quest_npc.py:200-476, 504-518, 703-903`（Cmd 118/119/122/123/124/125/42/8/504）；`server/config/quests.json:1-326`（17 个任务）；`test_quests.py`（9 项）；**实测缺陷**：`quest_npc.py:452-456` 读 `q.get("reward_item")` 与 `quests.json` 键名 `reward_item_id`/`reward_item_num` 不一致导致全量奖励变金创药；`quest_npc.py:228-248` 每日任务无跨日重置；`quest_npc.py:251-286` 任意击杀推进所有任务 | **半闭环**（协议流程可走完，但奖励落账失真、日常不可重置） |
| **背包 / 装备** | `server/game/handlers/inventory.py:162-426`（Cmd 181/178 扩容、439 隐藏头盔、131 用药、24 穿脱、38 丢弃）；`server/zjh/inventory.py:128-347`；`test_bag.py`（4 项）、`test_outfit_remove.py`（8 项）、`test_round93.py`（18 项）、`test_round94.py`（10 项）；**实测缺陷**：`models.py:1344-1365` 未将装备攻/防/血加成计入 Cmd 39；`inventory.py:341-390` 未校验装备等级且忽略 `hp_bonus`；`activity.py:193-207` Cmd 43 物品详情仅认 4 件首充物；`router.py` 缺整理 Cmd 263；`GameScreen.smali:76213/76612/77974` 存在穿脱真调用点但未真机视觉验收 | **半闭环**（扩容/吃药/丢弃/隐藏头盔已闭环；穿脱属性不生效、详情失真、整理必卡死） |
| **战斗与死亡复活** | `server/game/handlers/combat.py:45-382`（Cmd 885/143/129/136/137/140/109/139/40，含技能 CD/MP/暴击/AOE/吸血/反击/死亡菜单/原地与回城复活/10s 保护）；`server/game/world/models.py:512-682`（AI 仇恨/安全区/回位回血）；`server/game/handlers/quick_use.py:20-249`；`test_combat.py`（3 项）、`test_bugfixes.py`（AI 10 项）；**实测缺陷**：`quick_use.py:20-24` 仅查 `learned`（job 0），导致 job 1–5 设快捷键回 `icon=-1` | **半闭环**（job 0 普攻/技能/死亡/复活闭环；job 1–5 快捷栏配技能缺图标与耗蓝） |
| **聊天** | `server/game/handlers/activity.py:210-236, 557-635`（Cmd 160 区域/世界广播、禁言拦截、`/heal` `/tp` `/help` 单机指令）；`test_bugfixes.py::test_map_lead_chat_and_menus`、`test_gm_admin.py::test_mute_blocks_chat_only_for_sender`；**实测缺陷**：`activity.py:631-632` 私聊（channel=1）未解析目标名/ID 仅回显给发送者 | **半闭环**（世界/区域/系统公告与禁言已通；私聊未投递目标） |
| **GM 后台** | `server/run.py:99-113`（同进程挂载 `:29080`）；`server/gm/server.py:119-344`、`server/gm/service.py:63-250`、`server/gm/auth.py:17-100`；`server/core/db.py:367-694`（审计表 `gm_audit_logs`、封禁/禁言/角色改值/发物/刷怪）；`test_gm_admin.py`（9 项）；`server/config.json:24-31` 默认口令 `change_me_zjh_gm` | **已闭环**（主机级接口与在线联动已测，发行前需隔离或改口令/默认关闭） |
| **存档持久化** | `server/core/db.py:30-325, 695-800`（SQLite WAL 模式、三张核心表 + 自动迁移）；`server/zjh/backup.py:17-57`（启动快照连带 `-wal`/`-shm` 滚动留 20 份）；`test_store.py`（9 项）、`test_backup.py`（3 项）；**风险**：仓库无 `.git`、`server/data/zjh.db-wal` 达 4.1 MB 未 checkpoint，缺事务中途强杀自愈验证 | **半闭环**（常规重启还原已通；缺断电/强杀 WAL 一致性与升级回归实测） |
| **离线可启动（不依赖外网）** | 原包 `zjh-2.1-online-update.apk` 含外网硬编码（`ConnectionConstants.java:5-6`、`OnlineUpdate.java:114`、`LoginNotices.java:44`、`AndroidManifest.xml:74-131` 个推）；已构建补丁包 `dist/zjh-2.1-offline.apk`（`tools/patch_a8_smali.py` + `tools/patch_a8_hot.py`），在 `emulator-5556` + PC Python 服务 + `adb reverse` 下断外网冷启 <1s；**未满足纯离线独立包**：仍强依赖 PC 服务端 + `adb reverse`，且原包/补丁包均未通过 `offline-game-revival` T1–T5 与零 DNS/TCP 抓包门禁 | **半闭环**（断外网+PC本地服可启；原包零改包不能独立离线，补丁包未做完整终验） |

---

## 2. 差距清单（对照 `offline-game-revival` 可离线通关口径）

> 口径来源：`offline-game-revival/SKILL.md`（四条硬规则、两条底线）、`references/independent-qa.md`（防虚绿、静态契约、T1–T5、封版双冷启）、`references/verify.md`（落盘证据、联网零外发）、`references/red-lines.md`（Git、零默认假成功），并引入 `rea-video` 关键帧逐图人工复核（截图必读图验叠字/空图标/错位）与 `craft-anything` 证据边界标注。

### 2.1 验收打勾表

- [x] **本体与静态资源齐备**：183 张 `.scn` 与 `img`/`obj`/`pgg` 全部位于原 APK 本地资源树（`test_scn_extract.py` 5 项、`test_asset_index.py` 5 项），非微端缺本体。
- [x] **认证与建角进图主链路**：M0–M3 服务端协议与客户端 `T4game.java:1048-1510`、`GameWorld.java:3237-3416, 6718-6799` 对齐。
- [ ] **【缺口 G1】属性面板「详情」点击必卡加载圈**：
  - 服务端：`server/game/router.py:63` 注册 `337: "on_attr_desc"`，`server/game/handlers/scene_move.py:567-589` 已写 `on_attr_desc`，但 **`server/game/server.py:380-396` 的 `GameHandler` 未定义 `on_attr_desc` 委托方法**。`router.resolve()` 抛 `AttributeError`，被 `server/game/server.py:137-138` 捕获吞掉，不回包。
  - 客户端：`GameWorld.java:13728-13755` (`sendAtrrbuiteDesc`) 先置 `setLoadingState(ONLOADING)` 发 Cmd 337，必须等 `GameWorld.java:6523-6531` (`processROLE_AtrrbuiteDesc_MESSAGE`) 才 `setLoadingState(NOLOADING)`。
- [ ] **【缺口 G2】全量 17 个任务交任务奖励发错（配置键名不匹配）**：
  - 服务端：`server/game/handlers/quest_npc.py:452-456` 读取 `q.get("reward_item")`，而 `server/config/quests.json:9-10, 27-28, 45-46, 63-64, 81-82, 99-100, 153-154, 171-172, 189-190, 243-244` 全部使用 `reward_item_id` 与 `reward_item_num`。`q.get("reward_item")` 恒为 `None`，回退成 `{"item_id": 100001, "num": 2}`，导致主线通关奖励 `300014 龙渊神兵` 等装备全部变成 2 瓶金创药。
  - 客户端：`GameWorld.java:2608-2665` (`processDeliverMissionMessage`) + `GameWorld.java:6613-6669` (`Cmd 68` 进包)，与任务对话文本承诺严重不符（违反 `independent-qa.md` 账本对账红线）。
- [ ] **【缺口 G3】穿脱装备未反映到属性面板、血量上限与等级门槛，且缺少真机穿脱视觉证**：
  - 服务端：`server/game/world/models.py:1344-1365` (`property_stats` / `role_property_payload`) 仅按 `grade` 算攻防血，未读 `store.equip(role_id)`；`server/game/handlers/inventory.py:340-391` (`on_change_outfit`) 未校验 `role["grade"] >= item["level"]`，且穿戴带 `hp_bonus` 的防具（`server/config/items.json:131, 148, 165, 216, 233`）时未更新 `max_hp`（回包仍送旧 `max_hp`）。
  - 客户端：`GameWorld.java:2272-2332` (`processCHANGE_OUTFIT_MESSAGE`) 末尾调用 `readSpriteUpdateProperty(this.user, 3)` 刷新血蓝上限，`GameWorld.java:6861-6909` (`processRolePropertyMessage`) 渲染面板；且经 `work/apk/smali/com/t4game/GameScreen.smali:76213, 76612, 77974` 实证，客户端存在 3 处 `sendChangeOutFit(BB)Z` 真调用点（`GameScreen.java:6430` 仅因 jadx 跳过未显示），必须补真机操作 + 截图对账。
- [ ] **【缺口 G4】非 0 号门派（job 1–5）自定义快捷栏技能图标空白、耗蓝/冷却错乱**：
  - 服务端：`server/game/handlers/quick_use.py:20-24` (`_skill_by_id`) 仅遍历 `_SKILLS_CFG.get("learned")`（仅含 job 0 的 101–104），未复用 `models.py:1017-1026` 遍历 `by_job`（201–604）。当无花岛/铁血门/天魔教/逍遥派/轩辕社玩家通过 `Cmd 34` 提交技能，`quick_use.py:162-183` 落入 `else` 分支写 `icon=-1`、`mp=0`、`cd=1000`。
  - 客户端：`GameWorld.java:2383-2396` (`processChangeQuickUseMessage`) + `9423-9524` (`readRoleQuickAction`) 直接按回包 `icon` 渲染快捷栏，导致 5 个门派快捷技能槽全空。
- [ ] **【缺口 G5】背包「整理」(Cmd 263) 与系统「画质切换」(Cmd 268) 未注册，点击必卡死**：
  - 服务端：`server/game/router.py:8-71` 未注册 `263` 与 `268`，`GameHandler.dispatch` (`server/game/server.py:193-199`) 仅记 `unhandled` 返回。
  - 客户端：`GameWorld.java:13641-13653` (`sendActionToGoods`, Cmd 263) 与 `GameWorld.java:13934-13941` (`sendChangeQuality`, Cmd 268) 发包前均调用 `setLoadingState(ONLOADING)`，必须分别收到 `GameWorld.java:3115-3130` (`processGoods_Bag_TidyMessage`) 与 `GameWorld.java:2375-2381` (`processChangeQuality`) 才能退出加载态。
- [ ] **【缺口 G6】物品详情 Cmd 43 仅硬编码 4 件首充物**：
  - 服务端：`server/game/handlers/activity.py:193-207` (`goods_detail_payload`) 仅查 `_REWARD_BY_ID`（4 项），不查 `server/config/items.json`，且强制 `price=0`；导致背包/NPC 商店查看其余 14 种武器/防具/丹药详情时全部显示通用占位文本「江湖常用物品。」。
  - 客户端：`GameWorld.java:3061-3113` (`processGoodsDetailMessage`)，且对装备类（`type==0`）服务端回 `display_type=1` 绕开了 `readOutFitDetail`（`GameWorld.java:9306-9327`）。
- [ ] **【缺口 G7】每日活动任务无法跨日重置，且杀怪进度不校验目标类型/场景**：
  - 服务端：`server/game/handlers/quest_npc.py:228-248` (`ensure_activity_quests`) 交付 `state=2` 后永不重置；`quest_npc.py:251-286` (`advance_quest`) 击杀任意野怪均给全部 `state==0` 任务 `+1`。无法通过 `offline-game-revival` T5（10 日虚拟时钟跨日重置）验收。
  - 客户端：`GameWorld.java:6930-6944` (`Cmd 125`) / `6959-7011` (`Cmd 42`)。
- [ ] **【缺口 G8】启动资源白名单校验不完整**：
  - 服务端：`server/zjh/asset_check.py:80, 108` 只校验 `MONSTER_OBJ_IDS`（4 个基础模板）与 `DEFAULT_ICONS`（仅 `items.json`），漏检 `monsters.json` 的 `extra_templates`、`skills.json` 的 `by_job` 图标（5000–5144）及 `activity.py:25-30` 首充图标。一旦配置改错，客户端 `GDataManager.java:420-427` 会发起 `Cmd 11` 卡在「更新资源…0%」。
- [ ] **【缺口 G9】离线化门禁与工程治理缺口（T1–T5、零外发抓包、Git 基线、首充/排行/私聊）**：
  - 工程治理：`E:\dev\game\醉江湖\.git` 不存在（违背 `red-lines.md:11`）；`server/config.json:24-31` 默认明文 GM 口令且开启；`server/data/zjh.db-wal` 达 4.1 MB 未做断电/强杀 WAL 自愈实测。
  - 外联与真机终验：原包仍外联 `39.109.109.38` / `pay.zjh.open91.cc.cd` / `igexin`（见第 4 节）；`dist/zjh-2.1-offline.apk` 虽已做 D1–D3/D5，但未经过 T1 全按钮遍历、T2 文本 `undefined/null/NaN` 体检、T3 胜负双路径对账、T4 满级 30 分钟压测+强杀、T5 跨日时钟及 **联网状态 UID `iptables` + Wireshark 零外联审计**；视觉验收缺少借鉴 `rea-video` 的关键帧联系表与逐图复核记录。
  - 玩法次要项：`activity.py:347-362` 首充（`FirstRecharge.java:442-518`）仅展示不可领取；`activity.py:631-632` 私聊（`GameWorld.java:13950-13982`）未投递接收方；`scene_move.py:452-488` 未广播玩家移动（`GameWorld.java:17002`）。

---

## 3. 优先级任务表（P0 / P1 / P2）

> 约束：P0 严格控制在 **6 项**以内，优先消除必卡加载圈、账本失真、全职业功能缺失及封版离线硬门禁。

### P0（共 6 项，上线/通关必清零）

| 编号 | 目标 | 改动文件 | 报文 cmd 与字段顺序 | 验收命令（可直接复制） | 风险 |
|---|---|---|---|---|---|
| **P0-1** | 补齐 `GameHandler.on_attr_desc` 委托，修复点属性「详情」必转圈 | `server/game/server.py`（补 `on_attr_desc` 委托至 `scene_move.on_attr_desc`）；`server/tests/test_round85.py` 或新增 `test_attr_desc` | **Cmd 337**（`ROLE_AtrrbuiteDesc_MESSAGE`）<br>C→S: `u8 tab \| u8 idx`<br>S→C: `u8 status(1=有详情) \| str text`（`GameWorld.java:6523-6531, 13728-13755`） | `D:\dev\evn\python\python.exe -m pytest server\tests\test_round85.py -q` 及定向断言 `hasattr(GameHandler, "on_attr_desc")` | 极低；仅增 2 行委托并补 `GameHandler.dispatch(337, b"\x00\x00")` 端到端单测，防止只测裸函数漏测 `GameHandler` |
| **P0-2** | 修复交任务物品奖励键名不匹配，保证 17 个任务按 `quests.json` 正确发装备/丹药 | `server/game/handlers/quest_npc.py`（`on_deliver_quest:452-456` 优先读 `reward_item_id`/`reward_item_num`，兼容 `reward_item`）；`server/tests/test_quests.py` | **Cmd 123** C→S: `i32 npcId \| i32 questId \| u8 rewardIdx`<br>S→C: `u8 0 \| i32 nextQuestId`；紧随 **Cmd 139** (`u8 mask \| ...`) + **Cmd 68** (`u8 cnt \| u8 op(0/1) \| ... RoleGoods`) | `D:\dev\evn\python\python.exe -m pytest server\tests\test_quests.py -q`（新增用例交付 `100001` 断言入包 `300011 新手木剑`、交付 `101101` 入包 `300014 龙渊神兵`） | 低；注意若原有测试依赖默认回落金创药需同步核查 `test_quests.py` 与 `test_bugfixes.py` |
| **P0-3** | 打通穿脱装备属性加成（攻/防/血）+ 等级校验 + Cmd 39 同步，并补齐真机穿脱视觉证 | `server/game/world/models.py`（`property_stats`、`role_property_payload` 接入 `equip`）；`server/game/handlers/scene_move.py`（`on_property` 传 `equip`）；`server/game/handlers/inventory.py`（`on_change_outfit` 校验 `grade >= level`、重算含 `hp_bonus` 的有效 `max_hp`）；`server/tests/test_outfit_remove.py` | **Cmd 24** C→S: `u8 opType(0/3穿,1脱) \| u8 slot`<br>S→C: `u8 1 \| u8 opType \| u8 equipSlot \| u8 bagSlot \| [op in 0,3: u8 binded \| [slot==4: u8 weaponType]] \| i32 maxHp \| i32 maxMp \| u8 speed \| u8 atkSpd \| u8 dblExp \| u8 commonCd \| i64 xiuWei \| i64 maxXiuWei \| i64 danTian`<br>**Cmd 39** S→C: `6×i32 PROPS(5,6,0,1,2,3) \| 3×(u8,str) \| 3×i32 \| 4×str \| 15×str \| u8 0 \| 2×i16 \| 3×u8` | `D:\dev\evn\python\python.exe -m pytest server\tests\test_outfit_remove.py server\tests\test_role.py -q` | 中；`roles.max_hp` 存基础血量，切忌直接把装备 `hp_bonus` 反复叠加写回库，必须用 `base_max_hp + equip_hp_bonus` 派生计算，防脱穿刷血上限 |
| **P0-4** | 修复非 0 号门派技能快捷栏映射，支持全 6 职业 `by_job` 技能图标与耗蓝/CD | `server/game/handlers/quick_use.py`（`_skill_by_id:20-24` 改导入或对齐 `models._skill_by_id` 遍历 `learned` + `by_job`）；`server/tests/test_round94.py` | **Cmd 34** C→S: `u8 cnt \| cnt×(u8 slot, u8 type, i32 skillId)`<br>S→C: `u8 0 \| u8 cnt \| cnt×(u8 slot, u8 type, i32 id, u8 flags, u8 selfType, i16 miscId, i32 leadCd, i32 cdFinal, i16 icon, i16 castRadius, i16 mp, i16 hp, u8 targetAffect, i16 affectRadius, u8 aroundRadius, u8 groupCd, i32 cdTime, u8 effType, RoleSkillEffectData, 4×u8)` | `D:\dev\evn\python\python.exe -m pytest server\tests\test_round94.py server\tests\test_round78.py -q`（新增断言 job 1–5 技能 `201/301/401/501/601` 下发 `icon > 0` 且 `mp > 0`） | 极低；`models._skill_by_id` 已有现成实现，直接复用即可消除双份漂移 |
| **P0-5** | 注册并实现背包整理 `Cmd 263` 与画质切换 `Cmd 268`，消除菜单/背包点击转圈死锁 | `server/game/router.py`；`server/game/server.py`；`server/game/handlers/inventory.py`（新增 `on_bag_tidy`）；`server/game/handlers/scene_move.py`（新增 `on_view_setting`）；`server/tests/test_bag.py` | **Cmd 263** (`GOODS_BAG_TIDY_MESSAGE`, `GameWorld.java:3115-3130, 13641-13653`)<br>C→S: `u8 bagType \| u8 actionType(0交换/合并,1拆分) \| u8 posStart \| u8 posEnd`<br>S→C: `u8 1 \| u8 cnt \| cnt×(u8 slot \| RoleGoods)`（失败回 `u8 0`）<br>**Cmd 268** (`ROLE_VIEW_SETTING_MESSAGE`, `GameWorld.java:2375-2381, 13934-13941`)<br>C→S: `u8 qualityIdx`<br>S→C: `u8 qualityIdx` | `D:\dev\evn\python\python.exe -m pytest server\tests\test_bag.py -q`（新增 Cmd 263 交换/非法槽位拒签 + Cmd 268 回显单测） | 低；Cmd 263 `actionType==0` 客户端先删 `posStart` 与 `posEnd` 再按回包 `cnt` 重插，回包必须包含受影响的真实槽位，不可回假成功丢物品 |
| **P0-6** | 建立 Git 版本控制基线 + 离线门禁自动化脚本（锚点断言补全 + 联网零外发检测 + WAL 强杀验证 + T1–T5 截图清单） | 仓库根 `.gitignore`（排除原 APK、`work/`、`dist/`、`server/data/*.db*`）；`tools/patch_a8_smali.py`（补齐 `assert` 与去 `:pushservice` 开关/或清外联检查）；新增 `tools/verify_offline_gate.py` | 不改游戏协议；静态断言 `dist/zjh-2.1-offline.apk` 无明文外网域，动态查 `/proc/<pid>/fd` + `/proc/net/tcp*` + `aapt` 权限与 Wireshark 过滤 `dns \|\| ip.dst == 39.109.109.38` | `D:\dev\evn\python\python.exe tools\verify_offline_gate.py --apk dist\zjh-2.1-offline.apk`（需含静态主机名扫描 + 存档 SHA-256 校验） | 中；切勿把 `tools/zjh.keystore`、大体积 APK 或 `server/data/zjh.db` 提交进 Git；执行 `iptables` 断网严禁使用 `svc wifi disable` |

### P1（共 4 项，影响完整游玩体验与健壮性）

| 编号 | 目标 | 改动文件 | 报文 cmd 与字段顺序 | 验收命令（可直接复制） | 风险 |
|---|---|---|---|---|---|
| **P1-1** | 补全物品详情 `Cmd 43` 从 `items.json` 读取真实说明、售价与攻防属性 | `server/game/handlers/activity.py`（`goods_detail_payload:193-207`）；`server/tests/test_bugfixes.py` | **Cmd 43** C→S: `u8 reqType \| u8 goodsType \| i32 goodsId`<br>S→C: `u8 0 \| u8 displayType(1) \| str desc \| u8 0(jobCnt) \| i32 price \| u8 extraCnt \| extraCnt×str`（`GameWorld.java:3061-3113`） | `D:\dev\evn\python\python.exe -m pytest server\tests\test_bugfixes.py -k "goods_detail or shop" -q` | 低；注意若未来切 `displayType=0` 走 `readOutFitDetail` 需完整对照 `GameWorld.java:9306-9327`，当前保持 `displayType=1` 填实 `desc`+`price` 最稳 |
| **P1-2** | 每日活动任务（`type=9` 及 `100503`）支持按日重置（可注入虚拟时钟）+ 杀怪任务校验场景/怪名 | `server/game/handlers/quest_npc.py`（`ensure_activity_quests` 按 `updated_at` 跨自然日重开；`advance_quest` 支持可选 `target_scenes`/`target_monsters`）；`server/config/quests.json`；新增 `server/tests/test_daily_reset.py` | **Cmd 125** S→C: `u8 daily0 \| u8 daily1 \| u8 maxNum(20) \| u8 cnt \| cnt×RoleQuest`；**Cmd 42** S→C: `i32 qid \| u8 state \| u8 1 \| i32 cur \| i32 npcId \| u8 flagCnt \| flags` | `D:\dev\evn\python\python.exe -m pytest server\tests\test_daily_reset.py -q`（模拟跨日 + 跨年时间戳，断言 `100501`/`100502` 复位为 `state=0, progress=0`） | 中；须为老角色兼容缺 `target_scenes` 键的默认放行，不破坏既有 `test_quests.py` |
| **P1-3** | 扩充启动期资源白名单校验，覆盖全部扩展怪、技能图标与首充图标 | `server/zjh/asset_check.py`（校验 `ALL_TEMPLATES`、`skills.json` 全部 `icon`、`FIRST_RECHARGE_REWARDS` 图标）；`server/tests/test_asset_integrity.py` | 无网络报文变动；启动前 fail-closed 拦截缺失 `obj`/`img`/`pgg` ID | `D:\dev\evn\python\python.exe -m pytest server\tests\test_asset_integrity.py -q` | 极低；若发现某 `skills.json` 图标越界可提前暴露并修正，避免真机开技能页卡 Cmd 11 |
| **P1-4** | GM 后台发行安全加固（禁用默认弱口令、默认关闭或绑定仅本机、清理 `server/work_tmp_*.py` 残留脚本） | `server/config.json`（或分离 `config.dev.json` / `config.release.json`）；`server/gm/auth.py`；归档清理 `server/work_tmp_*.py` 与 `*.bak*` | GM HTTP API（`:29080`）无协议改动 | `D:\dev\evn\python\python.exe -m pytest server\tests\test_gm_admin.py -q` | 低；清理 `*.bak*` 前须确认非符号链接且已有快照备份 |

### P2（共 3 项，增强联机/完整度与独立单机演进）

| 编号 | 目标 | 改动文件 | 报文 cmd 与字段顺序 | 验收命令（可直接复制） | 风险 |
|---|---|---|---|---|---|
| **P2-1** | 支持同场景多玩家移动广播（Cmd 133）与入场互见（Cmd 132）及私聊按接收者投递（Cmd 160 channel=1） | `server/game/handlers/scene_move.py`（`on_move`、`on_scene_ready` 互推 `sprite_view_self_payload`、离场发 `despawn_payload`）；`server/game/handlers/activity.py`（`on_chat` 解析 channel=1 尾部 `str targetName \| i32 targetId`） | **Cmd 133** S→C: `i32 spriteId \| u16 ((3<<12)\|(x&0xFFF)) \| u16 ((moveType<<12)\|(y&0xFFF)) \| u8 dir`<br>**Cmd 160** C→S (ch=1): `u8 1 \| i32 senderId \| str content \| str targetName \| i32 targetId`（`GameWorld.java:13960-13967`） | `D:\dev\evn\python\python.exe -m pytest server\tests\test_bugfixes.py -k "chat" -q` + 双客户端 socket 集成用例 | 中；需注意自身不要收到自己的移动回显导致客户端拉扯 |
| **P2-2** | 离线首充/活动领奖本地代金券化 + 排行榜从 SQLite 实时出榜 | `server/game/handlers/activity.py`（`ranking_menu_payload` 读 `roles ORDER BY grade DESC, exp DESC`；首充状态持久化并允许本地免费/银两领取）；`server/core/db.py` | **Cmd 274** S→C: `u8 cnt \| cnt×(str label, u8 0xFF, i32 id, u8 0) \| str "0"`；**Cmd 734** S→C: `u8 claimed(0显示/1隐藏)` | `D:\dev\evn\python\python.exe -m pytest server\tests\test_bugfixes.py -k "first_recharge or menus" -q` | 中；`FirstRecharge.java` 充值按钮会跳 `CardRechargeUi` 外链，若改为本地领奖需明确按钮事件协议 |
| **P2-3** | 终极真单机形态评估：将 `server/` 最小核心迁入 APK 进程内回环（消除 PC + `adb reverse` 依赖） | 独立分支/新打包脚本（评估 Chaquopy 内嵌 CPython 或纯 Java 重写 Auth+Game 本地回环线程） | 复用全部既有 29001/29002 协议，客户端直连进程内 `127.0.0.1` | 独立真机开飞行模式、拔 USB、彻底清数据连续冷启 2 次（核换新 PID）走通全主线 | 高；工作量大，建议先完成 P0/P1 并在现网 C/S 架构下通过 T1–T5 终验后再立项 |

---

## 4. 离线化残余逐项判定

> 逐项基于原包反编译产物（`work/decompiled/sources/`、`work/apk/smali_orig/`、`work/res/resources/AndroidManifest.xml`）实测取证，区分「仅依赖 root 模拟器 + `adb reverse` + `iptables` 的零改包方案」与「独立无外联离线交付」两种口径。

| 检测项 | 代码位置与外联/校验行为（Observed） | 联网时是否外联 | 结论（零改包可解 / 必须补丁） | 判定依据 |
|---|---|---|---|---|
| **1. `OnlineUpdate` 热更** | `J2ABMIDletActivity.java:170` 启动必调 `OnlineUpdate.prepare(this)`；`OnlineUpdate.smali` (`smali_orig`:1234-1238) 同步请求 `https://39.109.109.38/client-updates/update.json`（connect/read 超时 5000ms，`OnlineUpdate.java:128`）；`OnlineUpdate.java:114` 强校验协议 `https` + host `39.109.109.38`；下载后调用 `UpdateManifest.verify` 做 `SHA256withRSA` 验签（公钥见 `OnlineUpdate.java:31`）。失败分支（`smali_orig`:1416-1431）打日志 `update unavailable` 后若本地无已验证热更 zip 则退回 base `ClassLoader`。 | **是**（每次冷启必连 `39.109.109.38:443`） | **必须补丁**（开发期断网可临时容忍，但正式离线版必须补丁） | ① 联网环境下会被远端热更覆盖或下载新版 `game-*.zip`；② 断网时每次启动卡 5 秒并弹「检查游戏更新…/更新未完成」提示；③ 实测旧 base dex 与热更 `game-356` 存在差异（`tools/patch_a8_smali.py:51-53` 记录 base dex 为旧版且 child-first `GameLoader` 会遮蔽 `ConnectionConstants`），且客户端含 RSA 公钥验签，服务端无法伪造签名响应。 |
| **2. `LoginNotices` 登录公告** | `LoginNotices.java:44, 92-123, 219-376`：仅在登录页点击右上「公告」或弹窗内「刷新」时异步 GET `https://39.109.109.38/client-updates/notices.json`（5000ms 超时）；失败后保留内置 `BUILTIN` JSON（`LoginNotices.java:39`），顶部状态改为「暂时无法获取最新公告…」。 | **是**（点击公告时外联 `39.109.109.38:443`） | **零改包可解（不点不触发，断网降级内置）；零外发门禁下必须补丁** | 若只求可玩，`iptables` 拒连 `39.109.109.38` 不阻塞进游戏；但按 `offline-game-revival`「联网也不外发（0 SYN）」门禁，必须把 `LoginNotices.refresh(Context)` 短路为 `return-void`。 |
| **3. `ConnectionConstants` 域名** | `ConnectionConstants.java:5-6` 硬编码 `DNS_4_NET = "pay.zjh.open91.cc.cd:29001"`、`DNS_4_WAP = "pay.zjh.open91.cc.cd:2888"`；`TcpNetwork.java:111-152` 循环 6 次交替打开两个地址的 TCP socket。 | **是**（先做 DNS 查询 `pay.zjh.open91.cc.cd`，再连 `:29001`/`:2888`） | **开发调试期（root 模拟器）零改包可解；非 root/独立离线包必须补丁** | ① 零改包在 root 模拟器需同时配 `/etc/hosts`（把 `pay.zjh.open91.cc.cd` 映射 `127.0.0.1` 或假 IP + `iptables OUTPUT DNAT`）+ `adb reverse tcp:29001`；**纯 `iptables DNAT` 在断外网时无法解决 DNS 解析失败**，必须配合 hosts；② 一旦离开 root 环境，客户端必然外联 DNS 与远端服务器；③ 若有热更 dex，必须连同热更 dex 一起改写（`GameLoader.java:12-29` child-first）。 |
| **4. 资源校验与按需更新** | `GDataManager.java:410-470` 先查包内 `/data/<type>/<id>.<type>` 与本地 RMS，仅在 `state==0`（缺文件）时发游戏服 TCP **Cmd 11**（`GameWorld.java:17122-17143, 17495-17565`）；登录 **Cmd 277**（`GameWorld.java:3373-3416`）仅在服务端下发 `needUpdateRes==1` 时走全局资源热更。全流程不直连外部 HTTP/CDN。 | **否**（全部经游戏服 `:29002` TCP 通道） | **零改包可解** | 纯服务端方案已彻底闭合：`login_role.py:151` 固定下发 `277 -> b"\x01\x00\x00"` 跳过热更；`scene_move.py:614-628` 用本地 `work/res/resources/data` 响应 Cmd 11；配合 `asset_check.py` 严格白名单，客户端 0 缺图、0 外联。 |
| **5. 签名校验** | 全量检索 `work/decompiled/sources/{com/zjh,com/t4game,j2ab}`：`GET_SIGNATURES` / `PackageInfo.signatures` / `signingInfo` **0 命中**。唯一的密码学签名校验位于 `UpdateManifest.java:65-96`（`SHA256withRSA` 验热更清单）与 `checkFile`（SHA-256 验热更 zip）。`DeviceIdentity.java:64` 与 `PasswordCenter.java:90` 的 `SHA-256` 仅用于设备指纹与二级密码哈希。 | **否**（本地校验，无在线验签接口） | **APK 重签零阻碍；若加载自定义热更 zip 则必须补丁** | APK 本体无 Android 签名自校验，使用 `tools/zjh.keystore` 重签可正常安装运行；但原 `OnlineUpdate.prepare` 拒绝无官方 RSA 私钥签名的热更 zip，因此离线打包若需载入 `assets/zjh-offline.zip` 必须补丁 `OnlineUpdate.prepare`。 |
| **6. 附加残余：第三方 SDK 与外链 WebView** | `AndroidManifest.xml:74-131` 注册个推 `com.igexin.sdk.PushService`（`:pushservice` 独立进程，监听 `BOOT_COMPLETED`/`CONNECTIVITY_CHANGE`/`USER_PRESENT` 自动拉起并连 `sdk.open.*.igexin.com`）；`CardRechargeUi.java:26`、`J2ABMIDletActivity.java:402`、`PaymentBrowser.java:48` 硬编码发卡网 `https://catfk.com/shop/LGKJUTVC`；`Defaults.java:479, 485` 含 `39.109.109.38` 与 `zjh.t4game.com`；`AndroidManifest.xml:59-65` 含支付宝 SDK。 | **是**（个推在联网/亮屏时后台自动外联；点充值时跳发卡网/支付宝） | **必须补丁（或 Manifest 禁组件）** | 仅靠 `adb reverse` 无法拦截个推 `:pushservice` 后台外联和域名 DNS 泄露；必须在 DEX 域名表替换外联主机为 `127.0.0.1`（`tools/patch_a8_smali.py:305-322` 已覆盖 16 个主机名），并在封版前评估禁用 `AndroidManifest.xml` 中 `com.igexin.*` 广播接收器，防止后台拉起空耗与隐私外发。 |

---

## 5. 兜底路线判定

### 5.1 路线判定结论

- **结论：必须启用「最小 DEX 补丁」兜底路线（不自研客户端，保持纯 Python 本地服），并在开发调试期保留“原包 + root `hosts`/DNAT”作对照基线。**
- **为什么不能纯靠服务端解决**：
  1. **域名与 DNS 劫持边界**：`ConnectionConstants.DNS_4_NET` / `DNS_4_WAP` 在游戏连接建立前由客户端本地解析；无 root 设备无法改 `/etc/hosts` 与 `iptables OUTPUT DNAT`，且断外网时域名 DNS 解析直接失败，服务端收不到任何连接。
  2. **HTTPS + RSA 公钥验签**：`OnlineUpdate.prepare`（`OnlineUpdate.java:114`、`UpdateManifest.java:65-80`）强制校验 `https://39.109.109.38` 与官方 RSA 公钥签名；本地服务端既无该 IP 的可信 TLS 证书，也无官方私钥，无法用假更新服过检，且无法消除 5 秒启动阻塞。
  3. **child-first 双 DEX 遮蔽**：`GameLoader.java:12-29` 对 `com.t4game.*` 走 child-first，热更包 `game-356-*.zip` 自带一份 `ConnectionConstants` 与 `LoginNotices`，若不双 DEX 同步改写，补丁会被热更层覆盖。
  4. **三方 SDK 独立外联**：个推 `:pushservice` 与 `LoginNotices`、发卡网 WebView 走独立 HTTP/HTTPS 通道，完全不经过游戏服 `:29001`/`:29002`，服务端物理上不可见、不可拦。

### 5.2 最小 DEX 补丁点清单（单一构建脚本 + 锚点断言）

> 现有脚本 `tools/patch_a8_smali.py` 与 `tools/patch_a8_hot.py` 已实现核心 4 项（另含 D5 演示账号预填，正式单机版建议可选关闭）；下方列出最小必需补丁点与定位锚点：

| 补丁编号 | 类（base / hot dex） | 方法 / 字段 | smali 定位思路（锚点） | 替换内容 |
|---|---|---|---|---|
| **D1** | `com.t4game.ConnectionConstants`（**base + hot 双 dex**） | 静态字段 `DNS_4_NET`、`DNS_4_WAP` | 精确匹配 `.field public static final DNS_4_NET:Ljava/lang/String; = "pay.zjh.open91.cc.cd:29001"` 及 `:2888` 字段，替换后 `assert "pay.zjh.open91.cc.cd" not in text` | 改为 `"127.0.0.1:29001"`（局域网版通过构建参数注入宿主机 LAN IP，禁止硬编码死路径） |
| **D2** | `com.zjh.update.OnlineUpdate`（base dex） | `public static prepare(Landroid/content/Context;)Ljava/lang/ClassLoader;` + 辅助 `static offlineDex(Landroid/content/Context;)Ljava/io/File;` | 正则锚定 `.method public static prepare(Landroid/content/Context;)Ljava/lang/ClassLoader;` 至 `.end method`（`count == 1` 强制断言） | 短路网络拉取与 RSA 验签，直接从 `assets/zjh-offline.zip` 解压到 `files/zjh-offline/game-offline.zip`（建议增 `setReadOnly()` 消除 ART `Attempt to load writable dex file` 警告）并交给 `GameLoader` 加载 |
| **D3** | `com.t4game.LoginNotices`（**base + hot 双 dex**） | `private static refresh(Landroid/content/Context;)V` | 精确锚定 `.method private static refresh(Landroid/content/Context;)V`（`count == 1` 断言）；**注意**：当前 `tools/patch_a8_hot.py` 仅替换主机名未短路 `hot_smali` 里的 `refresh`，建议同步短路以防点公告弹窗显示超时提示 | 方法体直接替换为 `.locals 0` + `return-void` |
| **D4** | 全 smali 树外联主机名（**base + hot 双 dex**） | 字符串常量（`pay.zjh.open91.cc.cd`、`39.109.109.38`、`catfk.com`、`zjh.t4game.com`、`sdk.open.*.igexin.com`、支付宝/淘宝域共 16 条） | 按长度倒序替换并记录命中文件数，替换后二次扫描断言 0 残留 | 统一替换为 `127.0.0.1`（或 `127.0.0.1:29001`）；另可在 `AndroidManifest.xml` 中给个推 receiver 设 `android:enabled="false"` 彻底禁止后台自启 |

> **热更新缓存防坑提示**：每次覆盖安装新补丁 APK 后，必须清掉 `/data/data/com.t4game.jianghv/files/zjh-offline/game-offline.zip`（或让 `offlineDex` 校验长度/版本号覆盖释放），否则客户端会继续加载旧热更 zip（参见 `tools/patch_a8_smali.py:213-229` 仅判断 `length > 0` 即直接返回，**此为潜在旧包残留隐患**，建议在 D2 中比对字节数或版本文件）。

---

## 6. 执行顺序（前 5 个任务串行队列）

按依赖关系与收益排序，严格串行推进：**每完成一项必须先跑定向验收命令通过，再进入下一项**；禁止并发修改同一批文件。

| 序号 | 任务 | 核心修改范围 | 可直接交给 `codex exec` 的验收命令 / 断言 |
|---|---|---|---|
| **1** | **P0-1：补齐 Cmd 337 `on_attr_desc` 委托** | `server/game/server.py` + `server/tests/test_round85.py` | `D:\dev\evn\python\python.exe -c "import sys; sys.path.insert(0, r'E:\dev\game\醉江湖\server'); from game.server import GameHandler; from game.router import resolve; assert resolve(GameHandler, 337) is not None, 'Cmd 337 missing on GameHandler'; print('P0-1 OK')" && D:\dev\evn\python\python.exe -m pytest E:\dev\game\醉江湖\server\tests\test_round85.py -q` |
| **2** | **P0-2：修复 Cmd 123 交任务奖励键名读取** | `server/game/handlers/quest_npc.py` + `server/tests/test_quests.py` | `D:\dev\evn\python\python.exe -m pytest E:\dev\game\醉江湖\server\tests\test_quests.py -q && D:\dev\evn\python\python.exe -c "import sys, json; sys.path.insert(0, r'E:\dev\game\醉江湖\server'); qs=json.load(open(r'E:\dev\game\醉江湖\server\config\quests.json', encoding='utf-8')); src=open(r'E:\dev\game\醉江湖\server\game\handlers\quest_npc.py', encoding='utf-8').read(); assert 'reward_item_id' in src and all('reward_item_id' in q for q in qs.values()), 'reward_item_id not wired'; print('P0-2 OK')"` |
| **3** | **P0-4：修复非 0 号门派快捷栏技能映射** | `server/game/handlers/quick_use.py` + `server/tests/test_round94.py` | `D:\dev\evn\python\python.exe -m pytest E:\dev\game\醉江湖\server\tests\test_round94.py E:\dev\game\醉江湖\server\tests\test_round78.py -q && D:\dev\evn\python\python.exe -c "import sys; sys.path.insert(0, r'E:\dev\game\醉江湖\server'); from game.handlers.quick_use import _skill_by_id; assert all(_skill_by_id(sid) is not None for sid in (101,201,301,401,501,601)), 'job skills missing in quick_use'; print('P0-4 OK')"` |
| **4** | **P0-3：打通穿脱装备属性/血量加成与等级校验** | `server/game/world/models.py` + `server/game/handlers/inventory.py` + `server/game/handlers/scene_move.py` + `server/tests/test_outfit_remove.py` | `D:\dev\evn\python\python.exe -m pytest E:\dev\game\醉江湖\server\tests\test_outfit_remove.py E:\dev\game\醉江湖\server\tests\test_role.py -q`（用例必须断言：装备 `300011` 后 Cmd 39 攻击 `+8`、装备 `300021` 后 `max_hp` `+40` 且防御 `+5`、卸下后完全还原、1 级穿 15 级 `300014` 返回 `-3` 拒签；随后在 `emulator-5556` 按 `rea-video` 方式采集穿前/穿后属性面板与人物外观截图人工复核） |
| **5** | **P0-5：实现背包整理 Cmd 263 与画质切换 Cmd 268** | `server/game/router.py` + `server/game/server.py` + `server/game/handlers/inventory.py` + `server/game/handlers/scene_move.py` + `server/tests/test_bag.py` | `D:\dev\evn\python\python.exe -c "import sys; sys.path.insert(0, r'E:\dev\game\醉江湖\server'); from game.server import GameHandler; from game.router import resolve; assert resolve(GameHandler, 263) is not None and resolve(GameHandler, 268) is not None; print('P0-5 ROUTES OK')" && D:\dev\evn\python\python.exe -m pytest E:\dev\game\醉江湖\server\tests\test_bag.py -q` |

> 完成前 5 项后，执行第 6 项 **P0-6**（`git init` 基线、补丁脚本加固、在 `emulator-5556` 跑 T1–T5 与零外联抓包门禁），再按需进入 P1/P2。

---

## 7. 风险与回滚

### 7.1 快照目录命名规范

> 现状实查：`E:\dev\game\醉江湖` 尚未建立 `.git` 仓库；`server/data/zjh.db` 处于 SQLite WAL 模式且当前 `zjh.db-wal` 为 **4,124,152 字节**；已有历史快照目录 `server_backup_20261129_083516/`、`work/backup_r47b/`~`work/backup_r61/`、`server/data/backup/zjh-YYYYMMDD-HHMMSS.db`。

统一采用以下命名，**每批改动前先打快照，严禁覆盖原包 `zjh-2.1-online-update.apk` 与 `work/apk/base.apk`**：

- **源码与配置快照**：`work/snapshots/srv-YYYYMMDD-HHMM-<task_id>/`（例：`work/snapshots/srv-20261203-2200-p0-1/`），仅含 `server/{auth,core,game,gm,zjh,config,config.json}`，不拷 `logs/` 与 `.pytest_cache/`。
- **SQLite 存档快照**：沿用 `server/zjh/backup.py:25` 格式 `server/data/backup/zjh-YYYYMMDD-HHMMSS.db`（**必须同步保存同时间戳 `-wal` 与 `-shm`**，或用 Python `sqlite3.Connection.backup()` 落单一自包含一致性文件 `zjh-YYYYMMDD-HHMMSS-clean.db`）。
- **APK 产物命名**：`dist/zjh-2.1-offline-YYYYMMDD-<tag>.apk`，签后同一命令内删除 `unsigned.apk` / `aligned.apk`，`dist/` 最多滚动保留最新 2 轮成品（遵循 `offline-game-revival/references/red-lines.md:17`）。

### 7.2 回滚命令（按层级秒级回退）

1. **服务端代码 / 配置回滚（Windows PowerShell）**：
   ```powershell
   # 先在目标快照存在时覆盖回滚（示例：回滚至 p0-1 前快照）
   $snap = "E:\dev\game\醉江湖\work\snapshots\srv-20261203-2200-p0-1"
   Copy-Item "$snap\config\*" "E:\dev\game\醉江湖\server\config\" -Force
   Copy-Item "$snap\game\*"   "E:\dev\game\醉江湖\server\game\"   -Recurse -Force
   ```
2. **SQLite 存档回滚（WAL-safe，先停服务端再执行）**：
   ```powershell
   $bak = "E:\dev\game\醉江湖\server\data\backup\zjh-20261201-193557.db"
   Remove-Item "E:\dev\game\醉江湖\server\data\zjh.db-wal","E:\dev\game\醉江湖\server\data\zjh.db-shm" -ErrorAction SilentlyContinue
   Copy-Item $bak "E:\dev\game\醉江湖\server\data\zjh.db" -Force
   if (Test-Path "$bak-wal") { Copy-Item "$bak-wal" "E:\dev\game\醉江湖\server\data\zjh.db-wal" -Force }
   if (Test-Path "$bak-shm") { Copy-Item "$bak-shm" "E:\dev\game\醉江湖\server\data\zjh.db-shm" -Force }
   ```
3. **模拟器网络与端口转发回滚（锁定 `emulator-5556`，严禁碰 5554/5557）**：
   ```powershell
   $adb = "E:\dev\evn\as-sdk\platform-tools\adb.exe"
   & $adb -s emulator-5556 reverse --remove-all
   & $adb -s emulator-5556 shell "su -c 'iptables -F OUTPUT'"
   ```
4. **APK 回滚至上一稳定离线包（清理旧热更缓存）**：
   ```powershell
   $adb = "E:\dev\evn\as-sdk\platform-tools\adb.exe"
   & $adb -s emulator-5556 shell am force-stop com.t4game.jianghv
   & $adb -s emulator-5556 install -r --no-incremental E:\dev\game\醉江湖\dist\zjh-2.1-offline.apk
   & $adb -s emulator-5556 shell "su -c 'rm -f /data/data/com.t4game.jianghv/files/zjh-offline/game-offline.zip'"
   ```

### 7.3 不可逆操作清单（执行前必须人工明示确认，禁止代点/静默执行）

1. **删除或覆盖原版唯一制品**：`E:\dev\game\醉江湖\zjh-2.1-online-update.apk`、`work/apk/base.apk`、`tools/zjh.keystore`（签名私钥一旦丢失将导致已安装离线版永久无法覆盖升级，须在工作区外另存冷备并校验 SHA-256）。
2. **清空或硬删正式玩家存档**：删除 `server/data/zjh.db` / `zjh.db-wal`、执行 `DELETE FROM roles` 或对模拟器执行 `pm clear com.t4game.jianghv` / `adb uninstall com.t4game.jianghv`（卸载会连带删除 `/data/data/com.t4game.jianghv/` 全部 RMS 缓存与本地设置）。
3. **跨设备操作或全局杀伤命令**：触碰 `emulator-5554` / `emulator-5557` 或用户真机；执行 `adb kill-server`、`ldconsole quitall`、`adb shell svc wifi disable`（会直接断掉雷电模拟器 ADB 通道）。
4. **批量清理目录前未查符号链接/Junction**：清理 `work/`、`server/work_tmp_*`、`*.bak*` 前必须先执行 `Get-ChildItem -Force | Where-Object { $_.Attributes -band [IO.FileAttributes]::ReparsePoint }` 确认无目录链接，防止跨目录误删源码或私钥。
5. **切换或替换签名证书**：更换 `apksigner` 证书会导致现有安装包必须卸载重装，不可逆破坏覆盖安装升级链路。
