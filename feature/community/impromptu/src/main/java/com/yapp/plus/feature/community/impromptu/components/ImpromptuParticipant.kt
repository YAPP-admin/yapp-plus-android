package com.yapp.plus.feature.community.impromptu.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.ui.components.verification.VerificationAvatar
import com.yapp.plus.core.ui.mapper.positionLabelRes
import com.yapp.plus.domain.impromptu.model.ImpromptuParticipant
import com.yapp.plus.core.designsystem.R as DSR
import com.yapp.plus.core.designsystem.theme.YappSpacing as Spacing
import com.yapp.plus.core.designsystem.theme.YappTypography as Typography

@Composable
internal fun ImpromptuParticipantRow(
    member: ImpromptuParticipant,
    generationNumber: Int?,
) {
    val isHost = member.isHost
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.x5)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.x3),
    ) {
        VerificationAvatar(member.position, Spacing.x10, placeholder = false)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.x0_5)) {
            YappText(
                member.name,
                Typography.scaleT4Bold,
                YappMainColor.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.x2),
            ) {
                YappText(
                    generationNumber?.let { stringResource(DSR.string.gathering_generation, it) }
                        ?: stringResource(DSR.string.gathering_unknown),
                    Typography.scaleT3Medium,
                    YappMainColor.textSubtle,
                    Modifier.weight(1f, fill = false),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                VerticalDivider(Modifier.height(Spacing.x2_5), color = YappMainColor.border)
                YappText(
                    member.position.positionLabelRes()?.let { stringResource(it) }
                        ?: stringResource(DSR.string.gathering_unknown),
                    Typography.scaleT3Medium,
                    YappMainColor.textSubtle,
                )
            }
        }
        if (isHost || member.isMe) {
            val label = if (isHost) DSR.string.impromptu_host else DSR.string.impromptu_me
            val tint = if (isHost) YappMainColor.brandContrast else YappMainColor.textSecondary
            ImpromptuBadge(
                text = stringResource(label),
                background = if (isHost) YappMainColor.brandWeakSurface else YappMainColor.basement,
                foreground = tint,
            )
        }
    }
}
