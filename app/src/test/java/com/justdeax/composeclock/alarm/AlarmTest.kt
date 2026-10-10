package com.justdeax.composeclock.alarm

import android.content.Context
import android.text.format.DateFormat
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

class AlarmTest {

    private val context: Context = mockk(relaxed = true)
    private val weekdaysOrder: WeekdaysOrder = WeekdaysOrder(Weekday.MONDAY.ordinal)

    @Before
    fun setUp() {
        mockkStatic(DateFormat::class)
        every { DateFormat.getBestDateTimePattern(any(), any()) } returns "d MMM"

        every { context.getString(Weekday.MONDAY.titleRes) } returns "Mon"
        every { context.getString(Weekday.TUESDAY.titleRes) } returns "Tue"
        every { context.getString(Weekday.WEDNESDAY.titleRes) } returns "Wed"
        every { context.getString(Weekday.THURSDAY.titleRes) } returns "Thu"
        every { context.getString(Weekday.FRIDAY.titleRes) } returns "Fri"
        every { context.getString(Weekday.SATURDAY.titleRes) } returns "Sat"
        every { context.getString(Weekday.SUNDAY.titleRes) } returns "Sun"
    }

    @After
    fun tearDown() {
        unmockkStatic(DateFormat::class)
        clearAllMocks()
    }

    // =========================================================================
    // HAPPY PATH SCENARIOS
    // =========================================================================

    @Test
    fun toLocalizedWeekdaysText_continuousWeekdays_returnsRangeFormat() {
        val alarm = Alarm(
            name = "Work",
            weekdays = setOf(Weekday.MONDAY, Weekday.TUESDAY, Weekday.WEDNESDAY)
        )
        val result = alarm.toLocalizedWeekdaysText(context, weekdaysOrder)

        assertEquals("Mon-Wed   Work", result)
        verify { context.getString(Weekday.MONDAY.titleRes) }
        verify { context.getString(Weekday.WEDNESDAY.titleRes) }
    }

    @Test
    fun toLocalizedWeekdaysText_nonContinuousWeekdays_returnsSpaceSeparatedDays() {
        val alarm = Alarm(
            name = "Gym",
            weekdays = setOf(Weekday.MONDAY, Weekday.FRIDAY)
        )
        val result = alarm.toLocalizedWeekdaysText(context, weekdaysOrder)

        assertEquals("Mon Fri   Gym", result)
    }

    @Test
    fun defaultAlarm_instantiation_hasDefaultValuesAndValidId() {
        val alarm = Alarm()

        assertEquals(true, alarm.enable)
        assertEquals("", alarm.name)
        assertEquals(0, alarm.timeInMinutes)
        assertEquals(emptySet<Weekday>(), alarm.weekdays)
        assertEquals(false, alarm.vibrate)
        assertNotNull(alarm.id)
    }

    // =========================================================================
    // EDGE CASES
    // =========================================================================

    @Test
    fun toLocalizedWeekdaysText_emptyWeekdays_formatsDateAndName() {
        val alarm = Alarm(
            name = "Doctor",
            weekdays = emptySet(),
            scheduledDay = LocalDate.of(2025, 5, 20)
        )
        val result = alarm.toLocalizedWeekdaysText(context, weekdaysOrder)

        assertNotNull(result)
        assertEquals(true, result.contains("Doctor"))
    }

    @Test
    fun toLocalizedWeekdaysText_singleWeekday_returnsSingleDayName() {
        val alarm = Alarm(
            name = "Weekly Sync",
            weekdays = setOf(Weekday.SUNDAY)
        )
        val result = alarm.toLocalizedWeekdaysText(context, weekdaysOrder)

        assertEquals("Sun   Weekly Sync", result)
    }

    @Test
    fun toLocalizedWeekdaysText_allSevenWeekdays_returnsFullContinuousRange() {
        val alarm = Alarm(
            name = "Daily Alarm",
            weekdays = Weekday.entries.toSet()
        )
        val result = alarm.toLocalizedWeekdaysText(context, weekdaysOrder)

        assertEquals("Mon-Sun   Daily Alarm", result)
    }

    // =========================================================================
    // ERROR HANDLING & BOUNDARIES
    // =========================================================================

    @Test
    fun toLocalizedWeekdaysText_emptyName_returnsWeekdaysWithTrailingSpaces() {
        val alarm = Alarm(
            name = "",
            weekdays = setOf(Weekday.MONDAY, Weekday.TUESDAY, Weekday.WEDNESDAY)
        )
        val result = alarm.toLocalizedWeekdaysText(context, weekdaysOrder)

        assertEquals("Mon-Wed   ", result)
    }

    @Test
    fun toLocalizedWeekdaysText_contextThrowsException_handlesGracefullyWhenMocked() {
        every { context.getString(Weekday.MONDAY.titleRes) } throws IllegalStateException("Resource not found")
        val alarm = Alarm(
            name = "Test",
            weekdays = setOf(Weekday.MONDAY)
        )

        try {
            alarm.toLocalizedWeekdaysText(context, weekdaysOrder)
            org.junit.Assert.fail("Expected IllegalStateException")
        } catch (e: IllegalStateException) {
            assertEquals("Resource not found", e.message)
        }
    }
}
