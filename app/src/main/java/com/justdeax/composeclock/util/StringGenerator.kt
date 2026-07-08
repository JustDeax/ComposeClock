package com.justdeax.composeclock.util

import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.Page

object StringGenerator {
    val appThemeModeStringArray = arrayOf(
        "System theme",
        "Light theme",
        "Dark theme"
    )

    val appStartPageStringArray = Page.entries.map { it.name }.toTypedArray()

    val swTimeClickActionStringArray = arrayOf(
        "None",
        "Resume or Pause",
        "Resume or Stop",
        "Resume or Add lap"
    )

    fun swTimeClickActionId(i: Int): Int {
        return when (i) {
            0 -> R.drawable.round_do_not_disturb_24
            1 -> R.drawable.round_pause_24
            2 -> R.drawable.round_stop_24
            3 -> R.drawable.round_flag_24
            else -> 0
        }
    }
}