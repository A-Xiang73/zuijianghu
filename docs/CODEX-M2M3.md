# M2/M3 实施记录（CODEX）

范围：只改 `server/` 与 `tools/`，未改 `work/decompiled`、未改 APK；未重启
`29001/29002` 上的在线进程。

## 1. 改动文件

| 文件 | 改动 |
|---|---|
| `server/zjh/protocol.py` | 游戏服 S→C 帧补 `0xFD + serverId`，长度仍为 `len(body)+2` |
| `server/zjh/constants.py` | 新增 `looks_for` / `valid_looks`；沿用职业模型、发型脸型、属性表常量 |
| `server/zjh/role.py` | RoleInfo 使用角色实际发型/脸型；新增 `join_error_payload` |
| `server/zjh/game_server.py` | 重写：277/20/18/16/22/6/10/32/133/39/45/217 与会话态 |
| `server/zjh/auth_server.py` | 去掉登录时自动建角；快速登录返回账号下首个角色 ID（无则 0） |
| `server/zjh/store.py` | （上一轮已完成）roles 全字段 + ALTER 迁移 + 名称唯一索引 |
| `server/zjh/scenes.py` | （上一轮已完成）`.scn` 传送门扫描与 `resolve` |
| `server/run.py` | 构造 `SceneIndex` 注入 `GameServer` |
| `server/config.json` | 新增 `scn_dir`、`scene_names` |
| `server/README.md` | 更新命令列表与建角流程说明 |
| `tools/mock_client.py` | 扩为 M2/M3 全链路自测 |
| `server/tests/*.py` | 新增 store / role / scenes / game_flow 测试与 `__main__.py` |

备份：`server_backup_20261129_083516/`（改前快照，未删除）。

## 2. 帧格式

- C→S：`0x2425 + u16(bodyLen) + 0xFD + serverId + u16(cmd) + payload`
  （`TcpNetwork.java:202-215`）。
- S→C：`0x2425 + u16(len(body)+2) + 0xFD + serverId(1) + u16(cmd) + body`
  （`PageIo.java:61-115` 的 `readShort()-2`；`PageIo.java:142-151` 的
  `bArr[0]==0xFD` 时 opcode 从偏移 2 读；`GameWorld.java:17425-17440`
  先吃掉前导 short）。
- 本实现：`server/zjh/protocol.py:build_game_response`，`serverId` 默认 `1`。

## 3. 各命令字段依据

### 3.1 277 LOGIN_GAME

- 请求：`short resVer, byte 1/9/0/64, string channels, int uid, string password`
  （`GameWorld.java:14632-14649`）。
- 响应：`byte ok=1, byte needUpdateRes=0, byte securityPwState=0`
  （`GameWorld.java:3373-3416`）。

### 3.2 20 角色列表

- `byte status=1, byte roleCount, roleCount × RoleInfo`
  （`RoleLogin.java:1125-1160`，`initHadMiniPlayer` 在 `1458-1465`）。
- `RoleInfo`：`int mapId, string mapName, string roleName, byte job, byte sex,
  short grade, bool supportChangeImage, readAnim, bool isNameIllegal`
  （`RoleLogin.java:1286-1298`）。
- `readAnim`：`short objId, byte weaponIdx, byte slotCount, short[slotCount]`
  （`MiniPlayer.java:83-90`）；`supportChangeImage=true` 时 objId 实际取
  `Defaults.PlayerObj[(job<<1)+sex][weaponIdx+1]`（`MiniPlayer.java:161-165`，
  表在 `Defaults.java:462`）。
- 本实现：`role.py:write_role_info` / `game_server.py:on_role_list`。

### 3.3 18 建角模板

- `byte ok=1, byte jobCount=6`；每职业 `bool supportChangeImage` +
  `sex=0,1` 两次 `readAnim`；`byte defaultOccupation`；
  4 组 `byte count + count×(short dataId, short imgId, string name)`；
  `string defaultRandomName`（`RoleLogin.java:1233-1284`，
  `initCreateMiniPlayer` 在 `1440-1456`）。
- 本实现：`role.py:create_template_payload`；发型/脸型 imgId 均确认存在于
  `work/res/resources/data/img/`（3067/3103/3179/3181/3182/3183/3184/3194）。

### 3.4 16 建角

- 请求：`string name, byte job, byte sex, short hairDataId, short faceDataId`
  （`RoleLogin.java:1306-1315`）。
- 响应：`byte code`（1=成功 + RoleInfo，4=重名，5=非法名，2=失败）
  （`RoleLogin.java:1079-1123`）。
- 本实现：`game_server.py:on_create_role`；名称 2–12 字符、无空白/控制字符，
  重名与满 4 个分别回 4 / 2。

### 3.5 22 删角

- 请求：`int roleId, string securityPw`；响应：`byte ok`，失败后接
  `string errMsg`（`RoleLogin.java:1318-1324, 1564-1593`）。

### 3.6 6 → 7 JOIN_GAME

- 请求：`byte 1/9/0/61, string channels, int uid, string password, int roleId`
  （`GameWorld.java:14616-14630`）。
- 响应成功 `byte result=0` 后：
  `job, sex, short bodyObjId, string roleName, string title, int clanId,
  int gangId, string gangNickName, int curHp, int curMp, int petId,
  readSpriteUpdateProperty(user,3), ubyte grade, int64 exp, int64 nextExp,
  int64 money, 21 × equip(bool + ...), byte weaponIndex,
  byte imgSlotCount + shorts, byte fateSlotCount + ..., string overrideChannels,
  string overrideWapGotoUrl, bool isHideHeld`
  （`GameWorld.java:3237-3362`）。
- `readSpriteUpdateProperty(user,3)`：`int maxHp, int maxMp, ubyte speed,
  byte attackSpeed, byte doubleExpFlag, byte commonCd, int64 xiuWei,
  int64 maxXiuWei, int64 danTian`（`GameWorld.java:9527-9591`）。
- 本实现：`role.py:join_game_payload`；`game_server.py:on_join_game`。

### 3.7 进服推送 609 / 2 / 27 / 33 / 背包 / 125 / 32

- 609：`byte boundariesNormal, byte boundariesCobolli, short propCount,
  propCount×(short len + len 字节), string starAlertTitle, string starTitle`
  （`GameWorld.java:8772-8788`）。每项为 `len=3` 的
  `byte propId, byte fmt, byte sizeType`。
- 2：`byte count=0`（`GameWorld.java:7838-7854`）。
- 27：`byte skillCount` + 每项 `readRoleSkill`
  （`GameWorld.java:7054-7060, 12978-13005`）；本实现发 `skillCount=0`。
- 33：`byte count` + 每项 `byte slot + readRoleQuickAction`；空槽首字节 `-1`
  （`GameWorld.java:6829-6836, 9423-9525`）；本实现填 9 个空槽。
- 28/29/30/31：`byte maxSlots, byte itemCount`
  （`GameWorld.java:6853-6859, 6707-6716, 6838-6848, 7013-7023`）。
- 44：`processRoleMiscBagMessage` 不读缓冲（`GameWorld.java:6849-6851`），
  本实现发空 payload。
- 125：`byte 0, byte 0, byte 20, byte 0`（`GameWorld.java:6930-6944`）。
- 32：`byte isNewScene=1, short sceneId, string sceneName, byte color,
  string gameTips, ubyte resUpdateCount=0`（`GameWorld.java:6718-6748`）；
  `resUpdateCount=0` 时客户端立即 `initScene` 并自动发 `10`。

### 3.8 10 场景就绪

- 响应：`byte ok=1, bool isDead=0, short x, short y,
  string deathTitle, byte deathMenuCount`
  （`GameWorld.java:6750-6799`；`readRoleDeath` 在 `9396-9405`）。

### 3.9 132 NPC

- 通用头 `int spriteId, byte spriteType=2, byte appearEffect, byte action=0`;
  `short x, short y, byte autoControlType, byte state`;
  `readSpriteView`：`canSelect, canHit, relationState, int hp, int maxHp,
  int mp, int maxMp, string name`（`GameWorld.java:9593-9605`）；
  `byte unused`；`ReadNpcFlagFuction`：`byte cnt + cnt bytes`；
  `byte isTriggerEvent`；`ubyte speed, ubyte grade, short objId`；
  `readSpriteView1`：`byte imgCnt + shorts, byte actType, byte actionId,
  byte dir, byte horseFlag[, short horseObjId], byte buffCnt + ..., 2 字节,
  byte + short`（`GameWorld.java:8322-8551, 9607-9646`）。

### 3.10 39 属性

- `readUserAtrrbuiteList`：按 609 的 `SPRITE_PROP_UPDATE_LIST` 顺序，
  每项按 `sizeType` 读 0/1/2 字节；`fmt==1/2` 时再读附加字段
  （`GameWorld.java:9770-9783`）。本实现 6 项均 `sizeType=2` 且 `fmt=0`。
- `readElmentAttr`：`Constants.ELEMENT_PROPERTY_TYPE.length`（3）组
  `byte + string`（`GameWorld.java:9181-9198`，`Constants.java:1294`）。
- 之后：3×int、4×string、15×string 荣誉、`byte bufCount`、
  2×short 精力、3 组 `byte`（`GameWorld.java:6861-6909`，荣誉长度见
  `GameWorld.java:675`）。

### 3.11 133 移动

- 4B 编码：`b0=((x&0xF00)>>8)|((y&0xF00)>>4), b1=x&0xFF, b2=y&0xFF,
  b3=(dir<<5)|action|(hasTs?0x10:0)`（`GameWorld.java:15394-15409`）。
- 本实现：`role.py:decode_move` + `game_server.py:on_move`，落库 `x,y`，
  单人不回包。

### 3.12 45 传送 + 32

- 请求 `byte transferAreaId`（`GameWorld.java:17356-17397`）。
- `.scn` 传送门落盘：`byte id, byte type, short targetSceneId, UTF name,
  byte targetAreaId, byte pointCount, pointCount×(byte gx, byte gy)`
  （`GTransferArea.java:29-71`）。
- 坐标换算：`sceneX = 20 × gridX`（`GMap.java:103-109, 152-157`）；
  区域中心 `20×(max+min+1)//2`（`GTransferArea.java:69-70`）。
- 本实现：`scenes.py` 扫描 + `game_server.py:on_transfer`，成功后直接发
  `32(isNewScene=1)`，客户端回 `10` 后再发 `10 + 132`。

### 3.13 217 退出

- `string defaultRemind=""` 即 `00 00`；`PageIo.java:106-108` 以
  `readShort==6 && bArr[0]==0xFD && bArr[1]==1 && opcode==217 &&
  bArr[4]==0 && bArr[5]==0` 判定优雅断开。

## 4. 持久化

`store.py` 的 `roles` 字段：`job/sex/grade/map_id/x/y/hp/mp/max_hp/max_mp/
exp/money/skills/equip/hair_id/face_id/updated_at`；旧库用 `ALTER TABLE`
原地补列，`name` 建唯一索引（建角重名判定）。

## 5. 验证

```powershell
python server/tests
# 21 tests OK

python tools/mock_client.py 127.0.0.1 29001 29002
# 需先启动服务端；本次用临时端口跑过，输出 M2/M3 mock client: ALL OK
```

## 6. 未验证项

1. `BODY_OBJ` / `BODY_WEAPON_IDX` 的列语义只按 `PlayerObj` 表推断，
   未在客户端逐职业肉眼核对模型是否正确。
2. 发型/脸型 `dataId → imgId` 映射取了真实存在的 img，但 `readAnim`
   的槽位语义（0=头发、11=脸）未在客户端画面上确认。
3. 609 属性表只发 6 项最小集合，人物属性页布局/文案未做客户端目视验证。
4. NPC 坐标为角色附近固定偏移，未解析 `.scn` 的 `map_gs` 阻挡，
   可能落在障碍格上。
5. `1001` 的 area 0 指向 `1002` 的 `targetArea=1`，但 `1002.scn` 实测只有
   area 0/8；当前实现退回目标场景首个传送门中心 `(100, 120)`，
   `targetArea` 的真实语义未验证。
6. 客户端画面表现（小地图、动画、音乐、血蓝条、传送落地）无法在无头环境
   验证；本轮只验证协议结构与落库。
7. 多人同屏广播未实现（单人回环）。
8. 快速登录在账号无角色时返回 `roleId=0`；客户端后续 `6` 会回退到账号首个
   角色，无角色则回 `7 result=3`。
9. `docs/PLAN-ANTIGRAVITY.md` 对 44 写的是空背包结构，但反编译
   `processRoleMiscBagMessage` 不读缓冲，本实现按反编译代码发空 payload。

## 7. 重启命令（未执行）

先确认并停止占用端口的旧进程，再启动新代码：

```powershell
Get-NetTCPConnection -LocalPort 29001,29002 -State Listen |
  Select-Object LocalPort,OwningProcess
# 确认 PID 后：
Stop-Process -Id <PID>
python server/run.py
```
