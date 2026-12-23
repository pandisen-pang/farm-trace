@echo off
chcp 65001 >nul
setlocal
set "HERE=%~dp0"
set "ROOT=%HERE%.."

if "%JAVA_HOME%"=="" (
  if exist "C:\Users\20763\.jdks\openjdk-23.0.1\bin\java.exe" (
    set "JAVA_HOME=C:\Users\20763\.jdks\openjdk-23.0.1"
  )
)
if "%JAVA_HOME%"=="" (
  echo [ERROR] JAVA_HOME is not set and no JDK was found at the expected path.
  echo         Install a JDK 17+ or set JAVA_HOME manually.
  exit /b 1
)

where mvn >nul 2>nul
if %errorlevel%==0 (
  set "MVN=mvn"
) else if exist "C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2024.2.4\plugins\maven\lib\maven3\bin\mvn.cmd" (
  set "MVN=C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2024.2.4\plugins\maven\lib\maven3\bin\mvn.cmd"
) else (
  echo [ERROR] Maven not found. Install Maven or open the project in IntelliJ IDEA and use its bundled Maven.
  exit /b 1
)

echo [build] using JAVA_HOME=%JAVA_HOME%
echo [build] using %MVN%
call "%MVN%" -B -f "%ROOT%\pom.xml" -s "%HERE%settings.xml" -DskipTests package
if %errorlevel% neq 0 (
  echo [ERROR] build failed
  exit /b 1
)
echo [OK] build finished, jars are under each module's target folder
