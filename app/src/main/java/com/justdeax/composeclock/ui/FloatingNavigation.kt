package com.justdeax.composeclock.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun FloatingNavigationBar(content: @Composable RowScope.() -> Unit) {
    Box(
        Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(8.dp)
    ) {
        Surface(shape = RoundedCornerShape(24.dp)) {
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
fun FloatingNavigationRail(content: @Composable ColumnScope.() -> Unit) {
    Box(
        Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(8.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    }
}

@Composable
fun FloatingNavigationRailItem(
    currentPage: Int,
    pageOrdinal: Int,
    title: String,
    idResource: Int,
    onClick: () -> Unit
) {
    NavigationRailItem(
        icon = {
            Icon(
                painterResource(idResource),
                contentDescription = title
            )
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
fun FloatingPage(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(
                start = 8.dp,
                top = 0.dp,
                end = 8.dp,
                bottom = 0.dp
            )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            content = content
        )
    }
}