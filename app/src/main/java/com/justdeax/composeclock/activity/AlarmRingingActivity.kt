package com.justdeax.composeclock.activity

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.justdeax.composeclock.alarm.AlarmAction
import com.justdeax.composeclock.alarm.AlarmScheduler
import com.justdeax.composeclock.alarm.AlarmService
import com.justdeax.composeclock.data.SettingsViewModel

class AlarmRingingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appThemeData = SettingsViewModel.getThemeDataFromPreferences(application)
        val alarmId = intent.getStringExtra(AlarmAction.SET_ID.name) ?: ""
        val alarmName = intent.getStringExtra(AlarmAction.SET_NAME.name) ?: ""
        val snoozeLength = intent.getIntExtra(AlarmAction.SET_SNOOZE_LENGTH.name, 10)

        val alarmScheduler = AlarmScheduler(this)

        turnScreenOn()
        enableEdgeToEdge()
        setContent {
            AlarmRingingScreen(
                appThemeMode = appThemeData.mode,
                appThemeColor = appThemeData.color,
                appThemePaletteStyle = appThemeData.paletteStyle,
                alarmName = alarmName,
                snoozeLength = snoozeLength,
                onDismiss = {
                    stopService(Intent(this, AlarmService::class.java))
                    finish()
                },
                onSnooze = {
                    if (alarmId.isNotEmpty()) alarmScheduler.snooze(alarmId, snoozeLength)
                    stopService(Intent(this, AlarmService::class.java))
                    finish()
                }
            )
        }
    }

    fun turnScreenOn() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
    }
}