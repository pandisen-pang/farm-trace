@echo off
chcp 65001 >nul
setlocal
set "MSG=%~1"
if "%MSG%"=="" (
  echo Usage: dev\push.cmd "commit message"
  exit /b 1
)
cd /d "%~dp0.."
git add -A
git commit -m "%MSG%"
if %errorlevel% neq 0 (
  echo [INFO] nothing to commit or commit failed
)
git push
if %errorlevel% neq 0 (
  echo [ERROR] push failed. Check your GitHub login / network.
  exit /b 1
)
echo [OK] pushed to origin
