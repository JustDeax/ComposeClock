package com.justdeax.composeclock.ui.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.AppThemePaletteStyle

@Composable
fun ThemePaletteStyleDialog(
    isPortrait: Boolean,
    currentIndex: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    RadioDialog(
        isPortrait = isPortrait,
        title = stringResource(R.string.choose_app_palette_style),
        currentIndex = currentIndex,
        options = AppThemePaletteStyle.entries.map { stringResource(it.titleRes) }
            .toTypedArray(),
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

fun getAppThemePaletteStyle(appThemePaletteStyle: Int) =
    AppThemePaletteStyle.entries[appThemePaletteStyle].titleRes
