package com.justdeax.composeclock.ui

import android.annotation.SuppressLint
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.ui.Modifier

@SuppressLint("ModifierFactoryExtensionFunction")
fun LazyItemScope.animateLazyItem() = Modifier.animateItem(
    fadeInSpec = tween(durationMillis = 250, easing = LinearOutSlowInEasing),
    placementSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
    fadeOutSpec = tween(durationMillis = 200, easing = FastOutLinearInEasing)
)

@SuppressLint("ModifierFactoryExtensionFunction")
fun LazyGridItemScope.animateLazyItem() = Modifier.animateItem(
    fadeInSpec = tween(durationMillis = 250, easing = LinearOutSlowInEasing),
    placementSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
    fadeOutSpec = tween(durationMillis = 200, easing = FastOutLinearInEasing)
)
