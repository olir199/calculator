@echo off
setlocal
pushd "%~dp0" || exit /b 1
if not exist "backend\mvnw.cmd" goto :layout
if not exist "frontend\package-lock.json" goto :layout

if defined JAVA_HOME (
    if not exist "%JAVA_HOME%\bin\java.exe" goto :jdk
    if not exist "%JAVA_HOME%\bin\javac.exe" goto :jdk
) else (
    where java.exe >nul 2>&1 || goto :jdk
    where javac.exe >nul 2>&1 || goto :jdk
)
where node.exe >nul 2>&1 || goto :node
where npm.cmd >nul 2>&1 || goto :node

cd frontend || goto :layout
echo Installing frontend dependencies...
call npm.cmd ci
if errorlevel 1 (
    echo Startup stopped: npm ci failed. See the npm output above. 1>&2
    goto :failed
)

echo Starting Spring Boot on port 8080 in the Calculator backend window.
start "Calculator backend" /d "..\backend" "%ComSpec%" /d /k "mvnw.cmd spring-boot:run"
if errorlevel 1 (
    echo Could not open the backend window. 1>&2
    goto :failed
)
echo Starting Vite at http://localhost:5173. Keep both windows open.
call npm.cmd run dev
if errorlevel 1 (
    echo Frontend stopped with an error. See the Vite output above and close the backend window. 1>&2
    goto :failed
)
echo Close the Calculator backend window to stop Spring Boot.
popd
exit /b 0

:layout
echo Cannot find the backend wrapper or frontend project beside start.bat. 1>&2
goto :failed
:jdk
echo Install JDK 17 and set JAVA_HOME to its directory or put java and javac on PATH. 1>&2
goto :failed
:node
echo Install Node.js with npm and open a terminal with both commands on PATH. 1>&2
:failed
popd
exit /b 1
