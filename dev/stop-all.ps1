$ErrorActionPreference = 'SilentlyContinue'
$names = 'farm-eureka', 'farm-gateway', 'farm-auth-service', 'farm-production-service', 'farm-circulation-service', 'farm-trace-service'
$killed = 0
Get-CimInstance Win32_Process -Filter "Name='java.exe'" | ForEach-Object {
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
Write-Host "[OK] stopped $killed java process(es)"
