package com.yapp.plus.feature.main.community

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.plus.core.designsystem.components.surface.YappClickableSurface
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.afterparty.AfterpartyDetail
import com.yapp.plus.domain.afterparty.AfterpartyFailure
import com.yapp.plus.domain.afterparty.AfterpartyResponse
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.feature.main.community.components.AfterpartyResponseSummary
import com.yapp.plus.feature.main.community.components.AfterpartySurveyRound
import com.yapp.plus.feature.main.community.components.AfterpartyVoteEditSheet
import com.yapp.plus.feature.main.community.components.AfterpartyVoteGuidance
import com.yapp.plus.feature.main.community.components.AfterpartyVoteOptions
import com.yapp.plus.feature.main.community.components.CommunityError
import com.yapp.plus.feature.main.community.components.CommunityHeader
import com.yapp.plus.feature.main.community.components.CommunityLoading
import com.yapp.plus.feature.main.community.components.CommunityPerson
import com.yapp.plus.feature.main.community.components.SettlementEditorAction
import com.yapp.plus.feature.main.community.components.SettlementEventInfo
import com.yapp.plus.feature.main.community.components.SettlementNotice
import com.yapp.plus.feature.main.community.components.SettlementRow
import com.yapp.plus.feature.main.community.components.label
import kotlinx.coroutines.delay
import java.time.Instant

@Composable
fun AfterpartyRoute(
    id: Long,
    onBack: () -> Unit,
    onSettlementClick: (Long) -> Unit,
    onAddSettlement: () -> Unit,
    settlementRecipientCount: Int? = null,
    onDismissSettlementNotice: () -> Unit = {},
) {
    val vm: AfterpartyViewModel = hiltViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.load(id) }
    AfterpartyScreen(
        state,
        onBack,
        onSettlementClick,
        onAddSettlement,
        { vm.vote(it) },
        settlementRecipientCount,
        onDismissSettlementNotice,
        onDismissVoteConfirmation = vm::dismissVoteConfirmation,
    )
}

@Composable
internal fun AfterpartyScreen(
    state: AfterpartyScreenState,
    onBack: () -> Unit,
    onSettlementClick: (Long) -> Unit,
    onAddSettlement: () -> Unit,
    onVote: (AfterpartyResponse) -> Unit,
    settlementRecipientCount: Int? = null,
    onDismissSettlementNotice: () -> Unit = {},
    onDismissVoteConfirmation: () -> Unit = {},
) {
    val detailForClock = state.detail.valueOrNull()
    val currentTime by produceState(Instant.now(), detailForClock?.id, detailForClock?.schedule) {
        while (true) {
            value = Instant.now()
            delay(1000)
        }
    }
    Column(Modifier.fillMaxSize().background(YappMainColor.surface)) {
        CommunityHeader(stringResource(R.string.community_attendance), onBack)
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
                val notice =
                    settlementRecipientCount?.let {
                        stringResource(R.string.community_settlement_created, it)
                    }
                if (showSettlements) {
                    FinishedAfterpartySettlement(
                        detail,
                        state,
                        add,
                        notice,
                        onDismissSettlementNotice,
                        onSettlementClick,
                    )
                } else {
                    AfterpartyContent(
                        detail = detail,
                        submitting = state.submitting,
                        onVote = onVote,
                        onAddSettlement = add,
                        settlementNotice = notice,
                        onDismissSettlementNotice = onDismissSettlementNotice,
                        voteConfirmation = state.voteConfirmation,
                        onDismissVoteConfirmation = onDismissVoteConfirmation,
                        voteFailure = state.failure,
                    ) {
                        AfterpartySections(detail, state)
                    }
                }
            }
        }
    }
}

@Composable
private fun FinishedAfterpartySettlement(
    detail: AfterpartyDetail,
    state: AfterpartyScreenState,
    onAddSettlement: (() -> Unit)?,
    notice: String?,
    onDismissNotice: () -> Unit,
    onSettlementClick: (Long) -> Unit,
) {
    Column(Modifier.fillMaxSize().background(YappMainColor.basement)) {
        Box(Modifier.weight(1f)) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SettlementEventInfo(detail, showDeadline = true)
                AfterpartySettlementSection(state, onSettlementClick)
            }
            notice?.let {
                SettlementNotice(it, onDismissNotice, Modifier.align(Alignment.BottomCenter))
            }
        }
        onAddSettlement?.let { AddSettlementAction(it) }
    }
}

@Composable
private fun AddSettlementAction(onClick: () -> Unit) {
    Box(Modifier.background(YappMainColor.surface)) {
        SettlementEditorAction(
            text = stringResource(R.string.community_settlement_add),
            enabled = true,
            onClick = onClick,
        )
    }
}

@Composable
private fun AfterpartySections(
    detail: AfterpartyDetail,
    state: AfterpartyScreenState,
) {
    if (detail.response != AfterpartyResponse.UNANSWERED) {
        Spacer(Modifier.height(8.dp).fillMaxWidth().background(YappMainColor.basement))
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            detail.attendingCount?.let {
                YappText(
                    stringResource(R.string.community_attendees, it),
                    YappTypography.scaleT3Regular,
                    YappMainColor.textSubtle,
                )
            }
            when (val roster = state.attendees) {
                null -> if (state.settlements != null) CommunityLoading() else Unit
                is YappResult.Failure -> CommunityError(roster.reason)
                is YappResult.Success -> roster.value.forEach { CommunityPerson(it) }
            }
        }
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
                    Box(Modifier.fillMaxWidth().heightIn(min = 75.dp), contentAlignment = Alignment.Center) {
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

@Composable
internal fun AfterpartyInformation(detail: AfterpartyDetail) {
    SettlementEventInfo(detail, showDeadline = true)
}

@Composable
internal fun AfterpartyContent(
    detail: AfterpartyDetail,
    submitting: Boolean,
    onVote: (AfterpartyResponse) -> Unit,
    onAddSettlement: (() -> Unit)? = null,
    settlementNotice: String? = null,
    onDismissSettlementNotice: () -> Unit = {},
    voteConfirmation: AfterpartyResponse? = null,
    onDismissVoteConfirmation: () -> Unit = {},
    voteFailure: AfterpartyFailure? = null,
    content: @Composable () -> Unit,
) {
    val now by produceState(Instant.now(), detail.schedule.deadline) {
        val currentTime = Instant.now()
        value = currentTime
        delay(
            java.time.Duration
                .between(currentTime, detail.schedule.deadline)
                .toMillis()
                .coerceAtLeast(0),
        )
        value = detail.schedule.deadline
    }
    val canVote = detail.canVote(now)
    var editing by rememberSaveable(detail.id, detail.response, canVote) { mutableStateOf(false) }
    var selected by rememberSaveable(detail.id, detail.response, canVote) {
        mutableStateOf(detail.response)
    }
    val showChoices = canVote && detail.response == AfterpartyResponse.UNANSWERED
    val showEditSheet = canVote && editing && detail.response != AfterpartyResponse.UNANSWERED
    Column(Modifier.fillMaxSize().background(YappMainColor.surface)) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            AfterpartyInformation(detail)
            Spacer(Modifier.height(8.dp).fillMaxWidth().background(YappMainColor.basement))
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    YappText(
                        stringResource(R.string.community_choice),
                        YappTypography.scaleT5Bold,
                        YappMainColor.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    if (canVote && !showChoices) {
                        YappClickableSurface(
                            onClick = {
                                selected = detail.response
                                editing = true
                            },
                            color = YappMainColor.surface,
                        ) {
                            YappText(
                                stringResource(R.string.community_edit_response),
                                YappTypography.scaleT3Regular,
                                YappMainColor.textSubtle,
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                    }
                }
                if (showChoices) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AfterpartySurveyRound(detail.schedule.startsAt)
                        AfterpartyVoteOptions(selected, submitting, onSelected = { selected = it })
                    }
                    AfterpartyVoteGuidance(stringResource(R.string.community_edit_response_body))
                } else {
                    if (detail.response != AfterpartyResponse.UNANSWERED) {
                        AfterpartyResponseSummary(detail.response)
                    }
                    val guidance =
                        if (canVote) {
                            R.string.community_response_change_guide
                        } else {
                            R.string.community_voting_closed
                        }
                    AfterpartyVoteGuidance(stringResource(guidance))
                }
            }
            content()
        }
        if (!showEditSheet) {
            voteFailure?.let { failure ->
                Box(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                    CommunityError(failure, isRequest = true)
                }
            }
        }
        val confirmationText =
            voteConfirmation?.let {
                stringResource(R.string.community_vote_submitted, stringResource(it.label()))
            }
        if (settlementNotice != null) {
            SettlementNotice(settlementNotice, onDismissSettlementNotice)
        } else if (confirmationText != null) {
            SettlementNotice(confirmationText, onDismissVoteConfirmation)
        }
        if (showChoices) {
            SettlementEditorAction(
                text = stringResource(if (submitting) R.string.community_sending else R.string.community_submit),
                onClick = { onVote(selected) },
                enabled =
                    !submitting &&
                        selected != AfterpartyResponse.UNANSWERED &&
                        selected != detail.response,
            )
        } else {
            onAddSettlement?.let { AddSettlementAction(it) }
        }
    }
    if (showEditSheet) {
        AfterpartyVoteEditSheet(
            selected = selected,
            currentResponse = detail.response,
            startsAt = detail.schedule.startsAt,
            submitting = submitting,
            failure = voteFailure,
            onSelected = { selected = it },
            onSubmit = { onVote(selected) },
            onDismiss = {
                if (!submitting) {
                    editing = false
                    selected = detail.response
                }
            },
        )
    }
}
