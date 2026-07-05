package com.justdeax.composeclock.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun AnimatedTitle(title: String) {
    AnimatedContent(
        targetState = title,
        transitionSpec = {
            val enterTransition =
                fadeIn(animationSpec = tween(durationMillis = 300))
            val exitTransition =
                fadeOut(animationSpec = tween(durationMillis = 300))
            enterTransition togetherWith exitTransition
        },
        label = ""
    ) { currentText ->
        Text(
            text = currentText,
            fontSize = 26.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}