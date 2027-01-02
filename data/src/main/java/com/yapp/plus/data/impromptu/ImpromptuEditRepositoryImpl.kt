package com.yapp.plus.data.impromptu

import com.yapp.plus.core.network.NetworkRequestError
import com.yapp.plus.core.network.NetworkRequestResult
import com.yapp.plus.core.network.invokeRequest
import com.yapp.plus.domain.impromptu.model.ImpromptuDetail
import com.yapp.plus.domain.impromptu.model.ImpromptuEditDraft
import com.yapp.plus.domain.impromptu.model.ImpromptuEditFailure
import com.yapp.plus.domain.impromptu.model.ImpromptuEditRules
import com.yapp.plus.domain.impromptu.repository.ImpromptuEditRepository
import com.yapp.plus.domain.result.YappResult
import io.ktor.http.HttpStatusCode
import java.time.Clock

internal class ImpromptuEditRepositoryImpl(
    private val source: ImpromptuDataSource,
    private val clock: Clock = Clock.systemUTC(),
) : ImpromptuEditRepository {
    override suspend fun editImpromptu(
        original: ImpromptuDetail,
        draft: ImpromptuEditDraft,
    ): YappResult<Unit, ImpromptuEditFailure> {
        val now = clock.instant()
        if (original.card.id < ImpromptuApi.MIN_ID || !ImpromptuEditRules.isValidDraft(original, draft, now)) {
            return YappResult.Failure(ImpromptuEditFailure.InvalidInput)
        }
        val replacement = draft.photo
        if (replacement != null &&
            (replacement.reference.isBlank() || !replacement.reservationExpiresAt.isAfter(now))
        ) {
            return YappResult.Failure(ImpromptuEditFailure.InvalidPhoto)
        }
        return when (val result = invokeRequest { source.edit(original.card.id, draft.toRequest()) }) {
            is NetworkRequestResult.Success -> YappResult.Success(Unit)
            is NetworkRequestResult.Error -> YappResult.Failure(result.error.toEditFailure())
        }
    }
}

private suspend fun NetworkRequestError.toEditFailure(): ImpromptuEditFailure =
    if (this is NetworkRequestError.Http) {
        when (statusCode) {
            HttpStatusCode.BadRequest.value ->
                if (isInvalidPhoto()) ImpromptuEditFailure.InvalidPhoto else ImpromptuEditFailure.InvalidInput
            HttpStatusCode.Unauthorized.value -> ImpromptuEditFailure.AuthenticationRequired
            HttpStatusCode.Forbidden.value -> ImpromptuEditFailure.Forbidden
            HttpStatusCode.NotFound.value -> ImpromptuEditFailure.NotFound
            HttpStatusCode.Conflict.value -> ImpromptuEditFailure.Conflict
            HttpStatusCode.UnsupportedMediaType.value -> ImpromptuEditFailure.InvalidInput
            else -> ImpromptuEditFailure.Unconfirmed
        }
    } else {
        ImpromptuEditFailure.Unconfirmed
    }
