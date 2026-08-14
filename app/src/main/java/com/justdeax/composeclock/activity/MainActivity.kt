package com.justdeax.composeclock.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.justdeax.composeclock.alarm.AlarmViewModel
import com.justdeax.composeclock.data.SettingsViewModel
import com.justdeax.composeclock.stopwatch.StopwatchViewModel
import com.justdeax.composeclock.timer.TimerViewModel

class MainActivity : ComponentActivity() {
    private val settingsViewModel: SettingsViewModel by viewModels()
    private val alarmViewModel: AlarmViewModel by viewModels()
    private val timerViewModel: TimerViewModel by viewModels()
    private val stopwatchViewModel: StopwatchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        settingsViewModel.setupInitialData(intent)
        splashScreen.setKeepOnScreenCondition { !settingsViewModel.isReady.value }
        enableEdgeToEdge()
        setContent {
            MainScreen(
                settingsViewModel,
                alarmViewModel,
                timerViewModel,
                stopwatchViewModel
            )
        }
    }
}
