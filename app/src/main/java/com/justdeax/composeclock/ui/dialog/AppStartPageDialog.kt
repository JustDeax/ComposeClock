package com.justdeax.composeclock.ui.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.Page

@Composable
fun AppStartPageDialog(
    isPortrait: Boolean,
    currentIndex: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    RadioDialog(
        isPortrait = isPortrait,
        title = stringResource(R.string.choose_app_start_page),
        currentIndex = currentIndex,
        options = Page.entries.map { stringResource(it.titleRes) }.toTypedArray(),
        onDismiss = onDismiss,
        onConfirm = { i -> onConfirm(i) }
    )
}

fun getAppStartPage(appStartPage: Int) = Page.entries[appStartPage].titleRes
