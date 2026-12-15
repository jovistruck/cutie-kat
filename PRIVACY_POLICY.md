# Privacy Policy for Furrballs

**Effective Date:** December 12, 2026  
**Application ID:** `io.github.jovistruck.furrballs`  
**Developer:** jovistruck  
**Contact / Support:** https://github.com/jovistruck/furrballs/issues

---

## 1. Overview

Furrballs is an offline-friendly virtual pet game. We respect your privacy and designed the app so you can play without creating an account, watching ads, or sharing personal information.

## 2. Information We Do Not Collect

Furrballs **does not** collect, store on external servers, sell, or share any personal or sensitive user data, including:

- Names, email addresses, phone numbers, or account credentials
- Precise or approximate location data
- Advertising IDs, device fingerprints, or analytics/crash-tracking telemetry
- Photos, contacts, microphone recordings, or files from your device

Furrballs contains **no third-party advertising SDKs**, **no analytics SDKs**, **no social logins**, and **no in-app purchases**.

## 3. Data Stored Locally on Your Device

Your game progress and preferences are stored locally on your device in Android `SharedPreferences` (`cutie_kat_prefs`), including:

- Selected cat breed, nickname, colors, accessories, and room customization
- Paw Coins, affection XP, discovered secrets, stickers, and toy interaction counts
- Selected display language and sound preference
- Cached copies of the remote seasonal theme configuration and live secrets catalog for offline play

If Android Auto Backup or device-to-device transfer is enabled in your Android system settings, Android may back up and restore `cutie_kat_prefs` through your personal Google account according to Google's backup rules. You can clear all local app data at any time via **Android Settings > Apps > Furrballs > Storage > Clear data**, or by uninstalling the app.

## 4. Network Access (`INTERNET` Permission)

Furrballs requests the Android `INTERNET` permission solely to fetch two static, read-only JSON configuration files over **HTTPS** (cleartext HTTP traffic is disabled):

1. **Seasonal Theme Schedule:**  
   `https://raw.githubusercontent.com/jovistruck/furrballs/main/remote/seasonal_theme_config.json`
2. **Live Secrets Catalog:**  
   `https://raw.githubusercontent.com/jovistruck/furrballs/live-secrets/live_secrets.json`

These requests are standard anonymous HTTPS GET requests that do not attach user IDs, device IDs, cookies, or gameplay data. As with any standard HTTPS connection, GitHub's content delivery servers may temporarily process standard network metadata (such as your IP address and request timestamp) to serve the file.

## 5. Children's Privacy

Because Furrballs does not collect personal information, require registration, display ads, or provide user-to-user chat/content, it is safe for players of all ages and complies with COPPA and GDPR-K principles.

## 6. Changes to This Policy

If Furrballs adds features in the future that handle data differently, this Privacy Policy will be updated before those changes are released.

## 7. Contact

If you have questions about this Privacy Policy, please open an issue at:  
https://github.com/jovistruck/furrballs/issues
