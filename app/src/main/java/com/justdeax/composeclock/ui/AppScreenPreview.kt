package com.justdeax.composeclock.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.justdeax.composeclock.data.AppThemeData
import com.justdeax.composeclock.data.AppThemeMode
import com.justdeax.composeclock.data.AppThemePaletteStyle
import com.justdeax.composeclock.data.Page

@Composable
fun AppScreenPreview(
    isPortrait: Boolean,
    title: String,
    page: Page,
    appThemeMode: AppThemeMode = AppThemeMode.Dark,
    appThemeColor: Int = AppThemeData().color,
    appThemePalette: AppThemePaletteStyle = AppThemePaletteStyle.TonalSpot,
    content: @Composable () -> Unit
) {
    AppTheme(appThemeMode.ordinal, appThemeColor, appThemePalette.ordinal) {
        if (isPortrait) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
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
                    FloatingNavigationBar {
                        Page.entries.forEach { i ->
                            val isSelected = i.ordinal == page.ordinal

                            FloatingNavigationBarItem(
                                selected = isSelected,
                                title = stringResource(i.titleRes),
                                drawRes = if (isSelected) i.filledDrawRes else i.drawRes,
                            ) {}
                        }
                    }
                }
            ) { innerPadding ->
                ScreenContentPreview(innerPadding, content)
            }
        } else {
            Scaffold(Modifier.fillMaxSize()) { innerPadding ->
                Row(Modifier.padding(innerPadding)) {
                    FloatingNavigationRail {
                        Page.entries.forEach { i ->
                            val isSelected = i.ordinal == page.ordinal

                            FloatingNavigationRailItem(
                                selected = isSelected,
                                title = stringResource(i.titleRes),
                                drawRes = if (isSelected) i.filledDrawRes else i.drawRes,
                            ) {}
                        }

                        ExpandDropdownMenu {}
                    }
                    ScreenContentPreview(innerPadding, content)
                }
            }
        }
    }
}

@Composable
fun ScreenContentPreview(innerPadding: PaddingValues, content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        FloatingPage(content = content)
    }
}
