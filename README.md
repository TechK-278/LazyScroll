# LazyScroll

> **Scroll without lifting a finger.**

A lightweight, privacy-first, offline native Android app that lets you navigate **Instagram Reels**, **YouTube Shorts**, **Facebook Reels**, **Snapchat Spotlight**, and other vertical video apps using your physical **volume buttons**.

## Problem & Solution

Watching short-form vertical videos while lying in bed or holding your phone one-handed makes repeated thumb swiping tiring. **LazyScroll** uses Android's `AccessibilityService` (`onKeyEvent` + `dispatchGesture`) to translate physical button presses into smooth vertical swipe gestures — with **no root access**, **no app modifications**, **no private APIs**, **no external hardware required**, and **zero internet permission**.

## Key Features

- **Default Volume Button Navigation**
  - Single press **Volume Down** → Swipe Up (Next video)
  - Single press **Volume Up** → Swipe Down (Previous video)
  - Long press **Volume Down / Up** → Decrease / Increase normal media volume
  - Reverse direction anytime (globally or per app)
- **Smart Button State Machine**
  - Single, optional double-press (disabled by default for zero lag), and long-press detection
  - Handles key repeats, cancelled events, simultaneous button presses (preserves screenshot combos), and app switches mid-press
  - Safety guards for incoming/active phone calls and locked screens
- **Dynamic Swipe Gesture Engine**
  - Calculates coordinates dynamically from usable screen bounds (respects status bars, cutouts, gesture bars, and orientation)
  - Configurable swipe distance, duration, horizontal anchor, and cooldown
  - Slow / Normal / Fast presets + interactive preview & live gesture test
- **Application Manager & Modes**
  - Dynamically lists installed launchable apps with icons and compatibility hints
  - **App-wide mode** (recommended) and experimental **Smart mode** (passes normal volume when uncertain)
  - Per-app overrides for direction, duration, distance, and single-press actions
- **Test Playground**
  - 12-card vertical feed inside the app with live in-memory diagnostics (last button, press type, action, gesture status, response time)
- **Productivity & Night Comfort**
  - **Sleep Timer** with circular countdown, Pause/Resume/Cancel, and optional expiry notification
  - **Bed Mode** calm nighttime preset
  - **Quick Settings Tile** (`LazyScrollTileService`) for one-tap enable/pause
  - **Local Analytics** powered by Room (opt-in only, disabled by default, anonymous global daily counts — **no `packageName` stored**, 30-day automatic retention purge on startup and writes, clear/disable anytime)
- **Optional Advanced Features (Isolated)**
  - **Bluetooth Remote / External HID Key Mapping** with button-learning interface (no extra Bluetooth permission needed)
  - **Head Gesture Control (Experimental)** on-device CameraX + ML Kit Face Detection in-app demo & calibration (frames never stored or uploaded)

## Technology Stack

| Layer | Technology |
|---|---|
| Language | Kotlin `2.2.20` |
| UI | Jetpack Compose (`BOM 2025.12.01`), Material Design 3 |
| Navigation | Navigation Compose `2.9.5` |
| State | MVVM, ViewModel, `StateFlow`, Kotlin Coroutines `1.10.2` |
| Local Preferences | DataStore Preferences `1.1.7` |
| Local Analytics DB | Room `2.8.1` (KSP `2.2.20-2.0.4`) |
| Core Platform APIs | `AccessibilityService`, `GestureDescription`, `TileService`, `AudioManager` |
| Optional ML/Camera | CameraX `1.5.0` + ML Kit Face Detection `16.1.7` |
| Build | Gradle `8.14` Kotlin DSL + Version Catalog, AGP `8.11.1` |
| SDK Levels | `minSdk 24` (Android 7.0) · `compileSdk / targetSdk 36` (Android 16) |

## Quick Build Commands

### Windows (PowerShell / CMD)
```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
```

### Linux / macOS
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew lintDebug
```

Expected debug APK output:
```
app/build/outputs/apk/debug/app-debug.apk
```

See [SETUP_WINDOWS.md](SETUP_WINDOWS.md) for step-by-step installation on Windows and real-device setup.

## Permission Setup

1. Open **LazyScroll** and complete the 3-page onboarding.
2. Read the **Accessibility Access** disclosure and check the consent box.
3. Tap **Enable Accessibility Service** → **Installed apps / Downloaded services** → **LazyScroll Button Scrolling** → turn **ON**.
4. *(Android 13+ sideload tip)* If greyed out as *Restricted setting*, open Android **App Info → LazyScroll → ⋮ → Allow restricted settings**, then return to Accessibility Settings.
5. Return to LazyScroll — status automatically refreshes.

- **Privacy rules:** Zero network permissions (`INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`, `CHANGE_NETWORK_STATE` blocked via `tools:node="remove"`), `android:allowBackup="false"`, and `canRetrieveWindowContent="false"`. See [PRIVACY_RULES.md](PRIVACY_RULES.md) and [PRIVACY_AUDIT.md](PRIVACY_AUDIT.md).
- **Retention timing note:** Because LazyScroll uses zero background polling/WorkManager, expired analytics rows (>30 days) are purged automatically on the next app launch or swipe write — rows created before a >30-day inactive period remain locally until then.

## Documentation Index

- [ARCHITECTURE.md](ARCHITECTURE.md) — Component design, data flow, button state machine & Mermaid diagrams
- [SETUP_WINDOWS.md](SETUP_WINDOWS.md) — Windows environment, USB debugging & physical device testing
- [PRIVACY_POLICY.md](PRIVACY_POLICY.md) — Offline-first privacy disclosures
- [PRIVACY_RULES.md](PRIVACY_RULES.md) — Permanent mandatory privacy rules
- [SECURITY.md](SECURITY.md) — Threat model & release hardening notes
- [PRIVACY_AUDIT.md](PRIVACY_AUDIT.md) — Detailed audit findings & verification matrix
- [FINAL_RELEASE_CHECKLIST.md](FINAL_RELEASE_CHECKLIST.md) — Personal use, beta, and Play Store checklists
- [CHANGELOG.md](CHANGELOG.md) — Release notes for V1.0.0
- [PLAY_STORE_GUIDE.md](PLAY_STORE_GUIDE.md) — Listing copy, Accessibility API notes & release signing instructions
- [TEST_REPORT.md](TEST_REPORT.md) — Actual automated test results & 20-case verification checklist
- [PROJECT_PROGRESS.md](PROJECT_PROGRESS.md) — Phase-by-phase tracking
- [IMPLEMENTATION_PLAN.md](IMPLEMENTATION_PLAN.md) — Original plan & technical decisions
- [CONTINUE.md](CONTINUE.md) — Instructions for resuming development in another session
- [AGENTS.md](AGENTS.md) / [CONTRIBUTING.md](CONTRIBUTING.md) — Permanent Git & privacy workflow rules

## Known Limitations

- **Single-package multi-screen apps:** Instagram (Reels/Chats/Stories) and YouTube (Shorts/Normal video) share one package name. Smart Mode is experimental; when uncertain, LazyScroll restores normal volume control.
- **Android 16 sensitive views:** `dispatchGesture()` may be rejected on OS-marked sensitive views because LazyScroll intentionally does not falsely set `android:isAccessibilityTool="true"`.
- **Cross-app head gestures:** Android restricts silent background camera access across third-party apps; Head Gesture Control is provided as an explicit in-app demo & calibration session.
- **Bluetooth remotes:** Some shutter remotes emit only volume/mouse signals and do not expose unique key codes.
- **Hardware testing:** Verify physical button behavior directly on an Android phone (see `TEST_REPORT.md`).

## Future Improvements

- Optional Android App Shortcuts for quick toggle / Test Playground
- Tasker / automation broadcast integration (opt-in)
- Export/import settings JSON backup
- Improved per-app heuristics tested across popular OEM Android skins
