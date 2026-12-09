package com.yapp.plus.feature.home.attendance.components

import androidx.compose.animation.core.Easing

data class HomeMotionFrame(
    val timeMs: Int,
    val value: Float,
    val easing: Easing,
)
