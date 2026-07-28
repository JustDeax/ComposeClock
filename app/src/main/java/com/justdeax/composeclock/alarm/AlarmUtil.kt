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
    val weekdays: Set<Weekday>,
    val name: String = ""
)

fun Alarm.toLocalizedAlarmWords(context: Context): String {
    val days = this.weekdays
    if (days.isEmpty()) return "Not scheduled  ${this.name}"

    val sortedDays = days.sorted()
    val isContinuousSequence = sortedDays.size >= 3 && sortedDays.zipWithNext().all { (a, b) ->
        b.ordinal == a.ordinal + 1
    }
    val words = if (isContinuousSequence) {
        val start = context.getString(sortedDays.first().toStringRes())
        val end = context.getString(sortedDays.last().toStringRes())
        "$start-$end"
    } else {
        sortedDays.joinToString(" ") { context.getString(it.toStringRes()) }
    }
    return "$words  ${this.name}"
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