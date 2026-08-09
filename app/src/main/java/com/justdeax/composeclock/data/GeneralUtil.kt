package com.justdeax.composeclock.data

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.justdeax.composeclock.R
import com.materialkolor.PaletteStyle
import kotlinx.serialization.json.Json

val AppJson = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}

const val EMPTY_LIST = ""

data class AppThemeData(
    val mode: Int = AppThemeMode.System.ordinal,
    val color: Int = AppThemeColor.STANDARD_HEX,
    val paletteStyle: Int = PaletteStyle.TonalSpot.ordinal
)

enum class AppThemeMode(@StringRes val titleRes: Int) {
    System(R.string.system),
    Amoled(R.string.amoled),
    Dark(R.string.dark),
    Light(R.string.light)
}

object AppThemeColor {
    const val STANDARD_HEX = 0xFF00857A.toInt()
    const val DYNAMIC_HEX = -1
}

enum class AppThemePaletteStyle(
    @StringRes val titleRes: Int,
    val paletteStyle: PaletteStyle
) {
    TonalSpot(
        titleRes = R.string.tonal_spot,
        paletteStyle = PaletteStyle.TonalSpot
    ),
    Expressive(
        titleRes = R.string.expressive,
        paletteStyle = PaletteStyle.Expressive
    ),
    Vibrant(
        titleRes = R.string.vibrant,
        paletteStyle = PaletteStyle.Vibrant
    ),
    Monochrome(
        titleRes = R.string.monochrome,
        paletteStyle = PaletteStyle.Monochrome
    )
}

val DEFAULT_PAGE = Page.Alarm

enum class Page(
    @StringRes val titleRes: Int,
    @DrawableRes val drawRes: Int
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