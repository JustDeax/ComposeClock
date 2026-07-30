package com.justdeax.composeclock.worldclock

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.justdeax.composeclock.R
import com.justdeax.composeclock.alarm.Alarm
import com.justdeax.composeclock.alarm.AlarmScreenContent
import com.justdeax.composeclock.alarm.Weekday
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.ui.FloatingStandardDoubleActionButton
import com.justdeax.composeclock.ui.ScreenPreview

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

@Preview(
    showSystemUi = true
)
@Composable
fun AlarmScreenPreview() {
    ScreenPreview(
        isPortrait = true,
        title = stringResource(R.string.world_clock),
        page = Page.WorldClock
    ) {
        WorldClockScreenContent(

        )
    }
}