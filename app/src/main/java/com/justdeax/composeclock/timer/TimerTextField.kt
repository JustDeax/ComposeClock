package com.justdeax.composeclock.timer

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class TimerTextField(
    private val defaultChars: String = "00:00:00",
    private val initialCharIndex: Int = 3
) {
    private val _chars = MutableStateFlow(defaultChars.toCharArray())
    val chars = _chars.asStateFlow()

    private val _charIndex = MutableStateFlow(initialCharIndex)
    val charIndex = _charIndex.asStateFlow()

    val currentCharsString get() = _chars.value.concatToString()

    fun append(char: Char) {
        val text = _chars.value.copyOf()
        var index = _charIndex.value

        text[index] = char
        index = getNextIndex(index, text)

        _chars.value = text
        _charIndex.value = index
    }

    fun backspace() {
        val text = _chars.value.copyOf()
        var index = _charIndex.value

        index = getPreviousIndex(index, text)
        text[index] = '0'

        _chars.value = text
        _charIndex.value = index
    }

    fun nextField() {
        val text = _chars.value.copyOf()
        val index = getNextIndex(_charIndex.value, text)

        _chars.value = text
        _charIndex.value = index
    }

    fun change(chars: String) {
        _chars.value = chars.toCharArray()
    }

    fun reset() {
        _chars.value = defaultChars.toCharArray()
        _charIndex.value = initialCharIndex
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
