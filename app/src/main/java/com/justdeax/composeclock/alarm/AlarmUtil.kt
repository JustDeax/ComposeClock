package com.justdeax.composeclock.alarm

import android.content.Context
import android.icu.util.Calendar
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.justdeax.composeclock.R
import com.justdeax.composeclock.util.SoundUtil
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.temporal.WeekFields
import java.util.Locale
import java.util.UUID

enum class AlarmAction {
    RINGING, DISMISS, SNOOZE, SET_ID, SET_NAME, SET_SNOOZE_LENGTH
}

enum class AlarmVolumeButtonAction(
    @StringRes val titleRes: Int
) {
    CONTROL_VOLUME(
        titleRes = R.string.control_volume
    ),
    SNOOZE(
        titleRes = R.string.snooze
    ),
    DISMISS(
        titleRes = R.string.dismiss
    ),
    NOTHING(
        titleRes = R.string.nothing
    )
}

@Immutable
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

@Immutable
@Serializable
data class Alarm(
    @SerialName("enabled")
    val enable: Boolean = true,
    @SerialName("name")
    val name: String = "",
    @SerialName("timeInMinutes")
    val timeInMinutes: Int = 0,
    @SerialName("weekdays")
    val weekdays: Set<Weekday> = emptySet(),
    @SerialName("soundUri")
    val soundUri: String = SoundUtil.ALARM_IS_RINGING,
    @SerialName("vibrate")
    val vibrate: Boolean = false,
    @SerialName("id")
    val id: String = UUID.randomUUID().toString()
)

fun Alarm.toLocalizedAlarmWeekdaysText(context: Context): String {
    if (weekdays.isEmpty()) {
        val word = context.getString(
            if (enable) AlarmScheduler.calculateNextDayRes(timeInMinutes, weekdays)
            else R.string.not_scheduled
        )
        return "$word   $name"
    } else {
        val systemOrder = getSortedWeekdays()
        val sortedDays = weekdays.sortedBy { systemOrder.indexOf(it) }
        val isContinuousSequence = sortedDays.size >= 3 && sortedDays.size == systemOrder.size ||
                (sortedDays.size >= 3 && sortedDays.zipWithNext().all { (a, b) ->
                    systemOrder.indexOf(b) == systemOrder.indexOf(a) + 1
                })
        val words = if (isContinuousSequence) {
            val start = context.getString(sortedDays.first().titleRes)
            val end = context.getString(sortedDays.last().titleRes)
            "$start-$end"
        } else {
            sortedDays.joinToString(" ") { context.getString(it.titleRes) }
        }
        return "$words   $name"
    }
}

fun getSortedWeekdays(): List<Weekday> {
    val firstDayOfWeek = WeekFields.of(Locale.getDefault()).firstDayOfWeek
    val firstWeekday = Weekday.valueOf(firstDayOfWeek.name)

    val days = Weekday.entries
    val shift = days.indexOf(firstWeekday)

    return days.drop(shift) + days.take(shift)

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