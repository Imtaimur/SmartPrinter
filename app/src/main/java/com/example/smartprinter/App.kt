package com.example.smartprinter

import android.app.Application
import com.example.smartprinter.ads.AdManager

class App : Application() {
    override fun onCreate() {
        super.onCreate()

        AdManager.init(this)


    }


}