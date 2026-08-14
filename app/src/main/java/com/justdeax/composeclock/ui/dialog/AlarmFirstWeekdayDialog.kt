package com.justdeax.composeclock.ui.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.justdeax.composeclock.R
import com.justdeax.composeclock.alarm.Weekday

@Composable
fun AlarmFirstWeekdayDialog(
    isPortrait: Boolean,
    currentIndex: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    RadioDialog(
        isPortrait = isPortrait,
        title = stringResource(R.string.choose_first_weekday),
        currentIndex = currentIndex,
        options = Weekday.entries.map { stringResource(it.titleRes) }.toTypedArray(),
        onDismiss = onDismiss,
        onConfirm = { i -> onConfirm(i) }
    )
}

fun getArFirstWeekday(arFirstWeekday: Int): Int {
    val entries = Weekday.entries

    return if (arFirstWeekday in entries.indices) {
        entries[arFirstWeekday].titleRes
    } else {
        R.string.unknown
    }
}
