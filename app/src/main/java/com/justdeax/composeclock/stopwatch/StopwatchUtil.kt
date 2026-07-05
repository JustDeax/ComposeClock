package com.justdeax.composeclock.stopwatch

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class Lap(
    val index: Int,
    val elapsedTime: Long,
    val deltaString: String
)

enum class StopwatchAction {
    START_RESUME, PAUSE, RESET, ADD_LAP
}