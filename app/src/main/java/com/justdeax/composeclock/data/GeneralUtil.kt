package com.justdeax.composeclock.data

import com.justdeax.composeclock.R
import com.materialkolor.PaletteStyle

const val INTENT_THEME_MODE = "theme_mode"
const val INTENT_THEME_COLOR = "theme color"
const val INTENT_THEME_PALETTE_STYLE = "theme palette style"
const val STANDARD_COLOR_HEX = 0xFF00857A.toInt()
const val DYNAMIC_COLOR_HEX = -1
const val EMPTY_LIST = ""

enum class AppThemeMode(val titleResource: Int) {
    System(R.string.system),
    Amoled(R.string.amoled),
    Dark(R.string.dark),
    Light(R.string.light)
}

enum class AppThemePaletteStyle(
    val title: String,
    val paletteStyle: PaletteStyle
) {
    TonalSpot(
        title = "Tonal Spot",
        paletteStyle = PaletteStyle.TonalSpot
    ),
    Vibrant(
        title = "Vibrant",
        paletteStyle = PaletteStyle.Vibrant
    ),
    Expressive(
        title = "Expressive",
        paletteStyle = PaletteStyle.Expressive
    ),
    Monochrome(
        title = "Monochrome",
        paletteStyle = PaletteStyle.Monochrome
    )
}

val DEFAULT_PAGE = Page.Alarm

enum class Page(
    val titleResource: Int,
    val idResource: Int
) {
    Alarm(
        R.string.alarm,
        R.drawable.alarm_24dp_e3e3e3_fill0_wght400_grad0_opsz24
    ),
    Timer(
        R.string.timer,
        R.drawable.hourglass_empty_24dp_e3e3e3_fill0_wght500_grad0_opsz24
    ),
    Stopwatch(
        R.string.stopwatch,
        R.drawable.timer_24dp_e3e3e3_fill0_wght500_grad0_opsz24
    ),
    WorldClock(
        R.string.world_clock,
        R.drawable.globe_24dp_e3e3e3_fill0_wght500_grad0_opsz24
    )
}