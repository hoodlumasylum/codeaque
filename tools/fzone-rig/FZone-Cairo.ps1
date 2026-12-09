# The F-Zone: Cairo. Starts Code's Hoodlum Asylum server if it isn't up, then his own
# Auto-JoinGame.ps1 opens FiveM for GTAV Enhanced on cfx://connect/127.0.0.1:30120 (fullscreen).
$up = $false
$c = New-Object System.Net.Sockets.TcpClient
try { $ar = $c.BeginConnect('127.0.0.1', 30120, $null, $null); if ($ar.AsyncWaitHandle.WaitOne(1500) -and $c.Connected) { $up = $true } } catch {}
$c.Close()
if (-not $up) {
  Start-Process -FilePath 'C:\HoodlumAsylumServer\Start-Everything.bat' -WorkingDirectory 'C:\HoodlumAsylumServer' -WindowStyle Minimized
}
Start-Process -FilePath 'powershell.exe' -ArgumentList '-NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -File "C:\HoodlumAsylumServer\Auto-JoinGame.ps1"' -WindowStyle Hidden
