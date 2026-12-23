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

start "farm-trace-mysql" /min "%BASE%\bin\mysqld.exe" --defaults-file="%INI%" --console
echo [OK] MySQL(3307) starting, log: %HERE%mysql\log\error.log
