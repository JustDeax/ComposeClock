package com.justdeax.composeclock.alarm

import android.content.Context
import android.icu.util.Calendar
import androidx.annotation.StringRes
import com.justdeax.composeclock.R
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

const val ACTION_ALARM_RINGING = "ACTION_ALARM_RING"
const val ALARM_ID = "ALARM_ID"

@Serializable
enum class Weekday(
    @StringRes val titleResource: Int,
    @StringRes val shortTitleResource: Int
) {
    @SerialName("MONDAY")
    MONDAY(
        titleResource = R.string.mon,
        shortTitleResource = R.string.d1
    ),

    @SerialName("TUESDAY")
    TUESDAY(
        titleResource = R.string.tue,
        shortTitleResource = R.string.d2
    ),

    @SerialName("WEDNESDAY")
    WEDNESDAY(
        titleResource = R.string.wed,
        shortTitleResource = R.string.d3
    ),

    @SerialName("THURSDAY")
    THURSDAY(
        titleResource = R.string.thu,
        shortTitleResource = R.string.d4
    ),

    @SerialName("FRIDAY")
    FRIDAY(
        titleResource = R.string.fri,
        shortTitleResource = R.string.d5
    ),

    @SerialName("SATURDAY")
    SATURDAY(
        titleResource = R.string.sat,
        shortTitleResource = R.string.d6
    ),

    @SerialName("SUNDAY")
    SUNDAY(
        titleResource = R.string.sun,
        shortTitleResource = R.string.d7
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
        val start = context.getString(sortedDays.first().titleResource)
        val end = context.getString(sortedDays.last().titleResource)
        "$start-$end"
    } else {
        sortedDays.joinToString(" ") { context.getString(it.titleResource) }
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