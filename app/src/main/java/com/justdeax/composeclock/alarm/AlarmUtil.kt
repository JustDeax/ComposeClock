package com.justdeax.composeclock.alarm

import android.content.Context
import com.justdeax.composeclock.R
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class Weekday {
    @SerialName("MONDAY")
    MONDAY,

    @SerialName("TUESDAY")
    TUESDAY,

    @SerialName("WEDNESDAY")
    WEDNESDAY,

    @SerialName("THURSDAY")
    THURSDAY,

    @SerialName("FRIDAY")
    FRIDAY,

    @SerialName("SATURDAY")
    SATURDAY,

    @SerialName("SUNDAY")
    SUNDAY
}

@Serializable
data class Alarm(
    @SerialName("enabled")
    val enabled: Boolean,
    @SerialName("name")
    val name: String,
    @SerialName("timeInMinutes")
    val timeInMinutes: Int,
    @SerialName("weekdays")
    val weekdays: Set<Weekday>,
    @SerialName("id")
    val id: String = UUID.randomUUID().toString()
)

fun Alarm.toLocalizedAlarmWords(context: Context): String {
    val days = this.weekdays
    if (days.isEmpty()) return "${context.getString(R.string.not_scheduled)}  ${this.name}"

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