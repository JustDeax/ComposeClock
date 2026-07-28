package com.justdeax.composeclock.alarm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.ui.FloatingStandardDoubleActionButton
import com.justdeax.composeclock.ui.ScreenPreview
import com.justdeax.composeclock.ui.animateLazyItem
import com.justdeax.composeclock.util.TimeF

val alarms = mutableStateListOf(
    Alarm(
        id = 0,
        enabled = true,
        timeInMinutes = 5,
        weekdays = setOf(
            Weekday.MONDAY,
            Weekday.TUESDAY,
            Weekday.WEDNESDAY,
            Weekday.THURSDAY,
            Weekday.FRIDAY
        ),
        name = "Go to workout"
    ),
    Alarm(
        id = 1,
        enabled = false,
        timeInMinutes = 8 * 60,
        weekdays = setOf(
            Weekday.MONDAY,
            Weekday.TUESDAY,
            Weekday.THURSDAY,
            Weekday.FRIDAY,
            Weekday.SATURDAY
        )
    ),
    Alarm(
        id = 2,
        enabled = false,
        timeInMinutes = 12 * 60 + 10,
        weekdays = setOf(),
        name = "Finish your preparing"
    ),
    Alarm(
        id = 3,
        enabled = true,
        timeInMinutes = 20 * 60 + 25,
        weekdays = setOf()
    )
)

@Composable
fun AlarmScreen(isPortrait: Boolean) {
    AlarmScreenContent(
        isPortrait = isPortrait,
        alarms = remember { alarms }
    )
}

@Composable
fun AlarmScreenContent(
    isPortrait: Boolean,
    alarms: List<Alarm>
) {
    val context = LocalContext.current

    Box(
        Modifier
            .fillMaxSize()
            .background(
                if (alarms.isEmpty()) MaterialTheme.colorScheme.surfaceContainer
                else MaterialTheme.colorScheme.background
            )
    ) {
        if (alarms.isEmpty()) {
            Text(
                text = "No alarms\n\nPress the add button to create new alarm",
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                softWrap = true,
                style = MaterialTheme.typography.headlineMedium
            )
        }
        val inactiveBackground = MaterialTheme.colorScheme.surfaceContainer
        val inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        val activeBackground = MaterialTheme.colorScheme.secondaryContainer
        val activeColor = MaterialTheme.colorScheme.onSecondaryContainer

        val inactiveWeekdaysTextStyle = remember {
            TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                textAlign = TextAlign.Start,
                color = inactiveColor
            )
        }
        val inactiveTimeInMinutesTextStyle = remember {
            TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Light,
                fontSize = 48.sp,
                textAlign = TextAlign.Start,
                letterSpacing = 2.sp,
                color = inactiveColor
            )
        }
        val activeWeekdaysTextStyle = remember {
            TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                textAlign = TextAlign.Start,
                color = activeColor
            )
        }
        val activeTimeInMinutesTextStyle = remember {
            TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 48.sp,
                textAlign = TextAlign.Start,
                letterSpacing = 2.sp,
                color = activeColor
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(if (isPortrait) 1 else 2),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(alarms, key = { it.id }) { alarm ->
                Surface(
                    modifier = animateLazyItem().fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color =
                        if (alarm.enabled) activeBackground
                        else inactiveBackground
                ) {
                    Box(Modifier.padding(16.dp)) {
                        Column {
                            Text(
                                text = alarm.toLocalizedAlarmWords(context),
                                style =
                                    if (alarm.enabled) activeWeekdaysTextStyle
                                    else inactiveWeekdaysTextStyle
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = TimeF.toLocalizedMinutes(
                                    alarm.timeInMinutes,
                                    true
                                ),
                                style =
                                    if (alarm.enabled) activeTimeInMinutesTextStyle
                                    else inactiveTimeInMinutesTextStyle
                            )
                        }

                        Switch(
                            checked = alarm.enabled,
                            onCheckedChange = { _ -> },
                            modifier = Modifier.align(Alignment.CenterEnd)
                        )
                    }
                }
            }
        }

        FloatingStandardDoubleActionButton(
            modifier = Modifier
                .padding(8.dp)
                .align(Alignment.BottomEnd),
            firstSize = 68.dp,
            secondsSize = 64.dp,
            firstAction = {},
            secondAction = { }
        )
    }
}

@Preview(
    showSystemUi = true
)
@Composable
fun AlarmScreenPreview() {
    ScreenPreview(
        isPortrait = true,
        title = stringResource(R.string.alarm),
        page = Page.Alarm
    ) {
        AlarmScreenContent(
            isPortrait = true,
            alarms = emptyList()
        )
    }
}