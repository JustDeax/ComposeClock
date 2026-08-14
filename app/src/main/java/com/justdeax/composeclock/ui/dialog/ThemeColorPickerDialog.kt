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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.AppThemeColor
import com.justdeax.composeclock.ui.StandardColor
import com.justdeax.composeclock.ui.Typography

@Composable
fun ThemeColorPickerDialog(
    isPortrait: Boolean,
    currentColor: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val scrollState = rememberScrollState()
    val presetColors = remember {
        val m3Hsl = listOf(
            Triple(1f, 0.77f, 0.55f),   // Vibrant Red
            Triple(33f, 1.0f, 0.49f),   // Vibrant Orange
            Triple(102f, 0.64f, 0.42f), // Vibrant Green
            Triple(208f, 0.79f, 0.51f), // Vibrant Blue
            Triple(287f, 0.65f, 0.40f), // Vibrant Purple
            Triple(338f, 0.78f, 0.48f)  // Vibrant Pink
        )
        val spectrumHsl = (0 until 360 step 20).map { hue ->
            Triple(hue.toFloat(), 0.75f, 0.55f)
        }
        (m3Hsl + spectrumHsl)
            .distinctBy { it.first }
            .sortedBy { it.first }
            .map { (h, s, l) -> Color.hsl(h, s, l) }
    }
    val defaultColors = buildList {
        add(
            Triple(
                stringResource(R.string.standard_color),
                AppThemeColor.STANDARD.hex,
                StandardColor
            )
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            add(
                Triple(
                    stringResource(R.string.dynamic_color),
                    AppThemeColor.DYNAMIC.hex,
                    rememberAnimatedRainbowColor()
                )
            )
        }
    }

    FloatingDialog(
        isPortrait = isPortrait,
        title = {
            Text(
                text = stringResource(R.string.choose_app_color),
                style = Typography.headlineMedium
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isPortrait) {
                    Column {
                        defaultColors.forEach { (text, colorHex, color) ->
                            ColorBlockSurface(
                                onClick = { onConfirm(colorHex) },
                                color = color,
                                text = text,
                                isBorder = colorHex == currentColor
                            )
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        defaultColors.forEach { (text, colorHex, color) ->
                            ColorBlockSurface(
                                onClick = { onConfirm(colorHex) },
                                modifier = Modifier.weight(1f),
                                color = color,
                                text = text,
                                isBorder = colorHex == currentColor
                            )
                        }
                    }
                }

                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    modifier = Modifier.padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                Text(stringResource(R.string.close))
            }
        },
        onDismissRequest = onDismiss
    )
}

@Composable
fun appThemeColorColor(appThemeColor: Int): Color {
    return if (appThemeColor == AppThemeColor.DYNAMIC.hex) MaterialTheme.colorScheme.primary
    else Color(appThemeColor)
}

@Composable
fun rememberAnimatedRainbowColor(): Color {
    val infiniteTransition = rememberInfiniteTransition()
    val rainbowHue by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )
    return Color.hsl(rainbowHue, 0.65f, 0.5f)
}

@Composable
fun ColorBlockSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color,
    text: String,
    isBorder: Boolean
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
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            softWrap = true,
            style = Typography.headlineMedium
        )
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
