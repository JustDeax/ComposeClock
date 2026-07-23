package com.justdeax.composeclock.ui.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.justdeax.composeclock.R
import com.justdeax.composeclock.stopwatch.StopwatchClickAction

@Composable
fun TimeClickActionDialog(
    isPortrait: Boolean,
    currentIndex: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    RadioDialog(
        isPortrait = isPortrait,
        title = stringResource(R.string.change_time_click_action),
        text = stringResource(R.string.change_time_click_action_desc),
        currentIndex = currentIndex,
        options = StopwatchClickAction.entries.map { stringResource(it.titleResource) }
            .toTypedArray(),
        onDismiss = onDismiss,
        onConfirm = { i -> onConfirm(i) }
    )
}