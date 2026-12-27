# LazyScroll — Security Overview (`SECURITY.md`)

## 1. Threat Model & Attack Surface

LazyScroll is an offline utility app with no backend, no user accounts, and no network permissions. Primary risks are:

1. **Over-privileged Accessibility Service** — mitigated by `canRetrieveWindowContent="false"`, scoped event types (`typeWindowStateChanged|typeWindowsChanged`), no node traversal, no screenshot capability, and call/lock/simultaneous-key guards.
2. **Transitive SDK Permission Injection** — mitigated by `tools:node="remove"` for `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`, and `CHANGE_NETWORK_STATE`, verified in merged debug/release manifests and `aapt2 dump permissions`.
3. **Unintended Backup Exposure** — mitigated by `android:allowBackup="false"` plus explicit `backup_rules.xml` and `data_extraction_rules.xml` excluding `sharedpref`, `database`, `file`, `root`, and `external`.
4. **Camera Resource Retention** — mitigated by explicit foreground-only sessions, `LifecycleEventObserver` (`ON_PAUSE`/`ON_STOP`) cleanup, `ProcessCameraProvider.unbindAll()`, `executor.shutdownNow()`, and `HeadGestureAnalyzer.isClosed` guard.
5. **Accidental Secret / PII Leakage in Git** — mitigated by hardened `.gitignore` and mandatory `git diff --cached` review before every commit.

## 2. Cryptographic & Storage Notes

- No hardcoded keys, tokens, or credentials exist in the repository.
- Release signing credentials must stay outside Git (e.g. local untracked `keystore.properties` or CI secrets).
- Local preferences (`SettingsDataStore`) and optional aggregated analytics (`LazyScrollDatabase`) reside strictly in Android's app-private sandboxed internal storage (`/data/user/0/com.lazyscroll.app/`). No passwords, tokens, or personal identity records are stored; if future features require storing sensitive secrets, Android Keystore-backed encryption must be used.

## 3. Release Hardening

- `release` build enables `isMinifyEnabled = true` and `isShrinkResources = true`.
- `ScrollAccessibilityService` is `android:exported="false"` (protected by `BIND_ACCESSIBILITY_SERVICE`).
- `LazyScrollTileService` is protected by `BIND_QUICK_SETTINGS_TILE`.
- No debug logging statements (`Log.*` / `println`) exist in production Kotlin sources.

## 4. Known Dependency Notes

Bundled ML Kit Face Detection (`com.google.mlkit:face-detection:16.1.7`) pulls in `com.google.android.datatransport:transport-backend-cct:2.3.3` and `transport-runtime:2.2.6` transitively, which declare `TransportBackendDiscovery` / `JobInfoSchedulerService` in the merged manifest. OS-level removal of `INTERNET` and `ACCESS_NETWORK_STATE` blocks outbound network transmission, though isolating CameraX/ML Kit into an optional product flavor is recommended for a minimal standard build.

## 5. Reporting Security or Privacy Issues

Do **not** include personal device serials, logs, or screenshots in issue reports. Describe the affected component, Android version, and reproduction steps using synthetic data.
