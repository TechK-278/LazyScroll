# Updates LazyScroll on the connected device using `adb install -r` ONLY.
# Never uninstalls the app and never clears user data or Accessibility settings.
param(
    [switch]$SkipBuild,
    [switch]$Launch
)

$ErrorActionPreference = "Stop"
. "$PSScriptRoot\common.ps1"

$adb = Get-AdbPath
$serial = Assert-DeviceConnected -Adb $adb
Write-Host "Target device: $serial" -ForegroundColor Cyan

if (-not $SkipBuild) {
    & "$PSScriptRoot\build.ps1"
}

$apk = Join-Path $Script:ProjectRoot "app\build\outputs\apk\debug\app-debug.apk"
if (-not (Test-Path $apk)) {
    throw "Debug APK not found at $apk. Run scripts\build.ps1 first."
}

Write-Host "Installing update via 'adb install -r' (preserves app data)..." -ForegroundColor Cyan
& $adb -s $serial install -r $apk
if ($LASTEXITCODE -ne 0) {
    throw "adb install -r failed with exit code $LASTEXITCODE"
}

Write-Host "LazyScroll updated successfully (existing data preserved)." -ForegroundColor Green

if ($Launch) {
    & "$PSScriptRoot\launch.ps1"
}
