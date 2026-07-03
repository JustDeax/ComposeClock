package com.justdeax.composeclock.ui.page

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justdeax.composeclock.R
import com.justdeax.composeclock.ui.theme.AppTheme

@Composable
fun Stopwatch() {
    var isRunning by remember { mutableStateOf(false) }
    val additionalButtonSizeAnimation by animateIntAsState(
        targetValue = if (isRunning) 100 else 0,
        animationSpec = keyframes { durationMillis = 250 },
        label = ""
    )
    val stopButtonCornerAnimation by animateIntAsState(
        targetValue = if (isRunning) 99 else 24,
        animationSpec = keyframes { durationMillis = 250 },
        label = ""
    )
    val playButtonCornerAnimation by animateIntAsState(
        targetValue = if (isRunning) 99 else 24,
        animationSpec = keyframes { durationMillis = 250 },
        label = ""
    )
    val addLapButtonCornerAnimation by animateIntAsState(
        targetValue = if (isRunning) 99 else 24,
        animationSpec = keyframes { durationMillis = 250 },
        label = ""
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "00:00.00",
                style = TextStyle(
                    fontSize = 52.sp,
                    fontFamily = FontFamily.Monospace
                )
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
        ) {
            Button(
                onClick = {},
                modifier = Modifier
                    .width(additionalButtonSizeAnimation.dp)
                    .height(100.dp)
                    .padding(8.dp),
                shape = RoundedCornerShape(stopButtonCornerAnimation.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.round_stop_24),
                    contentDescription = null
                )
            }
            Button(
                onClick = {
                    isRunning = !isRunning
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
                onClick = {},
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
fun StopwatchPreview() {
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
                    Stopwatch()
                }
            }
        }
    }
}