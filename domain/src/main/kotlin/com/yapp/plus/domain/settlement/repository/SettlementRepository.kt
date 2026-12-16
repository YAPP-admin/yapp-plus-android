package com.yapp.plus.domain.settlement.repository

import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.model.AfterpartyPage
import com.yapp.plus.domain.afterparty.model.AfterpartyPerson
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.settlement.model.SettlementCandidate
import com.yapp.plus.domain.settlement.model.SettlementDetail
import com.yapp.plus.domain.settlement.model.SettlementDraft
import com.yapp.plus.domain.settlement.model.SettlementItem
import com.yapp.plus.domain.settlement.model.SettlementPaymentResult
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import com.yapp.plus.domain.settlement.model.SettlementSummary

interface SettlementRepository {
    suspend fun fetchSettlements(
        afterpartyId: Long,
        cursor: String? = null,
    ): YappResult<AfterpartyPage<SettlementItem>, AfterpartyFailure>

    suspend fun fetchSettlements(
        afterpartyId: Long,
        cursor: String?,
        all: Boolean,
    ): YappResult<AfterpartyPage<SettlementItem>, AfterpartyFailure> =
        if (all) {
            YappResult.Failure(AfterpartyFailure.Unavailable)
        } else {
            fetchSettlements(afterpartyId, cursor)
        }

    suspend fun fetchSettlement(
        afterpartyId: Long,
        settlementId: Long,
    ): YappResult<SettlementDetail, AfterpartyFailure>

    suspend fun fetchEdit(
        afterpartyId: Long,
        settlementId: Long,
    ): YappResult<SettlementDetail, AfterpartyFailure>

    suspend fun fetchCandidates(
        afterpartyId: Long,
        settlementId: Long?,
    ): YappResult<List<SettlementCandidate>, AfterpartyFailure>

    suspend fun uploadPhoto(
        afterpartyId: Long,
        settlementId: Long?,
        filename: String,
        contentType: String,
        bytes: ByteArray,
    ): YappResult<Long, AfterpartyFailure>

    suspend fun createSettlement(
        afterpartyId: Long,
        draft: SettlementDraft,
    ): YappResult<SettlementDetail, AfterpartyFailure>

    suspend fun updateSettlement(
        afterpartyId: Long,
        settlementId: Long,
        expectedRevision: Long,
        draft: SettlementDraft,
    ): YappResult<SettlementDetail, AfterpartyFailure>

    suspend fun updatePayment(
        afterpartyId: Long,
        settlementId: Long,
        status: SettlementPaymentStatus,
    ): YappResult<SettlementPaymentResult, AfterpartyFailure>

    suspend fun fetchSummary(
        afterpartyId: Long,
        settlementId: Long,
    ): YappResult<SettlementSummary, AfterpartyFailure>

    suspend fun fetchRecipients(
        afterpartyId: Long,
        settlementId: Long,
        status: SettlementPaymentStatus,
        cursor: String? = null,
    ): YappResult<AfterpartyPage<AfterpartyPerson>, AfterpartyFailure>
}
