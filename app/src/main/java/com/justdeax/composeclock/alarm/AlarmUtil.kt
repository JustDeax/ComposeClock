package com.justdeax.composeclock.alarm

import android.content.Context
import com.justdeax.composeclock.R

enum class Weekday {
    MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY
}

data class Alarm(
    val id: Int,
    val enabled: Boolean,
    val timeInMinutes: Int,
    val weekdays: Set<Weekday>
)

fun Set<Weekday>.toLocalizedAlarmWords(context: Context): String {
    if (this.isEmpty()) return "Not scheduled"

    val sortedDays = this.sorted()

    val isContinuousSequence = sortedDays.size >= 3 && sortedDays.zipWithNext().all { (a, b) ->
        b.ordinal == a.ordinal + 1
    }

    return if (isContinuousSequence) {
        val start = context.getString(sortedDays.first().toStringRes())
        val end = context.getString(sortedDays.last().toStringRes())
        "$start-$end"
    } else {
        sortedDays.joinToString(" ") { context.getString(it.toStringRes()) }
    }
}

fun Weekday.toStringRes(): Int = when (this) {
    Weekday.MONDAY -> R.string.mon
    Weekday.TUESDAY -> R.string.tue
    Weekday.WEDNESDAY -> R.string.wed
    Weekday.THURSDAY -> R.string.thu
    Weekday.FRIDAY -> R.string.fri
    Weekday.SATURDAY -> R.string.sat
    Weekday.SUNDAY -> R.string.sun
}