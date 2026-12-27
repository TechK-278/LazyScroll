# Launches LazyScroll's MainActivity cleanly without clearing app data or killing the service.
$ErrorActionPreference = "Stop"
. "$PSScriptRoot\common.ps1"

$adb = Get-AdbPath
$serial = Assert-DeviceConnected -Adb $adb

Write-Host "Launching $Script:LazyScrollMainActivity on $serial..." -ForegroundColor Cyan
& $adb -s $serial shell am start -n $Script:LazyScrollMainActivity
if ($LASTEXITCODE -ne 0) {
    throw "Failed to launch LazyScroll."
}

Start-Sleep -Milliseconds 800
$appPid = Get-LazyScrollPid -Adb $adb
if ($appPid) {
    Write-Host "LazyScroll running (PID $appPid)." -ForegroundColor Green
} else {
    Write-Host "Launch sent, PID not detected yet." -ForegroundColor Yellow
}
