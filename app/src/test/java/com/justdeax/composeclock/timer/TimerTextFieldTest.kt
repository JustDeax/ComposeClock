package com.justdeax.composeclock.timer

import app.cash.turbine.test
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class TimerTextFieldTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var timerTextField: TimerTextField

    @Before
    fun setUp() {
        timerTextField = TimerTextField()
    }

    // =========================================================================
    // HAPPY PATH SCENARIOS
    // =========================================================================

    @Test
    fun initialValues_defaultParams_returnsDefaultState() = runTest(testDispatcher) {
        timerTextField.chars.test {
            assertArrayEquals("00:00:00".toCharArray(), awaitItem())
        }
        timerTextField.charIndex.test {
            assertEquals(3, awaitItem())
        }

        assertEquals("00:00:00", timerTextField.currentCharsString)
    }

    @Test
    fun append_validDigit_updatesCharAndAdvancesIndex() = runTest(testDispatcher) {
        timerTextField.append('5')

        assertEquals("00:50:00", timerTextField.currentCharsString)
        assertEquals(4, timerTextField.charIndex.value)
    }

    @Test
    fun append_digitBeforeColon_skipsColonAndAdvancesIndexByTwo() = runTest(testDispatcher) {
        timerTextField.append('1')
        timerTextField.append('2')

        assertEquals("00:12:00", timerTextField.currentCharsString)
        assertEquals(6, timerTextField.charIndex.value)
    }

    @Test
    fun backspace_fromMiddleIndex_clearsPreviousDigitAndDecrementsIndex() =
        runTest(testDispatcher) {
            timerTextField.append('5')
            timerTextField.backspace()

            assertEquals("00:00:00", timerTextField.currentCharsString)
            assertEquals(3, timerTextField.charIndex.value)
        }

    @Test
    fun reset_afterModifications_restoresDefaultState() = runTest(testDispatcher) {
        timerTextField.append('9')
        timerTextField.append('8')
        timerTextField.reset()

        assertEquals("00:00:00", timerTextField.currentCharsString)
        assertEquals(3, timerTextField.charIndex.value)
    }

    // =========================================================================
    // EDGE CASES
    // =========================================================================

    @Test
    fun append_atLastIndex_wrapsIndexToZero() = runTest(testDispatcher) {
        timerTextField.change("12:34:56")
        val customField = TimerTextField(defaultChars = "12:34:56", initialCharIndex = 7)
        customField.append('9')

        assertEquals("12:34:59", customField.currentCharsString)
        assertEquals(0, customField.charIndex.value)
    }

    @Test
    fun backspace_atIndexZero_wrapsIndexToLastIndex() = runTest(testDispatcher) {
        val customField = TimerTextField(defaultChars = "12:34:56", initialCharIndex = 0)
        customField.backspace()

        assertEquals("12:34:50", customField.currentCharsString)
        assertEquals(7, customField.charIndex.value)
    }

    @Test
    fun backspace_afterColon_skipsColonBackwards() = runTest(testDispatcher) {
        val customField = TimerTextField(defaultChars = "12:34:56", initialCharIndex = 6)
        customField.backspace()

        assertEquals("12:30:56", customField.currentCharsString)
        assertEquals(4, customField.charIndex.value)
    }

    @Test
    fun change_emptyOrCustomChars_updatesStateFlowCorrectly() = runTest(testDispatcher) {
        val newChars = "99:99:99"
        timerTextField.change(newChars)

        timerTextField.chars.test {
            assertArrayEquals(newChars.toCharArray(), awaitItem())
        }
        assertEquals(newChars, timerTextField.currentCharsString)
    }

    // =========================================================================
    // ERROR HANDLING
    // =========================================================================

    @Test
    fun append_nonDigitChar_handlesCharacterWithoutCrashing() = runTest(testDispatcher) {
        timerTextField.append('A')

        assertEquals("00:A0:00", timerTextField.currentCharsString)
        assertEquals(4, timerTextField.charIndex.value)
    }

    @Test
    fun nextField_fromEnd_cyclesToNextFieldIndex() = runTest(testDispatcher) {
        val customField = TimerTextField(defaultChars = "00:00:00", initialCharIndex = 1)
        customField.nextField()

        assertEquals(3, customField.charIndex.value)
    }
}
