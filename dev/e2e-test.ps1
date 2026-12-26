# farm-trace end-to-end self test
# Usage: powershell -NoProfile -ExecutionPolicy Bypass -File dev\e2e-test.ps1
# Starts an isolated MySQL(3307), imports schema+data, launches all 6 services,
# verifies login / 401 / trace chain / demo page, then shuts everything down.
$ErrorActionPreference = 'Continue'
$proj  = Split-Path $PSScriptRoot -Parent
$myB   = 'C:\MySQL\mysql-8.0.15-winx64\bin'
$java  = 'C:\Users\20763\.jdks\openjdk-23.0.1\bin\java.exe'
$logD  = Join-Path $PSScriptRoot 'e2e-logs'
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

$procs = @()

# ---------- 1. isolated MySQL ----------
$my = Start-Process -FilePath "$myB\mysqld.exe" -ArgumentList "--defaults-file=$proj\dev\mysql\my.ini" -PassThru -WindowStyle Hidden
$procs += $my
if (-not (Wait-Port 3307 40)) { "FAIL: mysql 3307 not up"; exit 1 }
"OK  mysql 3307 up (pid $($my.Id))"

# ---------- 2. bootstrap accounts + schema + seed ----------
$myArgs = @("--host=127.0.0.1", "--port=3307", "--user=root", "--password=Root@2026", "--default-character-set=utf8mb4")
& "$myB\mysql.exe" @myArgs "-e", "select 1" 2>&1 | Out-Null
if ($LASTEXITCODE -ne 0) {
    "..  root has no password yet, bootstrapping accounts"
    $boot = @"
ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'Root@2026';
CREATE DATABASE IF NOT EXISTS farm_trace DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE USER IF NOT EXISTS 'farm'@'%' IDENTIFIED WITH mysql_native_password BY 'Farm@2026';
GRANT ALL PRIVILEGES ON farm_trace.* TO 'farm'@'%';
FLUSH PRIVILEGES;
"@
    $tmp = Join-Path $logD 'bootstrap.sql'
    [System.IO.File]::WriteAllText($tmp, $boot, (New-Object System.Text.UTF8Encoding($false)))
    & "$myB\mysql.exe" "--host=127.0.0.1" "--port=3307" "--user=root" "--skip-password" "--default-character-set=utf8mb4" "-e" "source $($tmp -replace '\\','/')" 2>&1 | Out-Null
}
& "$myB\mysql.exe" @myArgs "-e", "select current_user()" 2>&1 | Out-Null
if ($LASTEXITCODE -ne 0) { "FAIL: cannot login as root"; exit 1 }
"OK  mysql accounts ready"

$schema = (Join-Path $proj 'sql\schema.sql') -replace '\\','/'
$data   = (Join-Path $proj 'sql\data.sql')   -replace '\\','/'
& "$myB\mysql.exe" @myArgs "-e", "source $schema" 2>&1 | Out-Null
if ($LASTEXITCODE -ne 0) { "FAIL: schema import"; exit 1 }
& "$myB\mysql.exe" @myArgs "-e", "source $data" 2>&1 | Out-Null
if ($LASTEXITCODE -ne 0) { "FAIL: data import"; exit 1 }
$cnt = & "$myB\mysql.exe" "--host=127.0.0.1" "--port=3307" "--user=farm" "--password=Farm@2026" "-N" "-B" "-e", "select count(*) from information_schema.tables where table_schema='farm_trace'" 2>$null
"OK  database ready, table count = $cnt"

# ---------- 3. start services ----------
$svc = @(
    @{ n = 'eureka';      j = 'farm-eureka\target\farm-eureka-1.0.0.jar' },
    @{ n = 'gateway';     j = 'farm-gateway\target\farm-gateway-1.0.0.jar' },
    @{ n = 'auth';        j = 'farm-auth-service\target\farm-auth-service-1.0.0.jar' },
    @{ n = 'production';  j = 'farm-production-service\target\farm-production-service-1.0.0.jar' },
    @{ n = 'circulation'; j = 'farm-circulation-service\target\farm-circulation-service-1.0.0.jar' },
    @{ n = 'trace';       j = 'farm-trace-service\target\farm-trace-service-1.0.0.jar' }
)
$start = @{}
$svcProc = @{}
foreach ($s in $svc) {
    $jar = Join-Path $proj $s.j
    $p = Start-Process -FilePath $java -ArgumentList '-Xmx384m', '-jar', $jar `
        -RedirectStandardOutput (Join-Path $logD ($s.n + '.out.log')) `
        -RedirectStandardError  (Join-Path $logD ($s.n + '.err.log')) `
        -PassThru -WindowStyle Hidden
    $procs += $p
    $svcProc[$s.n] = $p
    $start[$s.n] = (Get-Date)
    Start-Sleep -Milliseconds 400
}
"OK  6 services launched"

if (-not (Wait-Port 8761 60)) { "FAIL: eureka not up"; }
else { "OK  eureka 8761 up after $([int]((Get-Date) - $start['eureka']).TotalSeconds)s" }
if (-not (Wait-Port 8080 90)) { "FAIL: gateway not up"; }
else { "OK  gateway 8080 up after $([int]((Get-Date) - $start['gateway']).TotalSeconds)s" }

# wait for all instances to register in eureka
$registered = 0
for ($i = 0; $i -lt 60; $i++) {
    Start-Sleep -Seconds 2
    try {
        $apps = Invoke-RestMethod -Uri 'http://127.0.0.1:8761/eureka/apps' -Headers @{ Accept = 'application/json' } -TimeoutSec 5
        $registered = ($apps.applications.application | Measure-Object).Count
        if ($registered -ge 5) { break }
    } catch { }
}
"OK  eureka registered services = $registered"

# ---------- 4. business verification ----------
$loginBody = '{"username":"admin","password":"123456"}'
$login = $null
$token = $null
for ($i = 0; $i -lt 20 -and -not $login; $i++) {
    try {
        $login = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/auth/login' -Method Post -ContentType 'application/json' -Body $loginBody -TimeoutSec 20
    } catch {
        Start-Sleep -Seconds 3
    }
}
if ($login) {
    "OK  login code=$($login.code) user=$($login.data.username) role=$($login.data.roleCode) token.length=$($login.data.token.Length)"
    $token = $login.data.token
} else { "FAIL login: gateway still unavailable after retries" }

# protected API with token
if ($token) {
    try {
        $h = @{ Authorization = "Bearer $token" }
        $b = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/batch/1/detail' -Headers $h -TimeoutSec 20
        "OK  protected api /api/batch/1/detail code=$($b.code) batchNo=$($b.data.batch.batchNo)"
    } catch { "FAIL protected api: $($_.Exception.Message)" }
}

# no token -> 401
try {
    Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/batch/1/detail' -TimeoutSec 10 | Out-Null
    "WARN unauthorized request was NOT rejected"
} catch {
    "OK  unauthorized request rejected: $($_.Exception.Response.StatusCode.value__)"
}

# self-register (public) + login with the new account + cleanup
try {
    $uname = 'e2e_reg_' + (Get-Random -Minimum 10000 -Maximum 99999)
    $rb = '{"username":"' + $uname + '","password":"123456","realName":"注册测试","phone":"13900000000"}'
    $reg = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/auth/register' -Method Post -ContentType 'application/json' -Body $rb -TimeoutSec 15
    "OK  register code=$($reg.code) id=$($reg.data.id) user=$($reg.data.username) role=$($reg.data.roleCode)"
    $lb2 = '{"username":"' + $uname + '","password":"123456"}'
    $l3 = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/auth/login' -Method Post -ContentType 'application/json' -Body $lb2 -TimeoutSec 20
    "OK  new user login code=$($l3.code) role=$($l3.data.roleCode)"
    $farmerToken = $l3.data.token
    if ($token -and $reg.data.id) {
        Invoke-RestMethod -Uri "http://127.0.0.1:8080/api/auth/users/$($reg.data.id)" -Method Delete -Headers @{ Authorization = "Bearer $token" } -TimeoutSec 15 | Out-Null
    }
} catch { "FAIL register: $($_.Exception.Message)" }

# trace query (public)
$t = $null
for ($i = 0; $i -lt 20 -and -not $t; $i++) {
    try {
        $r0 = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/trace/FT2026000001' -TimeoutSec 30
        if ($r0.code -eq 200 -and $r0.data -and $r0.data.product -and $r0.data.inspections -and $r0.data.inspections.Count -gt 0) { $t = $r0 }
    } catch { }
    if (-not $t) { Start-Sleep -Seconds 3 }
}
try {
    if (-not $t) { throw "gateway unavailable after retries" }
    "OK  trace query code=$($t.code)"
    "    product   = $($t.data.product.productName)"
    "    batch     = $($t.data.batch.batchNo)"
    "    base      = $($t.data.base.baseName)"
    "    farmer    = $($t.data.farmer.farmerName)"
    "    records   = $($t.data.records.Count)"
    "    inspection= $($t.data.inspections[0].result)"
    "    process   = $($t.data.processes[0].processNo)"
    "    logistics = $($t.data.logistics[0].logisticsNo)"
    "    nodes     = $($t.data.nodes.Count)"
    "    events    = $($t.data.events.Count)"
    "    scanCount = $($t.data.scanCount)"
} catch { "FAIL trace query: $($_.Exception.Message)" }

# second query should increment the count (atomic UPDATE ... scan_count + 1)
try {
    $t2 = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/trace/FT2026000001' -TimeoutSec 30
    $c1 = [int]$t.data.scanCount; $c2 = [int]$t2.data.scanCount
    if ($c2 -eq ($c1 + 1)) { "OK  count incremented: $c1 -> $c2" } else { "WARN count not incremented: $c1 -> $c2" }
} catch { "FAIL second query: $($_.Exception.Message)" }

# unknown trace code -> HTTP 200 + business code 404 (global exception handler)
try {
    $bad = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/trace/NOT_EXIST_CODE' -TimeoutSec 15
    "OK  unknown code -> business code=$($bad.code) msg=$($bad.msg)"
} catch { "FAIL unknown code: $($_.Exception.Message)" }

# trace admin APIs must require login (regression: whitelist used to let /api/trace/** through)
foreach ($u in @('http://127.0.0.1:8080/api/trace/stats', 'http://127.0.0.1:8080/api/trace/list')) {
    try {
        Invoke-RestMethod -Uri $u -TimeoutSec 10 | Out-Null
        "WARN $u was public"
    } catch { "OK  protected trace api $u -> $($_.Exception.Response.StatusCode.value__)" }
}
try {
    Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/trace/generate?batchId=1' -Method Post -TimeoutSec 10 | Out-Null
    "WARN trace generate was public"
} catch { "OK  trace generate without token -> $($_.Exception.Response.StatusCode.value__)" }

# demo page
try {
    $page = Invoke-WebRequest -Uri 'http://127.0.0.1:8080/' -UseBasicParsing -TimeoutSec 15
    "OK  demo page http=$($page.StatusCode) bytes=$($page.RawContentLength)"
    # PS 5.1 decodes body as Latin-1 by default; read raw bytes and decode UTF-8
    $html = [System.Text.Encoding]::UTF8.GetString($page.RawContentStream.ToArray())
    $hasLogin = $html -match '\u767B\u5F55'
    $hasReg = $html -match '\u6CE8\u518C'
    $hasQr = $html -match '\u626B\u7801|\u4E8C\u7EF4\u7801|/api/trace/qr/'
    "OK  consumer ui: login-button=$hasLogin register-button=$hasReg qr-or-scan-text=$hasQr"
} catch { "FAIL demo page: $($_.Exception.Message)" }

# admin page (Vue build)
try {
    $adm = Invoke-WebRequest -Uri 'http://127.0.0.1:8080/admin/index.html' -UseBasicParsing -TimeoutSec 15
    "OK  admin page http=$($adm.StatusCode) bytes=$($adm.RawContentLength)"
} catch { "FAIL admin page: $($_.Exception.Message)" }

# dict + recall (new tables, need token)
if ($token) {
    $h = @{ Authorization = "Bearer $token" }
    try {
        $d = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/dict/type/record_type' -Headers $h -TimeoutSec 15
        "OK  dict api code=$($d.code) record_type items=$($d.data.Count)"
    } catch { "FAIL dict api: $($_.Exception.Message)" }
    try {
        $r = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/recall/list' -Headers $h -TimeoutSec 15
        "OK  recall api code=$($r.code) items=$($r.data.Count)"
    } catch { "FAIL recall api: $($_.Exception.Message)" }

    # dashboard stats
    try {
        $st = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/trace/stats' -Headers $h -TimeoutSec 15
        "OK  stats code=$($st.code) traceCodes=$($st.data.traceCodeCount) batches=$($st.data.batchCount) scanTotal=$($st.data.scanTotal)"
    } catch { "FAIL stats: $($_.Exception.Message)" }

    # user create + delete
    try {
        $ub = '{"username":"e2e_user","password":"123456","realName":"E2E","phone":"13900000000","roleCode":"FARMER","status":1}'
        $cu = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/auth/users' -Method Post -ContentType 'application/json' -Body $ub -Headers $h -TimeoutSec 15
        "OK  user create code=$($cu.code) id=$($cu.data.id)"
        if ($cu.data.id) {
            Invoke-RestMethod -Uri "http://127.0.0.1:8080/api/auth/users/$($cu.data.id)" -Method Delete -Headers $h -TimeoutSec 15 | Out-Null
        }
    } catch { "FAIL user create: $($_.Exception.Message)" }

    # upload a tiny png and fetch it back through the gateway
    try {
        $png = Join-Path $logD 'sample.png'
        [System.IO.File]::WriteAllBytes($png, [Convert]::FromBase64String('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg=='))
        $raw = & curl.exe -s -X POST -H "Authorization: Bearer $token" -F "file=@$png" -F "batchId=1" "http://127.0.0.1:8080/api/inspection/upload"
        $up = $raw | ConvertFrom-Json
        if ($up.code -eq 200) {
            $f = Invoke-WebRequest -Uri ("http://127.0.0.1:8080" + $up.data.url) -UseBasicParsing -TimeoutSec 15
            "OK  upload url=$($up.data.url) file-http=$($f.StatusCode) bytes=$($f.RawContentLength)"
        } else { "FAIL upload: $raw" }
    } catch { "FAIL upload: $($_.Exception.Message)" }
}

# role check: ENTERPRISE user must NOT access user management (403 from gateway)
try {
    $lb = '{"username":"lvyuan","password":"123456"}'
    $l2 = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/auth/login' -Method Post -ContentType 'application/json' -Body $lb -TimeoutSec 20
    try {
        Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/auth/users' -Headers @{ Authorization = "Bearer $($l2.data.token)" } -TimeoutSec 15 | Out-Null
        "WARN role check: enterprise user could read /api/auth/users"
    } catch {
        "OK  role check: enterprise -> $($_.Exception.Response.StatusCode.value__)"
    }
} catch { "FAIL role check login: $($_.Exception.Message)" }

# role-based write rules: ENTERPRISE may write farming records, FARMER may not write batches
$entToken = $null
try { $entToken = $l2.data.token } catch { }
if ($entToken) {
    try {
        $fb = '{"batchId":1,"recordType":"e2e_role","operationDate":"2026-12-01T09:00:00","operator":"e2e","content":"role test"}'
        $fr = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/farming' -Method Post -ContentType 'application/json' -Body $fb -Headers @{ Authorization = "Bearer $entToken" } -TimeoutSec 15
        "OK  enterprise write farming code=$($fr.code) id=$($fr.data.id)"
        if ($fr.data.id) {
            Invoke-RestMethod -Uri "http://127.0.0.1:8080/api/farming/$($fr.data.id)" -Method Delete -Headers @{ Authorization = "Bearer $entToken" } -TimeoutSec 15 | Out-Null
        }
    } catch { "FAIL enterprise write farming: $($_.Exception.Message)" }
}
if ($farmerToken) {
    try {
        Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/batch' -Method Post -ContentType 'application/json' -Body '{"batchNo":"E2E_FARMER"}' -Headers @{ Authorization = "Bearer $farmerToken" } -TimeoutSec 10 | Out-Null
        "WARN role check: farmer could write /api/batch"
    } catch {
        "OK  role check: farmer write batch -> $($_.Exception.Response.StatusCode.value__)"
    }
    try {
        $fb2 = '{"batchId":1,"recordType":"e2e_farmer","operationDate":"2026-12-01T09:00:00","operator":"e2e","content":"farmer write"}'
        $fr2 = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/farming' -Method Post -ContentType 'application/json' -Body $fb2 -Headers @{ Authorization = "Bearer $farmerToken" } -TimeoutSec 15
        "OK  farmer write farming code=$($fr2.code)"
        if ($fr2.data.id) {
            Invoke-RestMethod -Uri "http://127.0.0.1:8080/api/farming/$($fr2.data.id)" -Method Delete -Headers @{ Authorization = "Bearer $farmerToken" } -TimeoutSec 15 | Out-Null
        }
    } catch { "FAIL farmer write farming: $($_.Exception.Message)" }
} else { "WARN no farmer token for role write checks" }
# degradation: stop production service, query an uncached code -> expect 200 + productionError
try {
    $prodProc = $svcProc['production']
    Stop-Process -Id $prodProc.Id -Force -ErrorAction Stop
    Start-Sleep -Seconds 4
    $deg = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/trace/FT2026000002' -TimeoutSec 40
    if ($deg.data.productionError) {
        "OK  degradation: http 200, productionError captured, product=$($deg.data.product)"
    } else {
        "WARN degradation: no productionError field returned"
    }
} catch { "FAIL degradation: $($_.Exception.Message)" }

# restart production, then query the same code again.
# if the degraded result had been cached, it would still return productionError here.
try {
    $prodJar = Join-Path $proj 'farm-production-service\target\farm-production-service-1.0.0.jar'
    $p2 = Start-Process -FilePath $java -ArgumentList '-Xmx384m', '-jar', $prodJar `
        -RedirectStandardOutput (Join-Path $logD 'production2.out.log') `
        -RedirectStandardError  (Join-Path $logD 'production2.err.log') `
        -PassThru -WindowStyle Hidden
    $procs += $p2
    $recovered = $null
    for ($i = 0; $i -lt 12 -and -not $recovered; $i++) {
        Start-Sleep -Seconds 4
        try {
            $d2 = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/trace/FT2026000002' -TimeoutSec 30
            if ($d2.data -and -not $d2.data.productionError -and $d2.data.product) { $recovered = $d2 }
        } catch { }
    }
    if ($recovered) {
        "OK  cache fix: recovered after restart, product=$($recovered.data.product.productName)"
    } else {
        "WARN cache fix: still degraded after production restart"
    }
} catch { "FAIL recovery check: $($_.Exception.Message)" }

# ---------- 5. cleanup ----------
foreach ($p in $procs) { try { if (-not $p.HasExited) { Stop-Process -Id $p.Id -Force } } catch { } }
Get-Process java, javaw, mysqld -EA SilentlyContinue | Where-Object { $_.StartTime -gt (Get-Date).AddMinutes(-6) } | ForEach-Object { Stop-Process -Id $_.Id -Force -ErrorAction SilentlyContinue }
"OK  cleaned up"
