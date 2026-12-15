param([string]$Serial = "emulator-5556")
$ErrorActionPreference = "Stop"
$adb = "E:\dev\evn\as-sdk\platform-tools\adb.exe"

# 认证服 / 游戏服都通过 adb reverse 映射到 PC
& $adb -s $Serial reverse tcp:29001 tcp:29001
& $adb -s $Serial reverse tcp:29002 tcp:29002

# 把客户端发往 pay.zjh.open91.cc.cd:29001 的 TCP 连接改到模拟器本机（adb reverse 入口）
& $adb -s $Serial shell "su -c 'iptables -t nat -D OUTPUT -p tcp --dport 29001 -j DNAT --to-destination 127.0.0.1:29001' 2>/dev/null"
& $adb -s $Serial shell "su -c 'iptables -t nat -A OUTPUT -p tcp --dport 29001 -j DNAT --to-destination 127.0.0.1:29001'"

Write-Host "已重定向 $Serial 的 29001/29002 到本机服务端。"
Write-Host "启动服务端： python server/run.py"