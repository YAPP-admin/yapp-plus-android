package com.yapp.plus.feature.community.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.feature.community.R
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun CommunityGatherings() {
    Box(
        modifier = Modifier.fillMaxSize().padding(start = 20.dp, end = 20.dp, bottom = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.graphic_construction_gray),
                contentDescription = null,
                modifier = Modifier.size(width = 148.dp, height = 104.dp),
            )
            YappText(
                text = stringResource(DesignSystemR.string.community_gatherings_preparing),
                style = YappTypography.scaleT5Regular,
                color = YappMainColor.textSubtle,
            )
        }
    }
}
