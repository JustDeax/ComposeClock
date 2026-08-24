package com.justdeax.composeclock.ui.dialog

import android.content.Context
import androidx.compose.runtime.Composable
import com.justdeax.composeclock.R
import com.justdeax.composeclock.util.SoundUtil

@Composable
fun AlarmSoundPickerDialog(
    currentUri: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    SoundPickerDialog(
        titleRes = R.string.choose_alarm_sound,
        presets = SoundUtil.ALARM_PRESETS,
        currentUri = currentUri,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

fun getArSound(context: Context, arSoundUri: String) = SoundUtil.getSoundName(context, arSoundUri)
