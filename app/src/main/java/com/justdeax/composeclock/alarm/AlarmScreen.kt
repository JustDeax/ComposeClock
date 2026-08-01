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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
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
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.ui.AnimatedButton
import com.justdeax.composeclock.ui.AnimatedToast
import com.justdeax.composeclock.ui.ScreenPreview
import com.justdeax.composeclock.ui.SettingsRow
import com.justdeax.composeclock.ui.SheetSettingsRow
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

    var timePickerAlarmIndex by remember { mutableStateOf<Int?>(null) }
    var editBottomSheetAlarmIndex by remember { mutableStateOf<Int?>(null) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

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
            itemsIndexed(alarms, key = { _, alarm -> alarm.id }) { index, alarm ->
                val dismissState = rememberSwipeToDismissBoxState(
                    SwipeToDismissBoxValue.Settled,
                    SwipeToDismissBoxDefaults.positionalThreshold
                )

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
                                editBottomSheetAlarmIndex = index
                            },
                        shape = RoundedCornerShape(24.dp),
                        color =
                            if (alarm.enable) activeBackground
                            else inactiveBackground
                    ) {
                        val localizedWords = remember(alarm, context) {
                            alarm.toLocalizedAlarmWords(context)
                        }
                        val localizedMessage = remember(alarm.enable) {
                            if (alarm.enable) {
                                AlarmScheduler.calculateElapsedTime(
                                    context,
                                    alarm.timeInMinutes,
                                    alarm.weekdays
                                )
                            } else null
                        }
                        val localizedTime = remember(alarm) {
                            TimeF(alarm.timeInMinutes.toLong() * 60 * 1000)
                                .toLocalizedAlarmMinutes(is24Hour)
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
                                    modifier = Modifier.clickable {
                                        timePickerAlarmIndex = index
                                    }
                                )
                            }
                            Switch(
                                checked = alarm.enable,
                                onCheckedChange = { enable ->
                                    update(alarm.copy(enable = enable))
                                    if (enable) {
                                        toastMessage = localizedMessage
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .align(Alignment.CenterEnd)
                            )
                        }
                    }
                }

                LaunchedEffect(dismissState.currentValue) {
                    if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) remove(alarm)
                }
            }
        }

        AnimatedButton(
            onClick = {
                timePickerAlarmIndex = -1
            },
            modifier = Modifier
                .padding(bottom = 8.dp, end = 8.dp)
                .padding(8.dp)
                .align(Alignment.BottomEnd)
                .size(68.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            roundedCornerEnd = 100,
            roundedCornerStart = 25
        ) {
            Icon(
                painter = painterResource(R.drawable.round_add_24),
                contentDescription = stringResource(R.string.add)
            )
        }

        AnimatedToast(
            message = toastMessage,
            onDismiss = { toastMessage = null },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (timePickerAlarmIndex != null) {
        val alarm = remember(timePickerAlarmIndex) {
            alarms.getOrNull(timePickerAlarmIndex ?: -1)
        }
        TimePickerDialog(
            isPortrait = isPortrait,
            timeInMinutes = alarm?.timeInMinutes ?: 0,
            is24Hour = is24Hour,
            onDismiss = { timePickerAlarmIndex = null },
        ) { hour, minute ->
            val timeInMinutes = hour * 60 + minute
            if (alarm != null) update(alarm.copy(timeInMinutes = timeInMinutes))
            else add(timeInMinutes)
            timePickerAlarmIndex = null
        }
    }

    if (editBottomSheetAlarmIndex != null) {
        EditBottomSheet(
            is24Hour = is24Hour,
            currentAlarm = alarms.getOrNull(editBottomSheetAlarmIndex ?: -1),
            update = update,
            updateTime = { timePickerAlarmIndex = editBottomSheetAlarmIndex },
            remove = remove,
            onDismissRequest = { editBottomSheetAlarmIndex = null }
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun EditBottomSheet(
    is24Hour: Boolean,
    currentAlarm: Alarm?,
    update: (Alarm) -> Unit,
    updateTime: () -> Unit,
    remove: (Alarm) -> Unit,
    onDismissRequest: () -> Unit,
) {
    if (currentAlarm == null) return

    val bottomSheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    var alarm by remember { mutableStateOf(currentAlarm) }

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

        val localizedTime = remember(alarm) {
            TimeF(
                alarm.timeInMinutes.toLong() * 60 * 1000
            ).toLocalizedAlarmMinutes(is24Hour)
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
                        onClick = { updateTime() }
                    ) {
                        Text("Edit")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Weekday.entries.forEach { weekday ->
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
                                    if (selected) MaterialTheme.colorScheme.primaryFixed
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
                                        stepSize = 2.sp
                                    ),
                                    fontWeight = FontWeight.Bold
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
                        text = "Alarm name",
                        drawRes = R.drawable.round_label_24,
                        onClick = {}
                    ) {
                        OutlinedTextField(
                            value = alarm.name,
                            onValueChange = { alarm = alarm.copy(name = it) },
                            placeholder = { Text("Name") },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp)
                        )
                    }
                }
            }

            FilledTonalButton(
                onClick = {
                    remove(alarm)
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
                    update(alarm)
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

    LaunchedEffect(currentAlarm) {
        alarm = currentAlarm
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