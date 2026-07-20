package com.justdeax.composeclock.ui.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp

@Composable
fun ColorPickerDialog(
    isPortrait: Boolean,
    currentColor: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val presetColors = listOf(
        0xFF6750A4, // Baseline Purple
        0xFF0061A4, // Blue
        0xFF006A60, // Teal
        0xFF436916, // Green
        0xFF825500, // Orange
        0xFFBA1A1A, // Red
        0xFF984061, // Pink
        0xFF6251A2, // Indigo
        0xFF006874, // Cyan
        0xFF55624C, // Sage
        0xFF7D5260, // Mauve
        0xFF6750A4  // Default
    ).map { Color(it) }.distinct()

    val scrollState = rememberScrollState()
    val infinitePresetColors = remember {
        (0 until 360 step 10).map { hue ->
            Color.hsl(hue = hue.toFloat(), saturation = 0.65f, lightness = 0.45f)
        }
    }

    FloatingDialog(
        isPortrait = isPortrait,
        title = { Text("Select theme Color") },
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
                    infinitePresetColors.forEach { color ->
                        Box(
                            Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(color)
                                .border(
                                    width = if (color.toArgb() == currentColor) 3.dp else 0.dp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    shape = RoundedCornerShape(9.dp)
                                )
                                .clickable { onConfirm(color.toArgb()) }
                        )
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
