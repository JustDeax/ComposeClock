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
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.data.PageData
import com.justdeax.composeclock.ui.Alarm
import com.justdeax.composeclock.ui.Stopwatch
import com.justdeax.composeclock.ui.Timer
import com.justdeax.composeclock.ui.WorldClock
import com.justdeax.composeclock.ui.theme.ComposeClockTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MainActivityContent() }
    }

    @Composable
    fun MainActivityContent() {
        var showTopAppBarMenu by remember { mutableStateOf(false) }

        val bottomAppBarItems = listOf(
            PageData(Page.Alarm, "Alarm", R.drawable.round_alarm_24),
            PageData(Page.Timer, "Timer", R.drawable.round_timer_24),
            PageData(Page.Stopwatch, "Stopwatch", R.drawable.round_timelapse_24),
            PageData(Page.WorldCLock, "World Clock", R.drawable.round_map_24)
        )

        var selectedPage by remember { mutableStateOf(Page.Alarm) }

        ComposeClockTheme {
            Scaffold(
                topBar = {
                    @OptIn(ExperimentalMaterial3Api::class)
                    TopAppBar(
                        title = {
                            val title = "Compose $selectedPage"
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
                                        selected = selectedPage == i.page,
                                        onClick = {
                                            if (selectedPage != i.page) {
                                                selectedPage = i.page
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
                        when (selectedPage) {
                            Page.Alarm -> Alarm()
                            Page.Timer -> Timer()
                            Page.Stopwatch -> Stopwatch()
                            Page.WorldCLock -> WorldClock()
                        }
                    }
                }
            }
        }
    }
}