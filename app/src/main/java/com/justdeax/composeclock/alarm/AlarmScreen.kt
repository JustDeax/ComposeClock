package com.justdeax.composeclock.alarm

import android.text.format.DateFormat
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.ui.FloatingStandardDoubleActionButton
import com.justdeax.composeclock.ui.ScreenPreview
import com.justdeax.composeclock.ui.animateLazyItem
import com.justdeax.composeclock.ui.dialog.TimePickerDialog
import com.justdeax.composeclock.util.TimeF

@Composable
fun AlarmScreen(
    isPortrait: Boolean,
    viewModel: AlarmViewModel,
) {
    val alarms by viewModel.alarms.collectAsState()

    AlarmScreenContent(
        isPortrait = isPortrait,
        alarms = alarms,
        is24Hour = 0,
        add = viewModel::add,
        update = viewModel::update,
        remove = viewModel::remove
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AlarmScreenContent(
    isPortrait: Boolean,
    alarms: List<Alarm>,
    is24Hour: Int,
    add: (Int) -> Unit,
    update: (Int, Alarm) -> Unit,
    remove: (Int) -> Unit
) {
    val context = LocalContext.current
    val is24Hour = remember {
        when (is24Hour) {
            1 -> false
            2 -> true
            else -> DateFormat.is24HourFormat(context)
        }
    }

    var showTimePickerDialog by remember { mutableStateOf(value = false) }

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
                text = stringResource(R.string.no_alarms),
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
        val activeColor = MaterialTheme.colorScheme.primaryFixed

        val inactiveWordsTextStyle = remember {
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
        val activeWordsTextStyle = remember {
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
            itemsIndexed(alarms, key = { _, alarm -> alarm.id }) { index, alarm ->
                Surface(
                    modifier = animateLazyItem()
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .combinedClickable(
                            onClick = {},
                            onLongClick = { remove(index) }
                        ),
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
                                    if (alarm.enabled) activeWordsTextStyle
                                    else inactiveWordsTextStyle,
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(6.dp))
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
                            onCheckedChange = {
                                update(
                                    index,
                                    Alarm(
                                        id = alarm.id,
                                        enabled = it,
                                        name = alarm.name,
                                        timeInMinutes = alarm.timeInMinutes,
                                        weekdays = alarm.weekdays
                                    )
                                )
                            },
                            modifier = Modifier
                                .fillMaxHeight()
                                .align(Alignment.CenterEnd)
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
            firstAction = { showTimePickerDialog = true },
            secondAction = {}
        )
    }

    if (showTimePickerDialog) {
        TimePickerDialog(
            isPortrait = isPortrait,
            is24Hour = is24Hour,
            onDismiss = { showTimePickerDialog = false },
        ) { hour, minute ->
            add(hour * 60 + minute)
            showTimePickerDialog = false
        }
    }
}

@Preview(
    showSystemUi = true
)
@Composable
fun AlarmScreenPreview() {
    val alarms = listOf(
        Alarm(
            enabled = true,
            name = "Go to workout gjjfjg jj fdj jfj fj fdjfgjfd jgfjdjj jfgdj fjf djfdgfdj gfjfj jfjfjjfj jf j fjf j",
            timeInMinutes = 5 * 60,
            weekdays = setOf(
                Weekday.MONDAY,
                Weekday.TUESDAY,
                Weekday.WEDNESDAY,
                Weekday.THURSDAY,
                Weekday.FRIDAY
            ),
        ),
        Alarm(
            enabled = false,
            name = "",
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
            enabled = false,
            name = "Finish your preparing",
            timeInMinutes = 12 * 60 + 10,
            weekdays = setOf()
        ),
        Alarm(
            enabled = true,
            name = "",
            timeInMinutes = 20 * 60 + 25,
            weekdays = setOf()
        )
    )

    ScreenPreview(
        isPortrait = true,
        title = stringResource(R.string.alarm),
        page = Page.Alarm
    ) {
        AlarmScreenContent(
            isPortrait = true,
            alarms = alarms,
            is24Hour = 0,
            add = { _ -> },
            update = { _, _ -> },
            remove = { _ -> }
        )
    }
}