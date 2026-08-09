package com.justdeax.composeclock.ui.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.justdeax.composeclock.R
import com.justdeax.composeclock.stopwatch.StopwatchTapAction

@Composable
fun StopwatchTapTimeActionDialog(
    isPortrait: Boolean,
    currentIndex: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    RadioDialog(
        isPortrait = isPortrait,
        title = stringResource(R.string.change_tap_time_action),
        text = stringResource(R.string.change_tap_time_action_desc),
        currentIndex = currentIndex,
        options = StopwatchTapAction.entries.map { stringResource(it.titleRes) }
            .toTypedArray(),
        onDismiss = onDismiss,
        onConfirm = { i -> onConfirm(i) }
    )
}
