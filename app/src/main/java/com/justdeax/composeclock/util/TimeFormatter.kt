package com.justdeax.composeclock.util

import kotlin.math.abs
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@Suppress("unused")
@JvmInline
value class TimeFormatter(val milliseconds: Long) : Comparable<TimeFormatter> {

    val isNegative: Boolean get() = milliseconds < 0
    val absMillis: Long get() = abs(milliseconds)

    val hours: Long get() = absMillis / 3_600_000L
    val minutes: Long get() = (absMillis / 60_000L) % 60
    val seconds: Long get() = (absMillis / 1_000L) % 60
    val hundredths: Long get() = (absMillis % 1_000L) / 10
    val millis: Long get() = absMillis % 1_000L

    val sign: String get() = if (isNegative) "-" else ""

    val Long.pad get() = if (this < 10) "0$this" else this.toString()

    fun toSeconds() = when {
        hours > 0 -> toHourMinutesSeconds()
        minutes > 0 -> toMinutesSeconds()
        else -> "$sign$seconds"
    }

    fun toSecondsFull() = when {
        hours > 0 -> toHourMinutesSeconds()
        minutes > 0 -> toMinutesSeconds()
        else -> "$sign${seconds.pad}"
    }

    fun toMinutesSeconds() = when {
        hours > 0 -> toHourMinutesSeconds()
        else -> "$sign$minutes:${seconds.pad}"
    }

    fun toMinutesSecondsFull() = when {
        hours > 0 -> toHourMinutesSecondsFull()
        else -> "$sign${minutes.pad}:${seconds.pad}"
    }

    fun toHourMinutesSeconds() = "$sign$hours:${minutes.pad}:${seconds.pad}"

    fun toHourMinutesSecondsFull() = "$sign${hours.pad}:${minutes.pad}:${seconds.pad}"

    operator fun plus(other: TimeFormatter) = TimeFormatter(this.milliseconds + other.milliseconds)
    operator fun minus(other: TimeFormatter) = TimeFormatter(this.milliseconds - other.milliseconds)

    override operator fun compareTo(other: TimeFormatter) =
        this.milliseconds.compareTo(other.milliseconds)

    fun toDuration() = milliseconds.milliseconds

    companion object {
        fun Duration.toTimeFormatter() = TimeFormatter(this.inWholeMilliseconds)
    }
}