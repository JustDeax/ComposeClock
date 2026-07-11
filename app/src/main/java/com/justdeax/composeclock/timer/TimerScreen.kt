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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.justdeax.composeclock.ui.StopwatchButton
import com.justdeax.composeclock.ui.theme.AppTheme
import com.justdeax.composeclock.util.TimeF

@Composable
fun TimerScreen(
    elapsedTime: Long,
    isStarted: Boolean,
    isRunning: Boolean,
    start: () -> Unit,
    resume: () -> Unit,
    pause: () -> Unit,
    reset: () -> Unit,
    resetStop: () -> Unit,
    timerChars: CharArray,
    charIndex: Int,
    textAppend: (Char) -> Unit,
    textBackspace: () -> Unit,
    textNextField: () -> Unit
) {
    val timerText = remember(timerChars, elapsedTime) {
        if (isStarted) TimeF(elapsedTime).toSecondsFull()
        else timerChars.concatToString()
    }

    val numberButtonSizeAnimation by animateIntAsState(
        targetValue = if (isStarted) 0 else 380,
        animationSpec = keyframes { durationMillis = 500 },
        label = ""
    )
    val playButtonCornerAnimation by animateIntAsState(
        targetValue = if (isStarted) 99 else 18,
        animationSpec = keyframes { durationMillis = 200 },
        label = ""
    )
    val spacerPositionAnimation by animateFloatAsState(
        targetValue = charIndex.toFloat(),
        animationSpec = tween(200),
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

    val buttonModifier = Modifier
        .size(100.dp)
        .padding(8.dp)
    val smallButtonModifier = Modifier
        .width(100.dp)
        .height(80.dp)
        .padding(8.dp)

    val monospaceStyle = remember {
        TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
        )
    }
    val bigNumberStyle = TextStyle(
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
                .clickable {
                    if (!isRunning && !isStarted) {
                        start()
                    } else if (!isRunning) {
                        resume()
                    } else {
                        pause()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            val density = LocalDensity.current
            val calculatedFontSize = remember(density, maxWidth, timerText.length) {
                val containerWidthInSp = with(density) { maxWidth.toSp() }
                (containerWidthInSp.value / (timerText.length * 0.6f)).sp
            }
            val calculatedPanelSize = remember(maxWidth) { maxWidth / timerText.length }

            Column(Modifier.alpha(blinkAnimation)) {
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
        Column(Modifier.height(numberButtonSizeAnimation.dp)) {
            Row {
                AnimatedButton(
                    modifier = buttonModifier,
                    onClick = {
                        textAppend('1')
                    }
                ) {
                    Text(
                        text = "1",
                        style = bigNumberStyle
                    )
                }
                AnimatedButton(
                    modifier = buttonModifier,
                    onClick = {
                        textAppend('2')
                    }
                ) {
                    Text(
                        text = "2",
                        style = bigNumberStyle
                    )
                }
                AnimatedButton(
                    modifier = buttonModifier,
                    onClick = {
                        textAppend('3')
                    }
                ) {
                    Text(
                        text = "3",
                        style = bigNumberStyle
                    )
                }

            }
            Row {
                AnimatedButton(
                    modifier = buttonModifier,
                    onClick = {
                        textAppend('4')
                    }
                ) {
                    Text(
                        text = "4",
                        style = bigNumberStyle
                    )
                }
                AnimatedButton(
                    modifier = buttonModifier,
                    onClick = {
                        textAppend('5')
                    }
                ) {
                    Text(
                        text = "5",
                        style = bigNumberStyle
                    )
                }
                AnimatedButton(
                    modifier = buttonModifier,
                    onClick = {
                        textAppend('6')
                    }
                ) {
                    Text(
                        text = "6",
                        style = bigNumberStyle
                    )
                }
            }
            Row {
                AnimatedButton(
                    modifier = buttonModifier,
                    onClick = {
                        textAppend('7')
                    }
                ) {
                    Text(
                        text = "7",
                        style = bigNumberStyle
                    )
                }
                AnimatedButton(
                    modifier = buttonModifier,
                    onClick = {
                        textAppend('8')
                    }
                ) {
                    Text(
                        text = "8",
                        style = bigNumberStyle
                    )
                }
                AnimatedButton(
                    modifier = buttonModifier,
                    onClick = {
                        textAppend('9')
                    }
                ) {
                    Text(
                        text = "9",
                        style = bigNumberStyle
                    )
                }
            }
            Row {
                AnimatedButton(
                    modifier = smallButtonModifier,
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
                    modifier = smallButtonModifier,
                    onClick = {
                        textAppend('0')
                    }
                ) {
                    Text(
                        text = "0",
                        style = bigNumberStyle
                    )
                }
                AnimatedButton(
                    modifier = smallButtonModifier,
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
                        resetStop()
                    },
                    modifier = Modifier
                        .width(100.dp)
                        .height(100.dp)
                        .padding(8.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.round_stop_24),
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

            StopwatchButton(
                onClick = {
                    if (!isRunning && !isStarted) {
                        start()
                    } else if (!isRunning) {
                        resume()
                    } else {
                        pause()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(100.dp)
                    .padding(8.dp),
                roundedCorner = playButtonCornerAnimation.dp,
                idResource =
                    if (isRunning) R.drawable.round_pause_24
                    else R.drawable.round_play_arrow_24,
                description = null
            )
            if (isStarted) {
                AnimatedButton(
                    onClick = {
                        reset()
                    },
                    modifier = Modifier
                        .width(100.dp)
                        .height(100.dp)
                        .padding(8.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.round_refresh_24),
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
                    start = { },
                    resume = { },
                    pause = { },
                    reset = { },
                    resetStop = { },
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