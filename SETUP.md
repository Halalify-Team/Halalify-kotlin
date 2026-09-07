# Local dev setup (Windows)

Local environment for building **Halalify-kotlin** on an emulator and doing UI work.
UI code is Jetpack Compose, entry point `app/src/main/java/com/halalify/kotlin/ui/HalalifyApp.kt`.

## Toolchain (already installed on this machine)

| Tool | Version | Location |
|---|---|---|
| JDK | Temurin 17 | `C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot` |
| Android SDK | — | `%LOCALAPPDATA%\Android\Sdk` |
| Platform | android-36 (compile/target SDK 36, min 24) | |
| Build-tools | 36.0.0 | |
| NDK | 26.3.11579264 | required by `native/` C++ module |
| CMake | 3.22.1 | |
| Emulator | 37.x | |
| AVD | `Halalify_Pixel7_API36` (Pixel 7, API 36, google_apis, x86_64) | `%USERPROFILE%\.android\avd` |

User environment variables set: `ANDROID_HOME`, `ANDROID_SDK_ROOT` = `%LOCALAPPDATA%\Android\Sdk`,
`JAVA_HOME` = the JDK 17 path above. `PATH` includes `%JAVA_HOME%\bin`,
`%ANDROID_HOME%\platform-tools`, `%ANDROID_HOME%\emulator`, `%ANDROID_HOME%\cmdline-tools\latest\bin`.

`local.properties` (git-ignored) holds `sdk.dir=%LOCALAPPDATA%\Android\Sdk`. No other secrets,
API keys, `google-services.json`, or keystore are needed — the `release` build reuses the debug signing config.

## Optional: PowerShell profile helpers

Add to `$PROFILE` so a new shell has the SDK on PATH and a one-word emulator launcher:

```powershell
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:JAVA_HOME    = "C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot"
$env:Path = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\emulator;$env:ANDROID_HOME\cmdline-tools\latest\bin;$env:Path"

function Start-Halalify-Emulator {
    Start-Process "$env:ANDROID_HOME\emulator\emulator.exe" `
        -ArgumentList '-avd','Halalify_Pixel7_API36','-gpu','host'
}
Set-Alias emu Start-Halalify-Emulator
```

## Start the emulator (one command)

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -avd Halalify_Pixel7_API36 -gpu host
```

Cold boot (ignore saved snapshot) if it ever gets into a bad state: add `-no-snapshot-load`.
Wipe it back to factory: add `-wipe-data`.

Wait until it is ready:

```powershell
adb wait-for-device
adb shell "while [[ -z $(getprop sys.boot_completed) ]]; do sleep 1; done"
adb devices
```

## Build

Run from the repo root. First run compiles the `native/` C++ for four ABIs and is slow (~10 min);
later incremental builds are seconds.

```powershell
.\gradlew.bat :app:assembleDebug --stacktrace
```

APK output: `app\build\outputs\apk\debug\app-debug.apk`

Unit tests (same as CI):

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

## Install + launch on the emulator

```powershell
.\gradlew.bat :app:installDebug
adb shell am start -n com.halalify.kotlin/.MainActivity
```

Or skip Gradle and install the built APK directly:

```powershell
adb install -r -d app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.halalify.kotlin/.MainActivity
```

Uninstall:

```powershell
adb uninstall com.halalify.kotlin
```

## Logs (filtered to the app)

By process name:

```powershell
adb logcat --pid=$(adb shell pidof -s com.halalify.kotlin)
```

Crashes / warnings only, keep scrollback:

```powershell
adb logcat *:W | Select-String "com.halalify.kotlin|AndroidRuntime|FATAL"
```

Clear the buffer before a repro:

```powershell
adb logcat -c
```

## Screenshot the running emulator

```powershell
adb exec-out screencap -p > halalify.png
```

Record a screen video (Ctrl+C to stop, then pull):

```powershell
adb shell screenrecord /sdcard/halalify.mp4
adb pull /sdcard/halalify.mp4
```

## Fast UI iteration loop

```powershell
.\gradlew.bat :app:installDebug ; adb shell am start -n com.halalify.kotlin/.MainActivity ; adb exec-out screencap -p > halalify.png
```

## Notes for this app on an emulator

The debug build installs, launches, and the Compose UI renders normally on the emulator.
Runtime features that need real hardware or specific grants behave partially:

- **Screen capture** (`MediaProjection`) and the **display-over-other-apps** overlay work but the
  system-overlay blur can look different from a physical device.
- **DNS filtering** (`VpnService`) — the emulator will show the VPN consent dialog; DNS routing is limited.
- **Playback-audio monitor** needs `RECORD_AUDIO` granted at runtime.

None of that blocks UI work on the home/settings screens.

## Keeping `ui/rayen-refresh` current with `main`

Rebase your branch on the latest `main` (keeps history linear):

```powershell
git fetch origin
git rebase origin/main
# resolve conflicts if any, then:
git rebase --continue
git push --force-with-lease
```

Prefer `merge` instead if you dislike rebasing:

```powershell
git fetch origin
git merge origin/main
git push
```

### When a teammate touched the same files

Conflicts surface during `rebase`/`merge`. For this repo the UI lives almost entirely in one large
file (`app/src/main/java/com/halalify/kotlin/ui/HalalifyApp.kt`), so overlap is likely if someone
else is also doing UI work.

1. `git status` lists the conflicted files.
2. Open each, find the `<<<<<<< / ======= / >>>>>>>` markers. Top half is your change, bottom half is
   theirs (or vice-versa under merge). Keep both intents where possible — don't just pick a side.
3. `.\gradlew.bat :app:assembleDebug` to confirm it still compiles.
4. `git add <file>` then `git rebase --continue` (or `git commit` for a merge).
5. Coordinate early: if you know a teammate is editing `HalalifyApp.kt`, rebase often (daily) so
   conflicts stay small, or agree to split the UI into smaller files first.
