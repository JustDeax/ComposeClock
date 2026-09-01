package com.justdeax.composeclock.util

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.ui.unit.sp

val standardAutoSizeText = TextAutoSize.StepBased(
    minFontSize = 10.sp,
    maxFontSize = 200.sp,
    stepSize = 1.sp
)

val weekdayAutoSizeText = TextAutoSize.StepBased(
    minFontSize = 10.sp,
    maxFontSize = 100.sp,
    stepSize = 1.sp
)