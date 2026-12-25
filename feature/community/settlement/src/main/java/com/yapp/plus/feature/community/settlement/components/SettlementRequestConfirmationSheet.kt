package com.yapp.plus.feature.community.settlement.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonSize
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.components.popup.YappBottomSheet
import com.yapp.plus.core.designsystem.components.popup.YappBottomSheetVariant
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.mapper.positionLabelRes
import com.yapp.plus.core.ui.mapper.profileAvatarRes
import com.yapp.plus.domain.settlement.model.SettlementCandidate

@Composable
internal fun SettlementRequestConfirmationSheet(
    totalAmount: Long,
    recipients: List<SettlementCandidate?>,
    perPersonAmount: Long,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val recipientCount = recipients.size
    YappBottomSheet(
        onDismissRequest = onDismiss,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        showHandle = true,
        title = null,
        body = null,
        confirmText = null,
        dismissText = null,
        showActions = false,
        variant = YappBottomSheetVariant.Home,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            YappText(
                text = stringResource(R.string.community_settlement_confirm_total, money(totalAmount)),
                style = YappTypography.scaleT7Bold,
                color = YappMainColor.textPrimary,
            )
            YappText(
                text = stringResource(R.string.community_settlement_confirm_count, recipientCount + 1),
                style = YappTypography.scaleT4Regular,
                color = YappMainColor.textSecondary,
            )
        }
        LazyColumn(
            modifier = Modifier.weight(1f, fill = false).heightIn(max = 290.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                SettlementConfirmationParticipantRow(
                    candidate = null,
                    amount = totalAmount - perPersonAmount * recipientCount,
                    isOwner = true,
                )
            }
            items(recipients) { recipient ->
                SettlementConfirmationParticipantRow(
                    candidate = recipient,
                    amount = perPersonAmount,
                    isOwner = false,
                )
            }
        }
        YappButton(
            text = stringResource(R.string.community_settlement_confirm_action),
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth(),
            variant = YappButtonVariant.BrandAction,
            size = YappButtonSize.MainAction,
        )
    }
}

@Composable
internal fun SettlementConfirmationParticipantRow(
    candidate: SettlementCandidate?,
    amount: Long,
    isOwner: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painterResource(candidate?.position.profileAvatarRes() ?: R.drawable.graphic_profile_avatar_server),
            contentDescription = null,
            modifier = Modifier.size(42.dp),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            YappText(
                text =
                    if (isOwner) {
                        stringResource(R.string.community_myself)
                    } else {
                        candidate?.name ?: stringResource(R.string.community_unknown_value)
                    },
                style = YappTypography.scaleT4Bold,
                color = YappMainColor.textPrimary,
            )
            val details =
                listOfNotNull(
                    candidate?.teamName,
                    candidate?.position.positionLabelRes()?.let { stringResource(it) },
                ).joinToString("  |  ")
            if (details.isNotEmpty()) {
                YappText(details, YappTypography.scaleT3Medium, YappMainColor.textSubtle)
            }
        }
        YappText(money(amount), YappTypography.scaleT5Bold, YappMainColor.textPrimary)
    }
}
