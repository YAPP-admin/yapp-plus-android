package com.yapp.plus.feature.community.gathering

import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringPost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import com.yapp.plus.core.designsystem.R as DesignSystemR

class GatheringStateTest {
    @Test fun refreshingStartsANewCursorChain() {
        val previous = GatheringPageState(items = listOf(1L), cursors = setOf("page2"))
        val refreshed = previous.loaded(listOf(2L), cursor = null, next = "page2") { it }
        assertEquals(listOf(2L), refreshed.items)
        assertEquals("page2", refreshed.nextCursor)
        assertTrue(refreshed.cursors.isEmpty())
        assertNull(refreshed.failure)
    }

    @Test fun additionalPagesPreserveOrderAndDeduplicate() {
        val previous = GatheringPageState(items = listOf(2L, 1L))
        val next = previous.loaded(listOf(1L, 3L), cursor = "page2", next = null) { it }
        assertEquals(listOf(2L, 1L, 3L), next.items)
        assertEquals(setOf("page2"), next.cursors)
    }

    @Test fun repeatingAndCyclicCursorsStopPagination() {
        val previous = GatheringPageState(items = listOf(1L), cursors = setOf("page1"))
        for (cursor in listOf("page2", "page1")) {
            val result = previous.loaded(listOf(2L), cursor = "page2", next = cursor) { it }
            assertNull(result.nextCursor)
            assertEquals(GatheringFailure.Unavailable, result.failure)
            assertEquals(listOf(1L, 2L), result.items)
        }
    }

    @Test fun temporaryFailureRetainsItemsAndRetryCursor() {
        val previous = GatheringPageState(items = listOf(1L), nextCursor = "next", isLoading = true)
        val failed = previous.failed(GatheringFailure.Unavailable)
        assertEquals(listOf(1L), failed.items)
        assertEquals("next", failed.nextCursor)
        assertFalse(failed.isLoading)
    }

    @Test fun lostAccessOrDeletedResourceClearsContentAndCursor() {
        val previous = GatheringPageState(items = listOf(1L), nextCursor = "next")
        for (reason in listOf(GatheringFailure.Forbidden, GatheringFailure.NotFound)) {
            val failed = previous.failed(reason)
            assertTrue(failed.items.isEmpty())
            assertNull(failed.nextCursor)
        }
    }

    @Test fun commentTimeUsesElapsedMinutesHoursAndDays() {
        val now = Instant.parse("2026-12-22T00:00:00Z")
        val cases =
            mapOf(
                -1L to GatheringCommentTime(DesignSystemR.string.gathering_now),
                59L to GatheringCommentTime(DesignSystemR.string.gathering_now),
                60L to GatheringCommentTime(DesignSystemR.string.gathering_minutes_ago, 1),
                3599L to GatheringCommentTime(DesignSystemR.string.gathering_minutes_ago, 59),
                3600L to GatheringCommentTime(DesignSystemR.string.gathering_hours_ago, 1),
                86399L to GatheringCommentTime(DesignSystemR.string.gathering_hours_ago, 23),
                86400L to GatheringCommentTime(DesignSystemR.string.gathering_days_ago, 1),
                172800L to GatheringCommentTime(DesignSystemR.string.gathering_days_ago, 2),
            )
        for ((seconds, expected) in cases) {
            assertEquals(expected, GatheringCommentTime.from(now.minusSeconds(seconds), now))
        }
    }

    @Test fun deletionRequiresKnownAuthorAndCurrentWritePermission() {
        val post =
            GatheringPost(
                id = 7,
                week = 1,
                createdAt = "2026-12-21T00:00:00Z",
                authorId = 3,
                authorName = "작성자",
                authorProfileImageUrl = null,
                body = null,
                photoUrls = emptyList(),
                photoCount = 1,
                likeCount = 0,
                commentCount = 0,
                isLikedByMe = false,
            )
        val current = GatheringPostState(post = post, userId = 3, canWrite = true)
        assertTrue(current.canDelete)
        assertFalse(current.copy(userId = null).canDelete)
        assertFalse(current.copy(userId = 9).canDelete)
        assertFalse(current.copy(canWrite = false).canDelete)
        assertFalse(current.copy(isDeleted = true).canDelete)
        assertFalse(current.copy(post = post.copy(authorId = null)).canDelete)
    }
}
