package com.example.smartprinter.ads

import com.example.smartprinter.BuildConfig

object AdConfig {

    private val isDebugBuild: Boolean get() = BuildConfig.DEBUG


    val BANNER_ID: String
        get() = if (isDebugBuild) "ca-app-pub-3940256099942544/6300978111"
        else "ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX"

    val INTERSTITIAL_ID: String
        get() = if (isDebugBuild) "ca-app-pub-3940256099942544/1033173712"
        else "ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX"


    val NATIVE_ID: String
        get() = if (isDebugBuild) "ca-app-pub-3940256099942544/2247696110"
        else "ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX"

    val REWARDED_ID: String
        get() = if (isDebugBuild) "ca-app-pub-3940256099942544/52243"
        else "ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX"

    val APP_OPEN_ID: String
        get() = if (isDebugBuild) "ca-app-pub-3940256099942544/9257395921"
        else "ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX"

    const val TAG = "AdMobProd"
    const val INTERSTITIAL_COOLDOWN_MIN = 2      // 2 min between shows
    const val NATIVE_COOLDOWN_MIN = 5            // if showing multiple natives
    const val APP_OPEN_COOLDOWN_HOURS = 8

}