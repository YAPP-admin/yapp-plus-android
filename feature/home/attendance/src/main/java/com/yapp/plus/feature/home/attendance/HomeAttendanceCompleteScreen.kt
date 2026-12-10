package com.yapp.plus.feature.home.attendance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonSize
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappHomeColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.feature.home.attendance.components.HomeCompletionGraphic
import com.yapp.plus.feature.home.attendance.components.HomeTopBar
import com.yapp.plus.core.designsystem.R as DesignSystemR
import com.yapp.plus.feature.home.attendance.R as HomeFeatureR

@Composable
fun HomeAttendanceCompleteScreen(
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().background(YappHomeColor.surface)) {
        HomeTopBar(title = "", onBack = onConfirm)
        BoxWithConstraints(Modifier.weight(1f)) {
            val availableHeight = maxHeight
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = availableHeight)
                    .padding(horizontal = 20.dp)
                    .padding(top = 20.dp),
            ) {
                YappText(
                    stringResource(HomeFeatureR.string.home_code_complete),
                    YappTypography.scaleT10Bold,
                    YappHomeColor.text,
                )
                Spacer(Modifier.height(10.dp))
                YappText(
                    stringResource(HomeFeatureR.string.home_code_complete_description),
                    YappTypography.scaleT5Regular,
                    YappHomeColor.muted,
                )
                Spacer(Modifier.height(160.dp))
                HomeCompletionGraphic(Modifier.align(Alignment.CenterHorizontally))
            }
        }
        YappButton(
            text = stringResource(DesignSystemR.string.home_confirm),
            onClick = onConfirm,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .heightIn(min = 52.dp),
            variant = YappButtonVariant.SolidBrand,
            size = YappButtonSize.CallToAction,
        )
    }
}
