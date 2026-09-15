package com.justdeax.composeclock.ui.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.DialogProperties
import com.justdeax.composeclock.R
import com.justdeax.composeclock.ui.Typography
import com.justdeax.composeclock.ui.isPortrait

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    timeInMinutes: Int,
    is24Hour: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    val initialHour = (timeInMinutes / 60) % 24
    val initialMinute = timeInMinutes % 60
    val state = rememberTimePickerState(initialHour, initialMinute, is24Hour)

    val isPortrait = isPortrait()
    val modifier = if (isPortrait) Modifier else Modifier.fillMaxWidth(0.6f)
    val properties = if (isPortrait) {
        DialogProperties(decorFitsSystemWindows = false)
    } else {
        DialogProperties(usePlatformDefaultWidth = false)
    }

    AlertDialog(
        title = {
            Text(
                text = stringResource(R.string.select_time),
                style = Typography.headlineMedium
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TimePicker(
                    state = state,
                    colors = TimePickerDefaults.colors(
                        periodSelectorSelectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        periodSelectorSelectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(state.hour, state.minute) }) {
                Text(stringResource(R.string.apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
        onDismissRequest = onDismiss,
        modifier = modifier,
        properties = properties
    )
}
