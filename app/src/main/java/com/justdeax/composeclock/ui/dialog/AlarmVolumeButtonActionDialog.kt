package com.justdeax.composeclock.ui.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.justdeax.composeclock.R
import com.justdeax.composeclock.alarm.AlarmVolumeButtonAction

@Composable
fun AlarmVolumeButtonActionDialog(
    currentIndex: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    RadioDialog(
        title = stringResource(R.string.choose_volume_button_action),
        currentIndex = currentIndex,
        options = AlarmVolumeButtonAction.entries.map { stringResource(it.titleRes) }
            .toTypedArray(),
        onDismiss = onDismiss,
        onConfirm = { i -> onConfirm(i) }
    )
}
