package com.yapp.plus.core.designsystem.modifier

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.yapp.plus.core.designsystem.theme.YappColor

private const val DEFAULT_SHIMMER_DURATION_MILLIS = 1_200
private const val SHIMMER_TRAVEL_PX = 1_000f
private const val SHIMMER_GRADIENT_WIDTH_PX = 400f
private const val SHIMMER_ANIMATION_LABEL = "shimmer"

@Composable
fun Modifier.shimmerEffect(
    baseColor: Color = YappColor.shimmerBase,
    shimmerColor: Color = YappColor.shimmerHighlight,
    durationMillis: Int = DEFAULT_SHIMMER_DURATION_MILLIS,
): Modifier {
    val transition = rememberInfiniteTransition(label = SHIMMER_ANIMATION_LABEL)
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = SHIMMER_TRAVEL_PX,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = durationMillis, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = SHIMMER_ANIMATION_LABEL,
    )
    val brush =
        Brush.linearGradient(
            colors =
                listOf(
                    baseColor,
                    shimmerColor,
                    baseColor,
                ),
            start = Offset(translateAnim - SHIMMER_GRADIENT_WIDTH_PX, translateAnim - SHIMMER_GRADIENT_WIDTH_PX),
            end = Offset(translateAnim, translateAnim),
        )
    return this.background(brush)
}
