# Changelog — LazyScroll

All notable changes to **LazyScroll** (`com.lazyscroll.app`) follow Conventional Commits 1.0.0.

## [1.1.0] — 2026-12-27

### Added
- Complete Material Design 3 UI/UX redesign with **Material You dynamic colours** (API 31+), **Follow System** default, **Light**, **Dark**, and **OLED Black** modes.
- Curated accent palette (`Monochrome`, `Sage Green`, `Ocean Blue`, `Terracotta`, `Graphite`, `Custom` hue) with legacy accent migration and pure-Kotlin HSL tonal math.
- Dedicated `AppearanceScreen` (`Settings → Appearance`) with miniature Light/Dark/System preview cards and live accent preview.
- Redesigned calm Home dashboard (138dp circular power toggle without continuous glow), native Settings-style Apps list, smartphone-illustrated Controls screen with collapsible Advanced timing, and reorganized Settings.
- `AppearanceThemeTest` (4 instrumented tests covering modes, OLED, custom hue, `1.5×` font scale, service non-interruption, and isolated DataStore persistence) and `ThemePreferencesTest` (WCAG AA contrast matrix).
- `EmulatorVisualPreviewTest` (emulator-only guard) generating 21 synthetic PNG previews in `docs/screenshots/`.

### Fixed
- Resolved both `ModifierParameter` lint warnings in `Components.kt` (`0` non-version lint findings).

## [1.0.0] — 2026-12-27

### Added
- Native Android app in Kotlin, Jetpack Compose, and Material Design 3 (`minSdk 24`, `compileSdk`/`targetSdk 36`).
- Core volume button scrolling via `AccessibilityService` (`onKeyEvent` + `dispatchGesture`): Volume Down → Next video, Volume Up → Previous video, Hold → Media volume adjust.
- Pure-Kotlin `ButtonEventProcessor` state machine (single, optional double, long press, key repeat suppression, cancellation, simultaneous button passthrough, mid-press app-switch reset).
- Dynamic usable-bounds `GestureEngine` with adjustable speed, distance, horizontal position, cooldown, presets, and interactive preview.
- Scoped installed-app manager (`<queries>`, no `QUERY_ALL_PACKAGES`) with App-wide mode, experimental Smart Mode, and per-app overrides.
- All 12 Compose screens: Splash, 3-page Onboarding, Accessibility Disclosure & Consent, Home Dashboard, App Manager, App Config, Button Controls, Gesture Settings, 12-card Test Playground with live in-memory diagnostics, Sleep Timer, Local Analytics, Settings, Help & Troubleshooting, and Privacy Policy.
- Quick Settings Tile (`LazyScrollTileService`) and Bed Mode nighttime preset.
- Optional Bluetooth HID remote key learning (no extra Bluetooth permission).
- Isolated optional CameraX + bundled ML Kit Head Gesture in-app demo & calibration screen.
- Privacy & Security Dashboard inside Settings with live permission/backup/network status, Clear Analytics, Reset Preferences, Delete All Local Data, and Disable LazyScroll.
- Reusable PowerShell dev/debug scripts (`scripts/*.ps1`) strictly scoped to `com.lazyscroll.app`.
- Full automated unit, privacy regression, and non-destructive instrumented UI test suites.
- Project documentation (`README.md`, `ARCHITECTURE.md`, `SETUP_WINDOWS.md`, `PRIVACY_POLICY.md`, `PRIVACY_RULES.md`, `SECURITY.md`, `PRIVACY_AUDIT.md`, `PLAY_STORE_GUIDE.md`, `TEST_REPORT.md`, `FINAL_RELEASE_CHECKLIST.md`, `AGENTS.md`, `CONTRIBUTING.md`).

### Privacy & Security Fixes
- Blocked `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`, and `CHANGE_NETWORK_STATE` via `tools:node="remove"` (stripping transitive permissions pulled in by ML Kit `datatransport`).
- Disabled cloud and device-transfer backups (`android:allowBackup="false"`, `backup_rules.xml`, `data_extraction_rules.xml`).
- Changed analytics to strict opt-in (`analyticsEnabled = false`) with explicit consent versioning (`analytics_consent_version = 1`) so legacy installs without explicit opt-in reset safely to disabled.
- Migrated local Room analytics schema **v1 → v2** (`MIGRATION_1_2`) from per-app `daily_app_usage` to anonymous global `daily_global_usage` (permanently dropping `packageName`).
- Added automatic 30-day retention purge on app startup and before writes.
- Hardened Head Gesture camera/executor release on Stop, `ON_PAUSE`/`ON_STOP`, and screen exit.
- Added `VIBRATE` permission for optional haptic feedback and live `AccessibilityStateChangeListener` + rotation reset + async snapshot sync in `ScrollAccessibilityService`.
