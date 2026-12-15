$env:PYTHONIOENCODING='utf-8'
for ($i=0; $i -lt 12; $i++) {
  Write-Output "=== run $i $(Get-Date -Format HH:mm:ss) ==="
  & D:\dev\evn\python\python.exe tools/_farm_v6.py 3000 1008 22
  Start-Sleep -Seconds 4
}
