package com.justdeax.composeclock.activity

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.justdeax.composeclock.R
import com.justdeax.composeclock.alarm.AlarmAction
import com.justdeax.composeclock.alarm.AlarmScheduler
import com.justdeax.composeclock.alarm.AlarmService
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.data.SettingsViewModel
import com.justdeax.composeclock.timer.TimerAction
import com.justdeax.composeclock.timer.TimerService
import com.justdeax.composeclock.util.TimeF
import com.justdeax.composeclock.util.toLocalizedTimerWords

class RingingActivity : ComponentActivity() {
    private data class RingingScreenData(
        val page: Page,
        val title: String,
        val name: String,
        val firstText: String,
        val secondText: String,
        val firstAction: () -> Unit,
        val secondAction: () -> Unit
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appThemeData = SettingsViewModel.getThemeDataFromPreferences(application)
        val action = intent?.action ?: ""

        turnScreenOn()
        enableEdgeToEdge()

        val ringingScreenData = when (action) {
            Page.Alarm.name -> {
                val alarmScheduler = AlarmScheduler(this)
                val alarmId = intent.getStringExtra(AlarmAction.SET_ID.name) ?: ""
                val alarmName = intent.getStringExtra(AlarmAction.SET_NAME.name) ?: ""
                val snoozeLength = intent.getIntExtra(AlarmAction.SET_SNOOZE_LENGTH.name, 10)

                RingingScreenData(
                    page = Page.Alarm,
                    title = getString(R.string.ar_notification),
                    name = alarmName,
                    firstText = getString(R.string.snooze_value, snoozeLength),
                    secondText = getString(R.string.dismiss),
                    firstAction = {
                        if (alarmId.isNotEmpty()) alarmScheduler.snooze(alarmId, snoozeLength)
                        stopService(Intent(this, AlarmService::class.java))
                        finish()
                    },
                    secondAction = {
                        stopService(Intent(this, AlarmService::class.java))
                        finish()
                    }
                )
            }

            Page.Timer.name -> {
                val totalTime = intent.getLongExtra(TimerAction.SET_TOTAL_TIME.name, 0)
                val timerName = getString(
                    R.string.tm_notification_expired,
                    TimeF(totalTime).toLocalizedTimerWords(this)
                )

                RingingScreenData(
                    page = Page.Timer,
                    title = getString(R.string.timer_expired),
                    name = timerName,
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

            else -> return
        }

        setContent {
            RingingScreen(
                appThemeMode = appThemeData.mode,
                appThemeColor = appThemeData.color,
                appThemePaletteStyle = appThemeData.paletteStyle,
                page = ringingScreenData.page,
                title = ringingScreenData.title,
                name = ringingScreenData.name,
                firstText = ringingScreenData.firstText,
                secondText = ringingScreenData.secondText,
                firstAction = ringingScreenData.firstAction,
                secondAction = ringingScreenData.secondAction
            )
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP,
            KeyEvent.KEYCODE_VOLUME_DOWN -> {
                false //false if volume button action
            }

            else -> super.onKeyDown(keyCode, event)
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