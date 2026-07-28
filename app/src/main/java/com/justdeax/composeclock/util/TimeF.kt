package com.justdeax.composeclock.util

import android.content.Context
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.justdeax.composeclock.R

@JvmInline
value class TimeF(val milliseconds: Long) {
    val seconds get() = (milliseconds / 1000 % 60).toInt()
    val minutes get() = (milliseconds / (1000 * 60) % 60).toInt()
    val hours get() = (milliseconds / (1000 * 60 * 60) % 24).toInt()
    val hundredths get() = ((milliseconds % 1000) / 10).toInt()

    val Int.pad get() = if (this < 10) "0$this" else this.toString()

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
        else "-" + TimeF(-milliseconds).toSeconds() + " "
    }

    companion object {
        fun fromCharsToMilliseconds(charArray: CharArray): Long {
            val chars = charArray
                .filter { it != ':' }
                .map { it.digitToInt() }

            val hours = chars[0] * 10 + chars[1]
            val minutes = chars[2] * 10 + chars[3]
            val seconds = chars[4] * 10 + chars[5]

            val totalSeconds = (hours * 3600) + (minutes * 60) + seconds
            return totalSeconds * 1000L
        }

        val Int.pad get() = if (this < 10) "0$this" else this.toString()

        fun toLocalizedMinutes(
            timeInMinutes: Int,
            is24HourFormat: Boolean
        ): AnnotatedString {
            val hours = (timeInMinutes / 60) % 24
            val minutes = timeInMinutes % 60

            return buildAnnotatedString {
                if (is24HourFormat) {
                    append("${hours.pad}:${minutes.pad}")
                } else {
                    var hours12 = hours % 12
                    if (hours12 == 0) hours12 = 12
                    append("$hours12:${minutes.pad}")
                    withStyle(style = SpanStyle(fontSize = 32.sp)) {
                        append(" " + if (hours >= 12) "pm" else "am")
                    }
                }
            }
        }
    }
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