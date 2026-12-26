@echo off
chcp 65001 >nul
setlocal
set "HERE=%~dp0"
set "ROOT=%HERE%.."
set "BASE=C:\MySQL\mysql-8.0.15-winx64"
set "MYSQL=%BASE%\bin\mysql.exe"

echo ============================================
echo  farm-trace one-click start (IDEA terminal)
echo ============================================

echo.
echo [1/4] starting MySQL on port 3307 ...
call "%HERE%start-db.cmd"
if errorlevel 1 goto fail

echo.
echo [2/4] checking database ...
if exist "%TEMP%\farm_trace_tables.txt" del /q "%TEMP%\farm_trace_tables.txt" >nul 2>nul
"%MYSQL%" --host=127.0.0.1 --port=3307 --user=farm --password=Farm@2026 --default-character-set=utf8mb4 -N -B -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='farm_trace'" > "%TEMP%\farm_trace_tables.txt" 2>nul
if errorlevel 1 goto needinit
set "TBL="
set /p TBL=<"%TEMP%\farm_trace_tables.txt"
if not defined TBL goto needinit
if "%TBL%"=="0" goto needinit
echo [run] database OK (%TBL% tables)
goto afterinit

:needinit
echo [run] database missing or empty, initializing ...
call "%HERE%init-db.cmd"
if errorlevel 1 goto fail

:afterinit
echo.
echo [3/4] checking jars ...
set "MISSING=0"
for %%m in (farm-eureka farm-gateway farm-auth-service farm-production-service farm-circulation-service farm-trace-service) do (
  if not exist "%ROOT%\%%m\target\%%m-1.0.0.jar" set "MISSING=1"
)
if "%MISSING%"=="1" (
  echo [run] jars not built, building ...
  call "%HERE%build.cmd"
  if errorlevel 1 goto fail
) else (
  echo [run] jars OK
)

echo.
echo [4/4] starting 6 services ...
call "%HERE%start-all.cmd"
if errorlevel 1 goto fail

echo.
echo [OK] farm-trace is starting up.
echo      consumer : http://localhost:8080
echo      admin    : http://localhost:8080/admin/  (admin / 123456)
echo      eureka   : http://localhost:8761
echo      logs     : dev\logs\
echo      stop all : dev\stop-all.cmd
exit /b 0

:fail
echo.
echo [FAILED] see the messages above.
exit /b 1
