# The F-Zone: GTA Story Mode. Plain GTA V Enhanced (original story, no FiveM, no mods).
$gta = 'C:\Program Files\Rockstar Games\Grand Theft Auto V Enhanced'
$bak = 'C:\HoodlumAsylumServer\_gta_mod_backup'
# FiveM and GTA can't both run.
Get-Process -EA SilentlyContinue | Where-Object { $_.ProcessName -like 'FiveM*' } | Stop-Process -Force -EA SilentlyContinue
# Keep story mode unmodded: move any ScriptHook-style mod files into Code's existing backup folder (same as Move-ModBackup.ps1).
New-Item -ItemType Directory -Path $bak -Force | Out-Null
foreach ($f in @('dinput8.dll','ScriptHookV.dll','NativeTrainer.asi','xinput1_4.dll')) {
  $src = Join-Path $gta $f
  if (Test-Path $src) { Move-Item -Path $src -Destination (Join-Path $bak $f) -Force }
}
Start-Process -FilePath (Join-Path $gta 'PlayGTAV.exe') -WorkingDirectory $gta
