package com.yapp.plus.feature.home.team.verificationfeed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.ui.components.verification.VerificationPhotoViewer
import com.yapp.plus.core.ui.components.verification.VerificationScreenFrame
import com.yapp.plus.core.ui.formatter.verificationWeekLabel
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.domain.attendance.model.TeamAttendancePhotoImage
import com.yapp.plus.domain.attendance.model.TeamVerificationFeed
import com.yapp.plus.feature.home.team.verificationfeed.components.VerificationPost

@Composable
internal fun TeamVerificationFeedScreen(
    state: AttendanceUiState<TeamVerificationFeed>,
    sessionTitle: String,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    photoId: Long? = null,
    isRefreshing: Boolean = false,
    imageRevision: Int = 0,
    isRecoveringPhotos: Boolean = false,
    onPhotoUnavailable: (Long, TeamAttendancePhotoImage?) -> Unit = { _, _ -> },
) {
    var selectedPhotoId by rememberSaveable { mutableStateOf<Long?>(null) }
    val visibleState =
        if (state is AttendanceUiState.Content && state.value.items.none { it.image != null }) {
            AttendanceUiState.Empty
        } else {
            state
        }
    LaunchedEffect(visibleState, selectedPhotoId) {
        val feed = (visibleState as? AttendanceUiState.Content)?.value
        if (feed?.items?.none { it.photoId == selectedPhotoId && it.image != null } != false) {
            selectedPhotoId = null
        }
    }
    VerificationScreenFrame(
        title = stringResource(R.string.home_team_verifications_feed, verificationWeekLabel(sessionTitle)),
        state = visibleState,
        onBack = onBack,
        onRetry = onRetry,
        isRefreshing = isRefreshing,
        emptyMessage = stringResource(R.string.home_team_verifications_feed_empty),
    ) { data ->
        val posts = data.items.filter { it.image != null }
        val listState =
            rememberLazyListState(
                initialFirstVisibleItemIndex = posts.indexOfFirst { it.photoId == photoId }.coerceAtLeast(0),
            )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items(posts, key = { it.photoId }) { post ->
                VerificationPost(
                    post = post,
                    onOpen = { selectedPhotoId = post.photoId },
                    imageRevision = imageRevision,
                    isRecoveringPhotos = isRecoveringPhotos,
                    onUnavailable = { onPhotoUnavailable(post.photoId, post.image) },
                    onRetry = onRetry,
                )
            }
        }
        val selected = posts.firstOrNull { it.photoId == selectedPhotoId }
        if (selected != null) {
            key(selected.photoId, imageRevision) {
                VerificationPhotoViewer(
                    image = selected.image,
                    isRecovering = isRecoveringPhotos,
                    onClose = { selectedPhotoId = null },
                    onUnavailable = { onPhotoUnavailable(selected.photoId, selected.image) },
                    onRetry = onRetry,
                )
            }
        }
    }
}
