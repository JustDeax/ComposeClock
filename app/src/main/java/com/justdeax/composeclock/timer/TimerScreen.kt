package com.justdeax.composeclock.timer

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justdeax.composeclock.R
import com.justdeax.composeclock.ui.AnimatedButton
import com.justdeax.composeclock.ui.FloatingPage
import com.justdeax.composeclock.ui.theme.AppTheme
import com.justdeax.composeclock.util.TimeF

@Composable
fun TimerScreen(
    elapsedTime: Long,
    isStarted: Boolean,
    isRunning: Boolean,
    isEnded: Boolean,
    startResume: () -> Unit,
    pause: () -> Unit,
    reset: (Boolean) -> Unit,
    addMinute: () -> Unit,
    timerChars: CharArray,
    charIndex: Int,
    textAppend: (Char) -> Unit,
    textBackspace: () -> Unit,
    textNextField: () -> Unit
) {
    val timeF = remember(elapsedTime) { TimeF(elapsedTime) }
    val timerText = remember(timerChars, timeF) {
        if (isStarted) timeF.toTimerSeconds()
        else timerChars.concatToString()
    }
    val timerTextTotal = remember(isStarted) {
        timeF.toTimerWords()
    }
    val isTimerDefined = remember(timerChars, isStarted, isEnded) {
        timerText != TimerViewModel.DEFAULT_TIMER_CHARS || (isStarted && !isEnded)
    }

    val spacerPositionAnimation by animateFloatAsState(
        targetValue = charIndex.toFloat(),
        animationSpec = tween(200),
        label = ""
    )
    val playButtonCornerAnimation by animateIntAsState(
        targetValue = if (isStarted && isRunning) 99 else 18,
        animationSpec = keyframes { durationMillis = 200 },
        label = ""
    )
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
    val alphaAnimation by animateFloatAsState(
        targetValue = if (elapsedTime >= 0) 1f else 0f,
        animationSpec = tween(200),
        label = ""
    )

    val numberButton = Modifier
        .size(100.dp)
        .padding(4.dp)
    val smallNumberButtonModifier = Modifier
        .width(100.dp)
        .height(80.dp)
        .padding(4.dp)

    val monospaceStyle = remember {
        TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
        )
    }
    val numberStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .padding(18.dp)
                .background(
                    color = if (isEnded)
                        MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(24.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            val density = LocalDensity.current
            val calculatedFontSize = remember(density, maxWidth, timerText.length) {
                val containerWidthInSp = with(density) { maxWidth.toSp() }
                (containerWidthInSp.value / (timerText.length * 0.6f)).sp
            }
            val calculatedPanelSize =
                remember(density, maxWidth, timerText.length) { maxWidth / timerText.length }

            if (isStarted) {
                Text(
                    text = timerTextTotal,
                    fontSize = 36.sp,
                    style = monospaceStyle,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .align(Alignment.TopCenter)
                )
            }

            CircularProgressIndicator(
                progress = { 0.5f },
                modifier = Modifier.fillMaxHeight().aspectRatio(1f),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 8.dp,
                trackColor = MaterialTheme.colorScheme.surfaceContainer
            )

            Column(
                modifier = Modifier
                    .alpha(blinkAnimation)
                    .clickable(onClick = if (isRunning && isStarted) pause else startResume)
            ) {
                Text(
                    text = timerText,
                    fontSize = calculatedFontSize,
                    style = monospaceStyle,
                    maxLines = 1,
                    softWrap = false
                )

                if (!isStarted) {
                    Spacer(
                        modifier = Modifier
                            .padding(start = calculatedPanelSize * spacerPositionAnimation)
                            .width(calculatedPanelSize)
                            .height(6.dp)
                            .background(
                                color = MaterialTheme.colorScheme.onBackground,
                                shape = RoundedCornerShape(99.dp)
                            )
                    )
                }
            }
        }

        val heightAnimation by animateIntAsState(
            targetValue = if (isStarted) 0 else 380,
            animationSpec = keyframes { durationMillis = 300 },
            label = ""
        )

        Column(Modifier.height(heightAnimation.dp)) {
            Row {
                AnimatedButton(
                    modifier = numberButton,
                    onClick = {
                        textAppend('1')
                    }
                ) {
                    Text(
                        text = "1",
                        style = numberStyle
                    )
                }
                AnimatedButton(
                    modifier = numberButton,
                    onClick = {
                        textAppend('2')
                    }
                ) {
                    Text(
                        text = "2",
                        style = numberStyle
                    )
                }
                AnimatedButton(
                    modifier = numberButton,
                    onClick = {
                        textAppend('3')
                    }
                ) {
                    Text(
                        text = "3",
                        style = numberStyle
                    )
                }

            }
            Row {
                AnimatedButton(
                    modifier = numberButton,
                    onClick = {
                        textAppend('4')
                    }
                ) {
                    Text(
                        text = "4",
                        style = numberStyle
                    )
                }
                AnimatedButton(
                    modifier = numberButton,
                    onClick = {
                        textAppend('5')
                    }
                ) {
                    Text(
                        text = "5",
                        style = numberStyle
                    )
                }
                AnimatedButton(
                    modifier = numberButton,
                    onClick = {
                        textAppend('6')
                    }
                ) {
                    Text(
                        text = "6",
                        style = numberStyle
                    )
                }
            }
            Row {
                AnimatedButton(
                    modifier = numberButton,
                    onClick = {
                        textAppend('7')
                    }
                ) {
                    Text(
                        text = "7",
                        style = numberStyle
                    )
                }
                AnimatedButton(
                    modifier = numberButton,
                    onClick = {
                        textAppend('8')
                    }
                ) {
                    Text(
                        text = "8",
                        style = numberStyle
                    )
                }
                AnimatedButton(
                    modifier = numberButton,
                    onClick = {
                        textAppend('9')
                    }
                ) {
                    Text(
                        text = "9",
                        style = numberStyle
                    )
                }
            }
            Row {
                AnimatedButton(
                    modifier = smallNumberButtonModifier,
                    onClick = {
                        textBackspace()
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.round_backspace_24),
                        contentDescription = null
                    )
                }
                AnimatedButton(
                    modifier = smallNumberButtonModifier,
                    onClick = {
                        textAppend('0')
                    }
                ) {
                    Text(
                        text = "0",
                        style = numberStyle
                    )
                }
                AnimatedButton(
                    modifier = smallNumberButtonModifier,
                    onClick = {
                        textNextField()
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.round_skip_next_24),
                        contentDescription = null
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            if (isStarted) {
                AnimatedButton(
                    onClick = {
                        if (isRunning) {
                            reset(false)
                        } else {
                            reset(true)
                        }
                    },
                    modifier = Modifier
                        .background(color = Color.Transparent)
                        .width(100.dp)
                        .height(100.dp)
                        .padding(8.dp),
                ) {
                    Icon(
                        painter =
                            if (isRunning) painterResource(R.drawable.round_refresh_24)
                            else painterResource(R.drawable.round_stop_24),
                        contentDescription = null
                    )
                }
            } else {
                TextButton(
                    onClick = {

                    },
                    modifier = Modifier
                        .width(100.dp)
                        .height(100.dp)
                        .padding(8.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.round_donut_small_24),
                        contentDescription = null
                    )
                }
            }
            Button(
                onClick = if (isRunning && isStarted) pause else startResume,
                modifier = Modifier
                    .weight(1f)
                    .height(100.dp)
                    .padding(8.dp)
                    .alpha(alphaAnimation),
                enabled = isTimerDefined,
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
            if (isStarted) {
                AnimatedButton(
                    onClick = {
                        if (isEnded) {
                            reset(true)
                        } else {
                            addMinute()
                        }
                    },
                    modifier = Modifier
                        .width(100.dp)
                        .height(100.dp)
                        .padding(8.dp)
                ) {
                    Icon(
                        painter = painterResource(
                            if (isEnded) R.drawable.round_stop_24
                            else R.drawable.round_exposure_plus_1_24
                        ),
                        contentDescription = null
                    )
                }
            } else {
                TextButton(
                    onClick = {

                    },
                    modifier = Modifier
                        .width(100.dp)
                        .height(100.dp)
                        .padding(8.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.round_bookmark_24),
                        contentDescription = null
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun TimerScreenPreview() {
    AppTheme(2) {
        Scaffold { innerPadding ->
            FloatingPage(innerPadding) {
                TimerScreen(
                    elapsedTime = 0L,
                    isStarted = false,
                    isRunning = false,
                    isEnded = false,
                    startResume = { },
                    pause = { },
                    reset = { },
                    addMinute = { },
                    timerChars = "00:00:00".toCharArray(),
                    charIndex = 3,
                    textAppend = { },
                    textBackspace = { },
                    textNextField = { }
                )
            }
        }
    }
}