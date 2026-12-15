# CODEX M4 交付说明：战斗、怪物、背包、任务

实施范围：`server/`、`tools/`、`docs/`。未修改 `work/decompiled` 与 APK，未重启 29001/29002
上的在线进程。

验证结果：`python -m pytest server/tests -q` → **28 passed**（原 21 个 + 新增 7 个）。
`tools/mock_client.py` 已在临时端口起服跑通“进服 → 打怪 → 掉血 → 死亡 → 得经验 → 交任务”。

---

## 1. 改动文件

| 文件 | 类型 | 内容 |
|---|---|---|
| `server/zjh/world.py` | 新增 | 怪物模板、出生、扣血、死亡、定时重生 |
| `server/zjh/combat.py` | 新增 | 137/140/109/139/132 报文构造 |
| `server/zjh/inventory.py` | 新增 | RoleGoods 序列化、28/29/30/31/44/68 报文 |
| `server/zjh/quests.py` | 新增 | RoleQuest 序列化、120/121/122/123/125/42 报文 |
| `server/zjh/game_server.py` | 修改 | 136/143/40/120/121/122/123/125 分发；进服背包与任务快照；NPC/怪物分开发送；重生广播线程 |
| `server/zjh/store.py` | 修改 | `bag`、`role_quests` 表；背包增删改查；任务状态持久化；`update_vitals` 支持 max_hp/max_mp |
| `server/zjh/role.py` | 修改 | `sprite_view_npc_payload` 增加 `can_hit` / `max_hp` |
| `tools/dex_method.py` | 新增 | 从 DEX 指令流导出任意方法的 invoke/const 序列（用于核对被 jadx 跳过的方法） |
| `tools/mock_client.py` | 修改 | 增加 120/122/136/123 全链路，动态解析 132、怪物 canHit 与血量 |
| `server/tests/test_combat.py` | 新增 | 扣血、击杀、经验、升级、掉落、任务、复活、重生 |
| `server/tests/test_bag.py` | 新增 | 背包布局、4 种 68 op、SQLite 持久化、进服快照 |
| `server/tests/test_game_flow.py` | 修改 | 进场景 132 数量由 4 调整为 4 NPC + 4 怪物 |

---

## 2. 协议与字段依据

### 2.1 战斗

| Cmd | 方向 | 字段 | 依据 |
|---|---|---|---|
| 136 | C→S | `int targetId, byte targetType, short targetX, short targetY, byte 1, byte actionId, byte dir, short skillId, short selfX, short selfY, byte speed` | `GameWorld.java:9862-9906` |
| 136 | 服务端解析 | 仅消费 targetId/targetType，剩余字段按上行布局跳过 | `GameWorld.java:7707-7756` |
| 137 | S→C | 首字节 `0` = 无结算明细 | `GameWorld.java:7769`；DEX 指令流偏移 25→564 的零分支不再读字段 |
| 140 | S→C | `int spriteId, byte type, int curHp, int curMp` | `GameWorld.java:7669-7682` |
| 109 | S→C | `int64 totalExp` | `GameWorld.java:1916-1920` |
| 139 | S→C | `byte mask`；bit0 `int64 money`、bit2 `int64 exp`、bit3 `short grade + int64 nextExp + int maxHp + int maxMp + ubyte freePts + short expGain` | `GameWorld.java:9350-9394` |
| 132 | S→C | `int spriteId, byte type, byte appearEffect, byte action`；`action != 0` 走离场 | `GameWorld.java:8322-8551`（移除分支 8535-8549） |
| 143 | C→S | `byte 0, byte actionId, byte dir, short skillId`，服务端只记录 | `GameWorld.java:9843-9857` |
| 40 | C→S | `byte reliveType, byte param`；回 `byte 1` | `GameWorld.java:7024-7052` |

击杀流程：136 → 扣怪物 HP → 137 → 140(怪物)。HP 归零后依次发 132(action=1)、
140(自身)、109、139、68(有掉落时)、42(有进行中任务时)。怪物在 `respawn_seconds`
（默认 8 秒）后由后台线程按 `home_x/home_y` 重新发 132(action=0) 出生。

### 2.2 怪物

- 模板：`server/zjh/world.py:15-18`，objDataId 使用 `2013/2014/2015/2016`，
  均存在 `work/res/resources/data/obj/<id>.obj`（测试逐个 `os.path.isfile` 校验）。
- 数量 4 只（需求 3~5），围绕进场景坐标按固定偏移分布。
- 精灵 id：`800000 + sceneId * 100 + index`；NPC id：`900000 + sceneId * 10 + index`。
- `push_scene_npcs` 先发 4 个 `canHit=0` 的 NPC，再发 `canHit=1, hp>0` 的怪物。

### 2.3 背包

| Cmd | 条目顺序 | 依据 |
|---|---|---|
| 28 装备 | `byte maxSlots, byte cnt, (RoleGoods, byte slot)[]` | `GameWorld.java:6853-6859` |
| 29 药品 | `byte maxSlots, byte cnt, (byte slot, RoleGoods)[]` | `GameWorld.java:6707-6716` |
| 30 材料 | 同 29 | `GameWorld.java:6838-6847` |
| 31 任务品 | 同 29 | `GameWorld.java:7013-7022` |
| 44 杂物 | `ubyte maxSlots(<=127), ubyte cnt, (ubyte slot, RoleGoods)[]` | `GameWorld.java:6849-6851`；`CampaignBoxClient.java:119-203` |
| 68 | `byte opCnt`；op0 新增=`byte slot + RoleGoods`，op1 改数量=`byte bagType + byte slot + byte num`，op2 删除=`byte bagType + byte slot`，op3 静默新增=`byte slot + RoleGoods` | `GameWorld.java:6613-6669` |

RoleGoods 公共字段（`GameWorld.java:10861-10867`、`AbstractRoleGoods.java:29-41`）：

```
byte type, int id, string name, short icon, ubyte level,
byte canUseBits, byte attrBits, byte num, byte subType0
```

类型追加：

- 装备（type 0）：`byte maxHole, byte hole, byte upGrade, byte starCnt + byte[],
  int gearScore, byte breakage, short image`（`RoleOutfit.java:96-111`）。
- 任务品（type 3）：`int questId`（`RoleQuestGood.java:11-20`）。
- 杂物（type 4）：`bool skillOn, bool hasPosList`，当前只写两个 0（`RoleMisc.java:21-25`）。

掉落写入 `bag` 表：`(role_id, bag_type, slot, goods JSON)`；药品/材料自动合并数量。
`test_bag.py` 与 `test_combat.py` 均验证重开 `Store` 后仍能读回。

### 2.4 任务

| Cmd | 字段 | 依据 |
|---|---|---|
| 120 | `string welcome + 5 组(byte cnt + [int qId, string name, (组 0/3/4) byte zhuXian]) + short funcCnt` | `GameWorld.java:5444-5521` |
| 121 | `byte 0 + string text + int npcId + byte flagCnt(0)` | `GameWorld.java:6123-6154` |
| 122 | 成功 `byte 0 + RoleQuest`；失败 `byte 1 + string` | `GameWorld.java:1855-1880` |
| 123 | `byte 0 + int nextQuestId(0)` | `GameWorld.java:2608-2665` |
| 125 | `byte daily0, byte daily1, byte maxNum(20), byte cnt + RoleQuest[]` | `GameWorld.java:6930-6944` |
| 42 | `int questId, byte state, byte condCnt, int[] cur, int npcId, byte flags(0)` | `GameWorld.java:6959-7011` |

RoleQuest 序列化依据 `GameWorld.java:1282-1327`：`type, id, starLevel, name, intro,
level, stateBits, [time], condCnt + (name,total,cur,unit)[], npcCnt + (name,x,y,z)[]`。

任务定义在 `server/zjh/quests.py`：`100001 初入江湖`，击杀 3 只怪，奖励 120 经验、
200 银两、2 个金创药；状态机 `未接(无行) → 进行中(0) → 可交(1) → 已交(2)`，
存于 `role_quests` 表。

---

## 3. SQLite 变更

新增两表（`store.py` 的 `_init` 自动创建，旧库原地升级）：

```sql
CREATE TABLE bag(
  role_id INTEGER NOT NULL, bag_type INTEGER NOT NULL, slot INTEGER NOT NULL,
  goods TEXT NOT NULL, updated_at INTEGER NOT NULL DEFAULT 0,
  PRIMARY KEY(role_id, bag_type, slot));

CREATE TABLE role_quests(
  role_id INTEGER NOT NULL, quest_id INTEGER NOT NULL,
  state INTEGER NOT NULL DEFAULT 0, progress INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL DEFAULT 0,
  PRIMARY KEY(role_id, quest_id));
```

角色经验、等级、HP/MP、银两继续写入 `roles`（`update_vitals` 新增 `max_hp/max_mp`）。

---

## 4. 测试与复现

```
python -m pytest server/tests -q
# 28 passed
```

新增覆盖：

- `test_combat.py::TestMonsterManager::test_damage_death_and_respawn`：objDataId 真实存在、
  扣血、死亡、定时重生、原位满血。
- `test_combat.py::TestCombatFlow::test_attack_damage_kill_exp_drop_and_quest`：
  120→122 接任务，3 次击杀逐次校验 137/140、132/140/109/139/68/42，升级、掉落入库、
  123 交任务与重启读回。
- `test_combat.py::TestCombatFlow::test_relive_restores_full_hp`：40 回 `byte 1` 且 140 满血。
- `test_bag.py`：RoleGoods 两种槽位顺序、68 四种 op、`bag` 表合并/删除/重开读回、
  进服 28/29/30/31/44 快照。

无头端到端：

```
python tools/mock_client.py 127.0.0.1 29001 29002
```

已在临时端口（非 29001/29002）验证完整输出，最终打印 `M2/M3/M4 mock client: ALL OK`。

---

## 5. 重启命令（未执行）

当前 29001/29002 仍是旧进程。新代码生效需由操作者手动重启：

```powershell
cd E:\dev\game\醉江湖
# 先结束占用 29001/29002 的旧 python 进程，再启动
python server/run.py
```

后台启动可用：

```powershell
Start-Process -FilePath python -ArgumentList "server\run.py" `
  -WorkingDirectory "E:\dev\game\醉江湖" -WindowStyle Hidden
```

---

## 6. 未验证项

1. **137 完整命中明细未还原**：`processSpriteSkillResultMessage`（`GameWorld.java:7769`）
   被 jadx 跳过。用 `tools/dex_method.py` 核对了指令流：首字节为 0 时直接走
   `Defaults.testOpenSystemSet(2,4)` 返回，不再读字段；因此当前发送 `00`（无结算明细），
   伤害数值由 140 同步。偏移 33-560 的命中/暴击/飘字明细字段尚未逐字段还原。
2. **未接真机/模拟器**：所有断言来自 Python 无头协议测试；客户端实际 UI（飘字、背包图标、
   任务面板排版）未在 APK 内验证。
3. **139 bit1 物品列表未使用**：掉落入包走 68，避免重复实现 `fuctionReadGoodsListForAlert`。
4. **怪物模型外观未核对**：objDataId 只保证文件存在，未确认四个 id 的视觉是否为怪物。
5. **图标资源**：药品使用 icon 1001（对应 `data/pgg/1.pgg` 存在），未验证图标索引在 pgg 内有效。
6. **多人并发**：怪物状态是进程内共享；重生广播按场景遍历在线 handler，未做压力测试。
