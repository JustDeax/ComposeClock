package com.justdeax.composeclock.activity

import android.content.Intent
import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justdeax.composeclock.R
import com.justdeax.composeclock.alarm.AlarmScreen
import com.justdeax.composeclock.alarm.AlarmViewModel
import com.justdeax.composeclock.data.INTENT_THEME_COLOR
import com.justdeax.composeclock.data.INTENT_THEME_MODE
import com.justdeax.composeclock.data.INTENT_THEME_PALETTE_STYLE
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.data.SettingsViewModel
import com.justdeax.composeclock.stopwatch.StopwatchScreen
import com.justdeax.composeclock.stopwatch.StopwatchViewModel
import com.justdeax.composeclock.timer.TimerScreen
import com.justdeax.composeclock.timer.TimerViewModel
import com.justdeax.composeclock.ui.AnimatedTitle
import com.justdeax.composeclock.ui.AppTheme
import com.justdeax.composeclock.ui.ExpandDropdownMenu
import com.justdeax.composeclock.ui.FloatingDropdownMenu
import com.justdeax.composeclock.ui.FloatingDropdownMenuItem
import com.justdeax.composeclock.ui.FloatingNavigationBar
import com.justdeax.composeclock.ui.FloatingNavigationBarItem
import com.justdeax.composeclock.ui.FloatingNavigationRail
import com.justdeax.composeclock.ui.FloatingNavigationRailItem
import com.justdeax.composeclock.ui.FloatingPage
import com.justdeax.composeclock.ui.StopwatchClickActionIcon
import com.justdeax.composeclock.ui.dialog.AutostartDialog
import com.justdeax.composeclock.ui.dialog.PermissionHandler
import com.justdeax.composeclock.ui.dialog.SoundPickerDialog
import com.justdeax.composeclock.ui.dialog.TimeClickActionDialog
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
                                    else Page.entries[pagerState.currentPage].titleResource
                                )
                            )
                        },
                        actions = {
                            MainDropdownMenu(
                                isPortrait = true,
                                settings = settings,
                                appThemeMode = appThemeMode,
                                appThemeColor = appThemeColor,
                                appThemePaletteStyle = appThemePaletteStyle,
                                swIsStarted = { stopwatch.isRunning.value },
                                swAutostart = { stopwatch.startResume() },
                                page = Page.entries[pagerState.currentPage],
                            )
                        }
                    )
                },
                bottomBar = {
                    FloatingNavigationBar {
                        Page.entries.forEach { i ->
                            FloatingNavigationBarItem(
                                currentPage = pagerState.currentPage,
                                pageOrdinal = i.ordinal,
                                title = stringResource(i.titleResource),
                                idResource = i.idResource,
                            ) {
                                scope.launch {
                                    pagerState.animateScrollToPage(i.ordinal)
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
                        Page.entries.forEach { i ->
                            FloatingNavigationRailItem(
                                currentPage = pagerState.currentPage,
                                pageOrdinal = i.ordinal,
                                title = stringResource(i.titleResource),
                                idResource = i.idResource,
                            ) {
                                scope.launch {
                                    pagerState.animateScrollToPage(i.ordinal)
                                }
                            }
                        }

                        MainDropdownMenu(
                            isPortrait = false,
                            settings = settings,
                            appThemeMode = appThemeMode,
                            appThemeColor = appThemeColor,
                            appThemePaletteStyle = appThemePaletteStyle,
                            swIsStarted = { stopwatch.isRunning.value },
                            swAutostart = { stopwatch.startResume() },
                            page = Page.entries[pagerState.currentPage]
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
    }

    LaunchedEffect(Unit) {
        delay(2000.milliseconds)
        showMainTitle = false
    }
    val view = LocalView.current
    DisposableEffect(appScreenAlwaysOn) {
        view.keepScreenOn = appScreenAlwaysOn
        onDispose {
            view.keepScreenOn = false
        }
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
    appThemeMode: Int,
    appThemeColor: Int,
    appThemePaletteStyle: Int,
    swIsStarted: () -> Boolean,
    swAutostart: () -> Unit,
    page: Page
) {
    val context = LocalContext.current

    var showTopAppBarMenu by remember { mutableStateOf(false) }
    var showTmSoundPickerDialog by remember { mutableStateOf(false) }
    var showSwAutostartDialog by remember { mutableStateOf(false) }
    var showSwTimeClickActionDialog by remember { mutableStateOf(false) }

    val tmSoundUri by settings.tmSoundUri
        .flow.collectAsStateWithLifecycle("")
    val tmGraduallyIncreaseVolume by settings.tmGraduallyIncreaseVolume
        .flow.collectAsStateWithLifecycle(false)
    val tmVibrate by settings.tmVibrate
        .flow.collectAsStateWithLifecycle(false)
    val swNotificationMode by settings.swNotificationMode
        .flow.collectAsStateWithLifecycle(false)
    val swTimeClickAction by settings.swTimeClickAction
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
            idResource = R.drawable.round_settings_24
        ) {
            showTopAppBarMenu = false
            val intent = Intent(context, SettingsActivity::class.java).apply {
                putExtra(INTENT_THEME_MODE, appThemeMode)
                putExtra(INTENT_THEME_COLOR, appThemeColor)
                putExtra(INTENT_THEME_PALETTE_STYLE, appThemePaletteStyle)
            }
            context.startActivity(intent)
        }

        when (page) {
            Page.Alarm -> {

            }

            Page.Timer -> {
                val soundAction = {
                    showTmSoundPickerDialog = true
                    showTopAppBarMenu = false
                }
                FloatingDropdownMenuItem(
                    text = stringResource(
                        R.string.sound_value,
                        SoundUtil.getSoundName(context, tmSoundUri)
                    ),
                    idResource =
                        if (tmSoundUri != SoundUtil.SILENT) R.drawable.round_volume_up_24
                        else R.drawable.round_volume_off_24,
                    onClick = soundAction
                )

                val graduallyIncreaseVolumeAction = {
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
                                graduallyIncreaseVolumeAction()
                            }
                        )
                    },
                    idResource = R.drawable.round_gradient_24,
                    onClick = graduallyIncreaseVolumeAction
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
                    idResource = R.drawable.round_vibration_24,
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
                    idResource = R.drawable.round_play_arrow_24,
                    onClick = autostartAction
                )

                val notificationAction = {
                    if (swIsStarted())
                        Toast.makeText(
                            context,
                            R.string.restart_stopwatch_to_apply,
                            Toast.LENGTH_LONG
                        ).show()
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
                    idResource = R.drawable.round_notifications_24,
                    onClick = notificationAction
                )

                val timeClickAction = {
                    showSwTimeClickActionDialog = true
                    showTopAppBarMenu = false
                }
                FloatingDropdownMenuItem(
                    text = stringResource(R.string.time_click_action),
                    content = {
                        StopwatchClickActionIcon(swTimeClickAction)
                    },
                    idResource = R.drawable.round_radio_button_checked_24,
                    onClick = timeClickAction
                )
            }

            Page.WorldClock -> {

            }
        }
    }

    if (showTmSoundPickerDialog) {
        SoundPickerDialog(
            isPortrait = isPortrait,
            currentUri = tmSoundUri,
            onDismiss = { showTmSoundPickerDialog = false },
            onConfirm = { uri ->
                settings.set(settings.tmSoundUri, uri)
                showTmSoundPickerDialog = false
            }
        )
    }

    if (showSwAutostartDialog) {
        AutostartDialog(isPortrait) {
            showSwAutostartDialog = false
            swAutostart()
        }
    }

    if (showSwTimeClickActionDialog) {
        TimeClickActionDialog(
            isPortrait = isPortrait,
            currentIndex = swTimeClickAction,
            onDismiss = { showSwTimeClickActionDialog = false },
            onConfirm = { i ->
                settings.set(settings.swTimeClickAction, i)
                showSwTimeClickActionDialog = false
            }
        )
    }
}