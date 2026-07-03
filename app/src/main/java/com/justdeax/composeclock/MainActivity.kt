package com.justdeax.composeclock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.data.PageData
import com.justdeax.composeclock.ui.page.Alarm
import com.justdeax.composeclock.ui.page.Stopwatch
import com.justdeax.composeclock.ui.page.Timer
import com.justdeax.composeclock.ui.page.WorldClock
import com.justdeax.composeclock.ui.theme.AppTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ClockScreen() }
        //Make via strings.xml
        //Make dimens data
        //Make theme changes
        //Make new default theme
    }

    @Composable
    fun ClockScreen() {
        val bottomAppBarItems = remember {
            listOf(
                PageData(Page.Alarm, "Alarm", R.drawable.round_alarm_24),
                PageData(Page.Timer, "Timer", R.drawable.round_timer_24),
                PageData(Page.Stopwatch, "Stopwatch", R.drawable.round_timelapse_24),
                PageData(Page.WorldClock, "World Clock", R.drawable.round_map_24)
            )
        }
        val initialPage = Page.Stopwatch
        val pagerState = rememberPagerState(
            pageCount = { Page.entries.size },
            initialPage = initialPage.ordinal
        )
        val scope = rememberCoroutineScope()
        var showTopAppBarMenu by remember { mutableStateOf(false) }

        AppTheme {
            Scaffold(
                topBar = {
                    @OptIn(ExperimentalMaterial3Api::class)
                    TopAppBar(
                        title = {
                            val title = "Compose ${Page.entries[pagerState.currentPage]}"
                            Text(title)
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
                                    .width(200.dp)
                                    .fillMaxWidth(),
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
                                Page.Stopwatch -> Stopwatch()
                                Page.WorldClock -> WorldClock()
                            }
                        }
                    }
                }
            }
        }
    }

    @Preview
    @Composable
    fun ClockScreenPreview() {
        ClockScreen()
    }
}