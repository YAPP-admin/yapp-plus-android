package com.yapp.plus.feature.community.afterparty.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.snackbar.YappSnackbarHost
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.afterparty.model.AfterpartyDetail
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.feature.community.afterparty.model.AfterpartyScreenState
import com.yapp.plus.feature.community.components.CommunityError
import com.yapp.plus.feature.community.components.CommunityLoading
import com.yapp.plus.feature.community.components.CommunityPageFooter
import com.yapp.plus.feature.community.settlement.components.SettlementEditorAction
import com.yapp.plus.feature.community.settlement.components.SettlementEventInfo
import com.yapp.plus.feature.community.settlement.components.SettlementRow

@Composable
internal fun FinishedAfterpartySettlement(
    detail: AfterpartyDetail,
    state: AfterpartyScreenState,
    onAddSettlement: (() -> Unit)?,
    onSettlementClick: (Long) -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onLoadMore: () -> Unit = {},
    onRestart: () -> Unit = onLoadMore,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(YappMainColor.basement),
    ) {
        Box(Modifier.weight(1f)) {
            val scroll = rememberScrollState()
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(scroll),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SettlementEventInfo(detail, showDeadline = true)
                AfterpartySettlementSection(state, onSettlementClick)
                CommunityPageFooter(
                    state.settlementPage,
                    onLoadMore,
                    reachedEnd = scroll.maxValue != Int.MAX_VALUE && !scroll.canScrollForward,
                    onRestart = onRestart,
                )
            }
            YappSnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
        }
        onAddSettlement?.let { AddSettlementAction(it) }
    }
}

@Composable
internal fun AddSettlementAction(onClick: () -> Unit) {
    Box(Modifier.background(YappMainColor.surface)) {
        SettlementEditorAction(
            text = stringResource(R.string.community_settlement_add),
            enabled = true,
            onClick = onClick,
        )
    }
}

@Composable
internal fun AfterpartySettlementSection(
    state: AfterpartyScreenState,
    onSettlementClick: (Long) -> Unit,
    contentPadding: Dp = 20.dp,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(YappMainColor.surface)
            .padding(horizontal = contentPadding, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        YappText(
            stringResource(R.string.community_settlement),
            YappTypography.scaleT5Bold,
            YappMainColor.textPrimary,
        )
        YappText(
            stringResource(R.string.community_settlement_guide),
            YappTypography.scaleT4Regular,
            YappMainColor.textSecondary,
        )
        when (val settlements = state.settlements) {
            null -> CommunityLoading()
            is YappResult.Failure -> CommunityError(settlements.reason)
            is YappResult.Success -> {
                if (settlements.value.isEmpty()) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 75.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        YappText(
                            stringResource(R.string.community_settlement_empty),
                            YappTypography.scaleT4Regular,
                            YappMainColor.textFaint,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    Column(Modifier.padding(top = 8.dp)) {
                        settlements.value.forEachIndexed { index, row ->
                            if (index > 0) HorizontalDivider(color = YappMainColor.dividerMuted)
                            SettlementRow(
                                row,
                                state.ownerSummaries[row.id]?.perPersonAmount,
                            ) { onSettlementClick(row.id) }
                        }
                    }
                }
            }
        }
    }
}
