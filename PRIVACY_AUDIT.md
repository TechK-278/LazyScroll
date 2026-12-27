# LazyScroll — Privacy Audit Report (`PRIVACY_AUDIT.md`)

Date: 2026-12-27  
Scope: Complete codebase, `AndroidManifest.xml`, merged debug & release manifests, `aapt2 dump permissions`, Accessibility XML, Kotlin sources, DataStore, Room DB, CameraX/ML Kit, backup rules, logging, PowerShell scripts, and Git tracked files.

> **Disclaimer:** This audit reflects technical checks performed in this repository and on one Android 12 test device. It does **not** certify 100% privacy, regulatory/legal compliance, or Google Play approval.

## 1. Findings Summary

| ID | Severity | Finding | Root Cause | Status |
|---|---|---|---|---|
| P-01 | **HIGH** | `android.permission.INTERNET` & `ACCESS_NETWORK_STATE` merged into APK | Transitive `com.google.android.datatransport:transport-backend-cct:2.3.3` & `transport-runtime:2.2.6` via ML Kit `face-detection:16.1.7` | **Fixed** (`tools:node="remove"`, verified in debug/release merged manifests, `aapt2`, and on-device `PrivacyManifestTest`) |
| P-02 | **HIGH** | `analyticsEnabled` defaulted to `true` (opt-out) and legacy installs could retain default `true` | Default in `Models.kt` / `SettingsDataStore.kt` before explicit consent versioning | **Fixed** (default `false` + `analytics_consent_version = 1` gate; legacy installs without explicit v1 opt-in safely reset to `false` without losing other prefs; covered by `AnalyticsConsentTest`) |
| P-02b | **HIGH** | Room v1 analytics table stored `packageName` (`daily_app_usage`) | Initial schema grouped daily swipes by app package | **Fixed** (migrated v1 → v2 via explicit `MIGRATION_1_2` to anonymous `daily_global_usage` and permanently dropped `daily_app_usage`; verified on device SQLite in `LocalDataDeletionTest`) |
| P-03 | **HIGH** | `android:allowBackup="true"` with no backup/extraction exclusions | Default manifest setting allowed cloud/device-transfer backups of DataStore & Room DB | **Fixed** (`allowBackup="false"` + `backup_rules.xml` + `data_extraction_rules.xml` excluding all 5 domains; covered by `BackupConfigurationTest` & `PrivacyManifestTest`) |
| P-04 | **HIGH** | Local analytics had no 30-day automatic retention purge | `LazyScrollDatabase` / `AnalyticsRepository` never deleted expired rows | **Fixed** (`deleteOlderThan` DAO query + `purgeExpiredRecords(30)` on startup and before writes; covered by `DataRetentionTest` & `LocalDataDeletionTest`) |
| P-05 | **HIGH** | Head Gesture camera & executor not explicitly released on Stop / background | `cameraProvider.unbindAll()` was only called before binding; `cameraExecutor.shutdownNow()` was missing | **Fixed** (`LifecycleEventObserver` for `ON_PAUSE`/`ON_STOP`, `unbindAll()`, `shutdownNow()`, `HeadGestureAnalyzer.isClosed` guard) |
| P-06 | **MEDIUM** | `ACCESS_WIFI_STATE` & `CHANGE_NETWORK_STATE` not defensively blocked | Only `INTERNET` & `ACCESS_NETWORK_STATE` had `tools:node="remove"` | **Fixed** (all 4 network permissions now carry `tools:node="remove"`; 2 benign merger warnings noted because no current dep requests Wi-Fi/change-network) |
| P-07 | **MEDIUM** | ML Kit transitive `datatransport` & ML Kit service declarations remain in merged release manifest | `MlKitComponentDiscoveryService`, `MlKitInitProvider`, `TransportBackendDiscovery`, `JobInfoSchedulerService`, `AlarmManagerSchedulerBroadcastReceiver` (all `exported="false"`) pulled in by `face-detection:16.1.7` | **Mitigated / Open risk** (all non-exported and all 4 network permissions stripped at OS level; recommend optional product flavor isolating CameraX/ML Kit to drop both manifest entries and APK size) |
| P-08 | **MEDIUM** | Settings Privacy section lacked full live dashboard & separate clear/reset/disable actions | Initial Settings screen had fewer status rows and combined deletion action | **Fixed** (added live Accessibility, Camera, Network, Backup, Storage, Optional features status rows + Clear Analytics / Reset Prefs / Delete All / Disable LazyScroll with confirmation dialogs) |
| P-09 | **LOW** | `app_name` / `foregroundPackage` held in memory inside Test Playground `DiagnosticSnapshot` | Transient UI telemetry for live diagnostics | **Accepted** (in-memory only, never logged or persisted) |
| P-10 | **PASSED** | Zero `Log.*` / `println` calls, zero clipboard/location/mic/contacts/SMS APIs | Verified via codebase scan | **Passed** |
| P-11 | **PASSED** | `android:canRetrieveWindowContent="false"`, no `isAccessibilityTool="true"`, no screenshot capability | Verified in `accessibility_service_config.xml` & `BackupConfigurationTest` | **Passed** |
| P-12 | **PASSED** | Scoped Git hygiene — 0 secrets, keystores, APKs/AABs, or device serials tracked | Verified via `git ls-files` and regex content scan | **Passed** |
| P-13 | **PASSED** | All ADB/PowerShell scripts (`scripts/*.ps1`) strictly scoped to `com.lazyscroll.app` | Verified `logcat.ps1` uses `--pid`, `deploy.ps1`/`test-ui.ps1` use `adb install -r` | **Passed** |
| P-14 | **UNVERIFIED** | Live on-device ML Kit camera demo behavior without `INTERNET` permission | `CAMERA` intentionally kept denied by default on test device | **Unverified (manual test required)** |
| P-15 | **UNVERIFIED** | Release R8 minified APK runtime behavior & `aapt2` check on signed `app-release.aab` | No production signing keystore present | **Unverified (manual release test required)** |

## 2. Permissions — Before vs. After

| Permission | Before | After |
|---|---|---|
| `android.permission.INTERNET` | Merged (ML Kit `datatransport`) | **Removed** (`tools:node="remove"`) |
| `android.permission.ACCESS_NETWORK_STATE` | Merged (ML Kit `datatransport`) | **Removed** (`tools:node="remove"`) |
| `android.permission.ACCESS_WIFI_STATE` | Absent | **Blocked** (`tools:node="remove"`) |
| `android.permission.CHANGE_NETWORK_STATE` | Absent | **Blocked** (`tools:node="remove"`) |
| `android.permission.VIBRATE` | Present | Present (`granted=true`) |
| `android.permission.POST_NOTIFICATIONS` | Present | Present (optional runtime, Android 13+) |
| `android.permission.CAMERA` | Present (`granted=false`) | Present (`granted=false`) |
| `com.lazyscroll.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | Present | Present (signature) |

## 3. Data Stored Locally & Retention

| Store | Contents | Retention |
|---|---|---|
| `SettingsDataStore` (private) | Button mappings, gesture sliders, theme, selected app package rules, optional remote key codes, consent/onboarding flags | Until user resets, clears data, or uninstalls |
| `LazyScrollDatabase` / Room v2 (private, opt-in) | `dateKey`, `swipeUpCount`, `swipeDownCount`, `activeDurationSec` (**anonymous global daily totals — NO `packageName`**) | **30 days max** (purged on app startup & before writes; rows created before a >30-day inactive period are deleted on the next app launch or swipe write because no background polling/WorkManager is used) |
| `ServiceStateBus` (RAM only) | Current settings snapshot, connection state, Test Playground diagnostic readout | Cleared on process stop |
| Cloud / device backups | **None** (`allowBackup="false"` + all 5 domains excluded) | N/A |

## 4. Automated Verification Results

- **Unit tests (`testDebugUnitTest`):** **31 / 31 passed** (`AccessibilityPrivacyTest` 3, `AnalyticsConsentTest` 4, `BackupConfigurationTest` 3, `DataRetentionTest` 2, `ButtonEventProcessorTest` 7, `ForegroundAppDetectorTest` 6, `GestureMathTest` 3, `TimerAndSettingsTest` 3)
- **Instrumented device tests (latest run, phone screen locked):** **7 / 14 passed, 7 failed (window not visible)** — `AppContextSanityTest` (3/3), `PrivacyManifestTest` (2/2), and `LocalDataDeletionTest` incl. live SQLite `MIGRATION_1_2` (2/2) all **PASSED**; the 7 `createComposeRule()` UI tests (`CameraPrivacyTest` 1 + `LazyScrollSmokeUiTest` 6) failed with `No compose hierarchies found` because the screen was asleep/locked during the final run (all 7 previously passed with screen unlocked). Re-run `.\scripts\test-ui.ps1 -SkipBuild` with the screen unlocked to confirm.
- **Release R8 build (`assembleRelease`):** **Succeeded** (`app-release-unsigned.apk`, `39.32 MB`, `BuildConfig.DEBUG = false`, zero network permissions via `aapt2`, `lintVitalRelease` passed)
- **Android Lint (`lintDebug`):** **0 Fatal / 0 Errors / 0 code or resource warnings** (22 informational dependency-update notices)

## 5. Manual Verification Remaining

- Verify Head Gesture demo start, tilt calibration, Stop release, and `ON_PAUSE`/`ON_STOP` camera release on physical hardware after explicitly granting `CAMERA`.
- Verify Privacy & Security Dashboard dialogs (`Clear analytics`, `Reset preferences`, `Delete all local data`, `Disable LazyScroll`) interactively on device.
- Verify no `SecurityException` or crash occurs inside ML Kit when `INTERNET` is blocked.
- Verify release-minified (`R8`) APK permissions and behavior before any public distribution.
