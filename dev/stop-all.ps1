$ErrorActionPreference = 'SilentlyContinue'
$names = 'farm-eureka', 'farm-gateway', 'farm-auth-service', 'farm-production-service', 'farm-circulation-service', 'farm-trace-service'
$killed = 0
# services may have been started in the background with javaw.exe (no console window)
Get-CimInstance Win32_Process -Filter "Name='java.exe' OR Name='javaw.exe'" | ForEach-Object {
    $cl = $_.CommandLine
    if ($cl) {
        foreach ($n in $names) {
            if ($cl -like "*$n-1.0.0.jar*") {
                Stop-Process -Id $_.ProcessId -Force
                Write-Host ("[stop] {0} (pid {1})" -f $n, $_.ProcessId)
                $killed++
                break
            }
        }
    }
}
# remove pid files written by start-all.ps1
$logs = Join-Path $PSScriptRoot 'logs'
if (Test-Path $logs) {
    Get-ChildItem $logs -Filter '*.pid' -ErrorAction SilentlyContinue | Remove-Item -Force -ErrorAction SilentlyContinue
}
Write-Host "[OK] stopped $killed java process(es)"
