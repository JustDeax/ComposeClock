package com.justdeax.composeclock.alarm

import android.content.Context
import android.icu.util.Calendar
import androidx.annotation.StringRes
import com.justdeax.composeclock.R
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

const val ACTION_ALARM_RINGING = "ACTION_ALARM_RING"
const val ACTION_ALARM_DISMISS = "ACTION_ALARM_DISMISS"
const val ACTION_ALARM_SNOOZE = "ACTION_ALARM_SNOOZE"
const val ALARM_ID = "ALARM_ID"

@Serializable
enum class Weekday(
    @StringRes val titleRes: Int,
    @StringRes val shortTitleRes: Int
) {
    @SerialName("MONDAY")
    MONDAY(
        titleRes = R.string.mon,
        shortTitleRes = R.string.d1
    ),

    @SerialName("TUESDAY")
    TUESDAY(
        titleRes = R.string.tue,
        shortTitleRes = R.string.d2
    ),

    @SerialName("WEDNESDAY")
    WEDNESDAY(
        titleRes = R.string.wed,
        shortTitleRes = R.string.d3
    ),

    @SerialName("THURSDAY")
    THURSDAY(
        titleRes = R.string.thu,
        shortTitleRes = R.string.d4
    ),

    @SerialName("FRIDAY")
    FRIDAY(
        titleRes = R.string.fri,
        shortTitleRes = R.string.d5
    ),

    @SerialName("SATURDAY")
    SATURDAY(
        titleRes = R.string.sat,
        shortTitleRes = R.string.d6
    ),

    @SerialName("SUNDAY")
    SUNDAY(
        titleRes = R.string.sun,
        shortTitleRes = R.string.d7
    )
}

@Serializable
data class Alarm(
    @SerialName("enabled")
    val enable: Boolean,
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
        val start = context.getString(sortedDays.first().titleRes)
        val end = context.getString(sortedDays.last().titleRes)
        "$start-$end"
    } else {
        sortedDays.joinToString(" ") { context.getString(it.titleRes) }
    }
    return "$words  ${this.name}"
}

@StringRes
fun getGreetingResource(): Int {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 4..11 -> R.string.good_morning
        in 12..16 -> R.string.good_afternoon
        in 17..22 -> R.string.good_evening
        else -> R.string.good_night
    }
}