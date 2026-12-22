package com.yapp.plus.feature.community.gathering

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.main.YappDetailHeader
import com.yapp.plus.core.designsystem.components.refresh.YappPullToRefreshBox
import com.yapp.plus.core.designsystem.components.tab.YappContentTab
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.mapper.positionLabelRes
import com.yapp.plus.core.ui.mapper.profileAvatarRes
import com.yapp.plus.domain.gathering.model.GatheringParticipant
import com.yapp.plus.domain.gathering.model.GatheringWeek

@Composable
fun GatheringDetailScreen(
    state: GatheringDetailState,
    isActivitySelected: Boolean,
    onTab: (Boolean) -> Unit,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onParticipantsRetry: () -> Unit,
    onActivityRetry: () -> Unit,
    onMore: () -> Unit,
    onPost: (Long) -> Unit,
) {
    Column(Modifier.fillMaxSize().background(YappMainColor.surface)) {
        YappDetailHeader(
            stringResource(R.string.gathering_title),
            stringResource(R.string.gathering_back),
            onBack,
        )
        YappPullToRefreshBox(
            isRefreshing = state.isLoadingParticipants && state.participants != null,
            onRefresh = onRefresh,
        ) {
            LazyColumn(Modifier.fillMaxSize()) {
                state.participants?.let { info ->
                    item {
                        GatheringImage(
                            info.thumbnailUrl,
                            null,
                            Modifier.fillMaxWidth().height(180.dp),
                        )
                        Column(
                            Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            YappText(
                                stringResource(R.string.gathering_title),
                                YappTypography.scaleT2Medium,
                                YappMainColor.informativeContrast,
                            )
                            YappText(
                                info.title,
                                YappTypography.scaleT8Bold,
                                YappMainColor.textPrimary,
                            )
                            YappText(
                                info.subtitle,
                                YappTypography.scaleT3Regular,
                                YappMainColor.textSecondary,
                            )
                        }
                    }
                }
                item {
                    GatheringFeedback(
                        state.participantsFailure,
                        state.isLoadingParticipants && state.participants == null,
                        onParticipantsRetry,
                    )
                }
                item {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        YappContentTab(
                            stringResource(R.string.gathering_participants),
                            !isActivitySelected,
                            Modifier.weight(1f),
                        ) { onTab(false) }
                        YappContentTab(
                            stringResource(R.string.gathering_activity),
                            isActivitySelected,
                            Modifier.weight(1f),
                        ) { onTab(true) }
                    }
                }
                if (isActivitySelected) {
                    item { GatheringWeeks(state.weeks) }
                    items(
                        state.activity.items,
                        key = { it.id },
                    ) { post -> GatheringPostCard(post, { onPost(post.id) }) }
                    if (state.activity.isLoaded &&
                        state.activity.items.isEmpty() &&
                        state.activity.failure == null
                    ) {
                        item {
                            YappText(
                                stringResource(R.string.gathering_activity_empty),
                                YappTypography.scaleT4Regular,
                                YappMainColor.textSubtle,
                                Modifier.padding(20.dp),
                            )
                        }
                    }
                    item {
                        GatheringFeedback(
                            state.activity.failure,
                            state.activity.isLoading,
                            onActivityRetry,
                        )
                    }
                    if (state.activity.nextCursor != null) {
                        item {
                            LaunchedEffect(state.activity.items.size) { onMore() }
                            YappButton(
                                stringResource(R.string.gathering_more),
                                onMore,
                                enabled = !state.activity.isLoading,
                            )
                        }
                    }
                    if (state.canWrite) {
                        item {
                            Column(
                                Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                YappText(
                                    stringResource(R.string.gathering_prepare),
                                    YappTypography.scaleT3Regular,
                                    YappMainColor.textSubtle,
                                )
                                YappButton(
                                    stringResource(R.string.gathering_certify),
                                    {},
                                    Modifier.fillMaxWidth(),
                                    enabled = false,
                                )
                            }
                        }
                    }
                } else {
                    items(
                        state.participants?.participants.orEmpty(),
                    ) { participant -> GatheringParticipantRow(participant) }
                }
            }
        }
    }
}

@Composable
internal fun GatheringParticipantRow(participant: GatheringParticipant) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val avatar = participant.position.profileAvatarRes()
        if (avatar != null) {
            Image(painterResource(avatar), null, Modifier.size(40.dp))
        } else {
            Box(Modifier.size(40.dp).background(YappMainColor.neutralWeakAlpha, CircleShape))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            YappText(participant.name, YappTypography.scaleT4Bold, YappMainColor.textPrimary)
            val position =
                participant.position.positionLabelRes()?.let { stringResource(it) }
                    ?: stringResource(R.string.gathering_unknown)
            val generation =
                participant.generationNumber?.let {
                    stringResource(
                        R.string.gathering_generation,
                        it,
                    )
                }
                    ?: stringResource(R.string.gathering_unknown)
            YappText(
                "$position | $generation",
                YappTypography.scaleT3Regular,
                YappMainColor.textSubtle,
            )
        }
        if (participant.isLeader) {
            YappText(
                stringResource(R.string.gathering_leader),
                YappTypography.scaleT2Medium,
                YappMainColor.brand,
            )
        }
    }
}

@Composable
internal fun GatheringWeeks(weeks: List<GatheringWeek>) {
    Column(
        Modifier.fillMaxWidth().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        YappText(
            stringResource(R.string.gathering_record),
            YappTypography.scaleT4Bold,
            YappMainColor.textPrimary,
        )
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            weeks.forEach { week ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val description =
                        stringResource(
                            if (week.isCompleted) {
                                R.string.gathering_complete
                            } else {
                                R.string.gathering_incomplete
                            },
                        )
                    Image(
                        painterResource(
                            if (week.isCompleted) {
                                R.drawable.gathering_stamp_complete
                            } else {
                                R.drawable.gathering_stamp_none
                            },
                        ),
                        description,
                        Modifier.size(36.dp),
                    )
                    YappText(
                        stringResource(R.string.gathering_week, week.week),
                        YappTypography.scaleT2Medium,
                        YappMainColor.textSubtle,
                    )
                }
            }
        }
    }
}
