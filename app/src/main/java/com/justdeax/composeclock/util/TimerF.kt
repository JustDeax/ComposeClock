package com.justdeax.composeclock.util

@JvmInline
value class TimerF(val timerNumbers: IntArray) {
    fun toFString(): String {
        val c = timerNumbers
        return "${c[0]}${c[1]}:${c[2]}${c[3]}:${c[4]}${c[5]}"
    }

    fun toSeconds(): Int {
        val c = timerNumbers
        val hours = c[0] * 10 + c[1]
        val minutes = c[2] * 10 + c[3] + hours * 60
        val seconds = c[4] * 10 + c[5] + minutes * 60
        return seconds
    }
}