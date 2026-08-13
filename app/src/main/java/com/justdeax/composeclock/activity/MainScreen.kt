package com.justdeax.composeclock.activity

import android.content.res.Configuration
import android.util.Log
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justdeax.composeclock.R
import com.justdeax.composeclock.alarm.AlarmScreen
import com.justdeax.composeclock.alarm.AlarmViewModel
import com.justdeax.composeclock.data.AppThemeData
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.data.SettingsViewModel
import com.justdeax.composeclock.stopwatch.StopwatchScreen
import com.justdeax.composeclock.stopwatch.StopwatchViewModel
import com.justdeax.composeclock.timer.TimerScreen
import com.justdeax.composeclock.timer.TimerViewModel
import com.justdeax.composeclock.ui.AnimatedTitle
import com.justdeax.composeclock.ui.AppTheme
import com.justdeax.composeclock.ui.AppToast
import com.justdeax.composeclock.ui.ExpandDropdownMenu
import com.justdeax.composeclock.ui.FloatingDropdownMenu
import com.justdeax.composeclock.ui.FloatingDropdownMenuItem
import com.justdeax.composeclock.ui.FloatingNavigationBar
import com.justdeax.composeclock.ui.FloatingNavigationBarItem
import com.justdeax.composeclock.ui.FloatingNavigationRail
import com.justdeax.composeclock.ui.FloatingNavigationRailItem
import com.justdeax.composeclock.ui.FloatingPage
import com.justdeax.composeclock.ui.StopwatchTapActionIcon
import com.justdeax.composeclock.ui.ToastManager
import com.justdeax.composeclock.ui.dialog.AlarmSnoozeLengthDialog
import com.justdeax.composeclock.ui.dialog.AlarmVolumeButtonActionDialog
import com.justdeax.composeclock.ui.dialog.PermissionHandler
import com.justdeax.composeclock.ui.dialog.StopwatchAutostartDialog
import com.justdeax.composeclock.ui.dialog.StopwatchTapTimeActionDialog
import com.justdeax.composeclock.ui.dialog.TimerSoundPickerDialog
import com.justdeax.composeclock.ui.dialog.TimerTipsDialog
import com.justdeax.composeclock.util.SoundUtil
import com.justdeax.composeclock.worldclock.WorldClockScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun MainScreen(
    settings: SettingsViewModel,
    alarm: AlarmViewModel,
    timer: TimerViewModel,
    stopwatch: StopwatchViewModel,
) {
    if (!settings.isReady.value) return

    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(
        pageCount = { Page.entries.size },
        initialPage = settings.initialPage.value.ordinal
    )
    val isPortrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT

    val appThemeMode by settings.appThemeMode
        .flow.collectAsStateWithLifecycle(settings.initialThemeMode.intValue)
    val appThemeColor by settings.appThemeColor
        .flow.collectAsStateWithLifecycle(settings.initialThemeColor.intValue)
    val appThemePaletteStyle by settings.appThemePaletteStyle
        .flow.collectAsStateWithLifecycle(settings.initialThemePaletteStyle.intValue)
    val appScreenAlwaysOn by settings.appScreenAlwaysOn
        .flow.collectAsStateWithLifecycle(false)

    var showMainTitle by remember { mutableStateOf(true) }

    val view = LocalView.current
    DisposableEffect(appScreenAlwaysOn) {
        view.keepScreenOn = appScreenAlwaysOn
        onDispose {
            view.keepScreenOn = false
        }
    }
    LaunchedEffect(Unit) {
        delay(2000.milliseconds)
        showMainTitle = false
    }

    AppTheme(appThemeMode, appThemeColor, appThemePaletteStyle) {
        val colorScheme = MaterialTheme.colorScheme
        LaunchedEffect(Unit) {
            val colors = listOf(
                colorScheme.primaryContainer,
                colorScheme.primary,
                colorScheme.onPrimaryContainer,
                colorScheme.onPrimary,
                colorScheme.background
            ).map {
                String.format("#%06X", it.toArgb() and 0xFFFFFF)
            }
            Log.d("TAG", colors.joinToString("\n"))
        }

        if (isPortrait) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = {
                    @OptIn(ExperimentalMaterial3Api::class)
                    TopAppBar(
                        title = {
                            AnimatedTitle(
                                stringResource(
                                    if (showMainTitle) R.string.app_name
                                    else Page.entries[pagerState.currentPage].titleRes
                                )
                            )
                        },
                        actions = {
                            MainDropdownMenu(
                                isPortrait = true,
                                settings = settings,
                                appThemeData = AppThemeData(
                                    appThemeMode,
                                    appThemeColor,
                                    appThemePaletteStyle
                                ),
                                swIsStarted = stopwatch.isRunning::value,
                                swAutostart = stopwatch::startResume,
                                page = Page.entries[pagerState.currentPage],
                            )
                        }
                    )
                },
                bottomBar = {
                    FloatingNavigationBar {
                        Page.entries.forEach { page ->
                            val isSelected = pagerState.currentPage == page.ordinal

                            FloatingNavigationBarItem(
                                selected = isSelected,
                                title = stringResource(page.titleRes),
                                drawRes = if (isSelected) page.filledDrawRes else page.drawRes,
                            ) {
                                scope.launch {
                                    pagerState.animateScrollToPage(page.ordinal)
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = false,
                    beyondViewportPageCount = Page.entries.size,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) { i ->
                    MainScreenContent(
                        isPortrait = true,
                        page = Page.entries[i],
                        alarm = alarm,
                        timer = timer,
                        stopwatch = stopwatch
                    )
                }
            }
        } else {
            Scaffold(Modifier.fillMaxSize()) { innerPadding ->
                Row(Modifier.padding(innerPadding)) {
                    FloatingNavigationRail {
                        Page.entries.forEach { page ->
                            val isSelected = pagerState.currentPage == page.ordinal

                            FloatingNavigationRailItem(
                                selected = isSelected,
                                title = stringResource(page.titleRes),
                                drawRes = if (isSelected) page.filledDrawRes else page.drawRes,
                            ) {
                                scope.launch {
                                    pagerState.animateScrollToPage(page.ordinal)
                                }
                            }
                        }

                        MainDropdownMenu(
                            isPortrait = false,
                            settings = settings,
                            appThemeData = AppThemeData(
                                appThemeMode,
                                appThemeColor,
                                appThemePaletteStyle
                            ),
                            swIsStarted = stopwatch.isRunning::value,
                            swAutostart = stopwatch::startResume,
                            page = Page.entries[pagerState.currentPage],
                        )
                    }
                    VerticalPager(
                        state = pagerState,
                        userScrollEnabled = false,
                        beyondViewportPageCount = Page.entries.size,
                        modifier = Modifier.weight(1f)
                    ) { i ->
                        MainScreenContent(
                            isPortrait = false,
                            alarm = alarm,
                            timer = timer,
                            stopwatch = stopwatch,
                            page = Page.entries[i],
                        )
                    }
                }
            }
        }

        PermissionHandler()

        AppToast()
    }
}

@Composable
fun MainScreenContent(
    isPortrait: Boolean,
    alarm: AlarmViewModel,
    timer: TimerViewModel,
    stopwatch: StopwatchViewModel,
    page: Page,
) {
    FloatingPage {
        when (page) {
            Page.Alarm -> AlarmScreen(isPortrait, alarm)
            Page.Timer -> TimerScreen(isPortrait, timer)
            Page.Stopwatch -> StopwatchScreen(isPortrait, stopwatch)
            Page.WorldClock -> WorldClockScreen()
        }
    }
}

@Composable
fun MainDropdownMenu(
    isPortrait: Boolean,
    settings: SettingsViewModel,
    appThemeData: AppThemeData,
    swIsStarted: () -> Boolean,
    swAutostart: () -> Unit,
    page: Page
) {
    val context = LocalContext.current

    var showTopAppBarMenu by remember { mutableStateOf(false) }

    var showArSnoozeLengthDialog by remember { mutableStateOf(false) }
    var showArVolumeButtonActionDialog by remember { mutableStateOf(false) }

    var showTmTipsDialog by remember { mutableStateOf(false) }
    var showTmSoundPickerDialog by remember { mutableStateOf(false) }

    var showSwAutostartDialog by remember { mutableStateOf(false) }
    var showSwTapTimeActionDialog by remember { mutableStateOf(false) }

    val arGraduallyIncreaseVolume by settings.arGraduallyIncreaseVolume
        .flow.collectAsStateWithLifecycle(false)
    val arSnoozeLength by settings.arSnoozeLength
        .flow.collectAsStateWithLifecycle(0)
    val arVolumeButtonAction by settings.arVolumeButtonAction
        .flow.collectAsStateWithLifecycle(0)

    val tmSoundUri by settings.tmSoundUri
        .flow.collectAsStateWithLifecycle("")
    val tmGraduallyIncreaseVolume by settings.tmGraduallyIncreaseVolume
        .flow.collectAsStateWithLifecycle(false)
    val tmVibrate by settings.tmVibrate
        .flow.collectAsStateWithLifecycle(false)

    val swNotificationMode by settings.swNotificationMode
        .flow.collectAsStateWithLifecycle(false)
    val swTapTimeAction by settings.swTapTimeAction
        .flow.collectAsStateWithLifecycle(0)

    ExpandDropdownMenu {
        showTopAppBarMenu = true
    }

    FloatingDropdownMenu(
        expanded = showTopAppBarMenu,
        shrink = { showTopAppBarMenu = false }
    ) {
        FloatingDropdownMenuItem(
            text = stringResource(R.string.settings),
            drawRes = R.drawable.round_settings_24
        ) {
            showTopAppBarMenu = false
            val intent = SettingsViewModel.setThemeDataIntent(
                context,
                SettingsActivity::class.java,
                appThemeData
            )
            context.startActivity(intent)
        }

        when (page) {
            Page.Alarm -> {
                val arGraduallyIncreaseVolumeAction = {
                    settings.set(
                        settings.arGraduallyIncreaseVolume,
                        !arGraduallyIncreaseVolume
                    )
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.gradually_increase_volume),
                    content = {
                        Switch(
                            checked = arGraduallyIncreaseVolume,
                            onCheckedChange = { _ ->
                                arGraduallyIncreaseVolumeAction()
                            }
                        )
                    },
                    drawRes = R.drawable.round_gradient_24,
                    onClick = arGraduallyIncreaseVolumeAction
                )

                val arSnoozeLengthAction = {
                    showArSnoozeLengthDialog = true
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.snooze_length),
                    content = {
                        Text(
                            text = arSnoozeLength.toString(),
                            style = MaterialTheme.typography.titleMedium
                        )
                    },
                    drawRes = R.drawable.round_snooze_24,
                    onClick = arSnoozeLengthAction
                )

//                val arVolumeButtonActionAction = {
//                    showArVolumeButtonActionDialog = true
//                }
//                FloatingDropdownMenuItem(
//                    text = stringResource(R.string.volume_button_action),
//                    content = {
//                        Text(
//                            text = stringResource(AlarmVolumeButtonAction.entries[arVolumeButtonAction].titleRes),
//                            style = MaterialTheme.typography.titleMedium
//                        )
//                    },
//                    drawRes = R.drawable.round_volume_up_24,
//                    onClick = arVolumeButtonActionAction
//                )
            }

            Page.Timer -> {
                val timerTipsAction = {
                    showTmTipsDialog = true
                    showTopAppBarMenu = false
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.timer_tips),
                    drawRes = R.drawable.round_info_24,
                    onClick = timerTipsAction
                )

                val soundAction = {
                    showTmSoundPickerDialog = true
                    showTopAppBarMenu = false
                }
                FloatingDropdownMenuItem(
                    text = stringResource(
                        R.string.sound_value,
                        SoundUtil.getSoundName(context, tmSoundUri)
                    ),
                    drawRes =
                        if (tmSoundUri != SoundUtil.SILENT) R.drawable.round_volume_up_24
                        else R.drawable.round_volume_off_24,
                    onClick = soundAction
                )

                val tmGraduallyIncreaseVolumeAction = {
                    settings.set(
                        settings.tmGraduallyIncreaseVolume,
                        !tmGraduallyIncreaseVolume
                    )
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.gradually_increase_volume),
                    content = {
                        Switch(
                            checked = tmGraduallyIncreaseVolume,
                            onCheckedChange = { _ ->
                                tmGraduallyIncreaseVolumeAction()
                            }
                        )
                    },
                    drawRes = R.drawable.round_gradient_24,
                    onClick = tmGraduallyIncreaseVolumeAction
                )

                val vibrateAction = {
                    settings.set(
                        settings.tmVibrate,
                        !tmVibrate
                    )
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.vibrate),
                    content = {
                        Switch(
                            checked = tmVibrate,
                            onCheckedChange = { _ ->
                                vibrateAction()
                            }
                        )
                    },
                    drawRes = R.drawable.round_vibration_24,
                    onClick = vibrateAction
                )
            }

            Page.Stopwatch -> {
                val autostartAction = {
                    showSwAutostartDialog = true
                    showTopAppBarMenu = false
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.autostart),
                    drawRes = R.drawable.round_play_arrow_24,
                    onClick = autostartAction
                )

                val restartMessage = stringResource(R.string.restart_stopwatch_to_apply)
                val notificationAction = {
                    if (swIsStarted()) ToastManager.show(restartMessage)
                    settings.set(
                        settings.swNotificationMode,
                        !swNotificationMode
                    )
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.notification),
                    content = {
                        Switch(
                            checked = swNotificationMode,
                            onCheckedChange = { _ ->
                                notificationAction()
                            }
                        )
                    },
                    drawRes = R.drawable.round_notifications_24,
                    onClick = notificationAction
                )

                val tapTimeAction = {
                    showSwTapTimeActionDialog = true
                    showTopAppBarMenu = false
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.tap_time_action),
                    content = {
                        StopwatchTapActionIcon(swTapTimeAction)
                    },
                    drawRes = R.drawable.round_radio_button_checked_24,
                    onClick = tapTimeAction
                )
            }

            Page.WorldClock -> {

            }
        }
    }

    if (showArSnoozeLengthDialog) {
        AlarmSnoozeLengthDialog(
            isPortrait = isPortrait,
            current = arSnoozeLength,
            onDismiss = { showArSnoozeLengthDialog = false },
            onConfirm = { i ->
                settings.set(settings.arSnoozeLength, i)
                showArSnoozeLengthDialog = false
            }
        )
    }

    if (showArVolumeButtonActionDialog) {
        AlarmVolumeButtonActionDialog(
            isPortrait = isPortrait,
            currentIndex = arVolumeButtonAction,
            onDismiss = { showArVolumeButtonActionDialog = false },
            onConfirm = { i ->
                settings.set(settings.arVolumeButtonAction, i)
                showArVolumeButtonActionDialog = false
            }
        )
    }

    if (showTmTipsDialog) {
        TimerTipsDialog(isPortrait) {
            showTmTipsDialog = false
        }
    }

    if (showTmSoundPickerDialog) {
        TimerSoundPickerDialog(
            isPortrait = isPortrait,
            currentUri = tmSoundUri,
            onDismiss = { showTmSoundPickerDialog = false },
            onConfirm = { i ->
                settings.set(settings.tmSoundUri, i)
                showTmSoundPickerDialog = false
            }
        )
    }

    if (showSwAutostartDialog) {
        StopwatchAutostartDialog(isPortrait) {
            showSwAutostartDialog = false
            swAutostart()
        }
    }

    if (showSwTapTimeActionDialog) {
        StopwatchTapTimeActionDialog(
            isPortrait = isPortrait,
            currentIndex = swTapTimeAction,
            onDismiss = { showSwTapTimeActionDialog = false },
            onConfirm = { i ->
                settings.set(settings.swTapTimeAction, i)
                showSwTapTimeActionDialog = false
            }
        )
    }
}