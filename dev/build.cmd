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

rem Resolve mvn.cmd to an absolute path first.
rem NOTE: do NOT use `call "mvn" ...` -- cmd treats the quoted name as a file name and fails silently.
set "MVN="
for /f "delims=" %%i in ('where mvn.cmd 2^>nul') do if not defined MVN set "MVN=%%i"
if not defined MVN if exist "C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2024.2.4\plugins\maven\lib\maven3\bin\mvn.cmd" (
  set "MVN=C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2024.2.4\plugins\maven\lib\maven3\bin\mvn.cmd"
)
if not defined MVN (
  echo [ERROR] Maven not found. Install Maven 3.9+ or open the project in IntelliJ IDEA and use its bundled Maven.
  exit /b 1
)

echo [build] using JAVA_HOME=%JAVA_HOME%
echo [build] using %MVN%
call "%MVN%" -B -f "%ROOT%\pom.xml" -s "%HERE%\settings.xml" -DskipTests package
if errorlevel 1 (
  echo [ERROR] build failed
  exit /b 1
)
echo [OK] build finished, jars are under each module's target folder
