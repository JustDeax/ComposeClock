package com.justdeax.composeclock.ui.dialog

import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.justdeax.composeclock.ui.StandardColor
import com.justdeax.composeclock.ui.Typography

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
        spectrum.distinctBy { it.toArgb() }
    }

    val supportDynamicColors = remember { Build.VERSION.SDK_INT >= Build.VERSION_CODES.S }

    FloatingDialog(
        isPortrait = isPortrait,
        title = {
            Text(
                text = "Select App Color",
                style = Typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val rainbowColorAnimation = if (supportDynamicColors) rememberAnimatedRainbowColor()
                else StandardColor

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ColorBlockSurface(
                        onClick = { onConfirm(StandardColor.toArgb()) },
                        modifier = Modifier.weight(1f),
                        color = StandardColor,
                        isBorder = StandardColor.toArgb() == currentColor
                    ) {
                        Text(
                            text = "Standard color",
                            modifier = Modifier.weight(1f),
                            softWrap = true,
                            style = Typography.titleLarge
                        )
                    }

                    if (!isPortrait && supportDynamicColors) {
                        ColorBlockSurface(
                            onClick = { onConfirm(-1) },
                            modifier = Modifier.weight(1f),
                            color = rainbowColorAnimation,
                            isBorder = -1 == currentColor
                        ) {
                            Text(
                                text = "Wallpaper color",
                                modifier = Modifier.weight(1f),
                                softWrap = true,
                                style = Typography.titleLarge
                            )
                        }
                    }
                }
                if (isPortrait && supportDynamicColors) {
                    ColorBlockSurface(
                        onClick = { onConfirm(-1) },
                        color = rainbowColorAnimation,
                        isBorder = -1 == currentColor
                    ) {
                        Text(
                            text = "Color based on wallpaper",
                            modifier = Modifier.weight(1f),
                            softWrap = true,
                            style = Typography.titleLarge
                        )
                    }
                }

                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    modifier = Modifier.padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    maxItemsInEachRow = if (isPortrait) 4 else 8
                ) {
                    presetColors.forEach { color ->
                        ColorSurface(
                            onClick = { onConfirm(color.toArgb()) },
                            modifier = Modifier.size(52.dp),
                            color = color,
                            isBorder = color.toArgb() == currentColor
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Close")
            }
        },
        onDismissRequest = onDismiss
    )
}

@Composable
fun rememberAnimatedRainbowColor(): Color {
    val infiniteTransition = rememberInfiniteTransition(label = "RainbowTransition")
    val rainbowHue by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "HueAnimation"
    )
    return Color.hsl(rainbowHue, 0.65f, 0.5f)
}

@Composable
fun ColorBlockSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color,
    isBorder: Boolean,
    content: @Composable () -> Unit
) {
    Row(
        modifier = modifier
            .padding(12.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ColorSurface(
            onClick = onClick,
            modifier = Modifier.size(52.dp),
            color = color,
            isBorder = isBorder
        )
        Spacer(Modifier.width(12.dp))
        content()
    }
}

@Composable
fun ColorSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color,
    isBorder: Boolean
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color,
        border = if (isBorder) {
            BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface)
        } else null
    ) {}
}