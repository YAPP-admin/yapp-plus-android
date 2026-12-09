package com.yapp.plus.feature.board.model

internal sealed interface BoardEvent {
    data class ReadFailed(
        val noticeId: Long,
    ) : BoardEvent
}
