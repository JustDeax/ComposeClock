package com.justdeax.composeclock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.data.SettingsPage
import com.justdeax.composeclock.data.SettingsPageData
import com.justdeax.composeclock.data.SettingsViewModel
import com.justdeax.composeclock.ui.AnimatedTitle
import com.justdeax.composeclock.ui.FloatingBottomBar
import com.justdeax.composeclock.ui.FloatingHorizontalPager
import com.justdeax.composeclock.ui.FloatingNavigationBarItem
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
        val swTapOnClock by settings.swTapOnClock.flow.collectAsStateWithLifecycle(
            initialValue = 0
        )

        AppTheme {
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
                FloatingHorizontalPager(
                    pagerState = pagerState,
                    innerPadding = innerPadding
                ) { i ->
                    when (SettingsPage.entries[i]) {
                        SettingsPage.General -> {}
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