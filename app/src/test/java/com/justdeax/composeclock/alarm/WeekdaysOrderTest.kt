package com.justdeax.composeclock.alarm

import org.junit.Assert.assertEquals
import org.junit.Test

class WeekdaysOrderTest {

    // =========================================================================
    // HAPPY PATH SCENARIOS
    // =========================================================================

    @Test
    fun getOrder_firstDayMonday_returnsZeroIndexForMonday() {
        val weekdaysOrder = WeekdaysOrder(Weekday.MONDAY.ordinal)
        val mondayOrder = weekdaysOrder.getOrder(Weekday.MONDAY)
        val tuesdayOrder = weekdaysOrder.getOrder(Weekday.TUESDAY)

        assertEquals(0, mondayOrder)
        assertEquals(1, tuesdayOrder)
    }

    @Test
    fun getSortedWeekdays_firstDayMonday_returnsDaysStartingWithMonday() {
        val weekdaysOrder = WeekdaysOrder(Weekday.MONDAY.ordinal)
        val sortedDays = weekdaysOrder.getSortedWeekdays()

        val expected = listOf(
            Weekday.MONDAY,
            Weekday.TUESDAY,
            Weekday.WEDNESDAY,
            Weekday.THURSDAY,
            Weekday.FRIDAY,
            Weekday.SATURDAY,
            Weekday.SUNDAY
        )
        assertEquals(expected, sortedDays)
    }

    @Test
    fun getSortedWeekdays_firstDaySunday_returnsDaysStartingWithSunday() {
        val weekdaysOrder = WeekdaysOrder(Weekday.SUNDAY.ordinal)
        val sortedDays = weekdaysOrder.getSortedWeekdays()
        val expected = listOf(
            Weekday.SUNDAY,
            Weekday.MONDAY,
            Weekday.TUESDAY,
            Weekday.WEDNESDAY,
            Weekday.THURSDAY,
            Weekday.FRIDAY,
            Weekday.SATURDAY
        )

        assertEquals(expected, sortedDays)
    }

    // =========================================================================
    // EDGE CASES
    // =========================================================================

    @Test
    fun weekdaysOrder_nullWeekdayConstant_fallsBackToSystemFirstDayIndex() {
        val weekdaysOrder = WeekdaysOrder(NULL_WEEKDAY)
        val sortedDays = weekdaysOrder.getSortedWeekdays()

        assertEquals(7, sortedDays.size)
    }

    @Test
    fun getOrder_lastDayInOrder_returnsIndexSix() {
        val weekdaysOrder = WeekdaysOrder(Weekday.WEDNESDAY.ordinal)
        val tuesdayOrder = weekdaysOrder.getOrder(Weekday.TUESDAY)

        assertEquals(6, tuesdayOrder)
    }
}
