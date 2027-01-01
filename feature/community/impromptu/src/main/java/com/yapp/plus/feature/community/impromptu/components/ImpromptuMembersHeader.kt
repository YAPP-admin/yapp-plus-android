package com.yapp.plus.feature.community.impromptu.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.feature.community.impromptu.ImpromptuMembersState
import com.yapp.plus.core.designsystem.R as DSR
import com.yapp.plus.core.designsystem.theme.YappSpacing as Spacing
import com.yapp.plus.core.designsystem.theme.YappTypography as Typography

@Composable
internal fun ImpromptuMembersHeader(state: ImpromptuMembersState.Content?) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    start = Spacing.x5,
                    end = Spacing.x5,
                    top = Spacing.x6,
                    bottom = Spacing.x4,
                ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        YappText(
            stringResource(DSR.string.impromptu_members),
            Typography.scaleT5Bold,
            YappMainColor.textPrimary,
        )
        state?.let {
            YappText(
                stringResource(DSR.string.impromptu_count, it.participantCount, it.capacity),
                Typography.scaleT4Medium,
                YappMainColor.textSubtle,
            )
        }
    }
}
