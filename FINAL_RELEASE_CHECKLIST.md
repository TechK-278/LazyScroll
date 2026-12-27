# LazyScroll V1 — Final Release Checklist

## Ready for Personal Use
- [x] Core volume-up/down scrolling and long-press volume adjustment implemented and confirmed on physical Android 12 device
- [x] `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`, `CHANGE_NETWORK_STATE` absent in debug & release APKs (`aapt2 dump permissions`)
- [x] `android:allowBackup="false"` + `backup_rules.xml` + `data_extraction_rules.xml` excluding all 5 domains
- [x] `android:canRetrieveWindowContent="false"`, no `isAccessibilityTool="true"`, no screenshot capability
- [x] Analytics strictly opt-in (`analytics_consent_version = 1`), anonymous global schema (`daily_global_usage`), 30-day max retention
- [x] `adb install -r` deployment script preserves existing app data
- [x] Release R8 build compiles cleanly (`app-release-unsigned.apk`, `39.32 MB`, `BuildConfig.DEBUG = false`)
- [x] 0 `TODO`/`FIXME` comments and 0 empty `onClick = {}` handlers
- [x] 0 Fatal / 0 Error / 0 code-warning Android Lint findings

## Before Closed Beta Testing
- [ ] Re-verify physical volume button scrolling in Instagram Reels & YouTube Shorts after latest `adb install -r` update
- [ ] Verify Accessibility Service rebinds smoothly after device reboot and after updates across 2+ Android versions (e.g. Android 12 & Android 14/15/16)
- [ ] Test interactive Privacy & Security Dashboard dialogs (`Clear analytics`, `Reset preferences`, `Delete all local data`, `Disable LazyScroll`) on device
- [ ] Test optional Head Gesture demo with `CAMERA` granted temporarily (confirm no `SecurityException` with `INTERNET` removed, confirm clean camera release on Stop & backgrounding)
- [ ] Test Sleep Timer expiry notification on Android 13+ with `POST_NOTIFICATIONS`
- [ ] Verify Quick Settings Tile state sync on device
- [ ] Test R8-minified signed release APK on physical hardware (verify `ScrollAccessibilityService` and `LazyScrollTileService` survive shrinking)

## Before Public Google Play Release
- [ ] Generate upload keystore **outside Git** (never commit `.jks`/`.keystore`/passwords) and sign `bundleRelease` (`app-release.aab`)
- [ ] Consider splitting CameraX + bundled ML Kit into an optional Gradle product flavor to drop core APK size dramatically and remove transitive ML Kit `datatransport` manifest declarations
- [ ] Verify Android 16 (API 36) gesture behavior on real Android 16 hardware (`accessibilityDataSensitive` restrictions)
- [ ] Host `PRIVACY_POLICY.md` at a public HTTPS URL
- [ ] Review latest Google Play Accessibility API Policy and prepare disclosure video (do **not** falsely declare `isAccessibilityTool="true"`)
- [ ] Complete Play Console Data Safety form honestly
