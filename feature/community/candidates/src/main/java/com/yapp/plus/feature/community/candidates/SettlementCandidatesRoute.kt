package com.yapp.plus.feature.community.candidates

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.plus.core.designsystem.components.main.YappDetailHeader
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.settlement.model.SettlementCandidate
import com.yapp.plus.feature.community.candidates.components.CandidatesAction
import com.yapp.plus.feature.community.candidates.components.SettlementCandidateHeader
import com.yapp.plus.feature.community.candidates.components.SettlementCandidateRow
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
fun SettlementCandidatesRoute(
    initialCandidates: List<SettlementCandidate>,
    initialSelected: Set<Long>,
    onBack: () -> Unit,
    onSelectionChanged: (Set<Long>) -> Unit,
) {
    val viewModel: SettlementCandidatesViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialCandidates, initialSelected) {
        viewModel.initCandidates(initialCandidates, initialSelected)
    }

    LaunchedEffect(Unit) {
        viewModel.loadGenerations()
    }

    val matchingCandidates = state.matchingCandidates
    Column(
        Modifier
            .fillMaxSize()
            .background(YappMainColor.surface),
    ) {
        YappDetailHeader(
            stringResource(DesignSystemR.string.community_candidates),
            stringResource(DesignSystemR.string.community_back),
            onBack,
        )
        SettlementCandidateHeader(
            candidates = state.candidates,
            selected = state.selected,
            query = state.query,
            generations = if (state.canFilterByGeneration) state.generations else emptyList(),
            selectedGenerationId = state.selectedGenerationId,
            generationOptionsFailed = state.generationOptionsFailed,
            onQuery = viewModel::updateQuery,
            onGenerationSelected = viewModel::selectGeneration,
            onRetryGenerationOptions = { viewModel.loadGenerations(retry = true) },
            onRemove = { userId ->
                viewModel.removeCandidate(userId)
                onSelectionChanged(viewModel.uiState.value.selected)
            },
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding =
                androidx.compose.foundation.layout.PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = 24.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                YappText(
                    stringResource(DesignSystemR.string.community_roster_total, matchingCandidates.size),
                    YappTypography.scaleT3Regular,
                    YappMainColor.textSubtle,
                )
            }
            items(matchingCandidates, key = { it.userId }) { person ->
                SettlementCandidateRow(
                    name = person.name,
                    team = person.teamName,
                    position = person.position,
                    isChecked = person.userId in state.selected,
                    isOwner = false,
                ) { checked ->
                    viewModel.toggleCandidate(person.userId, checked)
                    onSelectionChanged(viewModel.uiState.value.selected)
                }
            }
        }
        CandidatesAction(
            stringResource(DesignSystemR.string.community_roster_next),
            enabled = true,
            onClick = onBack,
        )
    }
}
