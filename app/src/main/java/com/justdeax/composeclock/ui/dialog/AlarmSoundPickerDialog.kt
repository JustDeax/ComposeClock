package com.justdeax.composeclock.ui.dialog

import androidx.compose.runtime.Composable
import com.justdeax.composeclock.R
import com.justdeax.composeclock.util.SoundUtil

@Composable
fun AlarmSoundPickerDialog(
    isPortrait: Boolean,
    currentUri: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    SoundPickerDialog(
        isPortrait = isPortrait,
        titleRes = R.string.choose_alarm_sound,
        presets = SoundUtil.ALARM_PRESETS,
        currentUri = currentUri,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}