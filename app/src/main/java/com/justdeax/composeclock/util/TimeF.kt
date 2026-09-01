package com.justdeax.composeclock.util

import android.content.Context
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em
import com.justdeax.composeclock.R
import com.justdeax.composeclock.ui.VolumeOffFontFamily

@JvmInline
value class TimeF(val milliseconds: Long) {
    val seconds get() = (milliseconds / 1000 % 60).toInt()
    val minutes get() = (milliseconds / (1000 * 60) % 60).toInt()
    val hours get() = (milliseconds / (1000 * 60 * 60)).toInt()
    val hundredths get() = ((milliseconds % 1000) / 10).toInt()

    fun cutToHundredths() = hundredths.pad

    fun toSeconds(): String {
        return if (hours > 0) "$hours:${minutes.pad}:${seconds.pad}"
        else "$minutes:${seconds.pad}"
    }

    fun toStopwatchSeconds(): String {
        return if (hours > 0) "${minutes.pad}:${seconds.pad}."
        else "$minutes:${seconds.pad}."
    }

    fun toStopwatchFullTime() = "${toSeconds()}.${cutToHundredths()}"

    fun toTimerSeconds(): String {
        return if (milliseconds >= 0) " ${TimeF(milliseconds + 999L).toSeconds()} "
        else "-${TimeF(-milliseconds).toSeconds()} "
    }

    companion object {
        val Int.pad get() = if (this < 10) "0$this" else this.toString()

        fun toLocalizedTime(
            hour: Int,
            minute: Int,
            is24Hour: Boolean
        ): AnnotatedString {
            return buildAnnotatedString {
                if (is24Hour) {
                    append("${hour.pad}:${minute.pad}")
                } else {
                    var hours12 = hour % 12
                    if (hours12 == 0) hours12 = 12
                    append("${hours12.pad}:${minute.pad}")
                    withStyle(style = SpanStyle(fontSize = 0.7.em)) {
                        append(" " + if (hour >= 12) "pm" else "am")
                    }
                }
            }
        }

        fun toLocalizedAlarmTime(
            timeInMinutes: Int,
            is24Hour: Boolean,
            silentMode: Boolean
        ): AnnotatedString {
            val hour = (timeInMinutes / 60) % 24
            val minute = timeInMinutes % 60

            return buildAnnotatedString {
                append(toLocalizedTime(hour, minute, is24Hour))

                if (silentMode) withStyle(
                    style = SpanStyle(
                        fontFamily = VolumeOffFontFamily,
                        fontSize = 0.5.em
                    )
                ) {
                    append(" ")
                    append("\uE04F")
                }
            }
        }

        fun fromTimerCharsToMilliseconds(chars: String): Long {
            val digits = chars
                .filter { it.isDigit() }
                .map { it.digitToInt() }

            if (digits.size < 6) return 0L

            val hours = digits[0] * 10 + digits[1]
            val minutes = digits[2] * 10 + digits[3]
            val seconds = digits[4] * 10 + digits[5]

            val totalSeconds = (hours * 3600) + (minutes * 60) + seconds
            return totalSeconds * 1000L
        }

        fun toLocalizedWorldClockTime(
            hour: Int,
            minute: Int,
            second: Int,
            is24Hour: Boolean
        ): AnnotatedString {
            return buildAnnotatedString {
                if (is24Hour) {
                    append("${hour.pad}:${minute.pad}:${second.pad}")
                } else {
                    var hours12 = hour % 12
                    if (hours12 == 0) hours12 = 12
                    append("${hours12.pad}:${minute.pad}:${second.pad}")
                    withStyle(style = SpanStyle(fontSize = 0.7.em)) {
                        append("\n" + if (hour >= 12) "pm" else "am")
                    }
                }
            }
        }
    }
}

fun TimeF.toLocalizedAlarmElapsedTime(context: Context): String {
    val res = context.resources
    val stringBuilder = StringBuilder()
    val days = (milliseconds / (1000 * 60 * 60 * 24)).toInt()
    val hours24 = hours % 24

    if (days > 0) {
        stringBuilder.append(res.getQuantityString(R.plurals.days, days, days))
        stringBuilder.append(" ")
    }
    if (hours24 > 0) {
        stringBuilder.append(res.getQuantityString(R.plurals.hours, hours24, hours24))
        stringBuilder.append(" ")
    }
    if (minutes > 0) {
        stringBuilder.append(res.getQuantityString(R.plurals.minutes, minutes, minutes))
        stringBuilder.append(" ")
    }
    if (stringBuilder.toString().isEmpty()) {
        stringBuilder.append(res.getQuantityString(R.plurals.seconds, seconds, seconds))
        stringBuilder.append(" ")
    }
    return res.getString(
        R.string.time_left_until_alarm_value,
        stringBuilder.toString().trimEnd()
    )
}

fun TimeF.toLocalizedTimerWords(context: Context): String {
    val res = context.resources
    val parts = mutableListOf<String>()

    if (hours > 0) parts.add(hours.toString())
    if (minutes > 0) parts.add(minutes.toString())
    if (seconds > 0) parts.add(seconds.toString())

    return if (parts.size > 1) {
        val stringBuilder = StringBuilder()
        if (hours > 0) stringBuilder.append(res.getString(R.string.h_, hours))
        if (minutes > 0) stringBuilder.append(res.getString(R.string.m_, minutes))
        if (seconds > 0) stringBuilder.append(res.getString(R.string.s_, seconds))
        stringBuilder.toString().trimEnd()
    } else {
        when {
            hours > 0 -> res.getQuantityString(R.plurals.hours, hours, hours)
            minutes > 0 -> res.getQuantityString(R.plurals.minutes, minutes, minutes)
            seconds > 0 -> res.getQuantityString(R.plurals.seconds, seconds, seconds)
            else -> ""
        }
    }
}

fun TimeF.toLocalizedStopwatchHours(context: Context): String? {
    val res = context.resources
    return if (hours != 0) res.getQuantityString(R.plurals.hours, hours, hours)
    else null
}
