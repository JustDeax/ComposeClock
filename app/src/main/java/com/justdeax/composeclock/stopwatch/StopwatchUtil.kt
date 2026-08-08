package com.justdeax.composeclock.stopwatch

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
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

enum class StopwatchClickAction(
    @StringRes val titleRes: Int,
    @DrawableRes val drawRes: Int
) {
    NONE(
        R.string.none,
        R.drawable.round_do_not_disturb_24
    ),
    RESUME_PAUSE(
        R.string.resume_or_pause,
        R.drawable.round_pause_24
    ),
    RESUME_RESET(
        R.string.resume_or_stop,
        R.drawable.round_stop_24
    ),
    RESUME_ADD_LAP(
        R.string.resume_or_add_lap,
        R.drawable.round_flag_24
    )
}

@Immutable
@Serializable
data class Lap(
    @SerialName("index")
    val index: Int = 0,
    @SerialName("elapsedTime")
    val elapsedTime: Long = 0L,
    @SerialName("deltaString")
    val deltaString: String = ""
)
