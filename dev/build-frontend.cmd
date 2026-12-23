@echo off
chcp 65001 >nul
setlocal
set "HERE=%~dp0"
set "FRONT=%HERE%..\frontend"
set "GATE=%HERE%..\farm-gateway\src\main\resources\static\admin"

rem 优先使用工程旁的便携版 Node 20（tools\node-v20.18.0-win-x64），否则用 PATH 里的 npm
if exist "%HERE%..\..\tools\node-v20.18.0-win-x64\npm.cmd" (
  set "PATH=%HERE%..\..\tools\node-v20.18.0-win-x64;%PATH%"
)

where npm >nul 2>nul
if %errorlevel% neq 0 (
  echo [ERROR] npm not found. Install Node.js 20 LTS first.
  exit /b 1
)

cd /d "%FRONT%"
call npm install --no-audit --no-fund
if %errorlevel% neq 0 exit /b 1
call npm run build
if %errorlevel% neq 0 exit /b 1

if not exist "%GATE%" mkdir "%GATE%"
xcopy /E /I /Y "%FRONT%\dist\*" "%GATE%" >nul
echo [OK] frontend built and copied to farm-gateway\src\main\resources\static\admin
echo      rebuild the gateway to serve it at http://localhost:8080/admin/
