package com.justdeax.composeclock.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFTest {

    // =========================================================================
    // HAPPY PATH SCENARIOS
    // =========================================================================

    @Test
    fun timeF_validMilliseconds_calculatesHoursMinutesSecondsHundredthsCorrectly() {
        val millis = (1 * 3600 + 23 * 60 + 45) * 1000L + 670L
        val timeF = TimeF(millis)

        assertEquals(1, timeF.hours)
        assertEquals(23, timeF.minutes)
        assertEquals(45, timeF.seconds)
        assertEquals(67, timeF.hundredths)
    }

    @Test
    fun toSeconds_moreThanOneHour_includesHoursInFormattedString() {
        val timeF = TimeF(3_909_000L)
        val result = timeF.toSeconds()

        assertEquals("1:05:09", result)
    }

    @Test
    fun toSeconds_lessThanOneHour_formatsMinutesAndSecondsOnly() {
        val timeF = TimeF(303_000L)
        val result = timeF.toSeconds()

        assertEquals("5:03", result)
    }

    @Test
    fun toStopwatchFullTime_validMillis_returnsFormattedFullTimeWithHundredths() {
        val timeF = TimeF((2 * 60 + 15) * 1000L + 420L)
        val result = timeF.toStopwatchFullTime()

        assertEquals("2:15.42", result)
    }

    @Test
    fun fromTimerCharsToMilliseconds_validFormattedChars_returnsCorrectTotalMilliseconds() {
        val chars = "01:02:03"
        val totalMillis = TimeF.fromTimerCharsToMilliseconds(chars)

        assertEquals(3723000L, totalMillis)
    }

    @Test
    fun toLocalizedWorldClockTime_validTimeComponents_returnsFormattedString() {
        val result = TimeF.toLocalizedWorldClockTime(9, 5, 2)

        assertEquals("09:05:02", result)
    }

    // =========================================================================
    // EDGE CASES
    // =========================================================================

    @Test
    fun timeF_zeroMilliseconds_returnsAllZeroComponents() {
        val timeF = TimeF(0L)

        assertEquals(0, timeF.hours)
        assertEquals(0, timeF.minutes)
        assertEquals(0, timeF.seconds)
        assertEquals(0, timeF.hundredths)
        assertEquals("0:00", timeF.toSeconds())
        assertEquals("0:00.00", timeF.toStopwatchFullTime())
    }

    @Test
    fun toTimerSeconds_negativeMilliseconds_returnsMinusFormattedString() {
        val timeF = TimeF(-5000L)
        val result = timeF.toTimerSeconds()

        assertEquals("-0:05 ", result)
    }

    @Test
    fun fromTimerCharsToMilliseconds_zeroString_returnsZeroMilliseconds() {
        val chars = "00:00:00"
        val millis = TimeF.fromTimerCharsToMilliseconds(chars)

        assertEquals(0L, millis)
    }

    @Test
    fun cutToHundredths_singleDigitHundredths_returnsPaddedString() {
        val timeF = TimeF(50L)
        val hundredthsPadded = timeF.cutToHundredths()

        assertEquals("05", hundredthsPadded)
    }

    // =========================================================================
    // ERROR HANDLING
    // =========================================================================

    @Test
    fun fromTimerCharsToMilliseconds_insufficientDigits_returnsZero() {
        val chars = "12:3"
        val millis = TimeF.fromTimerCharsToMilliseconds(chars)

        assertEquals(0L, millis)
    }

    @Test
    fun fromTimerCharsToMilliseconds_emptyString_returnsZero() {
        val chars = ""
        val millis = TimeF.fromTimerCharsToMilliseconds(chars)

        assertEquals(0L, millis)
    }

    @Test
    fun fromTimerCharsToMilliseconds_stringWithLetters_ignoresNonDigitsAndParsesDigits() {
        val chars = "01a:02b:03c"
        val millis = TimeF.fromTimerCharsToMilliseconds(chars)

        assertEquals(3723000L, millis)
    }
}
