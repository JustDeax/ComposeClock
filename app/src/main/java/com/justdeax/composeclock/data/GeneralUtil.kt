package com.justdeax.composeclock.data

import com.justdeax.composeclock.R

const val INTENT_THEME_MODE = "theme_mode"
const val INTENT_THEME_COLOR = "theme color"
const val STANDARD_COLOR_HEX = 0xFF006874.toInt()
const val DYNAMIC_COLOR_HEX = -1

enum class AppThemeMode(val title: String) {
    System("System"), Amoled("AMOLED"), Dark("Dark"), Light("Light")
}

enum class Page(val title: String, val idResource: Int) {
    Alarm(
        "Alarm",
        R.drawable.alarm_24dp_e3e3e3_fill0_wght400_grad0_opsz24
    ),
    Timer(
        "Timer",
        R.drawable.hourglass_empty_24dp_e3e3e3_fill0_wght500_grad0_opsz24
    ),
    Stopwatch(
        "Stopwatch",
        R.drawable.timer_24dp_e3e3e3_fill0_wght500_grad0_opsz24
    ),
    WorldClock(
        "World Clock",
        R.drawable.globe_24dp_e3e3e3_fill0_wght500_grad0_opsz24
    )
}