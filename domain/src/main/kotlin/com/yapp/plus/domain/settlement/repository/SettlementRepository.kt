package com.yapp.plus.domain.settlement.repository

import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.model.AfterpartyPerson
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.settlement.model.SettlementDetail
import com.yapp.plus.domain.settlement.model.SettlementDraft
import com.yapp.plus.domain.settlement.model.SettlementItem
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import com.yapp.plus.domain.settlement.model.SettlementSummary

interface SettlementRepository {
    suspend fun fetchAllSettlements(afterpartyId: Long): YappResult<List<SettlementItem>, AfterpartyFailure>

    suspend fun fetchSettlement(
        afterpartyId: Long,
        settlementId: Long,
    ): YappResult<SettlementDetail, AfterpartyFailure>

    suspend fun fetchEdit(
        afterpartyId: Long,
        settlementId: Long,
    ): YappResult<SettlementDetail, AfterpartyFailure>

    suspend fun fetchAllCandidates(
        afterpartyId: Long,
        settlementId: Long?,
    ): YappResult<List<AfterpartyPerson>, AfterpartyFailure>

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
    ): YappResult<SettlementPaymentStatus, AfterpartyFailure>

    suspend fun fetchSummary(
        afterpartyId: Long,
        settlementId: Long,
    ): YappResult<SettlementSummary, AfterpartyFailure>

    suspend fun fetchAllRecipients(
        afterpartyId: Long,
        settlementId: Long,
        status: SettlementPaymentStatus,
    ): YappResult<List<AfterpartyPerson>, AfterpartyFailure>
}
