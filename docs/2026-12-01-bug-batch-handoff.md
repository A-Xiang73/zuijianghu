# 2026-12-01 真机问题批次交接（8 项）

> 本文件由 ydy-dev 会话整理（用户在那边误发了一批醉江湖的 bug 截图）。
> 所有结论都来自本仓库日志与 `work/decompiled/` 反编译源码，**未修改任何醉江湖代码**。
> 新会话请先按本文复现，再动手；修复后必须真机回归。

## 0. 环境与约束

| 项 | 值 |
|---|---|
| 项目根 | `E:\dev\game\醉江湖` |
| 启动 | `python server/run.py`（认证 29001 / 游戏 29002；真机加 `--game-host`） |
| 实时日志 | `server/logs/server.log`（`unhandled cmd=<n> payload=<hex>` 是未注册命令） |
| 客户端源码 | `work/decompiled/sources/com/t4game/`（字段行号以这里为准） |
| 单元测试 | `pytest server\tests -q`（r92 时 181 passed） |
| 模拟器 | `emulator-5556`（雷电 2，1280x720）；`tools/redirect_emulator.ps1 -Serial emulator-5556` |
| 禁止 | 不要动 `emulator-5554`（用户另一个游戏） |
| 服务状态 | 整理时 29001/29002 正在运行（Python 进程），**重启前必须征得用户同意** |
| 规则 | 中文回复；不主动 commit；改完先跑测试；真机验证后再汇报 |

日志里今晚（2026-12-01 22:40 之后）实测未处理命令：
`cmd=129 payload=00670000`、`00650000`；`cmd=181 payload=0402`。
`cmd=34`/`118`/`131`/`498` 的 unhandled 行都是更早（handler 尚未加入时）的旧日志。

---

## 1. 技能详情一直转圈（Cmd 129）——P0，可直接实现

**现象**：技能列表点「详情」永久加载。

**证据**：`unhandled cmd=129 payload=00670000`（skillId=0x67=103 烈焰掌，sub=0）、
`00650000`（101 破空斩）。

**协议**（`GameWorld.processSkillDetail` 12308、`processMagicGeniusDetailMessage` 3453）：

```
请求： i16 skillId + i16 sub
响应： u8 1
       u8 type            # 0 主动 / 1 被动
       string 描述
       u8 当前等级
       u8 武器数 + weapon bytes
       u8 范围
       u8 吟唱
       i16 冷却           # 客户端 /10
       i16 内力
       i16 生命
       u8 效果行数 + strings
       u8 下一等级块(0=无)
```

**落地建议**：
- `server/config/skills.json` 每条技能补 `desc`、`effects[]`、`next_level`（可空）。
- `server/game/world/models.py` 加 `skill_detail_payload(skill_id, sub)`。
- 新增 `server/game/handlers/combat.py::on_role_skill_detail`，注册
  `router.py: 129`，`server.py` 加转发。
- 未知 skillId 也要回包（type=0、描述「未知技能」、等级 1、其余 0），否则客户端继续转圈。
- 测试：正常/未知/短包三条，断言首字节 1 且可被 Reader 顺序读完。

---

## 2. 包裹扩容一直转圈（Cmd 181 / 178）——P0，需补数据模型

**现象**：包裹里点「包裹扩容」永久加载。

**证据**：`unhandled cmd=181 payload=0402`（bagType=4 宝物，action=2 询价）。

**协议**（`GameWorld.java:7352-7395`、`15153-15165`、`GameScreen.java:1129/8915`）：

```
询价  C→S  cmd 181: u8 bagType + u8 2
      S→C  cmd 181: u8 1 + i16 价格(分, 金元宝*100)
                    u8 != 1 时客户端提示「你没有足够的钱！」
确认  C→S  cmd 181: u8 bagType + u8 3   （AlertProcess.java:212 发 -1 → 用上次 bagType）
      S→C  cmd 178: u8 1 + string 提示 + i32 金元宝余额
                    + u8 bagType + u8 新格数
            失败 cmd 178: u8 0 + string 原因
```

`processServiveListCommitMessage` 用 `pack.addBagBlockNum(bagType, 新格数-当前格数)`
（客户端本地扩容），所以 178 的「新格数」必须是扩容后的**总格数**。

**当前代码缺口**：
- `server/zjh/inventory.py:27` 只有常量 `MAX_BAG_SLOTS = 20`，`bag_payload`/`empty_bag_payload`
  写死 20，客户端 5 个页签（装备/药品/材料/任务/宝物）共用。
- `roles` 表（`server/core/db.py:30`）没有金元宝字段，也没有每包容量字段；全服只有
  `money`（银两）。
- 需要决策：金元宝来源（新列默认 0 / 固定赠送 / 用银两计价）与价格表；建议
  新增 `unbind_gold INTEGER DEFAULT 0`、`bag_slots_json TEXT DEFAULT '{}'`，
  在 `ROLE_MIGRATION`/`OPTIONAL_ROLE_COLUMNS` 同步迁移。
- 扩容后所有 `bag_payload(bag_type, ...)` 的首字节要改成角色当前容量；`getMaxBagBlockNumBy`
  依赖它。
- 价格：截图「包裹扩容 39●5●」很可能是 39 金元宝 + 5 格（待用户确认）。
- 提示：现在没有充值/金元宝获取途径，需给个可玩的初始值（例如新号送几百），否则功能永远买不起。

---

## 3. 隐藏头盔一直转圈（Cmd 439）——P0，小改动

**现象**：包裹页勾选「隐藏头盔」后转圈。

**证据**：`MessageCommands.UPDATE_HAIR_MESSAGE /* 439 */` → `processHideArmet()`
（`GameWorld.java:4988/3199`）；`sendIfHideArmet(boolean)`（`14603`）**发空包**，
客户端靠回包里的 u8 决定状态：`isHideHeld = (b == 1)`。

**协议**：
```
C→S cmd 439: 空 payload
S→C cmd 439: u8 1/0     # 1=隐藏，0=显示
```

**落地建议**：
- `roles` 加 `hide_helmet INTEGER NOT NULL DEFAULT 0`（同步迁移）。
- 新增 `handlers/inventory.py::on_hide_helmet`：读旧值取反（客户端不传目标值），落库，
  回 `u8 新值`。
- `models.py:909` 的 `w.u8(0)  # isHideHeld` 改为读角色字段，登录/进场后状态一致。
- 注意：客户端发的是空包且忽略参数，服务端必须自己翻转，不能依赖 payload。

---

## 4. 按键设置无法设置（Cmd 34）——先复现，可能已修

**现象**：按键设置界面无法保存。

**现状**：`server/game/handlers/quick_use.py` 已实现（r90–92），真机曾验证
「同一技能点两下装入槽位 → 提交成功」（`work/keys13.png`）。日志里唯一的
`unhandled cmd=34 payload=01000200000000` 是 2026-11-30 18:32，早于 handler 加入。

**先查**：
1. 当前进程是否加载了最新代码（改完 34 后是否重启过）；复现时抓
   `cmd=34` 是否到达、回了什么。
2. 客户端提交条件（`GameScreen.java:9869-9925`）：
   - `getChangeQuickUseNum() != 0` 才会发 `sendQuickUse()`；
     完全没有差异时只提示「技能快捷键设置没有改变」，**不会发任何包**。
   - `gameWorld.Attackflag == true`（战斗状态）会提示「战斗状态不能使用」。
   - 选中技能后需要**点两下**（中键/二次点击）才装入槽位，单击只是选中。
3. 回包要求：`processChangeQuickUseMessage`（`2383`）读 `result==0` 后再读
   `cnt + cnt*(slot, RoleQuickAction)`；当前实现回全量，理论上正确。若真机仍卡，
   对比 `_action_payload` 字段与 `readRoleQuickAction`（`GameWorld.java:9423`）逐字段核对。

**结论**：不要先改代码，先复现并拿新日志；很可能是操作方式或旧进程。

---

## 5. NPC 模型「全错」——需用户确认外观

**现状**：r87–92 已把 1012–1052 头像段换成 24900–24929 全身人形，但**语义仍不匹配**。
对照图 `work/shots/npc_models_r87.png`：

| 配置里的身份 | obj | 实际模型 |
|---|---|---|
| 药师 | 24926 | 绿袍持杖老者（勉强） |
| 江湖郎中 | 24916 | **蓝甲持剑武将/女性剑客**（明显不对） |
| 首饰商/医女 | 24918 | 青蓝衣裙女子（更像医女） |
| 村口守卫/捕快 | 24907 | 灰甲长枪兵 |
| 杂货商人/掌柜 | 24919 | 深色长袍老者 |
| 铁匠/银匠 | 24920 | 赤膊人形蛮兵（不像铁匠） |

用户截图（场景 1001）里「药师[药]」旁边是重甲武将外观，与身份不符。

**落地建议**：
1. 先在 1001 复现，逐个 NPC 截图，与 `work/objprev/`（196 张模型预览）比对。
2. 按语义重挑：守卫类 24902/24906/24907；商人 24919/24905；药师/郎中 24918（医女）
   或其它文士模型；铁匠优先找持锤/围裙模型。
3. 同时改三处：`server/config/npcs.json`、`game/world/scene_manager.py::SCENE_NPCS`、
   `zjh/npc_conf.py`；野外动态 NPC 走 `scene_move.py::_resolved_npc_objs`，需保证
   本图 NPC 组合不重复（r92 有测试）。
4. 若用户有原版游戏的 NPC 外观参考，以参考为准；否则把候选模型图发给用户确认。

---

## 6. 导航 / 传送有问题（Cmd 8）——传送未实现

**现状**：`handlers/quest_npc.py::on_npc_lead`（681 起）把 mode 1（导航）和 mode 5（传送）
**同等处理**：都回 cmd 8 成功 + cmd 549 路径，让玩家自己走过去。没有轻功丹消耗、
没有瞬移，客户端「传送」自然看起来没效果。

**已核实协议**：
```
C→S cmd 8: u8 mode(1=导航 / 5=传送) + i16 sceneId + i32 npcId
           mode 1 追加 "NAV1" + i32 generation
S→C cmd 8: u8 0 + u8 subMode + string ""
随后 cmd 549: i32 sceneId + i16 count + (i32 x, i32 y)*
失败码：-1 不能导航 / -2 没有轻功丹 / -3 钱不够
```
日志实例：`cmd=8 len=17 09000186a2000dbccc4e415631000000a2`
（mode 9 任务导航，questId=100002，npcId=900300，NAV1+generation）。

**待办**：
1. 复现用户说的「导航」问题：是路径不对、目标找不到，还是点了没反应？任务导航
   r89 曾验证可用（`r89_nav.png`），先确认是 NPC 对话里的「导航」还是任务导航。
2. 实现 mode 5 传送：校验轻功丹（物品 id 待查 `config/items.json`）→ 扣道具 →
   更新 `scene_id/x/y` 落库 → 回 cmd 8 成功 → 发 cmd 32 重进场景（回城复活已验证
   这条路可行，`combat.py::on_relive`）。
3. 失败分支按 -1/-2/-3 回包，避免客户端无提示。
4. 客户端到达终点后会再发 `cmd 549 "SWK1"+i32`（寻路会话回执），现在
   `scene_move.py::on_role_move_list` 已注册为空操作，别回包。

---

## 7. 好友列表出现「重生GM」——客户端硬编码，服务端改不掉

**结论**：`GameWorld.processFriendsListMessage`（2819）在 `pageOfDialog == 0` 时
无条件调用 `createGmFriend()`（1146），好友名硬编码「重生GM」。服务端 cmd 46
无论回什么（现在是 `\x00\x01`），第一页都会多这一条。

**可选**：
- 接受现状（最省事）；
- 改 dex/APK 去掉 `createGmFriend` 调用（需要用户确认，并重新签名/安装）；
- 若只想少干扰，可让好友页默认不是 page 0（未验证客户端是否允许）。

先问用户要不要动 APK，不要擅自改客户端。

---

## 8. 新手引导与底部按钮重叠——未调查

**现象**：截图里引导文字/箭头盖住左下角按钮。

**线索**：客户端 `send_guide_info_message()` 在进游戏时发送（`GameWorld.java:3362` 附近），
引导绘制在 `GameScreen` 的固定坐标；r89 记录「地上箭头是客户端固定资源绘制，不是
服务端下发」。需要先确认：
1. 重叠的是引导文字、箭头还是按钮（让用户再截一张全屏）；
2. 是否与分辨率/缩放有关（640x360 画布 2 倍铺满 720p，坐标标定见 PROGRESS 第 31 轮）；
3. 服务端是否下发了错误的引导状态（`cmd 735`/`guide` 相关未处理包）。

大概率是客户端布局问题，服务端只能改引导数据/坐标，需先复现再定。

---

## 9. 其他日志噪音（暂不影响以上复现）

- `cmd=207`（62 次，旧日志）：客户端 `sendUseMiscSkillMessage`，现映射 `on_ignore`，
  不阻塞加载态；若后续技能释放异常再查。
- `cmd=498`（14 次）：已注册 `on_star_deal`。
- `cmd=735 payload=0020 + 40 hex`：疑似设备/统计上报，未处理，无 UI 影响。
- `cmd=23`（认证服）：登录附加信息，已忽略。

---

## 10. 建议顺序

1. 129 技能详情（纯回包，最快）
2. 439 隐藏头盔（加一列 + 回包）
3. 181/178 包裹扩容（需要定价格/货币/容量模型，先问用户）
4. 34 按键设置：复现 -> 拿新日志，再决定改不改
5. 8 导航/传送：先复现导航，再实现传送
6. NPC 模型：向用户要期望外观或确认候选图
7. 引导重叠：复现 + 截图
8. 好友 GM：等用户决定是否改 APK
