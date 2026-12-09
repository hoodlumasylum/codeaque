# One-click: install official Sunshine (LizardByte) and add the three F-Zone apps.
# Keeps any apps already in Sunshine. Run as administrator.
$ErrorActionPreference = 'Stop'
$here = 'C:\HoodlumAsylumServer\fzone'
$log = Join-Path $here 'setup.log'
function Log($m) { $l = '{0}  {1}' -f (Get-Date -Format 'yyyy-MM-dd HH:mm:ss'), $m; Add-Content -LiteralPath $log -Value $l; Write-Output $l }
$sun = 'C:\Program Files\Sunshine'
if (-not (Test-Path (Join-Path $sun 'sunshine.exe'))) {
  $msi = Join-Path $here 'Sunshine-Windows-AMD64-installer.msi'
  $url = 'https://github.com/LizardByte/Sunshine/releases/download/v2026.914.233613/Sunshine-Windows-AMD64-installer.msi'
  $want = '1d7fed8beecd5889dc7ff14cf9f42d6d38f37c3066c13c6c2a5f4e91847e0ccf'
  if (-not (Test-Path $msi) -or (Get-FileHash -Algorithm SHA256 $msi).Hash.ToLower() -ne $want) {
    Log "downloading $url"
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    Invoke-WebRequest -Uri $url -OutFile $msi -UseBasicParsing
  } else { Log 'using the already-downloaded official installer' }
  $got = (Get-FileHash -Algorithm SHA256 $msi).Hash.ToLower()
  if ($got -ne $want) { Log "checksum mismatch $got"; throw 'Sunshine download did not match its checksum' }
  Log 'installing Sunshine (silent)'
  $p = Start-Process msiexec.exe -ArgumentList "/i `"$msi`" /qn /norestart" -Wait -PassThru
  Log "msiexec exit $($p.ExitCode)"
  if ($p.ExitCode -ne 0 -and $p.ExitCode -ne 3010) { throw "Sunshine install failed ($($p.ExitCode))" }
} else { Log 'Sunshine already installed' }

$cfgDir = Join-Path $sun 'config'
New-Item -ItemType Directory -Force -Path $cfgDir | Out-Null
# PC name Moonlight sees (the F-Zone tiles look for this name).
$conf = Join-Path $cfgDir 'sunshine.conf'
$lines = @(); if (Test-Path $conf) { $lines = @(Get-Content $conf | Where-Object { $_ -notmatch '^\s*sunshine_name\s*=' }) }
$lines += 'sunshine_name = DESKTOP-HHDDPSC'
Set-Content -LiteralPath $conf -Value $lines -Encoding ASCII
if (Test-Path (Join-Path $cfgDir 'apps.json')) { Copy-Item (Join-Path $cfgDir 'apps.json') (Join-Path $here ('apps.json.bak-' + (Get-Date -Format 'yyyyMMdd-HHmmss'))) }

$appsPath = Join-Path $cfgDir 'apps.json'
$apps = $null
if (Test-Path $appsPath) { try { $apps = Get-Content $appsPath -Raw | ConvertFrom-Json } catch { $apps = $null } }
if (-not $apps) { $apps = [pscustomobject]@{ env = [pscustomobject]@{ PATH = '$(PATH);$(ProgramFiles(x86))\Steam' }; apps = @() } }
$ps = 'powershell.exe -NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -File'
$mine = @(
  [pscustomobject]@{ name = 'GTA Story Mode'; 'image-path' = ''; detached = @("$ps `"$here\FZone-Story.ps1`""); 'auto-detach' = 'true'; 'wait-all' = 'true' },
  [pscustomobject]@{ name = 'GTA Online';     'image-path' = ''; detached = @("$ps `"$here\FZone-Online.ps1`""); 'auto-detach' = 'true'; 'wait-all' = 'true' },
  [pscustomobject]@{ name = 'Cairo';          'image-path' = ''; detached = @("$ps `"$here\FZone-Cairo.ps1`""); 'auto-detach' = 'true'; 'wait-all' = 'true' }
)
$keep = @($apps.apps | Where-Object { $_.name -notin @('GTA Story Mode','GTA Online','Cairo') })
$apps.apps = @($keep + $mine)
($apps | ConvertTo-Json -Depth 8) | Set-Content -LiteralPath $appsPath -Encoding UTF8
Log ('apps: ' + (($apps.apps | ForEach-Object name) -join ', '))

$svc = Get-Service -Name 'SunshineService' -EA SilentlyContinue
if ($svc) { Restart-Service SunshineService -Force; Log 'SunshineService restarted' } else { Log 'SunshineService not found' }
Log 'done. Next: pair Moonlight (see PAIRING.txt)'
