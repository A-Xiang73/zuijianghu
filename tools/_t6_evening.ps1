# T6 晚间滚动补采：每次只扫"尚未采集"的前 110 个，命中自动进池并剔除。
# 用法： powershell -ExecutionPolicy Bypass -File tools\_t6_evening.ps1 -Rounds 4
param(
    [int]$Rounds = 4,
    [int]$Limit = 110,
    [int]$GapSec = 85
)

$ErrorActionPreference = "Stop"
Set-Location (Split-Path $PSScriptRoot -Parent)
$env:PYTHONIOENCODING = 'utf-8'
$py = 'D:\dev\evn\python\python.exe'

for ($i = 1; $i -le $Rounds; $i++) {
    $stamp = Get-Date -Format 'HHmmss'
    $out = "role_probe_evening_${stamp}_$i.json"
    Write-Host "[$i/$Rounds] sweep -> $out"
    & $py -u tools\_t6_online_sweep.py --limit $Limit --offset 0 --out $out
    if ($i -lt $Rounds) { Start-Sleep -Seconds $GapSec }
}

& $py tools\_build_role_tables.py
& $py tools\_gap_report.py
Write-Host "done: role_profiles.csv / gap_report.md updated"
