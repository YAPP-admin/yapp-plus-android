package com.yapp.plus.feature.home.team.verification

import com.yapp.plus.core.ui.model.AttendanceStatusUiModel
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import com.yapp.plus.domain.attendance.model.AttendanceDetail
import com.yapp.plus.domain.attendance.model.AttendanceHistoryEntry
import com.yapp.plus.domain.attendance.model.AttendanceHistoryPage
import com.yapp.plus.domain.attendance.model.TeamAttendanceMember
import com.yapp.plus.domain.attendance.model.TeamAttendancePhoto
import com.yapp.plus.domain.attendance.model.TeamAttendancePhotoImage
import com.yapp.plus.domain.attendance.model.TeamAttendancePhotoStatus
import com.yapp.plus.domain.attendance.model.TeamAttendanceResultKind
import com.yapp.plus.domain.attendance.model.TeamAttendanceRoster
import com.yapp.plus.domain.attendance.model.TeamPhotoSubmission
import com.yapp.plus.domain.attendance.repository.AttendanceReadRepository
import com.yapp.plus.domain.attendance.repository.TeamAttendanceReadRepository
import com.yapp.plus.domain.attendance.repository.TeamAttendanceRepository
import com.yapp.plus.domain.session.model.SessionType
import com.yapp.plus.feature.home.team.verification.model.HomeTeamAttendanceUiState
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoInput
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoViewerUiState
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

class HomeTeamAttendanceViewModelTest {
    @get:Rule val mainDispatcher = MainDispatcherRule()

    @Test
    fun automaticResultRequiresStartedTeamSessionSuccessfulLookupAndPersonalResult() {
        val rejectedPhoto = photo(1L, Instant.MAX).copy(status = TeamAttendancePhotoStatus.REJECTED, selectedMe = true)
        val state =
            HomeTeamAttendanceUiState(sessionId = session.sessionId, latest = AttendanceUiState.Content(rejectedPhoto))
        val rejected = session.copy(attendanceStatus = AttendanceStatusUiModel.Rejected)
        assertEquals(TeamAttendanceResultKind.REJECTED, state.automaticResult(rejected, open)?.kind)
        assertNull(
            state
                .copy(
                    latest = AttendanceUiState.Content(rejectedPhoto.copy(selectedMe = false)),
                ).automaticResult(rejected, open),
        )
        assertNull(state.automaticResult(rejected, open.minusSeconds(86400)))
        assertNull(state.copy(latest = AttendanceUiState.Error).automaticResult(rejected, open))
        assertNull(
            state.automaticResult(session.copy(attendanceStatus = AttendanceStatusUiModel.PendingApproval), open),
        )
        assertEquals(
            TeamAttendanceResultKind.COMPLETED,
            state.automaticResult(session.copy(attendanceStatus = AttendanceStatusUiModel.CheckedIn), open)?.kind,
        )
        assertEquals(
            TeamAttendanceResultKind.ABSENT,
            state.automaticResult(session.copy(attendanceStatus = AttendanceStatusUiModel.Absent), open)?.kind,
        )
    }

    @Test
    fun submitsOnlyDuringSessionAndAlwaysIncludesSelf() {
        val repository = FakeTeamAttendance()
        val viewModel = editing(repository)
        viewModel.selectMember(11L, selected = false)
        viewModel.selectMember(12L, selected = true)

        viewModel.submit(Clock.fixed(Instant.parse("2026-11-28T09:00:00Z"), ZoneOffset.UTC))
        assertEquals(0, repository.attempts)

        viewModel.submit(Clock.fixed(open, ZoneOffset.UTC))
        assertEquals(setOf(11L, 12L), repository.selected)
        assertNotNull(viewModel.uiState.value.receipt)
    }

    @Test
    fun preventsResubmissionWhenFinalResponseIsLost() {
        val repository = FakeTeamAttendance(failSubmit = true)
        val viewModel = editing(repository)
        repeat(2) { viewModel.submit(Clock.fixed(open, ZoneOffset.UTC)) }
        assertEquals(1, repository.attempts)
        assertTrue(viewModel.uiState.value.uncertain)
        assertFalse(viewModel.uiState.value.uploadFailed)
    }

    @Test
    fun retriesUploadFailureWithTheSamePhotoAndMembers() {
        val repository = FakeTeamAttendance().apply { failUpload = true }
        val viewModel = editing(repository)
        val photo = checkNotNull(viewModel.uiState.value.input)
        viewModel.selectMember(12L, selected = true)

        viewModel.submit(Clock.fixed(open, ZoneOffset.UTC))

        assertTrue(viewModel.uiState.value.uploadFailed)
        assertEquals(photo, viewModel.uiState.value.input)
        assertEquals(0, repository.attempts)

        repository.failUpload = false
        viewModel.submit(Clock.fixed(open, ZoneOffset.UTC))

        assertFalse(viewModel.uiState.value.uploadFailed)
        assertEquals(2, repository.uploadAttempts)
        assertEquals(setOf(11L, 12L), repository.selected)
        assertNotNull(viewModel.uiState.value.receipt)
    }

    @Test
    fun receiptShowsRealUploadTimeAfterTheMatchingPhotoIsLoaded() {
        val repository = FakeTeamAttendance()
        val viewModel = editing(repository)
        val response = CompletableDeferred<TeamAttendancePhoto?>()
        repository.photoResponse = response

        viewModel.submit(Clock.fixed(open, ZoneOffset.UTC))

        val receiptBeforeLookup = checkNotNull(viewModel.uiState.value.receipt)
        assertEquals("14:00", receiptBeforeLookup.submittedTimeLabel)
        assertNull(receiptBeforeLookup.uploadTimeLabel)

        response.complete(photo(1L, Instant.MAX).copy(uploadedTime = LocalTime.of(13, 57)))

        val receiptAfterLookup = checkNotNull(viewModel.uiState.value.receipt)
        assertEquals("13:57", receiptAfterLookup.uploadTimeLabel)
    }

    @Test
    fun receiptKeepsSubmissionTimeWhenLatestPhotoIsDifferent() {
        val repository = FakeTeamAttendance()
        val viewModel = editing(repository)
        repository.latestPhoto = photo(2L, Instant.MAX).copy(uploadedTime = LocalTime.of(13, 57))

        viewModel.submit(Clock.fixed(open, ZoneOffset.UTC))

        val receipt = checkNotNull(viewModel.uiState.value.receipt)
        assertEquals("14:00", receipt.submittedTimeLabel)
        assertNull(receipt.uploadTimeLabel)
    }

    @Test
    fun approvalRequiresPersonalCheckInForCurrentSession() {
        val repository =
            FakeTeamAttendance().apply {
                latestPhoto = photo(1L, Instant.MAX).copy(status = TeamAttendancePhotoStatus.APPROVED)
            }
        val viewModel = home(repository)
        assertFalse(viewModel.uiState.value.isCheckedIn(session))

        val approvedSession = session.copy(attendanceStatus = AttendanceStatusUiModel.CheckedIn)
        viewModel.updateSession(approvedSession)

        assertTrue(viewModel.uiState.value.isCheckedIn(approvedSession))
        assertFalse(viewModel.uiState.value.isCheckedIn(approvedSession.copy(sessionId = 43L)))
    }

    @Test
    fun keepsTeamPhotoLookupAndResultAcrossHomeReentry() {
        val response = CompletableDeferred<TeamAttendancePhoto?>()
        val repository = FakeTeamAttendance().apply { photoResponse = response }
        val viewModel = home(repository)

        viewModel.discardFlow()
        viewModel.updateSession(session)
        assertEquals(1, repository.photoReads)

        response.complete(photo(1L, Instant.MAX))
        viewModel.discardFlow()
        viewModel.updateSession(session)

        assertEquals(1, repository.photoReads)
        assertEquals(
            1L,
            viewModel.uiState.value.photo
                ?.photoId,
        )
    }

    @Test
    fun newScheduleRevisionRefreshesPhotoEvenWhenPersonalStatusIsUnchanged() {
        val repository = FakeTeamAttendance().apply { latestPhoto = photo(1L, Instant.MAX) }
        val viewModel = home(repository)
        repository.latestPhoto = photo(2L, Instant.MAX)
        viewModel.updateSession(session, revision = 1L)
        assertEquals(2, repository.photoReads)
        assertEquals(
            2L,
            viewModel.uiState.value.photo
                ?.photoId,
        )
        viewModel.discardFlow()
        viewModel.updateSession(session, revision = 1L)
        assertEquals(2, repository.photoReads)
    }

    @Test
    fun usesLatestAttendanceWhenRefreshingAnInFlightPhotoLookup() {
        val response = CompletableDeferred<TeamAttendancePhoto?>()
        val repository = FakeTeamAttendance().apply { photoResponse = response }
        val viewModel = home(repository)
        viewModel.refresh()
        assertEquals(1, repository.photoReads)

        repository.photoResponse = null
        repository.latestPhoto = photo(2L, Instant.MAX)
        val approvedSession = session.copy(attendanceStatus = AttendanceStatusUiModel.CheckedIn)
        viewModel.updateSession(approvedSession)
        response.complete(photo(1L, Instant.MAX))

        assertEquals(2, repository.photoReads)
        assertEquals(
            2L,
            viewModel.uiState.value.photo
                ?.photoId,
        )

        viewModel.refresh()
        assertEquals(3, repository.photoReads)
        viewModel.updateSession(approvedSession.copy(sessionId = 43L))
        assertEquals(4, repository.photoReads)
    }

    @Test
    fun recognizesUnexcusedAbsenceFromDetailedHistory() {
        val repository =
            FakeTeamAttendance().apply {
                latestPhoto =
                    photo(1, Instant.MAX).copy(status = TeamAttendancePhotoStatus.APPROVED)
                historyEntries =
                    listOf(
                        AttendanceHistoryEntry(
                            sessionId = session.sessionId,
                            sessionName = "팀 세션",
                            details = listOf(AttendanceDetail.UNEXCUSED_ABSENT),
                            staffDecision = null,
                        ),
                    )
            }

        assertTrue(home(repository).uiState.value.isAbsent)
    }

    @Test
    fun refreshesExpiredPhotoLinkWhenViewerIsReopened() {
        val expiredPhoto = photo(1, Instant.EPOCH)
        val repository = FakeTeamAttendance().apply { latestPhoto = expiredPhoto }
        val viewModel = home(repository)

        viewModel.openSubmittedPhoto()
        assertEquals(HomeTeamPhotoViewerUiState.Error, viewModel.uiState.value.photoViewer)
        assertEquals(2, repository.photoReads)

        val currentPhoto = photo(1, Instant.MAX)
        repository.latestPhoto = currentPhoto
        viewModel.closeSubmittedPhoto()
        viewModel.openSubmittedPhoto()
        assertEquals(
            HomeTeamPhotoViewerUiState.Content(checkNotNull(currentPhoto.image)),
            viewModel.uiState.value.photoViewer,
        )
        assertEquals(3, repository.photoReads)

        viewModel.closeSubmittedPhoto()
        assertNull(viewModel.uiState.value.photoViewer)
    }

    @Test
    fun asksForFreshLinkEvenWhenCardLinkIsValid() {
        val previousPhoto = photo(1, Instant.MAX)
        val repository = FakeTeamAttendance().apply { latestPhoto = previousPhoto }
        val viewModel = home(repository)
        repository.latestPhoto = previousPhoto.copy(image = null)

        viewModel.openSubmittedPhoto()
        assertEquals(HomeTeamPhotoViewerUiState.Unavailable, viewModel.uiState.value.photoViewer)
        assertNull(
            viewModel.uiState.value.photo
                ?.image,
        )
        viewModel.closeSubmittedPhoto()

        viewModel.openSubmittedPhoto()
        assertNull(viewModel.uiState.value.photoViewer)
        assertEquals(2, repository.photoReads)
    }

    @Test
    fun leavesViewerUnavailableWhenSubmittedPhotoWasReplaced() {
        val repository = FakeTeamAttendance().apply { latestPhoto = photo(1, Instant.MAX) }
        val viewModel = home(repository)
        val replacement = photo(2, Instant.MAX)
        repository.latestPhoto = replacement

        viewModel.openSubmittedPhoto()

        assertEquals(HomeTeamPhotoViewerUiState.Unavailable, viewModel.uiState.value.photoViewer)
        assertEquals(replacement, viewModel.uiState.value.photo)
    }

    @Test
    fun closingViewerCancelsAnInFlightPhotoLookup() {
        val repository = FakeTeamAttendance().apply { latestPhoto = photo(1, Instant.MAX) }
        val viewModel = home(repository)
        val response = CompletableDeferred<TeamAttendancePhoto?>()
        repository.photoResponse = response

        viewModel.openSubmittedPhoto()
        assertEquals(HomeTeamPhotoViewerUiState.Loading, viewModel.uiState.value.photoViewer)
        viewModel.closeSubmittedPhoto()
        response.complete(photo(2, Instant.MAX))

        assertNull(viewModel.uiState.value.photoViewer)
        assertEquals(
            1L,
            viewModel.uiState.value.photo
                ?.photoId,
        )
    }

    private fun editing(repository: FakeTeamAttendance) =
        home(repository).also {
            it.openGuide(open)
            assertTrue(it.preparePhoto())
            it.photoPicked(HomeTeamPhotoInput(byteArrayOf(1), "image/jpeg", null))
        }

    private fun home(repository: FakeTeamAttendance) =
        HomeTeamAttendanceViewModel(repository, repository, repository).also {
            it.updateSession(session)
        }

    private val session =
        CurrentWeekSessionUiModel(
            name = "",
            startTimeLabel = "",
            location = "팀별 자율 장소",
            attendanceStatus = AttendanceStatusUiModel.Available,
            sessionId = 42L,
            sessionDate = LocalDate.of(2026, 11, 28),
            startTime = LocalTime.of(14, 0),
            endTime = LocalTime.of(18, 0),
            type = SessionType.TEAM,
        )

    private fun photo(
        photoId: Long,
        expiresAt: Instant,
    ) = TeamAttendancePhoto(
        photoId = photoId,
        teamId = 7L,
        teamName = "팀",
        status = TeamAttendancePhotoStatus.PENDING,
        image = TeamAttendancePhotoImage("https://example.invalid/photo/$photoId", expiresAt),
        uploadedAt = open,
        uploadedTime = LocalTime.of(14, 0),
        submittedAt = open,
        uploaderName = "본인",
        selectedMemberCount = 2,
    )

    private val open = Instant.parse("2026-11-28T05:00:00Z")
}

internal class FakeTeamAttendance(
    private val failSubmit: Boolean = false,
) : TeamAttendanceReadRepository,
    TeamAttendanceRepository,
    AttendanceReadRepository {
    var selected: Set<Long> = emptySet()
    var attempts = 0
    var uploadAttempts = 0
    var failUpload = false

    var latestPhoto: TeamAttendancePhoto? = null
    var photoResponse: CompletableDeferred<TeamAttendancePhoto?>? = null
    var photoReads = 0
    var historyEntries: List<AttendanceHistoryEntry> = emptyList()

    override suspend fun fetchLatestPhoto(sessionId: Long): TeamAttendancePhoto? {
        photoReads++
        val response = photoResponse ?: return latestPhoto
        return response.await()
    }

    override suspend fun fetchTeamRoster(sessionId: Long) =
        TeamAttendanceRoster(
            7,
            "팀",
            11,
            listOf(TeamAttendanceMember(11, "본인", null), TeamAttendanceMember(12, "팀원", null)),
        )

    override suspend fun uploadPhoto(
        sessionId: Long,
        filename: String,
        contentType: String,
        bytes: ByteArray,
    ): String {
        uploadAttempts++
        check(!failUpload)
        return "key"
    }

    override suspend fun submitPhoto(
        sessionId: Long,
        imageKey: String,
        membershipIds: Set<Long>,
    ): TeamPhotoSubmission {
        attempts++
        check(!failSubmit)
        selected = membershipIds
        return TeamPhotoSubmission(1, Instant.parse("2026-11-28T05:00:00Z"))
    }

    override suspend fun fetchScore() = null

    override suspend fun fetchHistory(cursor: String?) =
        AttendanceHistoryPage(historyEntries.size, historyEntries.size, historyEntries, null)
}
