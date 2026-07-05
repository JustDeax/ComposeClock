package com.justdeax.composeclock.stopwatch

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justdeax.composeclock.R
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
    addLap: () -> Unit
) {

    val additionalButtonSizeAnimation by animateIntAsState(
        targetValue = if (isStarted) 100 else 0,
        animationSpec = keyframes { durationMillis = 250 },
        label = ""
    )

    val scope = rememberCoroutineScope()
    var addLapButtonClicked by remember { mutableStateOf(false) }

    val playButtonCornerAnimation by animateIntAsState(
        targetValue = if (isStarted && isRunning) 99 else 24,
        animationSpec = keyframes { durationMillis = 200 },
        label = ""
    )
    val addLapButtonCornerAnimation by animateIntAsState(
        targetValue = if (!addLapButtonClicked) 99 else 24,
        animationSpec = keyframes { durationMillis = 200 },
        label = ""
    )

    val text = TimeF(elapsedTime).toSecondsFullWithoutHours()
    val ms = TimeF(elapsedTime).cutToMilliseconds()
    val infiniteTransition = rememberInfiniteTransition("")
    val blinkAnimation by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ), label = ""
    )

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
            if (TimeF(elapsedTime).hours != 0L)
                Text(
                    text = TimeF(elapsedTime).cutToHours(),
                    fontSize = 36.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.alpha(if (!isRunning && isStarted) blinkAnimation else 1f)
                )
            Row(
                modifier = Modifier
                    .alpha(if (!isRunning && isStarted) blinkAnimation else 1f)
            ) {
                BoxWithConstraints(
                    modifier = Modifier.weight(1f)
                ) {
                    val density = LocalDensity.current
                    val containerWidthInSp = with(density) { maxWidth.toSp() }
                    val calculatedFontSize =
                        (containerWidthInSp.value / (text.length * 0.6f)).sp

                    Text(
                        text = text,
                        fontSize = calculatedFontSize,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Text(
                    text = ms,
                    fontSize = 40.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier
                        .align(Alignment.Bottom)
                )
            }
            val heightAnimation by animateFloatAsState(
                targetValue = if (laps.isEmpty()) 0.00001f else 1f,
                animationSpec = tween(1000),
                label = ""
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(heightAnimation)
            ) {
                LazyColumn {
                    if (laps.isNotEmpty()) {
                        item(key = 0) {
                            val delta =
                                TimeF(elapsedTime - laps.first().elapsedTime).toSecondsFullWithMilliseconds()
                            val deltaText = "+ $delta"

                            Spacer(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .background(color = MaterialTheme.colorScheme.background)
                            )
                            LapItem(
                                "+",
                                MaterialTheme.colorScheme.onBackground,
                                elapsedTime,
                                deltaText
                            )
                        }
                    }
                    items(
                        laps,
                        key = { it.index }
                    ) { (index, elapsedTime, delta) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem(
                                    fadeInSpec = tween(durationMillis = 300),
                                    placementSpec = tween(durationMillis = 300),
                                    fadeOutSpec = tween(durationMillis = 300)
                                )
                        ) {
                            Spacer(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .background(color = MaterialTheme.colorScheme.background)
                            )
                            LapItem(
                                indexText = index.toString(),
                                indexColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                elapsedTime = elapsedTime,
                                delta = delta
                            )
                        }
                    }
                    if (laps.isNotEmpty()) {
                        item(key = -1) {
                            Spacer(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .background(color = MaterialTheme.colorScheme.background)
                                    .animateItem(
                                        fadeInSpec = tween(durationMillis = 300),
                                        placementSpec = tween(durationMillis = 300),
                                        fadeOutSpec = tween(durationMillis = 300)
                                    )
                            )
                        }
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
            Button(
                onClick = {
                    reset()
                },
                modifier = Modifier
                    .width(additionalButtonSizeAnimation.dp)
                    .height(100.dp)
                    .padding(8.dp),
                shape = RoundedCornerShape(99.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.round_stop_24),
                    contentDescription = null
                )
            }
            Button(
                onClick = {
                    if (isRunning && isStarted) {
                        pause()
                    } else {
                        startResume()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(100.dp)
                    .padding(8.dp),
                shape = RoundedCornerShape(playButtonCornerAnimation.dp)
            ) {
                Icon(
                    painter = painterResource(
                        if (isRunning) R.drawable.round_pause_24
                        else R.drawable.round_play_arrow_24
                    ),
                    contentDescription = null
                )
            }
            Button(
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
                modifier = Modifier
                    .width(additionalButtonSizeAnimation.dp)
                    .height(100.dp)
                    .padding(8.dp),
                shape = RoundedCornerShape(addLapButtonCornerAnimation.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.round_flag_24),
                    contentDescription = null
                )
            }
        }
    }
}

@Preview
@Composable
fun StopwatchScreenPreview() {
    AppTheme(darkTheme = true) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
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
                    StopwatchScreen(
                        elapsedTime = 0,
                        isStarted = true,
                        isRunning = true,
                        laps = emptyList(),
                        startResume = { },
                        pause = { },
                        reset = { },
                        addLap = { },
                    )
                }
            }
        }
    }
}

@Composable
fun LapItem(indexText: String, indexColor: Color, elapsedTime: Long, delta: String) {
    Row(
        modifier = Modifier
            .padding(12.dp)
            .fillMaxWidth()
    ) {
        val textStyle = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontSize = 20.sp
        )
        Text(
            modifier = Modifier.padding(horizontal = 4.dp),
            text = indexText.padEnd(3, ' '),
            style = textStyle,
            fontWeight = FontWeight.Bold,
            color = indexColor
        )
        Text(
            modifier = Modifier.weight(1f),
            text = TimeF(elapsedTime).toSecondsFullWithMilliseconds(),
            style = textStyle,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.End,
        )
        Text(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
            text = delta,
            style = textStyle,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            textAlign = TextAlign.End,
        )
    }
}