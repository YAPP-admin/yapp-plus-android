package com.yapp.plus.feature.community.gathering

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleClickable
import com.yapp.plus.core.designsystem.modifier.noRippleToggleable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.gathering.model.GatheringPost
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun GatheringPostCard(
    post: GatheringPost,
    onOpen: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .noRippleClickable(onClick = onOpen)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        GatheringAuthor(
            name = post.authorName,
            createdAt = post.createdAt,
            avatarUrl = post.authorProfileImageUrl,
        )
        if (post.photoUrls.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                post.photoUrls.take(3).forEachIndexed { index, url ->
                    GatheringImage(
                        url,
                        stringResource(DesignSystemR.string.gathering_photo, index + 1),
                        Modifier.weight(1f).height(140.dp),
                    )
                }
            }
        } else {
            YappText(
                stringResource(DesignSystemR.string.gathering_photos_count, post.photoCount),
                YappTypography.scaleT3Regular,
                YappMainColor.textSubtle,
            )
        }
        post.body?.takeIf { it.isNotBlank() }?.let {
            YappText(it, YappTypography.scaleT4Regular, YappMainColor.textPrimary)
        }
        GatheringReactions(post, false, {}, false)
    }
}

@Composable
internal fun GatheringAuthor(
    name: String?,
    createdAt: String,
    week: Int? = null,
    avatarUrl: String? = null,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GatheringImage(avatarUrl, null, Modifier.size(32.dp).clip(CircleShape))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            YappText(
                name ?: stringResource(DesignSystemR.string.gathering_deleted_author),
                YappTypography.scaleT4Bold,
                YappMainColor.textPrimary,
            )
            YappText(
                gatheringDate(createdAt),
                YappTypography.scaleT3Regular,
                YappMainColor.textSubtle,
            )
        }
        if (week != null) {
            YappText(
                stringResource(DesignSystemR.string.gathering_week, week),
                YappTypography.scaleT2Bold,
                YappMainColor.textSecondary,
                Modifier
                    .background(YappMainColor.neutralWeakAlpha, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
internal fun GatheringReactions(
    post: GatheringPost,
    enabled: Boolean,
    onLike: () -> Unit,
    isInteractive: Boolean,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val likeText =
            stringResource(
                if (post.isLikedByMe) DesignSystemR.string.gathering_unlike else DesignSystemR.string.gathering_like,
            )
        val modifier =
            if (isInteractive) {
                Modifier
                    .noRippleToggleable(
                        value = post.isLikedByMe,
                        enabled = enabled,
                        role = Role.Checkbox,
                        onValueChange = { onLike() },
                    ).semantics {
                        contentDescription = likeText
                    }
            } else {
                Modifier
            }
        Row(
            modifier.heightIn(min = 44.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            GatheringGraphic(R.raw.gathering_heart, null, Modifier.size(16.dp))
            YappText(
                post.likeCount.toString(),
                YappTypography.scaleT3Regular,
                if (post.isLikedByMe) YappMainColor.brand else YappMainColor.textSubtle,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            GatheringGraphic(R.raw.gathering_comment, null, Modifier.size(16.dp))
            YappText(
                post.commentCount.toString(),
                YappTypography.scaleT3Regular,
                YappMainColor.textSubtle,
            )
        }
    }
}
