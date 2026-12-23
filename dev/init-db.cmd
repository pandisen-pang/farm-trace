@echo off
chcp 65001 >nul
setlocal
set "BASE=C:\MySQL\mysql-8.0.15-winx64"
set "HERE=%~dp0"
set "ROOT=%HERE%.."
set "MYSQL=%BASE%\bin\mysql.exe"

echo [1/3] create database / accounts (root password: Root@2026)
"%MYSQL%" --host=127.0.0.1 --port=3307 --user=root --password=Root@2026 --default-character-set=utf8mb4 -e "CREATE DATABASE IF NOT EXISTS farm_trace DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci; CREATE USER IF NOT EXISTS 'farm'@'%%' IDENTIFIED WITH mysql_native_password BY 'Farm@2026'; GRANT ALL PRIVILEGES ON farm_trace.* TO 'farm'@'%%'; FLUSH PRIVILEGES;"
if %errorlevel% neq 0 (
  echo [ERROR] cannot login as root. If root has no password yet, run:
  echo         "%MYSQL%" --host=127.0.0.1 --port=3307 --user=root --skip-password
  exit /b 1
)

echo [2/3] import schema.sql
"%MYSQL%" --host=127.0.0.1 --port=3307 --user=root --password=Root@2026 --default-character-set=utf8mb4 -e "source %ROOT%/sql/schema.sql"
if %errorlevel% neq 0 exit /b 1

echo [3/3] import data.sql
"%MYSQL%" --host=127.0.0.1 --port=3307 --user=root --password=Root@2026 --default-character-set=utf8mb4 -e "source %ROOT%/sql/data.sql"
if %errorlevel% neq 0 exit /b 1

echo [OK] database farm_trace initialized (27 tables + demo data)
