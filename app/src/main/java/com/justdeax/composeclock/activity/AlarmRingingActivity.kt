package com.justdeax.composeclock.activity

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.justdeax.composeclock.R
import com.justdeax.composeclock.alarm.AlarmAction
import com.justdeax.composeclock.alarm.AlarmScheduler
import com.justdeax.composeclock.alarm.AlarmService
import com.justdeax.composeclock.data.AppThemeColor
import com.justdeax.composeclock.data.AppThemeMode
import com.justdeax.composeclock.data.AppThemePaletteStyle
import com.justdeax.composeclock.ui.AppTheme

class AlarmRingingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val alarmId = intent.getStringExtra(AlarmAction.SET_ID.name) ?: ""
        val alarmScheduler = AlarmScheduler(this)

        turnScreenOn()
        enableEdgeToEdge()
        setContent {
            AlarmRingingScreen(
                onDismiss = {
                    stopService(Intent(this, AlarmService::class.java))
                    finish()
                },
                onSnooze = {
                    if (alarmId.isNotEmpty()) alarmScheduler.snooze(alarmId)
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

@Composable
fun AlarmRingingScreen(
    onDismiss: () -> Unit,
    onSnooze: () -> Unit
) {
    AppTheme(
        appThemeMode = AppThemeMode.System.ordinal,
        appThemeColor = AppThemeColor.DYNAMIC_HEX,
        appThemePaletteStyle = AppThemePaletteStyle.TonalSpot.ordinal
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            AlarmRingingContent(
                onDismiss = onDismiss,
                onSnooze = onSnooze
            )
        }
    }
}

@Composable
fun AlarmRingingContent(
    onDismiss: () -> Unit,
    onSnooze: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.ar_notification),
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(modifier = Modifier.height(32.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = onSnooze) {
                Text(text = stringResource(R.string.snooze))
            }
            Button(onClick = onDismiss) {
                Text(text = stringResource(R.string.dismiss))
            }
        }
    }
}
