package com.yapp.plus.core.designsystem.components.button

import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.theme.YappRadius
import com.yapp.plus.core.designsystem.theme.YappSpacing

internal data class ButtonMetrics(
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
    val cornerRadius: Dp,
    val iconSpacing: Dp,
    val iconSize: Dp,
    val horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    val minimumHeight: Dp = 0.dp,
) {
    companion object {
        fun from(size: YappButtonSize): ButtonMetrics =
            when (size) {
                YappButtonSize.CompactAction ->
                    ButtonMetrics(
                        horizontalPadding = YappSpacing.x3_5,
                        verticalPadding = YappSpacing.x2,
                        cornerRadius = YappRadius.r2,
                        iconSpacing = YappSpacing.x1,
                        iconSize = YappSpacing.x4,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        minimumHeight = YappSpacing.x9,
                    )
                YappButtonSize.HomeSecondary ->
                    ButtonMetrics(
                        YappSpacing.x5,
                        YappSpacing.x3,
                        YappRadius.r2,
                        YappSpacing.x2,
                        YappSpacing.x5,
                        Alignment.CenterHorizontally,
                        44.dp,
                    )
                YappButtonSize.HomeSecondarySmall ->
                    ButtonMetrics(
                        horizontalPadding = YappSpacing.x4,
                        verticalPadding = YappSpacing.x2_5,
                        cornerRadius = YappRadius.r2,
                        iconSpacing = YappSpacing.x2,
                        iconSize = YappSpacing.x5,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        minimumHeight = 40.dp,
                    )
                YappButtonSize.CallToAction ->
                    ButtonMetrics(
                        horizontalPadding = YappSpacing.x5,
                        verticalPadding = 15.dp,
                        cornerRadius = YappRadius.r3,
                        iconSpacing = YappSpacing.x2,
                        iconSize = YappSpacing.x6,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    )

                YappButtonSize.Settings ->
                    ButtonMetrics(
                        YappSpacing.x5,
                        YappSpacing.x4,
                        YappRadius.r3,
                        YappSpacing.x2,
                        YappSpacing.x6,
                        Alignment.CenterHorizontally,
                    )
                YappButtonSize.MainAction ->
                    ButtonMetrics(
                        YappSpacing.x5,
                        YappSpacing.x3_5,
                        YappRadius.r3,
                        YappSpacing.x2,
                        YappSpacing.x6,
                        Alignment.CenterHorizontally,
                        52.dp,
                    )
                YappButtonSize.Social ->
                    ButtonMetrics(
                        horizontalPadding = YappSpacing.x5,
                        verticalPadding = 9.dp,
                        cornerRadius = YappRadius.r3,
                        iconSpacing = 0.dp,
                        iconSize = YappSpacing.x9,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        minimumHeight = 54.dp,
                    )

                YappButtonSize.XLarge ->
                    ButtonMetrics(
                        YappSpacing.x9,
                        YappSpacing.x4,
                        YappRadius.r3,
                        YappSpacing.x1_5,
                        YappSpacing.x5,
                    )
                YappButtonSize.Large ->
                    ButtonMetrics(
                        horizontalPadding = YappSpacing.x7,
                        verticalPadding = YappSpacing.x3,
                        cornerRadius = YappRadius.r2_5,
                        iconSpacing = YappSpacing.x1_5,
                        iconSize = YappSpacing.x5,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    )
                YappButtonSize.Medium -> ButtonMetrics(YappSpacing.x5, 9.dp, YappRadius.r2, 5.dp, YappSpacing.x4_5)
                YappButtonSize.Small ->
                    ButtonMetrics(
                        YappSpacing.x3_5,
                        7.dp,
                        YappRadius.r1_5,
                        YappSpacing.x1,
                        YappSpacing.x4,
                    )
                YappButtonSize.XSmall ->
                    ButtonMetrics(
                        YappSpacing.x3,
                        5.dp,
                        YappRadius.r1,
                        YappSpacing.x1,
                        YappSpacing.x4,
                    )
            }
    }
}
