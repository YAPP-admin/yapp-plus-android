package com.yapp.plus.feature.community.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.yapp.plus.core.ui.mapper.positionLabelRes
import com.yapp.plus.core.ui.mapper.profileAvatarRes
import com.yapp.plus.domain.afterparty.model.AfterpartyPerson
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
fun CommunityPerson(
    person: AfterpartyPerson,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painterResource(person.position.profileAvatarRes() ?: DesignSystemR.drawable.graphic_profile_avatar_server),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            YappText(person.name, YappTypography.scaleT4Bold, YappMainColor.textPrimary)
            val details = listOfNotNull(person.teamName, person.position.positionLabelRes()?.let { stringResource(it) })
            if (details.isNotEmpty()) {
                YappText(
                    details.joinToString("  |  "),
                    YappTypography.scaleT2Medium,
                    YappMainColor.textSubtle,
                )
            }
        }
        if (person.isMe) {
            YappText(
                stringResource(DesignSystemR.string.community_myself),
                YappTypography.scaleT2Medium,
                YappMainColor.textSecondary,
                Modifier.background(YappMainColor.basement).padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }
    }
}
