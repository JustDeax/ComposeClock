package com.justdeax.composeclock.ui.dialog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.justdeax.composeclock.ui.StandardColor

@Composable
fun ColorPickerDialog(
    isPortrait: Boolean,
    currentColor: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val scrollState = rememberScrollState()
    val presetColors = remember {
        val spectrum = (0 until 360 step 15).map { hue ->
            val h = hue.toFloat()
            val saturation = when (h) {
                in 40f..90f -> 0.55f
                else -> 0.65f
            }
            val lightness = when (h) {
                in 40f..90f -> 0.45f
                in 200f..260f -> 0.55f
                else -> 0.5f
            }
            Color.hsl(h, saturation, lightness)
        }
        (listOf(StandardColor) + spectrum).distinctBy { it.toArgb() }
    }

    FloatingDialog(
        isPortrait = isPortrait,
        title = { Text("Select App Color") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    modifier = Modifier.padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    maxItemsInEachRow = if (isPortrait) 4 else 8
                ) {
                    presetColors.forEach { color ->
                        Surface(
                            onClick = { onConfirm(color.toArgb()) },
                            modifier = Modifier.size(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = color,
                            border = if (color.toArgb() == currentColor) {
                                BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface)
                            } else null
                        ) {}
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
        onDismissRequest = onDismiss
    )
}
