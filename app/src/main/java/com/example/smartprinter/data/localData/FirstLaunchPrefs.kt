package com.example.smartprinter.data.localData

import android.content.Context
import com.example.smartprinter.constants.Constants.FIRST_LAUNCH
import com.example.smartprinter.constants.Constants.IS_FIRST_LAUNCH

class FirstLaunchPrefs(context: Context) {


    val sharedPrefs = context.getSharedPreferences(FIRST_LAUNCH, Context.MODE_PRIVATE)


    fun setFirstLaunch(value: Boolean) {
        sharedPrefs.edit().putBoolean(IS_FIRST_LAUNCH, value).apply()
    }

    fun isFirstLaunch(): Boolean {
        return sharedPrefs.getBoolean(IS_FIRST_LAUNCH, true)


    }


}