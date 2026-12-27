# LazyScroll — Implementation Plan

> Tagline: **Scroll without lifting a finger.**  
> Package: `com.lazyscroll.app` | Min SDK: 24 (Android 7.0) | Compile/Target SDK: 36 (Android 16)

## 1. Environment Summary

| Component | Detected Value |
|---|---|
| OS | Windows (PowerShell) |
| JDK | OpenJDK 21.0.8 LTS (`C:\Program Files\Eclipse Adoptium\jdk-21.0.8.9-hotspot`) |
| Android SDK | `C:\Users\krushn\AppData\Local\Android\Sdk` |
| Installed Platforms | `android-36`, `android-36.1` |
| Installed Build Tools | `35.0.0`, `36.1.0` |
| Cached Gradle | `gradle-8.14-all` |
| Cached AGP / Kotlin | AGP `8.11.1`, `8.13.1` / Kotlin `2.2.20` |
| System Images | `android-34` (google_apis x86_64), `android-36` (google_apis_playstore x86_64) |
| Connected Devices / AVDs | None currently configured |
| Android Studio | Not installed (building via Gradle CLI) |

## 2. Technology Stack & Versions

- **Gradle**: 8.14 (Kotlin DSL + Version Catalog `gradle/libs.versions.toml`)
- **AGP**: `8.11.1` (officially validated with Kotlin `2.2.20` and supports `compileSdk 36`)
- **Kotlin**: `2.2.20` + Compose Compiler Plugin `2.2.20`
- **KSP**: `2.2.20-2.0.4`
- **Jetpack Compose BOM**: `2025.12.01` (Compose UI 1.10.x, Material 3 1.4.x)
- **Material Icons Extended**: managed by Compose BOM
- **AndroidX Core KTX**: `1.17.0`
- **Core SplashScreen**: `1.2.0`
- **Activity Compose**: `1.11.0`
- **Lifecycle**: `2.9.4` (`runtime-ktx`, `runtime-compose`, `viewmodel-compose`)
- **Navigation Compose**: `2.9.5`
- **DataStore Preferences**: `1.1.7`
- **Room**: `2.8.1` (`room-runtime`, `room-ktx`, `room-compiler`) — used for genuine structured local analytics
- **Coroutines**: `1.10.2`
- **Testing**: JUnit `4.13.2`, `kotlinx-coroutines-test` `1.10.2`, AndroidX Test Ext JUnit `1.3.0`, Espresso `3.7.0`, Compose UI Test
- **Optional (Phase 7)**: CameraX + bundled ML Kit Face Detection (offline, no internet required)

## 3. Architecture Overview

MVVM + Clean Separation of Concerns without unnecessary DI boilerplate (manual `AppContainer` in `LazyScrollApplication` — easy to read and beginner-friendly):

```
com.lazyscroll.app/
├── LazyScrollApplication.kt     # Application class + AppContainer + Process Lifecycle hooks
├── MainActivity.kt              # Edge-to-edge Activity + SplashScreen + Theme + NavHost
├── core/
│   ├── constants/               # Known apps, defaults, timing bounds
│   ├── model/                   # Pure Kotlin enums/data models (shared across layers)
│   └── utils/                   # Accessibility helper, screen metrics, formatting, call state
├── data/
│   ├── preferences/             # DataStore repository (settings, mappings, per-app configs, bluetooth)
│   ├── database/                # Room database, entities, DAOs for local analytics
│   ├── apps/                    # Installed apps scanner (respecting <queries>)
│   └── repository/              # Unified SettingsRepository & AnalyticsRepository
├── engine/
│   ├── ButtonEventProcessor.kt  # Deterministic state machine (single, double, long press, repeats, cancel)
│   ├── GestureEngine.kt         # Dynamic coordinate calculation & AccessibilityService.dispatchGesture()
│   ├── ForegroundAppDetector.kt # App-wide + experimental Smart Mode heuristic detector
│   ├── VolumeController.kt      # AudioManager media volume stepping
│   ├── TimerManager.kt          # Coroutine-based sleep timer with pause/resume/cancel
│   └── GestureConfiguration.kt  # Immutable in-memory snapshot for zero-IO hot path in onKeyEvent()
├── service/
│   ├── ScrollAccessibilityService.kt  # Core AccessibilityService
│   ├── LazyScrollTileService.kt       # Quick Settings TileService
│   └── ServiceStateBus.kt             # Lightweight StateFlow bridge between service & UI
├── optional/
│   ├── bluetooth/               # External HID key mapping & learning helper
│   └── headgesture/             # Feature-flagged CameraX + ML Kit head-tilt controller (in-app demo & calibration)
├── viewmodel/
│   └── MainViewModel.kt         # Shared + scoped ViewModels emitting immutable UiState
└── ui/
    ├── theme/                   # Material 3 dark/light themes, accent colors, typography, spacing
    ├── components/              # Reusable cards, sliders, power button, status badge, bottom sheets
    ├── navigation/              # Routes, BottomNavBar, NavGraph
    ├── onboarding/              # 3-page onboarding flow
    ├── permissions/             # Accessibility permission disclosure & consent screen
    ├── home/                    # Home dashboard
    ├── apps/                    # Application manager & app-specific config screen
    ├── controls/                # Volume button customisation screen + action bottom sheet
    ├── gestures/                # Gesture settings & interactive swipe preview
    ├── playground/              # 12-card vertical test feed + live diagnostics
    ├── timer/                   # Sleep timer screen
    ├── analytics/               # Local usage stats & Canvas charts
    ├── settings/                # Settings, Bed Mode preset, Privacy Policy, About
    └── help/                    # Help & troubleshooting
```

## 4. Technical Limitations & Policy Notes

1. **No `INTERNET` permission** — app runs 100% offline.
2. **Package visibility (Android 11+)** — uses targeted `<queries>` for short-video/social apps and launcher intent (`ACTION_MAIN` / `CATEGORY_LAUNCHER`) so users can select any compatible app without relying solely on hardcoded packages. Note: `QUERY_ALL_PACKAGES` is avoided unless genuinely required; querying `Intent(ACTION_MAIN).addCategory(CATEGORY_LAUNCHER)` works cleanly on Android 11+ for listing launchable user apps!
3. **Android 16 (API 36) `accessibilityDataSensitive` hardening** — `dispatchGesture()` may be blocked on views marked sensitive unless `android:isAccessibilityTool="true"`. Per prompt requirements, LazyScroll does **not** falsely declare itself as a dedicated disability accessibility tool (`isAccessibilityTool` is NOT set to true). This is documented in Help & Play Store Guide.
4. **Smart Mode** — experimental heuristic using package + className + limited view metadata (without storing or logging any screen text/content). Defaults to passing normal volume events when uncertain.
5. **Head Gesture Control** — Android restricts background camera access; cross-app camera usage has strict foreground-service restrictions on Android 14+. Kept isolated behind a dedicated screen with explicit start/stop, visible camera indicator, and clear explanation.
6. **Hardware testing** — no physical Android device or AVD is currently attached; unit tests, lint, Compose compilation, and APK generation will be verified locally, and physical-device test items will be clearly marked as pending manual verification.

## 5. Phased Execution Order

- **Phase 0**: Environment & planning docs ✅
- **Phase 1**: Project foundation (Gradle wrapper, Version Catalog, Manifest, Theme, Navigation, DataStore, Room)
- **Phase 2**: Core scrolling engine (AccessibilityService, ButtonEventProcessor, GestureEngine, ForegroundAppDetector, VolumeController, Test Playground, Permission Setup) → **MVP Debug APK milestone**
- **Phase 3**: Complete UI/UX (Splash, Onboarding, Home, App Manager, Controls, Settings, Branding & Adaptive Icon)
- **Phase 4**: Smart button controls (double press, long press, custom mappings, app-specific configs, interactive gesture preview)
- **Phase 5**: Productivity features (Sleep timer, Bed mode, Quick Settings tile, Local analytics + charts, Help & Troubleshooting, Privacy policy)
- **Phase 6**: Reliability & optimization (orientation handling, call state guard, screen lock guard, conflict hint, in-memory snapshot, lifecycle safety)
- **Phase 7**: Optional advanced features (Bluetooth remote key learning, Head Gesture calibration & detector)
- **Phase 8**: Testing & bug fixing (JUnit tests for state machine, gesture math, timer, foreground detector; lintDebug; fix issues)
- **Phase 9**: Final build & complete documentation
