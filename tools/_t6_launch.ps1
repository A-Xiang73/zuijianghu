$env:PYTHONIOENCODING = 'utf-8'
$p = Start-Process -FilePath 'D:\dev\evn\python\python.exe' -ArgumentList '-X','utf8','-u','tools\_t6_peak_sweep.py','--limit','120','--batches','3','--start-out','18','--resume-min','14' -WindowStyle Hidden -PassThru -RedirectStandardOutput 'work\out\_t6_peak.out.log' -RedirectStandardError 'work\out\_t6_peak.err.log'
$p.Id | Set-Content 'work\out\_t6_peak.pid'
Write-Output "started $($p.Id)"
