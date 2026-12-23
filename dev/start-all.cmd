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

echo [1/6] eureka-server   :8761
start "farm-eureka" /min %JAVA% %OPTS% -jar "%ROOT%\farm-eureka\target\farm-eureka-1.0.0.jar"
timeout /t 18 /nobreak >nul

echo [2/6] gateway         :8080
start "farm-gateway" /min %JAVA% %OPTS% -jar "%ROOT%\farm-gateway\target\farm-gateway-1.0.0.jar"
timeout /t 6 /nobreak >nul

echo [3/6] auth-service    :8081
start "farm-auth" /min %JAVA% %OPTS% -jar "%ROOT%\farm-auth-service\target\farm-auth-service-1.0.0.jar"
timeout /t 4 /nobreak >nul

echo [4/6] production      :8082
start "farm-production" /min %JAVA% %OPTS% -jar "%ROOT%\farm-production-service\target\farm-production-service-1.0.0.jar"
timeout /t 4 /nobreak >nul

echo [5/6] circulation     :8083
start "farm-circulation" /min %JAVA% %OPTS% -jar "%ROOT%\farm-circulation-service\target\farm-circulation-service-1.0.0.jar"
timeout /t 4 /nobreak >nul

echo [6/6] trace-service   :8084
start "farm-trace" /min %JAVA% %OPTS% -jar "%ROOT%\farm-trace-service\target\farm-trace-service-1.0.0.jar"
timeout /t 8 /nobreak >nul

echo.
echo [OK] all services launched. Check them at:
echo      eureka : http://localhost:8761
echo      demo   : http://localhost:8080
