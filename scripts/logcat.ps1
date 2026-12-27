# App-specific Logcat monitor strictly filtered to com.lazyscroll.app's PID.
# Never collects device-wide logs and never clears the shared system log buffer.
param(
    [ValidateSet("V", "D", "I", "W", "E", "F")]
    [string]$Level = "D",
    [switch]$DumpOnly,
    [int]$Tail = 100
)

$ErrorActionPreference = "Stop"
. "$PSScriptRoot\common.ps1"

$adb = Get-AdbPath
$serial = Assert-DeviceConnected -Adb $adb
$appPid = Get-LazyScrollPid -Adb $adb

if (-not $appPid) {
    throw "com.lazyscroll.app is not currently running. Launch it first with scripts\launch.ps1."
}

Write-Host "Monitoring ONLY com.lazyscroll.app (PID $appPid, level >= $Level) on $serial" -ForegroundColor Cyan
if ($DumpOnly) {
    & $adb -s $serial logcat -d --pid=$appPid -v threadtime "*:$Level" | Select-Object -Last $Tail
} else {
    Write-Host "Press Ctrl+C to stop." -ForegroundColor DarkGray
    & $adb -s $serial logcat --pid=$appPid -v threadtime "*:$Level"
}
