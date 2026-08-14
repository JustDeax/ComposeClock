package com.justdeax.composeclock.ui.dialog

import android.content.Context
import androidx.compose.runtime.Composable
import com.justdeax.composeclock.R
import com.justdeax.composeclock.util.SoundUtil

@Composable
fun TimerSoundPickerDialog(
    isPortrait: Boolean,
    currentUri: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    SoundPickerDialog(
        isPortrait = isPortrait,
        titleRes = R.string.choose_timer_sound,
        presets = SoundUtil.TIMER_PRESETS,
        currentUri = currentUri,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

fun getTmSound(context: Context, tmSoundUri: String) = SoundUtil.getSoundName(context, tmSoundUri)
