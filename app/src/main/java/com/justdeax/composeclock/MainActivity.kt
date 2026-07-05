package com.justdeax.composeclock

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.data.PageData
import com.justdeax.composeclock.data.SettingsViewModel
import com.justdeax.composeclock.pageTemp.Alarm
import com.justdeax.composeclock.pageTemp.Timer
import com.justdeax.composeclock.pageTemp.WorldClock
import com.justdeax.composeclock.stopwatch.StopwatchScreen
import com.justdeax.composeclock.stopwatch.StopwatchViewModel
import com.justdeax.composeclock.ui.AnimatedTitle
import com.justdeax.composeclock.ui.FloatingBottomBar
import com.justdeax.composeclock.ui.FloatingHorizontalPager
import com.justdeax.composeclock.ui.FloatingNavigationBarItem
import com.justdeax.composeclock.ui.theme.AppTheme
import com.justdeax.composeclock.util.requestNotificationPermission
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : ComponentActivity() {
    private val settingsViewModel: SettingsViewModel by viewModels()
    private val stopwatchViewModel: StopwatchViewModel by viewModels()
    var initialPage by mutableStateOf<Page?>(null)
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermission()
        setupInitialPage()
        setContent {
            ClockScreen(
                settingsViewModel,
                stopwatchViewModel,
                initialPage ?: Page.Alarm
            )
        }
        //Make via strings.xml
        //Make dimens data
        //Make theme changes
        //Make new default theme
    }

    private fun setupInitialPage() {
        lifecycleScope.launch {
            initialPage = when (intent.action) {
                Page.Alarm.name -> Page.Alarm
                Page.Timer.name -> Page.Timer
                Page.Stopwatch.name -> Page.Stopwatch
                Page.WorldClock.name -> Page.WorldClock
                else -> {
                    val pageIndex = settingsViewModel.appFirstPage.flow.first()
                    Page.entries[pageIndex]
                }
            }
        }
    }

    @Composable
    fun ClockScreen(
        settings: SettingsViewModel,
        stopwatch: StopwatchViewModel,
        initialPage: Page
    ) {
        val scope = rememberCoroutineScope()
        val bottomAppBarItems = remember {
            listOf(
                PageData(Page.Alarm, "Alarm", R.drawable.round_alarm_24),
                PageData(Page.Timer, "Timer", R.drawable.round_timer_24),
                PageData(Page.Stopwatch, "Stopwatch", R.drawable.round_timelapse_24),
                PageData(Page.WorldClock, "World Clock", R.drawable.round_map_24)
            )
        }
        val pagerState = rememberPagerState(
            pageCount = { Page.entries.size },
            initialPage = initialPage.ordinal
        )
        var showTopAppBarMenu by remember { mutableStateOf(false) }
        var showMainTitle by remember { mutableStateOf(true) }

        val swNotificationMode by settings.swNotificationMode.flow.collectAsStateWithLifecycle(
            initialValue = false
        )

        val swElapsedTime = stopwatch.elapsedTime.collectAsState().value
        val swIsStarted = stopwatch.isStarted.collectAsState().value
        val swIsRunning = stopwatch.isRunning.collectAsState().value
        val swLaps = stopwatch.laps.collectAsState().value

        LaunchedEffect(Unit) {
            scope.launch {
                delay(2000.milliseconds)
                showMainTitle = false
            }
        }

        AppTheme {
            Scaffold(
                topBar = {
                    @OptIn(ExperimentalMaterial3Api::class)
                    TopAppBar(
                        title = {
                            val pageTitle = Page.entries[pagerState.currentPage].name
                            val mainTitle = remember {
                                getString(R.string.app_name)
                            }

                            AnimatedTitle(if (showMainTitle) mainTitle else pageTitle)
                        },
                        actions = {
                            IconButton(
                                onClick = { showTopAppBarMenu = true }
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.round_more_vert_24),
                                    contentDescription = null,
                                )
                            }

                            DropdownMenu(
                                modifier = Modifier
                                    .padding(vertical = 4.dp)
                                    .defaultMinSize(minWidth = 200.dp),
                                expanded = showTopAppBarMenu,
                                onDismissRequest = { showTopAppBarMenu = false },
                                shape = RoundedCornerShape(30.dp)
                            ) {
                                val intent = remember {
                                    Intent(
                                        this@MainActivity,
                                        SettingsActivity::class.java
                                    )
                                }

                                DropdownMenuItem(
                                    text = { Text("Settings") },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(R.drawable.round_settings_24),
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        showTopAppBarMenu = false
                                        startActivity(intent)
                                    },
                                )
                                Spacer(
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 200.dp)
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .padding(horizontal = 12.dp, vertical = 2.dp)
                                        .background(MaterialTheme.colorScheme.secondaryContainer)
                                )
                                when (Page.entries[pagerState.currentPage]) {
                                    Page.Stopwatch -> {
                                        DropdownMenuItem(
                                            text = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(text = "Notification")
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Switch(
                                                        checked = swNotificationMode,
                                                        onCheckedChange = { enable ->
                                                            settings.swNotificationMode.set(enable)
                                                        }
                                                    )
                                                }
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    painter = painterResource(R.drawable.round_notifications_24),
                                                    contentDescription = null
                                                )
                                            },
                                            onClick = {
                                                settings.swNotificationMode.set(!swNotificationMode)
                                                showTopAppBarMenu = false
                                            },
                                        )
                                    }

                                    Page.Alarm -> {

                                    }

                                    Page.Timer -> {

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
                FloatingHorizontalPager(
                    pagerState = pagerState,
                    innerPadding = innerPadding
                ) { i ->
                    when (Page.entries[i]) {
                        Page.Alarm -> Alarm()
                        Page.Timer -> Timer()
                        Page.Stopwatch -> StopwatchScreen(
                            elapsedTime = swElapsedTime,
                            isStarted = swIsStarted,
                            isRunning = swIsRunning,
                            laps = swLaps,
                            { stopwatch.startResume(swNotificationMode) },
                            { stopwatch.pause() },
                            { stopwatch.reset() },
                            { stopwatch.addLap() }
                        )

                        Page.WorldClock -> WorldClock()
                    }
                }
            }
        }
    }
}