package com.justdeax.composeclock.stopwatch

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.justdeax.composeclock.R
import com.justdeax.composeclock.util.TimeF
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

enum class StopwatchTapAction(
    @StringRes val titleRes: Int,
    @DrawableRes val drawRes: Int
) {
    NONE(
        titleRes = R.string.none,
        drawRes = R.drawable.round_do_not_disturb_24
    ),
    RESUME_PAUSE(
        titleRes = R.string.resume_or_pause,
        drawRes = R.drawable.round_pause_24
    ),
    RESUME_RESET(
        titleRes = R.string.resume_or_stop,
        drawRes = R.drawable.round_stop_24
    ),
    RESUME_ADD_LAP(
        titleRes = R.string.resume_or_add_lap,
        drawRes = R.drawable.round_flag_24
    )
}

@Immutable
@Serializable
data class Lap(
    @SerialName("index")
    val index: Int = 0,
    @SerialName("elapsedTime")
    val elapsedTime: Long = 0,
    @SerialName("timeText")
    val timeText: String = TimeF(elapsedTime).toStopwatchFullTime(),
    @SerialName("deltaText")
    val deltaText: String = ""
)
