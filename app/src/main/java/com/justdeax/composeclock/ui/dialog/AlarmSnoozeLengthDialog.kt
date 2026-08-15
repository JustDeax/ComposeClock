package com.justdeax.composeclock.ui.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.justdeax.composeclock.R
import com.justdeax.composeclock.ui.Typography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmSnoozeLengthDialog(
    isPortrait: Boolean,
    current: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val sliderState = rememberSliderState(
        value = current.toFloat(),
        valueRange = 1f..30f
    )
    val scrollState = rememberScrollState()
    val selected = remember(sliderState.value) { sliderState.value.toInt() }

    FloatingDialog(
        isPortrait = isPortrait,
        title = {
            Text(
                text = stringResource(R.string.choose_snooze_length),
                style = Typography.headlineMedium
            )
        },
        text = {
            Column(Modifier.verticalScroll(scrollState)) {
                Text(
                    text = pluralStringResource(
                        id = R.plurals.minutes,
                        count = selected,
                        selected
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
                Slider(
                    state = sliderState
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(sliderState.value.toInt())
                }
            ) {
                Text(stringResource(R.string.apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
        onDismissRequest = onDismiss
    )
}
