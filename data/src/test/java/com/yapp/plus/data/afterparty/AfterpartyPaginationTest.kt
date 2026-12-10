package com.yapp.plus.data.afterparty

import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.model.AfterpartyPage
import com.yapp.plus.domain.result.YappResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class AfterpartyPaginationTest {
    @Test
    fun followsOpaqueCursorsAndReplacesDuplicateItemsWithoutChangingOrder() =
        runTest {
            val first = Item(1, "before")
            val updated = Item(1, "after")
            val second = Item(2, "second")
            val third = Item(3, "third")
            val requests = mutableListOf<String?>()

            val result =
                fetchAllPages(Item::id) { cursor ->
                    requests.add(cursor)
                    when (cursor) {
                        null -> YappResult.Success(AfterpartyPage(listOf(first, second), "opaque+/="))
                        "opaque+/=" -> YappResult.Success(AfterpartyPage(emptyList(), "last"))
                        "last" -> YappResult.Success(AfterpartyPage(listOf(updated, third), null))
                        else -> error("Unexpected cursor: $cursor")
                    }
                }

            assertEquals(listOf(null, "opaque+/=", "last"), requests)
            assertEquals(YappResult.Success(listOf(updated, second, third)), result)
        }

    @Test
    fun stopsBeforeRequestingARepeatedCursor() =
        runTest {
            val requests = mutableListOf<String?>()
            val result =
                fetchAllPages(Item::id) { cursor ->
                    requests.add(cursor)
                    YappResult.Success(AfterpartyPage(emptyList(), "repeat"))
                }

            assertEquals(listOf(null, "repeat"), requests)
            assertEquals(YappResult.Failure(AfterpartyFailure.Unavailable), result)
        }

    @Test
    fun returnsLaterPageFailureInsteadOfPartialItems() =
        runTest {
            val failure = YappResult.Failure(AfterpartyFailure.Forbidden)
            val result =
                fetchAllPages(Item::id) { cursor ->
                    if (cursor == null) {
                        YappResult.Success(AfterpartyPage(listOf(Item(1, "first")), "next"))
                    } else {
                        failure
                    }
                }

            assertEquals(failure, result)
        }

    @Test
    fun propagatesCancellation() =
        runTest {
            val cancellation = CancellationException("Cancelled while loading the next page")
            val thrown =
                runCatching {
                    fetchAllPages(Item::id) { cursor ->
                        if (cursor != null) throw cancellation
                        YappResult.Success(AfterpartyPage(emptyList(), "next"))
                    }
                }.exceptionOrNull()

            assertSame(cancellation, thrown)
        }

    private data class Item(
        val id: Long,
        val title: String,
    )
}
