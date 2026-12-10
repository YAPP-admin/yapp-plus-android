package com.yapp.plus.feature.my

import com.yapp.plus.domain.attendance.model.AttendanceHistoryPage
import com.yapp.plus.domain.attendance.model.AttendanceScore
import com.yapp.plus.domain.attendance.repository.AttendanceReadRepository
import kotlinx.coroutines.CompletableDeferred

internal class FakeAttendanceReadRepository : AttendanceReadRepository {
    var score: AttendanceScore? = AttendanceScore(1, 86, 3, 1, 0, 1)
    var scoreError: Exception? = null
    var historyError: Exception? = null
    var gate: CompletableDeferred<Unit>? = null
    var historyGate: CompletableDeferred<Unit>? = null
    var scoreRequests = 0
    val historyCursors = mutableListOf<String?>()
    val pages = mutableMapOf<String?, AttendanceHistoryPage>()

    override suspend fun fetchScore(): AttendanceScore? {
        scoreRequests++
        gate?.await()
        scoreError?.let { throw it }
        return score
    }

    override suspend fun fetchHistory(cursor: String?): AttendanceHistoryPage {
        historyCursors.add(cursor)
        historyGate?.await()
        gate?.await()
        historyError?.let { throw it }
        return pages[cursor] ?: AttendanceHistoryPage(0, 0, emptyList(), null)
    }
}
