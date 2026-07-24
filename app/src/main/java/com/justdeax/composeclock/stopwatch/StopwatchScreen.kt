package com.justdeax.composeclock.stopwatch

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.ui.AnimatedButton
import com.justdeax.composeclock.ui.FloatingSpacer
import com.justdeax.composeclock.ui.ScreenPreview
import com.justdeax.composeclock.ui.animateLazyItem
import com.justdeax.composeclock.util.TimeF
import com.justdeax.composeclock.util.toLocalizedHours

@Composable
fun StopwatchScreen(isPortrait: Boolean, stopwatch: StopwatchViewModel) {
    val elapsedTime by stopwatch.elapsedTime.collectAsStateWithLifecycle(0)
    val isStarted by stopwatch.isStarted.collectAsStateWithLifecycle(false)
    val isRunning by stopwatch.isRunning.collectAsStateWithLifecycle(false)
    val laps by stopwatch.laps.collectAsStateWithLifecycle(emptyList())

    val timeClickAction by stopwatch.timeClickAction.collectAsStateWithLifecycle(0)

    val view = LocalView.current

    val startResume = remember(stopwatch, view) {
        {
            stopwatch.startResume()
            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
            Unit
        }
    }
    val pause = remember(stopwatch, view) {
        {
            stopwatch.pause()
            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            Unit
        }
    }
    val reset = remember(stopwatch, view) {
        {
            stopwatch.reset()
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            Unit
        }
    }
    val addLap = remember(stopwatch, view) {
        {
            stopwatch.addLap()
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            Unit
        }
    }

    StopwatchScreenContent(
        isPortrait = isPortrait,
        isStarted = isStarted,
        isRunning = isRunning,
        elapsedTime = elapsedTime,
        laps = laps,
        startResume = startResume,
        pause = pause,
        reset = reset,
        addLap = addLap,
        timeClickAction = StopwatchClickAction.entries[timeClickAction]
    )
}

@Composable
fun StopwatchScreenContent(
    isPortrait: Boolean,
    isStarted: Boolean,
    isRunning: Boolean,
    elapsedTime: Long,
    laps: List<Lap>,
    startResume: () -> Unit,
    pause: () -> Unit,
    reset: () -> Unit,
    addLap: () -> Unit,
    timeClickAction: StopwatchClickAction
) {
    val stopwatchMainContentModifier = Modifier
        .fillMaxWidth()
        .padding(
            bottom = if (isPortrait && laps.size <= 1) (100 + 8 + 8).dp else 0.dp
        )
        .clickable {
            if (isRunning) {
                when (timeClickAction) {
                    StopwatchClickAction.NONE -> {}
                    StopwatchClickAction.RESUME_PAUSE -> pause()
                    StopwatchClickAction.RESUME_RESET -> reset()
                    StopwatchClickAction.RESUME_ADD_LAP -> addLap()
                }
            } else {
                if (timeClickAction != StopwatchClickAction.NONE) startResume()
            }
        }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = stopwatchMainContentModifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            StopwatchMainContent(
                isPortrait = isPortrait,
                elapsedTime = elapsedTime,
                isPaused = isStarted && !isRunning
            )
            LapPad(
                isPortrait = isPortrait,
                laps = laps,
                elapsedTime = elapsedTime
            )
        }

        if (isPortrait) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .align(Alignment.BottomCenter)
            ) {
                StopwatchControlPad(
                    modifier = Modifier
                        .weight(1f)
                        .height(100.dp),
                    isStarted = isStarted,
                    isRunning = isRunning,
                    startResume = startResume,
                    pause = pause,
                    reset = reset,
                    addLap = addLap
                )
            }
        } else {
            Column(
                Modifier
                    .fillMaxHeight()
                    .padding(8.dp)
                    .align(Alignment.CenterStart)
            ) {
                StopwatchControlPad(
                    modifier = Modifier
                        .weight(1f)
                        .width(100.dp),
                    isStarted = isStarted,
                    isRunning = isRunning,
                    startResume = startResume,
                    pause = pause,
                    reset = reset,
                    addLap = addLap
                )
            }
        }

    }
}

@Composable
fun StopwatchMainContent(
    isPortrait: Boolean,
    elapsedTime: Long,
    isPaused: Boolean
) {
    val context = LocalContext.current
    val timeF = remember(elapsedTime) { TimeF(elapsedTime) }
    val hoursText = remember(timeF) { timeF.toLocalizedHours(context) }
    val secondsText = remember(timeF) { timeF.toStopwatchSeconds() }
    val millisecondsText = remember(timeF) { timeF.cutToHundredths() }

    val textBlinkAnimation = if (isPaused) {
        val infiniteTransition = rememberInfiniteTransition()
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 0.25f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000),
                repeatMode = RepeatMode.Reverse
            )
        ).value
    } else {
        1f
    }

    val monospaceStyle = remember {
        TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
        )
    }

    if (hoursText != null) {
        Text(
            text = hoursText,
            fontSize = 36.sp,
            style = monospaceStyle,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier
                .padding(top = 8.dp)
                .graphicsLayer(alpha = textBlinkAnimation)
        )
    }

    Row(
        modifier = Modifier
            .padding(
                start = if (isPortrait) 8.dp else (100 + 8 + 8 + 100).dp,
                top = 8.dp,
                end = if (isPortrait) 8.dp else 100.dp,
                bottom = 8.dp
            )
            .graphicsLayer(alpha = textBlinkAnimation)
    ) {
        BoxWithConstraints(Modifier.weight(1f)) {
            val density = LocalDensity.current
            val calculatedFontSize = remember(density, maxWidth, secondsText.length) {
                val containerWidthInSp = with(density) { maxWidth.toSp() }
                (containerWidthInSp.value / (secondsText.length * 0.6f)).sp
            }

            Text(
                text = secondsText,
                fontSize = calculatedFontSize,
                style = monospaceStyle,
                maxLines = 1,
                softWrap = false
            )
        }
        Text(
            text = millisecondsText,
            fontSize = 40.sp,
            style = monospaceStyle,
            maxLines = 1,
            modifier = Modifier.align(Alignment.Bottom)
        )
    }
}

@Composable
fun StopwatchControlPad(
    modifier: Modifier,
    isStarted: Boolean,
    isRunning: Boolean,
    startResume: () -> Unit,
    pause: () -> Unit,
    reset: () -> Unit,
    addLap: () -> Unit
) {
    val additionalButtonSizeAnimation by animateIntAsState(
        targetValue = if (isStarted) 100 else 0,
        animationSpec = tween(250)
    )
    val playButtonCornerAnimation by animateIntAsState(
        targetValue = if (isStarted && isRunning) 99 else 18,
        animationSpec = tween(200)
    )

    AnimatedButton(
        onClick = reset,
        modifier = Modifier
            .width(additionalButtonSizeAnimation.dp)
            .height(100.dp)
            .padding(8.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.round_stop_24),
            contentDescription = stringResource(R.string.stop)
        )
    }
    Button(
        onClick = if (isRunning && isStarted) pause else startResume,
        modifier = modifier.padding(8.dp),
        shape = RoundedCornerShape(playButtonCornerAnimation.dp)
    ) {
        Icon(
            painter = painterResource(
                if (isRunning) R.drawable.round_pause_24
                else R.drawable.round_play_arrow_24
            ),
            contentDescription = stringResource(
                if (isRunning) R.string.pause
                else R.string.start
            )
        )
    }
    AnimatedButton(
        onClick = addLap,
        modifier = Modifier
            .width(additionalButtonSizeAnimation.dp)
            .height(100.dp)
            .padding(8.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.round_flag_24),
            contentDescription = stringResource(R.string.add_lap)
        )
    }
}

@Composable
fun LapPad(
    isPortrait: Boolean,
    laps: List<Lap>,
    elapsedTime: Long
) {
    val sizeAnimation by animateFloatAsState(
        targetValue = if (laps.isEmpty()) 0f else 1f,
        animationSpec = tween(300)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(sizeAnimation),
        contentPadding = PaddingValues(
            bottom = if (isPortrait) (100 + 8 + 8).dp else 0.dp
        ),
    ) {
        if (sizeAnimation > 0) {
            if (laps.isNotEmpty()) {
                item(key = -1) {
                    val currentDelta = remember(elapsedTime, laps.first().elapsedTime) {
                        "+ ${TimeF(elapsedTime - laps.first().elapsedTime).toStopwatchFullTime()}"
                    }

                    Column(animateLazyItem().fillMaxWidth()) {
                        FloatingSpacer()
                        LapItem(
                            isPortrait = isPortrait,
                            indexText = "+",
                            indexColor = MaterialTheme.colorScheme.onBackground,
                            elapsedTime = elapsedTime,
                            delta = currentDelta
                        )
                    }
                }
            }

            items(laps, key = { it.index }) { lap ->
                Column(animateLazyItem().fillMaxWidth()) {
                    FloatingSpacer()
                    LapItem(
                        isPortrait = isPortrait,
                        indexText = lap.index.toString(),
                        indexColor = MaterialTheme.colorScheme.tertiary,
                        elapsedTime = lap.elapsedTime,
                        delta = lap.deltaString
                    )
                }
            }
            if (laps.isNotEmpty()) {
                item(key = 0) {
                    FloatingSpacer(animateLazyItem())
                }
            }
        }
    }
}

@Composable
fun LapItem(
    isPortrait: Boolean,
    indexText: String,
    indexColor: Color,
    elapsedTime: Long,
    delta: String
) {
    val timeText = remember(elapsedTime) {
        TimeF(elapsedTime).toStopwatchFullTime()
    }
    val textStyle = remember {
        TextStyle(
            fontFamily = FontFamily.Monospace,
            fontSize = 20.sp
        )
    }

    Row(
        Modifier
            .fillMaxWidth()
            .padding(
                start = if (!isPortrait) (100 + 8 + 8).dp else 12.dp,
                top = 12.dp,
                end = 12.dp,
                bottom = 12.dp
            )
    ) {
        Text(
            text = when (indexText.length) {
                1 -> "  $indexText"
                2 -> " $indexText"
                else -> indexText
            },
            modifier = Modifier.padding(horizontal = 4.dp),
            style = textStyle,
            fontWeight = FontWeight.Bold,
            color = indexColor
        )
        Text(
            text = timeText,
            modifier = Modifier.weight(1f),
            style = textStyle,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.End,
        )
        Text(
            text = delta,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
            style = textStyle,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            textAlign = TextAlign.End,
        )
    }
}

@Preview
@Composable
fun StopwatchScreenPreview() {
    ScreenPreview(
        title = stringResource(R.string.stopwatch),
        page = Page.Stopwatch
    ) {
        StopwatchScreenContent(
            isPortrait = true,
            isStarted = true,
            isRunning = true,
            elapsedTime = 0,
            laps = emptyList(),
            startResume = {},
            pause = {},
            reset = {},
            addLap = {},
            timeClickAction = StopwatchClickAction.NONE
        )
    }
}