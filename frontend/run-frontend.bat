@echo off
cd /d "%~dp0"
npm run dev -- --open
if errorlevel 1 pause
