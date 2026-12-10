package com.yapp.plus.data.afterparty

import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.model.AfterpartyPage
import com.yapp.plus.domain.result.YappResult

internal suspend fun <T> fetchAllPages(
    idOf: (T) -> Long,
    fetch: suspend (String?) -> YappResult<AfterpartyPage<T>, AfterpartyFailure>,
): YappResult<List<T>, AfterpartyFailure> {
    val cursors = mutableSetOf<String>()
    val items = linkedMapOf<Long, T>()
    var cursor: String? = null
    do {
        val page =
            when (val result = fetch(cursor)) {
                is YappResult.Failure -> return result
                is YappResult.Success -> result.value
            }
        page.items.forEach { items[idOf(it)] = it }
        cursor = page.nextCursor
        if (cursor != null && !cursors.add(cursor)) {
            return YappResult.Failure(AfterpartyFailure.Unavailable)
        }
    } while (cursor != null)
    return YappResult.Success(items.values.toList())
}
