package com.justdeax.composeclock.ui.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.justdeax.composeclock.R
import com.justdeax.composeclock.alarm.NULL_WEEKDAY
import com.justdeax.composeclock.alarm.Weekday
import com.justdeax.composeclock.alarm.WeekdaysOrder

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
    return if (arFirstWeekday == NULL_WEEKDAY) {
        Weekday.entries[WeekdaysOrder.getSystemFirstDayIndex()].titleRes
    } else {
        Weekday.entries[arFirstWeekday].titleRes
    }
}
