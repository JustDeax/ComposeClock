package com.justdeax.composeclock.alarm

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.justdeax.composeclock.ui.FloatingStandardDoubleActionButton

@Composable
fun AlarmScreen() {
    AlarmScreenContent()
}

@Composable
fun AlarmScreenContent() {
    Box(Modifier.fillMaxSize()) {
        FloatingStandardDoubleActionButton(
            modifier = Modifier
                .padding(8.dp)
                .align(Alignment.BottomEnd),
            firstSize = 68.dp,
            secondsSize = 64.dp,
            firstAction = {

            },
            secondAction = { }
        )
    }
}