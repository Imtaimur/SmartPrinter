package com.example.smartprinter.utils

import androidx.navigation.NavController

fun NavController.safeNavigate(actionId: Int) {
    try {
        navigate(actionId)
    } catch (e: Exception) {
        e.printStackTrace()
    }}