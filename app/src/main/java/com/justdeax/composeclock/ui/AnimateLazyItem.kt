package com.justdeax.composeclock.ui

import android.annotation.SuppressLint
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.ui.Modifier

@SuppressLint("ModifierFactoryExtensionFunction")
fun LazyItemScope.animateLazyItem(): Modifier {
    return Modifier.animateItem(
        fadeInSpec = tween(durationMillis = 300),
        placementSpec = tween(durationMillis = 300),
        fadeOutSpec = tween(durationMillis = 300)
    )
}