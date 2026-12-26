# Start all farm-trace services in the background (no console windows).
# javaw.exe has no console, so the taskbar stays clean; logs go to dev\logs\*.log.
$ErrorActionPreference = 'Stop'
$here = $PSScriptRoot
$root = Split-Path -Parent $here
$logs = Join-Path $here 'logs'

New-Item -ItemType Directory -Force -Path $logs | Out-Null

# Prefer javaw.exe (no console window); fall back to java.exe when it is not available.
$java = 'java'
if ($env:JAVA_HOME) {
    $cand = Join-Path $env:JAVA_HOME 'bin\javaw.exe'
    if (Test-Path $cand) { $java = $cand }
}

$services = @(
    @{ Name = 'eureka';      Jar = 'farm-eureka\target\farm-eureka-1.0.0.jar';                          Wait = 18 },
    @{ Name = 'gateway';     Jar = 'farm-gateway\target\farm-gateway-1.0.0.jar';                        Wait = 6 },
    @{ Name = 'auth';        Jar = 'farm-auth-service\target\farm-auth-service-1.0.0.jar';              Wait = 4 },
    @{ Name = 'production';  Jar = 'farm-production-service\target\farm-production-service-1.0.0.jar';  Wait = 4 },
    @{ Name = 'circulation'; Jar = 'farm-circulation-service\target\farm-circulation-service-1.0.0.jar'; Wait = 4 },
    @{ Name = 'trace';       Jar = 'farm-trace-service\target\farm-trace-service-1.0.0.jar';            Wait = 8 }
)

$missing = @()
foreach ($s in $services) {
    $jar = Join-Path $root $s.Jar
    if (-not (Test-Path $jar)) { $missing += $jar }
}
if ($missing.Count -gt 0) {
    Write-Host "[ERROR] jars not found:"
    $missing | ForEach-Object { Write-Host "        $_" }
    Write-Host "        Run dev\build.cmd first."
    exit 1
}

# guard: avoid starting a second copy if services are already running
foreach ($port in 8761, 8080) {
    $c = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
    if ($c) {
        Write-Host "[ERROR] port $port is already listening. Services may already be running."
        Write-Host "        Run dev\stop-all.cmd first, then retry."
        exit 1
    }
}

$i = 0
foreach ($s in $services) {
    $i++
    $jar = Join-Path $root $s.Jar
    $out = Join-Path $logs ($s.Name + '.log')
    $err = Join-Path $logs ($s.Name + '.err.log')
    Write-Host ("[{0}/6] {1}" -f $i, $s.Name)
    $p = Start-Process -FilePath $java -ArgumentList '-Xmx384m', '-jar', $jar -WindowStyle Hidden `
        -RedirectStandardOutput $out -RedirectStandardError $err -PassThru
    Set-Content -Path (Join-Path $logs ($s.Name + '.pid')) -Value $p.Id -Encoding Ascii
    Start-Sleep -Seconds $s.Wait
}

Write-Host ""
Write-Host "[OK] all services launched in the background (no console windows)."
Write-Host "     logs     : $logs"
Write-Host "     eureka   : http://localhost:8761"
Write-Host "     consumer : http://localhost:8080"
Write-Host "     admin    : http://localhost:8080/admin/  (admin / 123456)"
Write-Host "     stop all : dev\stop-all.cmd"
