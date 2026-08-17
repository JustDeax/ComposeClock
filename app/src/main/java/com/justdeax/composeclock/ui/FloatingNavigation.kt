package com.justdeax.composeclock.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun FloatingNavigationBar(content: @Composable RowScope.() -> Unit) {
    Box(
        Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(
                start = 8.dp,
                top = 8.dp,
                end = 8.dp,
                bottom = 0.dp
            )
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(24.dp)
        ) {
            NavigationBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .padding(6.dp),
                windowInsets = WindowInsets(0, 0, 0, 0),
                content = content
            )
        }
    }
}

@Composable
fun RowScope.FloatingNavigationBarItem(
    selected: Boolean,
    title: String,
    @DrawableRes drawRes: Int,
    onClick: () -> Unit
) {
    FloatingBaseItem(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        selected = selected,
        title = title,
        drawRes = drawRes,
        onClick = onClick
    )
}

@Composable
fun FloatingNavigationRail(
    paddingValues: PaddingValues = PaddingValues(0.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        Modifier
            .padding(
                start = 8.dp,
                top = paddingValues.calculateTopPadding(),
                end = 0.dp,
                bottom = paddingValues.calculateBottomPadding()
            )
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .width(72.dp)
                    .fillMaxHeight()
                    .padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = content
            )
        }
    }
}

@Composable
fun ColumnScope.FloatingNavigationRailItem(
    selected: Boolean,
    title: String,
    @DrawableRes drawRes: Int,
    onClick: () -> Unit
) {
    FloatingBaseItem(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        selected = selected,
        title = title,
        drawRes = drawRes,
        onClick = onClick
    )
}

@Composable
fun FloatingPage(
    paddingValues: PaddingValues = PaddingValues(0.dp),
    content: @Composable () -> Unit
) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(
                start = 8.dp,
                top = paddingValues.calculateTopPadding(),
                end = 8.dp,
                bottom = paddingValues.calculateBottomPadding()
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

@Composable
fun FloatingBaseItem(
    modifier: Modifier = Modifier,
    selected: Boolean,
    title: String,
    @DrawableRes drawRes: Int,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = selected,
                    enter = scaleIn(
                        initialScale = 0.4f,
                        transformOrigin = TransformOrigin.Center,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    ) + fadeIn(
                        animationSpec = tween(durationMillis = 150)
                    ),
                    exit = scaleOut(
                        targetScale = 0.6f,
                        transformOrigin = TransformOrigin.Center,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ) + fadeOut(
                        animationSpec = tween(durationMillis = 100)
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(2.dp)
                            .clip(CircleShape)
                            .indication(interactionSource, ripple())
                            .background(color = MaterialTheme.colorScheme.secondaryContainer)
                    )
                }

                Icon(
                    painter = painterResource(drawRes),
                    contentDescription = title,
                    tint =
                        if (selected) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
