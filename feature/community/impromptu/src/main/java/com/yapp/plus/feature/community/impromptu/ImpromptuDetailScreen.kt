package com.yapp.plus.feature.community.impromptu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.feature.community.impromptu.components.ImpromptuCover
import com.yapp.plus.feature.community.impromptu.components.ImpromptuDetailFooter
import com.yapp.plus.feature.community.impromptu.components.ImpromptuDetailHeader
import com.yapp.plus.feature.community.impromptu.components.ImpromptuDetailInfo
import com.yapp.plus.feature.community.impromptu.components.ImpromptuFeedback
import com.yapp.plus.feature.community.impromptu.components.ImpromptuMembersHeader
import com.yapp.plus.feature.community.impromptu.components.ImpromptuParticipantRow
import com.yapp.plus.core.designsystem.theme.YappSpacing as Spacing

@Composable
fun ImpromptuDetailScreen(
    state: ImpromptuDetailState,
    onBack: () -> Unit,
    onManage: () -> Unit,
    onAction: (ImpromptuDetailAction) -> Unit,
    onOpenChat: (String) -> Unit,
    onDetailRetry: () -> Unit,
    onMembersRetry: () -> Unit,
    onPhotoError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val content = state as? ImpromptuDetailState.Content
    Column(
        modifier
            .fillMaxSize()
            .background(YappMainColor.surface),
    ) {
        ImpromptuDetailHeader(
            canManage = content?.canManage == true,
            onBack = onBack,
            onManage = onManage,
        )
        LazyColumn(Modifier.weight(1f)) {
            when (state) {
                ImpromptuDetailState.Loading ->
                    item {
                        ImpromptuFeedback(isLoading = true, onRetry = onDetailRetry)
                    }
                ImpromptuDetailState.Error ->
                    item {
                        ImpromptuFeedback(isLoading = false, onRetry = onDetailRetry)
                    }
                is ImpromptuDetailState.Content -> {
                    state.coverUrl?.takeIf { it.isNotBlank() }?.let { url ->
                        item {
                            ImpromptuCover(url, onPhotoError)
                            Spacer(
                                Modifier
                                    .fillMaxWidth()
                                    .height(Spacing.x2)
                                    .background(YappMainColor.basement),
                            )
                        }
                    }
                    item { ImpromptuDetailInfo(state.detail, onOpenChat) }
                    impromptuMembers(state.members, onMembersRetry)
                }
            }
        }
        content?.action?.let { action ->
            ImpromptuDetailFooter(action, content.isActionEnabled) { onAction(action) }
        }
    }
}

private fun LazyListScope.impromptuMembers(
    state: ImpromptuMembersState,
    onRetry: () -> Unit,
) {
    item {
        Spacer(
            Modifier
                .fillMaxWidth()
                .height(Spacing.x2)
                .background(YappMainColor.basement),
        )
        ImpromptuMembersHeader(state as? ImpromptuMembersState.Content)
    }
    when (state) {
        ImpromptuMembersState.Loading ->
            item {
                ImpromptuFeedback(isLoading = true, onRetry = onRetry)
            }
        ImpromptuMembersState.Error ->
            item {
                ImpromptuFeedback(isLoading = false, onRetry = onRetry)
            }
        is ImpromptuMembersState.Content ->
            itemsIndexed(state.members) { index, member ->
                if (index > 0) Spacer(Modifier.height(Spacing.x3))
                ImpromptuParticipantRow(member.participant, member.generationNumber)
            }
    }
    item { Spacer(Modifier.height(Spacing.x6)) }
}
