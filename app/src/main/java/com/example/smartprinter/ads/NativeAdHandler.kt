package com.example.smartprinter.ads

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.request.target.ImageViewTarget
import com.example.smartprinter.R
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView

class NativeAdHandler : BaseAdHandler() {

    private var currentNative: NativeAd? = null


    fun load(
        context: Context,
        adType: NativeAdType,
        onResult: (NativeAd?) -> Unit
    ) {
        if (isCoolDown("native_${adType.name}", AdConfig.NATIVE_COOLDOWN_MIN)) {
            log("Native on cooldown")
            onResult(null)
            return
        }

        val adLoader = AdLoader.Builder(context, AdConfig.NATIVE_ID)
            .forNativeAd { nativeAd ->
                currentNative?.destroy()
                currentNative = nativeAd
                log("Native ${adType.name} ad loaded successfully")
                onResult(nativeAd)
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    logError("Native ad failed to load: ${loadAdError.message} (code ${loadAdError.code})")
                    onResult(null)
                }

                override fun onAdImpression() {
                    log("Native ad impression recorded")
                }

                override fun onAdClicked() {
                    log("Native ad clicked")
                }
            })
            .build()

        adLoader.loadAd(AdRequest.Builder().build())
    }

    fun populateNativeAds(nativeAd: NativeAd, container: ViewGroup, type: NativeAdType) {
        container.removeAllViews()

        val layoutRes = when (type) {
            NativeAdType.SMALL -> R.layout.native_ad_small
            NativeAdType.MEDIUM -> R.layout.native_ad_medium
            NativeAdType.LARGE -> R.layout.native_ad_large
        }



        val adView = LayoutInflater.from(container.context)
            .inflate(layoutRes, container, false) as NativeAdView

        adView.headlineView = adView.findViewById(R.id.ad_headline)
        adView.bodyView = adView.findViewById(R.id.ad_body)
        adView.callToActionView = adView.findViewById(R.id.ad_call_to_action)
        adView.iconView = adView.findViewById(R.id.ad_app_icon)
        adView.mediaView = adView.findViewById(R.id.ad_media)
        adView.advertiserView = adView.findViewById(R.id.ad_advertiser)

        (adView.headlineView as? TextView)?.text = nativeAd.headline

        val bodyView = adView.bodyView as? TextView
        if (nativeAd.body != null) {
            bodyView?.text = nativeAd.body
            bodyView?.visibility = View.VISIBLE
        } else bodyView?.visibility = View.GONE




        val ctaView = adView.callToActionView as? Button
        if (nativeAd.callToAction != null) {
            ctaView?.text = nativeAd.callToAction
            ctaView?.visibility = View.VISIBLE
        } else ctaView?.visibility = View.GONE



        val iconView = adView.iconView as? ImageView
        if (nativeAd.icon != null) {
            iconView?.setImageDrawable(nativeAd.icon?.drawable)
            iconView?.visibility = View.VISIBLE
        } else iconView?.visibility = View.GONE



        adView.mediaView?.mediaContent = nativeAd.mediaContent

        val advertiserView = adView.advertiserView as? TextView
        if (nativeAd.advertiser != null) {
            advertiserView?.text = nativeAd.advertiser
            advertiserView?.visibility = View.VISIBLE
        } else advertiserView?.visibility = View.GONE



        adView.findViewById<TextView>(R.id.ad_attribution)?.visibility = View.VISIBLE

        adView.setNativeAd(nativeAd)
        container.addView(adView)
    }

    fun destroy() {
        currentNative?.destroy()
        currentNative = null
    }
}