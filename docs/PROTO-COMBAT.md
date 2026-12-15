# 战斗协议实测规范（136 / 137 / 140 / 139 / 109 / 143 / 322）

证据来源：`work/decompiled/sources/` 的 jadx 输出 + `tools/dex_method.py` 对 `work/apk/classes.dex` 的 androguard 反汇编（`237` 类方法 `processSpriteSkillResultMessage` 有 1830 条指令，jadx 无法反编译，只能走字节码）。
全部大端。

## 1. 上行 136 SPRITE_SKILL_MESSAGE（客户端 → 服务端）

`GameWorld.java:9862-9905 sendAttackMessage()`：

```
i32 targetId          目标 intId（也用于 getSpriteFromHash）
u8  targetType        目标类型
i16 targetX           目标格坐标（AutoAttackApproach.targetX，没有目标就 0）
i16 targetY
u8  1                 常量
u8  actionId          当前动作
u8  dir               朝向
i16 skillId           普攻时是 normalAttack.QUICK_SKILL_ID
i16 mapX              普攻 = user.mapX；技能 = sendX
i16 mapY              普攻 = user.mapY；技能 = sendY
u8  speed             TimeState >= 8 时发 0xFF，否则 user.speed & 0xFF
[可选 13 字节尾块]      CastRoundProtocol.bind() 成功时追加
```

## 2. 上行 143 SPRITE_SKILL_LEAD_MESSAGE（起手/引导）

`GameWorld.java:9843-9857 sendAttackLeadMessage()`：

```
u8  0
u8  actionId
u8  dir
i16 skillId
[可选 13 字节尾块]      CastRoundProtocol.begin() 追加 phase=1
```

## 3. 上行 322 COLLECTION_MESSAGE（取消引导）

`CastRoundProtocol.java:208-234 requestCancel()`：

```
u8  0
i32 0
u8  0
[int 4 字节 MAGIC_V2][long round][u8 4]      # append(phase=4)
```

## 4. cast-round 尾块协议（关键，服务端必须认识）

常量（`CastRoundProtocol.java:9-10`）：

- `MAGIC    = 1129468721 = 0x43524F52`
- `MAGIC_V2 = 1129468722 = 0x43524F53`

两种尾块（`CastRoundProtocol.java:244-295 open()`）：

```
V2 (21 字节)：int MAGIC_V2 | long round | u8 phase | int duration | int remaining
              校验：round>0, 1<=phase<=5, duration>=0, 0<=remaining<=duration
               否则抛 IllegalStateException("invalid cast timing extension")
V1 (13 字节)：int MAGIC    | long round | u8 phase (1..4)
```

`open()` 从 payload 尾部倒着探测：先按 21 字节试 V2，再按 13 字节试 V1；都没有就把 `castPacketRound=0`，此时 `finish()` 不做边界校验。

**137 特有**：`open()` 在 `i == 137` 时额外吞 1 字节（`CastRoundProtocol.java:299-300`），所以 137 payload 第一个字节是丢弃用的 lead。

`finish()`（`124-149`）在 `castPacketRound > 0` 时校验 `ioBuffer.getIndex() == castPacketEnd - packetBytes`，对不上直接 `IllegalStateException("cast round payload boundary")` —— 尾块必须字节精确。

## 5. 下行 137 SPRITE_SKILLRESULT_MESSAGE（androguard 指令序）

`processSpriteSkillResultMessage`，1830 条指令。头部（insn 1-91）：

```
u8  lead               # 被 open() 吞掉，随便填 0
u8  flags              # bit0 = 1 → 走 +0x215 分支（另一套结构）；0 → 主结构
--- flags & 1 == 0 ---
i32 actorId
u8  actorType
i32 targetId
u8  targetType
i16 skillId
u8  kind               # 0 = 无附加；1 = 再加 2 个 i16（sanxianDesXY）
  if kind == 1: i16 x, i16 y
i32 a
i32 b
u8  c
u8  dir
--- 之后（insn 192 起）---
u8  hitCount
hitCount 次循环：
    i32 victimId
    u8  victimType
    [victim == actor 时跳特殊分支 +0x5a2]
    u8  dmgFlag
    i32 dmg
    i32 v30
    i32 v31
    i32 v32
    u8  flag2          # ==1 → 跳 +0x558
    [actorType 既不是 8 也不是 3 时读 string]
```

`actorType == 3`（玩家）且 `actorId == user.intId` 时还会读一段 `RoleSkillEffectData.init(IoBuffer)`（`insn 116-126`），位置在头部字段之后、hitCount 之前。

**服务端最小可用 137**：`lead + flags=0 + actorId + actorType + targetId + targetType + skillId + kind=0 + 4 个字段 + hitCount=0`，不带尾块（`castPacketRound=0`，`finish()` 不校验边界）。伤害数字靠 140 改 HP + 客户端本地动画。

## 6. 下行 140 SPRITE_HPMP_MESSAGE

`GameWorld.java:7669-7682`：

```
i32 spriteId
u8  spriteType
i32 hp
i32 mp
if spriteType == 8: u8 happyness     # 宠物
```

HP 写 0 后客户端会走死亡流程（`attr_baseHP = 0`）。

## 7. 下行 139 SPRITE_REWARD_MESSAGE（bitmask 奖励）

`GameWorld.java:9350-9394 readRewardData()`：

```
u8 mask
mask & 1  : i64 money
mask & 2  : 物品列表（fuctionReadGoodsListForAlert）
mask & 4  : i64 exp
mask & 8  : i16 grade, i64 nextExp, i32 maxHp, i32 castPoint, u8 canUsedPoint, i16 blessing
mask & 16 : 无字段
mask & 32 : i32 gangHonor
mask & 64 : i32 nationHonor
mask & 128: i32 goldCoin
```

## 8. 下行 109 AFTER_FIGHT_RSP_MESSAGE

`GameWorld.java:1916-1920`：单个 `i64 exp`，用于战后结算飘经验。

## 9. 服务端落地顺序（建议）

1. 收到 136 → 解析 targetId/targetType/skillId/mapX/mapY，查该 sprite 是否 canHit。
2. 回 137（头部 + hitCount=1 + victim 字段），让客户端播攻击动作。
3. 回 140 改 hp（`spriteId/type/hp/mp`）。
4. 目标 hp<=0 → 回 132（`action=1` 死亡 + 离场）、回 109 给经验、回 139 给掉落。
5. 客户端每 3 秒会重发 885，保持空 manifest（已有实现）。
6. 尾块：服务端一律不回 cast-round 尾块，客户端 `castPacketRound=0`，不会校验边界，也不会卡引导。

## 10. 复现命令

```powershell
# 反汇编单个方法（androguard，绕过 jadx 反编译失败）
python -X utf8 tools\dex_method.py work\apk\classes.dex com.t4game.GameWorld processSpriteSkillResultMessage
# 只看 invoke 序列
python -X utf8 tools\dex_method.py work\apk\classes.dex com.t4game.GameWorld processSpriteSkillResultMessage invoke-virtual,invoke-static
# 读源码片段
python -X utf8 tools\showlines.py work\decompiled\sources\com\t4game\GameWorld.java 9862 9905
```
