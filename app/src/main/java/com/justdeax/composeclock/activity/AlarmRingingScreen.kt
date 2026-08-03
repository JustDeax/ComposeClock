package com.justdeax.composeclock.activity

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.AppThemeColor
import com.justdeax.composeclock.data.AppThemeMode
import com.justdeax.composeclock.data.AppThemePaletteStyle
import com.justdeax.composeclock.ui.AnimatedButton
import com.justdeax.composeclock.ui.AppTheme
import com.justdeax.composeclock.ui.FloatingPage
import com.justdeax.composeclock.ui.Typography
import com.justdeax.composeclock.util.TimeF
import com.justdeax.composeclock.util.toLocalizedAlarmMinutes
import kotlinx.coroutines.delay
import java.time.LocalTime
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun AlarmRingingScreen(
    appThemeMode: Int,
    appThemeColor: Int,
    appThemePaletteStyle: Int,
    alarmName: String,
    snoozeLength: Int,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit
) {
    AppTheme(
        appThemeMode = appThemeMode,
        appThemeColor = appThemeColor,
        appThemePaletteStyle = appThemePaletteStyle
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
                    AlarmRingingContent(alarmName, snoozeLength, onDismiss, onSnooze)
                }
            }
        }
    }
}

@Composable
fun AlarmRingingContent(
    alarmName: String,
    snoozeLength: Int,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var formattedTime by remember { mutableStateOf(AnnotatedString("")) }

    LaunchedEffect(context) {
        while (true) {
            val now = LocalTime.now()
            val is24Hour = DateFormat.is24HourFormat(context)
            formattedTime = TimeF.toLocalizedAlarmMinutes(
                timeInMinutes = now.hour * 60 + now.minute,
                is24Hour = is24Hour
            )
            delay(10000L.milliseconds)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        Text(
            text = formattedTime,
            modifier = Modifier.padding(horizontal = 4.dp),
            autoSize = TextAutoSize.StepBased(
                minFontSize = 10.sp,
                maxFontSize = 200.sp,
                stepSize = 2.sp
            ),
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = alarmName,
            modifier = Modifier.padding(horizontal = 8.dp),
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center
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
                        alarmName = "Go to finish your preparing, Alarm is ringing",
                        snoozeLength = 10,
                        onDismiss = {},
                        onSnooze = {}
                    )
                }
            }
        }
    }
}