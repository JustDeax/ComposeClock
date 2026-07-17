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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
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
import com.justdeax.composeclock.data.PageData
import com.justdeax.composeclock.ui.AnimatedButton
import com.justdeax.composeclock.ui.ExpandDropdownMenu
import com.justdeax.composeclock.ui.FloatingBottomBar
import com.justdeax.composeclock.ui.FloatingNavigationBarItem
import com.justdeax.composeclock.ui.FloatingPage
import com.justdeax.composeclock.ui.FloatingSpacer
import com.justdeax.composeclock.ui.animateLazyItem
import com.justdeax.composeclock.ui.theme.AppTheme
import com.justdeax.composeclock.util.TimeF

@Composable
fun StopwatchScreen(
    stopwatch: StopwatchViewModel,
    notificationMode: Boolean,
    timeClickAction: Int
) {
    val elapsedTime by stopwatch.elapsedTime.collectAsStateWithLifecycle(0)
    val isStarted by stopwatch.isStarted.collectAsStateWithLifecycle(false)
    val isRunning by stopwatch.isRunning.collectAsStateWithLifecycle(false)
    val laps by stopwatch.laps.collectAsStateWithLifecycle(emptyList())

    val view = LocalView.current

    StopwatchScreenContent(
        elapsedTime = elapsedTime,
        isStarted = isStarted,
        isRunning = isRunning,
        laps = laps,
        startResume = {
            stopwatch.startResume(notificationMode)
            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
        },
        pause = {
            stopwatch.pause()
            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        },
        reset = {
            stopwatch.reset()
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        },
        addLap = {
            stopwatch.addLap()
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        },
        timeClickAction = StopwatchClickAction.entries[timeClickAction]
    )
}

@Composable
fun StopwatchScreenContent(
    elapsedTime: Long,
    isStarted: Boolean,
    isRunning: Boolean,
    laps: List<Lap>,
    startResume: () -> Unit,
    pause: () -> Unit,
    reset: () -> Unit,
    addLap: () -> Unit,
    timeClickAction: StopwatchClickAction
) {
    val timeF = remember(elapsedTime) { TimeF(elapsedTime) }
    val hoursText = remember(timeF) { if (timeF.hours != 0L) timeF.cutToHours() else null }
    val secondsText = remember(timeF) { timeF.toSecondsWithoutHours() }
    val millisecondsText = remember(timeF) { timeF.cutToMilliseconds() }

    val additionalButtonSizeAnimation by animateIntAsState(
        targetValue = if (isStarted) 100 else 0,
        animationSpec = tween(250)
    )
    val playButtonCornerAnimation by animateIntAsState(
        targetValue = if (isStarted && isRunning) 99 else 18,
        animationSpec = tween(200)
    )
    val textBlinkAnimation = if (isStarted && !isRunning) {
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

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = if (laps.size <= 1) (100 + 8 + 8).dp else 0.dp)
                .clickable {
                    if (isRunning) {
                        when (timeClickAction) {
                            StopwatchClickAction.RESUME_PAUSE -> pause()
                            StopwatchClickAction.RESUME_RESET -> reset()
                            StopwatchClickAction.RESUME_ADD_LAP -> addLap()
                            StopwatchClickAction.NONE -> {}
                        }
                    } else {
                        if (timeClickAction != StopwatchClickAction.NONE) {
                            startResume()
                        }
                    }
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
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
                    .padding(8.dp)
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

            val heightAnimation by animateFloatAsState(
                targetValue = if (laps.isEmpty()) 0f else 1f,
                animationSpec = tween(300)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(heightAnimation),
                contentPadding = PaddingValues(
                    bottom = (100 + 8 + 8).dp
                ),
            ) {
                if (laps.isNotEmpty()) {
                    item(key = -1) {
                        val currentDelta = remember(elapsedTime, laps.first().elapsedTime) {
                            "+ ${TimeF(elapsedTime - laps.first().elapsedTime).toSecondsWithMilliseconds()}"
                        }

                        Column(animateLazyItem().fillMaxWidth()) {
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
                    Column(animateLazyItem().fillMaxWidth()) {
                        FloatingSpacer()
                        LapItem(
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .align(Alignment.BottomCenter)
        ) {
            AnimatedButton(
                onClick = reset,
                modifier = Modifier
                    .width(additionalButtonSizeAnimation.dp)
                    .height(100.dp)
                    .padding(8.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.round_stop_24),
                    contentDescription = null
                )
            }
            Button(
                onClick = if (isRunning && isStarted) pause else startResume,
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
            AnimatedButton(
                onClick = addLap,
                modifier = Modifier
                    .width(additionalButtonSizeAnimation.dp)
                    .height(100.dp)
                    .padding(8.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.round_flag_24),
                    contentDescription = null
                )
            }
        }
    }
}

@Composable
fun LapItem(indexText: String, indexColor: Color, elapsedTime: Long, delta: String) {
    val timeText = remember(elapsedTime) {
        TimeF(elapsedTime).toSecondsWithMilliseconds()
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
            .padding(12.dp)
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
    AppTheme(2) {
        Scaffold(
            topBar = {
                @OptIn(ExperimentalMaterial3Api::class)
                TopAppBar(
                    title = {
                        Text("Settings")
                    },
                    actions = {
                        ExpandDropdownMenu {}
                    }
                )
            },
            bottomBar = {
                val bottomAppBarItems = remember {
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

                FloatingBottomBar {
                    bottomAppBarItems.forEach { i ->
                        FloatingNavigationBarItem(
                            currentPage = 0,
                            pageOrdinal = i.page.ordinal,
                            title = i.title,
                            idResource = i.idResource,
                        ) {}
                    }
                }
            },
        ) { innerPadding ->
            FloatingPage(innerPadding) {
                StopwatchScreenContent(
                    elapsedTime = 0,
                    isStarted = true,
                    isRunning = true,
                    laps = emptyList(),
                    startResume = { },
                    pause = { },
                    reset = { },
                    addLap = { },
                    timeClickAction = StopwatchClickAction.NONE
                )
            }
        }
    }
}