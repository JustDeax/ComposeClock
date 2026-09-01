package com.justdeax.composeclock.activity

import android.content.Intent
import android.content.res.Configuration
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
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
import com.justdeax.composeclock.ui.ToastManager
import com.justdeax.composeclock.ui.dialog.AlarmSnoozeLengthDialog
import com.justdeax.composeclock.ui.dialog.AlarmVolumeButtonActionDialog
import com.justdeax.composeclock.ui.dialog.PermissionHandler
import com.justdeax.composeclock.ui.dialog.StopwatchAutostartDialog
import com.justdeax.composeclock.ui.dialog.StopwatchTapActionIcon
import com.justdeax.composeclock.ui.dialog.StopwatchTapTimeActionDialog
import com.justdeax.composeclock.ui.dialog.TimerSoundPickerDialog
import com.justdeax.composeclock.ui.dialog.TimerTipsDialog
import com.justdeax.composeclock.ui.dialog.getTmSound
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
        .flow.collectAsStateWithLifecycle(settings.initialThemeMode.value)
    val appThemeColor by settings.appThemeColor
        .flow.collectAsStateWithLifecycle(settings.initialThemeColor.value)
    val appThemePaletteStyle by settings.appThemePaletteStyle
        .flow.collectAsStateWithLifecycle(settings.initialThemePaletteStyle.value)
    val appScreenAlwaysOn by settings.appScreenAlwaysOn
        .flow.collectAsStateWithLifecycle(false)
    val currentPage by remember { derivedStateOf { Page.entries[pagerState.currentPage] } }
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

    val appThemeData = remember(appThemeMode, appThemeColor, appThemePaletteStyle) {
        AppThemeData(appThemeMode, appThemeColor, appThemePaletteStyle)
    }
    AppTheme(appThemeMode, appThemeColor, appThemePaletteStyle) {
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
                                    else currentPage.titleRes
                                )
                            )
                        },
                        actions = {
                            MainDropdownMenu(
                                settings = settings,
                                appThemeData = appThemeData,
                                swIsStarted = stopwatch.isStarted.collectAsStateWithLifecycle().value,
                                swAutostart = stopwatch::startResume,
                                page = currentPage,
                            )
                        }
                    )
                },
                bottomBar = {
                    FloatingNavigationBar {
                        Page.entries.forEach { page ->
                            val isSelected = currentPage == page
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
                        page = Page.entries[i],
                        alarm = alarm,
                        timer = timer,
                        stopwatch = stopwatch
                    )
                }
            }
        } else {
            Scaffold(Modifier.fillMaxSize()) { innerPadding ->
                Row {
                    FloatingNavigationRail(innerPadding) {
                        Page.entries.forEach { page ->
                            val isSelected = currentPage == page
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
                            settings = settings,
                            appThemeData = appThemeData,
                            swIsStarted = stopwatch.isStarted.collectAsStateWithLifecycle().value,
                            swAutostart = stopwatch::startResume,
                            page = currentPage,
                        )
                    }
                    VerticalPager(
                        state = pagerState,
                        userScrollEnabled = false,
                        beyondViewportPageCount = Page.entries.size,
                        modifier = Modifier.weight(1f)
                    ) { i ->
                        MainScreenContent(
                            paddingValues = innerPadding,
                            page = Page.entries[i],
                            alarm = alarm,
                            timer = timer,
                            stopwatch = stopwatch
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
    paddingValues: PaddingValues = PaddingValues(0.dp),
    page: Page,
    alarm: AlarmViewModel,
    timer: TimerViewModel,
    stopwatch: StopwatchViewModel,
) {
    val isPortrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT
    FloatingPage(paddingValues) {
        when (page) {
            Page.Alarm -> AlarmScreen(alarm)
            Page.Timer -> TimerScreen(isPortrait, timer)
            Page.Stopwatch -> StopwatchScreen(isPortrait, stopwatch)
            Page.WorldClock -> WorldClockScreen()
        }
    }
}

@Composable
fun MainDropdownMenu(
    settings: SettingsViewModel,
    appThemeData: AppThemeData,
    swIsStarted: Boolean,
    swAutostart: () -> Unit,
    page: Page
) {
    val context = LocalContext.current

    var showMenu by rememberSaveable { mutableStateOf(false) }
    var showArSnoozeLengthDialog by rememberSaveable { mutableStateOf(false) }
    var showArVolumeButtonActionDialog by rememberSaveable { mutableStateOf(false) }
    var showTmTipsDialog by rememberSaveable { mutableStateOf(false) }
    var showTmSoundPickerDialog by rememberSaveable { mutableStateOf(false) }
    var showSwAutostartDialog by rememberSaveable { mutableStateOf(false) }
    var showSwTapTimeActionDialog by rememberSaveable { mutableStateOf(false) }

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
        showMenu = true
    }

    FloatingDropdownMenu(
        expanded = showMenu,
        shrink = { showMenu = false }
    ) {
        FloatingDropdownMenuItem(
            text = stringResource(R.string.settings),
            drawRes = R.drawable.round_settings_24,
            onClick = {
                showMenu = false
                context.startActivity(
                    SettingsViewModel.setThemeDataIntent(
                        context,
                        SettingsActivity::class.java,
                        appThemeData
                    )
                )
            }
        )

        when (page) {
            Page.Alarm -> {
                val screenSaverOnClick = {
                    val intent = Intent(context, ScreenSaverActivity::class.java)
                    context.startActivity(intent)
                    showMenu = false
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.screen_saver),
                    drawRes = R.drawable.round_fit_screen_24,
                    onClick = screenSaverOnClick
                )

                val arGraduallyIncreaseVolumeOnClick = {
                    settings.set(settings.arGraduallyIncreaseVolume, !arGraduallyIncreaseVolume)
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.gradually_increase_volume),
                    drawRes = R.drawable.round_gradient_24,
                    onClick = arGraduallyIncreaseVolumeOnClick
                ) {
                    Switch(
                        checked = arGraduallyIncreaseVolume,
                        onCheckedChange = { _ ->
                            arGraduallyIncreaseVolumeOnClick()
                        }
                    )
                }

                val arSnoozeLengthOnClick = {
                    showArSnoozeLengthDialog = true
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.snooze_length),
                    drawRes = R.drawable.round_snooze_24,
                    onClick = arSnoozeLengthOnClick
                ) {
                    Text(
                        text = arSnoozeLength.toString(),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

//                val arVolumeButtonActionOnClick = {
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
//                    onClick = arVolumeButtonActionOnClick
//                )
            }

            Page.Timer -> {
                val timerTipsOnClick = {
                    showTmTipsDialog = true
                    showMenu = false
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.timer_tips),
                    drawRes = R.drawable.round_info_24,
                    onClick = timerTipsOnClick
                )

                val tmSoundOnClick = {
                    showTmSoundPickerDialog = true
                }
                FloatingDropdownMenuItem(
                    text = stringResource(
                        R.string.sound_value,
                        getTmSound(context, tmSoundUri)
                    ),
                    drawRes =
                        if (tmSoundUri != SoundUtil.SILENT) R.drawable.round_volume_up_24
                        else R.drawable.round_volume_off_24,
                    onClick = tmSoundOnClick
                )

                val tmGraduallyIncreaseVolumeOnClick = {
                    settings.set(settings.tmGraduallyIncreaseVolume, !tmGraduallyIncreaseVolume)
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.gradually_increase_volume),
                    content = {
                        Switch(
                            checked = tmGraduallyIncreaseVolume,
                            onCheckedChange = { _ ->
                                tmGraduallyIncreaseVolumeOnClick()
                            }
                        )
                    },
                    drawRes = R.drawable.round_gradient_24,
                    onClick = tmGraduallyIncreaseVolumeOnClick
                )

                val tmVibrateOnClick = {
                    settings.set(settings.tmVibrate, !tmVibrate)
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.vibrate),
                    content = {
                        Switch(
                            checked = tmVibrate,
                            onCheckedChange = { _ ->
                                tmVibrateOnClick()
                            }
                        )
                    },
                    drawRes = R.drawable.round_vibration_24,
                    onClick = tmVibrateOnClick
                )
            }

            Page.Stopwatch -> {
                val swAutostartOnClick = {
                    showSwAutostartDialog = true
                    showMenu = false
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.autostart),
                    drawRes = R.drawable.round_play_arrow_24,
                    onClick = swAutostartOnClick
                )

                val restartMessage = stringResource(R.string.restart_stopwatch_to_apply)
                val swNotificationModeOnClick = {
                    if (swIsStarted) ToastManager.show(restartMessage)
                    settings.set(settings.swNotificationMode, !swNotificationMode)
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.notification),
                    content = {
                        Switch(
                            checked = swNotificationMode,
                            onCheckedChange = { _ ->
                                swNotificationModeOnClick()
                            }
                        )
                    },
                    drawRes = R.drawable.round_notifications_24,
                    onClick = swNotificationModeOnClick
                )

                val swTapTimeActionOnClick = {
                    showSwTapTimeActionDialog = true
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.tap_time_action),
                    content = {
                        StopwatchTapActionIcon(swTapTimeAction)
                    },
                    drawRes = R.drawable.round_radio_button_checked_24,
                    onClick = swTapTimeActionOnClick
                )
            }

            Page.WorldClock -> {
                val screenSaverOnClick = {
                    val intent = Intent(context, ScreenSaverActivity::class.java)
                    context.startActivity(intent)
                    showMenu = false
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.screen_saver),
                    drawRes = R.drawable.round_fit_screen_24,
                    onClick = screenSaverOnClick
                )
            }
        }
    }

    if (showArSnoozeLengthDialog) {
        AlarmSnoozeLengthDialog(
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
            currentIndex = arVolumeButtonAction,
            onDismiss = { showArVolumeButtonActionDialog = false },
            onConfirm = { i ->
                settings.set(settings.arVolumeButtonAction, i)
                showArVolumeButtonActionDialog = false
            }
        )
    }

    if (showTmTipsDialog) {
        TimerTipsDialog(
            onDismiss = { showTmTipsDialog = false }
        )
    }

    if (showTmSoundPickerDialog) {
        TimerSoundPickerDialog(
            currentUri = tmSoundUri,
            onDismiss = { showTmSoundPickerDialog = false },
            onConfirm = { i ->
                settings.set(settings.tmSoundUri, i)
                showTmSoundPickerDialog = false
            }
        )
    }

    if (showSwAutostartDialog) {
        StopwatchAutostartDialog(
            startStopwatch = {
                showSwAutostartDialog = false
                swAutostart()
            },
            onDismiss = {
                showSwAutostartDialog = false
            }
        )
    }

    if (showSwTapTimeActionDialog) {
        StopwatchTapTimeActionDialog(
            currentIndex = swTapTimeAction,
            onDismiss = { showSwTapTimeActionDialog = false },
            onConfirm = { i ->
                settings.set(settings.swTapTimeAction, i)
                showSwTapTimeActionDialog = false
            }
        )
    }
}
