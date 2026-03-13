package com.example.smartprinter

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.navigation.NavGraph
import androidx.navigation.fragment.NavHostFragment
import com.example.smartprinter.ads.AdManager
import com.example.smartprinter.data.localData.FirstLaunchPrefs
import com.example.smartprinter.databinding.ActivityMainBinding
import com.example.smartprinter.permissions.Permissions

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var firstLaunchPrefs: FirstLaunchPrefs
    lateinit var permissions: Permissions
    private var isAppInForeground = true


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : LifecycleObserver {

            @OnLifecycleEvent(Lifecycle.Event.ON_START)
            fun onEnterForeground() {
                // App just came from background
                if (!isAppInForeground) {
                    isAppInForeground = true
                    AdManager.showAppOpenWhenReady(this@MainActivity)
                }
            }

            @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
            fun onEnterBackground() {
                // App went to background
                isAppInForeground = false
            }
        })

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        firstLaunchPrefs = FirstLaunchPrefs(this)
        permissions = Permissions(this)

        showSplashThenContent()
        setupNavigation()

    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment

        val navController = navHostFragment.navController

        val navGraph: NavGraph = navController.navInflater.inflate(R.navigation.app_nav_graph)

        val startDest = if (firstLaunchPrefs.isFirstLaunch()) {
            R.id.onBoardingFragment
        } else {
            R.id.homeFragment
        }

        navGraph.setStartDestination(startDest)

        navController.graph = navGraph


    }


    fun requestPermissions() {
        permissions.checkAndRequestPerm()
    }

    private fun showSplashThenContent() {

        binding.splashScreen.visibility = View.VISIBLE
        binding.navHostFragment.visibility = View.GONE

        binding.root.postDelayed({

            binding.splashScreen.animate()
                .alpha(0f)
                .setDuration(400)
                .withEndAction {
                    binding.splashScreen.visibility = View.GONE
                    binding.navHostFragment.alpha = 0f
                    binding.navHostFragment.visibility = View.VISIBLE
                    binding.navHostFragment.animate().alpha(1f).setDuration(400).start()

                    AdManager.showAppOpenWhenReady(this)
                }
                .start()

        }, 5000)
    }

    override fun onResume() {
        super.onResume()

    }

    override fun onPause() {
        super.onPause()
        // Mark that the app may go to background
    }
}