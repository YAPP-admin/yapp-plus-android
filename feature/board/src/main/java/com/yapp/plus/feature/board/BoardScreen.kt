package com.yapp.plus.feature.board

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.main.YappDetailHeader
import com.yapp.plus.core.designsystem.components.main.YappMainHeader
import com.yapp.plus.core.designsystem.components.state.YappLoadError
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.feature.board.components.BoardCategorySelector
import com.yapp.plus.feature.board.components.BoardImageViewer
import com.yapp.plus.feature.board.components.BoardNoticeCard
import com.yapp.plus.feature.board.components.BoardNoticeDetail
import com.yapp.plus.feature.board.components.BoardNoticeError
import com.yapp.plus.feature.board.components.BoardNoticeState
import com.yapp.plus.feature.board.model.BoardCategory
import com.yapp.plus.feature.board.model.BoardImageViewerState
import com.yapp.plus.feature.board.model.BoardNoticeUiModel
import com.yapp.plus.feature.board.model.NoticeUiState
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
fun BoardScreen(
    modifier: Modifier = Modifier,
    category: BoardCategory = BoardCategory.All,
    notices: NoticeUiState<List<BoardNoticeUiModel>> = NoticeUiState.Unavailable,
    detail: NoticeUiState<BoardNoticeUiModel>? = null,
    onCategorySelected: (BoardCategory) -> Unit = {},
    onNoticeClick: (Long) -> Unit = {},
    onBack: () -> Unit = {},
    nextCursor: String? = null,
    isLoadingMore: Boolean = false,
    hasLoadMoreError: Boolean = false,
    onLoadMore: () -> Unit = {},
    isMarkingRead: Boolean = false,
    onMarkRead: () -> Unit = {},
    detailCategory: BoardCategory? = null,
    onRetryDetail: () -> Unit = {},
    imageViewer: BoardImageViewerState? = null,
    onImageClick: (String) -> Unit = {},
    onImageClose: () -> Unit = {},
    onImageRetry: () -> Unit = {},
) {
    val listState = rememberLazyListState()
    val isDetailError = detail == NoticeUiState.Error
    val isFullError = isDetailError || (detail == null && notices == NoticeUiState.Error)

    LaunchedEffect(category) { listState.scrollToItem(0) }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(YappMainColor.surface),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            if (detail == null) {
                YappMainHeader(title = stringResource(DesignSystemR.string.board_title))
            } else {
                val resolvedDetailCategory =
                    (detail as? NoticeUiState.Content)?.value?.category ?: detailCategory
                YappDetailHeader(
                    title =
                        stringResource(
                            resolvedDetailCategory?.labelResource ?: DesignSystemR.string.board_title,
                        ),
                    backDescription = stringResource(DesignSystemR.string.board_back),
                    onBack = onBack,
                    modifier = if (isDetailError) Modifier.height(51.dp) else Modifier,
                )
            }
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(horizontal = if (isFullError) 0.dp else 20.dp)
                        .padding(top = if (isFullError) 0.dp else 10.dp),
            ) {
                if (isDetailError) {
                    YappLoadError(
                        onRetry = onRetryDetail,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else if (detail != null) {
                    BoardNoticeState(detail, DesignSystemR.string.board_missing, Modifier.weight(1f)) {
                        key(it.id) {
                            BoardNoticeDetail(it, onMarkRead, isMarkingRead, onImageClick)
                        }
                    }
                } else if (notices == NoticeUiState.Error) {
                    YappLoadError(
                        onRetry = onRetryDetail,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    BoardCategorySelector(category, onCategorySelected)
                    BoardNoticeState(notices, DesignSystemR.string.board_empty, Modifier.weight(1f)) {
                        LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                            items(it, key = { notice -> notice.id }) { notice ->
                                BoardNoticeCard(notice, { onNoticeClick(notice.id) })
                            }
                            if (nextCursor != null) {
                                item {
                                    LaunchedEffect(nextCursor, hasLoadMoreError) {
                                        if (!hasLoadMoreError) onLoadMore()
                                    }
                                    Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) {
                                        if (hasLoadMoreError) {
                                            BoardNoticeError()
                                        } else if (isLoadingMore) {
                                            CircularProgressIndicator(color = YappMainColor.brand)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (imageViewer != null) {
        BoardImageViewer(imageViewer, onImageClose, onImageRetry)
    }
}
