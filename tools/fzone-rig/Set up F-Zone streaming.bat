@echo off
rem One click: Windows asks "Do you want to allow this app to make changes?" - press Yes.
net session >nul 2>&1
if %errorlevel% neq 0 (
  powershell -NoProfile -Command "Start-Process -FilePath '%~f0' -Verb RunAs"
  exit /b
)
title F-Zone streaming setup
powershell -NoProfile -ExecutionPolicy Bypass -File "C:\HoodlumAsylumServer\fzone\Install-FZone.ps1"
if %errorlevel% neq 0 (echo. & echo Something went wrong. Tell your assistant - details are in C:\HoodlumAsylumServer\fzone\setup.log) else (echo. & echo All done. Next: pairing - open "F-Zone PAIRING.txt" on the Desktop.)
pause
