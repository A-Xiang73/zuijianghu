<#
  醉江湖 挂机升级控制台

  .\tools\farm.ps1 start -Target 30 -Scene auto -Hours 12
  .\tools\farm.ps1 status
  .\tools\farm.ps1 tail
  .\tools\farm.ps1 stop            # 软停：当前段结束后退出
  .\tools\farm.ps1 stop -Force     # 硬停：立即杀掉调度器和刷怪子进程
#>
param(
    [Parameter(Position = 0)]
    [ValidateSet('start', 'stop', 'status', 'tail')]
    [string]$Action = 'status',

    [int]$Target = 30,
    [string]$Scene = 'auto',
    [double]$Hours = 12,
    [switch]$Force
)

$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent $PSScriptRoot
$Py = 'D:\dev\evn\python\python.exe'
$Out = Join-Path $Root 'work\out'
$Lock = Join-Path $Out 'auto_level.lock'
$StopFile = Join-Path $Out 'auto_level.stop'
$Prog = Join-Path $Out 'auto_level_progress.json'
$Log = Join-Path $Out 'auto_level.log'

function Get-Runner {
    if (-not (Test-Path $Lock)) { return $null }
    try {
        $j = Get-Content $Lock -Raw -Encoding UTF8 | ConvertFrom-Json
        $p = Get-Process -Id ([int]$j.pid) -ErrorAction SilentlyContinue
        if ($p -and $p.ProcessName -like 'python*') { return $p }
    } catch { }
    return $null
}

function Show-Status {
    $p = Get-Runner
    if ($p) {
        "调度器: PID $($p.Id)  启动 $($p.StartTime.ToString('MM-dd HH:mm:ss'))  运行 $([math]::Round(((Get-Date) - $p.StartTime).TotalMinutes,1)) 分钟"
    } else {
        "调度器: 未运行"
    }
    if (Test-Path $Prog) {
        $j = Get-Content $Prog -Raw -Encoding UTF8 | ConvertFrom-Json
        $eta = if ($j.eta_min) { "$([math]::Round($j.eta_min,0)) 分钟" } else { '计算中' }
        $rate = if ($j.exp_per_hour) { "$($j.exp_per_hour) /小时" } else { '计算中' }
        "等级:   Lv$($j.grade)  exp $($j.exp)/$($j.next) ($($j.pct)%)"
        "地图:   $($j.scene) $($j.scene_note)"
        "速率:   $rate   到下一级: $eta"
        "战绩:   击杀 $($j.kills)  死亡 $($j.deaths)  累计运行 $($j.runtime_min) 分钟"
        "更新:   $([DateTimeOffset]::FromUnixTimeSeconds([int64]$j.ts).LocalDateTime.ToString('MM-dd HH:mm:ss'))"
    }
    $ts = Join-Path $Out 'auto_level_tried.json'
    if (Test-Path $ts) {
        $t = Get-Content $ts -Raw -Encoding UTF8 | ConvertFrom-Json
        $t.PSObject.Properties | ForEach-Object {
            "试水失败: 图 $($_.Name) 需 Lv$($_.Value.need)（Lv$($_.Value.grade) 死 $($_.Value.deaths) 次）"
        }
    }
}

switch ($Action) {
    'start' {
        $p = Get-Runner
        if ($p) { "已有实例 PID $($p.Id) 在跑；先 .\tools\farm.ps1 stop"; exit 1 }
        if (Test-Path $StopFile) { Remove-Item $StopFile -Force }
        if (Test-Path $Lock) { Remove-Item $Lock -Force }
        New-Item -ItemType Directory -Force -Path $Out | Out-Null
        $stamp = Get-Date -Format 'MMdd_HHmm'
        $outFile = Join-Path $Out "auto_$stamp.out"
        $errFile = Join-Path $Out "auto_$stamp.err"
        $pargs = @('-u', 'tools\_auto_level.py', '--target', "$Target", '--scene', "$Scene", '--max-hours', "$Hours")
        $np = Start-Process -FilePath $Py -ArgumentList $pargs -WorkingDirectory $Root `
            -RedirectStandardOutput $outFile -RedirectStandardError $errFile `
            -WindowStyle Hidden -PassThru
        "已启动 PID $($np.Id)  target=Lv$Target scene=$Scene max=$Hours h"
        "日志: $outFile"
        "用 .\tools\farm.ps1 status 看进度"
    }
    'stop' {
        $p = Get-Runner
        if (-not $p) { "没有在跑的实例"; if (Test-Path $Lock) { Remove-Item $Lock -Force }; exit 0 }
        if (-not $Force) {
            New-Item -ItemType File -Force -Path $StopFile | Out-Null
            "已下软停指令：当前段结束后退出（最多约 10 分钟）。要立刻停用 -Force"
            exit 0
        }
        $kids = Get-CimInstance Win32_Process -Filter "ParentProcessId=$($p.Id)" |
            Where-Object { $_.Name -like 'python*' }
        foreach ($k in $kids) { Stop-Process -Id $k.ProcessId -Force -ErrorAction SilentlyContinue }
        Stop-Process -Id $p.Id -Force -ErrorAction SilentlyContinue
        Start-Sleep -Seconds 2
        Remove-Item $Lock -Force -ErrorAction SilentlyContinue
        Remove-Item $StopFile -Force -ErrorAction SilentlyContinue
        "已强制停止 PID $($p.Id)（含 $($kids.Count) 个子进程）"
    }
    'status' { Show-Status }
    'tail' {
        if (Test-Path $Log) { Get-Content $Log -Tail 20 -Encoding UTF8 } else { '暂无日志' }
    }
}
