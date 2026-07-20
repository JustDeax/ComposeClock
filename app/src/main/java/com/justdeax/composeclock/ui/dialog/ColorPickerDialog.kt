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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class)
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

    FloatingDialog(
        isPortrait = isPortrait,
        title = { Text("Select App Color") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FlowRow(
                    modifier = Modifier.padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    maxItemsInEachRow = 4
                ) {
                    presetColors.forEach { color ->
                        val isSelected = color.toArgb() == currentColor

                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 3.dp else 0.dp,
                                    color = Color.White,
                                    shape = CircleShape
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
