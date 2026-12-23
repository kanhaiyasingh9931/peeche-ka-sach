# Peeche Ka Sach — Play Store Release Notes

Updated: 2026-12-23

## Release Artifact
- **Package:** `com.cozybitsksr.peechekasach`
- **Signed AAB:** `app/build/outputs/bundle/release/app-release.aab` (43.89 MB, copied to `E:\PLAY_STORE_READY\3_Peeche_Ka_Sach\PeecheKaSach-release.aab`)
- **Real User Download Size:** ~22–24 MB (Play Store splits CPU ABIs; AAB contains all 4 ABIs for bundled offline ML Kit OCR + Barcode native libraries).
- **Icon:** Upgraded forest-green scan badge + round icons + adaptive `mipmap-anydpi-v26` XML + `store_assets/icon_512.png`
- **Feature Graphic:** `E:\PLAY_STORE_READY\3_Peeche_Ka_Sach\feature_graphic_1024x500.png`
- **Screenshots:** `E:\PLAY_STORE_READY\3_Peeche_Ka_Sach\screenshots\` (2 real captures + 2 feature showcase slides @ `1080×1920`)

## Build & Dependency Notes
- Added explicit `com.google.guava:guava:33.3.1-android` to resolve the transitive `ListenableFuture` conflict between CameraX and `play-services-ads:23.6.0`.
- **Size Optimization Idea (Future):** Enable R8 (`isMinifyEnabled = true`) or switch to Play Services unbundled ML Kit models to shrink `.aab` below ~15–20 MB if desired.

## AdMob & UMP Consent
- **Status:** Production IDs active (`USE_TEST_ADS = false`) in `app/src/main/java/com/cozybitsksr/peechekasach/ads/AdConfig.kt` and `AndroidManifest.xml`.
- **Formats:** Banner, Interstitial (every 3rd scan result, 90s cooldown — never on camera screen), Rewarded.
- **UMP Consent:** Published in AdMob console & wired via `AdManager.requestConsentAndInit()`.
- **Contains Ads (Play Console):** Yes.

## Compliance & URLs (All Verified `200 OK`)
- **Privacy Policy:** `https://kanhaiyasingh9931.github.io/peeche-ka-sach/` (updated with AdMob disclosure; camera photos remain 100% on-device)
- **Website / `app-ads.txt`:** `https://kanhaiyasingh9931.github.io` (`pub-2327433020011177`)
- **Support Email:** `cozybitsksr@gmail.com`
- **Category:** Health & Fitness
- **Login / Account:** None required (offline-first OCR; optional numeric barcode lookup via Open Food Facts).

## Signing Backup Reminder
- Keep a safe offline backup of `app/peechekasach-release.jks` and `keystore.properties` (both are gitignored and never committed).
