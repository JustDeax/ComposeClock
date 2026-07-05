package com.justdeax.composeclock

import android.content.pm.PackageManager
import android.os.Build
import android.os.Build.VERSION
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justdeax.composeclock.data.DataStoreManager
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.data.PageData
import com.justdeax.composeclock.stopwatch.StopwatchScreen
import com.justdeax.composeclock.stopwatch.StopwatchViewModel
import com.justdeax.composeclock.ui.page.Alarm
import com.justdeax.composeclock.ui.page.Timer
import com.justdeax.composeclock.ui.page.WorldClock
import com.justdeax.composeclock.ui.theme.AppTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : ComponentActivity() {
    private val dataStoreManager by lazy { DataStoreManager(application) }
    private val stopwatchViewModel: StopwatchViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return StopwatchViewModel(application, dataStoreManager) as T
            }
        }
    }
    var initialPage = Page.Alarm

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermission()
        setupInitialPage()
        setContent {
            ClockScreen(
                stopwatchViewModel,
                initialPage
            )
        }
        //Make via strings.xml
        //Make dimens data
        //Make theme changes
        //Make new default theme
    }

    private fun requestNotificationPermission() {
        if (
            VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        )
            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                0
            )
    }

    private fun setupInitialPage() {
        initialPage = when (intent.action) {
            Page.Alarm.name -> Page.Alarm
            Page.Timer.name -> Page.Timer
            Page.Stopwatch.name -> Page.Stopwatch
            Page.WorldClock.name -> Page.WorldClock
            else -> Page.Stopwatch
        }
    }

    @Composable
    fun ClockScreen(viewModel: StopwatchViewModel, initialPage: Page) {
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

        val settings by viewModel.settings.collectAsStateWithLifecycle()

        val elapsedTime = viewModel.elapsedTime.collectAsState().value
        val isStarted = viewModel.isStarted.collectAsState().value
        val isRunning = viewModel.isRunning.collectAsState().value
        val laps = viewModel.laps.collectAsState().value

        var showMainTitle by remember { mutableStateOf(true) }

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
                            val mainTitle = "Compose Clock"
                            val currentText =
                                if (showMainTitle) mainTitle else Page.entries[pagerState.currentPage].name

                            AnimatedContent(
                                targetState = currentText,
                                transitionSpec = {
                                    val enterTransition = slideInVertically(
                                        animationSpec = tween(durationMillis = 1000),
                                        initialOffsetY = { height -> height }
                                    ) + fadeIn(animationSpec = tween(durationMillis = 100))

                                    val exitTransition = slideOutVertically(
                                        animationSpec = tween(durationMillis = 1000),
                                        targetOffsetY = { height -> -height }
                                    ) + fadeOut(animationSpec = tween(durationMillis = 100))

                                    enterTransition togetherWith exitTransition
                                },
                                label = ""
                            ) { currentText ->
                                Text(
                                    text = currentText,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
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
                                DropdownMenuItem(
                                    text = { Text("Settings") },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(R.drawable.round_settings_24),
                                            contentDescription = null
                                        )
                                    },
                                    onClick = { showTopAppBarMenu = false },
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
                                                        checked = settings.isNotificationMode,
                                                        onCheckedChange = {
                                                            viewModel.setNotificationMode(!settings.isNotificationMode)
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
                                                viewModel.setNotificationMode(!settings.isNotificationMode)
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
                    Box(
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            NavigationBar(
                                modifier = Modifier.height(74.dp),
                                windowInsets = WindowInsets(0, 0, 0, 0)
                            ) {
                                bottomAppBarItems.forEach { i ->
                                    NavigationBarItem(
                                        icon = {
                                            Icon(
                                                painterResource(i.idResource),
                                                contentDescription = i.title
                                            )
                                        },
                                        label = { Text(i.title) },
                                        alwaysShowLabel = false,
                                        selected = pagerState.currentPage == i.page.ordinal,
                                        onClick = {
                                            if (pagerState.currentPage != i.page.ordinal) {
                                                scope.launch {
                                                    pagerState.animateScrollToPage(i.page.ordinal)
                                                }
                                            }
                                        }
                                    )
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
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = 8.dp,
                                top = innerPadding.calculateTopPadding(),
                                end = 8.dp,
                                bottom = innerPadding.calculateBottomPadding()
                            )
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            when (Page.entries[i]) {
                                Page.Alarm -> Alarm()
                                Page.Timer -> Timer()
                                Page.Stopwatch -> StopwatchScreen(
                                    elapsedTime = elapsedTime,
                                    isStarted = isStarted,
                                    isRunning = isRunning,
                                    laps = laps,
                                    { viewModel.startResume() },
                                    { viewModel.pause() },
                                    { viewModel.reset() },
                                    { viewModel.addLap() }
                                )

                                Page.WorldClock -> WorldClock()
                            }
                        }
                    }
                }
            }
        }
    }
}