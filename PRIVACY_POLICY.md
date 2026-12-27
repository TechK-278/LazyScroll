# Privacy Policy — LazyScroll

**Effective Date:** December 27, 2026  
**Application:** LazyScroll (`com.lazyscroll.app`)

> Note: This document accurately describes LazyScroll's implemented technical behavior as audited in `PRIVACY_AUDIT.md`. It is not legal advice and does not guarantee Google Play or regulatory approval.

## 1. Offline-First Architecture

The standard LazyScroll APK blocks `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`, and `CHANGE_NETWORK_STATE` at manifest merge time (`tools:node="remove"`). LazyScroll has no backend server, no account system, no advertising SDK, and no Firebase Analytics or Crashlytics.

## 2. Permissions

| Permission | Type | Purpose |
|---|---|---|
| `BIND_ACCESSIBILITY_SERVICE` | Core (System-granted by user) | Detects configured Volume Up/Down presses (and optional user-mapped HID remote keys) and dispatches vertical swipe gestures in user-selected apps. |
| `VIBRATE` | Normal (Install-time) | Optional subtle haptic feedback when a swipe completes. |
| `POST_NOTIFICATIONS` | Optional (Android 13+ runtime) | Optional notification when the Sleep Timer expires. |
| `CAMERA` | Optional (Runtime, denied by default) | Used **only** if you explicitly open and start the experimental foreground Head Gesture Control demo. |

## 3. Accessibility Service Handling

- `android:canRetrieveWindowContent="false"`.
- LazyScroll does **not** read screen text, messages, passwords, node trees, or capture screenshots.
- Only the active window's `packageName` (and `className` when experimental Smart Mode is enabled) is evaluated transiently in memory.
- Unrelated key events and unsupported apps pass through to normal Android volume behavior.

## 4. Local Storage, Retention & Backups

- **Preferences (`SettingsDataStore`):** Button mappings, gesture settings, theme, selected app package names, optional remote key codes, and consent flags.
- **Optional Local Analytics (`LazyScrollDatabase` / Room):**
  - **Disabled by default** (requires explicit opt-in consent via `analytics_consent_version = 1`; legacy installs that never explicitly opted in reset safely to off).
  - Stores only **anonymous global** daily totals (`dateKey`, `swipeUpCount`, `swipeDownCount`, estimated active duration). **No application package names**, watched videos, event timestamps, or screen contents are stored.
  - **Automatic 30-day retention:** Records older than 30 days are automatically deleted on app startup and before each new write. Because LazyScroll runs no background polling/WorkManager, records created before an inactive period longer than 30 days remain locally until the next app launch or swipe write.
  - Turning analytics off immediately stops recording new counts.
- **Backups:** Android cloud backup and device-transfer backups are disabled (`android:allowBackup="false"`, `backup_rules.xml`, and `data_extraction_rules.xml`).

## 5. Optional Head Gesture Control

Camera access is never required for volume button scrolling. When explicitly started inside the demo screen, frames are processed in memory via bundled on-device ML Kit Face Detection (`16.1.7`) and immediately closed — never recorded, saved, uploaded, or used for facial recognition. Camera resources stop when you tap Stop, background the app, or leave the screen.

*Transitive SDK transparency note:* Bundled ML Kit transitively includes Google's `datatransport` component entries in the merged manifest; outbound network permissions are explicitly removed from the APK, though full SDK behavior without an isolated non-ML flavor should be considered when evaluating risk (see `PRIVACY_AUDIT.md`).

## 6. Deleting Your Data & Withdrawing Consent

Inside **Settings → Privacy & Security Dashboard**, you can:
- Disable LazyScroll immediately
- Disable optional analytics
- Clear analytics data only
- Reset application preferences
- Delete all local application data
- Open Permission Management to revoke Accessibility access
