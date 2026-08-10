package com.justdeax.composeclock.alarm

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.justdeax.composeclock.R
import com.justdeax.composeclock.util.SoundUtil
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.Calendar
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

const val NULL_WEEKDAY = -1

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

fun Alarm.toLocalizedAlarmWeekdaysText(
    context: Context,
    order: WeekdaysOrder
): String {
    if (weekdays.isEmpty()) {
        val wordRes = if (enable) {
            AlarmScheduler.calculateNextDayRes(timeInMinutes, weekdays)
        } else {
            R.string.not_scheduled
        }
        return "${context.getString(wordRes)}   $name"
    }

    val count = weekdays.size

    val sortedBuffer = arrayOfNulls<Weekday>(7)
    for (day in weekdays) {
        sortedBuffer[order.getOrder(day)] = day
    }

    val sortedDays = arrayOfNulls<Weekday>(count)
    var writeIdx = 0
    var startIdxInWeek = -1

    for (i in 0 until 7) {
        val day = sortedBuffer[i]
        if (day != null) {
            if (startIdxInWeek == -1) startIdxInWeek = i
            sortedDays[writeIdx++] = day
        }
    }

    val lastIdxInWeek = startIdxInWeek + count - 1
    val isContinuous = count >= 3 && lastIdxInWeek < 7 && sortedBuffer[lastIdxInWeek] != null

    val words = if (isContinuous) {
        val start = context.getString(sortedDays[0]!!.titleRes)
        val end = context.getString(sortedDays[count - 1]!!.titleRes)
        "$start-$end"
    } else {
        buildString {
            for (i in 0 until count) {
                append(context.getString(sortedDays[i]!!.titleRes))
                if (i < count - 1) append(' ')
            }
        }
    }

    return "$words   $name"
}

class WeekdaysOrder(val firstDayIndex: Int) {
    val dayOrders = IntArray(7)

    init {
        val startIndex =
            if (firstDayIndex == NULL_WEEKDAY) getSystemFirstDayIndex()
            else firstDayIndex

        for (i in 0 until 7) {
            dayOrders[(startIndex + i) % 7] = i
        }
    }

    @Suppress("NOTHING_TO_INLINE")
    inline fun getOrder(weekday: Weekday): Int = dayOrders[weekday.ordinal]

    fun getSortedWeekdays(): List<Weekday> {
        val entries = Weekday.entries
        val index =
            if (firstDayIndex == NULL_WEEKDAY) getSystemFirstDayIndex() else firstDayIndex
        return List(7) { i -> entries[(index + i) % 7] }
    }

    companion object {
        fun getSystemFirstDayIndex(): Int {
            return when (Calendar.getInstance().firstDayOfWeek) {
                Calendar.MONDAY -> Weekday.MONDAY
                Calendar.TUESDAY -> Weekday.TUESDAY
                Calendar.WEDNESDAY -> Weekday.WEDNESDAY
                Calendar.THURSDAY -> Weekday.THURSDAY
                Calendar.FRIDAY -> Weekday.FRIDAY
                Calendar.SATURDAY -> Weekday.SATURDAY
                Calendar.SUNDAY -> Weekday.SUNDAY
                else -> Weekday.MONDAY
            }.ordinal
        }
    }
}