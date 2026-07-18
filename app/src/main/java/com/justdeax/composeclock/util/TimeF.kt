package com.justdeax.composeclock.util

@JvmInline
value class TimeF(val milliseconds: Long) {
    val hours get() = milliseconds / 3600000
    val minutes get() = (milliseconds / 60000) % 60
    val seconds get() = (milliseconds / 1000) % 60
    val hundredths get() = (milliseconds % 1000) / 10

    val Long.pad get() = if (this < 10) "0$this" else this.toString()

    fun cutToHundredths() = hundredths.pad

    fun cutToHours() = "$hours hours"

    fun toSeconds(): String {
        return if (hours > 0) "$hours:${minutes.pad}:${seconds.pad}"
        else "$minutes:${seconds.pad}"
    }

    fun toSecondsWithoutHours(): String {
        return if (hours > 0) "${minutes.pad}:${seconds.pad}."
        else "$minutes:${seconds.pad}."
    }

    fun toSecondsWithMilliseconds() = "${toSeconds()}.${cutToHundredths()}"

    fun toTimerSeconds(): String {
        return if (milliseconds >= 0) " ${TimeF(milliseconds + 999L).toSeconds()} "
        else "-" + TimeF(-milliseconds).toSeconds() + " "
    }

    fun toTimerWords(): String {
        val stringBuilder = StringBuilder()
        var appends = 0

        if (hours > 0) appends++
        if (minutes > 0) appends++
        if (seconds > 0) appends++

        if (appends > 1) {
            if (hours > 0) stringBuilder.append("${hours}h ")
            if (minutes > 0) stringBuilder.append("${minutes}m ")
            if (seconds > 0) stringBuilder.append("${seconds}s ")
        } else {
            stringBuilder.append(
                if (hours > 0) "$hours hours "
                else if (minutes > 0) "$minutes minutes "
                else if (seconds > 0) "$seconds seconds "
                else ""
            )
        }

        return stringBuilder.toString().trim()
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
    }
}