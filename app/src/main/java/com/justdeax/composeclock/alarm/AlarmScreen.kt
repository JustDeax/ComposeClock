package com.justdeax.composeclock.alarm

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.provider.Settings
import android.text.format.DateFormat
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.justdeax.composeclock.ui.ScreenPreview
import com.justdeax.composeclock.ui.SettingsRow
import com.justdeax.composeclock.ui.animateLazyItem
import com.justdeax.composeclock.ui.dialog.TimePickerDialog
import com.justdeax.composeclock.util.TimeF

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
        is24Hour = 1,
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

    var showTimePickerDialog by remember { mutableStateOf(false) }
    var showEditBottomSheet by remember { mutableStateOf(false) }
    var currentAlarmIndexEdit by remember { mutableIntStateOf(0) }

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
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp)),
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
                Surface(
                    modifier = animateLazyItem()
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .combinedClickable(
                            onClick = {
                                currentAlarmIndexEdit = index
                                showEditBottomSheet = true
                            },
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
                                    is24Hour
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
                                    alarm.copy(enabled = it)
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

        AnimatedButton(
            onClick = { showTimePickerDialog = true },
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

    if (showEditBottomSheet) {
        EditBottomSheet(
            index = currentAlarmIndexEdit,
            alarm = alarms[currentAlarmIndexEdit],
            update = update,
            onDismissRequest = { showEditBottomSheet = false }
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun EditBottomSheet(
    index: Int,
    alarm: Alarm,
    update: (Int, Alarm) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = bottomSheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.98f),
        tonalElevation = 8.dp
    ) {
        FlowRow(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Weekday.entries.forEach { weekday ->
                val selected = remember(alarm.weekdays) { alarm.weekdays.contains(weekday) }
                FilterChip(
                    selected = selected,
                    onClick = {
                        update(
                            index,
                            alarm.copy(
                                weekdays =
                                    if (selected) alarm.weekdays.minus(weekday)
                                    else alarm.weekdays.plus(weekday)
                            )
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(weekday.toShortStringRes()),
                            style = TextStyle(
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Bold
                            ),
                        )
                    }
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
            enabled = true,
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
            isVolumeLow = true,
            is24Hour = 0,
            add = { _ -> },
            update = { _, _ -> },
            remove = { _ -> }
        )
    }
}