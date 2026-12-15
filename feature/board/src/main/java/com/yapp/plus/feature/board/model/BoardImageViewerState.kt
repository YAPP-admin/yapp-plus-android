package com.yapp.plus.feature.board.model

import com.yapp.plus.domain.notice.model.NoticeImage

sealed interface BoardImageViewerState {
    val imageKey: String

    data class Loading(
        override val imageKey: String,
    ) : BoardImageViewerState

    data class Error(
        override val imageKey: String,
    ) : BoardImageViewerState

    data class Content(
        val image: NoticeImage,
    ) : BoardImageViewerState {
        override val imageKey: String get() = image.key
    }
}
