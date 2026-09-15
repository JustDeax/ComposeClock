package com.justdeax.composeclock.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.AppThemeColor
import com.justdeax.composeclock.data.AppThemeMode
import com.justdeax.composeclock.data.AppThemePaletteStyle
import com.materialkolor.dynamicColorScheme

val StandardColor = Color(AppThemeColor.STANDARD.hex)
val DarkColor = Color(0xFF070707)

val Typography = Typography(
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        fontFamily = FontFamily.Default,
        letterSpacing = 0.5.sp,
        lineHeight = 24.sp
    ),
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = FontFamily.Default,
        textAlign = TextAlign.Start
    )
)

val VolumeOffFontFamily = FontFamily(
    Font(R.font.materialsymbolsrounded_regular_volume_off, FontWeight.Normal)
)

val BoldTimeTextStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Bold
)

val standardAutoSizeText = TextAutoSize.StepBased(
    minFontSize = 10.sp,
    maxFontSize = 200.sp,
    stepSize = 1.sp
)

val weekdayLetterAutoSizeText = TextAutoSize.StepBased(
    minFontSize = 10.sp,
    maxFontSize = 100.sp,
    stepSize = 1.sp
)

@Composable
fun AppTheme(
    appThemeMode: Int,
    appThemeColor: Int,
    appThemePaletteStyle: Int,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemInDarkTheme = isSystemInDarkTheme()
    val isDarkTheme = remember(appThemeMode, systemInDarkTheme) {
        when (appThemeMode) {
            AppThemeMode.Amoled.ordinal -> true
            AppThemeMode.Dark.ordinal -> true
            AppThemeMode.Light.ordinal -> false
            else -> systemInDarkTheme
        }
    }
    val colorScheme =
        remember(context, appThemeMode, appThemeColor, appThemePaletteStyle, isDarkTheme) {
            val scheme =
                if (appThemeColor == AppThemeColor.DYNAMIC.hex && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (isDarkTheme) dynamicDarkColorScheme(context)
                    else dynamicLightColorScheme(context)
                } else {
                    val paletteStyle =
                        AppThemePaletteStyle.entries.getOrElse(appThemePaletteStyle) {
                            AppThemePaletteStyle.TonalSpot
                        }.paletteStyle
                    dynamicColorScheme(
                        seedColor = Color(appThemeColor),
                        isDark = isDarkTheme,
                        style = paletteStyle
                    )
                }

            if (appThemeMode == AppThemeMode.Amoled.ordinal) {
                scheme.copy(
                    background = DarkColor,
                    surface = DarkColor,
                    surfaceContainer = Color.Black,
                    surfaceContainerLow = Color.Black
                )
            } else {
                scheme
            }
        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}