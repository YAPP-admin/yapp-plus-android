package com.yapp.plus.feature.community.afterparty

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.ui.ObserveAsEvents
import com.yapp.plus.domain.result.valueOrNull
import com.yapp.plus.feature.community.afterparty.components.label
import com.yapp.plus.feature.community.afterparty.model.AfterpartyEvent
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.Instant

@Composable
fun AfterpartyRoute(
    id: Long,
    onBack: () -> Unit,
    onSettlementClick: (Long) -> Unit,
    onAddSettlement: () -> Unit,
    settlementRecipientCount: Int? = null,
    onSettlementResultConsumed: () -> Unit = {},
) {
    val vm: AfterpartyViewModel = hiltViewModel()
    val state by vm.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.load(id) }
    val detail = state.detail.valueOrNull()
    LaunchedEffect(detail?.id, detail?.schedule?.deadline, detail?.settlementOpen) {
        if (detail != null && !detail.settlementOpen) {
            val remaining = Duration.between(Instant.now(), detail.schedule.deadline).toMillis()
            delay(remaining.coerceAtLeast(0))
            vm.load(detail.id)
        }
    }
    val snackbarHostState = remember(vm) { SnackbarHostState() }
    val resources = LocalResources.current
    val confirm = stringResource(R.string.community_confirm)
    val consumeSettlementResult by rememberUpdatedState(onSettlementResultConsumed)

    LaunchedEffect(vm, settlementRecipientCount) {
        if (settlementRecipientCount != null) {
            vm.onSettlementCreated(settlementRecipientCount)
            consumeSettlementResult()
        }
    }
    ObserveAsEvents(vm.events) { event ->
        val message =
            when (event) {
                is AfterpartyEvent.SettlementCreated ->
                    resources.getString(R.string.community_settlement_created, event.recipientCount)
                is AfterpartyEvent.VoteSubmitted ->
                    resources.getString(
                        R.string.community_vote_submitted,
                        resources.getString(event.response.label()),
                    )
            }
        snackbarHostState.showSnackbar(
            message = message,
            actionLabel = confirm,
            duration = SnackbarDuration.Short,
        )
    }
    AfterpartyScreen(
        state = state,
        onBack = onBack,
        onSettlementClick = onSettlementClick,
        onAddSettlement = onAddSettlement,
        onVote = { vm.vote(it) },
        snackbarHostState = snackbarHostState,
        onMoreAttendees = vm::loadMoreAttendees,
        onMoreSettlements = vm::loadMoreSettlements,
        onRestartPages = { vm.load(id) },
    )
}
