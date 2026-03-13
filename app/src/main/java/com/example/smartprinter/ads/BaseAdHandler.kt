package com.example.smartprinter.ads

import android.util.Log
import java.util.concurrent.TimeUnit

abstract class BaseAdHandler {
     val lastTimeShown= mutableMapOf<String,Long>()


    protected fun isCoolDown(key:String,minutes:Int): Boolean{
        val last=lastTimeShown[key]?:0L
        return System.currentTimeMillis() -last< TimeUnit.MINUTES.toMillis(minutes.toLong())


    }
    protected fun updateShownTime(key: String) {
        lastTimeShown[key] = System.currentTimeMillis()
    }

    protected fun log(msg: String) = Log.d(AdConfig.TAG, msg)
    protected fun logError(msg: String) = Log.e(AdConfig.TAG, msg)


}