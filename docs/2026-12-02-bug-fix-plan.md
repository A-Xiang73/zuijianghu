# 2026-12-02 醉江湖 5 项 Bug 修复方案（交接 Codex 执行）

> 本文档基于最新服务端代码、运行日志（`server/logs/server.log`）、数据库（`server/data/zjh.db`）与反编译客户端源码（`work/decompiled/sources/com/t4game/`）定位整理。
> 约束：严禁改动 `emulator-5554`；修改后运行 `pytest server/tests -q` 全量通过；不主动 `git commit`；不要私自重启正在运行的 29001/29002 进程（如需重启验证请先汇报由用户确认）。

---

## Bug 1：背包扩容无效

### 现状与根因
1. 服务端 `server/game/handlers/inventory.py::on_pack_expand`（Cmd 181/178）已实现扣 `unbind_gold` 并落库 `bag_slots_json`（`zjh.db` 中角色 6 已写入 `{"0": 30, "4": 50}`）。
2. 但存在以下实际缺陷导致玩家感知“扩容无效”：
   - **未下发最新背包快照 + 提示不清晰**：`on_pack_expand` 扩容后仅发 `Cmd 178`，提示语仅写 `"扩容成功，包裹增加 5 格"`，未告知是哪一个页签以及当前总格数；客户端包裹面板一屏固定 4×5=20 格，新增的 5 格在滚动区下方，视觉上无明显变化。
   - **元宝字段与页签同步需加固**：核查 `GameWorld.java:7381-7405`（`processServiveListCommitMessage`）中 `this.user.unbindGoldCoin = this.readBuffer.getInt()` 与登录时 `processRolePropertyMessage`（`GameWorld.java:6865`）下发单位是否一致；并在扩容成功后同步推一次对应页签的背包快照包（`28/29/30/31/44`），确保客户端 `Pack` 数组与 `max*Num` 绝对一致。
   - **排查装备页发 `04` 现象**：检查 `server/game/handlers/inventory.py` 中 `pack_expand_type` 的回退默认值（当前默认 `BAG_MISC=4`，当 `bag_type` 为 `0xFF` 且 `pack_expand_type` 未设置时会误扩宝物包），改为默认 `BAG_OUTFIT=0`，并在日志中打印 `bag_type` 与 `action`。

### 修改清单
- `server/game/handlers/inventory.py::on_pack_expand`：
  1. `pack_expand_type` 兜底默认改为 `BAG_OUTFIT`（0），记录详细日志。
  2. 成功提示文案改为 `f"{bag_name}包裹已扩容至 {new_total}/{BAG_SLOTS_LIMIT} 格（向下滑动查看）"`（`0=装备/1=药品/2=材料/3=任务/4=宝物`）。
  3. 发送 `Cmd 178` 后，补发该页签的背包快照（`28/29/30/31/44`），确保 `Pack` 容量与服务端一致。
  4. 核对 `unbind_gold` 在 `models.py` 登录包与 `178` 回包中的单位一致性。
- 补充/更新单元测试：覆盖 5 个页签（0..4）询价、确认扩容、重登快照首字节容量校验、回包 178 + 快照双发断言。

---

## Bug 2：购买商品显示不存在（100% 实锤协议字段顺序反了）

### 根因实证
- 客户端 `GameScreen.java:12961`：
  `this.gameWorld.sendPayForGoodsPayMessage(Integer.parseInt(this.chatContent), indexGood.getId());`
- 客户端 `GameWorld.java:15013-15018`：
  - 第 1 个 `i32`：`count`（购买数量）
  - 第 2 个 `i32`：`goodsId`（商品 ID）
  - 第 3 个 `i32`：`menuId`
- 日志实证（`server/logs/server.log`）：
  `cmd=175 sid=1 len=12 00000001 000186a2 000186a2`（`count=1, goods_id=100002 补气散, menu_id=100002`）。
- 服务端 `server/game/handlers/activity.py:394-403` 把 `goods_id` 与 `count` 读反了，把数量 `1` 当成了 `goods_id`，导致 `1 not in SHOP_ITEM_IDS` 必定报错 `"商品不存在"`。

### 修改清单
- `server/game/handlers/activity.py::on_goods_pay`：
  - 将解析顺序修正为：
    ```python
    count = r.i32()
    goods_id = r.i32()
    _menu_id = r.i32()
    ```
  - 修正函数 docstring 注释为 `Cmd 175：i32 数量 + i32 goodsId + i32 menuId`。
- 同步检查并更新 `server/tests/` 中所有调用 Cmd 175 的单元测试，确保按客户端真实字节序（`count, goods_id, menu_id`）测试购买成功（如 `1, 100002, 100002`）与商品不存在分支。

---

## Bug 3：按键设置后没有在下方显示（100% 实锤图标写死 `-1`）

### 根因实证
- 日志实证：`cmd=34 len=19 03 06 00 00000065 07 00 00000066 08 00 00000067`（slot 6/7/8 分别设为技能 101/102/103）。
- `server/game/handlers/quick_use.py::_action_payload()`（第 58–99 行）在组装 Cmd 34 回包（以及 `models.py::keymap_payload` 登录下发 Cmd 33）时，**完全没有根据 `action_type` 和 `skill_id` 查询真实图标与属性**，全部硬编码使用了 `skills.json["keymap"]`（普攻配置），其中 `icon = -1`！
- 客户端 `readRoleQuickAction`（`GameWorld.java:9452`）读到 `QUICK_SKILL_ICONID = -1`，下方快捷栏 2/3/4 号槽（slot 6/7/8）因此渲染为空白！药品/宝物/功能（`type in (1, 3, 4)`）同样被写死 `-1`。

### 修改清单
- `server/game/handlers/quick_use.py::_action_payload(slot, action_type, skill_id)`：
  1. 当 `action_type == 0`（技能）时：从 `skills.json["learned"]` 按 `skill_id` 查找技能，写入真实 `icon`（如 5000/5008/5030/5044）、`cast_radius`（可用 `max(1, int(skill.get("range", 1)))`）、`consume_cast_point`（`mp`）、`consume_hp`（`hp`）、`cd_final` 与 `cd_time`（`int(skill.get("cd", 10)) * 100` ms）；并为其 `RoleSkillEffectData` 的 `typeAttack` 填入 1 条动作 `(action_id=3, obj_id=-1)`（其余 4 段为 0），使快捷栏施放技能时有动作。
  2. 当 `action_type == 1`（药品）或 `action_type in (3, 4)`（物品/功能/宝物）时：尝试从 `server/config/items.json` 按 `skill_id` 查真实 `icon`，找不到再回退 `-1`；注意 `type == 1` 走完整 `RoleQuickUse` 结构（`GameWorld.java:9428-9452`），`type in (3, 4)` 走短结构（`type + i32 id + i16 icon`）。
  3. 当 `action_type == 2`（普攻）时：沿用 `_KEYMAP_CFG`，并同样在 `RoleSkillEffectData.typeAttack` 写入 `(3, -1)`。
- 同步检查 `server/game/world/models.py::keymap_payload`（无 overrides 时的默认分支），保持与 `_action_payload` 一致（直接复用 `_action_payload` 最佳）。
- 补充单元测试：验证 `slot=6, type=0, id=101` 时回包中 `icon == 5000`、`typeAttack == [(3, -1)]`，且 `keymap_payload` 登录回放一致。

---

## Bug 4：NPC 模型不正确

### 根因实证
- 当前 `server/config/npcs.json`、`server/game/world/scene_manager.py`、`server/zjh/npc_conf.py` 选用的 `24900–24928` 段（见 `work/shots/npc_models_r87.png`）全部是重甲武将/弓手/巨剑兵/战将模型，导致新手村「药师」「江湖郎中」「杂货商人」在画面中都是暗黑重甲大汉，与身份严重不符。

### 修改清单
- 在 `tools/out/obj_index.csv` 与 `work/res/resources/data/obj/` 中排查除 `24900–24928` 以外的所有完整人形 `obj`（特别是 `objectType == 4` 非玩家段、或 `248xx` / 其他有效人形 NPC 段，要求 `missingImages == 0` 且能被 `GNPC` 正常渲染）：
  1. 若存在更贴合古风城镇平民/文士/医者/商贩/铁匠/守卫的模型，优先替换为语义匹配的古风 NPC 模型，并生成对照预览图保存到 `work/shots/npc_models_fix.png` 供复核；
  2. 同步更新三处：`server/config/npcs.json`、`server/game/world/scene_manager.py`、`server/zjh/npc_conf.py`（以及必要的 `scene_move.py` 动态池）；
  3. 保证同场景 NPC 不撞脸、不与本图野怪撞脸、全部通过 `asset_check` 与现有 NPC 单测。

---

## Bug 5：主角攻击野怪没有动作（结论：不是因为没拿武器）

### 根因实证
- 解析 `work/res/resources/data/obj/117.obj`（空手模型）的 `actionAnimList` 证实：空手本身就有完整的 `actionId = 3` 攻击动画（`[(0,[0,-1,1,2]), (1,[6,-1,7,8]), (3,[3,-1,4,5]), (9,[9,-1,10,11])]`），**不是因为没拿武器**。
- 真正根因：
  1. 客户端普攻调用 `this.user.setAttackActionList(this.normalAttackAction)`（`GameWorld.java:11105-11107`），由 `RoleSkillEffectData.setAttack(GSprite)`（`RoleSkillEffectData.java:186-190`）取 `typeAttack[0]` 播放 `gSprite.setActType(5); gSprite.setAction(skillActionId, gSprite.dir)`。
  2. 服务端 `server/game/world/models.py::skill_payload()`（Cmd 27）下发 `normalAttackAction0` 时，第 970–971 行把 `typeCast / typeAttack / typeBeattack / typeTarget / typeBuff` **全发成了 `0`（空列表）**，导致 `typeAttack == null`，角色攻击完全无动作，且客户端发给服务端的 `Cmd 136` 中 `actionId == 0`。
  3. 同理，Cmd 33/34 下发的技能 `RoleSkillEffectData` 5 个段也全写死 `0`，放技能也无动作。

### 修改清单
- `server/config/skills.json`：在 `normal_attack` 中增加 `"action_id": 3`（以及可选的 `"attack_obj_id": -1`）。
- `server/game/world/models.py::skill_payload()`：
  - 将第 970–971 行的 5 个 `u8(0)` 改为按 `RoleSkillEffectData.init`（`type == 0`）格式写入：
    - `typeCast`: `u8(0)`
    - `typeAttack`: `u8(1)` + `u8(action_id)`（默认 3）+ `i16(-1)`（`skillActionObjectDataId = -1`，不读 `skillActionSpecialEffectDataId`）
    - `typeBeattack`: `u8(0)`
    - `typeTarget`: `u8(0)`
    - `typeBuff`: `u8(0)`
- `server/game/handlers/quick_use.py::_action_payload()` 与 `server/game/world/models.py::keymap_payload()`：
  - 同样在 `RoleSkillEffectData`（`type == 0`）的 `typeAttack` 段写入 `u8(1) + u8(3) + i16(-1)`，其余 4 段 `u8(0)`。
- 检查 `server/game/handlers/combat.py::on_sprite_skill`：确认客户端发来 `actionId=3` 时透传到 `skill_result_payload`，保持动作同步。
- 更新/补充单元测试：严格按客户端 `RoleSkillEffectData.init(0)` 字节布局校验 `skill_payload()`、`keymap_payload()`、`_action_payload()` 的每一个字节。

---

## 验收标准
1. 运行 `pytest server/tests -q` 全部通过，无回归。
2. 输出清晰修改摘要：列出每个 Bug 改了哪些文件、关键改动点、以及 `pytest` 结果。
3. 严禁重启当前运行中的 29001/29002 进程，严禁操作 `emulator-5554`，不主动 `git commit`。
