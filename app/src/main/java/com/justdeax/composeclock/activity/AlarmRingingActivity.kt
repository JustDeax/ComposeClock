package com.justdeax.composeclock.activity

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.justdeax.composeclock.R
import com.justdeax.composeclock.alarm.AlarmAction
import com.justdeax.composeclock.alarm.AlarmScheduler
import com.justdeax.composeclock.alarm.AlarmService
import com.justdeax.composeclock.data.AppThemeColor
import com.justdeax.composeclock.data.AppThemeMode
import com.justdeax.composeclock.data.AppThemePaletteStyle
import com.justdeax.composeclock.ui.AnimatedButton
import com.justdeax.composeclock.ui.AppTheme
import com.justdeax.composeclock.ui.FloatingPage
import com.justdeax.composeclock.ui.Typography

class AlarmRingingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val alarmId = intent.getStringExtra(AlarmAction.SET_ID.name) ?: ""
        val snoozeLength = intent.getIntExtra(AlarmAction.SET_SNOOZE_LENGTH.name, 10)

        val alarmScheduler = AlarmScheduler(this)

        turnScreenOn()
        enableEdgeToEdge()
        setContent {
            AlarmRingingScreen(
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

@Composable
fun AlarmRingingScreen(
    snoozeLength: Int,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit
) {
    AppTheme(
        appThemeMode = AppThemeMode.System.ordinal,
        appThemeColor = AppThemeColor.DYNAMIC_HEX,
        appThemePaletteStyle = AppThemePaletteStyle.TonalSpot.ordinal
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                @OptIn(ExperimentalMaterial3Api::class)
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.ar_notification),
                            style = Typography.headlineMedium,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                )
            }
        ) { innerPadding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                FloatingPage {
                    AlarmRingingContent(snoozeLength, onDismiss, onSnooze)
                }
            }
        }
    }
}

@Composable
fun AlarmRingingContent(
    snoozeLength: Int,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        Text(
            text = stringResource(R.string.ar_notification),
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(Modifier.weight(1f))
        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            val buttonModifier = Modifier
                .weight(1f)
                .height(100.dp)
                .padding(8.dp)

            AnimatedButton(
                onClick = onSnooze,
                modifier = buttonModifier,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Text(text = stringResource(R.string.snooze_value, snoozeLength))
            }
            AnimatedButton(
                onClick = onDismiss,
                modifier = buttonModifier
            ) {
                Text(text = stringResource(R.string.dismiss))
            }
        }
    }
}

@Preview(
    showSystemUi = true
)
@Composable
fun AlarmRingingScreenPreview() {
    AppTheme(
        appThemeMode = AppThemeMode.Dark.ordinal,
        appThemeColor = AppThemeColor.STANDARD_HEX,
        appThemePaletteStyle = AppThemePaletteStyle.TonalSpot.ordinal
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                @OptIn(ExperimentalMaterial3Api::class)
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.ar_notification),
                            style = Typography.headlineMedium,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                )
            }
        ) { innerPadding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                FloatingPage {
                    AlarmRingingContent(
                        snoozeLength = 10,
                        onDismiss = {},
                        onSnooze = {}
                    )
                }
            }
        }
    }
}