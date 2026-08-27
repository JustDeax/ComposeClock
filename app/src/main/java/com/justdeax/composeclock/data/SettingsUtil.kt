package com.justdeax.composeclock.data

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.justdeax.composeclock.R
import com.materialkolor.PaletteStyle
import kotlinx.serialization.json.Json

const val EMPTY_LIST = ""

val AppJson = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}

data class AppThemeData(
    val mode: Int = AppThemeMode.System.ordinal,
    val color: Int = AppThemeColor.STANDARD.hex,
    val paletteStyle: Int = AppThemePaletteStyle.TonalSpot.ordinal
)

enum class AppThemeMode(@StringRes val titleRes: Int) {
    System(titleRes = R.string.system),
    Amoled(titleRes = R.string.amoled),
    Dark(titleRes = R.string.dark),
    Light(titleRes = R.string.light)
}

enum class AppThemeColor(val hex: Int) {
    STANDARD(hex = 0xFF00857A.toInt()),
    DYNAMIC(hex = -1)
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
    @DrawableRes val drawRes: Int,
    @DrawableRes val filledDrawRes: Int
) {
    Alarm(
        titleRes = R.string.alarm,
        drawRes = R.drawable.alarm_24dp_e3e3e3_fill0_wght500_grad0_opsz24,
        filledDrawRes = R.drawable.alarm_24dp_e3e3e3_fill1_wght500_grad0_opsz24
    ),
    Timer(
        titleRes = R.string.timer,
        drawRes = R.drawable.hourglass_24dp_e3e3e3_fill0_wght500_grad0_opsz24,
        filledDrawRes = R.drawable.hourglass_24dp_e3e3e3_fill1_wght500_grad0_opsz24
    ),
    Stopwatch(
        titleRes = R.string.stopwatch,
        drawRes = R.drawable.timer_24dp_e3e3e3_fill0_wght500_grad0_opsz24,
        filledDrawRes = R.drawable.timer_24dp_e3e3e3_fill1_wght500_grad0_opsz24
    ),
    WorldClock(
        titleRes = R.string.world_clock,
        drawRes = R.drawable.globe_24dp_e3e3e3_fill0_wght500_grad0_opsz24,
        filledDrawRes = R.drawable.globe_24dp_e3e3e3_fill1_wght700_grad200_opsz24
    )
}

const val APP_GITHUB_RELEASE_URI = "https://github.com/JustDeax/ComposeClock/releases/latest"
const val APP_GITHUB_URI = "https://github.com/JustDeax/ComposeClock"
const val AUTHOR_GITHUB_URI = "https://github.com/JustDeax"
const val AUTHOR_KOFI_URI = "https://ko-fi.com/justdeax"
const val AUTHOR_BOOST_Y_URI = "https://boosty.to/justdeax/donate"

