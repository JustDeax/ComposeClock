package com.justdeax.composeclock.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justdeax.composeclock.R
import com.justdeax.composeclock.alarm.AlarmScreen
import com.justdeax.composeclock.data.INTENT_THEME_COLOR
import com.justdeax.composeclock.data.INTENT_THEME_MODE
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.data.SettingsViewModel
import com.justdeax.composeclock.stopwatch.StopwatchClickAction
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
import com.justdeax.composeclock.ui.dialog.PermissionDialog
import com.justdeax.composeclock.ui.dialog.RadioDialog
import com.justdeax.composeclock.ui.dialog.SoundPickerDialog
import com.justdeax.composeclock.util.SoundUtil
import com.justdeax.composeclock.worldclock.WorldClockScreen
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
    val pagerState = rememberPagerState(
        pageCount = { Page.entries.size },
        initialPage = initialPage.ordinal
    )
    val isPortrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT
    val view = LocalView.current

    val appThemeMode by settings.appThemeMode
        .flow.collectAsStateWithLifecycle(settings.initialThemeMode.intValue)
    val appThemeColor by settings.appThemeColor
        .flow.collectAsStateWithLifecycle(settings.initialThemeColor.intValue)
    val appScreenAlwaysOn by settings.appScreenAlwaysOn
        .flow.collectAsStateWithLifecycle(false)

    var showMainTitle by remember { mutableStateOf(true) }

    AppTheme(appThemeMode, appThemeColor) {
        if (isPortrait) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = {
                    @OptIn(ExperimentalMaterial3Api::class)
                    TopAppBar(
                        title = {
                            AnimatedTitle(
                                if (showMainTitle) stringResource(R.string.app_name)
                                else Page.entries[pagerState.currentPage].title
                            )
                        },
                        actions = {
                            MainDropdownMenu(
                                isPortrait = true,
                                settings = settings,
                                appThemeMode = appThemeMode,
                                appThemeColor = appThemeColor,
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
                                title = i.title,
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
                                title = i.title,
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
                            timer = timer,
                            stopwatch = stopwatch,
                            page = Page.entries[i],
                        )
                    }
                }
            }
        }

        NotificationPermissionHandler()
    }

    LaunchedEffect(initialPage) {
        pagerState.scrollToPage(initialPage.ordinal)
    }
    LaunchedEffect(Unit) {
        delay(2000.milliseconds)
        showMainTitle = false
    }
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
    timer: TimerViewModel,
    stopwatch: StopwatchViewModel,
    page: Page,
) {
    FloatingPage {
        when (page) {
            Page.Alarm -> AlarmScreen()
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
    swIsStarted: () -> Boolean,
    swAutostart: () -> Unit,
    page: Page
) {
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
            val intent = Intent(context, SettingsActivity::class.java).apply {
                putExtra(INTENT_THEME_MODE, appThemeMode)
                putExtra(INTENT_THEME_COLOR, appThemeColor)
            }
            context.startActivity(intent)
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
                    if (swIsStarted())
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
                        if (swTimeClickAction == StopwatchClickAction.NONE.ordinal) {
                            Spacer(Modifier.width(24.dp))
                        } else {
                            Icon(
                                painter = painterResource(R.drawable.round_play_arrow_24),
                                contentDescription = null
                            )
                        }
                        Icon(
                            painter = painterResource(
                                StopwatchClickAction.entries[swTimeClickAction].idResources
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
        RadioDialog(
            isPortrait = isPortrait,
            title = "Change Time Click Action",
            text = "You can choose whats action will be use if you click on time",
            currentIndex = swTimeClickAction,
            options = StopwatchClickAction.entries.map { it.title }.toTypedArray(),
            onDismiss = { showSwTimeClickActionDialog = false },
            onConfirm = { i ->
                settings.set(settings.swTimeClickAction, i)
                showSwTimeClickActionDialog = false
            }
        )
    }
}

@Composable
fun NotificationPermissionHandler() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var shouldShowRationale by remember {
        mutableStateOf(
            shouldShowRequestPermissionRationale(
                context as MainActivity,
                Manifest.permission.POST_NOTIFICATIONS
            )
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        permissionGranted = isGranted
        shouldShowRationale = shouldShowRequestPermissionRationale(
            context as MainActivity,
            Manifest.permission.POST_NOTIFICATIONS
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (!permissionGranted) {
        PermissionDialog(
            shouldShowRationale = shouldShowRationale,
            onRequestPermission = {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        )
    }
}
