package com.justdeax.composeclock.data

import com.justdeax.composeclock.R

const val INTENT_THEME_MODE = "theme_mode"
const val INTENT_THEME_COLOR = "theme color"
const val STANDARD_COLOR_HEX = 0xFF006874.toInt()
const val DYNAMIC_COLOR_HEX = -1

enum class AppThemeMode(val titleResource: Int) {
    System(R.string.system),
    Amoled(R.string.amoled),
    Dark(R.string.dark),
    Light(R.string.light)
}

val DEFAULT_PAGE = Page.Timer

enum class Page(
    val titleResource: Int,
    val idResource: Int
) {
    Timer(
        R.string.timer,
        R.drawable.hourglass_empty_24dp_e3e3e3_fill0_wght500_grad0_opsz24
    ),
    Stopwatch(
        R.string.stopwatch,
        R.drawable.timer_24dp_e3e3e3_fill0_wght500_grad0_opsz24
    ),
}