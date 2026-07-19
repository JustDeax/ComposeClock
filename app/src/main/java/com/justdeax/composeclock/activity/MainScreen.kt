package com.justdeax.composeclock.activity

import android.content.Intent
import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.data.PageData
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
import com.justdeax.composeclock.ui.dialog.AutostartDialog
import com.justdeax.composeclock.ui.dialog.RadioDialog
import com.justdeax.composeclock.ui.dialog.SoundPickerDialog
import com.justdeax.composeclock.util.SoundUtil
import com.justdeax.composeclock.util.StringGenerator
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun MainScreen(
    settings: SettingsViewModel,
    timer: TimerViewModel,
    stopwatch: StopwatchViewModel,
    initialPage: Page
) {
    val scope = rememberCoroutineScope()
    val pagesData = remember {
        listOf(
            PageData(
                Page.Alarm,
                "Alarm",
                R.drawable.alarm_24dp_e3e3e3_fill0_wght400_grad0_opsz24
            ),
            PageData(
                Page.Timer,
                "Timer",
                R.drawable.hourglass_empty_24dp_e3e3e3_fill0_wght500_grad0_opsz24
            ),
            PageData(
                Page.Stopwatch,
                "Stopwatch",
                R.drawable.timer_24dp_e3e3e3_fill0_wght500_grad0_opsz24
            ),
            PageData(
                Page.WorldClock,
                "World Clock",
                R.drawable.globe_24dp_e3e3e3_fill0_wght500_grad0_opsz24
            )
        )
    }
    val pagerState = rememberPagerState(
        pageCount = { pagesData.size },
        initialPage = initialPage.ordinal
    )
    val isPortrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT

    val appThemeMode by settings.appThemeMode
        .flow.collectAsStateWithLifecycle(0)
    val appScreenAlwaysOn by settings.appScreenAlwaysOn
        .flow.collectAsStateWithLifecycle(false)

    var showMainTitle by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        showMainTitle = true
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

    AppTheme(appThemeMode) {
        if (isPortrait) {
            Scaffold(
                topBar = {
                    @OptIn(ExperimentalMaterial3Api::class)
                    TopAppBar(
                        title = {
                            val pageTitle = pagesData[pagerState.currentPage].title
                            val mainTitle = stringResource(R.string.app_name)

                            AnimatedTitle(if (showMainTitle) mainTitle else pageTitle)
                        },
                        actions = {
                            MainDropdownMenu(
                                isPortrait = true,
                                settings = settings,
                                timer = timer,
                                stopwatch = stopwatch,
                                page = pagesData[pagerState.currentPage].page,
                            )
                        }
                    )
                },
                bottomBar = {
                    FloatingNavigationBar {
                        pagesData.forEach { i ->
                            FloatingNavigationBarItem(
                                currentPage = pagerState.currentPage,
                                pageOrdinal = i.page.ordinal,
                                title = i.title,
                                idResource = i.idResource,
                            ) {
                                scope.launch {
                                    pagerState.animateScrollToPage(i.page.ordinal)
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            ) { innerPadding ->
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = false,
                    beyondViewportPageCount = pagesData.size,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) { i ->
                    MainScreenContent(
                        page = pagesData[i].page,
                        isPortrait = true,
                        timer = timer,
                        stopwatch = stopwatch
                    )
                }
            }
        } else {
            Scaffold(Modifier.fillMaxSize()) { innerPadding ->
                Row(Modifier.padding(innerPadding)) {
                    FloatingNavigationRail {
                        pagesData.forEach { i ->
                            FloatingNavigationRailItem(
                                currentPage = pagerState.currentPage,
                                pageOrdinal = i.page.ordinal,
                                title = i.title,
                                idResource = i.idResource,
                            ) {
                                scope.launch {
                                    pagerState.animateScrollToPage(i.page.ordinal)
                                }
                            }
                        }

                        MainDropdownMenu(
                            isPortrait = false,
                            settings = settings,
                            timer = timer,
                            stopwatch = stopwatch,
                            page = pagesData[pagerState.currentPage].page
                        )
                    }
                    VerticalPager(
                        state = pagerState,
                        userScrollEnabled = false,
                        beyondViewportPageCount = pagesData.size,
                        modifier = Modifier.weight(1f)
                    ) { i ->
                        MainScreenContent(
                            page = pagesData[i].page,
                            isPortrait = false,
                            timer = timer,
                            stopwatch = stopwatch
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MainScreenContent(
    page: Page,
    isPortrait: Boolean,
    timer: TimerViewModel,
    stopwatch: StopwatchViewModel
) {
    FloatingPage {
        when (page) {
            Page.Alarm -> {}
            Page.Timer -> TimerScreen(isPortrait, timer)
            Page.Stopwatch -> StopwatchScreen(isPortrait, stopwatch)
            Page.WorldClock -> {}
        }
    }
}

@Composable
fun MainDropdownMenu(
    isPortrait: Boolean,
    settings: SettingsViewModel,
    timer: TimerViewModel,
    stopwatch: StopwatchViewModel,
    page: Page
) {
    var showTopAppBarMenu by remember { mutableStateOf(false) }
    var showSwAutostartDialog by remember { mutableStateOf(false) }
    var showSwTimeClickActionDialog by remember { mutableStateOf(false) }
    var showTmSoundPickerDialog by remember { mutableStateOf(false) }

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

    val context = LocalContext.current

    ExpandDropdownMenu {
        showTopAppBarMenu = true
    }

    FloatingDropdownMenu(
        expanded = showTopAppBarMenu,
        shrink = { showTopAppBarMenu = false }
    ) {
        FloatingDropdownMenuItem(
            text = "Settings",
            idResource = R.drawable.round_settings_24
        ) {
            showTopAppBarMenu = false
            context.startActivity(
                Intent(context, SettingsActivity::class.java)
            )
        }

        when (page) {
            Page.Alarm -> {}
            Page.Timer -> {
                val soundAction = {
                    showTmSoundPickerDialog = true
                    showTopAppBarMenu = false
                }
                FloatingDropdownMenuItem(
                    text = "Sound: ${SoundUtil.getSoundName(context, tmSoundUri)}",
                    idResource =
                        if (tmSoundUri != SoundUtil.NONE) R.drawable.round_volume_up_24
                        else R.drawable.round_volume_off_24,
                    onClick = soundAction
                )

                val graduallyIncreaseVolumeAction = {
                    settings.set(
                        settings.tmGraduallyIncreaseVolume,
                        !tmGraduallyIncreaseVolume
                    )
                    timer.updateSettings()
                }
                FloatingDropdownMenuItem(
                    text = "Gradually increase volume",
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
                    timer.updateSettings()
                }
                FloatingDropdownMenuItem(
                    text = "Vibrate",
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
                    text = "Auto start",
                    idResource = R.drawable.round_play_arrow_24,
                    onClick = autostartAction
                )

                val notificationAction = {
                    if (stopwatch.isRunning.value)
                        Toast.makeText(
                            context,
                            "Restart stopwatch to apply this settings",
                            Toast.LENGTH_LONG
                        ).show()
                    settings.set(
                        settings.swNotificationMode,
                        !swNotificationMode
                    )
                }
                FloatingDropdownMenuItem(
                    text = "Notification",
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
                }
                FloatingDropdownMenuItem(
                    text = "Time Click Action",
                    content = {
                        if (swTimeClickAction == 0) {
                            Spacer(Modifier.width(24.dp))
                        } else {
                            Icon(
                                painter = painterResource(R.drawable.round_play_arrow_24),
                                contentDescription = null
                            )
                        }
                        Icon(
                            painter = painterResource(
                                StringGenerator.swTimeClickActionId(
                                    swTimeClickAction
                                )
                            ),
                            contentDescription = null
                        )
                    },
                    idResource = R.drawable.round_radio_button_checked_24,
                    onClick = timeClickAction
                )
            }

            Page.WorldClock -> {}
        }
    }

    if (showTmSoundPickerDialog) {
        SoundPickerDialog(
            isPortrait = isPortrait,
            currentUri = tmSoundUri,
            onDismiss = { showTmSoundPickerDialog = false },
            onConfirm = { uri ->
                settings.set(settings.tmSoundUri, uri)
                timer.updateSettings()
                showTmSoundPickerDialog = false
            }
        )
    }

    if (showSwAutostartDialog) {
        AutostartDialog(isPortrait) {
            showSwAutostartDialog = false
            stopwatch.startResume()
        }
    }

    if (showSwTimeClickActionDialog) {
        RadioDialog(
            isPortrait = isPortrait,
            title = "Change Time Click Action",
            text = "You can choose whats action will be use if you click on time",
            defaultIndex = swTimeClickAction,
            options = StringGenerator.swTimeClickActionStringArray,
            onDismiss = { showSwTimeClickActionDialog = false },
            confirmText = "Apply",
            onConfirm = { i ->
                settings.set(settings.swTimeClickAction, i)
                showSwTimeClickActionDialog = false
            }
        )
    }
}