@echo off
chcp 65001 >nul
setlocal
set "BASE=C:\MySQL\mysql-8.0.15-winx64"
set "HERE=%~dp0"
set "INI=%HERE%mysql\my.ini"
set "DATA=%HERE%mysql\data"

if not exist "%BASE%\bin\mysqld.exe" (
  echo [ERROR] mysqld not found: %BASE%\bin\mysqld.exe
  echo         Edit BASE in this script if your MySQL lives elsewhere.
  exit /b 1
)

if not exist "%DATA%\ibdata1" (
  echo [INIT] no data dir found, initializing a fresh instance ...
  "%BASE%\bin\mysqld.exe" --defaults-file="%INI%" --initialize-insecure --console
)

netstat -ano | findstr ":3307 " | findstr LISTENING >nul
if %errorlevel%==0 (
  echo [OK] MySQL already listening on 3307
  exit /b 0
)

rem NOTE: do NOT add --console here. With log-error configured in my.ini,
rem MySQL 8.0.15 exits immediately when --console is also given.
start "farm-trace-mysql" /min "%BASE%\bin\mysqld.exe" --defaults-file="%INI%"

rem wait for the port (up to ~20 seconds)
set /a tries=0
:waitloop
netstat -ano | findstr ":3307 " | findstr LISTENING >nul
if not errorlevel 1 goto ready
set /a tries+=1
if %tries% geq 20 goto failed
ping -n 2 127.0.0.1 >nul
goto waitloop

:ready
echo [OK] MySQL(3307) is ready
exit /b 0

:failed
echo [ERROR] MySQL did not start within 20 seconds.
echo         Check log: %HERE%mysql\log\error.log
exit /b 1
