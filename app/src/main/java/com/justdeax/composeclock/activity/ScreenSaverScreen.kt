package com.justdeax.composeclock.activity

import android.text.format.DateFormat
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justdeax.composeclock.R
import com.justdeax.composeclock.ui.AppToast
import com.justdeax.composeclock.ui.ToastManager
import com.justdeax.composeclock.util.TimeF
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun ScreenSaverScreen(
    onLongPress: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Black
    ) { innerPadding ->
        ScreenSaverContent(innerPadding, onLongPress)
        AppToast(
            containerColor = Color.White.copy(alpha = 0.9f),
            contentColor = Color.Black,
            onLongClick = onLongPress
        )
    }
}

@Composable
fun ScreenSaverContent(
    innerPadding: PaddingValues,
    onLongPress: () -> Unit,
) {
    val context = LocalContext.current
    val is24Hour = remember { DateFormat.is24HourFormat(context) }
    val alpha = remember { Animatable(0.5f) }
    val datePattern =
        remember { DateFormat.getBestDateTimePattern(Locale.getDefault(), "EEEMMMMd") }
    val dateFormatter =
        remember { DateTimeFormatter.ofPattern(datePattern, Locale.getDefault()) }
    val holdToExitText = stringResource(R.string.hold_to_exit)

    var biasX by remember { mutableFloatStateOf(0f) }
    var biasY by remember { mutableFloatStateOf(-1f) }
    var timeText by remember { mutableStateOf(AnnotatedString("")) }
    var dateText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            val time = LocalTime.now()
            timeText = TimeF.toLocalizedAlarmMinutes(
                timeInMinutes = time.hour * 60 + time.minute,
                is24Hour = is24Hour
            )
        }
    }
    LaunchedEffect(Unit) {
        while (true) {
            val date = LocalDate.now()
            dateText = date.format(dateFormatter)

            delay(5000.milliseconds)

            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 1000,
                    easing = FastOutLinearInEasing
                )
            )

            delay(15000.milliseconds)

            alpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = 1000,
                    easing = LinearOutSlowInEasing
                )
            )

            biasX = Random.nextFloat() * 2f - 1f
            biasY = Random.nextFloat() * 2f - 1f

            delay(100.milliseconds)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        ToastManager.show(holdToExitText)
                    },
                    onLongPress = {
                        ToastManager.dismiss()
                        onLongPress()
                    }
                )
            }
            .padding(innerPadding)
            .padding(12.dp),
        contentAlignment = BiasAlignment(horizontalBias = biasX, verticalBias = biasY)
    ) {
        Column(
            modifier = Modifier.graphicsLayer { this.alpha = alpha.value },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = timeText,
                fontSize = 84.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.9f)
            )
            Text(
                text = dateText,
                fontSize = 24.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White.copy(alpha = 0.5f)
            )
        }
    }
}
