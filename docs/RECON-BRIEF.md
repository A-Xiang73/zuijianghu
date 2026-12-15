# 醉江湖 APK 逆向复活 · 侦察简报（交给 Antigravity 出方案）

## 目标文件
- `E:\dev\game\醉江湖\zjh-2.1-online-update.apk`
- 56.7 MiB，9901 个 ZIP 条目，SHA256 前缀 `6b664cacea9fa66c`
- 包名 `com.t4game.jianghv`，versionName `1.0.350`，versionCode 525
- minSdk 7 / targetSdk 24，横屏，入口 `j2ab.android.app.J2ABMIDletActivity`
- 应用名 `重生ol`，代码内 `Defaults.gameName = "重生online"`

## 技术栈（已确认）
- 纯 Java 的 J2ME 游戏，经 J2AB 适配层跑在 Android 上；APK 内 **没有任何 .so**。
- `classes.dex` 3,184,724 字节，660 个类；`com.t4game` 375 个类，`javax.microedition` 78 个类。
- 已用 jadx 1.5.1 + Temurin JRE17 全量反编译到 `work/decompiled/sources`。
- 主要逻辑类体量：`GameScreen.java` 974 KB、`GameWorld.java` 769 KB、`RanchNew.java` 134 KB、
  `RoleLogin.java` 78 KB、`T4game.java` 70 KB、`Defaults.java` 53 KB。
- 资源：`data/ui/*.bin`（UI 布局）、`data/obj/*.obj`（对象/地图）、`data/scn/*.scn`（场景）、
  `*.img`（图集）、`*.mid`（音乐）、`Channels.bin`（渠道配置）。

## 网络协议（已实测）
- 认证服常量在 `com.t4game.ConnectionConstants`：
  - `DNS_4_NET = "pay.zjh.open91.cc.cd:29001"`
  - `DNS_4_WAP = "pay.zjh.open91.cc.cd:2888"`
  - `GAME_ID = 3`
- 域名当前解析到 `198.18.1.155`（本机代理 fake-ip），TCP 可连；实测发送登录包有真实业务回包。
- 帧格式（大端）：
  - 魔数 `0x2425`（9253）
  - 2 字节长度
  - 认证请求：`type`(1B) + `cmd`(2B) + payload；认证响应：`cmd`(1B) + payload
  - 游戏请求：`0xFD` + serverId(1B) + `cmd`(2B) + payload；游戏响应按 `PageIo.opcode` 解析
- 字符串编码：2 字节长度 + UTF-8（`IoBuffer.getString/putString`，常量 `C0203a.f443l = "UTF-8"`）。
- 认证命令（`T4game`）：
  - `99` 连接后发通道信息
  - `1` 账号密码登录；payload 以 `netType,1,9,0,61` 开头，随后 `CHANNELS/user/pass/phone/isABB/deviceInfo`
  - `22` 快速登录；`39` 快速注册；`2` 注册；`13` 取默认账号；`34` 取服务器控制标记
  - 响应 `0xFF`（-1）为登录结果；实测错误文案 `"账号或密码错误"`（UTF-8）
- 服务器列表响应（`T4game.processServerList`）：`bool phoneBind, int uid, int count`，
  每项 `int id, string name, string host:port, byte state, byte flag, string extra`。
- 游戏服连接：`GameCanvasController.relink(host:port)` → `TcpNetwork`，进入 `GameWorld` 主循环。
- 命令表：`com.t4game.mmorpg.dreamgame.MessageCommands`，500+ 条命令常量（1..746）。

## 已确认的客户端行为
- 战斗、场景、移动、UI、背包等大部分逻辑在客户端 Java 代码中，服务器主要负责账号、角色存档、
  场景同步与校验（需逐命令确认）。
- 登录页支持账号密码、快速登录、快速注册、游客、找回密码等入口。
- 有 `OnlineUpdate`（`https://39.109.109.38/client-updates/`）与 `LoginNotices` 公告拉取，
  这两个 HTTP 依赖可以在离线化时短路。
- 有支付宝/话费/卡充等计费 SDK 残留，离线版必须剥离或短路。

## 现有环境
- jadx 1.5.1 + JRE17：`tools/bin/jadx`、`tools/bin/jre17`
- adb：`E:\dev\evn\as-sdk\platform-tools\adb.exe`
- 可用设备：MuMu 模拟器 `emulator-5554`，另有 `127.0.0.1:5555`、`127.0.0.1:16384`
- 逆向工具包：`E:\dev\tool\Windows逆向工具合集包`（IDA 9.4/9.5、x64dbg、WinDbg、Wireshark）
- 可复用技能：`offline-game-revival`、`rea-video`、`craft-anything`；参考文档
  `E:\dev\game\ydy\复活游戏文档.md`

## 方案要求
1. 主方案：保留原客户端，重写本地服务端（认证服 + 游戏服），让客户端连到本机。
2. 备选：若协议量过大，评估「客户端内嵌本地服务端 / 单机化补丁」与「重做客户端」的取舍。
3. 必须给出：
   - 分阶段路线（最小可登录闭环 → 选服 → 建角 → 进场景 → 战斗/背包/任务）
   - 每个阶段要实现的命令 ID、字段布局、客户端对应类/方法/行号
   - 客户端重定向点（域名/端口/校验）与补丁方式（改 DEX / hosts / 代理）
   - 资源解析方案（.bin/.obj/.scn/.img）
   - 风险、回退与验收标准
4. 方案要能直接照着写代码，不要泛泛而谈。
