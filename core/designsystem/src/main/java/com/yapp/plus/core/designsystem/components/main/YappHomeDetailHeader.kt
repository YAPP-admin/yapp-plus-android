package com.yapp.plus.core.designsystem.components.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.WithoutRipple
import com.yapp.plus.core.designsystem.theme.YappHomeColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
fun YappHomeDetailHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backContentDescription: String = stringResource(DesignSystemR.string.home_back),
) {
    Box(modifier.fillMaxWidth().heightIn(min = 54.dp)) {
        WithoutRipple {
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 4.dp),
            ) {
                Icon(
                    painterResource(DesignSystemR.drawable.ic_chevron_left),
                    backContentDescription,
                    Modifier.size(24.dp),
                    YappHomeColor.muted,
                )
            }
        }
        YappText(
            title,
            YappTypography.scaleT5Bold,
            YappHomeColor.text,
            Modifier.align(Alignment.Center).padding(horizontal = 56.dp),
        )
    }
}
