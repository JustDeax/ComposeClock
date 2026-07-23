package com.justdeax.composeclock.ui

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.justdeax.composeclock.R
import com.justdeax.composeclock.stopwatch.StopwatchClickAction

@Composable
fun StopwatchClickActionIcon(timeClickAction: Int) {
    if (timeClickAction != StopwatchClickAction.NONE.ordinal) {
        Icon(
            painter = painterResource(R.drawable.round_play_arrow_24),
            contentDescription = null
        )
    }
    Icon(
        painter = painterResource(
            StopwatchClickAction.entries[timeClickAction].idResource
        ),
        contentDescription = null
    )
}