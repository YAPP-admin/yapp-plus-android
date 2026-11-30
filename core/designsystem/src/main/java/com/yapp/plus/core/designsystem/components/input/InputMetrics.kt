package com.yapp.plus.core.designsystem.components.input

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.theme.YappRadius
import com.yapp.plus.core.designsystem.theme.YappSpacing

internal data class InputMetrics(
    val height: Dp,
    val horizontalPadding: Dp,
    val cornerRadius: Dp,
    val iconSpacing: Dp,
) {
    companion object {
        fun from(
            size: YappInputSize,
            variant: YappTextFieldVariant = YappTextFieldVariant.Default,
        ): InputMetrics =
            if (variant == YappTextFieldVariant.Auth) {
                InputMetrics(
                    height = 54.dp,
                    horizontalPadding = YappSpacing.x4,
                    cornerRadius = YappRadius.r3,
                    iconSpacing = YappSpacing.x3,
                )
            } else if (variant == YappTextFieldVariant.Home) {
                InputMetrics(50.dp, YappSpacing.x4, YappRadius.r3, YappSpacing.x3)
            } else if (variant == YappTextFieldVariant.Form) {
                InputMetrics(52.dp, YappSpacing.x4, YappRadius.r3, YappSpacing.x2_5)
            } else {
                when (size) {
                    YappInputSize.Large ->
                        InputMetrics(
                            48.dp,
                            YappSpacing.x4,
                            YappRadius.r2_5,
                            YappSpacing.x3,
                        )
                    YappInputSize.Medium ->
                        InputMetrics(
                            40.dp,
                            YappSpacing.x2_5,
                            YappRadius.r2,
                            YappSpacing.x3,
                        )
                    YappInputSize.Small ->
                        InputMetrics(
                            32.dp,
                            YappSpacing.x2,
                            YappRadius.r1_5,
                            YappSpacing.x2,
                        )
                }
            }
    }
}
