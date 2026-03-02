package com.example.smartprinter.permissions

import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class Permissions(private val activity: AppCompatActivity) {

    private val requiredPermissions = buildList {
        add(android.Manifest.permission.CAMERA)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(android.Manifest.permission.NEARBY_WIFI_DEVICES)
        }

        add(android.Manifest.permission.ACCESS_FINE_LOCATION)

    }.toTypedArray()

    private val requestSinglePermissionLauncher =
        activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->

        }


    private val requestMultiPermissionLauncher =
        activity.registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->

            val denied = result.filterValues { !it }.keys
            if (denied.isNotEmpty()) {

            }
        }

    // Request a single permission
    fun requestSinglePermission(permission: String) {
        requestSinglePermissionLauncher.launch(permission)
    }


    fun requestMultiPermissions(permissions: Array<String> = requiredPermissions) {
        requestMultiPermissionLauncher.launch(permissions)
    }

    // Check all missing permissions and request them
    fun checkAndRequestPerm() {
        val notGranted = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(activity, it) != PackageManager.PERMISSION_GRANTED
        }
        if (notGranted.isNotEmpty()) {
            requestMultiPermissions(notGranted.toTypedArray())
        }
    }

    // Check if all permissions are granted
    fun allGranted(): Boolean {
        return requiredPermissions.all {
            ContextCompat.checkSelfPermission(activity, it) == PackageManager.PERMISSION_GRANTED
        }
    }
}