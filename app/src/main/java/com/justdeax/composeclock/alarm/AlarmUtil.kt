package com.justdeax.composeclock.alarm

import android.content.Context
import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.justdeax.composeclock.R
import com.justdeax.composeclock.util.SoundUtil
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.format.DateTimeFormatter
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
data class Alarm(
    @SerialName("enabled")
    val enable: Boolean = true,

    @SerialName("name")
    val name: String = "",

    @SerialName("scheduleText") @Serializable(with = LocalDateSerializer::class)
    val scheduledDay: LocalDate? = null,

    @SerialName("timeInMinutes")
    val timeInMinutes: Int = 0,

    @SerialName("weekdays")
    val weekdays: Set<Weekday> = emptySet(),

    @SerialName("selectedDay") @Serializable(with = LocalDateSerializer::class)
    val selectedDay: LocalDate? = null,

    @SerialName("soundUri")
    val soundUri: String = SoundUtil.ALARM_IS_RINGING,

    @SerialName("vibrate")
    val vibrate: Boolean = false,

    @SerialName("id")
    val id: String = UUID.randomUUID().toString()
) {
    private val spacing = "   "

    fun toLocalizedWeekdaysText(context: Context, weekdaysOrder: WeekdaysOrder): String {
        if (weekdays.isEmpty()) {
            val words = if (enable) {
                getFormattedStringFromDate(context, scheduledDay)
            } else {
                context.getString(R.string.not_scheduled)
            }
            return "$words$spacing$name"
        }

        val sortedDays = weekdays.sortedBy { weekdaysOrder.getOrder(it) }
        val count = sortedDays.size

        val firstOrder = weekdaysOrder.getOrder(sortedDays.first())
        val lastOrder = weekdaysOrder.getOrder(sortedDays.last())
        val isContinuous = count >= 3 && (lastOrder - firstOrder == count - 1)

        val words = if (isContinuous) {
            val start = context.getString(sortedDays.first().titleRes)
            val end = context.getString(sortedDays.last().titleRes)
            "$start-$end"
        } else {
            sortedDays.joinToString(" ") { context.getString(it.titleRes) }
        }

        return "$words$spacing$name"
    }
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

fun getFormattedStringFromDate(context: Context, date: LocalDate?): String {
    val today = LocalDate.now()
    return when {
        date == null -> context.getString(R.string.schedule_alarm)
        date.isEqual(today) -> context.getString(R.string.today)
        date.isEqual(today.plusDays(1)) -> context.getString(R.string.tomorrow)
        else -> {
            val currentLocale = Locale.getDefault()
            val pattern = DateFormat.getBestDateTimePattern(currentLocale, "MMMMd")
            val formatter = DateTimeFormatter.ofPattern(pattern, currentLocale)

            date.format(formatter)
        }
    }
}