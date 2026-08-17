package com.justdeax.composeclock.alarm

import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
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
import com.justdeax.composeclock.activity.ScreenSaverActivity
import com.justdeax.composeclock.data.EMPTY_LIST
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.ui.AppScreenPreview
import com.justdeax.composeclock.ui.FloatingStandardDoubleActionButton
import com.justdeax.composeclock.ui.SettingsRow
import com.justdeax.composeclock.ui.SheetSettingsRow
import com.justdeax.composeclock.ui.ToastManager
import com.justdeax.composeclock.ui.Typography
import com.justdeax.composeclock.ui.animateLazyItem
import com.justdeax.composeclock.ui.dialog.AlarmSoundPickerDialog
import com.justdeax.composeclock.ui.dialog.DatePickerDialog
import com.justdeax.composeclock.ui.dialog.TimePickerDialog
import com.justdeax.composeclock.ui.dialog.getArSound
import com.justdeax.composeclock.ui.dialog.getFormattedStringFromDate
import com.justdeax.composeclock.util.SoundUtil
import com.justdeax.composeclock.util.TimeF
import kotlinx.coroutines.launch

@Composable
fun AlarmScreen(
    isPortrait: Boolean,
    alarm: AlarmViewModel
) {
    val alarms by alarm.alarms.collectAsStateWithLifecycle()
    val weekdaysOrder by alarm.weekdaysOrderState.collectAsStateWithLifecycle()
    val isVolumeLow by alarm.isVolumeLow.collectAsStateWithLifecycle()

    val add = remember(alarm) {
        { timeInMinutes: Int, onResult: (String?) -> Unit ->
            alarm.add(timeInMinutes, onResult)
        }
    }
    val update = remember(alarm) {
        { updatedAlarm: Alarm, onResult: (String?) -> Unit ->
            alarm.update(updatedAlarm, onResult)
        }
    }
    val remove = remember(alarm) {
        { removedAlarm: Alarm -> alarm.remove(removedAlarm) }
    }

    AlarmScreenContent(
        isPortrait = isPortrait,
        alarms = alarms,
        weekdaysOrder = weekdaysOrder,
        isVolumeLow = isVolumeLow,
        add = add,
        update = update,
        remove = remove
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AlarmScreenContent(
    isPortrait: Boolean,
    alarms: List<Alarm>,
    weekdaysOrder: WeekdaysOrder,
    isVolumeLow: Boolean,
    add: (Int, (String?) -> Unit) -> Unit,
    update: (Alarm, (String?) -> Unit) -> Unit,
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
        val background = MaterialTheme.colorScheme.surfaceContainer
        val color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        val activeBackground = MaterialTheme.colorScheme.primaryContainer
        val activeColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
        val weekdaysTextStyle = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            textAlign = TextAlign.Start,
            color = color
        )
        val timeTextStyle = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Light,
            fontSize = 48.sp,
            textAlign = TextAlign.Start,
            letterSpacing = 2.sp,
            color = color
        )
        val activeWeekdaysTextStyle = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            textAlign = TextAlign.Start,
            color = activeColor
        )
        val activeTimeTextStyle = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Bold,
            fontSize = 48.sp,
            textAlign = TextAlign.Start,
            letterSpacing = 2.sp,
            color = activeColor
        )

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
                GreetingSurface(context, activeColor, activeBackground, isVolumeLow)
            }
            items(alarms, key = { it.id }) { alarm ->
                val weekdaysText = remember(alarm, context) {
                    alarm.toLocalizedWeekdaysText(context, weekdaysOrder)
                }
                val timeText = remember(alarm) {
                    TimeF.toLocalizedAlarmMinutes(
                        alarm.timeInMinutes,
                        is24Hour,
                        alarm.soundUri == SoundUtil.SILENT
                    )
                }

                AlarmItem(
                    alarm = alarm,
                    modifier = animateLazyItem(),
                    weekdaysText = weekdaysText,
                    timeText = timeText,
                    update = update,
                    remove = remove,
                    timePickerAction = { timePickerAlarmId = alarm.id },
                    editBottomSheetAction = { editBottomSheetAlarmId = alarm.id },
                    background =
                        if (alarm.enable) activeBackground
                        else background,
                    weekdaysTextStyle =
                        if (alarm.enable) activeWeekdaysTextStyle
                        else weekdaysTextStyle,
                    timeTextStyle =
                        if (alarm.enable) activeTimeTextStyle
                        else timeTextStyle
                )
            }
        }

        FloatingStandardDoubleActionButton(
            modifier = Modifier
                .padding(bottom = 8.dp, end = 8.dp)
                .align(Alignment.BottomEnd),
            firstSize = 100.dp,
            secondsSize = 90.dp,
            firstAction = { timePickerAlarmId = EMPTY_LIST },
            secondAction = {
                val intent = Intent(context, ScreenSaverActivity::class.java)
                context.startActivity(intent)
            }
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

            if (currentAlarm == null) {
                add(timeInMinutes) { text ->
                    if (text != null) ToastManager.show(text)
                }
            } else {
                update(currentAlarm.copy(timeInMinutes = timeInMinutes)) { text ->
                    if (currentAlarm.enable && text != null) ToastManager.show(text)
                }
            }
            timePickerAlarmId = null
        }
    }

    if (editBottomSheetAlarmId != null) {
        val currentAlarm = remember(editBottomSheetAlarmId, alarms) {
            alarms.find { it.id == editBottomSheetAlarmId }
        } ?: return

        EditBottomSheet(
            isPortrait = isPortrait,
            is24Hour = is24Hour,
            weekdaysOrder = weekdaysOrder,
            currentAlarm = currentAlarm,
            update = update,
            updateTime = { timePickerAlarmId = editBottomSheetAlarmId },
            remove = remove,
            onDismissRequest = { editBottomSheetAlarmId = null }
        )
    }
}

@Composable
fun AlarmItem(
    alarm: Alarm,
    modifier: Modifier,
    weekdaysText: String,
    timeText: AnnotatedString,
    update: (Alarm, (String?) -> Unit) -> Unit,
    remove: (Alarm) -> Unit,
    timePickerAction: () -> Unit,
    editBottomSheetAction: () -> Unit,
    background: Color,
    weekdaysTextStyle: TextStyle,
    timeTextStyle: TextStyle,
) {
    val dismissState = rememberSwipeToDismissBoxState(
        SwipeToDismissBoxValue.Settled,
        SwipeToDismissBoxDefaults.positionalThreshold
    )

    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) remove(alarm)
    }

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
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
                .clickable { editBottomSheetAction() },
            shape = RoundedCornerShape(24.dp),
            color = background
        ) {
            Box(Modifier.padding(16.dp)) {
                Column {
                    Text(
                        text = weekdaysText,
                        style = weekdaysTextStyle,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = timeText,
                        style = timeTextStyle,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { timePickerAction() }
                    )
                }
                Switch(
                    checked = alarm.enable,
                    onCheckedChange = { enable ->
                        update(alarm.copy(enable = enable)) { text ->
                            if (enable && text != null) ToastManager.show(text)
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

@Composable
fun GreetingSurface(
    context: Context,
    color: Color,
    background: Color,
    isVolumeLow: Boolean
) {
    val openVolumeSettings = {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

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

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = background
    ) {
        Column {
            val greetingRes = remember {
                val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                when (hour) {
                    in 4..11 -> R.string.good_morning
                    in 12..16 -> R.string.good_afternoon
                    in 17..22 -> R.string.good_evening
                    else -> R.string.good_night
                }
            }

            Text(
                text = stringResource(greetingRes),
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Start,
                    color = color
                ),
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
                    Button(onClick = openVolumeSettings) {
                        Text(stringResource(R.string.open_settings))
                    }
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun EditBottomSheet(
    isPortrait: Boolean,
    is24Hour: Boolean,
    weekdaysOrder: WeekdaysOrder,
    currentAlarm: Alarm,
    update: (Alarm, (String?) -> Unit) -> Unit,
    updateTime: () -> Unit,
    remove: (Alarm) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var showDatePickerDialog by remember { mutableStateOf(false) }
    var showSoundPickerDialog by remember { mutableStateOf(false) }
    var alarm by remember { mutableStateOf(currentAlarm) }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = bottomSheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.98f),
        tonalElevation = 8.dp
    ) {
        val context = LocalContext.current
        val launchDismiss = {
            scope.launch { bottomSheetState.hide() }
                .invokeOnCompletion {
                    if (!bottomSheetState.isVisible) onDismissRequest()
                }
        }
        val timeText = remember(currentAlarm) {
            TimeF.toLocalizedAlarmMinutes(currentAlarm.timeInMinutes, is24Hour)
        }
        val scheduleText = remember(alarm) {
            getFormattedStringFromDate(
                context,
                when {
                    alarm.enable && alarm.selectedDay != null -> alarm.selectedDay
                    alarm.enable -> alarm.scheduledDay
                    else -> null
                }
            )
        }

        Box(
            Modifier
                .fillMaxWidth()
                .padding(6.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(bottom = (46 + 12 + 12).dp),
                verticalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { updateTime() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = timeText,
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val sortedWeekdays = remember { weekdaysOrder.getSortedWeekdays() }
                    sortedWeekdays.forEach { weekday ->
                        val selected = alarm.weekdays.contains(weekday)

                        WeekdayItem(
                            weekday = weekday,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                            selected = selected
                        ) {
                            alarm = alarm.copy(
                                enable = true,
                                weekdays =
                                    if (selected) alarm.weekdays.minus(weekday)
                                    else alarm.weekdays.plus(weekday),
                                selectedDay = null
                            )
                        }
                    }
                }

                val selectDayOnClick = {
                    if (alarm.selectedDay == null) {
                        showDatePickerDialog = true
                    } else {
                        alarm = alarm.copy(enable = false, selectedDay = null)
                    }
                }
                SettingsRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = selectDayOnClick)
                ) {
                    Text(
                        text = scheduleText,
                        maxLines = 1,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Button(onClick = selectDayOnClick) {
                        Text(
                            text = stringResource(if (alarm.selectedDay == null) R.string.select_date else R.string.cancel),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.Start
                    ) {
                        SheetSettingsRow(
                            text = stringResource(R.string.name),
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

                        AlarmFloatingSpacer()

                        val soundOnClick = {
                            showSoundPickerDialog = true
                        }
                        SheetSettingsRow(
                            text = stringResource(R.string.sound),
                            drawRes =
                                if (alarm.soundUri != SoundUtil.SILENT) R.drawable.round_volume_up_24
                                else R.drawable.round_volume_off_24,
                            onClick = soundOnClick
                        ) {
                            val context = LocalContext.current
                            ElevatedButton(onClick = soundOnClick) {
                                Text(
                                    text = getArSound(context, alarm.soundUri),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                        AlarmFloatingSpacer()

                        val vibrateOnClick = {
                            alarm = alarm.copy(vibrate = !alarm.vibrate)
                        }
                        SheetSettingsRow(
                            text = stringResource(R.string.vibrate),
                            drawRes = R.drawable.round_vibration_24,
                            onClick = vibrateOnClick
                        ) {
                            Switch(
                                checked = alarm.vibrate,
                                onCheckedChange = { _ -> vibrateOnClick() }
                            )
                        }
                    }
                }
            }

            FilledTonalButton(
                onClick = {
                    remove(currentAlarm)
                    launchDismiss()
                },
                modifier = Modifier.align(Alignment.BottomStart)
            ) {
                Text(
                    text = stringResource(R.string.delete),
                    style = Typography.titleMedium
                )
            }

            Button(
                onClick = {
                    update(alarm.copy(timeInMinutes = currentAlarm.timeInMinutes)) {}
                    launchDismiss()
                },
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Text(
                    text = stringResource(R.string.save),
                    style = Typography.titleMedium
                )
            }
        }
    }

    if (showDatePickerDialog) {
        DatePickerDialog(
            timeInMinutes = currentAlarm.timeInMinutes,
            onDateSelected = { date ->
                alarm = alarm.copy(enable = true, weekdays = emptySet(), selectedDay = date)
            },
            onDismiss = {
                showDatePickerDialog = false
            }
        )
    }

    if (showSoundPickerDialog) {
        AlarmSoundPickerDialog(
            isPortrait = isPortrait,
            currentUri = alarm.soundUri,
            onDismiss = { showSoundPickerDialog = false },
            onConfirm = { i ->
                alarm = alarm.copy(soundUri = i)
                showSoundPickerDialog = false
            }
        )
    }
}

@Composable
fun WeekdayItem(
    weekday: Weekday,
    modifier: Modifier,
    selected: Boolean,
    onClick: () -> Unit
) {
    val roundedCornerAnimation by animateIntAsState(
        targetValue = if (selected) 100 else 20,
        animationSpec = tween(
            durationMillis = 200,
            easing = FastOutSlowInEasing
        ),
    )

    Button(
        onClick = onClick,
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
        modifier = modifier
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

@Composable
fun AlarmFloatingSpacer() {
    Spacer(
        Modifier
            .fillMaxWidth()
            .height(6.dp)
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerLow.copy(
                    alpha = 0.98f
                )
            )
    )
}

@Preview(
    showSystemUi = true
)
@Composable
fun AlarmAppScreenPreview() {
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

//    val emptyAlarms = emptyList<Alarm>()

    AppScreenPreview(
        isPortrait = true,
        title = stringResource(R.string.alarm),
        page = Page.Alarm
    ) {
        AlarmScreenContent(
            isPortrait = true,
            alarms = alarms,
            weekdaysOrder = WeekdaysOrder(Weekday.MONDAY.ordinal),
            isVolumeLow = false,
            add = { _, _ -> },
            update = { _, _ -> },
            remove = { _ -> }
        )
    }
}
