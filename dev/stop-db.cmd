@echo off
chcp 65001 >nul
set "BASE=C:\MySQL\mysql-8.0.15-winx64"
"%BASE%\bin\mysqladmin.exe" --host=127.0.0.1 --port=3307 --user=root --password=Root@2026 shutdown
echo [OK] MySQL(3307) stopped
