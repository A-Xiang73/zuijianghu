## 修复完成摘要

### Bug 1：背包扩容无效
**文件**
- `server/game/handlers/inventory.py`
- `server/game/server.py`
- `server/game/world/models.py`
- 测试：`server/tests/test_round93.py`、`server/tests/test_round94.py`

**关键改动**
- `on_pack_expand` 的 `bag_type` 兜底由 `BAG_MISC(4)` 改为 `BAG_OUTFIT(0)`；`0xFF` 未设置过页签时也默认扩装备包，避免误扩宝物包。
- 增加请求日志：`181 pack expand request role=... raw_bag_type=... action=...`。
- 成功提示改为 `"{页签}包裹已扩容至 {new_total}/60 格（向下滑动查看）"`，明确页签与总格数。
- 发送 `Cmd 178` 后按页签补发背包快照：`0→28 / 1→29 / 2→30 / 3→31 / 4→44`，快照首字节即新容量，保证客户端 `Pack` 数组与 `max*Num` 一致。
- `role_property_payload` 的 `unbindGoldCoin` 改为读取角色真实 `unbind_gold`（原写死 0），重登元宝不再归零。
- `server.py` 的 `self.pack_expand_type` 默认同步改为 `BAG_OUTFIT`。

**测试**
- 覆盖 5 个页签询价、确认、178 回包字段、对应快照命令与首字节容量；覆盖 `0xFF` 无历史时默认装备包。

---

### Bug 2：购买商品显示不存在
**文件**
- `server/game/handlers/activity.py`
- 测试：`server/tests/test_bugfixes.py`、`server/tests/test_round94.py`

**关键改动**
- `on_goods_pay` 解析顺序由 `goodsId, count, menuId` 修正为客户端真实顺序：
  ```python
  count = r.i32()
  goods_id = r.i32()
  _menu_id = r.i32()
  ```
- docstring 同步更新为 `Cmd 175：i32 数量 + i32 goodsId + i32 menuId`。

**测试**
- 修正旧用例按 `(count, goodsId, menuId)` 发包；新增按客户端顺序 `1, 100002, 100002` 成功购得“补气散”，以及旧错误顺序回“商品不存在”的回归断言。

---

### Bug 3：按键设置后快捷栏不显示图标
**文件**
- `server/game/handlers/quick_use.py`
- `server/game/world/models.py`
- 测试：`server/tests/test_role.py`、`server/tests/test_round94.py`

**关键改动**
- 重写 `_action_payload`：
  - 技能 `type=0`：按 `skill_id` 从 `skills.json["learned"]` 读取真实 `icon`、`range`、`mp`、`hp`、`cd`，写入 `cast_radius / consume_cast_point / consume_hp / cd_final / cd_time`。
  - 药品 `type=1`：从 `items.json` 按 id 取真实图标。
  - 物品/表情 `type in (3,4)`：短结构中使用真实物品图标，不再写死 `-1`。
  - 普攻 `type=2` / 功能 `type=5`：沿用 keymap 配置。
- 新增 `_write_attack_effect`，所有快捷项 `RoleSkillEffectData.typeAttack` 均写入 `(actionId=3, objId=-1)`。
- `models.keymap_payload` 默认分支改为直接复用 `_action_payload`，登录下发与 Cmd 34 回包字节完全一致，避免字段漂移。

**测试**
- 断言 `slot=6, type=0, id=101` 时 `icon==5000`、`cast_radius==3`、`consume_cast_point==8`、`cd_final/cd_time==2000`、`typeAttack==[(3,-1)]`，且字节全部消费完。
- 断言药品图标 `1002`、短结构物品图标 `1001`、登录 keymap 回放包含相同字节。

---

### Bug 4：NPC 模型不正确
**文件**
- `server/config/npcs.json`
- `server/zjh/npc_conf.py`
- `server/game/world/scene_manager.py`
- 预览图：`work/shots/npc_models_fix.png`

**关键改动**
- 在现有可用完整人形段 `24900–24929` 内做语义重映射：
  - 江湖郎中 / 管家 / 老者类 → `24925`
  - 铁匠 / 银匠 / 壮汉类 → `24920`
  - 商人 / 掌柜 / 书童 / 茶商类 → `24911`
  - 乞丐 → `24922`
  - 药师 / 太医 / 药铺掌柜保持 `24926`
  - 守卫、捕快、女性角色、说书人等保持原匹配。
- 三处配置（JSON、`DEFAULT_NPCS`、`SCENE_NPCS`）同步更新。
- 生成修复后对照预览图 `work/shots/npc_models_fix.png`。

**测试**
- 新增断言：同场景 NPC 不重复、obj 均在 `24900–24929`、关键身份映射正确。

---

### Bug 5：主角攻击野怪无动作
**文件**
- `server/config/skills.json`
- `server/game/world/models.py`
- `server/game/handlers/quick_use.py`
- 测试：`server/tests/test_static_conf.py`、`server/tests/test_role.py`、`server/tests/test_round94.py`

**关键改动**
- `skills.json.normal_attack` 增加 `"action_id": 3`、`"attack_obj_id": -1`。
- `skill_payload()` 普攻段 `RoleSkillEffectData` 由 5 个空列表改为：
  - `typeCast: 0`
  - `typeAttack: 1 条 (actionId=3, objId=-1)`
  - `typeBeattack/typeTarget/typeBuff: 0`
- 快捷栏 Cmd 33/34 同样写入攻击动作，放技能/普攻都有动作。
- 保持 `on_sprite_skill` 对客户端 `actionId` 的透传逻辑不变。

**测试**
- 按客户端 `RoleSkillEffectData.init(0)` 字节布局逐字节校验 `skill_payload()`、`keymap_payload()`、`_action_payload()`；更新原固定 hex 常量。

---

## 验证结果

```
python -m pytest server/tests -q
209 passed, 1 warning in 19.79s
```

唯一 warning 为 `.pytest_cache` 目录权限不可写（`WinError 5`），不影响测试结果。

## 约束执行情况
- 未重启 `29001/29002` 进程。
- 未操作 `emulator-5554`。
- 未执行 `git commit`。
- 注意：运行中的服务端仍加载旧代码，改动需由你确认后重启进程才会在实机生效。