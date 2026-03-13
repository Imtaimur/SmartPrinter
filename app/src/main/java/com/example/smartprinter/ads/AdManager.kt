package com.example.smartprinter.ads

import android.app.Activity
import android.content.Context
import android.view.ViewGroup
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.nativead.NativeAd

object AdManager {


    private val bannerAdHandler by lazy { BannerAdHandler() }
    private val interstitialAdHandler by lazy { InterstitialAdHandler() }
    private val appOpenHandler by lazy { AppOpenHandler() }
    private val nativeAdHandler by lazy { NativeAdHandler() }
//    private val rewardedAdHandler by lazy { RewardedAdHandler() }


    fun init(context: Context) {

        MobileAds.initialize(context) {}
        appOpenHandler.preLoadAppOpen(context)

    }

    fun loadBannerAd(adView: com.google.android.gms.ads.AdView) {
        bannerAdHandler.load(adView)
    }

    fun showInterstitial(activity: android.app.Activity, onFinished: () -> Unit) {
        interstitialAdHandler.show(activity, onFinished)

    }

    fun showNativeAd(container: ViewGroup, type: NativeAdType) {
        nativeAdHandler.load(container.context, type) { ad: NativeAd? ->
            if (ad != null) {
                nativeAdHandler.populateNativeAds(ad, container, type)
            }
        }

    }

    fun showAppOpenWhenReady(activity: Activity) {
        appOpenHandler.showIfAvailable(activity)
    }



}


