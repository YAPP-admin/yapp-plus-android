package com.yapp.plus.feature.home.approval

import com.yapp.plus.domain.attendance.model.TeamAttendanceResultKey
import com.yapp.plus.domain.attendance.model.TeamAttendanceResultKind
import com.yapp.plus.domain.attendance.repository.TeamAttendanceResultHistoryRepository
import com.yapp.plus.domain.profile.model.UserProfile
import com.yapp.plus.domain.profile.repository.UserProfileReadRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class HomeTeamApprovalViewModelTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test
    fun restoresPerAccountAndAllowsNewPhotoOrResult() {
        val repository = FakeHistory()
        val result = TeamAttendanceResultKey(42L, 1L, TeamAttendanceResultKind.REJECTED)
        val first = model(1, repository)
        first.loadAccount()
        first.markShown(result)
        first.markShown(result)
        assertEquals(1, repository.writes)

        val restored = model(1, repository)
        restored.loadAccount()
        assertEquals(
            result,
            restored.uiState.value.shownResults
                ?.get(42L),
        )
        val changed = result.copy(photoId = 2L, kind = TeamAttendanceResultKind.COMPLETED)
        restored.markShown(changed)
        assertEquals(
            changed,
            restored.uiState.value.shownResults
                ?.get(42L),
        )

        val other = model(2, repository)
        other.loadAccount()
        assertEquals(emptyMap<Long, TeamAttendanceResultKey>(), other.uiState.value.shownResults)
    }

    @Test
    fun cannotRecordBeforeIdentityAndKeepsMemoryWhenPersistenceFails() {
        val repository = FakeHistory().apply { fails = true }
        val model = model(1, repository)
        val result = TeamAttendanceResultKey(42L, null, TeamAttendanceResultKind.ABSENT)
        model.markShown(result)
        assertNull(model.uiState.value.shownResults)
        model.loadAccount()
        model.markShown(result)
        assertEquals(
            result,
            model.uiState.value.shownResults
                ?.get(42L),
        )
    }

    private fun model(
        userId: Long,
        history: FakeHistory,
    ) = HomeTeamApprovalViewModel(UserProfileReadRepository { UserProfile(userId, "user", null) }, history)

    private class FakeHistory : TeamAttendanceResultHistoryRepository {
        val records = mutableMapOf<Long, Map<Long, TeamAttendanceResultKey>>()
        var writes = 0
        var fails = false

        override suspend fun fetchShown(userId: Long): Map<Long, TeamAttendanceResultKey> = records[userId].orEmpty()

        override suspend fun markShown(
            userId: Long,
            result: TeamAttendanceResultKey,
        ) {
            if (fails) error("storage")
            writes++
            records[userId] = records[userId].orEmpty() + (result.sessionId to result)
        }
    }
}
