package com.justdeax.composeclock.ui

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun AppToast(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.90f),
    contentColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val visibility = ToastManager.visibility
    val res = ToastManager.messageRes
    val text = ToastManager.messageText
    val duration = ToastManager.durationMillis

    val message = when {
        res != null -> stringResource(res)
        text != null -> text
        else -> ""
    }

    LaunchedEffect(visibility, res, text, duration) {
        if (visibility) {
            delay(duration.milliseconds)
            ToastManager.dismiss()
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = visibility,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ) + fadeIn(
                animationSpec = tween(durationMillis = 300)
            ),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
            ) + fadeOut(
                animationSpec = tween(durationMillis = 150)
            ),
            modifier = Modifier.padding(bottom = 100.dp, start = 24.dp, end = 24.dp)
        ) {
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                ToastManager.dismiss()
                            }
                        )
                    },
                shape = RoundedCornerShape(24.dp),
                color = containerColor,
                contentColor = contentColor,
                tonalElevation = 8.dp
            ) {
                Text(
                    text = message,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

object ToastManager {
    var visibility by mutableStateOf(false)
        private set
    var messageRes by mutableStateOf<Int?>(null)
        private set
    var messageText by mutableStateOf<String?>(null)
        private set
    var durationMillis by mutableLongStateOf(2000L)
        private set

    fun show(@StringRes stringRes: Int, duration: Long = 2000L) {
        this.messageRes = stringRes
        this.messageText = null
        this.durationMillis = duration
        this.visibility = true
    }

    fun show(message: String, duration: Long = 2000L) {
        this.messageText = message
        this.messageRes = null
        this.durationMillis = duration
        this.visibility = true
    }

    fun dismiss() {
        visibility = false
    }
}
