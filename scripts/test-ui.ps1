# Builds and runs non-destructive instrumented UI tests on the connected device.
# IMPORTANT: Does NOT use `connectedDebugAndroidTest` because AGP uninstalls
# com.lazyscroll.app afterwards. Instead installs the test APK via `adb install -r`
# and runs `am instrument` directly so app data and Accessibility Service stay intact.
param(
    [switch]$SkipBuild,
    [string]$TestClass
)

$ErrorActionPreference = "Stop"
. "$PSScriptRoot\common.ps1"

$adb = Get-AdbPath
$serial = Assert-DeviceConnected -Adb $adb

if (-not $SkipBuild) {
    & "$PSScriptRoot\build.ps1" -WithAndroidTestApk
}

$testApk = Join-Path $Script:ProjectRoot "app\build\outputs\apk\androidTest\debug\app-debug-androidTest.apk"
if (-not (Test-Path $testApk)) {
    throw "Test APK not found at $testApk"
}

Write-Host "Installing androidTest APK via 'adb install -r' (does NOT touch app data)..." -ForegroundColor Cyan
& $adb -s $serial install -r $testApk
if ($LASTEXITCODE -ne 0) {
    throw "Failed to install test APK."
}

$instrumentArgs = @("-s", $serial, "shell", "am", "instrument", "-w")
if ($TestClass) {
    $instrumentArgs += @("-e", "class", $TestClass)
}
$instrumentArgs += "$Script:LazyScrollTestPackage/$Script:LazyScrollTestRunner"

Write-Host "Running instrumented tests for $Script:LazyScrollPackage..." -ForegroundColor Cyan
Write-Host "Note: Android's am instrument stops the target process when finished; verify ScrollAccessibilityService stays bound afterward." -ForegroundColor Yellow
& $adb @instrumentArgs
if ($LASTEXITCODE -ne 0) {
    throw "Instrumentation command failed."
}
