package com.yapp.plus.data.settlement

import com.yapp.plus.data.afterparty.AfterpartyPersonResponse
import com.yapp.plus.data.afterparty.fetchAllPages
import com.yapp.plus.data.afterparty.invokeAfterpartyRequest
import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.media.PhotoMimeType
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.settlement.model.SettlementDraft
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import com.yapp.plus.domain.settlement.repository.SettlementRepository

internal class SettlementRepositoryImpl(
    private val source: SettlementDataSource,
) : SettlementRepository {
    override suspend fun fetchAllSettlements(afterpartyId: Long) =
        fetchAllPages(idOf = { it.id }) { cursor ->
            invokeAfterpartyRequest {
                source.fetchSettlements(afterpartyId, cursor).toDomain(SettlementItemResponse::toDomain)
            }
        }

    override suspend fun fetchSettlement(
        afterpartyId: Long,
        settlementId: Long,
    ) = invokeAfterpartyRequest { source.fetchSettlement(afterpartyId, settlementId, edit = false).toDomain() }

    override suspend fun fetchEdit(
        afterpartyId: Long,
        settlementId: Long,
    ) = invokeAfterpartyRequest { source.fetchSettlement(afterpartyId, settlementId, edit = true).toDomain() }

    override suspend fun fetchAllCandidates(
        afterpartyId: Long,
        settlementId: Long?,
    ) = fetchAllPages(idOf = { it.recipientId }) { cursor ->
        invokeAfterpartyRequest {
            source.fetchCandidates(afterpartyId, settlementId, cursor).toDomain(AfterpartyPersonResponse::toDomain)
        }
    }

    override suspend fun uploadPhoto(
        afterpartyId: Long,
        settlementId: Long?,
        filename: String,
        contentType: String,
        bytes: ByteArray,
    ) = if (bytes.size in 1..SettlementDraft.MAX_PHOTO_BYTES && contentType in PHOTO_TYPES) {
        invokeAfterpartyRequest { source.uploadPhoto(afterpartyId, settlementId, filename, contentType, bytes) }
    } else {
        YappResult.Failure(AfterpartyFailure.InvalidRequest)
    }

    override suspend fun createSettlement(
        afterpartyId: Long,
        draft: SettlementDraft,
    ) = if (draft.isValid()) {
        invokeAfterpartyRequest { source.saveSettlement(afterpartyId, null, null, draft).toDomain() }
    } else {
        YappResult.Failure(AfterpartyFailure.InvalidRequest)
    }

    override suspend fun updateSettlement(
        afterpartyId: Long,
        settlementId: Long,
        expectedRevision: Long,
        draft: SettlementDraft,
    ) = if (expectedRevision >= 0 && draft.isValid()) {
        invokeAfterpartyRequest {
            source
                .saveSettlement(
                    afterpartyId,
                    settlementId,
                    expectedRevision,
                    draft,
                ).toDomain()
        }
    } else {
        YappResult.Failure(AfterpartyFailure.InvalidRequest)
    }

    override suspend fun updatePayment(
        afterpartyId: Long,
        settlementId: Long,
        status: SettlementPaymentStatus,
    ) = invokeAfterpartyRequest { source.updatePayment(afterpartyId, settlementId, status).paymentStatus }

    override suspend fun fetchSummary(
        afterpartyId: Long,
        settlementId: Long,
    ) = invokeAfterpartyRequest { source.fetchSummary(afterpartyId, settlementId).toDomain() }

    override suspend fun fetchAllRecipients(
        afterpartyId: Long,
        settlementId: Long,
        status: SettlementPaymentStatus,
    ) = fetchAllPages(idOf = { it.recipientId }) { cursor ->
        invokeAfterpartyRequest {
            source
                .fetchRecipients(
                    afterpartyId,
                    settlementId,
                    status,
                    cursor,
                ).toDomain(AfterpartyPersonResponse::toDomain)
        }
    }

    private companion object {
        val PHOTO_TYPES = setOf(PhotoMimeType.JPEG, PhotoMimeType.PNG)
    }
}
