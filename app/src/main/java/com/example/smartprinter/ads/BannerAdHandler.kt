package com.example.smartprinter.ads

import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

class BannerAdHandler : BaseAdHandler() {


    fun load(ad: AdView) {

        val adRequest = AdRequest.Builder().build()
        ad.loadAd(adRequest)

        ad.adListener = object : AdListener() {

            override fun onAdLoaded() {
                super.onAdLoaded()
                log("Banner loaded")
                ad.visibility = android.view.View.VISIBLE
            }


            override fun onAdImpression() {
                super.onAdImpression()
                log("Banner impression")
            }

            override fun onAdFailedToLoad(p0: LoadAdError) {
                super.onAdFailedToLoad(p0)
                logError("Banner failed to load: ${p0.message}")
            }
        }


    }



    fun destroy() {}


}