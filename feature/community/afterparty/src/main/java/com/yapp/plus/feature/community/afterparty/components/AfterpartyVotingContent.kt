package com.yapp.plus.feature.community.afterparty.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.surface.YappClickableSurface
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.afterparty.AfterpartyDetail
import com.yapp.plus.domain.afterparty.AfterpartyFailure
import com.yapp.plus.domain.afterparty.AfterpartyResponse
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.feature.community.afterparty.model.AfterpartyScreenState
import com.yapp.plus.feature.community.components.CommunityError
import com.yapp.plus.feature.community.components.CommunityLoading
import com.yapp.plus.feature.community.components.CommunityPerson
import com.yapp.plus.feature.community.settlement.components.SettlementEditorAction
import com.yapp.plus.feature.community.settlement.components.SettlementEventInfo
import com.yapp.plus.feature.community.settlement.components.SettlementNotice
import kotlinx.coroutines.delay
import java.time.Instant

@Composable
internal fun AfterpartyAttendeesSection(
    detail: AfterpartyDetail,
    state: AfterpartyScreenState,
) {
    if (detail.response != AfterpartyResponse.UNANSWERED) {
        Spacer(
            Modifier
                .height(8.dp)
                .fillMaxWidth()
                .background(YappMainColor.basement),
        )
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
internal fun AfterpartyInformation(detail: AfterpartyDetail) {
    SettlementEventInfo(detail, showDeadline = true)
}

@Composable
internal fun AfterpartyContent(
    detail: AfterpartyDetail,
    submitting: Boolean,
    onVote: (AfterpartyResponse) -> Unit,
    onAddSettlement: (() -> Unit)? = null,
    snackbarHostState: SnackbarHostState? = null,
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
    var pendingVote by rememberSaveable(detail.id, detail.response, canVote) {
        mutableStateOf<AfterpartyResponse?>(null)
    }
    val showChoices = canVote && detail.response == AfterpartyResponse.UNANSWERED
    val showEditSheet = canVote && editing && detail.response != AfterpartyResponse.UNANSWERED
    Column(
        Modifier
            .fillMaxSize()
            .background(YappMainColor.surface),
    ) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            AfterpartyInformation(detail)
            Spacer(
                Modifier
                    .height(8.dp)
                    .fillMaxWidth()
                    .background(YappMainColor.basement),
            )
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
        if (snackbarHostState != null) {
            SettlementCreatedSnackbarHost(snackbarHostState)
        }
        if (snackbarHostState?.currentSnackbarData == null && confirmationText != null) {
            SettlementNotice(confirmationText, onDismissVoteConfirmation)
        }
        if (showChoices) {
            SettlementEditorAction(
                text = stringResource(if (submitting) R.string.community_sending else R.string.community_submit),
                onClick = { pendingVote = selected },
                enabled =
                    !submitting &&
                        selected != AfterpartyResponse.UNANSWERED &&
                        selected != detail.response,
            )
        } else {
            onAddSettlement?.let { AddSettlementAction(it) }
        }
    }
    pendingVote?.let { response ->
        AfterpartyVoteConfirmationDialog(
            response = response,
            onConfirm = {
                pendingVote?.let { confirmed ->
                    pendingVote = null
                    if (canVote && !submitting) onVote(confirmed)
                }
            },
            onDismiss = { pendingVote = null },
        )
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
