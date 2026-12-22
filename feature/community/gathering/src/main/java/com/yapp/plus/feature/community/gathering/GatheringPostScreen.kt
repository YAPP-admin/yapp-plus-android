package com.yapp.plus.feature.community.gathering

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.components.main.YappDetailHeader
import com.yapp.plus.core.designsystem.components.popup.YappAlertDialog
import com.yapp.plus.core.designsystem.components.popup.YappAlertDialogVariant
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleClickable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.gathering.model.GatheringComment
import com.yapp.plus.domain.gathering.model.GatheringFailure

@Composable
fun GatheringPostScreen(
    state: GatheringPostState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onCommentsRetry: () -> Unit,
    onMoreComments: () -> Unit,
    onLike: () -> Unit,
    onDelete: () -> Unit,
    onImageError: () -> Unit,
    onImageRetry: () -> Unit,
) {
    var confirming by remember { mutableStateOf(false) }
    var selectedPhoto by remember { mutableStateOf<Int?>(null) }
    Column(Modifier.fillMaxSize().background(YappMainColor.surface)) {
        YappDetailHeader(
            stringResource(R.string.gathering_activity),
            stringResource(R.string.gathering_back),
            onBack,
        )
        LazyColumn(Modifier.fillMaxSize()) {
            item { GatheringFeedback(state.failure, state.isLoading, onRetry) }
            state.post?.let { post ->
                item {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        GatheringAuthor(
                            post.authorName,
                            post.createdAt,
                            post.week,
                            post.authorProfileImageUrl,
                        )
                        val pager =
                            androidx.compose.foundation.pager
                                .rememberPagerState { post.photoUrls.size }
                        androidx.compose.foundation.pager.HorizontalPager(
                            pager,
                            Modifier.fillMaxWidth(),
                        ) { index ->
                            GatheringImage(
                                post.photoUrls[index],
                                stringResource(R.string.gathering_photo, index + 1),
                                Modifier
                                    .fillMaxWidth()
                                    .height(260.dp)
                                    .noRippleClickable { selectedPhoto = index },
                                onImageError,
                            )
                        }
                        YappText(
                            stringResource(
                                R.string.gathering_photo_index,
                                pager.currentPage + 1,
                                post.photoCount,
                            ),
                            YappTypography.scaleT2Medium,
                            YappMainColor.textSubtle,
                        )
                        if (state.imageFailure) {
                            GatheringFeedback(
                                GatheringFailure.Unavailable,
                                false,
                                onImageRetry,
                            )
                        }
                        post.body?.let {
                            YappText(
                                it,
                                YappTypography.scaleT5Regular,
                                YappMainColor.textPrimary,
                            )
                        }
                        GatheringReactions(
                            post,
                            !state.isChangingLike && !state.isDeleting && !state.isLoading,
                            onLike,
                            true,
                        )
                        if (state.canDelete) {
                            YappButton(
                                stringResource(R.string.gathering_delete),
                                { confirming = true },
                                variant = YappButtonVariant.SolidNeutralWeak,
                                enabled = !state.isDeleting && !state.isChangingLike,
                            )
                        }
                        if (state.actionFailure != null) {
                            GatheringFeedback(state.actionFailure, false, onRetry)
                            YappText(
                                stringResource(R.string.gathering_action_failed),
                                YappTypography.scaleT3Regular,
                                YappMainColor.critical,
                            )
                        }
                    }
                }
            }
            state.post?.let { post ->
                item {
                    HorizontalDivider(thickness = 8.dp, color = YappMainColor.basement)
                    YappText(
                        stringResource(
                            R.string.gathering_comments_count,
                            post.commentCount,
                        ),
                        YappTypography.scaleT5Bold,
                        YappMainColor.textPrimary,
                        Modifier.padding(16.dp),
                    )
                }
            }
            items(
                if (state.post == null) emptyList() else state.comments.items,
                key = { it.id },
            ) { comment -> GatheringCommentRow(comment) }
            if (state.post != null &&
                state.comments.isLoaded &&
                state.comments.items.isEmpty() &&
                state.comments.failure == null
            ) {
                item {
                    YappText(
                        stringResource(R.string.gathering_comments_empty),
                        YappTypography.scaleT4Regular,
                        YappMainColor.textSubtle,
                        Modifier.padding(16.dp),
                    )
                }
            }
            item {
                GatheringFeedback(
                    state.comments.failure,
                    state.comments.isLoading,
                    onCommentsRetry,
                )
            }
            if (state.post != null && state.comments.nextCursor != null) {
                item {
                    LaunchedEffect(state.comments.items.size) { onMoreComments() }
                    YappButton(
                        stringResource(R.string.gathering_more),
                        onMoreComments,
                        enabled = !state.comments.isLoading,
                    )
                }
            }
        }
    }
    if (confirming && state.canDelete) {
        YappAlertDialog(
            onDismissRequest = { confirming = false },
            title = stringResource(R.string.gathering_delete_title),
            body = stringResource(R.string.gathering_delete_body),
            confirmText = stringResource(R.string.gathering_delete),
            dismissText = stringResource(R.string.gathering_cancel),
            onConfirm = {
                confirming = false
                selectedPhoto = null
                onDelete()
            },
            onDismiss = { confirming = false },
            variant = YappAlertDialogVariant.CompactConfirmation,
        )
    }
    val photo = selectedPhoto
    if (photo != null && state.post != null && !state.isDeleted) {
        GatheringPhotoViewer(state.post.photoUrls, photo, state.imageFailure, {
            selectedPhoto = null
        }, onImageError, onImageRetry)
    }
}

@Composable
internal fun GatheringCommentRow(comment: GatheringComment) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GatheringImage(comment.authorProfileImageUrl, null, Modifier.size(32.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                YappText(comment.authorName, YappTypography.scaleT4Bold, YappMainColor.textPrimary)
                YappText(
                    gatheringDate(comment.createdAt),
                    YappTypography.scaleT2Medium,
                    YappMainColor.textSubtle,
                )
            }
            YappText(comment.body, YappTypography.scaleT4Regular, YappMainColor.textPrimary)
            if (comment.isEdited) {
                YappText(
                    stringResource(R.string.gathering_edited),
                    YappTypography.scaleT2Medium,
                    YappMainColor.textSubtle,
                )
            }
        }
    }
}

@Composable
internal fun GatheringPhotoViewer(
    urls: List<String>,
    initial: Int,
    hasError: Boolean,
    onClose: () -> Unit,
    onError: () -> Unit,
    onRetry: () -> Unit,
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(Modifier.fillMaxSize().background(YappMainColor.surface)) {
            YappDetailHeader(
                stringResource(R.string.gathering_activity),
                stringResource(R.string.gathering_close),
                onClose,
            )
            val pager =
                androidx.compose.foundation.pager
                    .rememberPagerState(
                        initialPage =
                            initial.coerceIn(
                                0,
                                urls.lastIndex.coerceAtLeast(0),
                            ),
                    ) { urls.size }
            androidx.compose.foundation.pager.HorizontalPager(pager, Modifier.weight(1f)) { index ->
                GatheringImage(
                    urls[index],
                    stringResource(R.string.gathering_photo, index + 1),
                    Modifier.fillMaxSize(),
                    onError,
                    contentScale = ContentScale.Fit,
                )
            }
            YappText(
                stringResource(R.string.gathering_photo_index, pager.currentPage + 1, urls.size),
                YappTypography.scaleT3Regular,
                YappMainColor.textSecondary,
            )
            if (hasError) GatheringFeedback(GatheringFailure.Unavailable, false, onRetry)
        }
    }
}
