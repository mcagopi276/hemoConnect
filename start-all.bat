@echo off
setlocal EnableExtensions DisableDelayedExpansion
title HemoConnect - Start All

rem Start this file from any working directory; all project paths are relative to it.
for %%I in ("%~dp0.") do set "PROJECT_ROOT=%%~fI"
set "BACKEND_DIR=%PROJECT_ROOT%\backend"
set "FRONTEND_DIR=%PROJECT_ROOT%\frontend"
set "RUNTIME_DIR=%LOCALAPPDATA%\HemoConnect\launcher\antigravity"
set "BACKEND_RUNNER=%RUNTIME_DIR%\backend-run.cmd"
set "FRONTEND_RUNNER=%RUNTIME_DIR%\frontend-run.cmd"
set "MYSQL_SERVICE=MySQL80"
set "MYSQL_EXE="

echo.
echo  HemoConnect startup
echo  Project: "%PROJECT_ROOT%"
echo.

if not exist "%BACKEND_DIR%\pom.xml" (
    echo ERROR: Backend pom.xml was not found at "%BACKEND_DIR%".
    goto :failed
)
if not exist "%BACKEND_DIR%\mvnw.cmd" (
    echo ERROR: Maven Wrapper mvnw.cmd was not found.
    goto :failed
)
if not exist "%FRONTEND_DIR%\package.json" (
    echo ERROR: Frontend package.json was not found at "%FRONTEND_DIR%".
    goto :failed
)

where java >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java was not found on PATH.
    goto :failed
)
for /f "tokens=3" %%V in ('java -version 2^>^&1 ^| findstr /i "version"') do set "JAVA_VERSION=%%~V"
if not defined JAVA_VERSION (
    echo ERROR: Could not determine the installed Java version.
    goto :failed
)
for /f "tokens=1 delims=." %%M in ("%JAVA_VERSION%") do set "JAVA_MAJOR=%%M"
if not defined JAVA_MAJOR (
    echo ERROR: Could not parse Java version "%JAVA_VERSION%".
    goto :failed
)
if %JAVA_MAJOR% LSS 25 (
    echo ERROR: This project currently requires Java 25 per backend\pom.xml; detected Java %JAVA_VERSION%.
    goto :failed
)
echo Java %JAVA_VERSION%: OK

where mvn >nul 2>&1
if errorlevel 1 (
    echo ERROR: Maven was not found on PATH. The checked-in Maven Wrapper is present, but use of the installed Maven is required on this machine.
    goto :failed
)
call mvn -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Maven was found but could not run.
    goto :failed
)
echo Maven: OK

where node >nul 2>&1
if errorlevel 1 (
    echo ERROR: Node.js was not found on PATH.
    goto :failed
)
where npm >nul 2>&1
if errorlevel 1 (
    echo ERROR: npm was not found on PATH.
    goto :failed
)
if not exist "%FRONTEND_DIR%\node_modules\vite\bin\vite.js" (
    echo ERROR: Frontend dependencies are not installed. Run "npm install" in the frontend folder, then try again.
    goto :failed
)
echo Node.js and npm: OK

rem Resolve the effective JDBC URL and credentials without printing the password.
if not defined DB_USERNAME set "DB_USERNAME=root"
if not defined DB_PASSWORD set "DB_PASSWORD=admin"
for /f "tokens=1-3 delims=," %%A in ('powershell -NoProfile -Command "$u=$env:DB_URL; if (!$u) {$u='jdbc:mysql://localhost:3306/hemoconnect'}; $x=[uri]$u.Replace('jdbc:',''); $d=$x.AbsolutePath.TrimStart('/'); if ($d.Contains('?')) {$d=$d.Substring(0,$d.IndexOf('?'))}; Write-Output ($x.Host+','+$x.Port+','+$d)" 2^>nul') do (
    set "MYSQL_HOST=%%A"
    set "MYSQL_PORT=%%B"
    set "MYSQL_DATABASE=%%C"
)
if not defined MYSQL_HOST (
    echo ERROR: Could not read the configured MySQL connection URL.
    goto :failed
)
if not defined MYSQL_DATABASE (
    echo ERROR: No database name was found in the configured MySQL URL.
    goto :failed
)

sc query "%MYSQL_SERVICE%" >nul 2>&1
if errorlevel 1 (
    echo ERROR: MySQL Windows service "%MYSQL_SERVICE%" was not found.
    goto :failed
)
sc query "%MYSQL_SERVICE%" | findstr /i "RUNNING" >nul
if errorlevel 1 (
    echo MySQL service "%MYSQL_SERVICE%" is stopped; attempting to start it...
    net start "%MYSQL_SERVICE%"
    if errorlevel 1 (
        echo ERROR: Could not start MySQL service. Check Windows service permissions.
        goto :failed
    )
)

for /f "delims=" %%M in ('where mysql.exe 2^>nul') do (
    set "MYSQL_EXE=%%M"
    goto :mysql_client_found
)
if exist "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" set "MYSQL_EXE=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
:mysql_client_found
if not defined MYSQL_EXE (
    echo ERROR: MySQL client mysql.exe was not found; cannot verify database access.
    goto :failed
)

echo Checking MySQL at %MYSQL_HOST%:%MYSQL_PORT%, database "%MYSQL_DATABASE%"...
set "HC_OLD_MYSQL_PWD=%MYSQL_PWD%"
set "MYSQL_PWD=%DB_PASSWORD%"
"%MYSQL_EXE%" --connect-timeout=5 --protocol=tcp --host="%MYSQL_HOST%" --port="%MYSQL_PORT%" --user="%DB_USERNAME%" --batch --skip-column-names --execute="SELECT 1" >nul 2>&1
if errorlevel 1 (
    set "MYSQL_PWD=%HC_OLD_MYSQL_PWD%"
    echo ERROR: Could not connect to MySQL with the configured host and user.
    echo Check DB_URL, DB_USERNAME, and DB_PASSWORD in your environment. No credentials were changed.
    goto :failed
)
"%MYSQL_EXE%" --connect-timeout=5 --protocol=tcp --host="%MYSQL_HOST%" --port="%MYSQL_PORT%" --user="%DB_USERNAME%" --database="%MYSQL_DATABASE%" --batch --skip-column-names --execute="SELECT 1" >nul 2>&1
set "MYSQL_RESULT=%ERRORLEVEL%"
set "MYSQL_PWD=%HC_OLD_MYSQL_PWD%"
set "HC_OLD_MYSQL_PWD="
if not "%MYSQL_RESULT%"=="0" (
    echo ERROR: MySQL login succeeded, but database "%MYSQL_DATABASE%" is missing or not accessible.
    goto :failed
)
echo MySQL service and database connection: OK

if not exist "%RUNTIME_DIR%" mkdir "%RUNTIME_DIR%" >nul 2>&1
if not exist "%RUNTIME_DIR%" (
    echo ERROR: Could not create launcher state folder "%RUNTIME_DIR%".
    goto :failed
)

if not defined JWT_SECRET (
    set "HC_JWT_FILE=%RUNTIME_DIR%\dev-jwt.secret"
    for /f "usebackq delims=" %%S in (`powershell -NoProfile -Command "$f=$env:HC_JWT_FILE; if (!(Test-Path -LiteralPath $f) -or [string]::IsNullOrWhiteSpace((Get-Content -LiteralPath $f -Raw))) { $b=New-Object byte[] 32; [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b) | Set-Content -LiteralPath $f -NoNewline }; Get-Content -LiteralPath $f -Raw"`) do set "JWT_SECRET=%%S"
    set "HC_JWT_FILE="
)
if not defined JWT_SECRET (
    echo ERROR: Could not initialize local development JWT_SECRET.
    goto :failed
)

rem Do not duplicate a service already started by this launcher, even if it is still booting.
set "HC_PIDFILE=%RUNTIME_DIR%\backend.pid"
set "HC_RUNNER=%BACKEND_RUNNER%"
call :check_managed_process
set "BACKEND_MANAGED=%MANAGED_PROCESS%"
set "HC_PIDFILE=%RUNTIME_DIR%\frontend.pid"
set "HC_RUNNER=%FRONTEND_RUNNER%"
call :check_managed_process
set "FRONTEND_MANAGED=%MANAGED_PROCESS%"

rem A busy port is accepted only when its response identifies the expected HemoConnect service.
set "BACKEND_ALREADY=0"
powershell -NoProfile -Command "$c=Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue; if ($c) { exit 0 }; exit 1" >nul 2>&1
if not errorlevel 1 (
    powershell -NoProfile -Command "try {$c=Get-NetTCPConnection -LocalPort 8080 -State Listen | Select-Object -First 1; $p=Get-CimInstance Win32_Process -Filter ('ProcessId='+$c.OwningProcess); if (!$p -or $p.CommandLine -notmatch 'hemoconnect-backend|com\.hemoconnect\.HemoConnectApplication') {exit 1}; $r=Invoke-RestMethod 'http://localhost:8080/actuator/health' -TimeoutSec 3; if ($r.status -eq 'UP') {exit 0}; exit 1} catch {exit 1}" >nul 2>&1
    if errorlevel 1 (
        echo ERROR: Port 8080 is occupied by a service that did not identify as a healthy HemoConnect backend.
        echo The existing process was left untouched.
        goto :failed
    )
    set "BACKEND_ALREADY=1"
    echo Backend already responds healthy on port 8080; it will not be duplicated.
)

set "FRONTEND_ALREADY=0"
powershell -NoProfile -Command "$c=Get-NetTCPConnection -LocalPort 5173 -State Listen -ErrorAction SilentlyContinue; if ($c) { exit 0 }; exit 1" >nul 2>&1
if not errorlevel 1 (
    powershell -NoProfile -Command "try {$r=Invoke-WebRequest 'http://localhost:5173' -UseBasicParsing -TimeoutSec 3; if ($r.StatusCode -eq 200 -and $r.Content -match 'HemoConnect') {exit 0}; exit 1} catch {exit 1}" >nul 2>&1
    if errorlevel 1 (
        echo ERROR: Port 5173 is occupied by a service that did not identify as the HemoConnect frontend.
        echo The existing process was left untouched.
        goto :failed
    )
    set "FRONTEND_ALREADY=1"
    echo Frontend already responds on port 5173; it will not be duplicated.
)

if "%BACKEND_ALREADY%"=="0" if "%BACKEND_MANAGED%"=="0" call :start_backend
if "%FRONTEND_ALREADY%"=="0" if "%FRONTEND_MANAGED%"=="0" call :start_frontend

if "%BACKEND_ALREADY%"=="0" (
    echo Waiting up to 120 seconds for the backend health check...
    powershell -NoProfile -Command "$end=(Get-Date).AddSeconds(120); do {try {$r=Invoke-RestMethod 'http://localhost:8080/actuator/health' -TimeoutSec 2; if ($r.status -eq 'UP') {exit 0}} catch {}; Start-Sleep -Seconds 2} while ((Get-Date) -lt $end); exit 1"
    if errorlevel 1 (
        echo ERROR: Backend did not become healthy. Inspect the Backend console window for startup errors.
        goto :failed
    )
    echo Backend startup: OK
)

if "%FRONTEND_ALREADY%"=="0" (
    echo Waiting up to 60 seconds for the frontend...
    powershell -NoProfile -Command "$end=(Get-Date).AddSeconds(60); do {try {$r=Invoke-WebRequest 'http://localhost:5173' -UseBasicParsing -TimeoutSec 2; if ($r.StatusCode -eq 200 -and $r.Content -match 'HemoConnect') {exit 0}} catch {}; Start-Sleep -Seconds 2} while ((Get-Date) -lt $end); exit 1"
    if errorlevel 1 (
        echo ERROR: Frontend did not become ready. Inspect the Frontend console window for startup errors.
        goto :failed
    )
    echo Frontend startup: OK
)

echo.
echo HemoConnect is ready:
echo   Frontend: http://localhost:5173
echo   Backend:  http://localhost:8080
echo   MySQL:    %MYSQL_HOST%:%MYSQL_PORT%/%MYSQL_DATABASE%
echo Only launcher-owned backend/frontend processes are recorded for stop-all.bat.
start "" "http://localhost:5173"
echo.
echo Press any key to close this startup window.
pause
exit /b 0

:start_backend
(
    echo @echo off
    echo title HemoConnect Backend - Launcher
    echo cd /d "%BACKEND_DIR%"
    echo call mvn spring-boot:run
    echo echo.
    echo echo Backend process exited. Review the messages above.
    echo pause
) > "%BACKEND_RUNNER%"
set "HC_RUNNER=%BACKEND_RUNNER%"
set "HC_WORKDIR=%BACKEND_DIR%"
set "HC_PIDFILE=%RUNTIME_DIR%\backend.pid"
powershell -NoProfile -Command "$p=Start-Process -FilePath $env:ComSpec -ArgumentList @('/k',('call '+[char]34+$env:HC_RUNNER+[char]34)) -WorkingDirectory $env:HC_WORKDIR -PassThru; Set-Content -LiteralPath $env:HC_PIDFILE -Value $p.Id -NoNewline"
if errorlevel 1 (
    echo ERROR: Could not open the backend console.
    exit /b 1
)
echo Backend console opened.
exit /b 0

:start_frontend
(
    echo @echo off
    echo title HemoConnect Frontend - Launcher
    echo cd /d "%FRONTEND_DIR%"
    echo call npm.cmd run dev -- --host 127.0.0.1
    echo echo.
    echo echo Frontend process exited. Review the messages above.
    echo pause
) > "%FRONTEND_RUNNER%"
set "HC_RUNNER=%FRONTEND_RUNNER%"
set "HC_WORKDIR=%FRONTEND_DIR%"
set "HC_PIDFILE=%RUNTIME_DIR%\frontend.pid"
powershell -NoProfile -Command "$p=Start-Process -FilePath $env:ComSpec -ArgumentList @('/k',('call '+[char]34+$env:HC_RUNNER+[char]34)) -WorkingDirectory $env:HC_WORKDIR -PassThru; Set-Content -LiteralPath $env:HC_PIDFILE -Value $p.Id -NoNewline"
if errorlevel 1 (
    echo ERROR: Could not open the frontend console.
    exit /b 1
)
echo Frontend console opened.
exit /b 0

:check_managed_process
set "MANAGED_PROCESS=0"
if not exist "%HC_PIDFILE%" exit /b 0
powershell -NoProfile -Command "try {$id=[int](Get-Content -LiteralPath $env:HC_PIDFILE -ErrorAction Stop); $p=Get-CimInstance Win32_Process -Filter ('ProcessId='+$id); if ($p -and $p.Name -eq 'cmd.exe' -and $p.CommandLine.Contains($env:HC_RUNNER)) {exit 0}; exit 1} catch {exit 1}" >nul 2>&1
if not errorlevel 1 (
    set "MANAGED_PROCESS=1"
    echo A launcher-owned process is already running or starting: "%HC_RUNNER%"
) else (
    del "%HC_PIDFILE%" >nul 2>&1
)
exit /b 0

:failed
echo.
echo HemoConnect could not be fully started. Existing unrelated processes were not stopped.
pause
exit /b 1
