package com.justdeax.composeclock.timer

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

enum class TimerAction {
    START_RESUME, PAUSE, RESET, ADD_MINUTE, SET_TOTAL_TIME, SET_EXPIRED_TIME
}

enum class SavedTimerState {
    OK, DUPLICATE, ZERO_TIME
}

@Immutable
@Serializable
data class SavedTimer(
    @SerialName("words")
    val words: String = "",
    @SerialName("chars")
    val chars: String = "",
    @SerialName("id")
    val id: String = UUID.randomUUID().toString()
)
