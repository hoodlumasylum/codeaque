# The F-Zone: Cairo. Starts the Hoodlum Asylum server if needed, opens FiveM for GTAV Enhanced
# on the local server, and keeps its window on the virtual screen (not Code's monitor).
. "$PSScriptRoot\FZone-Common.ps1"
if (-not (Get-FZoneScreen)) { FZLog 'F-Zone virtual screen missing; not starting Cairo'; exit 1 }
$up = $false
$c = New-Object System.Net.Sockets.TcpClient
try { $ar = $c.BeginConnect('127.0.0.1', 30120, $null, $null); if ($ar.AsyncWaitHandle.WaitOne(1500) -and $c.Connected) { $up = $true } } catch {}
$c.Close()
if (-not $up) { FZLog 'starting Hoodlum Asylum server'; Start-Process -FilePath 'C:\HoodlumAsylumServer\Start-Everything.bat' -WorkingDirectory 'C:\HoodlumAsylumServer' -WindowStyle Minimized
  $deadline = (Get-Date).AddMinutes(5)
  while (-not $up -and (Get-Date) -lt $deadline) { Start-Sleep 3; $c = New-Object System.Net.Sockets.TcpClient
    try { $ar = $c.BeginConnect('127.0.0.1', 30120, $null, $null); if ($ar.AsyncWaitHandle.WaitOne(1500) -and $c.Connected) { $up = $true } } catch {}; $c.Close() } }
Get-Process -Name 'GTA5_Enhanced' -EA SilentlyContinue | Stop-Process -Force -EA SilentlyContinue
if (-not (Get-Process -EA SilentlyContinue | Where-Object { $_.ProcessName -like 'FiveM*' })) {
  Start-Process -FilePath "$env:LOCALAPPDATA\FiveM for GTAV Enhanced\FiveM.exe" -ArgumentList '"cfx://connect/127.0.0.1:30120"'
}
foreach ($i in 1..4) { [void](Move-ToFZone { $_.ProcessName -eq 'FiveM' -and $_.MainWindowTitle -like 'FiveM*' } 300); Start-Sleep -Seconds 25 }
