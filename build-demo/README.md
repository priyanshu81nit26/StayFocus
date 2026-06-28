# LearnGate Demo Build

This is the first runnable Firebase-backed Android demo of LearnGate.

It contains:

- `android/` - Kotlin + Jetpack Compose Android app.
- `firebase/` - Firestore rules, indexes, and TypeScript Cloud Functions.
- `puzzles/` - source puzzle-bank notes grouped by difficulty.

Current testing mode does not require Cloud Functions or Firebase Blaze. The app
uses Firebase Auth + Firestore and falls back to local challenge questions when
Functions are unavailable.

## Quick Start

Build:

```powershell
cd D:\playstoreAPP\build-demo\android

$env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$gradle = Join-Path $env:LOCALAPPDATA 'Gradle\gradle-8.7\bin\gradle.bat'

& $gradle :app:assembleDebug --stacktrace
```

Install and launch on an ADB-connected Android phone:

```powershell
$adb = Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'
$apk = 'D:\playstoreAPP\build-demo\android\app\build\outputs\apk\debug\app-debug.apk'

& $adb install -r $apk
& $adb shell monkey -p app.learngate 1
```

For the full step-by-step guide, read `SETUP.md`.
