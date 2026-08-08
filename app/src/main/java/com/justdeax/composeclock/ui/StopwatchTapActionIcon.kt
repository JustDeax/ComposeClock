package com.justdeax.composeclock.ui

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.justdeax.composeclock.R
import com.justdeax.composeclock.stopwatch.StopwatchTapAction

@Composable
fun StopwatchTapActionIcon(tapTimeAction: Int) {
    if (tapTimeAction != StopwatchTapAction.NONE.ordinal) {
        Icon(
            painter = painterResource(R.drawable.round_play_arrow_24),
            contentDescription = null
        )
    }
    Icon(
        painter = painterResource(
            StopwatchTapAction.entries[tapTimeAction].drawRes
        ),
        contentDescription = null
    )
}
