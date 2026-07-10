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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

@Composable
fun TimerScreen(
    //append()
    //index
) {
    val timerText = remember { "00:00:00".toCharArray() }
    var index by remember { mutableIntStateOf(3) }

    var isStarted by remember { mutableStateOf(false) }
    var isRunning by remember { mutableStateOf(false) }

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
        targetValue = index.toFloat(),
        animationSpec = tween(200),
        label = ""
    )
    val blinkAnimation = if (false) {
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
    val bigNumber = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp
    )

    fun append(char: Char) {
        timerText[index] = char

        if (index == timerText.lastIndex) {
            index = 0
        } else if (timerText[index + 1] == ':') {
            index += 2
        } else {
            index++
        }
    }

    fun backspace() {
        if (index == 0) {
            index = timerText.lastIndex
        } else if (timerText[index - 1] == ':') {
            index -= 2
        } else {
            index--
        }

        timerText[index] = '0'
    }

    fun nextField() {
        if (index == timerText.lastIndex || index == timerText.lastIndex - 1) {
            index = 0
        } else if (timerText[index + 1] == ':') {
            index += 2
        } else {
            index += 3
        }
    }

    fun CharArray.toSeconds(): Int {
        val a = this
            .filter { it != ':' }
            .map { it.digitToInt() }

        val hours = a[1] * 10 + a[2]
        val minutes = a[4] * 10 + a[5] + hours * 60
        val seconds = a[7] * 10 + a[8] + minutes * 60

        return seconds
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .padding(18.dp),
            contentAlignment = Alignment.Center
        ) {
            val density = LocalDensity.current
            val calculatedFontSize = remember(density, maxWidth, timerText.size) {
                val containerWidthInSp = with(density) { maxWidth.toSp() }
                (containerWidthInSp.value / (timerText.size * 0.6f)).sp
            }
            val calculatedPanelSize = remember(maxWidth) { maxWidth / timerText.size }

            Column(Modifier.alpha(blinkAnimation)) {
                Text(
                    text = timerText.concatToString(),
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
                        append('1')
                    }
                ) {
                    Text(
                        text = "1",
                        style = bigNumber
                    )
                }
                AnimatedButton(
                    modifier = buttonModifier,
                    onClick = {
                        append('2')
                    }
                ) {
                    Text(
                        text = "2",
                        style = bigNumber
                    )
                }
                AnimatedButton(
                    modifier = buttonModifier,
                    onClick = {
                        append('3')
                    }
                ) {
                    Text(
                        text = "3",
                        style = bigNumber
                    )
                }

            }
            Row {
                AnimatedButton(
                    modifier = buttonModifier,
                    onClick = {
                        append('4')
                    }
                ) {
                    Text(
                        text = "4",
                        style = bigNumber
                    )
                }
                AnimatedButton(
                    modifier = buttonModifier,
                    onClick = {
                        append('5')
                    }
                ) {
                    Text(
                        text = "5",
                        style = bigNumber
                    )
                }
                AnimatedButton(
                    modifier = buttonModifier,
                    onClick = {
                        append('6')
                    }
                ) {
                    Text(
                        text = "6",
                        style = bigNumber
                    )
                }
            }
            Row {
                AnimatedButton(
                    modifier = buttonModifier,
                    onClick = {
                        append('7')
                    }
                ) {
                    Text(
                        text = "7",
                        style = bigNumber
                    )
                }
                AnimatedButton(
                    modifier = buttonModifier,
                    onClick = {
                        append('8')
                    }
                ) {
                    Text(
                        text = "8",
                        style = bigNumber
                    )
                }
                AnimatedButton(
                    modifier = buttonModifier,
                    onClick = {
                        append('9')
                    }
                ) {
                    Text(
                        text = "9",
                        style = bigNumber
                    )
                }
            }
            Row {
                AnimatedButton(
                    modifier = smallButtonModifier,
                    onClick = {
                        backspace()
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
                        append('0')
                    }
                ) {
                    Text(
                        text = "0",
                        style = bigNumber
                    )
                }
                AnimatedButton(
                    modifier = smallButtonModifier,
                    onClick = {
                        nextField()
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
                    if (isRunning && isStarted) {
                        isRunning = false
                        isStarted = false
                    } else {
                        isRunning = true
                        isStarted = true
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

                )
            }
        }
    }
}