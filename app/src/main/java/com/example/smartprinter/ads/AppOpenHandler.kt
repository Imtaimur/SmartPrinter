package com.example.smartprinter.ads

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import kotlinx.serialization.Contextual

class AppOpenHandler : BaseAdHandler() {

    private var appOpenAd: AppOpenAd? = null
    private var isLoadingAd = false


    fun preLoadAppOpen(context: Context) {


        if (appOpenAd != null || isLoadingAd) return
        isLoadingAd = true
        AppOpenAd.load(
            context,
            AdConfig.APP_OPEN_ID,
            AdRequest.Builder().build(),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(p0: AppOpenAd) {
                    super.onAdLoaded(p0)

                    appOpenAd = p0
                    isLoadingAd = false
                    log("App Open preloaded")


                }

                override fun onAdFailedToLoad(p0: LoadAdError) {
                    super.onAdFailedToLoad(p0)
                    isLoadingAd = false
                    logError("App Open failed to load: ${p0.message}")
                }


            }
        )
    }

    fun showIfAvailable(activity: Activity) {

        appOpenAd?.fullScreenContentCallback = object : FullScreenContentCallback() {

            override fun onAdDismissedFullScreenContent() {
                super.onAdDismissedFullScreenContent()
                appOpenAd = null
                log("App Open dismissed")
                preLoadAppOpen(activity)
            }

            override fun onAdFailedToShowFullScreenContent(p0: AdError) {
                super.onAdFailedToShowFullScreenContent(p0)
                logError("Show failed")
                preLoadAppOpen(activity)
            }

            override fun onAdShowedFullScreenContent() {
                super.onAdShowedFullScreenContent()
                log("App Open shown")
            }
        }
        appOpenAd?.show(activity)


    }

    fun destroy() {
        appOpenAd = null
    }
}