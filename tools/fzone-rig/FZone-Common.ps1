# Shared helpers for the F-Zone launch scripts (no admin needed).
Add-Type -AssemblyName System.Windows.Forms
Add-Type @"
using System; using System.Runtime.InteropServices;
public class FZWin {
  [StructLayout(LayoutKind.Sequential, CharSet=CharSet.Unicode)]
  public struct DISPLAY_DEVICE { public int cb; [MarshalAs(UnmanagedType.ByValTStr, SizeConst=32)] public string DeviceName;
    [MarshalAs(UnmanagedType.ByValTStr, SizeConst=128)] public string DeviceString; public int StateFlags;
    [MarshalAs(UnmanagedType.ByValTStr, SizeConst=128)] public string DeviceID; [MarshalAs(UnmanagedType.ByValTStr, SizeConst=128)] public string DeviceKey; }
  [DllImport("user32.dll", CharSet=CharSet.Unicode)] public static extern bool EnumDisplayDevices(string dev, uint i, ref DISPLAY_DEVICE dd, uint flags);
  [DllImport("user32.dll")] public static extern int GetWindowLong(IntPtr h, int i);
  [DllImport("user32.dll")] public static extern int SetWindowLong(IntPtr h, int i, int v);
  [DllImport("user32.dll")] public static extern bool SetWindowPos(IntPtr h, IntPtr a, int x, int y, int w, int ht, uint f);
  [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr h, out RECT r);
  [StructLayout(LayoutKind.Sequential)] public struct RECT { public int L, T, R, B; }
  public static string FindVdd() {
    for (uint i = 0; ; i++) {
      var a = new DISPLAY_DEVICE(); a.cb = Marshal.SizeOf(a);
      if (!EnumDisplayDevices(null, i, ref a, 0)) return null;
      if ((a.StateFlags & 1) == 0) continue;                       // attached to the desktop
      for (uint j = 0; ; j++) {
        var m = new DISPLAY_DEVICE(); m.cb = Marshal.SizeOf(m);
        if (!EnumDisplayDevices(a.DeviceName, j, ref m, 1)) break;  // EDD_GET_DEVICE_INTERFACE_NAME
        if ((m.DeviceID ?? "").ToUpper().Contains("MTT1337")) return a.DeviceName;
      }
    }
  }
}
"@
$FZLog = 'C:\HoodlumAsylumServer\fzone\launch.log'
function FZLog($m) { try { Add-Content -LiteralPath $FZLog -Value ('{0}  {1}' -f (Get-Date -Format 'yyyy-MM-dd HH:mm:ss'), $m) } catch {} }

# The F-Zone's virtual screen (Virtual Display Driver, EDID id MTT1337): name and bounds, or $null.
function Get-FZoneScreen {
  $name = [FZWin]::FindVdd()
  if (-not $name) { return $null }
  return [System.Windows.Forms.Screen]::AllScreens | Where-Object { $_.DeviceName -eq $name } | Select-Object -First 1
}

# Wait for a game window and make it borderless on the F-Zone screen (never Code's monitor).
function Move-ToFZone([scriptblock]$match, [int]$waitSeconds = 180) {
  $deadline = (Get-Date).AddSeconds($waitSeconds); $p = $null
  do {
    $p = Get-Process -EA SilentlyContinue | Where-Object { $_.MainWindowHandle -ne 0 } | Where-Object $match | Select-Object -First 1
    if ($p) { break }; Start-Sleep -Seconds 2
  } while ((Get-Date) -lt $deadline)
  if (-not $p) { FZLog 'no game window'; return $false }
  $s = Get-FZoneScreen
  if (-not $s) { FZLog 'F-Zone virtual screen not found'; return $false }
  $b = $s.Bounds; $h = $p.MainWindowHandle
  $st = [FZWin]::GetWindowLong($h, -16) -band (-bnot 0x00CF0000)
  [void][FZWin]::SetWindowLong($h, -16, $st)
  [void][FZWin]::SetWindowPos($h, [IntPtr]::Zero, $b.X, $b.Y, $b.Width, $b.Height, 0x0024 -bor 0x0010)  # NOZORDER|FRAMECHANGED|NOACTIVATE
  $r = New-Object FZWin+RECT; [void][FZWin]::GetWindowRect($h, [ref]$r)
  FZLog ('{0} window at {1},{2} {3}x{4} on {5}' -f $p.ProcessName, $r.L, $r.T, ($r.R-$r.L), ($r.B-$r.T), $s.DeviceName)
  return $true
}

# Plain, unmodded GTA V Enhanced. FiveM closed (one GTA at a time), ScriptHook files parked in Code's backup folder.
function Start-FZoneGta([string]$extraArgs) {
  $gta = 'C:\Program Files\Rockstar Games\Grand Theft Auto V Enhanced'
  $bak = 'C:\HoodlumAsylumServer\_gta_mod_backup'
  if (-not (Get-FZoneScreen)) { FZLog 'F-Zone virtual screen missing; not starting GTA (it would open on Code''s monitor)'; exit 1 }
  Get-Process -EA SilentlyContinue | Where-Object { $_.ProcessName -like 'FiveM*' } | Stop-Process -Force -EA SilentlyContinue
  New-Item -ItemType Directory -Path $bak -Force | Out-Null
  foreach ($f in @('dinput8.dll','ScriptHookV.dll','NativeTrainer.asi','xinput1_4.dll')) {
    $src = Join-Path $gta $f; if (Test-Path $src) { Move-Item -Path $src -Destination (Join-Path $bak $f) -Force; FZLog "parked $f" }
  }
  $running = Get-Process -Name 'GTA5_Enhanced' -EA SilentlyContinue
  if (-not $running) {
    FZLog "starting GTA V Enhanced $extraArgs"
    if ($extraArgs) { Start-Process -FilePath (Join-Path $gta 'PlayGTAV.exe') -ArgumentList $extraArgs -WorkingDirectory $gta }
    else { Start-Process -FilePath (Join-Path $gta 'PlayGTAV.exe') -WorkingDirectory $gta }
  } else { FZLog 'GTA already running; moving it to the F-Zone screen' }
  # Re-apply while the game finishes loading (it can resize itself once or twice).
  foreach ($i in 1..4) { [void](Move-ToFZone { $_.ProcessName -eq 'GTA5_Enhanced' } 240); Start-Sleep -Seconds 20 }
}
