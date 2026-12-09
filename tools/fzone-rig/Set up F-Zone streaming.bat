@echo off
rem One click: asks Windows for admin (press Yes), installs Sunshine and adds the F-Zone apps.
net session >nul 2>&1
if %errorlevel% neq 0 (
  powershell -NoProfile -Command "Start-Process -FilePath '%~f0' -Verb RunAs"
  exit /b
)
title F-Zone streaming setup
powershell -NoProfile -ExecutionPolicy Bypass -File "C:\HoodlumAsylumServer\fzone\Setup-FZone-Sunshine.ps1"
echo.
if %errorlevel% neq 0 (echo Something went wrong - see C:\HoodlumAsylumServer\fzone\setup.log) else (echo All done. Next: pairing - open PAIRING.txt on the Desktop.)
pause
