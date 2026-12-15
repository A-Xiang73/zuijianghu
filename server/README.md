# 醉江湖本地服务端（协议复原版）

## 运行

```powershell
python server/run.py
# 局域网/真机：把回给客户端的游戏服地址换成 PC 的局域网 IP
python server/run.py --game-host 192.168.1.3:29002
```

默认端口：认证服 `29001`，游戏服 `29002`。账号任意，首次登录自动建档（不再自动
建角色）；新账号从 `20` 收到 0 个角色后自动进入 `18` 建角流程，出生场景 `1001`。

场景名与 `.scn` 目录在 `server/config.json` 的 `scn_dir` / `scene_names` 中配置。

## 自测

```powershell
python server/tests
python tools/mock_client.py 127.0.0.1
```

## 客户端接入（MuMu / 已 root 模拟器）

```powershell
.\tools\redirect_emulator.ps1 -Serial emulator-5554
```

脚本做两件事：

1. `adb reverse tcp:29001/29002` 把模拟器本机端口映射到 PC 服务端。
2. `iptables -t nat OUTPUT` 把客户端发往 `pay.zjh.open91.cc.cd:29001` 的连接改到
   `127.0.0.1:29001`。

## 已覆盖命令

认证服：`99 1 2 13 22 32 34 39`

游戏服：`277`（登录）、`20`（角色列表）、`18`（建角模板）、`16`（建角）、
`22`（删角）、`6`（进游戏）、`7`（角色数据）、`609/2/27/33`（初始化）、
`28/29/30/31/44/125`（空背包/任务）、`32`（场景）、`10`（场景就绪）、
`132`（NPC）、`39`（属性）、`133`（移动）、`45`（传送）、`217`

## 字段依据

- 帧格式：`work/decompiled/sources/com/t4game/TcpNetwork.java`、`PageIo.java`
- 认证流程：`work/decompiled/sources/com/t4game/T4game.java`
- 角色列表：`RoleLogin.java:1125`、`readRoleInfo`/`readAnim`
- 进游戏：`GameWorld.java:3237`（cmd 7）、`6718`（cmd 32）、`6750`（cmd 10）
- 完整字段行号见 `docs/CODEX-M2M3.md`
