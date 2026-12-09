# The F-Zone: GTA Online. Same unmodded GTA V Enhanced, straight into Online.
$gta = 'C:\Program Files\Rockstar Games\Grand Theft Auto V Enhanced'
$bak = 'C:\HoodlumAsylumServer\_gta_mod_backup'
Get-Process -EA SilentlyContinue | Where-Object { $_.ProcessName -like 'FiveM*' } | Stop-Process -Force -EA SilentlyContinue
New-Item -ItemType Directory -Path $bak -Force | Out-Null
foreach ($f in @('dinput8.dll','ScriptHookV.dll','NativeTrainer.asi','xinput1_4.dll')) {
  $src = Join-Path $gta $f
  if (Test-Path $src) { Move-Item -Path $src -Destination (Join-Path $bak $f) -Force }
}
Start-Process -FilePath (Join-Path $gta 'PlayGTAV.exe') -ArgumentList '-StraightIntoFreemode' -WorkingDirectory $gta
