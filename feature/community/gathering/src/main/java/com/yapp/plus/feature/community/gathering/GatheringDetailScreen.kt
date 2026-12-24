package com.yapp.plus.feature.community.gathering

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
import com.yapp.plus.feature.community.gathering.components.GatheringBadge
import com.yapp.plus.core.designsystem.R as DesignSystemR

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
            stringResource(DesignSystemR.string.gathering_title),
            stringResource(DesignSystemR.string.gathering_back),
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
                            Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            GatheringBadge(
                                text = stringResource(DesignSystemR.string.gathering_title),
                                background = YappMainColor.informativeWeak,
                                foreground = YappMainColor.session,
                            )
                            YappText(
                                info.title,
                                YappTypography.scaleT8Bold,
                                YappMainColor.textPrimary,
                            )
                            YappText(
                                info.subtitle,
                                YappTypography.scaleT4Regular,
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
                            stringResource(DesignSystemR.string.gathering_participants),
                            !isActivitySelected,
                            Modifier.weight(1f),
                        ) { onTab(false) }
                        YappContentTab(
                            stringResource(DesignSystemR.string.gathering_activity),
                            isActivitySelected,
                            Modifier.weight(1f),
                        ) { onTab(true) }
                    }
                }
                if (isActivitySelected) {
                    item { GatheringWeeks(state.weeks, state.canWrite) }
                    val posts = state.activity.items
                    itemsIndexed(posts, key = { _, post -> post.id }) { index, post ->
                        HorizontalDivider(thickness = 8.dp, color = YappMainColor.basement)
                        if (posts.getOrNull(index - 1)?.week != post.week) {
                            GatheringWeekHeader(post.week)
                        }
                        GatheringPostCard(post) { onPost(post.id) }
                    }
                    if (state.activity.isLoaded &&
                        state.activity.items.isEmpty() &&
                        state.activity.failure == null
                    ) {
                        item {
                            YappText(
                                stringResource(DesignSystemR.string.gathering_activity_empty),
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
                                stringResource(DesignSystemR.string.gathering_more),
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
                                    stringResource(DesignSystemR.string.gathering_prepare),
                                    YappTypography.scaleT3Regular,
                                    YappMainColor.textSubtle,
                                )
                                YappButton(
                                    stringResource(DesignSystemR.string.gathering_certify),
                                    {},
                                    Modifier.fillMaxWidth(),
                                    enabled = false,
                                )
                            }
                        }
                    }
                } else {
                    itemsIndexed(state.participants?.participants.orEmpty()) { index, participant ->
                        GatheringParticipantRow(
                            participant,
                            Modifier.padding(top = if (index == 0) 20.dp else 12.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun GatheringParticipantRow(
    participant: GatheringParticipant,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val avatar = participant.position.profileAvatarRes()
        if (avatar != null) {
            Image(painterResource(avatar), null, Modifier.size(40.dp))
        } else {
            Box(Modifier.size(40.dp).background(YappMainColor.neutralWeakAlpha, CircleShape))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            YappText(participant.name, YappTypography.scaleT4Bold, YappMainColor.textPrimary)
            val position =
                participant.position.positionLabelRes()?.let { stringResource(it) }
                    ?: stringResource(DesignSystemR.string.gathering_unknown)
            val generation =
                participant.generationNumber?.let {
                    stringResource(
                        DesignSystemR.string.gathering_generation,
                        it,
                    )
                }
                    ?: stringResource(DesignSystemR.string.gathering_unknown)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                YappText(position, YappTypography.scaleT3Medium, YappMainColor.textSubtle)
                VerticalDivider(Modifier.height(10.dp), color = YappMainColor.dividerWeak)
                YappText(generation, YappTypography.scaleT3Medium, YappMainColor.textSubtle)
            }
        }
        if (participant.isLeader) {
            GatheringBadge(
                text = stringResource(DesignSystemR.string.gathering_leader),
                background = YappMainColor.brandWeakSurface,
                foreground = YappMainColor.brandContrast,
            )
        }
    }
}

@Composable
internal fun GatheringWeekHeader(week: Int) {
    YappText(
        text = stringResource(DesignSystemR.string.gathering_week, week),
        style = YappTypography.scaleT5Bold,
        color = YappMainColor.textPrimary,
        modifier =
            Modifier
                .fillMaxWidth()
                .semantics { heading() }
                .padding(horizontal = 20.dp, vertical = 16.dp),
    )
    HorizontalDivider(color = YappMainColor.dividerMuted)
}

@Composable
internal fun GatheringWeeks(
    weeks: List<GatheringWeek>,
    canWrite: Boolean,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        YappText(
            stringResource(DesignSystemR.string.gathering_record),
            YappTypography.scaleT5Bold,
            YappMainColor.textPrimary,
        )
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val width = (maxWidth / weeks.size.coerceAtLeast(1)).coerceAtLeast(48.dp)
            Row(Modifier.horizontalScroll(rememberScrollState())) {
                for (week in weeks) {
                    // 종료된 모임도 마지막 주차를 반환하므로 활동 중임이 확인될 때만 강조한다.
                    GatheringWeekStamp(
                        week = week,
                        isCurrent = canWrite && week == weeks.last(),
                        modifier = Modifier.width(width),
                    )
                }
            }
        }
    }
}

@Composable
internal fun GatheringWeekStamp(
    week: GatheringWeek,
    isCurrent: Boolean,
    modifier: Modifier = Modifier,
) {
    val stamp =
        when {
            week.isCompleted -> R.drawable.gathering_stamp_complete
            isCurrent -> R.drawable.gathering_stamp_current
            else -> R.drawable.gathering_stamp_none
        }
    val status =
        if (week.isCompleted) {
            DesignSystemR.string.gathering_complete
        } else {
            DesignSystemR.string.gathering_incomplete
        }
    Column(
        modifier = modifier.semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Image(painterResource(stamp), stringResource(status), Modifier.size(36.dp))
        YappText(
            text =
                if (isCurrent) {
                    stringResource(DesignSystemR.string.gathering_this_week)
                } else {
                    stringResource(DesignSystemR.string.gathering_week_short, week.week)
                },
            style = if (isCurrent) YappTypography.scaleT2Bold else YappTypography.scaleT2Medium,
            color = if (isCurrent) YappMainColor.textPrimary else YappMainColor.textSubtle,
        )
    }
}
