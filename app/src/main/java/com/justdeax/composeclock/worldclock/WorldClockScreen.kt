package com.justdeax.composeclock.worldclock

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.justdeax.composeclock.ui.FloatingStandardDoubleActionButton

@Composable
fun WorldClockScreen() {
    WorldClockScreenContent()
}

@Composable
fun WorldClockScreenContent() {
    Box(Modifier.fillMaxSize()) {
        FloatingStandardDoubleActionButton(
            modifier = Modifier
                .padding(bottom = 8.dp)
                .align(Alignment.BottomCenter),
            firstSize = 68.dp,
            secondsSize = 68.dp,
            firstAction = { },
            secondAction = { }
        )
    }
}

//@Preview(
//    showSystemUi = true
//)
//@Composable
//fun AlarmScreenPreview() {
//    ScreenPreview(
//        isPortrait = true,
//        title = stringResource(R.string.world_clock),
//        page = Page.WorldClock
//    ) {
//        WorldClockScreenContent(
//
//        )
//    }
//}