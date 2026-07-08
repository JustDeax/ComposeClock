package com.justdeax.composeclock.timer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justdeax.composeclock.R
import com.justdeax.composeclock.ui.FloatingPage
import com.justdeax.composeclock.ui.theme.AppTheme
import com.justdeax.composeclock.util.TimerF

@Composable
fun TimerScreen(
    //append()
    //index
) {
    val timerNumbers = remember { IntArray(6) }
    val timerStringSize = remember { timerNumbers.size + 2 }
    var index by remember { mutableIntStateOf(0) }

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

    fun append(int: Int) {
        timerNumbers[index] = int
        index++
        if (index == timerNumbers.lastIndex) {
            index = 0
        }
    }

    fun backspace() {
        index--
        if (index == -1) {
            index = timerNumbers.lastIndex
        }
        timerNumbers[index] = 0
    }

    fun nextField() {
        if (index % 2 == 0) {
            index += 2
        } else {
            index += 3
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            val density = LocalDensity.current
            val calculatedFontSize = remember(density, maxWidth, timerStringSize) {
                val containerWidthInSp = with(density) { maxWidth.toSp() }
                (containerWidthInSp.value / (timerStringSize * 0.6f)).sp
            }
            val calculatedPanelSize = remember(maxWidth) { maxWidth / timerStringSize }

            Column {
                Text(
                    text = TimerF(timerNumbers).toFString(),
                    fontSize = calculatedFontSize,
                    style = monospaceStyle,
                    maxLines = 1,
                    softWrap = false
                )

                Spacer(
                    modifier = Modifier
                        .padding(start = calculatedPanelSize * index)
                        .width(calculatedPanelSize)
                        .height(6.dp)
                        .background(MaterialTheme.colorScheme.onBackground)
                )
            }
        }
        Column(Modifier.padding(8.dp)) {
            Row {
                Button(
                    modifier = buttonModifier,
                    onClick = {
                        append(1)
                    }
                ) {
                    Text(
                        text = "1",
                        style = bigNumber
                    )
                }
                Button(
                    modifier = buttonModifier,
                    onClick = {
                        append(2)
                    }
                ) {
                    Text(
                        text = "2",
                        style = bigNumber
                    )
                }
                Button(
                    modifier = buttonModifier,
                    onClick = {
                        append(3)
                    }
                ) {
                    Text(
                        text = "3",
                        style = bigNumber
                    )
                }

            }
            Row {
                Button(
                    modifier = buttonModifier,
                    onClick = {
                        append(4)
                    }
                ) {
                    Text(
                        text = "4",
                        style = bigNumber
                    )
                }
                Button(
                    modifier = buttonModifier,
                    onClick = {
                        append(5)
                    }
                ) {
                    Text(
                        text = "5",
                        style = bigNumber
                    )
                }
                Button(
                    modifier = buttonModifier,
                    onClick = {
                        append(6)
                    }
                ) {
                    Text(
                        text = "6",
                        style = bigNumber
                    )
                }
            }
            Row {
                Button(
                    modifier = buttonModifier,
                    onClick = {
                        append(7)
                    }
                ) {
                    Text(
                        text = "7",
                        style = bigNumber
                    )
                }
                Button(
                    modifier = buttonModifier,
                    onClick = {
                        append(8)
                    }
                ) {
                    Text(
                        text = "8",
                        style = bigNumber
                    )
                }
                Button(
                    modifier = buttonModifier,
                    onClick = {
                        append(9)
                    }
                ) {
                    Text(
                        text = "9",
                        style = bigNumber
                    )
                }
            }
            Row {
                Button(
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
                Button(
                    modifier = smallButtonModifier,
                    onClick = {
                        append(0)
                    }
                ) {
                    Text(
                        text = "0",
                        style = bigNumber
                    )
                }
                Button(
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
            Row {
                Button(
                    modifier = buttonModifier,
                    onClick = {

                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.round_donut_small_24),
                        contentDescription = null
                    )
                }
                Button(
                    modifier = buttonModifier,
                    onClick = {

                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.round_bookmark_24),
                        contentDescription = null
                    )
                }
                Button(
                    modifier = buttonModifier,
                    onClick = {

                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.round_play_arrow_24),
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
    AppTheme(0) {
        Scaffold { innerPadding ->
            FloatingPage(innerPadding) {
                TimerScreen(

                )
            }
        }
    }
}