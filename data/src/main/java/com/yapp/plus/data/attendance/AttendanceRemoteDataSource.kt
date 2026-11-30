package com.yapp.plus.data.attendance

import com.yapp.plus.domain.attendance.AttendanceException
import com.yapp.plus.domain.attendance.AttendanceReportPolicy
import com.yapp.plus.domain.attendance.AttendanceReportType
import com.yapp.plus.domain.attendance.CurrentAttendanceReport
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.expectSuccess
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import java.time.Instant

class AttendanceRemoteDataSource(
    private val httpClient: HttpClient,
) : AttendanceDataSource {
    override suspend fun fetchCurrentReport(): CurrentAttendanceReport? {
        val response = httpClient.get("attendance-reports/current-week") { expectSuccess = false }
        checkResponse(response)
        return response.body<CurrentAttendanceReportResponse>().toDomain()
    }

    override suspend fun saveReport(
        reportId: Long?,
        types: Set<AttendanceReportType>,
        reason: String,
    ): Long {
        require(types.isNotEmpty())
        require(AttendanceReportType.ABSENT !in types || types.size == 1)
        require(AttendanceReportPolicy.isReasonValid(reason))
        val request = SaveAttendanceReportRequest(types.map { it.name }, reason)
        val response =
            if (reportId == null) {
                post("attendance-reports", request)
            } else {
                require(reportId > 0)
                httpClient
                    .put("attendance-reports/$reportId") {
                        expectSuccess = false
                        contentType(ContentType.Application.Json)
                        setBody(request)
                    }.also { checkResponse(it) }
            }
        val result = response.body<AttendanceReportResponse>()
        check(result.sessionId > 0)
        check(result.reportId != null && result.reportId > 0)
        check(reportId == null || result.reportId == reportId)
        Instant.parse(result.submittedAt)
        return result.sessionId
    }

    override suspend fun verifyAttendance(
        sessionId: Long,
        code: Int,
    ) {
        val response = post("attendance-verifications", VerifyAttendanceRequest(sessionId, code))
        val result = response.body<VerifyAttendanceResponse>()
        check(result.verified) { "Attendance verification was not confirmed" }
        Instant.parse(result.checkedInAt)
    }

    override suspend fun submitReport(
        type: AttendanceReportType,
        reason: String,
    ): Long {
        val request = SubmitAttendanceReportRequest(type = type.name, reason = reason)
        val response = post("attendance-reports", request)
        val result = response.body<AttendanceReportResponse>()
        check(result.sessionId > 0) { "Missing attendance report confirmation" }
        Instant.parse(result.submittedAt)
        return result.sessionId
    }

    private suspend inline fun <reified T : Any> post(
        path: String,
        request: T,
    ): HttpResponse {
        val response =
            httpClient.post(path) {
                expectSuccess = false
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        checkResponse(response)
        return response
    }

    private suspend fun checkResponse(response: HttpResponse) {
        if (response.status.value !in 200..299) {
            val error = response.body<AttendanceErrorResponse>()
            throw AttendanceException(
                isInvalidCode = error.code == "INVALID_ATTENDANCE_CODE",
                code = error.code,
            )
        }
    }
}
