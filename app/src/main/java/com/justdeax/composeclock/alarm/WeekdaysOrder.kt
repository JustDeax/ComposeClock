package com.justdeax.composeclock.alarm

import java.util.Calendar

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
