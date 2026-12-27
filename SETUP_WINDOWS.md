# Windows Setup Guide — LazyScroll

This guide walks you through setting up, building, installing, and testing **LazyScroll** on Windows (using either **VS Code** or **Android Studio**).

## 1. Install Compatible Java (JDK 17 or 21)

LazyScroll compiles with **Java 17 bytecode** and works with **JDK 17** or **JDK 21 LTS** (Eclipse Temurin recommended).

1. Download Temurin JDK 21 or 17 for Windows x64 from <https://adoptium.net/>.
2. Install with **"Set JAVA_HOME variable"** checked.
3. Verify in PowerShell:
   ```powershell
   java -version
   echo $env:JAVA_HOME
   ```

## 2. Install Android Studio & Android SDK

1. Download **Android Studio** from <https://developer.android.com/studio>.
2. During setup, install:
   - **Android SDK Platform 36** (Android 16)
   - **Android SDK Build-Tools 35.0.0** or **36.1.0**
   - **Android SDK Platform-Tools** (`adb`)
   - **Android SDK Command-line Tools**

## 3. Configure Environment Variables (Optional but Recommended)

Set in Windows *Edit the system environment variables*:

- `ANDROID_HOME`: `C:\Users\<YourUsername>\AppData\Local\Android\Sdk`
- Add to `Path`: `%ANDROID_HOME%\platform-tools`

## 4. Configure `local.properties`

Create (or verify) `local.properties` in the project root (already ignored by `.gitignore`):

```properties
sdk.dir=C\:\\Users\\<YourUsername>\\AppData\\Local\\Android\\Sdk
```

## 5. Build & Test via Gradle CLI (PowerShell)

From `e:\Coding Life\Project\LazyScroll`:

```powershell
# Build debug APK
.\gradlew.bat assembleDebug

# Run unit tests
.\gradlew.bat testDebugUnitTest

# Run Android Lint checks
.\gradlew.bat lintDebug
```

The generated debug APK will be located at:

```
app\build\outputs\apk\debug\app-debug.apk
```

## 6. Connect a Physical Android Phone (USB Debugging)

1. On your phone, open **Settings → About phone**.
2. Tap **Build number** 7 times to enable **Developer options**.
3. Open **Settings → System → Developer options** and enable **USB debugging**.
4. Connect your phone via USB and tap **Allow** on the RSA fingerprint prompt.
5. Verify connection in PowerShell:
   ```powershell
   adb devices
   ```

## 7. Install the APK

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Or copy `app-debug.apk` to your phone and open it to install.

## 8. Grant Accessibility Service Access

1. Open **LazyScroll**.
2. Complete onboarding and check the disclosure consent box.
3. Tap **Enable Accessibility Service**.
4. Go to **Installed apps / Downloaded services → LazyScroll Button Scrolling** and toggle it **ON**.
5. **Android 13+ sideload restriction:** If Android shows *"Restricted setting"* and blocks the toggle:
   - Open **Settings → Apps → LazyScroll**.
   - Tap the **⋮** menu (top right) → **Allow restricted settings**.
   - Return to **Accessibility Settings** and enable LazyScroll.

## 9. Testing Instructions

1. Inside LazyScroll, open **Home → Test Gestures** (Test Playground).
2. Press **Volume Down** → card scrolls to next page; verify Live Diagnostics shows `Completed`.
3. Press **Volume Up** → card scrolls back; hold either button → media volume changes.
4. Open **Apps** and ensure **Instagram** / **YouTube** are enabled.
5. Open **Instagram Reels** or **YouTube Shorts** and press Volume Down / Up.
6. Confirm normal volume control resumes when you switch to an unselected app (e.g. Chrome or Settings).

## 10. Opening in Android Studio

1. Launch Android Studio → **Open** → select `e:\Coding Life\Project\LazyScroll`.
2. Wait for Gradle Sync to finish.
3. Select your connected device (or create a Pixel AVD with API 34/36).
4. Click **Run ▶**.
