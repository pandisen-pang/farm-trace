@echo off
chcp 65001 >nul
setlocal
set "HERE=%~dp0"
set "ROOT=%HERE%.."
set "JAVA=java"
set "OPTS=-Xmx384m"

if not exist "%ROOT%\farm-eureka\target\farm-eureka-1.0.0.jar" (
  echo [ERROR] jars not found. Run build first:
  echo         dev\build.cmd
  exit /b 1
)

rem guard: avoid starting a second copy if services are already running
netstat -ano | findstr ":8761 " | findstr LISTENING >nul
if %errorlevel%==0 (
  echo [ERROR] port 8761 is already listening. Services may already be running.
  echo         Run dev\stop-all.cmd first, then retry.
  exit /b 1
)
netstat -ano | findstr ":8080 " | findstr LISTENING >nul
if %errorlevel%==0 (
  echo [ERROR] port 8080 is already listening. Another process is using the gateway port.
  echo         Run dev\stop-all.cmd or free the port, then retry.
  exit /b 1
)
echo [1/6] eureka-server   :8761
start "farm-eureka" /min %JAVA% %OPTS% -jar "%ROOT%\farm-eureka\target\farm-eureka-1.0.0.jar"
ping -n 19 127.0.0.1 >nul

echo [2/6] gateway         :8080
start "farm-gateway" /min %JAVA% %OPTS% -jar "%ROOT%\farm-gateway\target\farm-gateway-1.0.0.jar"
ping -n 7 127.0.0.1 >nul

echo [3/6] auth-service    :8081
start "farm-auth" /min %JAVA% %OPTS% -jar "%ROOT%\farm-auth-service\target\farm-auth-service-1.0.0.jar"
ping -n 5 127.0.0.1 >nul

echo [4/6] production      :8082
start "farm-production" /min %JAVA% %OPTS% -jar "%ROOT%\farm-production-service\target\farm-production-service-1.0.0.jar"
ping -n 5 127.0.0.1 >nul

echo [5/6] circulation     :8083
start "farm-circulation" /min %JAVA% %OPTS% -jar "%ROOT%\farm-circulation-service\target\farm-circulation-service-1.0.0.jar"
ping -n 5 127.0.0.1 >nul

echo [6/6] trace-service   :8084
start "farm-trace" /min %JAVA% %OPTS% -jar "%ROOT%\farm-trace-service\target\farm-trace-service-1.0.0.jar"
ping -n 9 127.0.0.1 >nul

echo.
echo [OK] all services launched. Check them at:
echo      eureka : http://localhost:8761
echo      demo   : http://localhost:8080
