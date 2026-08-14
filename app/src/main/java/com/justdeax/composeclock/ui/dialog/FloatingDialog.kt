package com.justdeax.composeclock.ui.dialog

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.DialogProperties

@Composable
fun FloatingDialog(
    isPortrait: Boolean,
    title: @Composable (() -> Unit)?,
    text: @Composable (() -> Unit)?,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable (() -> Unit)? = null,
    onDismissRequest: () -> Unit
) {
    val modifier = if (isPortrait) Modifier else Modifier.fillMaxWidth(0.6f)
    val properties = if (isPortrait) {
        DialogProperties(decorFitsSystemWindows = false)
    } else {
        DialogProperties(usePlatformDefaultWidth = false)
    }

    AlertDialog(
        modifier = modifier,
        properties = properties,
        title = title,
        text = text,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
        onDismissRequest = onDismissRequest
    )
}
