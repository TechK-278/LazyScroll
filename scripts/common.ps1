# Shared helpers for LazyScroll PowerShell dev/debug scripts.
# Strictly scoped to com.lazyscroll.app — never touches other apps or system settings.

$Script:LazyScrollPackage = "com.lazyscroll.app"
$Script:LazyScrollMainActivity = "com.lazyscroll.app/.MainActivity"
$Script:LazyScrollTestPackage = "com.lazyscroll.app.test"
$Script:LazyScrollTestRunner = "androidx.test.runner.AndroidJUnitRunner"
$Script:ProjectRoot = Split-Path -Parent $PSScriptRoot

function Get-AdbPath {
    $cmd = Get-Command adb -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }

    $candidates = @(
        "$env:ANDROID_HOME\platform-tools\adb.exe",
        "$env:ANDROID_SDK_ROOT\platform-tools\adb.exe",
        "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
    )
    foreach ($path in $candidates) {
        if ($path -and (Test-Path $path)) { return $path }
    }
    throw "adb.exe not found. Install Android Platform-Tools or set ANDROID_HOME."
}

function Assert-DeviceConnected {
    param([string]$Adb = (Get-AdbPath))
    $lines = & $Adb devices | Where-Object { $_ -match "\tdevice$" }
    if (-not $lines) {
        throw "No authorized Android device connected. Enable USB debugging and authorize this PC."
    }
    $serial = ($lines | Select-Object -First 1).Split("`t")[0].Trim()
    return $serial
}

function Get-LazyScrollPid {
    param([string]$Adb = (Get-AdbPath))
    $raw = & $Adb shell pidof $Script:LazyScrollPackage 2>$null
    if ($LASTEXITCODE -ne 0 -or [string]::IsNullOrWhiteSpace($raw)) { return $null }
    return ($raw.Trim().Split(" ") | Select-Object -First 1)
}
