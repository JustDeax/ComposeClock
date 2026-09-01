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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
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
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.ui.AnimatedButton
import com.justdeax.composeclock.ui.AppTheme
import com.justdeax.composeclock.ui.FloatingPage
import com.justdeax.composeclock.ui.Typography
import com.justdeax.composeclock.ui.animateBlink
import com.justdeax.composeclock.util.TimeF
import kotlinx.coroutines.delay
import java.time.LocalTime
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun RingingScreen(
    appThemeMode: Int,
    appThemeColor: Int,
    appThemePaletteStyle: Int,
    page: Page,
    title: String,
    name: String,
    timerExpiredTime: Long? = null,
    firstText: String,
    secondText: String,
    firstAction: () -> Unit,
    secondAction: () -> Unit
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
                            text = title,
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
                    RingingContent(
                        page,
                        name,
                        timerExpiredTime,
                        firstText,
                        secondText,
                        firstAction,
                        secondAction
                    )
                }
            }
        }
    }
}

@Composable
fun RingingContent(
    page: Page,
    name: String,
    timerExpiredTime: Long?,
    firstText: String,
    secondText: String,
    firstAction: () -> Unit,
    secondAction: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val is24Hour = remember { DateFormat.is24HourFormat(context) }

    var timeText by remember { mutableStateOf(AnnotatedString("")) }

    LaunchedEffect(context) {
        if (page == Page.Alarm) {
            while (true) {
                val now = LocalTime.now()
                timeText = TimeF.toLocalizedTime(
                    hour = now.hour,
                    minute = now.minute,
                    is24Hour = is24Hour
                )
                delay(5000L.milliseconds)
            }
        } else if (page == Page.Timer && timerExpiredTime != null) {
            while (true) {
                val now = System.currentTimeMillis()
                timeText = AnnotatedString(
                    TimeF(timerExpiredTime - now).toTimerSeconds()
                )
                delay(250.milliseconds)
            }
        }
    }

    val colorScheme = MaterialTheme.colorScheme
    val buttonData = remember(page, colorScheme) {
        val isAlarm = page == Page.Alarm
        if (isAlarm) {
            Pair(
                colorScheme.primary to colorScheme.onPrimary,
                R.drawable.round_snooze_24 to R.drawable.round_stop_24
            )
        } else {
            Pair(
                colorScheme.secondaryContainer to colorScheme.onSecondaryContainer,
                R.drawable.round_refresh_24 to R.drawable.round_exposure_plus_1_24
            )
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
            text = timeText,
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .animateBlink(),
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
            text = name,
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
            val (colors, icons) = buttonData
            val buttonModifier = Modifier
                .weight(1f)
                .height(100.dp)
                .padding(8.dp)

            AnimatedButton(
                onClick = firstAction,
                modifier = buttonModifier,
                containerColor = colors.first,
                contentColor = colors.second,
            ) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    painter = painterResource(icons.first),
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(text = firstText)
            }
            AnimatedButton(
                onClick = secondAction,
                modifier = buttonModifier
            ) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    painter = painterResource(icons.second),
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(text = secondText)
            }
        }
    }
}

@Preview(
    showSystemUi = true
)
@Composable
fun RingingScreenPreview() {
    AppTheme(
        appThemeMode = AppThemeMode.Dark.ordinal,
        appThemeColor = AppThemeColor.STANDARD.hex,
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
                    RingingContent(
                        name = "Go to finish your preparing, Alarm is ringing",
                        page = Page.Alarm,
                        timerExpiredTime = null,
                        firstText = "Snooze 10 min",
                        secondText = "Dismiss",
                        firstAction = {},
                        secondAction = {}
                    )
                }
            }
        }
    }
}
