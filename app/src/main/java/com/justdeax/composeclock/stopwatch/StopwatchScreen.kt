package com.justdeax.composeclock.stopwatch

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justdeax.composeclock.R
import com.justdeax.composeclock.ui.FloatingPage
import com.justdeax.composeclock.ui.FloatingSpacer
import com.justdeax.composeclock.ui.StopwatchButton
import com.justdeax.composeclock.ui.animateLazyItem
import com.justdeax.composeclock.ui.theme.AppTheme
import com.justdeax.composeclock.util.TimeF
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun StopwatchScreen(
    elapsedTime: Long,
    isStarted: Boolean,
    isRunning: Boolean,
    laps: List<Lap>,
    startResume: () -> Unit,
    pause: () -> Unit,
    reset: () -> Unit,
    addLap: () -> Unit,
    timeClickAction: Int
) {
    val timeF = remember(elapsedTime) { TimeF(elapsedTime) }
    val hoursText = remember(timeF) { if (timeF.hours != 0L) timeF.cutToHours() else null }
    val secondsText = remember(timeF) { timeF.toSecondsFullWithoutHours() }
    val millisecondsText = remember(timeF) { timeF.cutToMilliseconds() }

    val additionalButtonSizeAnimation by animateIntAsState(
        targetValue = if (isStarted) 100 else 0,
        animationSpec = keyframes { durationMillis = 250 },
        label = ""
    )
    val playButtonCornerAnimation by animateIntAsState(
        targetValue = if (isStarted && isRunning) 99 else 24,
        animationSpec = keyframes { durationMillis = 200 },
        label = ""
    )
    var addLapButtonClicked by remember { mutableStateOf(false) }
    val addLapButtonCornerAnimation by animateIntAsState(
        targetValue = if (!addLapButtonClicked) 99 else 24,
        animationSpec = keyframes { durationMillis = 200 },
        label = ""
    )

    val scope = rememberCoroutineScope()

    val blinkAnimation = if (isStarted && !isRunning) {
        val infiniteTransition = rememberInfiniteTransition("")
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 0.25f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000),
                repeatMode = RepeatMode.Reverse
            ), label = ""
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

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = if (laps.size <= 1) (100 + 8 + 8).dp else 0.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (hoursText != null)
                Text(
                    text = hoursText,
                    fontSize = 36.sp,
                    style = monospaceStyle,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .alpha(blinkAnimation)
                )
            Row(
                modifier = Modifier
                    .padding(8.dp)
                    .alpha(blinkAnimation)
                    .clickable {
                        if (isRunning) {
                            when (timeClickAction) {
                                0 -> pause()
                                1 -> reset()
                                2 -> addLap()
                            }
                        } else {
                            startResume()
                        }
                    }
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

            val heightAnimation by animateFloatAsState(
                targetValue = if (laps.isEmpty()) 0f else 1f,
                animationSpec = tween(500),
                label = ""
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(heightAnimation)
            ) {
                if (laps.isNotEmpty()) {
                    item(key = -1) {
                        val currentDelta = remember(elapsedTime, laps.first().elapsedTime) {
                            "+ ${TimeF(elapsedTime - laps.first().elapsedTime).toSecondsFullWithMilliseconds()}"
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(animateLazyItem())
                        ) {
                            FloatingSpacer()
                            LapItem(
                                indexText = "+",
                                indexColor = MaterialTheme.colorScheme.onBackground,
                                elapsedTime = elapsedTime,
                                delta = currentDelta
                            )
                        }
                    }
                }
                items(
                    items = laps,
                    key = { it.index }
                ) { lap ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(animateLazyItem())
                    ) {
                        FloatingSpacer()
                        LapItem(
                            indexText = lap.index.toString(),
                            indexColor = MaterialTheme.colorScheme.onPrimaryContainer,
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .height(100.dp)
                .align(Alignment.BottomCenter)
        ) {
            StopwatchButton(
                onClick = reset,
                modifier = Modifier.width(additionalButtonSizeAnimation.dp),
                roundedCorner = 99.dp,
                idResource = R.drawable.round_stop_24,
                description = null
            )
            StopwatchButton(
                onClick = if (isRunning && isStarted) pause else startResume,
                modifier = Modifier.weight(1f),
                roundedCorner = playButtonCornerAnimation.dp,
                idResource =
                    if (isRunning) R.drawable.round_pause_24
                    else R.drawable.round_play_arrow_24,
                description = null
            )
            StopwatchButton(
                onClick = {
                    addLap()
                    if (!addLapButtonClicked) {
                        scope.launch {
                            addLapButtonClicked = true
                            delay(250.milliseconds)
                            addLapButtonClicked = false
                        }
                    }
                },
                modifier = Modifier.width(additionalButtonSizeAnimation.dp),
                roundedCorner = addLapButtonCornerAnimation.dp,
                idResource = R.drawable.round_flag_24,
                description = null
            )
        }
    }
}

@Composable
fun LapItem(indexText: String, indexColor: Color, elapsedTime: Long, delta: String) {
    val timeText = remember(elapsedTime) {
        TimeF(elapsedTime).toSecondsFullWithMilliseconds()
    }
    val textStyle = remember {
        TextStyle(
            fontFamily = FontFamily.Monospace,
            fontSize = 20.sp
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
    ) {
        Text(
            text = indexText.padEnd(3, ' '),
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
    AppTheme(2) {
        Scaffold { innerPadding ->
            FloatingPage(innerPadding) {
                StopwatchScreen(
                    elapsedTime = 0,
                    isStarted = true,
                    isRunning = true,
                    laps = emptyList(),
                    startResume = { },
                    pause = { },
                    reset = { },
                    addLap = { },
                    timeClickAction = 0
                )
            }
        }
    }
}