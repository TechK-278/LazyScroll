# Privacy Policy — LazyScroll

**Effective Date:** December 27, 2026  
**Application:** LazyScroll (`com.lazyscroll.app`)

## Summary

LazyScroll is designed to work **100% offline** on your Android device. It does **not** include the `INTERNET` permission, does **not** collect personal data, and does **not** communicate with any external server.

## 1. Permissions Used & Why

| Permission | Required? | Purpose |
|---|---|---|
| `BIND_ACCESSIBILITY_SERVICE` | Yes (Core) | Detects physical Volume Up/Down presses (and optional user-mapped remote keys) and dispatches vertical swipe gestures in user-selected apps. |
| `VIBRATE` | Normal (Install-time) | Optional subtle haptic feedback when a swipe gesture completes. |
| `POST_NOTIFICATIONS` | Optional | Shows a local notification when the Sleep Timer expires (Android 13+). |
| `CAMERA` | Optional | Used **only** inside the experimental in-app Head Gesture Control demo when explicitly started by the user. |

LazyScroll intentionally **does not request**: `INTERNET`, `READ_CONTACTS`, `LOCATION`, `RECORD_AUDIO`, `QUERY_ALL_PACKAGES`, or Bluetooth runtime permissions.

## 2. Accessibility Service Data Processing

- `canRetrieveWindowContent` is set to **`false`**.
- LazyScroll **cannot** and **does not** read screen text, passwords, messages, URLs, or media content.
- Only the active window's package name (and class name when experimental Smart Mode is enabled) is checked in memory to decide whether remapping should apply.
- Raw key press events are never logged or persisted.

## 3. Data Stored Locally

- **Preferences (DataStore):** Button mappings, gesture sliders, theme, selected app rules, sleep timer notification toggle, and optional Bluetooth key codes.
- **Local Analytics (Room DB, optional):** Aggregated daily swipe counts and estimated active duration per app package. You can disable analytics or clear it anytime.
- **Head Gesture Camera Frames:** Processed strictly in memory via on-device ML Kit Face Detection and immediately closed — never recorded, stored, or transmitted.

## 4. Data Sharing & Retention

Because LazyScroll operates completely offline with no backend or third-party SDKs:
- **Zero data is shared** with third parties.
- Data remains only on your device until you clear it in **Settings → Privacy → Clear all local data** or uninstall the app.

## 5. User Control

You can disable LazyScroll instantly via the Home power button, Quick Settings tile, or Android Accessibility Settings.
