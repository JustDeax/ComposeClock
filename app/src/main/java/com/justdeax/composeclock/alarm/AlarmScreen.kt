package com.justdeax.composeclock.alarm

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.provider.Settings
import android.text.format.DateFormat
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxDefaults
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.EMPTY_LIST
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.ui.FloatingStandardDoubleActionButton
import com.justdeax.composeclock.ui.ScreenPreview
import com.justdeax.composeclock.ui.SettingsRow
import com.justdeax.composeclock.ui.SheetSettingsRow
import com.justdeax.composeclock.ui.ToastManager
import com.justdeax.composeclock.ui.Typography
import com.justdeax.composeclock.ui.animateLazyItem
import com.justdeax.composeclock.ui.dialog.TimePickerDialog
import com.justdeax.composeclock.util.TimeF
import com.justdeax.composeclock.util.toLocalizedAlarmMinutes
import kotlinx.coroutines.launch

@Composable
fun AlarmScreen(
    isPortrait: Boolean,
    alarm: AlarmViewModel,
) {
    val alarms by alarm.alarms.collectAsStateWithLifecycle()
    val isVolumeLow by alarm.isVolumeLow.collectAsStateWithLifecycle()

    AlarmScreenContent(
        isPortrait = isPortrait,
        alarms = alarms,
        isVolumeLow = isVolumeLow,
        add = alarm::add,
        update = alarm::update,
        remove = alarm::remove
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AlarmScreenContent(
    isPortrait: Boolean,
    alarms: List<Alarm>,
    isVolumeLow: Boolean,
    add: (Int) -> Unit,
    update: (Alarm) -> Unit,
    remove: (Alarm) -> Unit
) {
    val context = LocalContext.current
    val is24Hour = remember(context) { DateFormat.is24HourFormat(context) }

    var timePickerAlarmId by remember { mutableStateOf<String?>(null) }
    var editBottomSheetAlarmId by remember { mutableStateOf<String?>(null) }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                if (alarms.isEmpty()) MaterialTheme.colorScheme.surfaceContainer
                else MaterialTheme.colorScheme.background
            )
    ) {
        val inactiveBackground = MaterialTheme.colorScheme.surfaceContainer
        val inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        val activeBackground = MaterialTheme.colorScheme.secondaryContainer
        val activeColor = MaterialTheme.colorScheme.onSecondaryContainer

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

        LazyVerticalGrid(
            columns = GridCells.Adaptive(350.dp),
            contentPadding = PaddingValues(
                bottom = (100 + 8 + 8).dp
            ),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = activeBackground
                ) {
                    Column {
                        Text(
                            text = stringResource(getGreetingResource()),
                            style = activeWordsTextStyle,
                            fontSize = 32.sp,
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )

                        if (isVolumeLow) {
                            SettingsRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        start = 8.dp,
                                        bottom = 8.dp,
                                        end = 8.dp
                                    ),
                            ) {
                                Text(
                                    text = stringResource(R.string.alarm_volume_is_low),
                                    modifier = Modifier.weight(1f),
                                    softWrap = true,
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Spacer(Modifier.width(12.dp))
                                Button(
                                    onClick = {
                                        val audioManager =
                                            context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

                                        val panelShown = runCatching {
                                            audioManager?.adjustStreamVolume(
                                                AudioManager.STREAM_ALARM,
                                                AudioManager.ADJUST_SAME,
                                                AudioManager.FLAG_SHOW_UI
                                            )
                                            true
                                        }.getOrDefault(false)

                                        if (!panelShown || audioManager == null) {
                                            val intent =
                                                Intent(Settings.ACTION_SOUND_SETTINGS).apply {
                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                }
                                            context.startActivity(intent)
                                        }
                                    }
                                ) {
                                    Text(stringResource(R.string.open_settings))
                                }
                            }
                        }
                    }
                }
            }
            items(alarms, key = { it.id }) { alarm ->
                val dismissState = rememberSwipeToDismissBoxState(
                    SwipeToDismissBoxValue.Settled,
                    SwipeToDismissBoxDefaults.positionalThreshold
                )

                LaunchedEffect(dismissState.currentValue) {
                    if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) remove(alarm)
                }

                SwipeToDismissBox(
                    state = dismissState,
                    modifier = animateLazyItem(),
                    backgroundContent = {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(24.dp))
                                .background(MaterialTheme.colorScheme.errorContainer)
                                .padding(horizontal = 20.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.round_do_not_disturb_24),
                                contentDescription = null,
                                modifier = Modifier.align(Alignment.CenterStart),
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Icon(
                                painter = painterResource(R.drawable.round_do_not_disturb_24),
                                contentDescription = null,
                                modifier = Modifier.align(Alignment.CenterEnd),
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    },
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable {
                                editBottomSheetAlarmId = alarm.id
                            },
                        shape = RoundedCornerShape(24.dp),
                        color =
                            if (alarm.enable) activeBackground
                            else inactiveBackground
                    ) {
                        val localizedWords = remember(alarm, context) {
                            alarm.toLocalizedAlarmWords(context)
                        }
                        val localizedTime = remember(alarm) {
                            TimeF.toLocalizedAlarmMinutes(alarm.timeInMinutes, is24Hour)
                        }

                        Box(Modifier.padding(16.dp)) {
                            Column {
                                Text(
                                    text = localizedWords,
                                    style =
                                        if (alarm.enable) activeWordsTextStyle
                                        else inactiveWordsTextStyle,
                                    overflow = TextOverflow.Ellipsis,
                                    maxLines = 1
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = localizedTime,
                                    style =
                                        if (alarm.enable) activeTimeInMinutesTextStyle
                                        else inactiveTimeInMinutesTextStyle,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { timePickerAlarmId = alarm.id }
                                )
                            }
                            Switch(
                                checked = alarm.enable,
                                onCheckedChange = { enable ->
                                    update(alarm.copy(enable = enable))
                                    if (enable) {
                                        ToastManager.show(
                                            AlarmScheduler.calculateElapsedTime(
                                                context,
                                                alarm.timeInMinutes,
                                                alarm.weekdays
                                            )
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .align(Alignment.CenterEnd)
                            )
                        }
                    }
                }
            }
        }

        FloatingStandardDoubleActionButton(
            modifier = Modifier
                .padding(bottom = 8.dp, end = 8.dp)
                .align(Alignment.BottomEnd),
            firstSize = 100.dp,
            secondsSize = null,
            firstAction = { timePickerAlarmId = EMPTY_LIST },
            secondAction = {}
        )
    }

    if (timePickerAlarmId != null) {
        val currentAlarm = remember(timePickerAlarmId) {
            alarms.find { it.id == timePickerAlarmId }
        }

        TimePickerDialog(
            isPortrait = isPortrait,
            timeInMinutes = currentAlarm?.timeInMinutes ?: 0,
            is24Hour = is24Hour,
            onDismiss = { timePickerAlarmId = null }
        ) { hour, minute ->
            val timeInMinutes = hour * 60 + minute
            val updatedAlarm = if (currentAlarm == null) {
                add(timeInMinutes)
                Alarm()
            } else {
                update(currentAlarm.copy(timeInMinutes = timeInMinutes))
                currentAlarm
            }

            if (updatedAlarm.enable) {
                ToastManager.show(
                    AlarmScheduler.calculateElapsedTime(
                        context,
                        timeInMinutes,
                        updatedAlarm.weekdays
                    )
                )
            }

            timePickerAlarmId = null
        }
    }

    if (editBottomSheetAlarmId != null) {
        val currentAlarm = remember(editBottomSheetAlarmId, alarms) {
            alarms.find { it.id == editBottomSheetAlarmId }
        } ?: return

        EditBottomSheet(
            is24Hour = is24Hour,
            currentAlarm = currentAlarm,
            update = update,
            updateTime = { timePickerAlarmId = editBottomSheetAlarmId },
            remove = remove,
            onDismissRequest = { editBottomSheetAlarmId = null }
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun EditBottomSheet(
    is24Hour: Boolean,
    currentAlarm: Alarm,
    update: (Alarm) -> Unit,
    updateTime: () -> Unit,
    remove: (Alarm) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val bottomSheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = bottomSheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.98f),
        tonalElevation = 8.dp
    ) {
        val launchDismiss = {
            scope.launch { bottomSheetState.hide() }
                .invokeOnCompletion {
                    if (!bottomSheetState.isVisible) onDismissRequest()
                }
        }
        val localizedTime = remember(currentAlarm) {
            TimeF.toLocalizedAlarmMinutes(currentAlarm.timeInMinutes, is24Hour)
        }

        var alarm by remember { mutableStateOf(currentAlarm) }

        LaunchedEffect(currentAlarm) {
            alarm = currentAlarm
        }

        Box(
            Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = (46 + 12 + 12).dp),
                verticalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { updateTime() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = localizedTime,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 48.sp,
                            textAlign = TextAlign.Start,
                            letterSpacing = 2.sp
                        )
                    )
                    Spacer(Modifier.width(12.dp))
                    OutlinedButton(
                        onClick = updateTime
                    ) {
                        Text(stringResource(R.string.edit))
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    getSortedWeekdays().forEach { weekday ->
                        val selected = alarm.weekdays.contains(weekday)

                        val roundedCornerAnimation by animateIntAsState(
                            targetValue = if (selected) 100 else 20,
                            animationSpec = tween(
                                durationMillis = 200,
                                easing = FastOutSlowInEasing
                            ),
                        )

                        Button(
                            onClick = {
                                alarm = alarm.copy(
                                    weekdays =
                                        if (selected) alarm.weekdays.minus(weekday)
                                        else alarm.weekdays.plus(weekday)
                                )
                            },
                            shape = RoundedCornerShape(roundedCornerAnimation),
                            contentPadding = PaddingValues(6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor =
                                    if (selected) MaterialTheme.colorScheme.secondaryContainer
                                    else MaterialTheme.colorScheme.background,
                                contentColor =
                                    if (selected) MaterialTheme.colorScheme.onSecondaryContainer
                                    else MaterialTheme.colorScheme.onBackground
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .aspectRatio(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(weekday.shortTitleRes),
                                    autoSize = TextAutoSize.StepBased(
                                        minFontSize = 10.sp,
                                        maxFontSize = 100.sp,
                                        stepSize = 1.sp
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    SheetSettingsRow(
                        text = stringResource(R.string.alarm_name),
                        drawRes = R.drawable.round_label_24,
                        onClick = {}
                    ) {
                        OutlinedTextField(
                            value = alarm.name,
                            onValueChange = { alarm = alarm.copy(name = it) },
                            placeholder = { Text(stringResource(R.string.alarm_name)) },
                            singleLine = false,
                            shape = RoundedCornerShape(24.dp)
                        )
                    }
                }
            }

            FilledTonalButton(
                onClick = {
                    remove(currentAlarm)
                    launchDismiss()
                },
                modifier = Modifier
                    .height(46.dp)
                    .align(Alignment.BottomStart)
            ) {
                Text(
                    text = "Delete",
                    style = Typography.titleMedium
                )
            }

            Button(
                onClick = {
                    update(alarm.copy(timeInMinutes = currentAlarm.timeInMinutes))
                    launchDismiss()
                },
                modifier = Modifier
                    .height(46.dp)
                    .align(Alignment.BottomEnd)
            ) {
                Text(
                    text = "Save",
                    style = Typography.titleMedium
                )
            }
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
            enable = true,
            name = "Go to workout",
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
            enable = false,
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
            enable = false,
            name = "Finish your preparing",
            timeInMinutes = 12 * 60 + 10,
            weekdays = setOf()
        ),
        Alarm(
            enable = true,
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
            isVolumeLow = false,
            add = { _ -> },
            update = { _ -> },
            remove = { _ -> }
        )
    }
}