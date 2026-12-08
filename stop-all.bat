@echo off
setlocal EnableExtensions DisableDelayedExpansion
title HemoConnect - Stop All

rem Stop only console processes whose saved PID still matches our exact runner script.
for %%I in ("%~dp0.") do set "PROJECT_ROOT=%%~fI"
set "RUNTIME_DIR=%LOCALAPPDATA%\HemoConnect\launcher\antigravity"
set "STOP_ERRORS=0"

echo.
echo Stopping launcher-owned HemoConnect processes...
call :stop_process "backend"
call :stop_process "frontend"
echo.
if "%STOP_ERRORS%"=="0" (
    echo Launcher-owned application processes have been stopped, if any were running.
    echo MySQL was not stopped.
) else (
    echo One or more processes could not be stopped safely. Review the messages above.
)
pause
exit /b %STOP_ERRORS%

:stop_process
set "SERVICE_NAME=%~1"
set "HC_PIDFILE=%RUNTIME_DIR%\%SERVICE_NAME%.pid"
set "HC_RUNNER=%RUNTIME_DIR%\%SERVICE_NAME%-run.cmd"
if not exist "%HC_PIDFILE%" (
    echo No launcher-owned %SERVICE_NAME% process is recorded; leaving it untouched.
    exit /b 0
)
set "HC_PID="
for /f "usebackq delims=" %%P in ("%HC_PIDFILE%") do set "HC_PID=%%P"
if not defined HC_PID (
    echo WARNING: The %SERVICE_NAME% PID record is invalid; no process was stopped.
    set "STOP_ERRORS=1"
    exit /b 0
)
powershell -NoProfile -Command "try {$id=[int]$env:HC_PID; $p=Get-CimInstance Win32_Process -Filter ('ProcessId='+$id); if ($p -and $p.Name -eq 'cmd.exe' -and $p.CommandLine.Contains($env:HC_RUNNER)) {exit 0}; exit 1} catch {exit 1}" >nul 2>&1
if errorlevel 1 (
    echo The saved %SERVICE_NAME% process is no longer the launcher-owned console; leaving all processes untouched.
    del "%HC_PIDFILE%" >nul 2>&1
    exit /b 0
)
taskkill /PID %HC_PID% /T >nul 2>&1
if errorlevel 1 (
    echo WARNING: Windows could not gracefully stop the launcher-owned %SERVICE_NAME% process (PID %HC_PID%).
    set "STOP_ERRORS=1"
    exit /b 0
)
echo Sent stop request to launcher-owned %SERVICE_NAME% process (PID %HC_PID%).
del "%HC_PIDFILE%" >nul 2>&1
exit /b 0
