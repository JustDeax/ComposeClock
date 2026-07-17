package com.justdeax.composeclock.timer

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

enum class TimerAction {
    START_RESUME, PAUSE, RESET, ADD_MINUTE, SET_TOTAL_TIME
}

@Immutable
@Serializable
data class SavedTimer(
    @SerialName("id")
    val id: String = UUID.randomUUID().toString(),
    @SerialName("words")
    val words: String,
    @SerialName("chars")
    val chars: CharArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as SavedTimer

        if (id != other.id) return false
        if (words != other.words) return false
        if (!chars.contentEquals(other.chars)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + words.hashCode()
        result = 31 * result + chars.contentHashCode()
        return result
    }
}