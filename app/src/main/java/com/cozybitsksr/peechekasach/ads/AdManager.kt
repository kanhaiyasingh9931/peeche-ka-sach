package com.cozybitsksr.peechekasach.ads

import android.app.Activity
import android.util.Log
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.util.concurrent.atomic.AtomicBoolean

object AdManager {
    private const val TAG = "PeecheKaSachAdMob"

    private val initialized = AtomicBoolean(false)
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var isInterstitialLoading = false
    private var isRewardedLoading = false
    private var lastInterstitialShownMs = 0L
    private var scanResultCount = 0

    fun requestConsentAndInit(activity: Activity) {
        if (!AdConfig.ADS_ENABLED) return
        try {
            val params = ConsentRequestParameters.Builder().build()
            val consentInfo: ConsentInformation = UserMessagingPlatform.getConsentInformation(activity)
            consentInfo.requestConsentInfoUpdate(
                activity,
                params,
                {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { err ->
                        if (err != null) {
                            Log.w(TAG, "UMP form warning: ${err.message}")
                        }
                        if (consentInfo.canRequestAds()) {
                            initMobileAds(activity)
                        }
                    }
                },
                { reqErr ->
                    Log.w(TAG, "UMP update warning: ${reqErr.message}")
                    if (consentInfo.canRequestAds()) {
                        initMobileAds(activity)
                    }
                }
            )
            if (consentInfo.canRequestAds()) {
                initMobileAds(activity)
            }
        } catch (e: Exception) {
            Log.e(TAG, "AdMob consent setup failed", e)
        }
    }

    private fun initMobileAds(activity: Activity) {
        if (initialized.getAndSet(true)) return
        MobileAds.initialize(activity) {
            Log.i(TAG, "MobileAds initialized (USE_TEST_ADS=${AdConfig.USE_TEST_ADS})")
            activity.runOnUiThread {
                loadInterstitial(activity)
                loadRewarded(activity)
            }
        }
    }

    fun loadInterstitial(activity: Activity) {
        if (!AdConfig.ADS_ENABLED || !initialized.get() || isInterstitialLoading || interstitialAd != null) return
        isInterstitialLoading = true
        InterstitialAd.load(
            activity,
            AdConfig.interstitialUnitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isInterstitialLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    isInterstitialLoading = false
                    Log.w(TAG, "Interstitial load failed: ${error.message}")
                }
            }
        )
    }

    fun loadRewarded(activity: Activity) {
        if (!AdConfig.ADS_ENABLED || !initialized.get() || isRewardedLoading || rewardedAd != null) return
        isRewardedLoading = true
        RewardedAd.load(
            activity,
            AdConfig.rewardedUnitId,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    isRewardedLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    isRewardedLoading = false
                    Log.w(TAG, "Rewarded load failed: ${error.message}")
                }
            }
        )
    }

    /** Call ONLY after user completes a packet scan & navigates away or views result. NEVER on camera. */
    fun onScanResultShown(activity: Activity, onDone: () -> Unit = {}) {
        if (!AdConfig.ADS_ENABLED) {
            onDone()
            return
        }
        scanResultCount++
        if (scanResultCount < AdConfig.SCANS_PER_INTERSTITIAL || scanResultCount % AdConfig.SCANS_PER_INTERSTITIAL != 0) {
            onDone()
            return
        }
        val now = System.currentTimeMillis()
        if (lastInterstitialShownMs > 0 && now - lastInterstitialShownMs < AdConfig.INTERSTITIAL_COOLDOWN_MS) {
            onDone()
            return
        }
        val ad = interstitialAd ?: run {
            loadInterstitial(activity)
            onDone()
            return
        }
        lastInterstitialShownMs = now
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                loadInterstitial(activity)
                onDone()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                loadInterstitial(activity)
                onDone()
            }
        }
        ad.show(activity)
    }

    fun showRewarded(activity: Activity, onResult: (earned: Boolean) -> Unit) {
        if (!AdConfig.ADS_ENABLED) {
            onResult(false)
            return
        }
        val ad = rewardedAd ?: run {
            loadRewarded(activity)
            onResult(false)
            return
        }
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                loadRewarded(activity)
                onResult(earned)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                loadRewarded(activity)
                onResult(false)
            }
        }
        ad.show(activity) {
            earned = true
        }
    }
}

@Composable
fun BannerAdBar(modifier: Modifier = Modifier) {
    if (!AdConfig.ADS_ENABLED) return
    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        factory = { ctx ->
            AdView(ctx).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = AdConfig.bannerUnitId
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}
