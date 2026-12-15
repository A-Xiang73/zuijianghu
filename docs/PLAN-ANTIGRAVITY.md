# 《醉江湖》(com.t4game.jianghv) 本地私服复活可执行方案

> **适用目标**：`zjh-2.1-online-update.apk`（包名 `com.t4game.jianghv`，versionName `1.0.350`，versionCode `525`，纯 Java + J2AB，无 `.so`）。  
> **分析基准**：仓库内全量反编译源码 `work/decompiled/sources/` 与解包资源 `work/res/resources/`。

---

## 1. 总体结论与技术路线对比

### 1.1 总体结论

**明确推荐路线 A：保留原客户端 APK，编写本地异步双服（认证服 Auth + 游戏服 Game，Python `asyncio` + SQLite 存档），将客户端流量重定向至本机。**

核心依据：
1. **客户端渲染与交互逻辑高度完整且无原生保护**：APK 内无任何 `.so`、无强混淆，660 个 Java 类已全量反编译可读，且内置 9,520 个静态资源文件（`img` 6551、`obj` 2716、`scn` 183、`ui/*.bin` 48、`wmp` 15、`pgg` 7）。
2. **协议为明文大端 TCP，无加密与签名校验**：认证服与游戏服共用 `TcpNetwork` + `PageIo` + `IoBuffer`，纯明文 `0x2425` 帧头 + 长度 + 指令号 + UTF-8 字符串，极易精确复现。
3. **虽然总指令数达 500+（`MessageCommands.java:4-779`），但核心可玩闭环仅需 ~28 条指令**：登录选服建角进场景仅需 10 条指令，加上移动、普通攻击/技能、背包穿脱/吃药、NPC 对话/接交任务，总计不足 30 条核心指令；其余帮派/城战/拍卖/充值/牧场/剑琴等外围系统可通过统一兜底或按需迭代。
4. **选服地址由认证服动态下发**：只要接管认证服 `pay.zjh.open91.cc.cd:29001`，认证服在选服列表响应中可直接下发 `127.0.0.1:29100`（或宿主机局域网 IP），客户端 `MainMenu.selectCurServerLogin` 会自动 `relink` 到本地游戏服，游戏服侧完全零硬编码。

### 1.2 两条路线量化对比

| 维度 | 路线 A：保留原客户端 + 重写本地服务端（推荐） | 路线 B：客户端单机化（Mock Socket / 改写 DEX 逻辑） |
|---|---|---|
| **开发成本与周期** | **低**。Python 编写协议编解码与状态机，热修改秒级重启，无需反复改 smali/重编 DEX/重装 APK。 | **高**。客户端核心类体量极大（`GameScreen.java` 974 KB、`GameWorld.java` 769 KB），且存在 jadx 无法直接反编译回合法 Java 的方法，重编回 DEX 极易破坏状态机与寄存器。 |
| **可调试性** | **极高**。服务端可实时打印每帧十六进制与字段解析，且支持编写 Python headless 协议测试脚本直接回归 M0–M4。 | **低**。只能在模拟器内靠 `logcat` 排查，修改一次需反编译/打补丁/签名/重装。 |
| **功能完整度** | 100% 保留原版 UI、动画、寻路（`CompactAStar`）、自动挂机（`AutoCombatController`）、音效与手感，且天然支持局域网多人联机。 | 仅限单人；若通过内嵌 Java 本地服务端进 APK，虽复用了网络层，但前期协议摸索在 Android 端迭代效率远低于 PC 端 Python。 |
| **存档与扩展性** | SQLite 独立存档，可随时备份、GM 改数据、导表、扩展副本与掉落。 | 受限于 J2ME RMS / Android 沙箱目录，运维与二次开发困难。 |
| **后续演进能力** | 当 PC 端 Python 服务端稳定后，可低成本移植/打包（Termux 或 Java 轻量内嵌服）实现真离线单机 APK。 | 不可逆向平滑升级为多人联机私服。 |

> **决策**：全周期执行 **路线 A**。前期开发调试阶段（M0–M2）采用 **零改包网络重定向（adb reverse + 代理/hosts）**；M3 稳定后提供 **最小 DEX 补丁包**（仅替换域名常量并短路 `OnlineUpdate`/`LoginNotices`/充值入口），实现离线免代理直连。

---

## 2. 认证服与游戏服帧格式、编码与握手细节

### 2.1 基础字节序与数据类型编码

全部网络与二进制资源均采用 **大端序（Big-Endian）**，对应 `work/decompiled/sources/com/t4game/IoBuffer.java:46-220`：

| 类型 | 字节数 | 读取/写入方法 | 说明 |
|---|---:|---|---|
| `bool` | 1 | `getBoolean` / `putBoolean` (`IoBuffer.java:46-48, 151-157`) | `0` 为 false，非 `0`（写 `1`）为 true |
| `byte` / `ubyte` | 1 | `getByte` / `getUnsignedByte` (`IoBuffer.java:50-54, 126-130`) | 有符号 `-128..127` / 无符号 `0..255` |
| `short` / `ushort` | 2 | `getShort` / `getUnsignedShort` (`IoBuffer.java:91-95, 132-136`) | 大端 16 位 |
| `int` | 4 | `getInt` / `putInt` (`IoBuffer.java:79-83, 164-172`) | 大端 32 位 |
| `long` | 8 | `getLong` / `putLong` (`IoBuffer.java:85-89, 174-188`) | 大端 64 位 |
| `string` | `2 + N` | `getString` / `putString` (`IoBuffer.java:97-108, 198-220`) | 2 字节大端字节长度 `s` + `s` 字节 UTF-8（常量 `C0203a.f443l = "UTF-8"`）；空串写入 `0x0000` |

### 2.2 TCP 帧格式（收发长度差值是关键陷阱）

客户端发包见 `work/decompiled/sources/com/t4game/TcpNetwork.java:189-228`，收包见 `work/decompiled/sources/com/t4game/PageIo.java:61-115, 142-151`：

#### (1) 客户端 → 服务端（C→S 上行帧）

- **认证服阶段**（`GameCanvasController.isAuthenticate == true`，`TcpNetwork.java:202-215`）：
  ```text
  +------------+--------------+----------+-----------+------------------+
  | Magic (2B) | Length (2B)  | Type(1B) | Cmd (2B)  | Payload (N B)    |
  |  0x24 0x25 |  N + 3       | 0 或 3   | uint16 BE | ...              |
  +------------+--------------+----------+-----------+------------------+
  ```
  - `Magic` = `9253` (`0x2425`)。
  - `Length` = `payload.length + 3`（不含 Magic 2B 和 Length 2B，包含 `Type(1B) + Cmd(2B) + Payload(NB)`）。
  - `Type`：`Defaults.netType == 0`（CMWAP）时为 `3`，否则（NET，`netType == 2`）为 `0`（`TcpNetwork.java:205`）。

- **游戏服阶段**（`GameCanvasController.isAuthenticate == false`，`TcpNetwork.java:209-214`）：
  ```text
  +------------+--------------+----------+------------+-----------+------------------+
  | Magic (2B) | Length (2B)  | Flag(1B) | SrvId (1B) | Cmd (2B)  | Payload (N B)    |
  |  0x24 0x25 |  N + 4       |   0xFD   | HEAD_SRVID | uint16 BE | ...              |
  +------------+--------------+----------+------------+-----------+------------------+
  ```
  - `Length` = `payload.length + 4`（包含 `0xFD(1B) + serverId(1B) + Cmd(2B) + Payload(NB)`）。
  - `Flag` 固定 `-3`（`0xFD`），`SrvId` 为 `Defaults.HEAD_SERVERID`（选服时由 `serverList[i][0]` 赋值，`MainMenu.java:388-389`）。

#### (2) 服务端 → 客户端（S→C 下行帧）

**关键实现细节**：`PageIo.readFrame()`（`PageIo.java:75-87`）在读到 `0x2425` 后执行：
```java
int readShort = this.input.readShort() - 2; // PageIo.java:82
byte[] bArr = new byte[readShort];
this.input.readFully(bArr);
```
也就是说，**服务端下行帧的 `Length` 字段必须等于 `len(body) + 2`**（即包含了 `Length` 自身 2 字节），与上行帧不同！若按 `len(body)` 写入会导致截断丢 2 字节。

- **认证服响应帧**（被 `MainMenu.processMessage()` 消费，`MainMenu.java:302-310`）：
  ```text
  +------------+----------------+-----------+------------------+
  | Magic (2B) | Length (2B)    | Cmd (1B)  | Payload (N B)    |
  |  0x24 0x25 | (1 + N) + 2    | int8      | ...              |
  +------------+----------------+-----------+------------------+
  ```
  - `MainMenu.java:305` 直接调用 `this.attct.processCommondId(this.controller.readBuffer.getByte())`，**认证响应无 `0xFD` 前缀，指令号为 1 字节有符号整型**（例如登录响应为 `-1` 即 `0xFF`，注册为 `-2` 即 `0xFE`，快速登录为 `-22` 即 `0xEA`，平台上报回执为 `23`）。

- **游戏服响应帧**（被 `GameWorld.processMessage()` 消费，`GameWorld.java:17425-17440`）：
  ```text
  +------------+--------------------+----------+------------+-----------+------------------+
  | Magic (2B) | Length (2B)        | Flag(1B) | SrvId (1B) | Cmd (2B)  | Payload (N B)    |
  |  0x24 0x25 | (4 + N) + 2 = N+6  |   0xFD   |  0x01      | uint16 BE | ...              |
  +------------+--------------------+----------+------------+-----------+------------------+
  ```
  - **为什么必须带 `0xFD + serverId` 前缀**：
    1. `PageIo.opcode(bArr)`（`PageIo.java:142-151`）检测 `bArr[0] == 0xFD` 时从偏移 `2` 读取 2B opcode；
    2. `PageIo.readFrame()`（`PageIo.java:106-108`）专门匹配 `readShort == 6 && bArr[0] == 0xFD && bArr[1] == 1 && opcode == 217 && bArr[4] == 0 && bArr[5] == 0` 来置位 `quitReplyReceived = true` 优雅关闭收包线程；
    3. `GameWorld.processMessage()`（`GameWorld.java:17428-17439`）循环读取 `short s`：首轮读到 `0xFD01`（`-767`），传入 `processMessageCommand(-767)` 落入 `default` 分支 `FunctionSetManager.getInstance().processMessage(-767)`（`GameWorld.java:4108-4110`），而 `FunctionSetManager.typeOfMsg(-767)` 返回 `-1`（`FunctionSetManager.java:451-452`），消费 0 字节安全忽略；次轮读取真正的 2B `cmd` 并正常分发。
    4. `GameWorld.processEarlyPageFrame()`（`GameWorld.java:11785-11796`）同样先消费前导 short 再消费目标 page opcode（43/173/174/175/223，`PageIo.java:153-155`）。
  - **结论**：游戏服下行帧统一封装为 `0x2425 + uint16(len(payload) + 6) + 0xFD + serverId + uint16(cmd) + payload`，100% 兼容 `PageIo`、`processEarlyPageFrame` 与 `GameWorld`。

### 2.3 连接、握手与超时机制

1. **认证服轮询建连**（`TcpNetwork.opened()`，`TcpNetwork.java:141-152`）：
   - 最多尝试 6 次，偶数次连 `DNS_4_NET`（`:29001`，置 `Defaults.netType = 2`），奇数次连 `DNS_4_WAP`（`:2888`，置 `Defaults.netType = 0`）。
   - 建连成功后立即在 `TcpNetwork.start()`（`TcpNetwork.java:180`）回调 `GameCanvasController.sendChannelInfo()`（`GameCanvasController.java:142-148`），发送 **Cmd `99`（payload `0x00`）**。认证服收到 `99` 只需静默忽略或记录日志，**无需回包**。
2. **首登平台信息回环**（`T4game.java:1524-1526, 1065-1088, 830-834`）：
   - 收到登录响应 `-1` 时，若 `Defaults.FIRST_TIME_IN_GAME == 0`，客户端会自动发送 **Cmd `23`**（设备/版本上报），并置 `Defaults.isNeedChangePreHeadServerid = true`。认证服收到 `23` 后回 **Cmd `23` + `string("")`**，客户端在 `processMyPlatformMessage()` 消费完即完成认证状态复位。
3. **`RealmSelection` 50 秒选服新鲜度校验**（`RealmSelection.java:7, 20-32, 49-52, 70-73`）：
   - 客户端发登录包 `1` 时记录 `requestedAt`；若停留在选服界面超过 **50 秒**（`RENEW_AT_MILLIS = 50000`），点击区服时会触发重连认证服并自动重发一次 `1` 再续选（`MainMenu.java:375-386`）。本地认证服只需支持同一账号无状态重复登录 `1` 即可无缝通过。
4. **切服（Auth → Game）**（`MainMenu.selectCurServerLogin`，`MainMenu.java:388-396` → `GameCanvasController.relink`，`GameCanvasController.java:61-70, 136-140`）：
   - 关闭认证服 TCP，置 `GameCanvasController.isAuthenticate = false`，建立新 `TcpNetwork(this, hostPort)` 连接游戏服；
   - 此时 `isAuthenticate == false`，`sendChannelInfo()` 不再发送 `99`；
   - 2 帧后 `MainMenu.done()` 切换到 `GameScreen`，进入 `State = 7` → `State = 31` → 自动发送 `LOGIN_GAME_MESSAGE (277)`（`GameScreen.java:1298-1312, 20519-20521`）。
5. **空闲超时与心跳**（`GameWorld.java:34`, `MainMenu.java:290-297`, `PageIo.java:167-173`, `GameWorld.java:1823-1831, 13591-13605`）：
   - 客户端超时阈值 `GameWorld.INACTIVE_TIMEOUT = 70000` ms（70 秒）；虽然 `PageIo.refreshIdleClock()` 会在读线程存活时刷新空闲计时，但游戏服仍应每 25–30 秒下发一次 `ACK_MESSAGE (1)`（payload: `byte(0)`），客户端会自动回发 `ACK_MESSAGE (1)` 形成双向保活。

---

## 3. 分阶段实施路线（M0 → M4）

### M0：认证服登录与注册闭环

**目标**：客户端从主菜单启动，完成连接本地认证服、账号注册/账号密码登录、快速注册/快速登录，无超时或断线报错。

#### 需实现命令清单

| Cmd (C→S / S→C) | 名称 | 客户端发送点 | 客户端解析点 |
|---|---|---|---|
| `99` / 无回包 | 通道信息握手 | `GameCanvasController.sendChannelInfo` (`GameCanvasController.java:142-148`) | 无 |
| `1` / `-1` (`0xFF`) | 账号密码登录 | `T4game.sendLoginMessage` (`T4game.java:1048-1063`) | `T4game.processMessage` case `-1` (`T4game.java:1522-1563`) |
| `23` / `23` (`0x17`) | 平台/设备上报 | `T4game.sendMyPlatformMessage` (`T4game.java:1065-1088`) | `T4game.processMyPlatformMessage` (`T4game.java:830-834, 1567-1569`) |
| `32` / `-32` (`0xE0`) | 获取用户协议 | `T4game.sendGetManual` (`T4game.java:1020-1031`) | `T4game.processGetManual` (`T4game.java:771-785, 1441-1443`) |
| `34` / `-34` (`0xDE`) | 获取注册控制标记 | `T4game.sendGetServerCtrlFlog` (`T4game.java:1038-1042`) | `T4game.processGetServerCtrlFlog` (`T4game.java:787-795, 1435-1437`) |
| `2` / `-2` (`0xFE`) | 账号注册 | `T4game.sendRegiserMessage` (`T4game.java:1109-1132`) | `T4game.processMessage` case `-2` (`T4game.java:1480-1521`) |
| `39` / `-39` (`0xD9`) | 一键快速注册 | `T4game.sendNEW_QUICK_REGIST_MSG` (`T4game.java:1090-1107`) | `T4game.processNEW_QUICK_REGIST_MSG` (`T4game.java:836-868, 1432-1434`) |
| `22` / `-22` (`0xEA`) | 快速登录 | `T4game.sendUserQuickLogin` (`T4game.java:1149-1163`) | `T4game.processUserQuickLogin` (`T4game.java:929-967, 1462-1464`) |
| `13` / `-13` (`0xF3`) | 获取默认账号（可选） | `T4game.sendGetDefaultUserMessage` (`T4game.java:1015-1018`) | `T4game.processGetDefaultuser` (`T4game.java:756-769, 1477-1479`) |

#### 字段布局

1. **Cmd `1` 登录请求**（`T4game.java:1050-1062`）：
   - `byte netType` (`2`=NET / `0`=WAP)
   - `byte verMaj` (`1`), `byte verMin` (`9`), `byte verSub` (`0`), `byte phoneType` (`61`)
   - `string channels` (`Defaults.CHANNELS`, 如 `"0001"`)
   - `string username`
   - `string password`
   - `string phoneNum`
   - `bool isABB`
   - `string deviceInfo`（`#` 分隔设备信息 + `DeviceIdentity`）
2. **Cmd `-1` (`0xFF`) 登录响应**（`T4game.java:1532-1562`）：
   - `byte resultCode`：`1`=成功，`0`=失败（弹出错误），`2`=建议更新，`3`=强制更新
   - 若 `resultCode == 1`：紧接 **服务器列表结构**（见 M1）
   - 若 `resultCode == 0`：`string errAlert`（如 `"账号或密码错误"`）
3. **Cmd `23` 平台信息响应**（`T4game.java:830-834`）：
   - `string phoneNum`（直接返回 `""`）
4. **Cmd `32` → `-32` 用户协议响应**（`T4game.java:771-785`）：
   - `string manualTitle`（如 `"本地私服协议"`）
   - `string manualBody`（**技巧**：首字符传 `" "` 即空格时，`string.charAt(0) == ' '` 使 `manualScreen = false`，客户端直接跳过协议阅读界面进入注册！）
   - `string wapManual`（如 `""`）
5. **Cmd `34` → `-34` 注册控制标记响应**（`T4game.java:787-795`）：
   - `byte registSeverCtrlFlog`（传 `0` 即可放行普通注册）
6. **Cmd `2` 注册请求 → `-2` 响应**（`T4game.java:1109-1131, 1481-1520`）：
   - 请求：`byte netType, byte 1, byte 9, byte 0, byte 61, bool isABB, byte registAgain, [if registAgain!=0: string registName], string channels, string username, string password, string phoneNum, string str3, byte b, string str4, string deviceInfo`
   - 响应：`byte code`（`1`=成功，后接 M1 服务器列表；`0`=失败 + `string err`；`4`=重名 + `string err` + `string recommendName`）
7. **Cmd `39` 快速注册请求 → `-39` 响应**（`T4game.java:1090-1106, 836-868`）：
   - 响应成功：`byte 1, string autoUsername, string autoPassword` + M1 服务器列表（服务端自动在 SQLite 写入该账号）。

#### M0 验收标准
- 客户端输入任意未注册账号可直接注册（或开启「未注册自动建号」开发模式），密码校验正确落库 SQLite `accounts` 表；
- 输入错误密码弹出中文 `"账号或密码错误"`；
- 登录成功后日志打印收到 `99`、`1`、`23`，客户端无卡死、不弹出更新或网络故障提示。

---

### M1：服务器列表与动态路由切服

**目标**：认证成功后客户端渲染本地区服列表，点击进入后断开认证服并成功 TCP 连接本地游戏服。

#### 需实现数据结构与调用链

- **服务器列表结构**（内嵌在 `-1`、`-2`、`-39` 成功响应尾部，`T4game.processServerList`，`T4game.java:878-915`）：
  ```text
  bool   userPhoneBind        // 传 false (0x00)
  int32  uid                  // 账号唯一整数 ID，写入 Defaults.userInfo[2]
  int32  serverCount          // 区服数量，如 1
  repeat serverCount:
      int32  serverId         // 区服 ID (1..127)，客户端转 byte 存入 Defaults.HEAD_SERVERID
      string serverName       // 如 "本地一区·醉江湖"
      string hostPort         // 如 "127.0.0.1:29100"（与 adb reverse 配合）或局域网 IP:29100
      byte   stateIndex       // 0="通畅", 1="火爆", 2="繁忙", 3="满员", 4="维护" (T4game.java:43)
      byte   roleCount        // 该账号在此服的角色数（用于列表第二列显示）
      string blockMsg         // 为 "" 时可正常进入；非空时弹窗阻止登录 (MainMenu.java:370-373)
  ```
- **客户端跳转链**：
  1. `T4game.processMessage` case `-1` → `processServerList()` → `this.attct.ReturnBack(serverList, serList, false)`（`T4game.java:1554-1560`）；
  2. `Authenticate.ReturnBack` → `MainMenu.initServerList()` + `MainMenu.setViewScreen(6, -8)`（`Authenticate.java:64-72`，`MainMenu.java:505-549`）；
  3. 用户选中区服 → `MainMenu.selectCurServerLogin(i)`（`MainMenu.java:369-397`）：设置 `Defaults.HEAD_SERVERID = (byte)serverId`，调用 `GameCanvasController.getInstance().relink(hostPort)`（`GameCanvasController.java:136-140, 61-70`），随后 `MainMenu.done()` 切入 `GameScreen`（`MainMenu.java:96-100, 447-458`）。

#### M1 验收标准
- 登录页自动跳转「选择服务器」界面，显示 `"本地一区·醉江湖(通畅)"` 与正确角色数；
- 点击进入后认证服日志看到连接正常关闭，本地游戏服 `:29100` 收到客户端 TCP 连接，屏幕显示 `"验证中请稍候..."` 并向游戏服发出 Cmd `277`。

---

### M2：游戏服握手、版本校验与角色列表

**目标**：完成游戏服登录校验（跳过资源热更），拉取账号下角色列表（0~4 个角色槽位），支持进入选角界面与删角。

#### 需实现命令清单

| Cmd (C→S / S→C) | 常量名（`MessageCommands.java`） | 客户端发送点 | 客户端解析点 |
|---|---|---|---|
| `277` / `277` | `LOGIN_GAME_MESSAGE` (`:290`) | `GameWorld.sendLoginGameMessage` (`GameWorld.java:14632-14649`)，由 `GameScreen.setState(31)` 触发 (`GameScreen.java:20519-20521`) | `GameWorld.processLoginGameMessage` (`GameWorld.java:3373-3416`) |
| `20` / `20` | `GET_ROLELIST_MESSAGE` (`:253`) | `RoleLogin.sendGetPlayerListMessage` (`RoleLogin.java:1704-1709`)，由 `GameScreen.setState(-10)` 触发 (`GameScreen.java:20427-20433`) | `RoleLogin.processGET_ROLELIST_RSP_MESSAGE` (`RoleLogin.java:1125-1160, 1554-1563`) |
| `22` / `22` | `DEL_ROLE_MESSAGE` (`:117`) | `RoleLogin.sendDeletplayer` (`RoleLogin.java:1318-1324`) | `RoleLogin.processMessage` case `22` (`RoleLogin.java:1564-1593`) |
| `1` / `1` | `ACK_MESSAGE` (`:13`) | `GameWorld.sendACKMessage` (`GameWorld.java:13591-13605`) | `GameWorld.processACKMessage` (`GameWorld.java:1823-1831`) |
| `217` / `217` | `QUIT_GAME_MESSAGE` (`:462`) | `GameWorld.sendQuitGameMessage` (`GameWorld.java:15181-15190`) | `GameWorld.processQuitGame` (`GameWorld.java:6516-6521`) & `PageIo.readFrame` (`PageIo.java:106-108`) |

> **注意**：`RoleLogin` 的响应指令号与请求指令号**相同**（`16`/`18`/`20`/`22`，而非 `MessageCommands` 中定义的 `17`/`19`/`21`/`23`！见 `RoleLogin.processMessage`，`RoleLogin.java:1529-1598`）。

#### 字段布局

1. **Cmd `277` `LOGIN_GAME_MESSAGE`**（`GameWorld.java:14632-14649, 3373-3416`）：
   - 请求：`short resVer` (`Defaults.ResVer`), `byte 1, byte 9, byte 0, byte 64`, `string channels`, `int uid`, `string password`
   - 响应：
     - `byte ok` (`1`=验证通过，其他=验证失败)
     - `byte needUpdateRes` (**固定传 `0`**！客户端置 `loginGameFlag = 1` 并完全跳过在线更新；若传 `1` 会触发增量资源下载流程)
     - `byte securityPwState` (`0`=未开启二级密码，见 `Defaults.STATE_SECURITY_PW_NOTSET`, `Defaults.java:297`)
   - 触发转换：`GameScreen` 检测到 `loginGameFlag == 1` 后自动 `setState(-10)`（`GameScreen.java:1320-1329`），进而发出 Cmd `20`。

2. **Cmd `20` `GET_ROLELIST_MESSAGE`**（`RoleLogin.java:1704-1709, 1125-1160, 1458-1465, 1286-1298`）：
   - 请求：`bool isReSelectActor`
   - 响应：
     - `byte status`：`1`=成功，`0`=失败，`-1`=版本太低，`-2`=合服提示
     - 若 `status == 1`：
       - `byte roleCount` (`0..4`)
       - 重复 `roleCount` 次 **`RoleInfo`**（`RoleLogin.readRoleInfo`, `RoleLogin.java:1286-1298`）：
         ```text
         int32  roleId
         string mapName               // 如 "新手村"
         string roleName
         byte   job                   // 0..5 共6职业 (RoleLogin.java:108, 394)
         byte   sex                   // 0=男, 1=女 (Defaults.java:532-533)
         short  grade                 // 等级
         bool   supportChangeImage    // true 时按 Defaults.PlayerObj[(job<<1)+sex][weapon+1] 选模型 (MiniPlayer.java:161-165)
         -- MiniPlayer.readAnim (MiniPlayer.java:83-90) --
         short  objectDataId          // 若 supportChangeImage=true 传任意非-1值如 117
         byte   weaponIndex           // 默认 0 (无武器/初始态，对应 PlayerObj[][1])
         byte   imageSlotCount        // 部位图集槽位数（通常 12，对应头发/脸/躯干等）
         short[imageSlotCount] imgIds // 各部位 .img ID，空槽位传 -1
         -- end readAnim --
         bool   isNameIllegal         // 传 false
         ```
   - **行为**：当 `roleCount == 0` 时，`RoleLogin` 置 `httpProcessOk = 5`，在 `paintWaitingWindow` 自动发出 Cmd `18` 进入建角流程（`RoleLogin.java:986-989, 1157-1159`）。

3. **Cmd `22` `DEL_ROLE_MESSAGE`**（`RoleLogin.java:1318-1324, 1564-1593`）：
   - 请求：`int roleId, string securityPw`
   - 响应：`byte ok` (`1`=成功；其他后接 `string errMsg`)

4. **Cmd `217` `QUIT_GAME_MESSAGE`**（`GameWorld.java:15181-15190, 6516-6521`, `PageIo.java:106-108`）：
   - 请求：`bool flag, int userSpeed`
   - 响应：`string defaultRemind`（若传空串 `""`，payload 为 `0x00 0x00`，完整 body 为 `FD 01 00 D9 00 00`，恰好触发 `PageIo.quitReplyReceived = true` 优雅断开）。

#### M2 验收标准
- 新账号连入游戏服后无报错通过 `277` → `20`，自动进入建角拉取（发 `18`）；
- 已有角色的账号在「角色列表」界面正确渲染角色模型、职业图标、等级与所在地图名；
- 删除角色后界面实时移除且 SQLite 状态同步更新。

---

### M3：创建角色、进服初始化与进场景自由移动/传送

**目标**：完整走通建角（预览 6 职业 × 2 性别 × 发型脸型）→ 选角进服（`JOIN_GAME` + 初始化常量/技能/快捷栏/系统设置）→ 加载 `.scn` 地图进入主世界（`State = 10`）→ 行走同步、NPC 渲染与地图传送门切换。

#### 需实现命令清单

| Cmd (C→S / S→C) | 常量名 | 客户端发送点 | 客户端解析点 |
|---|---|---|---|
| `18` / `18` | `GET_ROLEORIGINAL_MESSAGE` (`:255`) | `RoleLogin.sendGET_ROLEORIGINAL_MESSAGE` (`RoleLogin.java:1326-1329`) | `RoleLogin.proressGET_ROLEORIGINAL_RSP_MESSAGE` (`RoleLogin.java:1233-1284, 1534-1553`) |
| `16` / `16` | `CREATE_ROLE_MESSAGE` (`:99`) | `RoleLogin.sendCreatePlayerMessage` (`RoleLogin.java:1306-1315`) | `RoleLogin.processCREATE_ROLE_RSP_MESSAGE` (`RoleLogin.java:1079-1123, 1531-1533`) |
| `6` / `7` | `JOIN_GAME_MESSAGE` (`:281`) / `JOIN_GAME_RSP_MESSAGE` (`:282`) | `GameWorld.sendJoinGameMessage` (`GameWorld.java:14616-14630`), 由 `GameScreen.setState(17)` 触发 (`GameScreen.java:20477-20488`) | `GameWorld.processJoinGameRspMessage` (`GameWorld.java:3237-3362`) |
| S→C 推送 `609` | `INIT_GAME_CONSTANT` (`:278`) | 登录进服时服务端主动下发 | `GameWorld.process_INIT_GAME_CONSTANT` (`GameWorld.java:8772-8788`) |
| S→C 推送 `2` | `SYSTEM_SET_MESSAGE` (`:695`) | 登录进服时服务端主动下发 | `GameWorld.processSystemSet` (`GameWorld.java:7838-7854`) |
| S→C 推送 `27` | `ROLE_SKILL_MESSAGE` (`:592`) | 登录进服时服务端主动下发 | `GameWorld.processRoleSkillMessage` (`GameWorld.java:7054-7060`) |
| S→C 推送 `33` | `ROLE_KEYMAP_MESSAGE` (`:541`) | 登录进服时服务端主动下发 | `GameWorld.processRoleKeyMapMessage` (`GameWorld.java:6829-6836`) |
| S→C 推送 `32` | `ROLE_ENTERSCENE_MESSAGE` (`:515`) | 进服后或传送后由服务端推送 | `GameWorld.processRoleEnterSceneMessage` (`GameWorld.java:6718-6748`) |
| `10` / `10` | `ENTERSCENE_READY_MESSAGE` (`:148`) | `GameWorld.sendEnterSceneReadyMessage` (`GameWorld.java:17646-17655`) | `GameWorld.processRoleEnterSceneReadyMessage` (`GameWorld.java:6750-6799`) |
| S→C 推送 `132` | `SPRITE_VIEW_MESSAGE` (`:669`) | 进场景后推送周围 NPC/怪物/其他玩家 | `GameWorld.processViewSpriteMessage` (`GameWorld.java:8322-8551`) |
| `133` / `133` | `SPRITE_MOVE_MESSAGE` (`:655`) | `GameWorld.sendSpriteMoveMessage` (`GameWorld.java:15394-15409`) | `GameWorld.processSpriteMoveMessage` (`GameWorld.java:17002`) |
| `45` / `45` 或 `32` | `ROLE_ENTERSCENE_REQUEST_MESSAGE` (`:516`) | `GameWorld.sendChangeSceneMessage` (`GameWorld.java:17356-17397`) | `GameWorld.processRoleEnterSceneRequestMessage` (`GameWorld.java:6801-6809`) |
| `39` / `39` | `ROLE_PROPERTY_MESSAGE` (`:577`) | `GameWorld.sendGetRolePropertyMessage` (`GameWorld.java:14353-14357`) | `GameWorld.processRolePropertyMessage` (`GameWorld.java:6861-6909`) |
| S→C 推送 `5` | `SYSTEM_ERROR_MESSAGE` (`:692`) | 通用提示/进入或脱离战斗广播 | `GameWorld.processSystemErrorMessage` (`GameWorld.java:7813-7836`) |

#### 关键字段布局

1. **Cmd `18` 建角模板响应**（`RoleLogin.java:1233-1284, 1440-1456`）：
   - `byte ok` (`1`)
   - `byte jobCount` (`6`)
   - 循环 `jobCount` 次：`bool supportChangeImage (true)` + 循环 `sex=0,1` 的 `MiniPlayer.readAnim`（`short objId, byte weaponIdx, byte slotCount, short[slotCount] imgIds`）
   - `byte defaultOccupation` (`0..5`)
   - 4 组外观列表（`maleHair`、`femaleHair`、`maleFace`、`femaleFace`），每组格式：`byte count` + `count × (short dataId, short imgId, string name)`（**务必保证 `imgId` 在 `/data/img/` 中真实存在**）
   - `string defaultRandomName`

2. **Cmd `16` 建角请求与响应**（`RoleLogin.java:1306-1315, 1079-1123`）：
   - 请求：`string name, byte occupationIndex, byte gender, short hairDataId, short faceDataId`
   - 响应：`byte code`（`1`=成功，紧接单个 `RoleInfo`；`4`=重名；`5`=非法名；`2`=创建失败）。成功后客户端自动调用 `done()` 切入 `GameWorld.setState(17)` 发 `JOIN_GAME_MESSAGE (6)`。

3. **Cmd `6` → `7` `JOIN_GAME_RSP_MESSAGE`**（`GameWorld.java:14616-14630, 3237-3362`）：
   - 请求：`byte 1, byte 9, byte 0, byte 61, string channels, int uid, string password, int roleId`
   - 响应成功（`byte result = 0`）后严格按序：
     ```text
     byte   result = 0
     byte   job, byte sex, short bodyObjId
     string roleName, string title
     int32  clanId, int32 gangId, string gangNickName
     int32  curHp, int32 curMp, int32 petId (-1=无宠)
     -- readSpriteUpdateProperty(user, 3) (GameWorld.java:9527-9591) --
     int32  maxHp, int32 maxMp, ubyte speed (如 160)
     byte   attackSpeed (如 15 → 1500ms), byte doubleExpFlag (0), byte commonCd (如 10 → 1000ms)
     int64  xiuWei, int64 maxXiuWei, int64 danTian
     -- end updateProperty --
     ubyte  grade (等级), int64 exp, int64 nextExp, int64 money
     repeat 21 (装备槽 0..20):
         bool hasEquip
         if hasEquip:
             byte slotUnused
             RoleGoods (type=0 + AbstractRoleGoods.readDefault + RoleOutfit.readMore)
             if slot == 4: byte weaponType
             outfitSpecialEffectList: byte seCount + seCount*(short objId, short seId, byte flag)
     byte   weaponIndex (传给 user.getFitObject(bodyObjId, weaponIndex))
     byte   imgSlotCount + short[imgSlotCount] imgIds
     byte   fateSlotCount (如 0 或 15):
         repeat fateSlotCount: bool hasFate [if true: byte slot + RoleGoods(type=5)]
     string overrideChannels (""), string overrideWapGotoUrl ("")
     bool   isHideHeld (false)
     ```
   - **重要**：客户端在 `processJoinGameRspMessage()` 末尾会自动发 `625 (GUIDE_INFO_MESSAGE)` 与 `734 (RECHARGE_ACTIVITY_LIST_TWO)`（`GameWorld.java:3360-3361`），服务端可忽略或返回空结构。

4. **进服后紧接推送序列**（按序推送即可无报错进入场景）：
   - **Cmd `609` `INIT_GAME_CONSTANT`**（`GameWorld.java:8772-8788`）：`byte boundariesNormal, byte boundariesCobolli, short propCount` + `propCount × (short len=3, byte propId, byte fmt, byte sizeType)` + `string starAlertTitle, string starTitle`。（`SPRITE_PROP_UPDATE_LIST` 必须非空，否则打开人物属性页 `39` 时 `readUserAtrrbuiteList` 会空指针！）
   - **Cmd `2` `SYSTEM_SET_MESSAGE`**（`GameWorld.java:7838-7854`）：`byte count (0)`。
   - **Cmd `27` `ROLE_SKILL_MESSAGE`**（`GameWorld.java:7054-7060`, `RoleSkill.java:23-39`）：`byte skillCount` + 每项 `short id, string name, ubyte maxLevel, ubyte limitLevel, byte actionType, byte level, short iconId, byte weaponLimitCount + byte[n]`。
   - **Cmd `33` `ROLE_KEYMAP_MESSAGE`**（`GameWorld.java:6829-6836, 9423-9525`）：`byte count` + 每项 `byte slotIdx(0..8)` + `readRoleQuickAction`（空槽填 `byte -1`；普攻/技能填 `type=0`, `int skillId`, `byte flags`, `byte selfType`, `short miscId`, `int leadCd`, `int cdFinal`, `short iconId`, `short castRadius`, `short costMp`, `short costHp`, `byte targetAffectLimit`, `short affectRadius`, `byte aroundRadius`, `byte groupCdId`, `int curCdTime`, `RoleSkillEffectData(0)`（1B + 5组空字节 `00 00 00 00 00`）, `byte weaponLimitCnt(0)`, `byte jobLimitCnt(0)`, `byte moveFlag(0)`, `byte resetCdFlag(0)`）。
   - **5 个背包初始化快照**（M4 前也可先推空包：`28`/`29`/`30`/`31`/`44` 均传 `byte maxSlots=20, byte itemCount=0`；`125` 任务列表传 `byte 0, byte 0, byte 20, byte 0`）。
   - **Cmd `32` `ROLE_ENTERSCENE_MESSAGE`**（`GameWorld.java:6718-6748, 17100-17159`）：
     - 跨图/首次进图：`byte isNewScene=1, short sceneId`（如 `1001`，对应 `/data/scn/1001.scn`）, `string sceneName`, `byte smallMapColorIdx(0), string gameTips, ubyte resUpdateCount(0)`。
     - 因为 `resUpdateCount == 0`，客户端 `processUpdateSceneResourceList()` 立即调用 `initScene()`（从本地 APK 读取 `/data/scn/1001.scn`）并自动发送 **Cmd `10` `ENTERSCENE_READY_MESSAGE`**（空 payload，`GameWorld.java:17144-17149, 17646-17655`）！
   - **Cmd `10` `ENTERSCENE_READY_MESSAGE` 响应**（`GameWorld.java:6750-6799, 9396-9405`）：
     - `byte ok=1, bool isDead=false, short spawnMapX, short spawnMapY`
     - `readRoleDeath()`：`string deathTitle(""), byte menuCount(0)`
     - 客户端完成后置 `returnTypeForJionSence = typeLoginSucess`，切入 `State = 10`（主游戏画面），玩家落地可操作！

5. **Cmd `132` `SPRITE_VIEW_MESSAGE` 刷出 NPC/怪物**（`GameWorld.java:8322-8551, 9593-9620, 774-784`）：
   - 通用头：`int spriteId, byte spriteType`（`2`=NPC/怪，`3`=其他玩家，`8`=宠物，`9`=采集物）, `byte appearEffect(1=无特效/0=传送特效), byte action(0=出现/1=离开)`
   - 当 `spriteType == 2` 且 `action == 0`：
     `short mapX, short mapY, byte autoControlType(0), byte state(0)` + `readSpriteView` (`byte canSelect, byte canHit, byte relationState, int hp, int maxHp, int mp, int maxMp, string name`) + `byte unused(0)` + `ReadNpcFlagFuction` (`byte flagCnt, byte[flagCnt]`) + `byte isTriggerEvent(0)` + `ubyte speed, ubyte grade, short objDataId` + `readSpriteView1` (`byte imgCnt, short[imgCnt], byte actType(0), byte actionId(0), byte dir(2)`).

6. **Cmd `133` `SPRITE_MOVE_MESSAGE` 移动上行**（`GameWorld.java:15394-15409`）：
   - 请求（4B 或 8B）：
     - `byte b0 = ((worldX & 0xF00) >> 8) | ((worldY & 0xF00) >> 4)`
     - `byte b1 = worldX & 0xFF`
     - `byte b2 = worldY & 0xFF`
     - `byte b3 = ((dir << 5) & 0xE0) | (actionId & 0x0F) | (hasTs ? 0x10 : 0)`
     - 若 `MoveStartTime != 0`：附带 `int32 timestamp`。
   - 服务端解码 `worldX/worldY` 更新玩家坐标并持久化，在单人模式下无需向自己回发移动包；多人同屏时向周围玩家广播 `133`。

7. **Cmd `45` `ROLE_ENTERSCENE_REQUEST_MESSAGE` 传送门切图**（`GameWorld.java:17356-17397, 6801-6809`）：
   - 请求：`byte transferAreaId`（玩家踩中 `.scn` 中 `GTransferArea` 的 ID）
   - 服务端查询离线解析好的 `.scn` 传送图谱：找到 `(curSceneId, transferAreaId) -> (targetSceneId, targetAreaId, centerX, centerY)`，直接下发新的 **Cmd `32` (`isNewScene=1`)**，客户端加载目标 `.scn` 后发 `10`，服务端回 `10` 并刷出目标地图 NPC。

#### M3 验收标准
- 可在建角页切换 6 职业、男女、发型并创建角色；
- 角色成功落地 `1001.scn` 场景，小地图、地形、背景音乐、角色动画、头顶名称、血蓝条正常显示；
- 摇杆/点地移动平滑不拉回；踩中地图传送门可无缝切换至相邻 `.scn` 场景并落地在对应入口；打开人物属性面板（`39`）正常展示数值不崩溃。

---

### M4：战斗、背包与任务核心玩法闭环

**目标**：实现打怪伤害/死亡/经验升级/掉落、背包查看/穿脱装备/吃药/丢弃、NPC 对话/接取任务/杀怪计数/交付领奖完整 RPG 循环。

#### M4-A：战斗与掉落系统

| Cmd (C→S / S→C) | 常量名 | 客户端发送/解析点 | 字段布局要点 |
|---|---|---|---|
| `143` / — | `SPRITE_SKILL_LEAD_MESSAGE` (`:665`) | `sendAttackLeadMessage` (`GameWorld.java:9843-9857`) | 请求：`byte 0, byte actionId, byte dir, short skillId`（吟唱读条开始，服务端记录或广播 `136`） |
| `136` / `136` | `SPRITE_SKILL_MESSAGE` (`:666`) | `sendAttackMessage` (`GameWorld.java:9862-9906`) / `processSpriteSkillMessage` (`GameWorld.java:7707-7756`) | 请求：`int targetId, byte targetType, short targetX, short targetY, byte 1, byte actionId, byte dir, short skillId, short selfX, short selfY, byte speed`；响应：`int casterId, byte casterType, byte actType, byte actionId, byte dir, short skillId, byte effectCnt + EffectData[effectCnt]` |
| S→C `137` | `SPRITE_SKILLRESULT_MESSAGE` (`:664`) | `processSpriteSkillResultMessage` (`GameWorld.java:7769`，需结合 smali 精确核对) | 结算伤害飘字、暴击/闪避、目标受击动作与死亡状态（服务端同步扣血并在 `hp <= 0` 时标记怪物死亡） |
| S→C `140` | `SPRITE_HPMP_MESSAGE` (`:653`) | `processSpriteHpMpMessage` (`GameWorld.java:7669-7682`) | `int spriteId, byte spriteType, int curHp, int curMp`（若 `type==8` 宠物追加 `byte happiness`） |
| S→C `109` | `AFTER_FIGHT_RSP_MESSAGE` (`:26`) | `processAfterFight` (`GameWorld.java:1916-1920`) | `int64 newTotalExp`（客户端自动弹出 `+EXP` 飘字） |
| S→C `139` | `SPRITE_REWARD_MESSAGE` (`:663`) | `processSpriteRewardMessage` → `readRewardData` (`GameWorld.java:7703-7705, 9350-9394`) | `byte mask`：bit0=`int64 money`；bit1=物品列表（`byte cnt` + 每项 `byte slot + RoleGoods`）；bit2=`int64 exp`；bit3=升级包（`short newGrade, int64 nextExp, int maxHp, int maxMp, ubyte freePts, short expGain`）；bit5=`int gangHonor`；bit6=`int nationHonor`；bit7=`int goldCoin` |
| `40` / `40` | `ROLE_RELIVE_REQUEST_MESSAGE` (`:585`) | `sendheroReliveQuestMessage` (`GameWorld.java:16213-16229`) / `processRoleReliveRequestMessage` (`GameWorld.java:7024-7052`) | 请求：`byte reliveType, byte param`；响应：`byte 1`（原地满血复活）或 `byte 0 + string err` |

> **关键说明**：`GameWorld.processSpriteSkillResultMessage()`（`GameWorld.java:7769`）与 `processSpriteMoveMessage()`（`GameWorld.java:17002`）因方法体较大被 jadx 跳过，M4 实施前需执行 `jadx --show-bad-code` 或用 `baksmali` 提取该两个方法的字节码读流顺序（工作量约 1 小时）；在提取完成前，M4 初期已可通过 `136` + `140 (HPMP)` + `109 (EXP)` + `139 (REWARD)` + `132 (怪物离场重生)` 跑通可玩的打怪升级掉落流程。

#### M4-B：背包、装备与消耗品系统

| Cmd (C→S / S→C) | 常量名 | 客户端发送/解析点 | 字段布局要点 |
|---|---|---|---|
| S→C `28` | `ROLE_OUTFITBAG_MESSAGE` (`:550`) | `processRoleOutFitBagMessage` (`GameWorld.java:6853-6859`) | `byte maxSlots, byte cnt`, 每项 `RoleGoods(type=0) + byte slotIdx`（**注意顺序：装备包是先 Goods 后 slotIdx！**） |
| S→C `29`/`30`/`31` | `ROLE_DRUGBAG` / `MATERIALBAG` / `QUESTITEMBAG` (`:512,:545,:578`) | `GameWorld.java:6707-6716, 6838-6847, 7013-7022` | `byte maxSlots, byte cnt`, 每项 `byte slotIdx + RoleGoods`（**注意顺序：药/材/任务包是先 slotIdx 后 Goods！**） |
| S→C `44` | `ROLE_SUNDRIES_BAG_MESSAGE` (`:596`) | `processRoleMiscBagMessage` → `CampaignBoxClient.snapshot` (`GameWorld.java:6849-6851`, `CampaignBoxClient.java:119-203`) | `ubyte maxSlots(<=127), ubyte cnt`, 每项 `ubyte slotIdx + RoleGoods(type=4)`；**无尾随魔数时走原生分支**（注意客户端首次会发一条 `cmd 207` 查询宝箱，服务端忽略即可） |
| S→C `68` | `ROLE_UPDATE_GOODSITEM_MESSAGE` (`:609`) | `processRemoveGoodsFromPack` (`GameWorld.java:6613-6669`) | `byte opCnt`, 每项 `byte op`：`0`=新增(`byte slot + RoleGoods`)，`1`=改数量(`byte bagType, byte slot, byte newNum`)，`2`=删除(`byte bagType, byte slot`)，`3`=静默新增(`byte slot + RoleGoods`) |
| `24` / `24` | `CHANGE_OUTFIT_MESSAGE` (`:63`) | `sendChangeOutFit` (`GameWorld.java:13926-13932`) / `processCHANGE_OUTFIT_MESSAGE` (`GameWorld.java:2272-2332`) | 请求：`byte opType(0=穿/1=脱), byte pos`；响应：`byte 1, byte opType, byte equipSlot, byte bagSlot`, 若穿戴追加 `bool binded` (+ 若 `equipSlot==4` 追加 `byte weaponType`)，末尾均追加 `readSpriteUpdateProperty(user, 3)` |
| `131` / `131` | `DRUG_USE_MESSAGE` (`:131`) | `sendheroUseMedicamentMessage` (`GameWorld.java:16231-16241`) / `processUseDrugMessage` (`GameWorld.java:8269-8279`) | 请求：`byte slotIdx, short drugId, short fps`；响应：`byte 0, byte slotIdx, short remainInSlot, short totalRemain` + 紧接推 `140` 回血回蓝 |
| `38` / `38` | `REMOVE_GOODS_MESSAGE` (`:486`) | `GameWorld.java:14065-14078` / `processRemoveGoodsMessage` (`GameWorld.java:6671-6689`) | 请求：`short sceneId, int roleId, byte confirm, byte bagType, byte cnt, byte[cnt] slots`；响应：`byte 1, bool needConfirm(false), byte cnt, byte[cnt] slots` |

- **`RoleGoods` 通用序列化布局**（`GameWorld.functionReadRoleGoods`, `:10861-10867`；`AbstractRoleGoods.readDefault`, `AbstractRoleGoods.java:29-41`；`RoleOutfit.readMore`, `RoleOutfit.java:96-111`）：
  ```text
  byte   goodsType     // 0=装备, 1=药品, 2=材料, 3=任务品, 4=杂物, 5=命格
  int32  goodsId
  string name
  short  iconId        // 对应 /data/pgg/{iconId/1000}.pgg 内索引
  ubyte  limitUseLevel
  byte   canUseBits    // bit0=jobCanUse, bit1=miscCanUse, bit2=hatchLevelMarked
  byte   attrBits      // bit0=binded, bit1=limitTime, bit4..7=color(品质0..5)
  byte   num           // 堆叠数量
  byte   subType0      // 装备部位/药品子类
  [if goodsType == 0 (RoleOutfit.readMore)]:
      byte  maxHoleNum, byte holeNum, byte upGrade
      byte  starCnt + byte[starCnt] starTypes
      int32 gearScore, byte breakage, short imageId
  ```

#### M4-C：NPC 交互与任务系统

| Cmd (C→S / S→C) | 常量名 | 客户端发送/解析点 | 字段布局要点 |
|---|---|---|---|
| `120` / `120` | `NPC_FUNC_LIST_MESSAGE` (`:382`) | `sendGetNpcMissionListMessage` (`GameWorld.java:14329-14338`) / `processNpcFunctionListMessage` (`GameWorld.java:5444-5521`) | 请求：`int npcId`；响应：`string welcomeText` + 5 组任务槽（0=可交、1=对话、2=答题、3=可接、4=未完成，每组 `byte cnt` + 项 `int qId, string qName` + 组0/3/4 追加 `byte zhuXian`）+ `short funcCnt` + 每项 `byte flag, short funcId, string funcName` |
| `121` / `121` | `NPC_QUEST_TALK_MESSAGE` (`:389`) | `sendNpcTalkDetailMessage` (`GameWorld.java:14991-14996`) / `processNpcQuestTalkMessage` (`GameWorld.java:6123-6154`) | 请求：`int questId`；响应：`byte 0, string talkText, int npcId` + `ReadNpcFlagFuction` |
| `73` / `73` | `NPC_FUNCTION_TALK_MESSAGE` (`:378`) | `GameWorld.java:14915-14922` / `processNpcFunctionTalkMessage` (`GameWorld.java:5609-5625`) | 响应：`byte 0, byte pairCnt` + `pairCnt × (string title, string content)` |
| `118` / `118` | `QUEST_DETAILS_MESSAGE` (`:458`) | `sendGetNpcMissionDesMessage` (`GameWorld.java:14321`) / `processNpcMissionDesMessage` (`GameWorld.java:5923`) | 点击可接/可交任务时拉取任务详述与奖励预览 |
| `122` / `122` | `ACCEPT_QUEST_MESSAGE` (`:6`) | `sendGetMissionMessage` (`GameWorld.java:14280-14297`) / `processAcceptMissionMessage` (`GameWorld.java:1855-1880`) | 请求：`int questId`；响应：`byte 0` + `RoleQuest`（`getFunctioRoleQuest`, `GameWorld.java:1282-1327`）或 `byte 1 + string err` |
| S→C `42` | `ROLE_QUEST_UPDATE_MESSAGE` (`:583`) | `processRoleQuestUpDateMessage` (`GameWorld.java:6959-7011`) | `int questId, byte state(0=进行/1=完成/3=失败), byte condCnt, int[condCnt] curNums, int npcId` + `ReadNpcFlagFuction` |
| `123` / `123` | `DELIVER_QUEST_MESSAGE` (`:116`) | `sendDeliverMissionMessage` (`GameWorld.java:14093-14111`) / `processDeliverMissionMessage` (`GameWorld.java:2608-2665`) | 请求：`int npcId, int questId, byte selectRewardIdx`；响应：`byte 0, int nextQuestId(0=无后续)` + 紧接推送 `139 (REWARD)` 与 `68 (UPDATE_GOODS)` |
| S→C `125` | `ROLE_QUEST_LIST_MESSAGE` (`:582`) | `processRoleQuestListMessage` (`GameWorld.java:6930-6944`) | `byte daily0, byte daily1, byte maxNum(20), byte cnt` + `cnt × RoleQuest` |
| `124` / `124` | `REMOVE_QUEST_MESSAGE` (`:487`) | `GameWorld.java:14395-14402` / `processRoleQuestRemoveMessage` (`GameWorld.java:6946-6957`) | 请求：`int questId`；响应：`bool ok` |

#### M4 验收标准
- 玩家攻击场景怪物可触发攻击动画、怪物掉血（`140`）、死亡消失（`132`）并获得经验/银两/装备掉落（`109`/`139`/`68`），升至 2 级触发升级特效；
- 打开背包能看到获得物品与图标，穿脱武器后角色外观与属性面板同步变化，使用红药水可恢复 HP 且扣减数量；
- 与任务 NPC 对话（`120`）→ 接取杀怪任务（`122`）→ 击杀进度实时更新（`42`）→ 交付任务领奖（`123`），重启服务端后角色等级、位置、装备、背包、任务状态从 SQLite 完整恢复。

---

## 4. 客户端重定向方案与外部依赖清理

> **端口口径（第 46 轮）**：落地值认证 `:29001` / 游戏 `:29002`。本节及 §7.3 原文中的
> `29100` 为早期方案值；客户端 D1 与离线包均按 `29002` 对齐，现网服务端也监听 29002。

### 4.1 仓库内实测硬编码外部端点全清单

经全仓静态扫描，客户端所有联网/外部依赖集中在以下 6 处：

| 类别 | 硬编码地址 / 常量 | 文件路径与行号 | 离线化处理策略 |
|---|---|---|---|
| **认证服 TCP** | `DNS_4_NET = "pay.zjh.open91.cc.cd:29001"`<br>`DNS_4_WAP = "pay.zjh.open91.cc.cd:2888"` | `work/decompiled/sources/com/t4game/ConnectionConstants.java:5-6` | **必须重定向**至本机 Auth 端口（`127.0.0.1:29001`） |
| **热更新系统** | `ORIGIN = "https://39.109.109.38"`<br>`connect()` 校验 `39.109.109.38`<br>启动入口 `OnlineUpdate.prepare(this)` | `work/decompiled/sources/com/zjh/update/UpdateManifest.java:31`<br>`work/decompiled/sources/com/zjh/update/OnlineUpdate.java:62, 114, 352`<br>`work/decompiled/sources/j2ab/android/app/J2ABMIDletActivity.java:170` | **必须短路**（防止远端下发新 zip 覆盖 `GameLoader` 导致本地补丁失效或启动卡顿 5s 超时） |
| **登录公告** | `URL = "https://39.109.109.38/client-updates/notices.json"` | `work/decompiled/sources/com/t4game/LoginNotices.java:44, 278` | 可忽略（有内置 `BUILTIN` 兜底）或在 DEX 补丁中直接关闭外网请求 |
| **月卡/卡密充值** | `HOST = "pay.zjh.open91.cc.cd"` (port `29001`)<br>`SHOP = "https://catfk.com/shop/LGKJUTVC"` | `work/decompiled/sources/com/t4game/MonthlyWire.java:21`<br>`work/decompiled/sources/com/t4game/MonthlyAccessClient.java:220`<br>`work/decompiled/sources/com/t4game/CardRechargeUi.java:26`<br>`work/decompiled/sources/com/t4game/PaymentBrowser.java:48` | 离线版禁用入口或指向本地提示，禁止访问外部发卡网 |
| **历史运营商/跳转 URL** | `ChinaMoblie1 = "172.18.1.60:8088"`<br>`ChinaMoblileHttpCon1 = "gmpbeta.i139.cn"`<br>`wapGotoUrl = "https://39.109.109.38/client-updates/"`<br>`registGotoUrl = "http://zjh.t4game.com/index.wml"` | `work/decompiled/sources/com/t4game/Defaults.java:64-69, 479, 485, 498` | 认证服下发 `resultCode=1` 与 `JOIN_GAME` 传空 `overrideWapGotoUrl` 即可不触发 |
| **游戏服 TCP** | 无硬编码，运行时读取 `serverList[i][2]` | `work/decompiled/sources/com/t4game/MainMenu.java:391` | 由本地认证服动态下发 `127.0.0.1:29100` |

### 4.2 三种重定向方式对比与取舍

| 方案 | 实现方式 | 优点 | 缺点 | 适用阶段 |
|---|---|---|---|---|
| **方案 1：本机代理 / fake-ip 转发** | 利用现有代理软件规则，把 `pay.zjh.open91.cc.cd:29001` 劫持转发至宿主机 `127.0.0.1:29001`；阻断 `39.109.109.38` | **零改包、无需 Root、1 分钟启动** | 依赖代理软件持续开启；无法分发给无代理环境的真机 | **M0–M1 快速联调验证** |
| **方案 2：模拟器 `/system/etc/hosts` + `adb reverse`** | MuMu 模拟器开启 Root，写入 `127.0.0.1 pay.zjh.open91.cc.cd` 和 `127.0.0.1 39.109.109.38`，执行 `adb reverse tcp:29001 tcp:29001` 与 `adb reverse tcp:29100 tcp:29100` | **零改包、稳定、不依赖外网代理软件** | 需要 Root 挂载 `/system` 可写；重启后需重跑 `adb reverse` | **M0–M3 日常主力开发（推荐）** |
| **方案 3：最小 DEX smali 补丁 + 重签名** | `apktool/baksmali` 仅修改 3 个类的 smali 后 `smali` 回编进 `classes.dex` 并用自签密钥签名 | **彻底脱离代理与 Root，真机/模拟器安装即玩，且彻底拔除热更新覆盖风险** | 首次需配置重签流程；且需卸载原签名 APK | **M3 稳定后交付离线发行版（推荐）** |

### 4.3 方案 3 精确 DEX 补丁点清单（仅改 3 处）

1. **认证地址重定向**：`com/t4game/ConnectionConstants.smali`（对应 `ConnectionConstants.java:5-6`）
   - 将 `DNS_4_NET` 改为 `"127.0.0.1:29001"`（配合 `adb reverse`）或可配置的局域网服务端 IP（如 `"192.168.1.100:29001"`）；
   - 将 `DNS_4_WAP` 改为同值（防止切换 WAP 时回落旧域名）。
2. **短路热更新与远端 DEX 覆盖**：`com/zjh/update/OnlineUpdate.smali`（对应 `OnlineUpdate.java:62`、`J2ABMIDletActivity.java:170`）
   - 修改 `prepare(Landroid/content/Context;)Ljava/lang/ClassLoader;` 方法体：直接返回 `p0.getClassLoader()`（仅 2 条 smali 指令：`invoke-virtual {p0}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;` + `move-result-object v0` + `return-object v0`）。
   - 效果：完全跳过 `https://39.109.109.38` 联网请求与 `GameLoader` 外部 zip 加载，启动速度瞬间提升且彻底杜绝远端更新覆盖本地补丁。
3. **短路公告外网请求与充值外链**：
   - `com/t4game/LoginNotices.smali`（对应 `LoginNotices.java:219`）：将 `refresh(Landroid/content/Context;)V` 改为直接 `return-void`，保留离线内置公告。
   - `com/t4game/CardRechargeUi.smali` / `MonthlyAccessClient.smali`（对应 `CardRechargeUi.java:26`, `T4game.java:498-500`）：禁用 `MonthlyAccessClient.openLogin()` 或弹窗提示「本地单机版无需充值」。

---

## 5. 资源格式（`.bin`/`.obj`/`.scn`/`.img` 等）解析与离线化处理

### 5.1 客户端资源加载与零在线下载策略

APK 内 `work/res/resources/data/` 已打包全量静态资源，加载链位于 `GDataManager.java:58-64, 305-313, 410-473` 与 `GBaseData.java:40-67`：
- 类型映射表：`0="img"`（6,551）、`1="obj"`（2,716）、`2="scn"`（183）、`3="pgg"`（7）、`4="wmp"`（15），另加 `/data/ui/*.bin`（48）与根目录 `/Channels.bin`。
- `GDataManager.getDataIndexInfo()` 启动时调用 `isHaveFile()` 检测 `/data/<ext>/<id>.<ext>` 是否在 APK 内，若存在则置 `flag` 最高位（`0x80`）且 `state = 3 (STATE_READY)`，直接走 `initFromJar()` 读取原始非压缩流；**仅当网络下发更新包走 `initFromBytes()` 时，`.scn` 会调用 `GZIP.inflate()` 解压（`GScene.java:1132-1135`）**。
- **离线化关键结论**：
  1. 服务端 `LOGIN_GAME_MESSAGE (277)` 回包中 `needUpdateRes = 0`；
  2. 服务端 `ROLE_ENTERSCENE_MESSAGE (32)` 中资源更新列表长度填 `0`；
  3. 服务端所有下发的 `sceneId`、`objDataId`、`imgId`、`iconId` 均严格取自 APK 内已存在的资源 ID 集合，客户端将 **100% 本地加载，永不发起 Cmd `11` (`UPDATE_RESOURCE`) 下载请求**。

### 5.2 各二进制资源格式结构与服务端解析方案

| 格式 | 数量 | 客户端解析源码 | 二进制结构摘要（大端） | 服务端是否需解析 |
|---|---:|---|---|---|
| **`.scn`**（场景地图） | 183 | `GScene.init` (`GScene.java:1041-1129`)<br>`GScene.readMapData` (`:353-358`)<br>`GScene.getGridBlock` (`:983-985`)<br>`GTransferArea.init` (`GTransferArea.java:29-71`) | `uint16 map_gw (& 0x3FFF)`, `uint16 map_gh` → `initTileImageData` (tile 引用表) → `uint8 tileAnimCnt` + 动画块 → **`byte[map_gw * map_gh * 2] map_gs`**（每格 2B，`map_gs[(gy*gw+gx)*2] & 0x0F` 为阻挡掩码，Grid=20×20px）→ `doodedObjIds` + 4 层饰物 → `singleClipImgIds` + 3 层贴片 → **`uint8 transferCnt` + `GTransferArea[]`**（`id`, `areaType`, `transferSceneId`, `UTF name`, `transferAreaId`, `pointCnt`, `(gy, gx)[]`）→ `int backColor`, `byte mapType`, `byte countryId`, `byte worldMapId`, `byte musicId`, `UTF sceneName`, `uint16 entranceSceneId`, 可选 `backGScene`, `int smallMapPngLen + PNG` | **必须解析**。服务端启动时用 Python 一次性离线提取全部 183 张 `.scn`，生成 `scenes.json`（场景名、宽高、可走坐标、全部传送门连通图）。 |
| **`.obj`**（精灵/动画/特效） | 2,716 | `GObjectData.init` (`GObjectData.java:445-511`)<br>`readObjectFrameDataAndAnimData` (`:527-571`) | `byte imageType`, `byte objectType (0..7)`, `byte packedCnt`（低4位 `imgCnt`，高4位 `subObjCnt`）→ `imgCnt × (short imgId, byte unused)` → `subObjCnt × short subObjId` → `short boundX/Y/W/H` → 可选 `frameBounds` → `frameOffsets + frameDatas` → `animOffsets + animDatas` → (`type 4/7`: `byte + byte[80] actionAnimList`; `type 2/5`: `GSEData[]`) | **按需索引**。提取脚本扫描有效 `objId` 及关联 `imgId` 列表，用于校对建角外观、NPC/怪物模型 ID 与技能特效 ID，防止下发不存在 ID 导致白屏或崩溃。 |
| **`.img`**（图集切片） | 6,551 | `GImageData.init` (`GImageData.java:164-264`) | `byte imageType` (`0`=Tile, `1`/`4`=Clip, `2`=ImageTile)：`type 1/4` 含 `clipAnimDatas` + `uint8 clipCnt` + `byte[clipCnt*6] clips` + `clipAnimIndex`；随后 `int pngLen` + 标准 PNG 字节流；`type 4` 尾部追加 `clipConnectDatas` 与 `clipConnectEffect`。 | **仅做清单校验**（扫描文件名集合生成合法 `imgId` 白名单；可选导出 PNG 供策划/工具预览）。 |
| **`.bin`**（UI 布局） | 48 | `GameUI.init` & `readData` (`GameUI.java:147-195, 420-464`) | `short x, y, w, h`, `byte focus, boundType`, `short totalH, focusH` → `byte widgetCnt` + 循环 `byte widgetType(1..14)` 对应各 `UI_*.init(DataInputStream)` → `byte alignCnt` + 对齐规则。 | **无需服务端解析**（完全由客户端本地读取）。 |
| **`.pgg`**（图标合集） | 7 | `GPNGGroupData.init` & `readImage` (`GPNGGroupData.java:29-59, 170-195`) | `byte dataType`, `short dataNum`, `bool transparent`, `ushort paletteLen + paletteBytes`, `short[dataNum] idatSizes` + 连续裁剪的 PNG IDAT 块（ID 规则：`fileId * 1000 + index`）。 | **按需索引**。扫描 `0.pgg..6.pgg` 的 `dataNum`，生成合法 `iconId` 范围表，供物品/技能配置表引用。 |
| **`Channels.bin`** | 1 | `GameCanvasController.getChannelsFromFile` (`GameCanvasController.java:32-44`) | 连续 4 个 `DataInputStream.readUTF()`：`CHANNELS`、`GameID`、`wapGotoUrl`、`default_remind`。 | 仅需了解格式，无需改动。 |

---

## 6. 服务端技术选型与目录结构

### 6.1 技术选型

- **语言与运行时**：**Python 3.11+（标准库 `asyncio` + `struct` + `sqlite3`）**。
  - **选型理由**：零第三方编译依赖，开箱即用；`struct` 模块与大端二进制协议（`IoBuffer`）天然契合；单进程 `asyncio` 可同时监听 Auth (`:29001`) 与 Game (`:29100`) 共享内存会话与数据库；同时可直接承载 `.scn`/`.obj`/`.pgg` 离线资源解析脚本与端到端模拟客户端测试脚本，工具链完全统一。
> **落地口径（第 45 轮实测）**：实际实现 = Python 3.13.5（满足 3.11+）+ 标准库
> `socketserver.ThreadingTCPServer` 多线程 + `struct` + `sqlite3`；Auth `:29001` / Game
> `:29002`（客户端 D1 与离线包均按 29002 对齐，不改端口）。未采用 `asyncio`：现有
> 拆包是阻塞 `recv` + 每连接线程，改 asyncio 需重写拆包与心跳，收益为零。共享 `Store`
> 用 `threading.Lock` 串行化写，SQLite 连接 `check_same_thread=False` + WAL。

- **存储**：**SQLite 3（WAL 模式）**，单文件存档 `data/save.db`，支持随时备份/回滚；静态配置（场景/NPC/怪物/技能/物品/任务）采用 JSON 存放在 `config/`，启动时全量加载入内存。

### 6.2 推荐目录结构

```text
server/
├── main.py                      # 统一启动入口：加载配置、初始化 SQLite、并发拉起 Auth(:29001) + Game(:29100)
├── config.json                  # 端口、对外下发的 game_host:port、自动注册开关、日志级别
├── core/
│   ├── buffer.py                # IoBuffer 镜像实现（大端 get/put byte/short/int/long/bool/utf8_str）
│   ├── framing.py               # 0x2425 拆包/封包（区分 Auth 无 FD / Game 带 FD + 0x01，自动处理 +2 长度差）
│   ├── db.py                    # SQLite WAL 封装、建表 DDL、事务提交与存档读写
│   └── session.py               # AuthSession / GameSession 连接上下文、心跳定时器、广播器
├── auth/
│   └── server.py                # M0/M1 认证服：处理 Cmd 99, 1, 2, 13, 22, 23, 32, 34, 39
├── game/
│   ├── router.py                # Game Cmd 分发注册表（未知 Cmd 记录完整 hex 并安全忽略）
│   ├── handlers/
│   │   ├── login_role.py        # M2/M3: Cmd 277, 20, 18, 16, 22, 6->7, 1, 217
│   │   ├── scene_move.py        # M3: Cmd 32, 10, 45, 132, 133, 39
│   │   ├── combat.py            # M4: Cmd 143, 136, 137, 140, 109, 139, 40
│   │   ├── inventory.py         # M4: Cmd 28, 29, 30, 31, 44, 68, 24, 131, 38
│   │   └── quest_npc.py         # M4: Cmd 120, 121, 73, 118, 122, 42, 123, 124, 125
│   └── world/
│       ├── scene_manager.py     # 管理 183 张场景实例、坐标合法性、传送门表、视野同步
│       ├── combat_engine.py     # 伤害公式、怪物 AI/刷新定时器、掉落与经验升级表
│       └── models.py            # Role / Goods / Skill / Quest / Npc 数据模型与序列化
├── tools/
│   ├── extract_scn.py           # 解析 work/res/resources/data/scn/*.scn → config/scenes.json
│   ├── index_assets.py          # 扫描 img/obj/pgg 生成合法 ID 白名单 → config/asset_index.json
│   └── smoke_client.py          # 无头协议回归脚本（自动跑通 M0→M1→M2→M3→M4 断言）
├── config/                      # 静态配置（scenes.json, npcs.json, monsters.json, items.json, skills.json, quests.json）
└── data/
    └── save.db                  # SQLite 持久化存档
```

> **落地口径（第 46 轮）**：上述目录已落地。`server/{core,auth,game}` 为真实现；
> `server/zjh/*` 除业务配置/常量模块（asset_check、backup、constants、inventory、menus、
> npc_conf、quests、resource、static_conf）外，全部退化为转发层（旧导入路径仍可用）。
> `server/tools/` 提供 `smoke_client.py` / `extract_scn.py` / `index_assets.py` 入口，
> 实现仍在仓库根 `tools/`，与 APK 反编译/打包工具链共用，避免重复维护。

### 6.3 SQLite 核心表结构（最小闭环 DDL）

```sql
CREATE TABLE IF NOT EXISTS accounts (
    uid          INTEGER PRIMARY KEY AUTOINCREMENT,
    username     TEXT UNIQUE NOT NULL,
    password     TEXT NOT NULL,
    created_at   INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS roles (
    role_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    uid          INTEGER NOT NULL REFERENCES accounts(uid),
    name         TEXT UNIQUE NOT NULL,
    job          INTEGER NOT NULL,          -- 0..5
    sex          INTEGER NOT NULL,          -- 0=男, 1=女
    hair_id      INTEGER NOT NULL,
    face_id      INTEGER NOT NULL,
    grade        INTEGER NOT NULL DEFAULT 1,
    exp          INTEGER NOT NULL DEFAULT 0,
    money        INTEGER NOT NULL DEFAULT 1000,
    hp           INTEGER NOT NULL DEFAULT 200,
    max_hp       INTEGER NOT NULL DEFAULT 200,
    mp           INTEGER NOT NULL DEFAULT 100,
    max_mp       INTEGER NOT NULL DEFAULT 100,
    scene_id     INTEGER NOT NULL DEFAULT 1001,
    map_x        INTEGER NOT NULL DEFAULT 400,
    map_y        INTEGER NOT NULL DEFAULT 400,
    equips_json  TEXT NOT NULL DEFAULT '{}', -- 21 槽位穿戴装备
    skills_json  TEXT NOT NULL DEFAULT '[]',
    keymap_json  TEXT NOT NULL DEFAULT '{}',
    deleted      INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS inventory (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    role_id      INTEGER NOT NULL REFERENCES roles(role_id),
    bag_type     INTEGER NOT NULL,          -- 0=装备,1=药,2=材,3=任务,4=杂物
    slot_idx     INTEGER NOT NULL,
    goods_id     INTEGER NOT NULL,
    num          INTEGER NOT NULL DEFAULT 1,
    extra_json   TEXT NOT NULL DEFAULT '{}',
    UNIQUE(role_id, bag_type, slot_idx)
);

CREATE TABLE IF NOT EXISTS role_quests (
    role_id      INTEGER NOT NULL REFERENCES roles(role_id),
    quest_id     INTEGER NOT NULL,
    state        INTEGER NOT NULL DEFAULT 0, -- 0=进行,1=可交,2=已完结
    progress_json TEXT NOT NULL DEFAULT '[]',
    PRIMARY KEY(role_id, quest_id)
);
```

---

## 7. 风险、回退与验收清单

### 7.1 关键技术风险与应对

| 风险项 | 证据来源 | 影响 | 缓解与解决措施 |
|---|---|---|---|
| **1. 3 个核心方法被 jadx 跳过反编译** | `GameWorld.processSpriteMoveMessage` (`:17002`)<br>`GameWorld.processSpriteSkillResultMessage` (`:7769`)<br>`GameWorld.sendGetNpcMissionDesMessage` (`:14321`) | 无法直接从现有 `.java` 读取其精确字段顺序 | 在实施 M3/M4 前，用仓库内 `tools/bin/jadx --show-bad-code` 或 `baksmali` 单独导出这三个方法的指令流，对照 `IoBuffer.get*` 调用顺序还原精确字段表。 |
| **2. 下行帧长度 `+2` 与 `0xFD` 前缀陷阱** | `PageIo.java:82, 106, 142-151`<br>`GameWorld.java:17428-17439` | 长度错 2B 会导致整条 TCP 流错位崩溃；缺 `0xFD 0x01` 会导致退出卡死或分页请求异常 | 在 `core/framing.py` 封装统一编码函数并写单元测试严格断言 `wire_len == len(body) + 2`，游戏服统一前置 `0xFD + serverId`。 |
| **3. `OnlineUpdate` 启动拉取远端热更包** | `J2ABMIDletActivity.java:170`<br>`OnlineUpdate.java:62, 114` | 联网环境下可能覆盖本地代码或阻塞启动 5–10 秒 | 调试期用 hosts/代理阻断 `39.109.109.38`；发布期按 §4.3 补丁直接短路 `OnlineUpdate.prepare`。 |
| **4. 背包槽位与商品字段顺序不一致** | `GameWorld.java:6857` (Cmd `28` 先 Goods 后 slot)<br>`GameWorld.java:6714, 6845, 7020` (Cmd `29/30/31` 先 slot 后 Goods) | 错序会直接引发 `IndexOutOfBoundsException` 丢帧 | 在 `handlers/inventory.py` 严格区分装备包与消耗品包的打包函数，并用 `smoke_client.py` 逐字节校验。 |
| **5. `CampaignBoxClient` 对 Cmd `44`/`207` 的特殊校验** | `CampaignBoxClient.java:119-203` | 杂物包 `44` 若多写多余尾部字节会进入魔数分支并抛弃整包 | 杂物包 `44` 严格只写 `maxSlots + cnt + items`，不附加任何尾随字节；收到客户端自动发出的 `cmd 207` 静默忽略。 |
| **6. 缺失场景/模型/图标 ID 触发本地加载失败** | `GDataManager.java:420-427`<br>`GameWorld.java:17135-17137` | 客户端会发起 Cmd `11` 资源下载请求并卡在 Loading 界面 | 服务端启动前强制跑 `tools/extract_scn.py` 与 `tools/index_assets.py`，所有配置表引用 ID 启动时做白名单校验。 |
| **7. `HEAD_SERVERID` 与 `RealmSelection` 50s 超时** | `Defaults.java:517-520`, `TcpNetwork.java:198-201`, `RealmSelection.java:7` | 选服页停留 >50s 会重连认证服并重发 `1` | 认证服支持幂等重复登录，且服务端不强校验游戏服包头 `serverId` 以外的临时状态。 |

### 7.2 回退策略

1. **原始制品零污染**：严禁覆盖 `zjh-2.1-online-update.apk` 与 `work/backup/` 原始安装包；任何 DEX 重签产物输出到独立目录 `dist/`。
2. **网络重定向秒级回退**：开发期优先使用 `adb reverse` + hosts/代理，异常时一条 `adb reverse --remove-all` 即可恢复模拟器网络。
3. **数据库与配置可回滚**：每次跨里程碑升级前自动复制 `data/save.db` 为时间戳快照；未知指令由 `game/router.py` 统一捕获打印不崩溃进程。

### 7.3 总验收清单

- [x] **环境与工具**：`extract_scn.py` 成功无报错解析全部 183 个 `.scn` 文件并生成连通图；`index_assets.py` 生成完整 `img`/`obj`/`pgg` 白名单。
- [x] **M0 认证闭环**：无头测试与模拟器实测通过 `99` 握手、`32/34/2` 注册、`39` 快速注册、`1` 登录、`23` 平台回执，错误密码提示准确。
- [x] **M1 选服切服**：区服列表正确显示在线状态与角色数；点击区服稳定 `relink` 到本地 `:29002`（原文 `29100` 为早期方案值），停留 >50s 后选服重登亦正常。
- [x] **M2 角色列表**：`277` 跳过热更直进选角；`20` 正确渲染 0~4 角色模型；`22` 删角与 `217` 退出游戏均无异常日志。
- [x] **M3 建角进场景**：`18`/`16` 建角成功自动进服；`6→7` + `609`/`2`/`27`/`33`/`32`/`10` 完整走通落地 `1001.scn`；移动（`133`）、NPC 渲染（`132`）、属性面板（`39`）、跨图传送（`45→32→10`）全部可用。
- [x] **M4 玩法闭环**：攻击（`136`）扣血（`140`）杀怪升级掉落（`109`/`139`/`68`）；背包穿脱（`24`）、吃药（`131`）、丢弃（`38`）；NPC 对话（`120`/`121`）、接/更/交任务（`122`/`42`/`123`）；重启服务端后 SQLite 存档 100% 还原。
- [x] **离线发行验证**：DEX 补丁版在断外网、无代理的模拟器上冷启动 <3 秒进入主菜单并走完 M0–M4，无访问 `39.109.109.38`、`pay.zjh.open91.cc.cd`、`catfk.com` 的外连流量。
