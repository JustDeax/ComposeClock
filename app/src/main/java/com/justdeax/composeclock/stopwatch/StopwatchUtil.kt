package com.justdeax.composeclock.stopwatch

import androidx.compose.runtime.Immutable
import com.justdeax.composeclock.R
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

enum class StopwatchClickAction(val title: String, val idResources: Int) {
    NONE(
        "None",
        R.drawable.round_do_not_disturb_24
    ),
    RESUME_PAUSE(
        "Resume or Pause",
        R.drawable.round_pause_24
    ),
    RESUME_RESET(
        "Resume or Stop",
        R.drawable.round_stop_24
    ),
    RESUME_ADD_LAP(
        "Resume or Add lap",
        R.drawable.round_flag_24
    )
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
