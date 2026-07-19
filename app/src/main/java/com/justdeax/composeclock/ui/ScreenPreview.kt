package com.justdeax.composeclock.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.data.PageData

@Composable
fun ScreenPreview(title: String, page: Page, appThemeMode: Int = 2, content: @Composable () -> Unit) {
    AppTheme(appThemeMode) {
        Scaffold(
            topBar = {
                @OptIn(ExperimentalMaterial3Api::class)
                TopAppBar(
                    title = {
                        AnimatedTitle(title)
                    },
                    actions = {
                        ExpandDropdownMenu {}
                    }
                )
            },
            bottomBar = {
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

                FloatingNavigationBar {
                    pagesData.forEach { i ->
                        FloatingNavigationBarItem(
                            currentPage = page.ordinal,
                            pageOrdinal = i.page.ordinal,
                            title = i.title,
                            idResource = i.idResource,
                        ) {}
                    }
                }
            },
        ) { innerPadding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                FloatingPage(content)
            }
        }
    }
}