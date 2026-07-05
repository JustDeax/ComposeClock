package com.justdeax.composeclock.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun FloatingBottomBar(content: @Composable RowScope.() -> Unit) {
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
                windowInsets = WindowInsets(0, 0, 0, 0),
                content = content
            )
        }
    }
}

@Composable
fun RowScope.FloatingNavigationBarItem(
    currentPage: Int,
    pageOrdinal: Int,
    title: String,
    idResource: Int,
    onClick: () -> Unit
) {
    NavigationBarItem(
        icon = {
            Icon(painterResource(idResource), contentDescription = title)
        },
        label = { Text(title) },
        alwaysShowLabel = false,
        selected = currentPage == pageOrdinal,
        onClick = {
            if (currentPage != pageOrdinal) onClick()
        }
    )
}

@Composable
fun FloatingHorizontalPager(
    pagerState: PagerState,
    innerPadding: PaddingValues,
    contentPage: @Composable (Int) -> Unit
) {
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
                contentPage(i)
            }
        }
    }
}