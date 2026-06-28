# LearnGate Demo Build Setup

This guide is for the first runnable Android demo in:

```text
D:\playstoreAPP\build-demo
```

Current testing mode uses Firebase Auth + Firestore and runs the challenge flow
with local fallback questions when Cloud Functions are not deployed. That lets
you test the Android app on a real phone without upgrading Firebase to Blaze.

Current Firebase project:

```text
fuckmedaddy-b3fc5
```

No `.env` file is required for the Android demo. The important local Firebase
file is:

```text
D:\playstoreAPP\build-demo\android\app\google-services.json
```

Do not commit `google-services.json`.

## 1. Installed Tools On This Machine

These are already prepared on this PC:

| Tool | Current path / command |
| --- | --- |
| Android Studio | `C:\Program Files\Android\Android Studio` |
| Android SDK | `C:\Users\HP\AppData\Local\Android\Sdk` |
| ADB | `C:\Users\HP\AppData\Local\Android\Sdk\platform-tools\adb.exe` |
| Gradle | `C:\Users\HP\AppData\Local\Gradle\gradle-8.7\bin\gradle.bat` |
| JDK | `C:\Program Files\Android\Android Studio\jbr` |
| Firebase CLI | use `npx.cmd -y firebase-tools@latest ...` |

PowerShell can block `.ps1` shims, so use `.cmd` versions:

```powershell
npm.cmd --version
npx.cmd -y firebase-tools@latest --version
```

## 2. Firebase Setup

Already completed:

- Firebase CLI is authenticated.
- Firebase project is selected in `firebase/.firebaserc`.
- Android Firebase app was created with package name `app.learngate`.
- `google-services.json` was downloaded into the Android app.
- Firestore rules and indexes were deployed.

Still required in Firebase Console for sign-up/sign-in:

1. Open Firebase Console.
2. Go to `Authentication > Sign-in method`.
3. Enable `Email/Password`.
4. Make sure Firestore Database exists.

## 3. Cloud Functions Status

Cloud Functions are not deployed for this test build because Firebase requires
the Blaze plan for Functions and Artifact Registry.

That is okay for the current phone demo:

- The app tries Cloud Functions first for challenge generation.
- If Functions are unavailable, it falls back to local questions.
- Local challenge validation now happens on-device.
- Activity logging and leaderboard cloud calls are best-effort.

Deploy Functions later only when you are ready for real customer testing.

## 4. Build The APK

Run from PowerShell:

```powershell
cd D:\playstoreAPP\build-demo\android

$env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$gradle = Join-Path $env:LOCALAPPDATA 'Gradle\gradle-8.7\bin\gradle.bat'

& $gradle :app:assembleDebug --stacktrace
```

APK output:

```text
D:\playstoreAPP\build-demo\android\app\build\outputs\apk\debug\app-debug.apk
```

## 5. Run Tests

```powershell
cd D:\playstoreAPP\build-demo\android

$env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$gradle = Join-Path $env:LOCALAPPDATA 'Gradle\gradle-8.7\bin\gradle.bat'

& $gradle :app:testDebugUnitTest --stacktrace
```

## 6. Connect A Samsung Device For ADB

On the phone:

1. Enable `Developer options`.
2. Enable `USB debugging`.
3. Connect the phone with USB-C.
4. Keep the phone unlocked.
5. Accept the `Allow USB debugging?` popup.
6. Choose `Always allow from this computer`.
7. USB mode can stay as `Transferring files / Android Auto`.
8. `USB controlled by` can stay as `This phone / This device`.

Check from PowerShell:

```powershell
$adb = Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'
& $adb devices -l
```

Expected:

```text
RZGL404S4FM    device ...
```

If it says `unauthorized`, accept the popup on the phone.
If it is blank, revoke USB debugging authorizations on the phone, toggle USB
debugging off/on, and reconnect.

For local debug testing, Usage Access can also be granted through ADB:

```powershell
$adb = Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'
& $adb shell appops set app.learngate GET_USAGE_STATS allow
& $adb shell appops get app.learngate GET_USAGE_STATS
```

Expected:

```text
GET_USAGE_STATS: allow
```

## 7. Install And Launch

```powershell
$adb = Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'
$apk = 'D:\playstoreAPP\build-demo\android\app\build\outputs\apk\debug\app-debug.apk'

& $adb install -r $apk
& $adb shell monkey -p app.learngate 1
```

If install fails because an old app has a different signature:

```powershell
& $adb uninstall app.learngate
& $adb install $apk
& $adb shell monkey -p app.learngate 1
```

## 8. First Demo Test Flow

Use the physical Samsung device for the first demo because Usage Access and app
foreground detection are easier to verify on real hardware.

1. Launch LearnGate.
2. Create a parent account with email/password.
3. Set a 4-6 digit parent PIN.
4. Add a child profile.
5. Continue with default blocked apps.
6. Grant Usage Access when Android settings opens.
7. Enable Device Admin only if you want to test tamper protection.
8. Finish setup and reach the dashboard.
9. Open a blocked app, for example YouTube if installed.
10. LearnGate should show the challenge overlay.
11. Solve the local fallback questions.
12. Choose `Yes, Open`.
13. Confirm temporary access works.
14. Try wrong answers to confirm the lockout screen.

Local fallback answers:

```text
7 x 8 = 56
15 + 28 = 43
100 / 4 = 25
```

Default blocked package names:

```text
com.instagram.android
com.google.android.youtube
com.zhiliaoapp.musically
com.snapchat.android
```

If those apps are not installed, open LearnGate settings after setup and select
an installed app to block.

## 9. Firebase Commands Used

Deploy Firestore rules and indexes:

```powershell
cd D:\playstoreAPP\build-demo\firebase
npx.cmd -y firebase-tools@latest deploy --only firestore:rules,firestore:indexes --project fuckmedaddy-b3fc5
```

Compile Functions locally:

```powershell
cd D:\playstoreAPP\build-demo\firebase\functions
npm.cmd install
npm.cmd run build
```

Do not deploy Functions until the Firebase project is upgraded to Blaze:

```powershell
cd D:\playstoreAPP\build-demo\firebase
npx.cmd -y firebase-tools@latest deploy --only functions --project fuckmedaddy-b3fc5
```

## 10. Verification Done

Completed on this machine:

- Firebase Android app configured.
- `google-services.json` downloaded.
- Firestore rules/indexes deployed.
- Android debug APK built successfully.
- Android debug unit tests passed.
- Samsung device connected through ADB.
- APK installed successfully.
- App launched successfully as `app.learngate/.ui.MainActivity`.
- Instagram test launches LearnGate challenge overlay.
- One-minute session pass expiry is handled by the local monitor.

Last APK:

```text
D:\playstoreAPP\build-demo\android\app\build\outputs\apk\debug\app-debug.apk
```
