# One-click F-Zone PC setup (run by "Set up F-Zone streaming.bat", which asks Windows for admin).
#  1. Official Sunshine (LizardByte) - the streaming server Moonlight connects to.
#  2. ViGEmBus (nefarius) - lets Sunshine create a virtual Xbox pad for the K56's controls.
#  3. Virtual Display Driver (VirtualDrivers) - a hidden second screen (1920x1080) for Frances's game.
#  4. Sunshine settings: stream ONLY the virtual screen, gamepad only (no mouse/keyboard), the three F-Zone apps (GTA Story Mode, GTA Online, Cairo).
# Every download is checked against its SHA-256. Nothing already in Sunshine is removed.
$ErrorActionPreference = 'Stop'
$here = 'C:\HoodlumAsylumServer\fzone'
$dl = Join-Path $here 'downloads'
New-Item -ItemType Directory -Force -Path $dl | Out-Null
$log = Join-Path $here 'setup.log'
function Log($m) { $l = '{0}  {1}' -f (Get-Date -Format 'yyyy-MM-dd HH:mm:ss'), $m; Add-Content -LiteralPath $log -Value $l; Write-Host $l }
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$ProgressPreference = 'SilentlyContinue'
function Get-Checked($url, $file, $sha) {
  $p = Join-Path $dl $file
  if ((Test-Path $p) -and (Get-FileHash -Algorithm SHA256 $p).Hash.ToLower() -eq $sha) { Log "have $file"; return $p }
  Log "downloading $url"
  Invoke-WebRequest -Uri $url -OutFile $p -UseBasicParsing
  $got = (Get-FileHash -Algorithm SHA256 $p).Hash.ToLower()
  if ($got -ne $sha) { Remove-Item $p -Force; throw "$file did not match its checksum" }
  return $p
}

# --- 1. Sunshine ---
$sun = 'C:\Program Files\Sunshine'
if (-not (Test-Path (Join-Path $sun 'sunshine.exe'))) {
  $msi = Get-Checked 'https://github.com/LizardByte/Sunshine/releases/download/v2026.914.233613/Sunshine-Windows-AMD64-installer.msi' 'Sunshine-Windows-AMD64-installer.msi' '1d7fed8beecd5889dc7ff14cf9f42d6d38f37c3066c13c6c2a5f4e91847e0ccf'
  Log 'installing Sunshine'
  $p = Start-Process msiexec.exe -ArgumentList "/i `"$msi`" /qn /norestart" -Wait -PassThru
  Log "Sunshine installer exit $($p.ExitCode)"
  if ($p.ExitCode -ne 0 -and $p.ExitCode -ne 3010) { throw "Sunshine install failed ($($p.ExitCode))" }
} else { Log 'Sunshine already installed' }

# --- 2. ViGEmBus (virtual Xbox 360 pad) ---
if (-not (Get-Service -Name ViGEmBus -EA SilentlyContinue)) {
  $vg = Get-Checked 'https://github.com/nefarius/ViGEmBus/releases/download/v1.22.0/ViGEmBus_1.22.0_x64_x86_arm64.exe' 'ViGEmBus_1.22.0_x64_x86_arm64.exe' '89220a7865076b342892f98865f3499fb7c4cfd673159e89d352c360fd014c6a'
  Log 'installing ViGEmBus'
  $p = Start-Process $vg -ArgumentList '/qn /norestart' -Wait -PassThru
  Log "ViGEmBus installer exit $($p.ExitCode)"
} else { Log 'ViGEmBus already installed' }

# --- 3. Virtual Display Driver (hidden 1920x1080 screen) ---
$haveVdd = Get-PnpDevice -Class Display -EA SilentlyContinue | Where-Object { $_.FriendlyName -like '*Virtual Display Driver*' }
if (-not $haveVdd) {
  $nz = Get-Checked 'https://github.com/nefarius/nefcon/releases/download/v1.21.1/nefcon_v1.21.1.zip' 'nefcon_v1.21.1.zip' '28292f4b1417484db6ad23c47ffc18ea99d3de3bdb3bbbe60c8ed11703a3780a'
  $vz = Get-Checked 'https://github.com/VirtualDrivers/Virtual-Display-Driver/releases/download/26.12.3/VirtualDisplayDriver-x64.Driver.Only.zip' 'VirtualDisplayDriver-x64.Driver.Only.zip' '9238068c6288e05445381e7bfb111d71e1a554d44f5f9293d5156d181c83c066'
  $nd = Join-Path $dl 'nefcon'; $vd = Join-Path $dl 'vdd'
  Expand-Archive -Path $nz -DestinationPath $nd -Force
  Expand-Archive -Path $vz -DestinationPath $vd -Force
  # Driver settings: one screen, 1920x1080 first (the K56 is 1080p).
  New-Item -ItemType Directory -Force -Path 'C:\VirtualDisplayDriver' | Out-Null
  if (-not (Test-Path 'C:\VirtualDisplayDriver\vdd_settings.xml')) { Copy-Item (Join-Path $vd 'vdd_settings.xml') 'C:\VirtualDisplayDriver\vdd_settings.xml' }
  # Trust the driver's own signing certificate (taken from its catalog file), as the project's silent-install script does.
  $certs = New-Object System.Security.Cryptography.X509Certificates.X509Certificate2Collection
  $certs.Import([System.IO.File]::ReadAllBytes((Join-Path $vd 'MttVDD.cat')))
  foreach ($c in $certs) {
    $cf = Join-Path $dl "$($c.Thumbprint).cer"
    [System.IO.File]::WriteAllBytes($cf, $c.Export([System.Security.Cryptography.X509Certificates.X509ContentType]::Cert))
    Import-Certificate -FilePath $cf -CertStoreLocation 'Cert:\LocalMachine\TrustedPublisher' | Out-Null
  }
  Log 'installing Virtual Display Driver'
  Push-Location $vd
  & (Join-Path $nd 'x64\nefconc.exe') install .\MttVDD.inf 'Root\MttVDD' | ForEach-Object { Log "nefcon: $_" }
  Pop-Location
  Start-Sleep -Seconds 10
} else { Log 'Virtual Display Driver already installed' }

. "$here\FZone-Common.ps1"
$screen = $null
foreach ($i in 1..15) { $screen = Get-FZoneScreen; if ($screen) { break }; Start-Sleep -Seconds 2 }
if ($screen) { Log ("virtual screen {0} at {1},{2} {3}x{4}" -f $screen.DeviceName, $screen.Bounds.X, $screen.Bounds.Y, $screen.Bounds.Width, $screen.Bounds.Height) }
else { Log 'WARNING: the virtual screen did not appear yet (a restart may be needed)' }

# --- 4. Sunshine settings and apps ---
$cfgDir = Join-Path $sun 'config'
New-Item -ItemType Directory -Force -Path $cfgDir | Out-Null
$conf = Join-Path $cfgDir 'sunshine.conf'
$appsPath = Join-Path $cfgDir 'apps.json'
foreach ($f in @($conf, $appsPath)) { if (Test-Path $f) { Copy-Item $f (Join-Path $here ((Split-Path $f -Leaf) + '.bak-' + (Get-Date -Format 'yyyyMMdd-HHmmss'))) } }

function Set-Conf([hashtable]$kv) {
  $lines = @(); if (Test-Path $conf) { $lines = @(Get-Content $conf) }
  foreach ($k in $kv.Keys) { $lines = @($lines | Where-Object { $_ -notmatch ('^\s*' + [regex]::Escape($k) + '\s*=') }); $lines += "$k = $($kv[$k])" }
  Set-Content -LiteralPath $conf -Value $lines -Encoding ASCII
}
Set-Conf @{ sunshine_name = 'DESKTOP-HHDDPSC'; keyboard = 'disabled'; mouse = 'disabled'; controller = 'enabled';
            gamepad = 'x360'; gamepad_driver = 'vigembus'; dd_configuration_option = 'disabled' }

$apps = $null
if (Test-Path $appsPath) { try { $apps = Get-Content $appsPath -Raw | ConvertFrom-Json } catch { $apps = $null } }
if (-not $apps) { $apps = [pscustomobject]@{ env = [pscustomobject]@{}; apps = @() } }
$ps = 'powershell.exe -NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -File'
$mine = @(
  [pscustomobject]@{ name = 'GTA Story Mode'; 'image-path' = ''; detached = @("$ps `"$here\FZone-Story.ps1`"") },
  [pscustomobject]@{ name = 'GTA Online';     'image-path' = ''; detached = @("$ps `"$here\FZone-Online.ps1`"") },
  [pscustomobject]@{ name = 'Cairo';          'image-path' = ''; detached = @("$ps `"$here\FZone-Cairo.ps1`"") }
)   # 0.10.88: GTA Story, GTA Online and Cairo (FiveM, Hoodlum Asylum server).
$apps.apps = @(@($apps.apps | Where-Object { $_.name -notin @('GTA Story Mode','GTA Online','Cairo') }) + $mine)
($apps | ConvertTo-Json -Depth 8) | Set-Content -LiteralPath $appsPath -Encoding UTF8
Log ('Sunshine apps: ' + (($apps.apps | ForEach-Object name) -join ', '))

# Stream ONLY the virtual screen: Sunshine lists its displays (with device_id) in its log when it starts.
function Restart-Sun { $s = Get-Service -Name SunshineService -EA SilentlyContinue; if ($s) { Restart-Service SunshineService -Force; Log 'Sunshine restarted' } else { Log 'SunshineService not found' } }
Restart-Sun
$devId = $null
if ($screen) {
  $slog = Join-Path $cfgDir 'sunshine.log'
  foreach ($i in 1..30) {
    Start-Sleep -Seconds 2
    if (-not (Test-Path $slog)) { continue }
    $txt = Get-Content $slog -Raw -EA SilentlyContinue
    $at = $txt.LastIndexOf('Currently available display devices:')
    if ($at -lt 0) { continue }
    $start = $txt.IndexOf('[', $at); $depth = 0; $end = -1
    for ($k = $start; $k -lt $txt.Length; $k++) { if ($txt[$k] -eq '[') { $depth++ } elseif ($txt[$k] -eq ']') { $depth--; if ($depth -eq 0) { $end = $k; break } } }
    if ($start -lt 0 -or $end -lt 0) { continue }
    $json = ($txt.Substring($start, $end - $start + 1) -split "`n" | ForEach-Object { $_ -replace '^\[[^\]]*\]:\s*', '' }) -join "`n"
    try { $devs = $json | ConvertFrom-Json } catch { continue }
    $hit = $devs | Where-Object { $_.display_name -eq $screen.DeviceName } | Select-Object -First 1
    if ($hit) { $devId = $hit.device_id; break }
  }
}
if ($devId) { Set-Conf @{ output_name = $devId }; Log "Sunshine streams only the virtual screen ($devId)"; Restart-Sun }
else { Log 'WARNING: could not find the virtual screen in Sunshine''s list; output_name not set (Sunshine would stream the main screen)' ; exit 2 }
Log 'done. Next: pair Moonlight (F-Zone PAIRING.txt on the Desktop)'
