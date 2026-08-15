package com.justdeax.composeclock.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.justdeax.composeclock.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun AnimatedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    roundedCornerStart: Int = 100,
    roundedCornerEnd: Int = 18,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isPressed by remember { mutableStateOf(false) }
    val roundedCornerAnimation by animateIntAsState(
        targetValue = if (isPressed) roundedCornerEnd else roundedCornerStart,
        animationSpec = tween(
            durationMillis = 200,
            easing = FastOutSlowInEasing
        ),
    )

    FilledTonalButton(
        onClick = {
            onClick()
            if (!isPressed) {
                scope.launch {
                    isPressed = true
                    delay(250.milliseconds)
                    isPressed = false
                }
            }
        },
        modifier = modifier,
        shape = RoundedCornerShape(roundedCornerAnimation),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(0.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 2.dp,
            pressedElevation = 6.dp
        ),
        content = { content() }
    )
}

@Composable
fun AnimatedMainButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconState: Boolean,
    cornerState: Boolean,
    enabledState: Boolean = true
) {
    val cornerValue = remember(cornerState) { if (cornerState) 100 else 18 }
    val roundedCornerAnimation by animateIntAsState(
        targetValue = cornerValue,
        animationSpec = tween(
            durationMillis = 200,
            easing = FastOutSlowInEasing
        )
    )

    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabledState,
        shape = RoundedCornerShape(roundedCornerAnimation),
        contentPadding = PaddingValues(0.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 2.dp,
            pressedElevation = 6.dp
        ),
    ) {
        Icon(
            painter = painterResource(
                if (iconState) R.drawable.round_pause_24
                else R.drawable.round_play_arrow_24
            ),
            contentDescription = stringResource(
                if (iconState) R.string.pause
                else R.string.start
            )
        )
    }
}
