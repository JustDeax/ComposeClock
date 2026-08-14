package com.justdeax.composeclock.ui.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.AppThemeMode

@Composable
fun ThemeModeDialog(
    isPortrait: Boolean,
    currentIndex: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    RadioDialog(
        isPortrait = isPortrait,
        title = stringResource(R.string.choose_app_theme),
        currentIndex = currentIndex,
        options = AppThemeMode.entries.map { stringResource(it.titleRes) }.toTypedArray(),
        onDismiss = onDismiss,
        onConfirm = { i -> onConfirm(i) }
    )
}

fun getAppThemeMode(appThemeMode: Int) = AppThemeMode.entries[appThemeMode].titleRes
