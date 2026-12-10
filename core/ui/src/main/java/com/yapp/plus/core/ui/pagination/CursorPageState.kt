package com.yapp.plus.core.ui.pagination

data class CursorPageState(
    val nextCursor: String? = null,
    val isLoading: Boolean = false,
    val hasError: Boolean = false,
    private val requestedCursors: Set<String> = emptySet(),
) {
    val canLoad: Boolean get() = nextCursor != null && !isLoading
    val isComplete: Boolean get() = nextCursor == null && !isLoading && !hasError

    fun success(
        requested: String?,
        next: String?,
    ): CursorPageState {
        val cursors = if (requested == null) emptySet() else requestedCursors + requested
        val repeats = next != null && next in cursors
        return CursorPageState(
            nextCursor = next.takeUnless { repeats },
            hasError = repeats,
            requestedCursors = cursors,
        )
    }

    fun failure(): CursorPageState = copy(isLoading = false, hasError = true)
}

fun <T, K> mergePage(
    previous: List<T>,
    incoming: List<T>,
    key: (T) -> K,
): List<T> = (previous + incoming).associateBy(key).values.toList()
