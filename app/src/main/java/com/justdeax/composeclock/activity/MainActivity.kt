package com.justdeax.composeclock.activity

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Build.VERSION
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.justdeax.composeclock.data.SettingsViewModel
import com.justdeax.composeclock.stopwatch.StopwatchViewModel
import com.justdeax.composeclock.timer.TimerViewModel

class MainActivity : ComponentActivity() {
    private val settingsViewModel: SettingsViewModel by viewModels()
    private val timerViewModel: TimerViewModel by viewModels()
    private val stopwatchViewModel: StopwatchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        settingsViewModel.setupInitialPage(intent)
        splashScreen.setKeepOnScreenCondition { !settingsViewModel.isReady.value }

        enableEdgeToEdge()
        requestNotificationPermission()
        setContent {
            MainScreen(
                activity = this,
                settingsViewModel,
                timerViewModel,
                stopwatchViewModel,
                settingsViewModel.initialPage
            )
        }
    }

    fun requestNotificationPermission() {
        if (
            VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                0
            )
        }
    }
}