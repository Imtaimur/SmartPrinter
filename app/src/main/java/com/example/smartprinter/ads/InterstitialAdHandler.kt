package com.example.smartprinter.ads

import android.app.Activity
import android.app.ProgressDialog
import android.os.Handler
import android.os.Looper
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class InterstitialAdHandler : BaseAdHandler() {


    fun show(activity: Activity, onFinished: () -> Unit) {


        if (isCoolDown("interstitial", AdConfig.INTERSTITIAL_COOLDOWN_MIN)) {
            log("Interstitial cooldown active")
            onFinished()
            return
        }

        val loader = ProgressDialog(activity).apply {
            setMessage("Loading...")
            setCancelable(false)
            show()
        }

        InterstitialAd.load(
            activity,
            AdConfig.INTERSTITIAL_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    loader.dismiss()
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            log("Interstitial dismissed")
                            onFinished()
                        }

                        override fun onAdFailedToShowFullScreenContent(error: AdError) {
                            logError("Show failed: ${error.message}")
                            onFinished()
                        }

                        override fun onAdShowedFullScreenContent() {
                            log("Interstitial shown")
                        }
                    }
                    ad.show(activity)
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    loader.dismiss()
                    logError("Load failed: ${error.message}")
                    onFinished()  // proceed without ad
                }
            }
        )
        Handler(Looper.getMainLooper()).postDelayed({
            if (loader.isShowing) {
                loader.dismiss()
                onFinished()
            }
        }, 5000)
    }

}