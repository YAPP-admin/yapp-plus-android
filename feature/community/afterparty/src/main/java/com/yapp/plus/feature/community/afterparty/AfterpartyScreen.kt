package com.yapp.plus.feature.community.afterparty

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.main.YappDetailHeader
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.domain.afterparty.model.AfterpartyResponse
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.result.valueOrNull
import com.yapp.plus.feature.community.afterparty.components.AfterpartyAttendeesSection
import com.yapp.plus.feature.community.afterparty.components.AfterpartyContent
import com.yapp.plus.feature.community.afterparty.components.FinishedAfterpartySettlement
import com.yapp.plus.feature.community.afterparty.model.AfterpartyScreenState
import com.yapp.plus.feature.community.components.CommunityError
import com.yapp.plus.feature.community.components.CommunityLoading
import kotlinx.coroutines.delay
import java.time.Instant

private const val AFTERPARTY_CLOCK_REFRESH_MILLIS = 1_000L

@Composable
internal fun AfterpartyScreen(
    state: AfterpartyScreenState,
    onBack: () -> Unit,
    onSettlementClick: (Long) -> Unit,
    onAddSettlement: () -> Unit,
    onVote: (AfterpartyResponse) -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onMoreAttendees: () -> Unit = {},
    onMoreSettlements: () -> Unit = {},
    onRestartPages: () -> Unit = {},
) {
    val detailForClock = state.detail.valueOrNull()
    val currentTime by produceState(Instant.now(), detailForClock?.id, detailForClock?.schedule) {
        while (true) {
            value = Instant.now()
            delay(AFTERPARTY_CLOCK_REFRESH_MILLIS)
        }
    }
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(YappMainColor.surface),
    ) {
        YappDetailHeader(stringResource(R.string.community_attendance), stringResource(R.string.community_back), onBack)
        when (val result = state.detail) {
            null -> CommunityLoading()
            is YappResult.Failure ->
                Box(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    CommunityError(result.reason)
                }

            is YappResult.Success -> {
                val detail = result.value
                val showSettlements = detail.canShowSettlements(currentTime)
                val add =
                    onAddSettlement.takeIf {
                        showSettlements &&
                            state.settlements is YappResult.Success
                    }
                if (showSettlements) {
                    FinishedAfterpartySettlement(
                        detail = detail,
                        state = state,
                        onAddSettlement = add,
                        onSettlementClick = onSettlementClick,
                        snackbarHostState = snackbarHostState,
                        onLoadMore = onMoreSettlements,
                        onRestart = onRestartPages,
                    )
                } else {
                    val scroll = rememberScrollState()
                    AfterpartyContent(
                        detail = detail,
                        submitting = state.submitting,
                        onVote = onVote,
                        onAddSettlement = add,
                        snackbarHostState = snackbarHostState,
                        voteFailure = state.failure,
                        scroll = scroll,
                    ) {
                        AfterpartyAttendeesSection(
                            detail,
                            state,
                            onLoadMore = onMoreAttendees,
                            onRestart = onRestartPages,
                            reachedEnd = scroll.maxValue != Int.MAX_VALUE && !scroll.canScrollForward,
                        )
                    }
                }
            }
        }
    }
}
