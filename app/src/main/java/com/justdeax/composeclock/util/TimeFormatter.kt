package com.justdeax.composeclock.util

@JvmInline
value class Time(val milliseconds: Long) {
    val hours get() = milliseconds / 3600000
    val minutes get() = (milliseconds / 60000) % 60
    val seconds get() = (milliseconds / 1000) % 60
    val hundredths get() = (milliseconds % 1000) / 10

    fun Long.toTwoDigits() = if (this < 10) "0$this" else this.toString()

    fun cutToMilliseconds() = hundredths.toTwoDigits()

    fun cutToHours() = "${hours}h"

    fun toSecondsWithoutHours(): String {
        val result = when {
            hours > 0 -> "${minutes.toTwoDigits()}:${seconds.toTwoDigits()}"
            minutes > 0 -> "$minutes:${seconds.toTwoDigits()}"
            else -> "$seconds"
        }
        return result
    }

    fun toSecondsWithHours(): String {
        val result = when {
            hours > 0 -> "$hours:${minutes.toTwoDigits()}:${seconds.toTwoDigits()}"
            minutes > 0 -> "$minutes:${seconds.toTwoDigits()}"
            else -> "$seconds"
        }
        return result
    }

    fun toSecondsFull(): String {
        return if (hours > 0) {
            "$hours:${minutes.toTwoDigits()}:${seconds.toTwoDigits()}"
        } else {
            "$minutes:${seconds.toTwoDigits()}"
        }
    }

    fun toSecondsFullWithMilliseconds() = "${toSecondsFull()}.${cutToMilliseconds()}"
}