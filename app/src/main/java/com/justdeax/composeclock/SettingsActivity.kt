package com.justdeax.composeclock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.data.SettingsPage
import com.justdeax.composeclock.data.SettingsPageData
import com.justdeax.composeclock.data.SettingsViewModel
import com.justdeax.composeclock.ui.AnimatedTitle
import com.justdeax.composeclock.ui.ExpandDropdownMenu
import com.justdeax.composeclock.ui.FloatingBottomBar
import com.justdeax.composeclock.ui.FloatingDropdownMenu
import com.justdeax.composeclock.ui.FloatingDropdownMenuItem
import com.justdeax.composeclock.ui.FloatingNavigationBarItem
import com.justdeax.composeclock.ui.FloatingPage
import com.justdeax.composeclock.ui.theme.AppTheme
import com.justdeax.composeclock.util.requestNotificationPermission
import kotlinx.coroutines.launch

class SettingsActivity : ComponentActivity() {
    private val settingsViewModel: SettingsViewModel by viewModels()
    var initialSettingsPage = SettingsPage.General

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermission()
        setupInitialPage()
        setContent {
            SettingsScreen(
                settingsViewModel,
                initialSettingsPage,
            )
        }
    }

    private fun setupInitialPage() {
        initialSettingsPage = when (intent.action) {
            SettingsPage.Alarm.name -> SettingsPage.Alarm
            SettingsPage.Timer.name -> SettingsPage.Timer
            SettingsPage.Stopwatch.name -> SettingsPage.Stopwatch
            SettingsPage.WorldClock.name -> SettingsPage.WorldClock
            else -> SettingsPage.General
        }
    }

    @Composable
    fun SettingsScreen(
        settings: SettingsViewModel,
        initialSettingsPage: SettingsPage
    ) {
        val scope = rememberCoroutineScope()
        val bottomAppBarItems = remember {
            listOf(
                SettingsPageData(SettingsPage.General, "General", R.drawable.round_settings_24),
                SettingsPageData(SettingsPage.Alarm, "Alarm", R.drawable.round_alarm_24),
                SettingsPageData(SettingsPage.Timer, "Timer", R.drawable.round_timer_24),
                SettingsPageData(
                    SettingsPage.Stopwatch, "Stopwatch", R.drawable.round_timelapse_24
                ),
                SettingsPageData(SettingsPage.WorldClock, "World Clock", R.drawable.round_map_24)
            )
        }
        val pagerState = rememberPagerState(
            pageCount = { Page.entries.size },
            initialPage = initialSettingsPage.ordinal
        )
        var showTopAppBarMenu by remember { mutableStateOf(false) }

        val appThemeMode by settings.appThemeMode.flow.collectAsStateWithLifecycle(
            initialValue = 0
        )
        val appFirstPage by settings.appFirstPage.flow.collectAsStateWithLifecycle(
            initialValue = false
        )
        val appVibrationMode by settings.appVibrationMode.flow.collectAsStateWithLifecycle(
            initialValue = false
        )
        val appScreenAlwaysOn by settings.appScreenAlwaysOn.flow.collectAsStateWithLifecycle(
            initialValue = false
        )

        val swNotificationMode by settings.swNotificationMode.flow.collectAsStateWithLifecycle(
            initialValue = false
        )
        val swTimeClickAction by settings.swTimeClickAction.flow.collectAsStateWithLifecycle(
            initialValue = 0
        )

        AppTheme(appThemeMode) {
            Scaffold(
                topBar = {
                    @OptIn(ExperimentalMaterial3Api::class)
                    TopAppBar(
                        title = {
                            val settingsPageTitle =
                                SettingsPage.entries[pagerState.currentPage].name

                            val finalTitle = "Settings > $settingsPageTitle"

                            AnimatedTitle(finalTitle)
                        },
                        actions = {
                            ExpandDropdownMenu {
                                showTopAppBarMenu = true
                            }

                            FloatingDropdownMenu(
                                expanded = showTopAppBarMenu,
                                shrink = { showTopAppBarMenu = false }
                            ) {
                                FloatingDropdownMenuItem(
                                    text = { Text("Reset") },
                                    idResource = R.drawable.round_refresh_24
                                ) {
                                    showTopAppBarMenu = false
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { finish() }
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.round_arrow_back_24),
                                    contentDescription = null
                                )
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
                }
            ) { innerPadding ->
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = false,
                    modifier = Modifier.fillMaxSize()
                ) { i ->
                    FloatingPage(innerPadding) {
                        when (SettingsPage.entries[i]) {
                            SettingsPage.General -> {

                            }

                            SettingsPage.Alarm -> {}
                            SettingsPage.Timer -> {}
                            SettingsPage.Stopwatch -> {}
                            SettingsPage.WorldClock -> {}
                        }
                    }
                }
            }
        }
    }
}