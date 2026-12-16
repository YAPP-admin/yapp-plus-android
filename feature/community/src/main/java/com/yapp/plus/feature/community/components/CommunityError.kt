package com.yapp.plus.feature.community.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
fun CommunityError(
    reason: AfterpartyFailure? = null,
    isRequest: Boolean = false,
) {
    val message =
        when (reason) {
            AfterpartyFailure.SettlementVotingOpen -> DesignSystemR.string.community_settlement_voting_open
            AfterpartyFailure.VotingClosed -> DesignSystemR.string.community_voting_closed
            AfterpartyFailure.NotFound -> DesignSystemR.string.community_missing
            AfterpartyFailure.AuthenticationRequired, AfterpartyFailure.Forbidden,
            AfterpartyFailure.ResponseRequired,
            -> DesignSystemR.string.community_forbidden
            AfterpartyFailure.InvalidRequest -> DesignSystemR.string.community_invalid
            AfterpartyFailure.RevisionConflict -> DesignSystemR.string.community_conflict
            AfterpartyFailure.FinancialEditLocked -> DesignSystemR.string.community_locked
            else ->
                if (isRequest) {
                    DesignSystemR.string.community_request_error
                } else {
                    DesignSystemR.string.community_loading_error
                }
        }
    YappText(stringResource(message), YappTypography.scaleT3Medium, YappMainColor.critical)
}
