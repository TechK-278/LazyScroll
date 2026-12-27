param(
    [switch]$WithUnitTests,
    [switch]$WithLint,
    [switch]$WithAndroidTestApk
)

$ErrorActionPreference = "Stop"
. "$PSScriptRoot\common.ps1"

$tasks = @("assembleDebug")
if ($WithAndroidTestApk) { $tasks += "assembleDebugAndroidTest" }
if ($WithUnitTests)      { $tasks += "testDebugUnitTest" }
if ($WithLint)           { $tasks += "lintDebug" }

Push-Location $Script:ProjectRoot
try {
    Write-Host "Running Gradle tasks: $($tasks -join ', ')" -ForegroundColor Cyan
    & ".\gradlew.bat" @tasks --no-daemon
    if ($LASTEXITCODE -ne 0) {
        throw "Gradle build failed with exit code $LASTEXITCODE"
    }
    $apk = Join-Path $Script:ProjectRoot "app\build\outputs\apk\debug\app-debug.apk"
    if (Test-Path $apk) {
        $sizeMb = [math]::Round((Get-Item $apk).Length / 1MB, 2)
        Write-Host "APK ready: $apk ($sizeMb MB)" -ForegroundColor Green
    }
} finally {
    Pop-Location
}
