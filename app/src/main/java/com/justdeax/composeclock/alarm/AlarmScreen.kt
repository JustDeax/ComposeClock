package com.justdeax.composeclock.alarm

import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
import android.media.AudioManager
import android.provider.Settings
import android.text.format.DateFormat
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxDefaults
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.justdeax.composeclock.data.EMPTY_LIST
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.ui.AnimatedButton
import com.justdeax.composeclock.ui.AppBottomSheet
import com.justdeax.composeclock.ui.AppScreenPreview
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
import com.justdeax.composeclock.ui.weekdayLetterAutoSizeText
import com.justdeax.composeclock.util.AlarmVolume
import com.justdeax.composeclock.util.SoundUtil
import com.justdeax.composeclock.util.TimeF
import kotlinx.coroutines.launch

@Composable
fun AlarmScreen(alarm: AlarmViewModel) {
    val alarms by alarm.alarms.collectAsStateWithLifecycle()
    val weekdaysOrder by alarm.weekdaysOrderState.collectAsStateWithLifecycle()
    val volume by alarm.volume.collectAsStateWithLifecycle()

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
        alarms = alarms,
        weekdaysOrder = weekdaysOrder,
        volume = volume,
        add = add,
        update = update,
        remove = remove
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AlarmScreenContent(
    alarms: List<Alarm>,
    weekdaysOrder: WeekdaysOrder,
    volume: AlarmVolume,
    add: (Int, (String?) -> Unit) -> Unit,
    update: (Alarm, (String?) -> Unit) -> Unit,
    remove: (Alarm) -> Unit
) {
    val context = LocalContext.current
    val is24Hour = remember(context) { DateFormat.is24HourFormat(context) }
    val uiAlarms = remember(alarms, is24Hour, weekdaysOrder) {
        alarms.map { alarm ->
            AlarmUiModel(
                id = alarm.id,
                rawAlarm = alarm,
                weekdaysText = alarm.toLocalizedWeekdaysText(context, weekdaysOrder),
                timeText = TimeF.toLocalizedAlarmTime(
                    timeInMinutes = alarm.timeInMinutes,
                    is24Hour = is24Hour,
                    silentMode = alarm.soundUri == SoundUtil.SILENT
                )
            )
        }
    }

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
                GreetingSurface(volume)
            }
            items(uiAlarms, key = { it.id }) { uiAlarm ->
                AlarmItem(
                    alarm = uiAlarm.rawAlarm,
                    modifier = animateLazyItem(),
                    weekdaysText = uiAlarm.weekdaysText,
                    timeText = uiAlarm.timeText,
                    update = update,
                    remove = remove,
                    timePickerAction = { timePickerAlarmId = uiAlarm.id },
                    editBottomSheetAction = { editBottomSheetAlarmId = uiAlarm.id }
                )
            }
        }

        AnimatedButton(
            onClick = { timePickerAlarmId = EMPTY_LIST },
            modifier = Modifier
                .size(100.dp)
                .padding(bottom = 16.dp, end = 16.dp)
                .align(Alignment.BottomEnd),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            roundedCornerEnd = 100,
            roundedCornerStart = 25
        ) {
            Icon(
                painter = painterResource(R.drawable.round_add_24),
                contentDescription = stringResource(R.string.add_alarm)
            )
        }
    }

    if (timePickerAlarmId != null) {
        val currentAlarm = remember(timePickerAlarmId) {
            alarms.find { it.id == timePickerAlarmId }
        }

        TimePickerDialog(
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
            is24Hour = is24Hour,
            weekdaysOrder = weekdaysOrder,
            alarm = currentAlarm,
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
    editBottomSheetAction: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        SwipeToDismissBoxValue.Settled,
        SwipeToDismissBoxDefaults.positionalThreshold
    )

    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) remove(alarm)
    }

    val color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
    val activeColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)

    val background = MaterialTheme.colorScheme.surfaceContainer
    val activeBackground = MaterialTheme.colorScheme.primaryContainer

    val animatedBackground by animateColorAsState(
        targetValue = if (alarm.enable) activeBackground else background,
        animationSpec = tween(durationMillis = 300)
    )

    val weekdaysTextStyle = if (alarm.enable)
        TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            textAlign = TextAlign.Start,
            color = activeColor
        )
    else
        TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            textAlign = TextAlign.Start,
            color = color
        )

    val timeTextStyle = if (alarm.enable)
        TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Bold,
            fontSize = 48.sp,
            textAlign = TextAlign.Start,
            letterSpacing = 2.sp,
            color = activeColor
        )
    else
        TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Light,
            fontSize = 48.sp,
            textAlign = TextAlign.Start,
            letterSpacing = 2.sp,
            color = color
        )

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
                    painter = painterResource(R.drawable.delete_24dp_e3e3e3_fill0_wght400_grad0_opsz24),
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.CenterStart),
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
                Icon(
                    painter = painterResource(R.drawable.delete_24dp_e3e3e3_fill0_wght400_grad0_opsz24),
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
                .combinedClickable(
                    onClick = {
                        editBottomSheetAction()
                    },
                    onLongClick = {
                        ToastManager.show(R.string.swipe_to_delete_the_alarm)
                    }
                ),
            shape = RoundedCornerShape(24.dp),
            color = animatedBackground
        ) {
            Box(Modifier.padding(18.dp)) {
                Column {
                    Text(
                        text = weekdaysText,
                        style = weekdaysTextStyle,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(8.dp))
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
fun GreetingSurface(volume: AlarmVolume) {
    val context = LocalContext.current
    val background = MaterialTheme.colorScheme.primaryContainer
    val color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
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
                color = color,
                fontWeight = FontWeight.Medium,
                fontSize = 32.sp,
                modifier = Modifier
                    .padding(18.dp)
                    .fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            if (volume != AlarmVolume.NORMAL) {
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
                        text = stringResource(
                            if (volume == AlarmVolume.LOW) R.string.alarm_volume_is_low
                            else R.string.alarm_volume_is_muted
                        ),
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
    is24Hour: Boolean,
    weekdaysOrder: WeekdaysOrder,
    alarm: Alarm,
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
    var uiAlarm by remember { mutableStateOf(alarm) }

    AppBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = bottomSheetState
    ) {
        val context = LocalContext.current
        val launchDismiss = {
            scope.launch { bottomSheetState.hide() }
                .invokeOnCompletion {
                    if (!bottomSheetState.isVisible) onDismissRequest()
                }
        }
        val timeText = remember(alarm) {
            TimeF.toLocalizedAlarmTime(
                timeInMinutes = alarm.timeInMinutes,
                is24Hour = is24Hour,
                silentMode = false
            )
        }
        val scheduleText = remember(uiAlarm) {
            getFormattedStringFromDate(
                context,
                when {
                    uiAlarm.selectedDay != null -> uiAlarm.selectedDay
                    uiAlarm.enable -> uiAlarm.scheduledDay
                    else -> null
                },
                isNamedDate = false
            )
        }
        val scheduleButtonText = stringResource(
            if (uiAlarm.selectedDay == null) R.string.select_date else R.string.remove_date
        )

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
                        val selected = uiAlarm.weekdays.contains(weekday)

                        WeekdayItem(
                            weekday = weekday,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                            selected = selected
                        ) {
                            uiAlarm = uiAlarm.copy(
                                enable = true,
                                weekdays =
                                    if (selected) uiAlarm.weekdays.minus(weekday)
                                    else uiAlarm.weekdays.plus(weekday),
                                selectedDay = null
                            )
                        }
                    }
                }

                val selectDayOnClick = {
                    if (uiAlarm.selectedDay == null) {
                        showDatePickerDialog = true
                    } else {
                        uiAlarm = uiAlarm.copy(enable = false, selectedDay = null)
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
                    TextButton(onClick = selectDayOnClick) {
                        Text(
                            text = scheduleButtonText,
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
                            text = null,
                            drawRes = R.drawable.round_label_24,
                            onClick = {}
                        ) {
                            OutlinedTextField(
                                value = uiAlarm.name,
                                onValueChange = { uiAlarm = uiAlarm.copy(name = it) },
                                modifier = Modifier.fillMaxWidth(),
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
                                if (uiAlarm.soundUri != SoundUtil.SILENT) R.drawable.round_volume_up_24
                                else R.drawable.round_volume_off_24,
                            onClick = soundOnClick
                        ) {
                            val context = LocalContext.current
                            ElevatedButton(onClick = soundOnClick) {
                                Text(
                                    text = getArSound(context, uiAlarm.soundUri),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                        AlarmFloatingSpacer()

                        val vibrateOnClick = {
                            uiAlarm = uiAlarm.copy(vibrate = !uiAlarm.vibrate)
                        }
                        SheetSettingsRow(
                            text = stringResource(R.string.vibrate),
                            drawRes = R.drawable.round_vibration_24,
                            onClick = vibrateOnClick
                        ) {
                            Switch(
                                checked = uiAlarm.vibrate,
                                onCheckedChange = { _ -> vibrateOnClick() }
                            )
                        }
                    }
                }
            }

            FilledTonalButton(
                onClick = {
                    remove(alarm)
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
                    update(uiAlarm.copy(timeInMinutes = alarm.timeInMinutes)) {}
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
            timeInMinutes = alarm.timeInMinutes,
            onDateSelected = { date ->
                uiAlarm = uiAlarm.copy(
                    enable = true,
                    weekdays = emptySet(),
                    selectedDay = date
                )
            },
            onDismiss = {
                showDatePickerDialog = false
            }
        )
    }

    if (showSoundPickerDialog) {
        AlarmSoundPickerDialog(
            currentUri = uiAlarm.soundUri,
            onDismiss = { showSoundPickerDialog = false },
            onConfirm = { i ->
                uiAlarm = uiAlarm.copy(soundUri = i)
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
                autoSize = weekdayLetterAutoSizeText,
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

//    val alarms = emptyList<Alarm>()

    AppScreenPreview(
        isPortrait = true,
        title = stringResource(R.string.alarm),
        page = Page.Alarm
    ) {
        AlarmScreenContent(
            alarms = alarms,
            weekdaysOrder = WeekdaysOrder(Weekday.MONDAY.ordinal),
            volume = AlarmVolume.MUTED,
            add = { _, _ -> },
            update = { _, _ -> },
            remove = { _ -> }
        )
    }
}
