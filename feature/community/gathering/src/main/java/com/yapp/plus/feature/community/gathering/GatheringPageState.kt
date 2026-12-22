package com.yapp.plus.feature.community.gathering

import com.yapp.plus.domain.gathering.model.GatheringFailure

data class GatheringPageState<T>(
    val items: List<T> = emptyList(),
    val nextCursor: String? = null,
    val isLoading: Boolean = false,
    val isLoaded: Boolean = false,
    val failure: GatheringFailure? = null,
    val cursors: Set<String> = emptySet(),
)

internal fun <T> GatheringPageState<T>.loaded(
    items: List<T>,
    cursor: String?,
    next: String?,
    key: (T) -> Long,
): GatheringPageState<T> {
    val repeated = cursor != null && next != null && (next == cursor || next in cursors)
    return copy(
        items = ((if (cursor == null) emptyList() else this.items) + items).distinctBy(key),
        nextCursor = next.takeUnless { repeated },
        isLoading = false,
        isLoaded = true,
        failure = if (repeated) GatheringFailure.Unavailable else null,
        cursors = if (cursor == null) emptySet() else cursors + cursor,
    )
}

internal fun <T> GatheringPageState<T>.failed(reason: GatheringFailure): GatheringPageState<T> {
    val shouldClear = reason == GatheringFailure.Forbidden || reason == GatheringFailure.NotFound
    return copy(
        items = if (shouldClear) emptyList() else items,
        nextCursor = if (shouldClear) null else nextCursor,
        isLoading = false,
        failure = reason,
    )
}
