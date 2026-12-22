package com.cozybitsksr.peechekasach.ads

/**
 * Single source of truth for Peeche Ka Sach AdMob IDs & policy flags.
 *
 * BEFORE PLAY STORE RELEASE:
 * 1. Set USE_TEST_ADS = false
 * 2. Replace PROD_* IDs below with your real AdMob unit IDs for com.cozybitsksr.peechekasach
 * 3. Replace com.google.android.gms.ads.APPLICATION_ID in AndroidManifest.xml with your real App ID
 */
object AdConfig {
    const val ADS_ENABLED: Boolean = true
    const val USE_TEST_ADS: Boolean = true

    // Google Official Sample Test Unit IDs (safe for QA/development)
    private const val TEST_BANNER_ID = "ca-app-pub-3940256099942544/6300978111"
    private const val TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
    private const val TEST_REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"

    // TODO: Paste your production AdMob unit IDs here
    private const val PROD_BANNER_ID = TEST_BANNER_ID
    private const val PROD_INTERSTITIAL_ID = TEST_INTERSTITIAL_ID
    private const val PROD_REWARDED_ID = TEST_REWARDED_ID

    val bannerUnitId: String get() = if (USE_TEST_ADS) TEST_BANNER_ID else PROD_BANNER_ID
    val interstitialUnitId: String get() = if (USE_TEST_ADS) TEST_INTERSTITIAL_ID else PROD_INTERSTITIAL_ID
    val rewardedUnitId: String get() = if (USE_TEST_ADS) TEST_REWARDED_ID else PROD_REWARDED_ID

    // Frequency cap: every 3rd scan result, at least 90s apart. NEVER on camera screen.
    const val INTERSTITIAL_COOLDOWN_MS: Long = 90_000L
    const val SCANS_PER_INTERSTITIAL: Int = 3
}
