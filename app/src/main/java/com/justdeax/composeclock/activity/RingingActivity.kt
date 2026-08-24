package com.justdeax.composeclock.activity

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.justdeax.composeclock.R
import com.justdeax.composeclock.alarm.AlarmAction
import com.justdeax.composeclock.alarm.AlarmScheduler
import com.justdeax.composeclock.alarm.AlarmService
import com.justdeax.composeclock.data.AppThemeData
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.data.SettingsViewModel
import com.justdeax.composeclock.timer.TimerAction
import com.justdeax.composeclock.timer.TimerService
import com.justdeax.composeclock.util.TimeF
import com.justdeax.composeclock.util.toLocalizedTimerWords
import kotlinx.coroutines.launch

class RingingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            val appThemeData = SettingsViewModel.getThemeDataFromPreferences(application)
            setupRingingScreen(appThemeData)
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP,
            KeyEvent.KEYCODE_VOLUME_DOWN -> {
                false //false if volume button action not using
            }

            else -> super.onKeyDown(keyCode, event)
        }
    }

    private fun setupRingingScreen(appThemeData: AppThemeData) {
        turnScreenOn()
        enableEdgeToEdge()

        val action = intent?.action ?: ""
        when (action) {
            Page.Alarm.name -> {
                val alarmScheduler = AlarmScheduler(this)
                val alarmId = intent.getStringExtra(AlarmAction.SET_ID.name) ?: ""
                val alarmName = intent.getStringExtra(AlarmAction.SET_NAME.name) ?: ""
                val snoozeLength = intent.getIntExtra(AlarmAction.SET_SNOOZE_LENGTH.name, 10)

                setContent {
                    RingingScreen(
                        appThemeMode = appThemeData.mode,
                        appThemeColor = appThemeData.color,
                        appThemePaletteStyle = appThemeData.paletteStyle,
                        page = Page.Alarm,
                        title = getString(R.string.ar_notification),
                        name = alarmName,
                        firstText = getString(R.string.snooze_value, snoozeLength),
                        secondText = getString(R.string.dismiss),
                        firstAction = {
                            if (alarmId.isNotEmpty()) alarmScheduler.snooze(
                                alarmId,
                                alarmName,
                                snoozeLength
                            )
                            stopService(Intent(this, AlarmService::class.java))
                            finish()
                        },
                        secondAction = {
                            stopService(Intent(this, AlarmService::class.java))
                            finish()
                        }
                    )
                }
            }

            Page.Timer.name -> {
                val totalTime = intent.getLongExtra(TimerAction.SET_TOTAL_TIME.name, 0)
                val timerName = getString(
                    R.string.tm_notification_expired,
                    TimeF(totalTime).toLocalizedTimerWords(this)
                )
                val expiredTime = intent.getLongExtra(TimerAction.SET_EXPIRED_TIME.name, 0)

                setContent {
                    RingingScreen(
                        appThemeMode = appThemeData.mode,
                        appThemeColor = appThemeData.color,
                        appThemePaletteStyle = appThemeData.paletteStyle,
                        page = Page.Timer,
                        title = getString(R.string.timer_expired),
                        name = timerName,
                        timerExpiredTime = expiredTime,
                        firstText = getString(R.string.reset),
                        secondText = getString(R.string.add_minute),
                        firstAction = {
                            val intent = Intent(this, TimerService::class.java).also {
                                it.action = TimerAction.RESET.name
                            }
                            startService(intent)
                            finish()
                        },
                        secondAction = {
                            val intent = Intent(this, TimerService::class.java).also {
                                it.action = TimerAction.ADD_MINUTE.name
                            }
                            startService(intent)
                            finish()
                        }
                    )
                }
            }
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
