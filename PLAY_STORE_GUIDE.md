# Google Play Store & Release Guide — LazyScroll

> **Important:** Google Play strictly reviews apps using the `AccessibilityService` API. This guide prepares accurate disclosures and release steps, and does **not** guarantee Play Store approval.

## 1. Store Listing Copy

- **App Name:** LazyScroll
- **Short Description (≤ 80 chars):** Scroll Reels & Shorts effortlessly using your phone's volume buttons.
- **Full Description:**
  > Watch short-form videos comfortably without lifting a finger.
  >
  > LazyScroll translates your physical volume buttons into smooth vertical swipe gestures inside the apps you choose — like Instagram Reels, YouTube Shorts, Facebook Reels, and Snapchat Spotlight.
  >
  > **Features**
  > - Single press Volume Down / Up to move to the next or previous video
  > - Long press to adjust normal media volume
  > - Optional double-press & custom button mappings
  > - App-specific settings & experimental Smart Mode
  > - Interactive gesture preview & 12-card Test Playground
  > - Sleep Timer & calm nighttime Bed Mode
  > - Quick Settings Tile for one-tap enable/pause
  > - Local-only analytics (can be disabled anytime)
  > - Optional Bluetooth remote key mapping
  > - Works 100% offline with zero internet permission

## 2. Suggested Screenshots

1. Home Dashboard (Active dark theme with circular power button)
2. Onboarding / Accessibility Disclosure screen
3. Application Manager showing enabled short-video apps
4. Button Customisation + Bottom Sheet action picker
5. Gesture Settings interactive phone preview
6. Test Playground with live diagnostics overlay
7. Sleep Timer circular countdown + Local Analytics chart

## 3. Accessibility API Declaration Notes

Play Console requires a clear **prominent disclosure**, **in-app consent**, and a short **demo video** showing:
1. Why the AccessibilityService API is used (mapping physical volume keys to vertical swipe gestures).
2. Explicit in-app disclosure & user consent checkbox before navigating to Accessibility Settings.
3. `android:canRetrieveWindowContent="false"` (no reading of screen text/content).
4. **Honest classification:** Do **not** check "Is this an accessibility tool for users with disabilities?" unless your app genuinely qualifies under Google Play's strict Accessibility Tool policy.
5. **Policy consideration:** Google Play prohibits certain non-disability automation apps using `AccessibilityService`. Review the latest [Google Play Accessibility API Policy](https://support.google.com/googleplay/android-developer/answer/10964491) before submitting.

## 4. Data Safety Form Preparation

- **Data collected:** None (no data leaves the device)
- **Data shared:** None
- **Internet permission:** Not declared
- **Local-only analytics:** Stored purely on-device in Room; user-controlled and deletable

## 5. Release Build & Signing Instructions

**Never commit `.jks`, `.keystore`, or passwords to Git.**

1. Generate an upload keystore locally:
   ```powershell
   keytool -genkey -v -keystore lazyscroll-upload.jks -keyalg RSA -keysize 2048 -validity 10000 -alias lazyscroll
   ```
2. Keep `lazyscroll-upload.jks` backed up safely outside the repository.
3. Supply signing properties locally (or via CI secrets) in `app/build.gradle.kts` `signingConfigs.create("release")`.
4. Build the release Android App Bundle (`.aab`):
   ```powershell
   .\gradlew.bat bundleRelease
   ```
   Output: `app/build/outputs/bundle/release/app-release.aab`
5. Also note: Because the optional Head Gesture Control includes `androidx.camera` + `com.google.mlkit:face-detection`, verify final AAB size and R8 rules on a physical device before publishing.

## 6. Release Checklist

- [ ] Test all 20 scenarios from `TEST_REPORT.md` on at least two physical Android devices (e.g., Android 12/13 and Android 15/16)
- [ ] Verify R8 minified release APK launches and Accessibility Service survives obfuscation (`proguard-rules.pro` keeps `ScrollAccessibilityService` & `LazyScrollTileService`)
- [ ] Record Accessibility Service disclosure video for Play Console
- [ ] Verify `PRIVACY_POLICY.md` is hosted at a public HTTPS URL
- [ ] Confirm no keystore/secret files exist in git status
