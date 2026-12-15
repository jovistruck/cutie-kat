# Furrballs — Google Play Store Release Guide

This checklist covers everything needed to upload and publish **Furrballs** (`io.github.jovistruck.furrballs`) on Google Play Console.

---

## 1. Release Configuration Summary

| Setting | Value |
| --- | --- |
| **Application ID** | `io.github.jovistruck.furrballs` |
| **Version Name** | `1.0.0` |
| **Version Code** | `1` |
| **Min SDK / Target SDK** | `24` (Android 7.0) / `36` |
| **Release Build Artifact** | `app/build/outputs/bundle/release/app-release.aab` |
| **R8 Mapping File** | `app/build/outputs/mapping/release/mapping.txt` |
| **Code Shrinking & Resource Shrinking** | Enabled (`isMinifyEnabled = true`, `isShrinkResources = true`) |
| **Cleartext HTTP Traffic** | Disabled (`network_security_config.xml` + `usesCleartextTraffic="false"`) |
| **Supported App Locales** | 18 languages declared in `app/src/main/res/xml/locales_config.xml` |
| **Content & OTA Readiness** | 142 built-in secrets + live OTA feed (`live-secrets` branch), 7 rotating seasonal themes (`remote/seasonal_theme_config.json`), Warm Cozy UI Palette (`#F8F5F0` / `#F2ECE3` / `#FFFDF9`) |

---

## 2. Upload Key & App Signing (Important!)

A local PKCS12 upload keystore has been generated and wired via gitignored files:

- **Keystore:** `keystores/cutie-kat-upload.jks` (gitignored)
- **Signing config:** `keystore.properties` (gitignored)
- **Template for other machines:** `keystore.properties.example` (committed)
- **Key Alias:** `cutie-kat-upload`

> **CRITICAL BACKUP REMINDER:**  
> Back up `keystores/cutie-kat-upload.jks` and `keystore.properties` in a secure password manager or encrypted backup drive outside this repository. Never commit them to Git.  
> On first upload in Google Play Console, enable **Play App Signing** (Google manages the app signing key; your local keystore serves as your **upload key**).

---

## 3. Build & Verify Commands (Windows PowerShell)

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$gradle = "C:\Users\Ari\.gradle\wrapper\dists\gradle-9.6.0-bin\42k10rwplmzkhuboz9kdazi7s\gradle-9.6.0\bin\gradle.bat"

# 1. Run unit tests & lint for both debug and release
& $gradle testDebugUnitTest lintDebug lintRelease --no-daemon

# 2. Build the signed Play Store Android App Bundle (.aab) and release APK
& $gradle bundleRelease assembleRelease --no-daemon

# 3. Verify the .aab signature
& "C:\Program Files\Android\Android Studio\jbr\bin\jarsigner.exe" -verify -verbose -certs "app\build\outputs\bundle\release\app-release.aab"
```

### Upcoming Updates Workflow
- **App binary updates:** Increment `versionCode` (by `+1`) and `versionName` in `app/build.gradle.kts`, re-run `testDebugUnitTest lintDebug lintRelease bundleRelease`, verify with `jarsigner`, and upload the new `app-release.aab` + `mapping.txt` to Google Play Console.
- **Over-the-air (OTA) content updates (no Play Store binary update needed):**
  - New secrets: append to `live_secrets.json` on the `live-secrets` branch.
  - Seasonal theme schedule/overrides: update `remote/seasonal_theme_config.json` on `main`.

---

## 4. Play Console Form Answers

### A. Privacy Policy URL
After pushing `PRIVACY_POLICY.md` to `main`, use:
```text
https://github.com/jovistruck/furrballs/blob/main/PRIVACY_POLICY.md
```
*(Or the raw/GitHub Pages URL if preferred.)*

### B. App Access
- **All functionality in my app is available without any access restrictions** (no login, no paywall, no demo credentials needed).

### C. Ads
- **No, my app does not contain ads.**

### D. Data Safety Form
- **Does your app collect or share any of the required user data types?** -> **No**
- **Note for reviewers (if prompted regarding `INTERNET` permission):**  
  `INTERNET` is used solely for read-only HTTPS GET requests to fetch static JSON files (`seasonal_theme_config.json` and `live_secrets.json`) from `raw.githubusercontent.com`. No user or device identifiers are transmitted, and all gameplay state is stored locally in `SharedPreferences` (`cutie_kat_prefs`).

### E. Content Rating (IARC)
- Category: **Game**
- Violence / Fear / Sexual content / Gambling / Profanity / Controlled substances: **No**
- User interaction / sharing location / digital purchases / unrestricted web access: **No**
- Expected rating: **Everyone (ESRB) / PEGI 3 / USK 0**.

### F. Target Audience & Families Policy
- Furrballs has no ads, no IAP, no analytics, and no user-generated content, making it compliant if you include younger age groups (e.g., Ages 6–8, 9–12, 13–15, 16–17, 18+).
- If you select any age group under 13, review Google Play's **Designed for Families** requirements in Play Console before submitting.

### G. Mapping File Upload
- Play Console recommends uploading `app/build/outputs/mapping/release/mapping.txt` alongside `app-release.aab` (under **App bundle explorer** or during release upload) for readable crash/ANR stack traces.

---

## 5. Store Listing Graphic Assets & Copy Checklist

Ready-to-upload graphic assets and copy are included in `store_assets/`:
- **App Icon (`512 × 512 px` PNG):** `store_assets/furrballs_play_store_icon_512.png`
- **Feature Graphic (`1024 × 500 px` PNG):** `store_assets/furrballs_feature_graphic_1024x500.png`
- **Phone Screenshots (`1080 × 2160 px` PNG, `2:1` aspect ratio):**
  - `store_assets/screenshots/01_home_screen.png` (Home Screen)
  - `store_assets/screenshots/02_pet_mode_living_room.png` (Pet Mode — Cozy Living Room)
  - `store_assets/screenshots/03_cat_tv_lounge.png` (Cat TV Lounge)
  - `store_assets/screenshots/04_secrets_journal.png` (Secrets Journal)
- **Store Listing Copy & Play Console Form Answers:** `store_assets/PLAY_STORE_LISTING.md`
- **7-inch & 10-inch Tablet Screenshots** (optional, recommended if targeting dedicated tablet store listings).
