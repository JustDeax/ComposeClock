package com.justdeax.composeclock.activity

import android.content.Intent
import android.content.res.Configuration
import android.view.WindowManager
import android.widget.Toast
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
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
import com.justdeax.composeclock.ui.ExpandDropdownMenu
import com.justdeax.composeclock.ui.FloatingBottomBar
import com.justdeax.composeclock.ui.FloatingDropdownMenu
import com.justdeax.composeclock.ui.FloatingDropdownMenuItem
import com.justdeax.composeclock.ui.FloatingNavigationBarItem
import com.justdeax.composeclock.ui.FloatingPage
import com.justdeax.composeclock.ui.dialog.AutostartDialog
import com.justdeax.composeclock.ui.dialog.RadioDialog
import com.justdeax.composeclock.ui.theme.AppTheme
import com.justdeax.composeclock.util.StringGenerator
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun MainScreen(
    activity: MainActivity,
    settings: SettingsViewModel,
    timer: TimerViewModel,
    stopwatch: StopwatchViewModel,
    initialPage: Page
) {
    val scope = rememberCoroutineScope()
    val bottomAppBarItems = remember {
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
        pageCount = { Page.entries.size },
        initialPage = initialPage.ordinal
    )

    var showTopAppBarMenu by remember { mutableStateOf(false) }
    var showMainTitle by remember { mutableStateOf(true) }
    var showSwAutostartDialog by remember { mutableStateOf(false) }
    var showSwTimeClickActionDialog by remember { mutableStateOf(false) }

    val appThemeMode by settings.appThemeMode
        .flow.collectAsStateWithLifecycle(0)
    val appScreenAlwaysOn by settings.appScreenAlwaysOn
        .flow.collectAsStateWithLifecycle(false)

    val tmSound by settings.tmSound
        .flow.collectAsStateWithLifecycle(false)
    val tmGraduallyIncreaseVolume by settings.tmGraduallyIncreaseVolume
        .flow.collectAsStateWithLifecycle(false)
    val tmVibrate by settings.tmVibrate
        .flow.collectAsStateWithLifecycle(false)
    val swNotificationMode by settings.swNotificationMode
        .flow.collectAsStateWithLifecycle(false)
    val swTimeClickAction by settings.swTimeClickAction
        .flow.collectAsStateWithLifecycle(0)

    val configuration = LocalConfiguration.current
    val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT

    LaunchedEffect(Unit) {
        scope.launch {
            delay(2000.milliseconds)
            showMainTitle = false
        }
    }

    LaunchedEffect(appScreenAlwaysOn) {
        val keepScreenOn = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        if (appScreenAlwaysOn) activity.window.addFlags(keepScreenOn)
        else activity.window.clearFlags(keepScreenOn)
    }

    AppTheme(appThemeMode) {
        Scaffold(
            topBar = {
                @OptIn(ExperimentalMaterial3Api::class)
                TopAppBar(
                    title = {
                        val pageTitle = Page.entries[pagerState.currentPage].name
                        val mainTitle = stringResource(R.string.app_name)

                        AnimatedTitle(if (showMainTitle) mainTitle else pageTitle)
                    },
                    actions = {
                        ExpandDropdownMenu {
                            showTopAppBarMenu = true
                        }

                        FloatingDropdownMenu(
                            expanded = showTopAppBarMenu,
                            shrink = { showTopAppBarMenu = false }
                        ) {
                            val intent = remember {
                                Intent(
                                    activity,
                                    SettingsActivity::class.java
                                )
                            }
                            FloatingDropdownMenuItem(
                                text = "Settings",
                                idResource = R.drawable.round_settings_24
                            ) {
                                showTopAppBarMenu = false
                                activity.startActivity(intent)
                            }

                            when (Page.entries[pagerState.currentPage]) {
                                Page.Alarm -> {

                                }

                                Page.Timer -> {
                                    val soundAction = {
                                        settings.set(
                                            settings.tmSound,
                                            !tmSound
                                        )
                                        timer.updateSettings()
                                    }
                                    val graduallyIncreaseVolumeAction = {
                                        settings.set(
                                            settings.tmGraduallyIncreaseVolume,
                                            !tmGraduallyIncreaseVolume
                                        )
                                        timer.updateSettings()
                                    }
                                    val vibrateAction = {
                                        settings.set(
                                            settings.tmVibrate,
                                            !tmVibrate
                                        )
                                        timer.updateSettings()
                                    }
                                    FloatingDropdownMenuItem(
                                        text = "Sound",
                                        content = {
                                            Switch(
                                                checked = tmSound,
                                                onCheckedChange = { _ ->
                                                    soundAction()
                                                }
                                            )
                                        },
                                        idResource =
                                            if (tmSound) R.drawable.round_volume_up_24
                                            else R.drawable.round_volume_off_24,
                                        onClick = soundAction
                                    )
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
                                    val notificationAction = {
                                        if (stopwatch.isRunning.value)
                                            Toast.makeText(
                                                activity,
                                                "Restart stopwatch to apply this settings",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        settings.set(
                                            settings.swNotificationMode,
                                            !swNotificationMode
                                        )
                                    }
                                    val timeClickAction = {
                                        showSwTimeClickActionDialog = true
                                    }
                                    FloatingDropdownMenuItem(
                                        text = "Auto start",
                                        idResource = R.drawable.round_play_arrow_24,
                                        onClick = autostartAction
                                    )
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

                                Page.WorldClock -> {

                                }
                            }
                        }
                    }
                )
            },
            bottomBar = {
                FloatingBottomBar {
                    bottomAppBarItems.forEach { i ->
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
                modifier = Modifier.fillMaxSize()
            ) { i ->
                FloatingPage(innerPadding) {
                    when (Page.entries[i]) {
                        Page.Alarm -> {}
                        Page.Timer -> TimerScreen(timer)
                        Page.Stopwatch -> StopwatchScreen(
                            stopwatch, swNotificationMode, swTimeClickAction
                        )

                        Page.WorldClock -> {}
                    }
                }
            }

            if (showSwAutostartDialog) {
                AutostartDialog(
                    isPortrait = isPortrait
                ) {
                    showSwAutostartDialog = false
                    stopwatch.startResume(swNotificationMode)
                }
            }

            if (showSwTimeClickActionDialog) {
                RadioDialog(
                    title = "Change Time Click Action",
                    text = "You can choose whats action will be use if you click on time",
                    isPortrait = isPortrait,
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
    }
}