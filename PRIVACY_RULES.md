# LazyScroll — Mandatory Privacy Rules (`PRIVACY_RULES.md`)

> Privacy violations are **release-blocking defects**. These rules apply to every feature, refactor, dependency, debug session, and release build.

## 1. Core Principles

- **Privacy by Design & by Default:** All core scrolling works offline and locally.
- **Data Minimization:** Store only the minimum configuration needed to operate.
- **No Monetization / Tracking:** No accounts, no ads, no data brokering, no hidden telemetry.

## 2. Strictly Prohibited Data

Never collect, record, store, or transmit: passwords, OTPs, banking/payment details, messages, emails, contacts, call history, browsing/search history, clipboard contents, keyboard input, photos/documents, microphone/audio, GPS location, IP tracking, SIM/IMEI/device serials, advertising IDs, biometrics, social accounts, watched video titles/URLs, screenshots/recordings, or full installed-app inventories.

## 3. Accessibility Service Boundaries

- Keep `android:canRetrieveWindowContent="false"`.
- Never enable screenshot capabilities or read `event.text` / node trees.
- Do not set `android:isAccessibilityTool="true"` unless genuinely qualified under platform policy.
- Ignore unrelated key events immediately without logging or persisting them.
- Default to normal system volume in unsupported or unidentifiable contexts.

## 4. Zero Network Access Policy

The standard APK must not declare `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`, or `CHANGE_NETWORK_STATE` (blocked via `tools:node="remove"` in `AndroidManifest.xml`). Audit both source and merged manifests plus `aapt2 dump permissions` before every release.

## 5. Camera & Head Gesture Privacy

- Optional, foreground-only, disabled by default (`CAMERA` ungranted by default).
- Process frames purely in memory, never save/record/upload frames or face embeddings.
- Release camera bindings (`unbindAll()`) and executors (`shutdownNow()`) on Stop, `ON_PAUSE`/`ON_STOP`, and screen exit.

## 6. Local Storage, Backups & Retention

- Store data only in private app storage (`SettingsDataStore`, `LazyScrollDatabase`).
- Disable Android cloud/device-transfer backups via `android:allowBackup="false"`, `backup_rules.xml`, and `data_extraction_rules.xml`.
- Analytics are **opt-in (`false` by default)**, aggregated only, deletable, and purged automatically after **30 days**.

## 7. Logging & ADB Restrictions

- Never log event contents, screen text, raw button histories, camera buffers, or device identifiers.
- Always scope ADB Logcat to LazyScroll's PID (`scripts/logcat.ps1`).
- Never access other apps, personal files, screenshots, or modify system settings.

## 8. Pre-Commit Privacy Gate

Before committing any change, verify:
1. No new unapproved permission or telemetry dependency.
2. No personal data collection or sensitive logging.
3. Explicit consent for optional features + user disable/delete controls.
4. All privacy regression tests pass (`AnalyticsConsentTest`, `DataRetentionTest`, `AccessibilityPrivacyTest`, `BackupConfigurationTest`, `PrivacyManifestTest`, `CameraPrivacyTest`, `LocalDataDeletionTest`).
5. Update `PRIVACY_AUDIT.md` whenever privacy behavior changes.
