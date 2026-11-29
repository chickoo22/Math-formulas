package com.example.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import com.example.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

/**
 * Quiz-only monetization: an optional reward and a completion-point interstitial.
 * These are Google's test IDs. Replace them with the matching production units before release.
 * Only preloads and shows ads when Internet / Wi-Fi is active.
 */
object QuizAdUnits {
    val interstitial: String
        get() = BuildConfig.ADMOB_INTERSTITIAL_AD_UNIT_ID
    val rewarded: String
        get() = BuildConfig.ADMOB_REWARDED_AD_UNIT_ID
}

class QuizAdController(private val activity: Activity) {
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null

    private val connectivityObserver = NetworkConnectivityObserver(activity)

    private val isOnline: Boolean
        get() = connectivityObserver.checkCurrentConnectivity()

    fun preload() {
        if (!isOnline) return
        loadInterstitial()
        loadRewarded()
    }

    fun showCompletionInterstitial(onComplete: () -> Unit) {
        if (!isOnline) {
            onComplete()
            return
        }
        val ad = interstitialAd ?: run {
            onComplete()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                loadInterstitial()
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                loadInterstitial()
                onComplete()
            }
        }
        interstitialAd = null
        ad.show(activity)
    }

    fun showRewarded(onReward: () -> Unit, onUnavailable: () -> Unit) {
        if (!isOnline) {
            onUnavailable()
            return
        }
        val ad = rewardedAd ?: run {
            onUnavailable()
            loadRewarded()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                loadRewarded()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                rewardedAd = null
                loadRewarded()
            }
        }
        rewardedAd = null
        ad.show(activity) { onReward() }
    }

    private fun loadInterstitial() {
        if (!isOnline) return
        InterstitialAd.load(
            activity,
            QuizAdUnits.interstitial,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                }
            }
        )
    }

    private fun loadRewarded() {
        if (!isOnline) return
        RewardedAd.load(
            activity,
            QuizAdUnits.rewarded,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                }
            }
        )
    }
}

fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
