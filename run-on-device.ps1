param(
    [switch]$SkipBuild
)

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$sdkPath = "C:\Users\dhars\AppData\Local\Android\Sdk"
$adbPath = Join-Path $sdkPath "platform-tools\adb.exe"

if (-not (Test-Path $adbPath)) {
    throw "adb was not found at $adbPath. Install Android SDK Platform-Tools from Android Studio."
}

Set-Location $projectRoot

Write-Host "Checking connected Android devices..."
& $adbPath devices

if (-not $SkipBuild) {
    Write-Host "Building and installing the debug app..."
    & .\gradlew.bat installDebug
} else {
    $apkPath = Join-Path $projectRoot "app\build\outputs\apk\debug\app-debug.apk"
    if (-not (Test-Path $apkPath)) {
        throw "No debug APK found at $apkPath. Run without -SkipBuild first."
    }
    Write-Host "Installing existing debug APK..."
    & $adbPath install -r $apkPath
}

Write-Host "Launching Kashta-Kala..."
& $adbPath shell monkey -p com.kashtakala.app -c android.intent.category.LAUNCHER 1
