package com.justdeax.composeclock.stopwatch

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

data class StopwatchState(
    val elapsedTimeBeforePause: Long,
    val startTimeStamp: Long,
    val isRunning: Boolean
)

enum class StopwatchAction {
    START_RESUME, PAUSE, RESET, ADD_LAP
}

enum class StopwatchClickAction {
    NONE, RESUME_PAUSE, RESUME_RESET, RESUME_ADD_LAP
}

@Immutable
@Serializable
data class Lap(
    @SerialName("index")
    val index: Int,
    @SerialName("elapsedTime")
    val elapsedTime: Long,
    @SerialName("deltaString")
    val deltaString: String
)
