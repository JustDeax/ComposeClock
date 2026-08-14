package com.justdeax.composeclock.timer

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class TimerTextField(
    private val defaultChars: String = "00:00:00",
    private val initialIndex: Int = 3
) {
    private val _timerChars = MutableStateFlow(defaultChars.toCharArray())
    val timerChars = _timerChars.asStateFlow()

    private val _charIndex = MutableStateFlow(initialIndex)
    val charIndex = _charIndex.asStateFlow()

    val currentCharsString get() = _timerChars.value.concatToString()

    fun append(char: Char) {
        val text = _timerChars.value.copyOf()
        var index = _charIndex.value

        text[index] = char
        index = getNextIndex(index, text)

        _timerChars.value = text
        _charIndex.value = index
    }

    fun backspace() {
        val text = _timerChars.value.copyOf()
        var index = _charIndex.value

        index = getPreviousIndex(index, text)
        text[index] = '0'

        _timerChars.value = text
        _charIndex.value = index
    }

    fun nextField() {
        val text = _timerChars.value.copyOf()
        val index = getNextIndex(_charIndex.value, text)

        _timerChars.value = text
        _charIndex.value = index
    }

    fun change(chars: String) {
        _timerChars.value = chars.toCharArray()
    }

    fun reset() {
        _timerChars.value = defaultChars.toCharArray()
        _charIndex.value = initialIndex
    }

    private fun getNextIndex(currentIndex: Int, text: CharArray): Int {
        return when {
            currentIndex == text.lastIndex -> 0
            text[currentIndex + 1] == ':' -> currentIndex + 2
            else -> currentIndex + 1
        }
    }

    private fun getPreviousIndex(currentIndex: Int, text: CharArray): Int {
        return when {
            currentIndex == 0 -> text.lastIndex
            text[currentIndex - 1] == ':' -> currentIndex - 2
            else -> currentIndex - 1
        }
    }
}