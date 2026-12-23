# farm-trace JMeter self test
# Usage: powershell -NoProfile -ExecutionPolicy Bypass -File dev\jmeter-test.ps1
# Starts DB + 6 services, runs 3 scenarios (gateway cold / gateway warm / direct warm),
# prints P95 / TPS / error rate for each, then stops everything.
$ErrorActionPreference = 'Continue'
$proj  = Split-Path $PSScriptRoot -Parent
$ws    = Split-Path $proj -Parent
$myB   = 'C:\MySQL\mysql-8.0.15-winx64\bin'
$java  = 'C:\Users\20763\.jdks\openjdk-23.0.1\bin\java.exe'
$jmDir = Join-Path $ws 'tools\apache-jmeter-5.6.3'
$jmx   = Join-Path $proj 'jmeter\farm-trace-load-test.jmx'
$logD  = Join-Path $PSScriptRoot 'jmeter-logs'
Remove-Item $logD -Recurse -Force -EA SilentlyContinue
New-Item -ItemType Directory -Force $logD | Out-Null

function Wait-Port([int]$port, [int]$seconds) {
    $deadline = (Get-Date).AddSeconds($seconds)
    while ((Get-Date) -lt $deadline) {
        $c = New-Object System.Net.Sockets.TcpClient
        try { if ($c.ConnectAsync('127.0.0.1', $port).Wait(400) -and $c.Connected) { return $true } }
        catch { } finally { $c.Close() }
        Start-Sleep -Milliseconds 700
    }
    return $false
}

function Get-Stats([string]$file, [string]$label) {
    $rows = Import-Csv $file
    if (-not $rows) { Write-Host ("{0}: no samples" -f $label); return }
    $times = @($rows | ForEach-Object { [double]$_.elapsed }) | Sort-Object
    $n = $times.Count
    $avg = [math]::Round((($times | Measure-Object -Average).Average), 1)
    $p95 = [math]::Round($times[[math]::Min($n - 1, [int]([math]::Ceiling($n * 0.95) - 1))], 1)
    $max = [math]::Round($times[$n - 1], 1)
    $err = @($rows | Where-Object { $_.success -ne 'true' }).Count
    $ts = @($rows | ForEach-Object { [double]$_.timeStamp })
    $dur = [math]::Round((($ts | Measure-Object -Maximum).Maximum - ($ts | Measure-Object -Minimum).Minimum) / 1000, 1)
    $tps = if ($dur -gt 0) { [math]::Round($n / $dur, 1) } else { 0 }
    $errRate = [math]::Round($err * 100.0 / $n, 2)
    Write-Host ("{0,-22} samples={1,5}  avg={2,7}ms  P95={3,7}ms  max={4,7}ms  TPS={5,6}  errors={6} ({7}%)" -f $label, $n, $avg, $p95, $max, $tps, $err, $errRate)
}

$procs = @()
$svcProc = @{}

# ---------- MySQL ----------
$my = Start-Process -FilePath "$myB\mysqld.exe" -ArgumentList "--defaults-file=$proj\dev\mysql\my.ini" -PassThru -WindowStyle Hidden
$procs += $my
if (-not (Wait-Port 3307 40)) { "FAIL: mysql not up"; exit 1 }
"OK  mysql 3307 up"

# ---------- schema + data ----------
$myArgs = @("--host=127.0.0.1", "--port=3307", "--user=root", "--password=Root@2026", "--default-character-set=utf8mb4")
& "$myB\mysql.exe" @myArgs "-e", "source $($proj -replace '\\','/')/sql/schema.sql" 2>&1 | Out-Null
if ($LASTEXITCODE -ne 0) { "FAIL: schema import"; exit 1 }
& "$myB\mysql.exe" @myArgs "-e", "source $($proj -replace '\\','/')/sql/data.sql" 2>&1 | Out-Null
if ($LASTEXITCODE -ne 0) { "FAIL: data import"; exit 1 }
$codes = & "$myB\mysql.exe" @myArgs "-N" "-B" "-e" "select count(*) from farm_trace.t_trace_code"
"OK  database ready, trace codes = $codes"

# ---------- services ----------
$svc = @(
    @{ n = 'eureka';      j = 'farm-eureka\target\farm-eureka-1.0.0.jar' },
    @{ n = 'gateway';     j = 'farm-gateway\target\farm-gateway-1.0.0.jar' },
    @{ n = 'auth';        j = 'farm-auth-service\target\farm-auth-service-1.0.0.jar' },
    @{ n = 'production';  j = 'farm-production-service\target\farm-production-service-1.0.0.jar' },
    @{ n = 'circulation'; j = 'farm-circulation-service\target\farm-circulation-service-1.0.0.jar' },
    @{ n = 'trace';       j = 'farm-trace-service\target\farm-trace-service-1.0.0.jar' }
)
foreach ($s in $svc) {
    $jar = Join-Path $proj $s.j
    $p = Start-Process -FilePath $java -ArgumentList '-Xmx384m', '-jar', $jar `
        -RedirectStandardOutput (Join-Path $logD ($s.n + '.out.log')) `
        -RedirectStandardError  (Join-Path $logD ($s.n + '.err.log')) `
        -PassThru -WindowStyle Hidden
    $procs += $p
    $svcProc[$s.n] = $p
    Start-Sleep -Milliseconds 400
}
if (-not (Wait-Port 8761 60)) { "FAIL: eureka not up" }
if (-not (Wait-Port 8080 90)) { "FAIL: gateway not up" }
Start-Sleep -Seconds 12
"OK  services up"

# 等网关真正能返回 200 再开始（用不在测试集里的 FT2026000001，避免提前预热 100 个测试码）
$ready = $false
for ($i = 0; $i -lt 30 -and -not $ready; $i++) {
    try {
        $r = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/trace/FT2026000001' -TimeoutSec 15
        if ($r.code -eq 200) { $ready = $true }
    } catch { Start-Sleep -Seconds 3 }
}
if (-not $ready) { "FAIL: gateway not ready in time"; exit 1 }
"OK  gateway ready (all services registered)"

# ---------- scenarios ----------
Push-Location (Join-Path $proj 'jmeter')
$common = @(
    ('-Djava.io.tmpdir=' + $logD),
    '-jar', (Join-Path $jmDir 'bin\ApacheJMeter.jar'),
    '-n', '-t', $jmx,
    '-Jthreads=50', '-Jramp=2', '-Jduration=20'
)

$jtl1 = Join-Path $logD 'scenario1-gateway-cold.jtl'
& $java @common '-Jport=8080' '-l' $jtl1 '-j' (Join-Path $logD 'jmeter1.log') 2>&1 | Out-Null
Get-Stats $jtl1 'gateway-cold'

$jtl2 = Join-Path $logD 'scenario2-gateway-warm.jtl'
& $java @common '-Jport=8080' '-l' $jtl2 '-j' (Join-Path $logD 'jmeter2.log') 2>&1 | Out-Null
Get-Stats $jtl2 'gateway-warm'

$jtl3 = Join-Path $logD 'scenario3-direct-warm.jtl'
& $java @common '-Jport=8084' '-l' $jtl3 '-j' (Join-Path $logD 'jmeter3.log') 2>&1 | Out-Null
Get-Stats $jtl3 'direct-8084-warm'
Pop-Location

# ---------- cleanup ----------
foreach ($p in $procs) { try { if (-not $p.HasExited) { Stop-Process -Id $p.Id -Force } } catch { } }
Get-Process java, mysqld -EA SilentlyContinue | Where-Object { $_.StartTime -gt (Get-Date).AddMinutes(-8) } | ForEach-Object { Stop-Process -Id $_.Id -Force -ErrorAction SilentlyContinue }
"OK  cleaned up, logs in dev\jmeter-logs"
