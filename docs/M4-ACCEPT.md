# M4 真机验收清单

对象：`emulator-5554`（MuMu / Android 14 / x86_64 / root），服务端 `server/run.py`（29001 认证 / 29002 游戏）。

## 0. 前置

```powershell
# 端口已监听
Get-NetTCPConnection -LocalPort 29001,29002 -State Listen | Select LocalPort,OwningProcess
# 设备在线
& 'E:\dev\evn\as-sdk\platform-tools\adb.exe' devices
# 反向端口
& 'E:\dev\evn\as-sdk\platform-tools\adb.exe' -s emulator-5554 reverse tcp:29001 tcp:29001
& 'E:\dev\evn\as-sdk\platform-tools\adb.exe' -s emulator-5554 reverse tcp:29002 tcp:29002
```

## 1. 重启服务端（改代码后必须）

```powershell
$p = (Get-NetTCPConnection -LocalPort 29001 -State Listen).OwningProcess
Stop-Process -Id $p -Force
Start-Process -FilePath python -ArgumentList 'server/run.py' -WorkingDirectory 'E:\dev\game\醉江湖' -WindowStyle Hidden
Start-Sleep 2
Get-Content server\logs\out.log -Tail 5
```

## 2. 冷启动客户端

```powershell
& $adb -s emulator-5554 shell am force-stop com.t4game.jianghv
& $adb -s emulator-5554 shell monkey -p com.t4game.jianghv -c android.intent.category.LAUNCHER 1
& $adb -s emulator-5554 shell input tap 960 540     # 开屏
& $adb -s emulator-5554 shell input tap 1195 700    # 快速注册（或登录页输入 60718/123456）
& $adb -s emulator-5554 shell input tap 80 945      # 选服确定
```

## 3. 进场景后逐项验证

| # | 操作 | 预期 | 证据 |
|---|---|---|---|
| 1 | 进 1001.scn | 自机居中、4 个 NPC 有名字 | 截图 |
| 2 | 点击/靠近怪物 | 怪物有血条、可选中 | 截图 |
| 3 | 按攻击（技能槽 6 普攻） | 角色挥击、怪物掉血、伤害数字 | 截图 + `cmd=136` 日志 |
| 4 | 连续攻击直到 hp=0 | 怪物死亡离场（132 action=1），若干秒后重生 | 截图 + `cmd=137/140` 日志 |
| 5 | 击杀后 | 经验增加（109）、掉落进背包（139/68） | 背包界面截图 |
| 6 | 打开背包 | 物品列表有内容、数量正确 | 截图 |
| 7 | 点击 NPC 任务 | 任务列表/接取框出现 | 截图 |
| 8 | 使用药品 | 血条恢复、数量 -1 | 截图 |

## 4. 日志判定

```powershell
Select-String -Path server\logs\server.log -Pattern 'cmd=136|cmd=137|cmd=140|cmd=109|cmd=139|cmd=68'
```

服务端必须能看到 136 上行；若没有，说明客户端攻击按钮没触发或连接没走本地服。

## 5. 回归

```powershell
python -m pytest server/tests -q
```

期望：全绿，且新增 `test_combat.py` / `test_bag.py` 被收集。
